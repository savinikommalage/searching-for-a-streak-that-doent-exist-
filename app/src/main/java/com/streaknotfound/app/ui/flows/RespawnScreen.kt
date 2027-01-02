package com.streaknotfound.app.ui.flows

import android.graphics.Paint
import android.view.HapticFeedbackConstants
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.streaknotfound.app.designsystem.FxAnchors
import com.streaknotfound.app.designsystem.FxColors
import com.streaknotfound.app.designsystem.FxRun
import com.streaknotfound.app.designsystem.FxSound
import com.streaknotfound.app.designsystem.LocalFxSounds
import com.streaknotfound.app.designsystem.MascotSprite
import com.streaknotfound.app.designsystem.McButton
import com.streaknotfound.app.designsystem.McButtonStyle
import com.streaknotfound.app.designsystem.McStonePanel
import com.streaknotfound.app.designsystem.RgbSplitText
import com.streaknotfound.app.designsystem.SpeechBubble
import com.streaknotfound.app.designsystem.SpeechBubbleVariant
import com.streaknotfound.app.designsystem.SpeechTailPosition
import com.streaknotfound.app.designsystem.StreakPalette
import com.streaknotfound.app.designsystem.StreakThemeDefaults
import com.streaknotfound.app.designsystem.StreakType
import com.streaknotfound.app.designsystem.drawBurst
import com.streaknotfound.app.designsystem.drawCreeper
import com.streaknotfound.app.designsystem.drawPixelText
import com.streaknotfound.app.designsystem.easeOut
import com.streaknotfound.app.designsystem.hump
import com.streaknotfound.app.designsystem.jitter
import com.streaknotfound.app.designsystem.noise
import com.streaknotfound.app.designsystem.overshoot
import com.streaknotfound.app.designsystem.progress
import com.streaknotfound.app.designsystem.rememberMotionEnabled
import com.streaknotfound.app.designsystem.rememberPixelPaint
import com.streaknotfound.app.domain.model.MascotId
import com.streaknotfound.app.domain.model.MascotPose
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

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
    val view = LocalView.current
    val sounds = LocalFxSounds.current
    val motion = rememberMotionEnabled()
    val paint = rememberPixelPaint()
    val anchors = remember { FxAnchors() }
    val creeper = remember { FxRun().apply { if (motion) arm() } }
    var played by rememberSaveable { mutableStateOf(!motion) }
    val creeperJob = remember { mutableStateOf<Job?>(null) }
    LaunchedEffect(Unit) {
        if (played) {
            creeper.stop()
        } else {
            creeperJob.value = launch {
                var hiss = 0
                val cues = listOf(
                    HISS to { hiss = sounds?.play(FxSound.HISS) ?: 0 },
                    BOOM to {
                        sounds?.play(FxSound.EXPLODE)
                        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                        Unit
                    }
                )
                try {
                    creeper.play(2.5f, cues)
                } finally {
                    sounds?.stop(hiss)
                }
            }
            played = true
        }
    }
    val playing by remember { derivedStateOf { creeper.active } }
    val exploded by remember { derivedStateOf { !creeper.active || creeper.time >= BOOM } }
    val slumped by remember { derivedStateOf { !creeper.active || creeper.time >= BOOM + 0.1f } }
    fun after(from: Float, to: Float): Float =
        if (creeper.active) progress(creeper.time - BOOM, from, to) else 1f

    Column(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned(anchors::placeLayer)
            .drawWithContent {
                drawContent()
                if (creeper.active) drawCreeperScene(paint, creeper.time, anchors.rect("old"))
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = playing,
                onClickLabel = "skip"
            ) { creeperJob.value?.cancel() }
            .graphicsLayer()
            .background(colors.background)
            .graphicsLayer {
                if (creeper.active && creeper.time >= BOOM) {
                    val calm = 1f - after(0f, 0.3f)
                    translationX = jitter(creeper.time, 40f, 7f * calm).dp.toPx()
                    translationY = jitter(creeper.time + 9f, 40f, 5f * calm).dp.toPx()
                }
            }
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
                Row(
                    modifier = Modifier.clearAndSetSemantics { contentDescription = "$previousStreak to 0" }
                ) {
                    val oldNumber = Modifier.onGloballyPositioned { anchors.place("old", it) }
                    if (exploded) {
                        Text(
                            text = "$previousStreak",
                            style = StreakType.displayMobile,
                            color = colors.outlineMuted,
                            modifier = oldNumber.graphicsLayer { alpha = after(0.25f, 0.45f) }
                        )
                    } else {
                        RgbSplitText(
                            text = "$previousStreak",
                            style = StreakType.displayMobile,
                            color = colors.onBackground,
                            modifier = oldNumber.graphicsLayer {
                                if (creeper.time > 1f) translationX = jitter(creeper.time, 30f, 2f).dp.toPx()
                            }
                        )
                    }
                    Text(
                        text = " -> ",
                        style = StreakType.displayMobile,
                        color = colors.outlineMuted,
                        modifier = Modifier.graphicsLayer { alpha = after(0.3f, 0.4f) }
                    )
                    Text(
                        text = "0",
                        style = StreakType.displayMobile,
                        color = colors.outlineMuted,
                        modifier = Modifier.graphicsLayer {
                            val fall = after(0.35f, 0.57f)
                            alpha = if (fall > 0f) 1f else 0f
                            transformOrigin = TransformOrigin(0.5f, 1f)
                            translationY = -60.dp.toPx() * (1f - fall * fall)
                            scaleY = 1f - 0.3f * hump(after(0.57f, 0.7f))
                        }
                    )
                }
                Text(
                    text = "STREAK NOT FOUND",
                    style = StreakType.labelSm,
                    color = colors.outlineMuted,
                    modifier = Modifier.graphicsLayer { alpha = after(0.55f, 0.65f) }
                )
            }

            SpeechBubble(
                text = "you respawned. keep inventory is on.",
                variant = SpeechBubbleVariant.MULTILINE,
                tail = SpeechTailPosition.BOTTOM_CENTER,
                modifier = Modifier.graphicsLayer {
                    val scale = overshoot(after(0.65f, 0.9f))
                    scaleX = scale
                    scaleY = scale
                }
            )

            MascotSprite(
                mascot = MascotId.MAIN,
                pose = if (slumped) MascotPose.SLUMPED else MascotPose.IDLE,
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

private const val HISS = 0.85f
private const val BOOM = 1.35f

private fun DrawScope.drawCreeperScene(paint: Paint, t: Float, old: Rect?) {
    if (old == null) return
    val dp = density
    if (t < BOOM) {
        val walk = progress(t, 0.1f, 0.8f)
        val unit = 3.2f * dp
        val startX = -28f * dp
        val stopX = old.left - 24f * dp
        val step = if (walk < 1f) abs(sin(t * 16f)) * 3f * dp else 0f
        val hiss = progress(t, HISS, BOOM)
        val feet = Offset(startX + (stopX - startX) * walk, old.bottom - step)
        val swell = 1f + 0.3f * hiss * hiss
        scale(swell, swell, pivot = feet) {
            drawCreeper(feet, unit, white = hiss > 0f && (t * 16f).toInt() % 2 == 1)
        }
        if (hiss > 0.05f) {
            drawPixelText(
                paint, "tsss", Offset(feet.x, feet.y - 18f * unit * swell - 12f * dp),
                10f * dp, StreakPalette.OutlineMuted
            )
        }
        return
    }
    val age = t - BOOM
    if (age < 0.1f) drawRect(Color.White.copy(alpha = 0.5f * (1f - age / 0.1f)))
    val center = Offset(old.left, old.top + 10f * dp)
    for (i in 0 until 20) {
        val out = easeOut(progress(age, 0f, 0.5f + 0.3f * noise(i.toFloat())))
        if (out >= 1f) continue
        val angle = noise(i.toFloat()) * 6.283f
        val side = (14f + 16f * noise(i + 0.5f)) * (1f - out) * dp
        drawRect(
            color = listOf(Color.White, StreakPalette.SurfaceStone, StreakPalette.OutlineMuted)[i % 3],
            topLeft = Offset(
                center.x + cos(angle) * 80f * out * dp - side / 2f,
                center.y + sin(angle) * 60f * out * dp - side / 2f
            ),
            size = Size(side, side)
        )
    }
    drawBurst(age, center, FxColors.Creeper, 46, speed = 330f, life = 1.1f, size = 8f, spread = 40f)
}
