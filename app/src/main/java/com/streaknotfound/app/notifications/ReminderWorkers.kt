package com.streaknotfound.app.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.streaknotfound.app.ClockProvider
import com.streaknotfound.app.data.local.AppDatabase
import com.streaknotfound.app.data.prefs.UserPrefsRepository
import com.streaknotfound.app.data.repository.toDomainEntries
import com.streaknotfound.app.domain.ReminderLogic
import com.streaknotfound.app.domain.StreakCalculator
import com.streaknotfound.app.widget.WidgetUpdater

class DailyReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val prefs = UserPrefsRepository(applicationContext).current
        val checkedIn = isCheckedInToday(applicationContext)
        if (ReminderLogic.shouldPostDailyReminder(prefs.dailyReminderEnabled, checkedIn)) {
            NotificationHelper.showDailyReminder(applicationContext)
        }
        ReminderScheduler.scheduleDailyReminder(applicationContext, prefs)
        return Result.success()
    }
}

class EveningNudgeWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val prefs = UserPrefsRepository(applicationContext).current
        val checkedIn = isCheckedInToday(applicationContext)
        if (ReminderLogic.shouldPostEveningNudge(prefs.eveningNudgeEnabled, checkedIn)) {
            NotificationHelper.showEveningNudge(applicationContext)
        }
        // Also refresh widgets so EVENING_AT_RISK border activates right at 18:00
        WidgetUpdater.updateAllNow(applicationContext)
        ReminderScheduler.scheduleEveningNudge(applicationContext, prefs)
        return Result.success()
    }
}

class MidnightRolloverWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        WidgetUpdater.updateAllNow(applicationContext)
        ReminderScheduler.scheduleMidnightRollover(applicationContext)
        return Result.success()
    }
}

private suspend fun isCheckedInToday(context: Context): Boolean {
    val db = AppDatabase.getInstance(context)
    val today = ClockProvider.appClock.today()
    val entries = db.progressLogDao().getAll().toDomainEntries()
    return today in StreakCalculator.activeDatesFromLogs(entries)
}
