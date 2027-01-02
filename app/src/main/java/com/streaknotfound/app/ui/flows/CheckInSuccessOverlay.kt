package com.streaknotfound.app.ui.flows

import android.graphics.Paint
import android.view.HapticFeedbackConstants
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import com.streaknotfound.app.designsystem.FxAnchors
import com.streaknotfound.app.designsystem.FxColors
import com.streaknotfound.app.designsystem.FxRun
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
import com.streaknotfound.app.designsystem.drawBurst
import com.streaknotfound.app.designsystem.drawPixelText
import com.streaknotfound.app.designsystem.hump
import com.streaknotfound.app.designsystem.jitter
import com.streaknotfound.app.designsystem.progress
import com.streaknotfound.app.designsystem.rememberMotionEnabled
import com.streaknotfound.app.designsystem.rememberPixelPaint
import com.streaknotfound.app.designsystem.smooth
import com.streaknotfound.app.domain.XpAnimation
import com.streaknotfound.app.domain.XpFrame
import com.streaknotfound.app.domain.model.MascotId
import com.streaknotfound.app.domain.model.MascotPose
import com.streaknotfound.app.domain.model.XpProgress
import kotlin.math.min
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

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
    val view = LocalView.current
    val motion = rememberMotionEnabled()
    val paint = rememberPixelPaint()
    val anchors = remember { FxAnchors() }
    val intro = remember { FxRun().apply { if (motion) arm() } }
    var played by rememberSaveable { mutableStateOf(!motion) }
    val introJob = remember { mutableStateOf<Job?>(null) }
    LaunchedEffect(Unit) {
        if (played) {
            intro.stop()
        } else {
            introJob.value = launch {
                intro.play(1.5f, listOf(0.36f to { view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS); Unit }))
            }
            played = true
        }
    }
    val playing by remember { derivedStateOf { intro.active } }
    val reveal = Modifier.graphicsLayer { alpha = if (intro.active) progress(intro.time, 0.6f, 0.8f) else 1f }
    val xp by remember(xpProgress, xpEarned) {
        derivedStateOf {
            if (intro.active) {
                XpAnimation.frame(xpProgress.totalXp - xpEarned, xpProgress.totalXp, intro.time - 0.85f)
            } else {
                XpFrame(xpProgress)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned(anchors::placeLayer)
            .drawWithContent {
                drawContent()
                if (intro.active) drawGiantNumber(paint, streakCount, intro.time, anchors.rect("number"))
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = playing,
                onClickLabel = "skip"
            ) { introJob.value?.cancel() }
            .graphicsLayer()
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
                tail = SpeechTailPosition.BOTTOM_CENTER,
                modifier = reveal
            )

            // Celebrating Mascot + Floating Pixel XP Orbs
            Box(
                modifier = reveal.size(width = 180.dp, height = 160.dp),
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
                modifier = reveal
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
                    Row {
                        RgbSplitText(
                            text = "STREAK: ",
                            style = StreakType.headlineMd,
                            color = colors.onCard
                        )
                        RgbSplitText(
                            text = "$streakCount",
                            style = StreakType.headlineMd,
                            color = colors.onCard,
                            modifier = Modifier
                                .onGloballyPositioned { anchors.place("number", it) }
                                .graphicsLayer {
                                    if (intro.active) {
                                        alpha = if (intro.time < LANDED) 0f else 1f
                                        val scale = 1f + 0.5f * hump(progress(intro.time, LANDED, 1.1f))
                                        scaleX = scale
                                        scaleY = scale
                                    }
                                }
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "LVL ${xp.progress.level}",
                        style = StreakType.labelMd,
                        color = StreakPalette.Xp
                    )
                    Text(
                        text = "${xp.progress.xpInLevel} / ${xp.progress.xpForNextLevel} XP",
                        style = StreakType.labelSm,
                        color = colors.outlineMuted
                    )
                }
                SegmentedPixelBar(
                    filledSegments = xp.progress.filledSegments,
                    filledColor = if (xp.flash) Color.White else StreakPalette.Xp,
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

private const val LANDED = 0.85f

private fun DrawScope.drawGiantNumber(paint: Paint, streak: Int, t: Float, target: Rect?) {
    if (t < LANDED && target != null) {
        val before = t < 0.22f
        val label = if (before) "${streak - 1}" else "$streak"
        val fit = min(1f, 2.6f / label.length)
        val fall = progress(t, 0.22f, 0.36f)
        val zoom = if (before) 1f else 2.4f - 1.4f * fall * fall
        val move = smooth(progress(t, 0.62f, LANDED))
        val big = 130f * fit
        val shake = if (t > 0.36f && t < 0.5f) jitter(t, 40f, 5f).dp.toPx() else 0f
        val start = Offset(size.width / 2f, size.height * 0.46f)
        drawPixelText(
            paint = paint,
            text = label,
            center = start + (target.center - start) * move + Offset(shake, 0f),
            textSize = ((big + (15f - big) * move) * zoom).dp.toPx(),
            color = if (before) StreakPalette.OutlineMuted else StreakPalette.Xp,
            shadow = (if (before) 4f else 5f * (1f - move)).dp.toPx()
        )
    }
    drawBurst(
        t - 0.36f, Offset(size.width / 2f, size.height * 0.46f), FxColors.Slam, 40,
        speed = 300f, life = 0.6f, size = 9f, spread = 160f
    )
}
