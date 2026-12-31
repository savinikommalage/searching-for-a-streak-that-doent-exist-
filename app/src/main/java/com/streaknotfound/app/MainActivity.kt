package com.streaknotfound.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.streaknotfound.app.designsystem.StreakTheme
import com.streaknotfound.app.notifications.NotificationHelper
import com.streaknotfound.app.notifications.ReminderScheduler
import com.streaknotfound.app.ui.navigation.AppNavShell

class MainActivity : ComponentActivity() {

    private val notifPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        val app = application as StreakApplication
        ReminderScheduler.syncAll(this, app.prefs.current)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as StreakApplication

        setContent {
            val prefs by app.prefs.state.collectAsStateWithLifecycle()
            LaunchedEffect(prefs.onboardingCompleted) {
                if (prefs.onboardingCompleted) askForNotificationsOnce(app)
            }
            StreakTheme(darkTheme = prefs.darkTheme) {
                AppNavShell(repository = app.repository)
            }
        }
    }

    private fun askForNotificationsOnce(app: StreakApplication) {
        val prefs = app.prefs.current
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !prefs.notifPermissionAsked &&
            !NotificationHelper.hasPermission(this) &&
            (prefs.dailyReminderEnabled || prefs.eveningNudgeEnabled)
        ) {
            app.prefs.setNotifPermissionAsked()
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
