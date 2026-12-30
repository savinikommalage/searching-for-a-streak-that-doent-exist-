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
import java.time.ZonedDateTime

object ReminderScheduler {

    private const val WORK_DAILY = "streak_daily_reminder"
    private const val WORK_EVENING = "streak_evening_nudge"
    private const val WORK_MIDNIGHT = "streak_midnight_rollover"

    const val ACTION_DAILY_REMINDER = "com.streaknotfound.app.ACTION_DAILY_REMINDER"
    const val ACTION_EVENING_NUDGE = "com.streaknotfound.app.ACTION_EVENING_NUDGE"
    const val ACTION_MIDNIGHT_ROLLOVER = "com.streaknotfound.app.ACTION_MIDNIGHT_ROLLOVER"

    private const val REQ_DAILY = 2001
    private const val REQ_EVENING = 2002
    private const val REQ_MIDNIGHT = 2003

    fun syncAll(context: Context, prefs: UserPrefs = UserPrefsRepository(context).current) {
        // Cancel legacy WorkManager chains so we don't double-fire alongside AlarmManager
        val wm = WorkManager.getInstance(context.applicationContext)
        wm.cancelUniqueWork(WORK_DAILY)
        wm.cancelUniqueWork(WORK_EVENING)
        wm.cancelUniqueWork(WORK_MIDNIGHT)

        scheduleDailyReminder(context, prefs)
        scheduleEveningNudge(context, prefs)
        scheduleMidnightRollover(context)
    }

    fun scheduleDailyReminder(context: Context, prefs: UserPrefs) {
        val appContext = context.applicationContext
        val pending = buildAlarmIntent(appContext, ACTION_DAILY_REMINDER, REQ_DAILY)
        if (!prefs.dailyReminderEnabled) {
            cancelAlarm(appContext, pending)
            return
        }
        val now = ZonedDateTime.now(ClockProvider.appClock.clock())
        val hour = (prefs.dailyReminderMinutes / 60).coerceIn(0, 23)
        val minute = (prefs.dailyReminderMinutes % 60).coerceIn(0, 59)
        val delayMs = ReminderLogic.millisUntilNextOccurrence(now, hour, minute)
        scheduleAlarm(appContext, System.currentTimeMillis() + delayMs, pending)
    }

    fun scheduleEveningNudge(context: Context, prefs: UserPrefs) {
        val appContext = context.applicationContext
        val pending = buildAlarmIntent(appContext, ACTION_EVENING_NUDGE, REQ_EVENING)
        if (!prefs.eveningNudgeEnabled) {
            cancelAlarm(appContext, pending)
            return
        }
        val now = ZonedDateTime.now(ClockProvider.appClock.clock())
        val delayMs = ReminderLogic.millisUntilNextOccurrence(
            now,
            ReminderLogic.EVENING_NUDGE_HOUR,
            ReminderLogic.EVENING_NUDGE_MINUTE
        )
        scheduleAlarm(appContext, System.currentTimeMillis() + delayMs, pending)
    }

    fun scheduleMidnightRollover(context: Context) {
        val appContext = context.applicationContext
        val pending = buildAlarmIntent(appContext, ACTION_MIDNIGHT_ROLLOVER, REQ_MIDNIGHT)
        val now = ZonedDateTime.now(ClockProvider.appClock.clock())
        val delayMs = ReminderLogic.millisUntilNextMidnightRollover(now)
        scheduleAlarm(appContext, System.currentTimeMillis() + delayMs, pending)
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

    private fun scheduleAlarm(context: Context, triggerAtMillis: Long, pendingIntent: PendingIntent) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        runCatching {
            val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
            if (canExact) {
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

    private fun cancelAlarm(context: Context, pendingIntent: PendingIntent) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(pendingIntent)
    }
}

class ReminderAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val appContext = context.applicationContext
        val action = intent.action ?: return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = UserPrefsRepository(appContext).current
                when (action) {
                    ReminderScheduler.ACTION_DAILY_REMINDER -> {
                        val checkedIn = hasCheckedInToday(appContext)
                        if (ReminderLogic.shouldPostDailyReminder(prefs.dailyReminderEnabled, checkedIn)) {
                            NotificationHelper.showDailyReminder(appContext)
                        }
                        ReminderScheduler.scheduleDailyReminder(appContext, prefs)
                    }
                    ReminderScheduler.ACTION_EVENING_NUDGE -> {
                        val checkedIn = hasCheckedInToday(appContext)
                        if (ReminderLogic.shouldPostEveningNudge(prefs.eveningNudgeEnabled, checkedIn)) {
                            NotificationHelper.showEveningNudge(appContext)
                        }
                        WidgetUpdater.updateAllNow(appContext)
                        ReminderScheduler.scheduleEveningNudge(appContext, prefs)
                    }
                    ReminderScheduler.ACTION_MIDNIGHT_ROLLOVER -> {
                        WidgetUpdater.updateAllNow(appContext)
                        ReminderScheduler.scheduleMidnightRollover(appContext)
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
