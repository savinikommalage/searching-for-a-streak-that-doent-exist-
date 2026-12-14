package com.streaknotfound.app.ui.flows

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.streaknotfound.app.designsystem.MascotSprite
import com.streaknotfound.app.designsystem.McButton
import com.streaknotfound.app.designsystem.McButtonStyle
import com.streaknotfound.app.designsystem.McStonePanel
import com.streaknotfound.app.designsystem.SpeechBubble
import com.streaknotfound.app.designsystem.SpeechBubbleVariant
import com.streaknotfound.app.designsystem.SpeechTailPosition
import com.streaknotfound.app.designsystem.StreakPalette
import com.streaknotfound.app.designsystem.StreakThemeDefaults
import com.streaknotfound.app.designsystem.StreakType
import com.streaknotfound.app.domain.model.MascotId
import com.streaknotfound.app.domain.model.MascotPose

@Composable
fun RespawnScreen(
    previousStreak: Int,
    courseCount: Int,
    docCount: Int,
    kpiCount: Int,
    onGoAgain: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = StreakThemeDefaults.colors

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "STREAK BROKEN",
                style = StreakType.labelSm,
                color = StreakPalette.Redstone
            )
            Text(
                text = "keepInventory = true",
                style = StreakType.labelSm,
                color = StreakPalette.Xp
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$previousStreak -> 0",
                    style = StreakType.displayMobile,
                    color = colors.outlineMuted
                )
                Text(
                    text = "STREAK NOT FOUND",
                    style = StreakType.labelSm,
                    color = colors.outlineMuted
                )
            }

            SpeechBubble(
                text = "you respawned. keep inventory is on.",
                variant = SpeechBubbleVariant.MULTILINE,
                tail = SpeechTailPosition.BOTTOM_CENTER
            )

            MascotSprite(
                mascot = MascotId.MAIN,
                pose = MascotPose.SLUMPED,
                modifier = Modifier.size(width = 96.dp, height = 128.dp),
                shadowOffset = 4.dp
            )

            McStonePanel(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "INVENTORY INTACT:",
                    style = StreakType.labelSm,
                    color = StreakPalette.OnSurfaceStone
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$courseCount courses, $docCount docs, and $kpiCount monthly kpis are still right where you left them.",
                    style = StreakType.bodyMd,
                    color = StreakPalette.OnSurfaceStone
                )
            }
        }

        McButton(
            text = "GO AGAIN",
            onClick = onGoAgain,
            style = McButtonStyle.PRIMARY,
            textStyle = StreakType.headlineMd,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
