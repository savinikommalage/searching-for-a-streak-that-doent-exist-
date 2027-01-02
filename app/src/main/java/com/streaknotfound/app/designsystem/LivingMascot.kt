package com.streaknotfound.app.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.streaknotfound.app.domain.model.MascotId
import com.streaknotfound.app.domain.model.MascotPose
import kotlinx.coroutines.delay
import kotlin.math.floor
import kotlin.math.sin

// ten units per sprite pixel, so faces can move by less than a pixel
private const val FINE = 10

private class Moods(pose: MascotPose) {
    val still = fine(MascotSprites.get(MascotId.MAIN, pose))
    val breath = still.edit { rects -> rects.map { if (it.y < 21 * FINE) it.copy(y = it.y + FINE / 2) else it } }
    val blink = still.edit { rects ->
        rects.map {
            if (it.isEye()) it.copy(x = if (it.x > 10 * FINE) it.x - FINE else it.x, y = 8 * FINE, w = 2 * FINE, h = FINE)
            else it
        }
    }
    val lookLeft = still.edit { scared(it, 0) }
    val lookRight = still.edit { scared(it, FINE) }

    private fun fine(s: PixelSprite) = PixelSprite(
        s.width * FINE,
        s.height * FINE,
        s.rects.map { PixelRect(it.x * FINE, it.y * FINE, it.w * FINE, it.h * FINE, it.color) }
    )

    private fun PixelSprite.edit(change: (List<PixelRect>) -> List<PixelRect>) = copy(rects = change(rects))

    private fun PixelRect.isEye() = y == 7 * FINE && w == FINE && h == 2 * FINE

    private fun PixelRect.isMouth() = y == 9 * FINE && w == 4 * FINE && h == FINE

    private fun scared(rects: List<PixelRect>, look: Int) = rects.flatMap {
        when {
            it.isEye() -> {
                val x = if (it.x > 10 * FINE) 140 else 80
                listOf(PixelRect(x, 66, 20, 24, Color.White), PixelRect(x + look, 72, 10, 14, it.color))
            }
            it.isMouth() -> listOf(100 to 96, 110 to 91, 120 to 96, 130 to 91).map { (x, y) -> PixelRect(x, y, 10, 6, it.color) }
            else -> listOf(it)
        }
    }
}

private val idleMoods by lazy { Moods(MascotPose.IDLE) }
private val cheerMoods by lazy { Moods(MascotPose.CELEBRATING) }

@Composable
fun LivingMascot(
    cheering: Boolean,
    modifier: Modifier = Modifier,
    nervous: Boolean = false,
    dance: FxRun? = null,
    wake: FxRun? = null,
    shadowOffset: Dp = 3.dp
) {
    val motion = rememberMotionEnabled()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var clock by remember { mutableFloatStateOf(0f) }
    if (motion) {
        LaunchedEffect(nervous, lifecycle) {
            val step = if (nervous) 40L else 70L
            lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                while (true) {
                    delay(step)
                    clock = (clock + step / 1000f) % 3_600f
                }
            }
        }
    }

    val sprite by remember(cheering, nervous, motion, dance) {
        derivedStateOf {
            val beat = dance?.let { danceBeat(it.time) }
            val moods = if (beat?.let { it.toInt() != 4 } ?: cheering) cheerMoods else idleMoods
            val loop = clock % 4f
            when {
                beat != null || !motion -> moods.still
                nervous -> if (floor(clock / 0.55f).toInt() % 2 == 1) moods.lookRight else moods.lookLeft
                loop in 1.1f..1.24f || loop in 3f..3.14f -> moods.blink
                sin(clock * 3.2f) > 0f -> moods.breath
                else -> moods.still
            }
        }
    }

    Canvas(
        modifier = modifier
            .drawBehind {
                if (wake != null && wake.active) drawBed(wake.time)
            }
            .graphicsLayer {
                transformOrigin = TransformOrigin(0.5f, 1f)
                val beat = dance?.let { danceBeat(it.time) }
                if (beat != null) {
                    val side = if (beat.toInt() % 2 == 1) 1f else -1f
                    val hop = beat - floor(beat)
                    translationX = side * 5.dp.toPx()
                    translationY = -12.dp.toPx() * 4f * hop * (1f - hop)
                    rotationZ = side * 7f
                }
                if (wake != null && wake.active) {
                    val p = easeOut(progress(wake.time, 1.05f, 1.35f))
                    alpha = if (p > 0f) 1f else 0f
                    translationY = -20.dp.toPx() * hump(p)
                    scaleY = 0.5f + 0.5f * p
                }
                if (nervous && motion && clock % 1.1f < 0.35f) {
                    translationX = if (floor(clock * 24f).toInt() % 2 == 1) 1.dp.toPx() else -1.dp.toPx()
                }
            }
    ) {
        drawPixelSprite(sprite, shadowOffset.toPx())
        if (nervous && motion) drawSweat((clock % 1.25f) / 1.25f)
    }
}

private fun danceBeat(t: Float): Float? = if (t > 0.25f && t < 1.5f) (t - 0.25f) / 0.25f else null

private fun DrawScope.drawSweat(p: Float) {
    val u = size.width / 62f
    val x = 49f * u
    val y = (15f + 22f * p * p) * u
    val fade = if (p > 0.8f) (1f - p) * 5f else 1f
    val water = Color(0xFF62C8FF).copy(alpha = fade)
    drawRect(water, Offset(x, y), Size(3.5f * u, 6f * u))
    drawRect(water, Offset(x - 1.2f * u, y + 2.4f * u), Size(6f * u, 3.6f * u))
    drawRect(Color.White.copy(alpha = fade), Offset(x, y + 3f * u), Size(1.5f * u, 1.5f * u))
}

private fun DrawScope.drawBed(t: Float) {
    val fade = progress(t, 0f, 0.1f) * (1f - progress(t, 1.3f, 1.55f))
    if (fade <= 0f) return
    val u = size.width / 62f
    val left = -8f
    val top = 60f
    fun block(color: Long, x: Float, y: Float, w: Float, h: Float) =
        drawRect(Color(color).copy(alpha = fade), Offset((left + x) * u, (top + y) * u), Size(w * u, h * u))

    block(0xFF6B4423, 0f, 10f, 80f, 6f)
    block(0xFF4A2E16, 2f, 16f, 6f, 7f)
    block(0xFF4A2E16, 72f, 16f, 6f, 7f)
    block(0xFFF2F2F5, 0f, -2f, 24f, 12f)
    if (t < 1.05f) {
        block(0xFF3B312B, 2f, -20f, 20f, 5f)
        block(0xFF7B2FBE, 2f, -15f, 20f, 4f)
        block(0xFFE6C3A5, 2f, -11f, 20f, 13f)
        val open = t > 0.75f && t !in 0.9f..0.97f
        if (open) {
            block(0xFF141418, 6f, -9f, 3f, 5f)
            block(0xFF141418, 15f, -9f, 3f, 5f)
        } else {
            block(0xFF141418, 5f, -6f, 5f, 2f)
            block(0xFF141418, 14f, -6f, 5f, 2f)
        }
    }
    block(0xFFB3261E, 22f, -4f, 58f, 15f)
    block(0xFFD32F2F, 22f, -4f, 58f, 8f)
    block(0xFFFFFFFF, 22f, -4f, 7f, 15f)
    for (i in 0 until 3) {
        val age = t - i * 0.22f
        if (age <= 0f || age >= 0.7f || t >= 0.85f) continue
        val side = 6f + 2f * i
        drawZ((left + 20f + age * 22f + i * 5f) * u, (top - 30f - age * 32f) * u, side * u, 1f - age / 0.7f)
    }
}

private fun DrawScope.drawZ(x: Float, y: Float, side: Float, alpha: Float) {
    val u = side / 4f
    val color = Color(0xFFFFFFFF).copy(alpha = alpha)
    drawRect(color, Offset(x, y), Size(side, u))
    drawRect(color, Offset(x + 2f * u, y + u), Size(u, u))
    drawRect(color, Offset(x + u, y + 2f * u), Size(u, u))
    drawRect(color, Offset(x, y + 3f * u), Size(side, u))
}
