package com.streaknotfound.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.streaknotfound.app.designsystem.StreakTheme
import com.streaknotfound.app.ui.navigation.AppNavShell

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as StreakApplication

        setContent {
            val prefs by app.prefs.state.collectAsStateWithLifecycle()
            StreakTheme(darkTheme = prefs.darkTheme) {
                AppNavShell(repository = app.repository)
            }
        }
    }
}
