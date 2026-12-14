package com.streaknotfound.app.ui.debug

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.streaknotfound.app.data.repository.TrackerRepository

/**
 * Release no-op stub: zero debug tooling compiled into release APK.
 */
@Composable
fun DebugToolsBadge(onOpenDebug: () -> Unit) {
    // No-op in release
}

@Composable
fun DebugToolsScreen(
    repository: TrackerRepository,
    onClose: () -> Unit,
    onTriggerOnboarding: () -> Unit,
    modifier: Modifier = Modifier
) {
    // No-op in release
}
