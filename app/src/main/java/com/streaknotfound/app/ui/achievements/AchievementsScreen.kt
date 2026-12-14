package com.streaknotfound.app.ui.achievements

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.streaknotfound.app.data.repository.TrackerRepository
import com.streaknotfound.app.designsystem.CrewBanner
import com.streaknotfound.app.designsystem.McStonePanel
import com.streaknotfound.app.designsystem.PixelItemIcon
import com.streaknotfound.app.designsystem.StreakPalette
import com.streaknotfound.app.designsystem.StreakThemeDefaults
import com.streaknotfound.app.designsystem.StreakType
import com.streaknotfound.app.designsystem.mcPanel
import com.streaknotfound.app.designsystem.mcToastFrame
import com.streaknotfound.app.domain.model.AchievementId
import com.streaknotfound.app.domain.model.MascotId
import com.streaknotfound.app.domain.model.MascotPose

@Composable
fun AchievementsScreen(
    repository: TrackerRepository,
    modifier: Modifier = Modifier
) {
    val colors = StreakThemeDefaults.colors
    val unlocks by repository.achievementUnlocks.collectAsStateWithLifecycle(initialValue = emptyList())
    val unlockedSet = remember(unlocks) {
        unlocks.mapNotNull { AchievementId.fromName(it.achievementId) }.toSet()
    }
    var selected by remember {
        mutableStateOf(
            AchievementId.entries.lastOrNull { it in unlockedSet } ?: AchievementId.TAKING_INVENTORY
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        // Header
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
                color = StreakPalette.OnSurfaceStone
            )
            Box(
                modifier = Modifier
                    .background(StreakPalette.SurfaceDark)
                    .border(2.dp, StreakPalette.Outline)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "${unlockedSet.size} / ${AchievementId.entries.size}",
                    style = StreakType.labelSm,
                    color = StreakPalette.Xp
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CrewBanner(
                mascot = MascotId.WEMBU,
                pose = if (unlockedSet.isNotEmpty()) MascotPose.CELEBRATING else MascotPose.IDLE,
                line = if (unlockedSet.isNotEmpty()) {
                    "wembu: built different tbh"
                } else {
                    "wembu: log one thing to open inventory"
                }
            )

            // Selected Advancement Detail Card
            val selectedUnlocked = selected in unlockedSet
            McStonePanel(
                modifier = Modifier.fillMaxWidth(),
                goldFrame = selectedUnlocked
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (selectedUnlocked) "ADVANCEMENT UNLOCKED" else "ADVANCEMENT LOCKED",
                        style = StreakType.labelSm,
                        color = if (selectedUnlocked) StreakPalette.PrimaryDeep else StreakPalette.Outline
                    )
                    Text(
                        text = "+${selected.xpReward} XP",
                        style = StreakType.labelSm,
                        color = StreakPalette.OnSurfaceStone
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = selected.title,
                    style = StreakType.headlineMd,
                    color = StreakPalette.OnSurfaceStone
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = selected.description,
                    style = StreakType.bodyMd,
                    color = StreakPalette.OnSurfaceStone
                )
            }

            Text(
                text = "ADVANCEMENTS",
                style = StreakType.headlineMd,
                color = colors.onBackground
            )

            AchievementId.entries.forEach { adv ->
                val isUnlocked = adv in unlockedSet
                val rowMod = if (isUnlocked) {
                    Modifier
                        .fillMaxWidth()
                        .mcToastFrame(
                            backgroundColor = StreakPalette.SurfaceDark,
                            borderColor = if (adv == selected) StreakPalette.Xp else StreakPalette.Primary
                        )
                } else {
                    Modifier
                        .fillMaxWidth()
                        .background(StreakPalette.SurfaceSlot)
                        .border(
                            width = 2.dp,
                            color = if (adv == selected) StreakPalette.Primary else StreakPalette.Outline
                        )
                }

                Row(
                    modifier = rowMod
                        .clickable { selected = adv }
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(if (isUnlocked) StreakPalette.Primary else StreakPalette.SurfaceSlot)
                            .border(2.dp, StreakPalette.Outline),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isUnlocked) {
                            PixelItemIcon(icon = adv.icon, modifier = Modifier.size(24.dp))
                        } else {
                            Text(
                                text = "?",
                                style = StreakType.labelMd,
                                color = StreakPalette.OnSurfaceSlot
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = adv.title,
                            style = StreakType.titleMd,
                            color = if (isUnlocked) StreakPalette.OnSurfaceDark else StreakPalette.OnSurfaceSlot
                        )
                        Text(
                            text = adv.description,
                            style = StreakType.bodyMd,
                            color = if (isUnlocked) StreakPalette.OutlineMuted else StreakPalette.OnSurfaceSlot
                        )
                    }
                    if (isUnlocked) {
                        Text(
                            text = "DONE",
                            style = StreakType.labelSm,
                            color = StreakPalette.Xp
                        )
                    }
                }
            }
        }
    }
}
