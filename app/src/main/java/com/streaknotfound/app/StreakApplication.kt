package com.streaknotfound.app

import android.app.Application
import com.streaknotfound.app.data.local.AppDatabase
import com.streaknotfound.app.data.prefs.UserPrefsRepository
import com.streaknotfound.app.data.repository.TrackerRepository
import com.streaknotfound.app.notifications.NotificationHelper
import com.streaknotfound.app.notifications.ReminderScheduler
import com.streaknotfound.app.widget.WidgetUpdater

class StreakApplication : Application() {

    lateinit var database: AppDatabase
        private set

    lateinit var prefs: UserPrefsRepository
        private set

    lateinit var repository: TrackerRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = AppDatabase.getInstance(this)
        prefs = UserPrefsRepository(this)
        prefs.ensureTotemStart(ClockProvider.appClock.today())
        repository = TrackerRepository(
            db = database,
            prefs = prefs,
            clock = ClockProvider.appClock,
            onDataChanged = { WidgetUpdater.requestUpdate(this) }
        )
        NotificationHelper.ensureChannel(this)
        ReminderScheduler.syncAll(this, prefs.current)
        DebugBootstrap.init(this)
    }
}
