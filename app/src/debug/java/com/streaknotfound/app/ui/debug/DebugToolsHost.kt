package com.streaknotfound.app.ui.debug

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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.streaknotfound.app.ClockProvider
import com.streaknotfound.app.data.repository.TrackerRepository
import com.streaknotfound.app.designsystem.McButton
import com.streaknotfound.app.designsystem.McButtonStyle
import com.streaknotfound.app.designsystem.McStonePanel
import com.streaknotfound.app.designsystem.StreakPalette
import com.streaknotfound.app.designsystem.StreakThemeDefaults
import com.streaknotfound.app.designsystem.StreakType
import com.streaknotfound.app.designsystem.mcPanel
import kotlinx.coroutines.launch
import java.time.LocalTime

object DebugNotificationHooks {
    @Volatile
    var fireDailyNow: (() -> Unit)? = null

    @Volatile
    var fireEveningNow: (() -> Unit)? = null
}

@Composable
fun DebugToolsBadge(onOpenDebug: () -> Unit) {
    Box(
        modifier = Modifier
            .background(StreakPalette.Error)
            .border(2.dp, StreakPalette.Outline)
            .clickable(onClick = onOpenDebug)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = "DEBUG",
            style = StreakType.labelSm,
            color = StreakPalette.OnError
        )
    }
}

@Composable
fun DebugToolsScreen(
    repository: TrackerRepository,
    onClose: () -> Unit,
    onTriggerOnboarding: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = StreakThemeDefaults.colors
    val rev by repository.clockRevision.collectAsStateWithLifecycle()
    val clock = ClockProvider.shiftableClock
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf<String?>(null) }

    // Re-read clock whenever rev ticks
    val currentDate = remember(rev) { clock.today() }
    val currentTime = remember(rev) { clock.nowTime().withSecond(0).withNano(0) }
    val isForcedRisk = remember(rev) { clock.forcedEveningRisk }
    val dayOffset = remember(rev) { clock.dayOffset }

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
                text = "DEBUG TOOLING",
                style = StreakType.titleMd,
                color = StreakPalette.Error
            )
            McButton(
                text = "CLOSE",
                onClick = onClose,
                style = McButtonStyle.DARK,
                compact = true
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Clock Shifting Panel
            McStonePanel(modifier = Modifier.fillMaxWidth()) {
                Text("CLOCK ABSTRACTION", style = StreakType.headlineMd, color = StreakPalette.OnSurfaceStone)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "today = $currentDate | time = $currentTime | offset = ${dayOffset}d",
                    style = StreakType.labelSm,
                    color = StreakPalette.PrimaryDeep
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    McButton(
                        text = "-1D",
                        onClick = {
                            clock.shiftDays(-1)
                            repository.notifyClockChanged()
                            status = "shifted -1 day -> ${clock.today()}"
                        },
                        style = McButtonStyle.SLOT,
                        compact = true,
                        modifier = Modifier.weight(1f)
                    )
                    McButton(
                        text = "+1D",
                        onClick = {
                            clock.shiftDays(1)
                            repository.notifyClockChanged()
                            status = "shifted +1 day -> ${clock.today()}"
                        },
                        style = McButtonStyle.PRIMARY,
                        compact = true,
                        modifier = Modifier.weight(1f)
                    )
                    McButton(
                        text = "+7D",
                        onClick = {
                            clock.shiftDays(7)
                            repository.notifyClockChanged()
                            status = "shifted +7 days -> ${clock.today()}"
                        },
                        style = McButtonStyle.PRIMARY,
                        compact = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    McButton(
                        text = "09:00",
                        onClick = {
                            clock.overrideTimeOfDay = LocalTime.of(9, 0)
                            repository.notifyClockChanged()
                            status = "time set to 09:00"
                        },
                        style = McButtonStyle.SLOT,
                        compact = true,
                        modifier = Modifier.weight(1f)
                    )
                    McButton(
                        text = "20:30",
                        onClick = {
                            clock.overrideTimeOfDay = LocalTime.of(20, 30)
                            repository.notifyClockChanged()
                            status = "time set to 20:30 (evening)"
                        },
                        style = McButtonStyle.DARK,
                        compact = true,
                        modifier = Modifier.weight(1f)
                    )
                    McButton(
                        text = "RESET",
                        onClick = {
                            clock.reset()
                            repository.notifyClockChanged()
                            status = "clock reset to system time"
                        },
                        style = McButtonStyle.DANGER,
                        compact = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // State Simulators
            McStonePanel(modifier = Modifier.fillMaxWidth()) {
                Text("STATE SIMULATORS", style = StreakType.headlineMd, color = StreakPalette.OnSurfaceStone)
                Spacer(modifier = Modifier.height(8.dp))
                McButton(
                    text = if (isForcedRisk) "EVENING RISK: FORCED ON" else "FORCE EVENING AT RISK",
                    onClick = {
                        clock.forcedEveningRisk = !clock.forcedEveningRisk
                        repository.notifyClockChanged()
                        status = "forcedEveningRisk = ${clock.forcedEveningRisk}"
                    },
                    style = if (isForcedRisk) McButtonStyle.DANGER else McButtonStyle.DARK,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                McButton(
                    text = "SIMULATE BROKEN STREAK (RESPAWN)",
                    onClick = {
                        scope.launch {
                            repository.simulateBrokenStreakForDebug()
                            status = "simulated 5-day broken streak. close debug to see Respawn."
                        }
                    },
                    style = McButtonStyle.DANGER,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (missed in 1..2) {
                        McButton(
                            text = "TOTEM SAVE X$missed",
                            onClick = {
                                scope.launch {
                                    repository.simulateTotemSaveForDebug(missed)
                                    status = "simulated $missed missed day(s). close debug to see the totem."
                                }
                            },
                            style = McButtonStyle.PRIMARY,
                            compact = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                McButton(
                    text = "REPLAY ONBOARDING",
                    onClick = {
                        repository.prefs.setOnboardingCompleted(false)
                        onTriggerOnboarding()
                    },
                    style = McButtonStyle.SLOT,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Notification Triggers (wired to real NotificationHelper in Stage 5)
            McStonePanel(modifier = Modifier.fillMaxWidth()) {
                Text("NOTIFICATIONS", style = StreakType.headlineMd, color = StreakPalette.OnSurfaceStone)
                Spacer(modifier = Modifier.height(8.dp))
                McButton(
                    text = "FIRE DAILY REMINDER NOW",
                    onClick = {
                        val hook = DebugNotificationHooks.fireDailyNow
                        if (hook != null) {
                            hook()
                            status = "fired daily reminder notification"
                        } else {
                            status = "daily notification hook activates in stage 5"
                        }
                    },
                    style = McButtonStyle.PRIMARY,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                McButton(
                    text = "FIRE EVENING NUDGE NOW",
                    onClick = {
                        val hook = DebugNotificationHooks.fireEveningNow
                        if (hook != null) {
                            hook()
                            status = "fired evening nudge notification"
                        } else {
                            status = "evening nudge hook activates in stage 5"
                        }
                    },
                    style = McButtonStyle.DARK,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (status != null) {
                Text(
                    text = status!!,
                    style = StreakType.labelSm,
                    color = StreakPalette.Xp
                )
            }
        }
    }
}
