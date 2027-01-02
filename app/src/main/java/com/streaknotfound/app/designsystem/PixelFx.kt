package com.streaknotfound.app.designsystem

import android.graphics.Paint
import android.graphics.Typeface
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.res.ResourcesCompat
import com.streaknotfound.app.R
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

private const val TAU = (2 * PI).toFloat()

fun progress(t: Float, from: Float, to: Float): Float = ((t - from) / (to - from)).coerceIn(0f, 1f)

fun easeOut(p: Float): Float = 1f - (1f - p).pow(3)

fun smooth(p: Float): Float = p * p * (3f - 2f * p)

fun overshoot(p: Float): Float = when {
    p <= 0f -> 0f
    p >= 1f -> 1f
    else -> 1f + 2.7f * (p - 1f).pow(3) + 1.7f * (p - 1f).pow(2)
}

// rises to 1 in the middle and returns to 0
fun hump(p: Float): Float = sin(PI.toFloat() * p)

// fixed per index, so a particle keeps its path from frame to frame
fun noise(seed: Float): Float {
    val x = sin(seed * 127.1 + 3.7) * 43758.5453
    return (x - floor(x)).toFloat()
}

fun jitter(t: Float, rate: Float, amount: Float): Float =
    ((noise(floor(t * rate)) - 0.5f) * 2f * amount).roundToInt().toFloat()

@Stable
class FxRun {
    var time by mutableFloatStateOf(IDLE)
        private set

    val active: Boolean get() = time >= 0f

    fun arm() {
        time = 0f
    }

    fun stop() {
        time = IDLE
    }

    suspend fun play(seconds: Float, cues: List<Pair<Float, () -> Unit>> = emptyList()) {
        try {
            time = 0f
            val start = withFrameNanos { it }
            var fired = 0
            while (time < seconds) {
                withFrameNanos { time = (it - start) / 1_000_000_000f }
                while (fired < cues.size && time >= cues[fired].first) cues[fired++].second()
            }
        } finally {
            time = IDLE
        }
    }

    private companion object {
        const val IDLE = -1f
    }
}

suspend fun awaitUncovered(covered: () -> Boolean) {
    withTimeoutOrNull(1_500) { snapshotFlow(covered).first { it } }
    snapshotFlow(covered).first { !it }
}

@Composable
fun rememberMotionEnabled(): Boolean {
    val resolver = LocalContext.current.contentResolver
    return remember { Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) != 0f }
}

@Composable
fun rememberPixelPaint(): Paint {
    val context = LocalContext.current
    return remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = ResourcesCompat.getFont(context, R.font.silkscreen_regular) ?: Typeface.MONOSPACE
            textAlign = Paint.Align.CENTER
        }
    }
}

class FxAnchors {
    private val spots = HashMap<String, LayoutCoordinates>()
    private var layer: LayoutCoordinates? = null

    fun place(key: String, coordinates: LayoutCoordinates) {
        spots[key] = coordinates
    }

    fun placeLayer(coordinates: LayoutCoordinates) {
        layer = coordinates
    }

    fun rect(key: String): Rect? {
        val root = layer?.takeIf { it.isAttached } ?: return null
        val spot = spots[key]?.takeIf { it.isAttached } ?: return null
        return root.localBoundingBoxOf(spot, clipBounds = false)
    }
}

object FxColors {
    val Stone = listOf(StreakPalette.SurfaceSlot, StreakPalette.SurfaceStone, StreakPalette.BevelDark, Color.White)
    val Level = listOf(StreakPalette.Xp, Color.White, StreakPalette.PrimaryGlow, StreakPalette.GoldLight)
    val Party = listOf(StreakPalette.GoldBase, StreakPalette.GoldLight, StreakPalette.Xp, StreakPalette.PrimaryGlow)
    val Slam = listOf(StreakPalette.Xp, Color.White, StreakPalette.Redstone, StreakPalette.PrimaryGlow)
    val Badge = listOf(Color(0xFF62EDE4), Color.White, StreakPalette.PrimaryGlow, StreakPalette.Xp)
    val Soil = listOf(StreakPalette.Dirt, StreakPalette.DirtCrack, StreakPalette.Xp)
    val CreeperLight = Color(0xFF6CC857)
    val CreeperDark = Color(0xFF4FAE3C)
    val Creeper = listOf(CreeperLight, CreeperDark, StreakPalette.OnSurface, StreakPalette.Redstone)
}

fun DrawScope.drawBurst(
    t: Float,
    center: Offset,
    colors: List<Color>,
    count: Int,
    speed: Float = 190f,
    life: Float = 0.5f,
    size: Float = 5f,
    spread: Float = 24f,
    seed: Int = 0
) {
    if (t < 0f || t > life) return
    val gravity = 900f
    for (i in 0 until count) {
        val s = (i + seed * 50).toFloat()
        val lasts = life * (0.6f + 0.4f * noise(s + 0.3f))
        if (t > lasts) continue
        val angle = noise(s) * TAU
        val v = speed * (0.35f + 0.65f * noise(s + 0.5f))
        val shrink = 1f - progress(t, lasts * 0.6f, lasts) * 0.7f
        val side = size * (0.6f + 0.7f * noise(s + 0.7f)) * shrink * density
        val x = (noise(s + 0.2f) - 0.5f) * spread + cos(angle) * v * t
        val y = (noise(s + 0.8f) - 0.5f) * spread + (sin(angle) * v - speed * 0.55f) * t + gravity * t * t / 2f
        drawRect(
            color = colors[i % colors.size],
            topLeft = Offset(center.x + x * density - side / 2f, center.y + y * density - side / 2f),
            size = Size(side, side)
        )
    }
}

fun DrawScope.drawCracks(area: Rect, amount: Float) {
    val n = 7
    val u = area.width / n
    for (i in 0 until n * n) {
        val x = i % n
        val y = i / n
        val far = hypot(x - 3f, y - 3f) / (n * 0.7f)
        val onLine = x == y || x + y == n - 1 || noise(i + 0.9f) > 0.72f
        if (onLine && far < amount * (0.7f + 0.6f * noise(i.toFloat()))) {
            drawRect(Color.Black.copy(alpha = 0.66f), Offset(area.left + x * u, area.top + y * u), Size(u, u))
        }
    }
}

fun DrawScope.drawOrb(center: Offset, side: Float) {
    val s = side * density
    val edge = 1.5f * density
    drawRect(StreakPalette.Outline, Offset(center.x - s / 2 - edge, center.y - s / 2 - edge), Size(s + 2 * edge, s + 2 * edge))
    drawRect(StreakPalette.Xp, Offset(center.x - s / 2, center.y - s / 2), Size(s, s))
    drawRect(Color.White, Offset(center.x - s / 4, center.y - s / 4), Size(s / 3, s / 3))
}

fun DrawScope.drawGlow(area: Rect, p: Float) {
    if (p <= 0f || p >= 1f) return
    drawRect(StreakPalette.GoldLight.copy(alpha = (1f - p) * 0.55f), area.topLeft, area.size)
}

fun DrawScope.drawPixelText(
    paint: Paint,
    text: String,
    center: Offset,
    textSize: Float,
    color: Color,
    shadow: Float = 0f
) {
    paint.textSize = textSize
    val baseline = center.y - (paint.ascent() + paint.descent()) / 2f
    val canvas = drawContext.canvas.nativeCanvas
    if (shadow > 0f) {
        paint.color = Color.Black.copy(alpha = color.alpha).toArgb()
        canvas.drawText(text, center.x + shadow, baseline + shadow, paint)
    }
    paint.color = color.toArgb()
    canvas.drawText(text, center.x, baseline, paint)
}

private val CreeperFace = listOf(
    "GGGGGGGG", "GGGGGGGG", "GKKGGKKG", "GKKGGKKG", "GGGKKGGG", "GGKKKKGG", "GGKKKKGG", "GGKGGKGG"
)

fun DrawScope.drawCreeper(feet: Offset, unit: Float, white: Boolean) {
    val left = feet.x - 4f * unit
    val top = feet.y - 18f * unit
    val flash = Color(0xFFF4FFF4)
    CreeperFace.forEachIndexed { row, line ->
        line.forEachIndexed { col, c ->
            val color = when {
                c == 'K' -> Color(0xFF0D1A0D)
                white -> flash
                noise(col * 9f + row) > 0.5f -> FxColors.CreeperDark
                else -> FxColors.CreeperLight
            }
            drawRect(color, Offset(left + col * unit, top + row * unit), Size(unit + 0.5f, unit + 0.5f))
        }
    }
    drawRect(if (white) flash else FxColors.CreeperDark, Offset(left + 1.5f * unit, top + 8f * unit), Size(5f * unit, 7f * unit))
    for (x in listOf(0f, 4.5f)) {
        drawRect(
            if (white) Color(0xFFDFEADF) else Color(0xFF3C8A2E),
            Offset(left + x * unit, top + 15f * unit),
            Size(3.5f * unit, 3f * unit)
        )
    }
}

fun flipScale(p: Float): Float = abs(1f - 2f * p).coerceAtLeast(0.01f)
