package com.streaknotfound.app

import android.content.Context
import com.streaknotfound.app.notifications.NotificationHelper
import com.streaknotfound.app.ui.debug.DebugNotificationHooks

object DebugBootstrap {
    fun init(context: Context) {
        val appContext = context.applicationContext
        DebugNotificationHooks.fireDailyNow = {
            NotificationHelper.showDailyReminder(appContext)
        }
        DebugNotificationHooks.fireEveningNow = {
            NotificationHelper.showEveningNudge(appContext)
        }
    }
}
