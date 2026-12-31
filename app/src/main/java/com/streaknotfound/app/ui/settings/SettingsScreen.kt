package com.streaknotfound.app.ui.settings

import android.Manifest
import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.streaknotfound.app.data.repository.TrackerRepository
import com.streaknotfound.app.designsystem.McButton
import com.streaknotfound.app.designsystem.McButtonStyle
import com.streaknotfound.app.designsystem.McInputField
import com.streaknotfound.app.designsystem.McStonePanel
import com.streaknotfound.app.designsystem.StreakPalette
import com.streaknotfound.app.designsystem.StreakThemeDefaults
import com.streaknotfound.app.designsystem.StreakType
import com.streaknotfound.app.designsystem.mcPanel
import com.streaknotfound.app.notifications.NotificationHelper
import com.streaknotfound.app.notifications.ReminderScheduler
import com.streaknotfound.app.ui.debug.DebugToolsBadge
import com.streaknotfound.app.widget.CoursesWidgetReceiver
import com.streaknotfound.app.widget.HabitsWidgetReceiver
import com.streaknotfound.app.widget.StreakWidget1x1Receiver
import com.streaknotfound.app.widget.StreakWidget2x1Receiver
import com.streaknotfound.app.widget.StreakWidget4x2Receiver
import com.streaknotfound.app.widget.WidgetUpdater
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    repository: TrackerRepository,
    onOpenDebug: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = StreakThemeDefaults.colors
    val prefs by repository.prefs.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    var jsonText by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var confirmReset by remember { mutableStateOf(false) }
    var secretTapCount by remember { mutableIntStateOf(0) }
    var notifMessage by remember { mutableStateOf<String?>(null) }
    var canNotify by remember { mutableStateOf(NotificationHelper.canNotify(context)) }
    var canExact by remember { mutableStateOf(ReminderScheduler.canScheduleExact(context)) }
    var rationaleBeforeRequest by remember { mutableStateOf(false) }

    LifecycleResumeEffect(Unit) {
        canNotify = NotificationHelper.canNotify(context)
        canExact = ReminderScheduler.canScheduleExact(context)
        onPauseOrDispose { }
    }

    fun openSettings(intent: Intent) {
        runCatching { context.startActivity(intent) }
            .onFailure { notifMessage = "could not open android settings." }
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        canNotify = NotificationHelper.canNotify(context)
        notifMessage = if (granted) {
            "notifications allowed. reminders armed."
        } else {
            "notifications are off. reminders can't show."
        }
        // no rationale before or after means android refused without showing the prompt
        if (!granted && !rationaleBeforeRequest && !shouldShowNotifRationale(context)) {
            openSettings(NotificationHelper.settingsIntent(context))
        }
        ReminderScheduler.syncAll(context, repository.prefs.current)
    }

    fun allowNotifications() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !NotificationHelper.hasPermission(context)) {
            rationaleBeforeRequest = shouldShowNotifRationale(context)
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            openSettings(NotificationHelper.settingsIntent(context))
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .mcPanel(backgroundColor = StreakPalette.SurfaceStone, shadowOffset = 0.dp)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "streak.exe",
                style = StreakType.titleMd,
                color = StreakPalette.OnSurfaceStone,
                modifier = Modifier.clickable {
                    secretTapCount++
                    if (secretTapCount >= 5) {
                        secretTapCount = 0
                        onOpenDebug()
                    }
                }
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DebugToolsBadge(onOpenDebug = onOpenDebug)
                Box(
                    modifier = Modifier
                        .background(StreakPalette.SurfaceDark)
                        .border(2.dp, StreakPalette.Outline)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "SETTINGS",
                        style = StreakType.labelSm,
                        color = StreakPalette.OnSurfaceDark
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Appearance Panel
            McStonePanel(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "APPEARANCE",
                    style = StreakType.headlineMd,
                    color = StreakPalette.OnSurfaceStone
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    McButton(
                        text = "DARK",
                        onClick = {
                            repository.prefs.setDarkTheme(true)
                            WidgetUpdater.requestUpdate(context)
                        },
                        style = if (prefs.darkTheme) McButtonStyle.PRIMARY else McButtonStyle.SLOT,
                        modifier = Modifier.weight(1f)
                    )
                    McButton(
                        text = "LIGHT",
                        onClick = {
                            repository.prefs.setDarkTheme(false)
                            WidgetUpdater.requestUpdate(context)
                        },
                        style = if (!prefs.darkTheme) McButtonStyle.PRIMARY else McButtonStyle.SLOT,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Home Screen Widgets Panel
            McStonePanel(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "HOME SCREEN WIDGETS",
                    style = StreakType.headlineMd,
                    color = StreakPalette.OnSurfaceStone
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "pin directly to your launcher (updates immediately on check-in & midnight).",
                    style = StreakType.bodyMd,
                    color = StreakPalette.OnSurfaceStone
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    McButton(
                        text = "PIN 1X1",
                        onClick = {
                            statusMessage = requestPinWidget(context, StreakWidget1x1Receiver::class.java, "1x1")
                        },
                        style = McButtonStyle.SLOT,
                        compact = true,
                        modifier = Modifier.weight(1f)
                    )
                    McButton(
                        text = "PIN 2X1",
                        onClick = {
                            statusMessage = requestPinWidget(context, StreakWidget2x1Receiver::class.java, "2x1")
                        },
                        style = McButtonStyle.PRIMARY,
                        compact = true,
                        modifier = Modifier.weight(1f)
                    )
                    McButton(
                        text = "PIN 4X2",
                        onClick = {
                            statusMessage = requestPinWidget(context, StreakWidget4x2Receiver::class.java, "4x2")
                        },
                        style = McButtonStyle.PRIMARY,
                        compact = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    McButton(
                        text = "PIN COURSES",
                        onClick = {
                            statusMessage = requestPinWidget(context, CoursesWidgetReceiver::class.java, "courses")
                        },
                        style = McButtonStyle.PRIMARY,
                        compact = true,
                        modifier = Modifier.weight(1f)
                    )
                    McButton(
                        text = "PIN HABITS",
                        onClick = {
                            statusMessage = requestPinWidget(context, HabitsWidgetReceiver::class.java, "habits")
                        },
                        style = McButtonStyle.PRIMARY,
                        compact = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Notifications Panel
            McStonePanel(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "NOTIFICATIONS",
                    style = StreakType.headlineMd,
                    color = StreakPalette.OnSurfaceStone
                )
                Spacer(modifier = Modifier.height(6.dp))

                if (!canNotify) {
                    McButton(
                        text = "ALLOW NOTIFICATIONS",
                        onClick = { allowNotifications() },
                        style = McButtonStyle.PRIMARY,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                if (!canExact && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                    (prefs.dailyReminderEnabled || prefs.eveningNudgeEnabled)
                ) {
                    Text(
                        text = "reminders can be up to an hour late until exact alarms are allowed.",
                        style = StreakType.bodyMd,
                        color = StreakPalette.OnSurfaceStone
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    McButton(
                        text = "ALLOW EXACT TIMES",
                        onClick = {
                            openSettings(
                                Intent(
                                    Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                    Uri.fromParts("package", context.packageName, null)
                                )
                            )
                        },
                        style = McButtonStyle.DARK,
                        compact = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Daily gentle reminder toggle + presets
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "daily reminder (${formatMinutes(prefs.dailyReminderMinutes)})",
                        style = StreakType.bodyMd,
                        color = StreakPalette.OnSurfaceStone
                    )
                    McButton(
                        text = if (prefs.dailyReminderEnabled) "ON" else "OFF",
                        onClick = {
                            val next = !prefs.dailyReminderEnabled
                            repository.prefs.setDailyReminder(next)
                            if (next && !canNotify) allowNotifications()
                            ReminderScheduler.scheduleDailyReminder(context, repository.prefs.current)
                        },
                        style = if (prefs.dailyReminderEnabled) McButtonStyle.PRIMARY else McButtonStyle.SLOT,
                        compact = true
                    )
                }

                if (prefs.dailyReminderEnabled) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(8 * 60 to "08:00", 9 * 60 to "09:00", 12 * 60 to "12:00", 15 * 60 to "15:00")
                            .forEach { (mins, label) ->
                                val active = prefs.dailyReminderMinutes == mins
                                McButton(
                                    text = label,
                                    onClick = {
                                        repository.prefs.setDailyReminder(true, mins)
                                        ReminderScheduler.scheduleDailyReminder(context, repository.prefs.current)
                                    },
                                    style = if (active) McButtonStyle.DARK else McButtonStyle.SLOT,
                                    compact = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Evening 18:00 nudge toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "evening nudge (18:00)",
                            style = StreakType.bodyMd,
                            color = StreakPalette.OnSurfaceStone
                        )
                        Text(
                            text = "silent if you already checked in",
                            style = StreakType.labelSm,
                            color = StreakPalette.Outline
                        )
                    }
                    McButton(
                        text = if (prefs.eveningNudgeEnabled) "ON" else "OFF",
                        onClick = {
                            val next = !prefs.eveningNudgeEnabled
                            repository.prefs.setEveningNudgeEnabled(next)
                            if (next && !canNotify) allowNotifications()
                            ReminderScheduler.scheduleEveningNudge(context, repository.prefs.current)
                        },
                        style = if (prefs.eveningNudgeEnabled) McButtonStyle.PRIMARY else McButtonStyle.SLOT,
                        compact = true
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                McButton(
                    text = "SEND TEST NOTIFICATION",
                    onClick = {
                        canNotify = NotificationHelper.canNotify(context)
                        notifMessage = if (NotificationHelper.showTestNotification(context)) {
                            "test notification sent."
                        } else {
                            "notifications are blocked. tap allow notifications above."
                        }
                    },
                    style = McButtonStyle.DARK,
                    compact = true,
                    modifier = Modifier.fillMaxWidth()
                )
                notifMessage?.let { message ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = message,
                        style = StreakType.labelSm,
                        color = StreakPalette.PrimaryDeep
                    )
                }
            }

            // JSON Backup Panel
            McStonePanel(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "ROOM JSON BACKUP",
                    style = StreakType.headlineMd,
                    color = StreakPalette.OnSurfaceStone
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "100% offline local backup. export to clipboard or paste json to import.",
                    style = StreakType.bodyMd,
                    color = StreakPalette.OnSurfaceStone
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    McButton(
                        text = "EXPORT JSON",
                        onClick = {
                            scope.launch {
                                val exported = repository.exportJson()
                                jsonText = exported
                                clipboard.setText(AnnotatedString(exported))
                                statusMessage = "exported & copied to clipboard (${exported.length} chars)"
                            }
                        },
                        style = McButtonStyle.PRIMARY,
                        compact = true,
                        modifier = Modifier.weight(1f)
                    )
                    McButton(
                        text = "IMPORT JSON",
                        onClick = {
                            if (jsonText.isBlank()) {
                                statusMessage = "paste backup json below first"
                                return@McButton
                            }
                            scope.launch {
                                val res = repository.importJson(jsonText)
                                statusMessage = if (res.isSuccess) {
                                    "import complete. inventory restored."
                                } else {
                                    "import failed: ${res.exceptionOrNull()?.message}"
                                }
                            }
                        },
                        style = McButtonStyle.DARK,
                        compact = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                McInputField(
                    value = jsonText,
                    onValueChange = { jsonText = it },
                    label = "json payload",
                    placeholder = "tap export or paste json here...",
                    singleLine = false,
                    minLines = 4
                )
                if (statusMessage != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = statusMessage!!,
                        style = StreakType.labelSm,
                        color = StreakPalette.PrimaryDeep
                    )
                }
            }

            // Reset Panel
            McStonePanel(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "DANGER ZONE",
                    style = StreakType.headlineMd,
                    color = StreakPalette.Error
                )
                Spacer(modifier = Modifier.height(6.dp))
                if (!confirmReset) {
                    McButton(
                        text = "RESET ALL DATA",
                        onClick = { confirmReset = true },
                        style = McButtonStyle.DANGER,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text(
                        text = "wipe all streaks, courses, docs, kpis, and logs? default sources stay.",
                        style = StreakType.bodyMd,
                        color = StreakPalette.OnSurfaceStone
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        McButton(
                            text = "CANCEL",
                            onClick = { confirmReset = false },
                            style = McButtonStyle.SLOT,
                            modifier = Modifier.weight(1f)
                        )
                        McButton(
                            text = "CONFIRM WIPE",
                            onClick = {
                                scope.launch {
                                    repository.resetAllData()
                                    confirmReset = false
                                    jsonText = ""
                                    statusMessage = "world reset."
                                }
                            },
                            style = McButtonStyle.DANGER,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

private fun formatMinutes(minutes: Int): String {
    val h = (minutes / 60).coerceIn(0, 23)
    val m = (minutes % 60).coerceIn(0, 59)
    return "%02d:%02d".format(h, m)
}

private fun requestPinWidget(context: Context, receiverClass: Class<*>, label: String): String {
    val manager = AppWidgetManager.getInstance(context)
    return if (manager.isRequestPinAppWidgetSupported) {
        val provider = ComponentName(context, receiverClass)
        val requested = manager.requestPinAppWidget(provider, null, null)
        if (requested) "pin dialog opened for $label widget" else "could not pin $label widget"
    } else {
        "launcher doesn't support in-app pinning; add $label from home screen Widgets"
    }
}

private fun shouldShowNotifRationale(context: Context): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && context is Activity &&
        ActivityCompat.shouldShowRequestPermissionRationale(context, Manifest.permission.POST_NOTIFICATIONS)
