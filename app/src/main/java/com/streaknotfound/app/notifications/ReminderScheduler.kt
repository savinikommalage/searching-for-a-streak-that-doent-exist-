package com.streaknotfound.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.streaknotfound.app.ClockProvider
import com.streaknotfound.app.data.prefs.UserPrefs
import com.streaknotfound.app.data.prefs.UserPrefsRepository
import com.streaknotfound.app.domain.ReminderLogic
import com.streaknotfound.app.widget.WidgetUpdater
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

object ReminderScheduler {

    private const val WORK_DAILY = "streak_daily_reminder"
    private const val WORK_EVENING = "streak_evening_nudge"
    private const val WORK_MIDNIGHT = "streak_midnight_rollover"

    fun syncAll(context: Context, prefs: UserPrefs = UserPrefsRepository(context).current) {
        scheduleDailyReminder(context, prefs)
        scheduleEveningNudge(context, prefs)
        scheduleMidnightRollover(context)
    }

    fun scheduleDailyReminder(context: Context, prefs: UserPrefs) {
        val wm = WorkManager.getInstance(context.applicationContext)
        if (!prefs.dailyReminderEnabled) {
            wm.cancelUniqueWork(WORK_DAILY)
            return
        }
        val now = ZonedDateTime.now(ClockProvider.appClock.clock())
        val hour = (prefs.dailyReminderMinutes / 60).coerceIn(0, 23)
        val minute = (prefs.dailyReminderMinutes % 60).coerceIn(0, 59)
        val delayMs = ReminderLogic.millisUntilNextOccurrence(now, hour, minute)

        val request = OneTimeWorkRequestBuilder<DailyReminderWorker>()
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .build()
        wm.enqueueUniqueWork(WORK_DAILY, ExistingWorkPolicy.REPLACE, request)
    }

    fun scheduleEveningNudge(context: Context, prefs: UserPrefs) {
        val wm = WorkManager.getInstance(context.applicationContext)
        if (!prefs.eveningNudgeEnabled) {
            wm.cancelUniqueWork(WORK_EVENING)
            return
        }
        val now = ZonedDateTime.now(ClockProvider.appClock.clock())
        val delayMs = ReminderLogic.millisUntilNextOccurrence(
            now,
            ReminderLogic.EVENING_NUDGE_HOUR,
            ReminderLogic.EVENING_NUDGE_MINUTE
        )
        val request = OneTimeWorkRequestBuilder<EveningNudgeWorker>()
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .build()
        wm.enqueueUniqueWork(WORK_EVENING, ExistingWorkPolicy.REPLACE, request)
    }

    fun scheduleMidnightRollover(context: Context) {
        val wm = WorkManager.getInstance(context.applicationContext)
        val now = ZonedDateTime.now(ClockProvider.appClock.clock())
        val delayMs = ReminderLogic.millisUntilNextMidnightRollover(now)

        val request = OneTimeWorkRequestBuilder<MidnightRolloverWorker>()
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .build()
        wm.enqueueUniqueWork(WORK_MIDNIGHT, ExistingWorkPolicy.REPLACE, request)
    }
}

class BootAndDateReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        ReminderScheduler.syncAll(context)
        WidgetUpdater.requestUpdate(context)
    }
}
