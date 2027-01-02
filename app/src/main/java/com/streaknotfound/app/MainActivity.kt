package com.streaknotfound.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.streaknotfound.app.designsystem.LocalFxSounds
import com.streaknotfound.app.designsystem.StreakTheme
import com.streaknotfound.app.designsystem.rememberFxSounds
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

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !NotificationHelper.hasPermission(this) &&
            (app.prefs.current.dailyReminderEnabled || app.prefs.current.eveningNudgeEnabled)
        ) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            val prefs by app.prefs.state.collectAsStateWithLifecycle()
            StreakTheme(darkTheme = prefs.darkTheme) {
                CompositionLocalProvider(LocalFxSounds provides rememberFxSounds()) {
                    AppNavShell(repository = app.repository)
                }
            }
        }
    }
}
