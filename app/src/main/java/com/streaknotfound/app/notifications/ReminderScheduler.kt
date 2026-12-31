package com.streaknotfound.app.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.work.WorkManager
import com.streaknotfound.app.ClockProvider
import com.streaknotfound.app.data.local.AppDatabase
import com.streaknotfound.app.data.prefs.UserPrefs
import com.streaknotfound.app.data.prefs.UserPrefsRepository
import com.streaknotfound.app.data.repository.toDomainEntries
import com.streaknotfound.app.domain.ReminderLogic
import com.streaknotfound.app.domain.StreakCalculator
import com.streaknotfound.app.widget.WidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

object ReminderScheduler {

    private const val WORK_DAILY = "streak_daily_reminder"
    private const val WORK_EVENING = "streak_evening_nudge"
    private const val WORK_MIDNIGHT = "streak_midnight_rollover"

    const val ACTION_DAILY_REMINDER = "com.streaknotfound.app.ACTION_DAILY_REMINDER"
    const val ACTION_EVENING_NUDGE = "com.streaknotfound.app.ACTION_EVENING_NUDGE"
    const val ACTION_MIDNIGHT_ROLLOVER = "com.streaknotfound.app.ACTION_MIDNIGHT_ROLLOVER"

    private const val ALARM_PREFS = "reminder_alarms"
    private const val CATCH_UP_DELAY_MS = 10_000L

    private const val REQ_DAILY = 2001
    private const val REQ_EVENING = 2002
    private const val REQ_MIDNIGHT = 2003

    fun syncAll(context: Context, prefs: UserPrefs = UserPrefsRepository(context).current) {
        // Cancel legacy WorkManager chains so we don't double-fire alongside AlarmManager
        val wm = WorkManager.getInstance(context.applicationContext)
        wm.cancelUniqueWork(WORK_DAILY)
        wm.cancelUniqueWork(WORK_EVENING)
        wm.cancelUniqueWork(WORK_MIDNIGHT)

        // after the evening nudge time a late morning reminder would only duplicate it
        val eveningCovers = prefs.eveningNudgeEnabled &&
            ZonedDateTime.now(ClockProvider.appClock.clock()).hour >= ReminderLogic.EVENING_NUDGE_HOUR
        scheduleDailyReminder(context, prefs, catchUp = !eveningCovers)
        scheduleEveningNudge(context, prefs, catchUp = true)
        scheduleMidnightRollover(context, catchUp = true)
    }

    fun canScheduleExact(context: Context): Boolean {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
    }

    fun scheduleDailyReminder(context: Context, prefs: UserPrefs, catchUp: Boolean = false) {
        val appContext = context.applicationContext
        val pending = buildAlarmIntent(appContext, ACTION_DAILY_REMINDER, REQ_DAILY)
        if (!prefs.dailyReminderEnabled) {
            cancelAlarm(appContext, ACTION_DAILY_REMINDER, pending)
            return
        }
        val now = ZonedDateTime.now(ClockProvider.appClock.clock())
        val hour = (prefs.dailyReminderMinutes / 60).coerceIn(0, 23)
        val minute = (prefs.dailyReminderMinutes % 60).coerceIn(0, 59)
        val delayMs = ReminderLogic.millisUntilNextOccurrence(now, hour, minute)
        scheduleAlarm(appContext, ACTION_DAILY_REMINDER, delayMs, pending, catchUp)
    }

    fun scheduleEveningNudge(context: Context, prefs: UserPrefs, catchUp: Boolean = false) {
        val appContext = context.applicationContext
        val pending = buildAlarmIntent(appContext, ACTION_EVENING_NUDGE, REQ_EVENING)
        if (!prefs.eveningNudgeEnabled) {
            cancelAlarm(appContext, ACTION_EVENING_NUDGE, pending)
            return
        }
        val now = ZonedDateTime.now(ClockProvider.appClock.clock())
        val delayMs = ReminderLogic.millisUntilNextOccurrence(
            now,
            ReminderLogic.EVENING_NUDGE_HOUR,
            ReminderLogic.EVENING_NUDGE_MINUTE
        )
        scheduleAlarm(appContext, ACTION_EVENING_NUDGE, delayMs, pending, catchUp)
    }

    fun scheduleMidnightRollover(context: Context, catchUp: Boolean = false) {
        val appContext = context.applicationContext
        val pending = buildAlarmIntent(appContext, ACTION_MIDNIGHT_ROLLOVER, REQ_MIDNIGHT)
        val now = ZonedDateTime.now(ClockProvider.appClock.clock())
        val delayMs = ReminderLogic.millisUntilNextMidnightRollover(now)
        scheduleAlarm(appContext, ACTION_MIDNIGHT_ROLLOVER, delayMs, pending, catchUp)
    }

    private fun buildAlarmIntent(context: Context, action: String, requestCode: Int): PendingIntent {
        val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            this.action = action
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun scheduleAlarm(
        context: Context,
        action: String,
        delayMs: Long,
        pendingIntent: PendingIntent,
        catchUp: Boolean
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val alarmPrefs = context.getSharedPreferences(ALARM_PREFS, Context.MODE_PRIVATE)
        val nowMillis = System.currentTimeMillis()
        val storedMillis = alarmPrefs.getLong(action, 0L).takeIf { it > 0L }
        val nowReal = Instant.ofEpochMilli(nowMillis).atZone(ZoneId.systemDefault())
        // a stored time already in the past means the alarm was dropped or is still waiting on the system
        val missed = catchUp && ReminderLogic.isMissedToday(storedMillis, nowReal)
        val triggerAtMillis = nowMillis + if (missed) CATCH_UP_DELAY_MS else delayMs
        // keep the original time while catching up so a second sync does not push it to tomorrow
        if (!missed) alarmPrefs.edit().putLong(action, triggerAtMillis).apply()
        runCatching {
            if (canScheduleExact(context)) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            }
        }.onFailure {
            runCatching {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            }
        }
    }

    private fun cancelAlarm(context: Context, action: String, pendingIntent: PendingIntent) {
        context.getSharedPreferences(ALARM_PREFS, Context.MODE_PRIVATE).edit().remove(action).apply()
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(pendingIntent)
    }
}

class ReminderAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val appContext = context.applicationContext
        val action = intent.action ?: return
        val prefs = UserPrefsRepository(appContext).current
        // reschedule before any slow work so it replaces the catch up alarm set at process start
        when (action) {
            ReminderScheduler.ACTION_DAILY_REMINDER -> ReminderScheduler.scheduleDailyReminder(appContext, prefs)
            ReminderScheduler.ACTION_EVENING_NUDGE -> ReminderScheduler.scheduleEveningNudge(appContext, prefs)
            ReminderScheduler.ACTION_MIDNIGHT_ROLLOVER -> ReminderScheduler.scheduleMidnightRollover(appContext)
        }
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                when (action) {
                    ReminderScheduler.ACTION_DAILY_REMINDER -> {
                        val checkedIn = hasCheckedInToday(appContext)
                        if (ReminderLogic.shouldPostDailyReminder(prefs.dailyReminderEnabled, checkedIn)) {
                            NotificationHelper.showDailyReminder(appContext)
                        }
                    }
                    ReminderScheduler.ACTION_EVENING_NUDGE -> {
                        val checkedIn = hasCheckedInToday(appContext)
                        if (ReminderLogic.shouldPostEveningNudge(prefs.eveningNudgeEnabled, checkedIn)) {
                            NotificationHelper.showEveningNudge(appContext)
                        }
                        WidgetUpdater.updateAllNow(appContext)
                    }
                    ReminderScheduler.ACTION_MIDNIGHT_ROLLOVER -> {
                        WidgetUpdater.updateAllNow(appContext)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private suspend fun hasCheckedInToday(context: Context): Boolean {
        val db = AppDatabase.getInstance(context)
        val today = ClockProvider.appClock.today()
        val entries = db.progressLogDao().getAll().toDomainEntries()
        return today in StreakCalculator.activeDatesFromLogs(entries)
    }
}

class BootAndDateReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        ReminderScheduler.syncAll(context)
        WidgetUpdater.requestUpdate(context)
    }
}
