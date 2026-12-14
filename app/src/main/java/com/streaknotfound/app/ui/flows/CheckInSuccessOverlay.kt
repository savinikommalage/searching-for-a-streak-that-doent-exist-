package com.streaknotfound.app.ui.flows

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import com.streaknotfound.app.designsystem.RgbSplitText
import com.streaknotfound.app.designsystem.SegmentedPixelBar
import com.streaknotfound.app.designsystem.SpeechBubble
import com.streaknotfound.app.designsystem.SpeechBubbleVariant
import com.streaknotfound.app.designsystem.SpeechTailPosition
import com.streaknotfound.app.designsystem.StreakPalette
import com.streaknotfound.app.designsystem.StreakThemeDefaults
import com.streaknotfound.app.designsystem.StreakType
import com.streaknotfound.app.domain.model.MascotId
import com.streaknotfound.app.domain.model.MascotPose
import com.streaknotfound.app.domain.model.XpProgress

@Composable
fun CheckInSuccessOverlay(
    streakCount: Int,
    xpEarned: Int,
    xpProgress: XpProgress,
    bubbleLine: String,
    onContinue: () -> Unit,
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
                text = "PROGRESS LOGGED",
                style = StreakType.labelSm,
                color = StreakPalette.Xp
            )
            Text(
                text = "+$xpEarned XP",
                style = StreakType.labelSm,
                color = StreakPalette.PrimaryGlow
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SpeechBubble(
                text = bubbleLine,
                variant = SpeechBubbleVariant.SHORT,
                tail = SpeechTailPosition.BOTTOM_CENTER
            )

            // Celebrating Mascot + Floating Pixel XP Orbs
            Box(
                modifier = Modifier.size(width = 180.dp, height = 160.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = 16.dp, y = 20.dp)
                        .size(14.dp)
                        .background(StreakPalette.Xp)
                        .border(2.dp, StreakPalette.Outline)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-18).dp, y = 32.dp)
                        .size(10.dp)
                        .background(StreakPalette.Xp)
                        .border(1.dp, StreakPalette.Outline)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-24).dp, y = (-20).dp)
                        .size(14.dp)
                        .background(StreakPalette.PrimaryGlow)
                        .border(2.dp, StreakPalette.Outline)
                )
                MascotSprite(
                    mascot = MascotId.MAIN,
                    pose = MascotPose.CELEBRATING,
                    modifier = Modifier.size(width = 104.dp, height = 136.dp),
                    shadowOffset = 4.dp
                )
            }

            // Streak & XP Bar Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.card)
                    .border(2.dp, colors.outline)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "TODAY'S CHECK-IN",
                        style = StreakType.labelSm,
                        color = colors.outlineMuted
                    )
                    RgbSplitText(
                        text = "STREAK: $streakCount",
                        style = StreakType.headlineMd,
                        color = colors.onCard
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "LVL ${xpProgress.level}",
                        style = StreakType.labelMd,
                        color = StreakPalette.Xp
                    )
                    Text(
                        text = "${xpProgress.xpInLevel} / ${xpProgress.xpForNextLevel} XP",
                        style = StreakType.labelSm,
                        color = colors.outlineMuted
                    )
                }
                SegmentedPixelBar(
                    filledSegments = xpProgress.filledSegments,
                    filledColor = StreakPalette.Xp,
                    barHeight = 14.dp
                )
            }
        }

        Column {
            McButton(
                text = "BACK TO HOME",
                onClick = onContinue,
                style = McButtonStyle.PRIMARY,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}
