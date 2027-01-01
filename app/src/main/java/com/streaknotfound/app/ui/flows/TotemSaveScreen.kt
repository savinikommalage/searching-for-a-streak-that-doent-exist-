package com.streaknotfound.app.ui.flows

import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Typeface
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.provider.Settings
import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.content.res.ResourcesCompat
import com.streaknotfound.app.R
import com.streaknotfound.app.designsystem.McButton
import com.streaknotfound.app.designsystem.McButtonStyle
import com.streaknotfound.app.designsystem.StreakPalette
import com.streaknotfound.app.designsystem.StreakType
import com.streaknotfound.app.designsystem.TotemSprite
import com.streaknotfound.app.domain.model.HeatmapDay
import com.streaknotfound.app.domain.model.HeatmapDayStatus
import java.time.LocalDate
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

private const val LAUNCH = 0.5f
private const val TOTEM_SECONDS = 2f
private const val REPAIR = 2.45f
private const val HEAL = 3.05f
private const val TEXT_AT = 3.55f
private const val BUTTON_AT = 3.95f
private const val END = 4.7f

private const val SCENE_W = 360f
private const val SCENE_H = 760f
private const val CENTER = SCENE_W / 2f
private const val TILE = 42f

private val Cracked = Color(0xFF8E8E99)
private val GoldLight = Color(0xFFFFF3B0)
private val Gold = Color(0xFFD4AF37)

@Composable
fun TotemSaveScreen(
    streak: Int,
    newSaves: Set<LocalDate>,
    totemsLeft: Int,
    week: List<HeatmapDay>,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val scene = remember(streak) {
        TotemScene(
            typeface = ResourcesCompat.getFont(context, R.font.silkscreen_regular) ?: Typeface.MONOSPACE,
            number = streak.toString()
        )
    }
    var time by rememberSaveable { mutableFloatStateOf(0f) }
    val showButton by remember { derivedStateOf { time >= BUTTON_AT } }
    val repaired by remember { derivedStateOf { time >= REPAIR } }

    val player = remember {
        if (time > 0f) return@remember null
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        runCatching {
            MediaPlayer.create(context, R.raw.totem_save, attributes, AudioManager.AUDIO_SESSION_ID_GENERATE)
        }.getOrNull()
    }
    DisposableEffect(player) {
        onDispose { player?.release() }
    }

    fun skip() {
        time = END
        player?.let { runCatching { it.pause() } }
    }

    LaunchedEffect(Unit) {
        val animationsOff = Settings.Global.getFloat(
            context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f
        ) == 0f
        if (animationsOff) {
            skip()
            return@LaunchedEffect
        }
        player?.start()
        var last = withFrameNanos { it }
        while (time < END) {
            val now = withFrameNanos { it }
            time += ((now - last) / 1_000_000_000f).coerceAtMost(0.05f)
            last = now
        }
    }
    LaunchedEffect(repaired) {
        if (repaired) view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
    }
    BackHandler { if (showButton) onContinue() else skip() }

    val used = if (newSaves.size > 1) "${newSaves.size} TOTEMS USED." else "TOTEM USED."
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(StreakPalette.Surface)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = !showButton,
                onClickLabel = "skip",
                onClick = ::skip
            )
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .semantics { contentDescription = "$used Your $streak day streak survived." }
        ) {
            val fit = min(size.width / SCENE_W, size.height / SCENE_H)
            val t = time
            withTransform({
                translate((size.width - SCENE_W * fit) / 2f, (size.height - SCENE_H * fit) / 2f)
                scale(fit, fit, Offset.Zero)
            }) {
                with(scene) { draw(t, used, newSaves, totemsLeft, week) }
            }
        }
        if (showButton) {
            McButton(
                text = "CONTINUE",
                onClick = onContinue,
                style = McButtonStyle.PRIMARY,
                textStyle = StreakType.headlineMd,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(20.dp)
            )
        }
    }
}

private fun progress(t: Float, from: Float, to: Float): Float = ((t - from) / (to - from)).coerceIn(0f, 1f)
private fun easeOut(x: Float): Float = 1f - (1f - x).pow(3)
private fun easeInOut(x: Float): Float = if (x < 0.5f) 4f * x.pow(3) else 1f - (-2f * x + 2f).pow(3) / 2f
private fun pulse(t: Float, at: Float, amount: Float): Float =
    if (t < at) 1f else 1f + amount * (1f - easeOut(progress(t, at, at + 0.3f)))
private fun shake(t: Float, until: Float, amount: Float): Float =
    if (t < until) (sin(t * 75f) * amount * (1f - progress(t, 0f, until))).roundToInt().toFloat() else 0f

private class TotemScene(typeface: Typeface, number: String) {

    private class Particle(
        val delay: Float, val vx: Float, val vy: Float, val size: Float, val life: Float, val color: Color
    )

    private class Block(val x: Float, val y: Float, val side: Float, val color: Color)
    private class Edge(
        val x0: Float, val y0: Float, val x1: Float, val y1: Float, val nx: Float, val ny: Float, val color: Color
    )

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.typeface = typeface
        textAlign = Paint.Align.CENTER
    }
    private val facePaint = Paint().apply { isFilterBitmap = false }
    private val face: Bitmap = Bitmap.createBitmap(TotemSprite.SIZE, TotemSprite.SIZE, Bitmap.Config.ARGB_8888).apply {
        for (r in 0 until TotemSprite.SIZE) for (c in 0 until TotemSprite.SIZE) {
            TotemSprite.colorAt(r, c)?.let { setPixel(c, r, it.toArgb()) }
        }
    }
    private val edges: List<Edge> = buildEdges()
    private val blocks: List<Block> = buildBlocks(typeface, number)
    private val smallScale = if (number.length > 3) 0.7f else if (number.length > 2) 0.95f else 1.15f
    private val bigScale = if (number.length > 3) 0.85f else if (number.length > 2) 1.15f else 1.5f

    private val swingX = Random.nextFloat() * 2f - 1f
    private val swingY = Random.nextFloat() * 2f - 1f
    private val matrix = Matrix()

    // a quarter yellow and the rest green, same as the game
    private val particles: List<Particle> = List(150) {
        val angle = Random.nextFloat() * 2f * PI.toFloat()
        val speed = sqrt(Random.nextFloat()) * 620f
        val yellow = Random.nextFloat() < 0.25f
        Particle(
            delay = Random.nextFloat() * 1.5f,
            vx = cos(angle) * speed,
            vy = sin(angle) * speed - 120f,
            size = 2f + Random.nextInt(5),
            life = 0.9f + Random.nextFloat() * 0.9f,
            color = if (yellow) {
                Color(0.6f + Random.nextFloat() * 0.2f, 0.6f + Random.nextFloat() * 0.3f, Random.nextFloat() * 0.2f)
            } else {
                Color(0.1f + Random.nextFloat() * 0.2f, 0.4f + Random.nextFloat() * 0.3f, Random.nextFloat() * 0.2f)
            }
        )
    }

    fun DrawScope.draw(t: Float, used: String, newSaves: Set<LocalDate>, totemsLeft: Int, week: List<HeatmapDay>) {
        val settle = easeInOut(progress(t, HEAL + 0.1f, HEAL + 0.5f))
        val rowY = 400f + settle * 40f
        val rowX = CENTER - 3.5f * 48f + 3f
        val target = week.indexOfLast { it.date in newSaves }.coerceAtLeast(0)
        val targetX = rowX + target * 48f + TILE / 2f

        text(if (t < HEAL) "YOU MISSED A DAY" else "STREAK FOUND", 90f, 17f, if (t < HEAL) StreakPalette.Redstone else StreakPalette.Xp)
        drawSlots(t, totemsLeft, newSaves.size)
        drawNumber(t, settle)

        week.forEachIndexed { i, day ->
            val isNewSave = day.date in newSaves
            val wave = REPAIR + 0.1f + abs(target - i) * 0.06f
            val hop = if (!isNewSave && day.status == HeatmapDayStatus.DONE) {
                sin(progress(t, wave, wave + 0.25f) * PI.toFloat()) * 12f
            } else 0f
            val side = TILE * if (isNewSave) pulse(t, REPAIR, 0.55f) else 1f
            val x = rowX + i * 48f + (TILE - side) / 2f + if (isNewSave) shake(t, 0.5f, 3f) else 0f
            drawTile(x, rowY - side / 2f - hop, side, if (isNewSave && t < REPAIR) HeatmapDayStatus.MISSED else day.status)
            val labelColor = when {
                !isNewSave -> Cracked
                t >= REPAIR -> Gold
                else -> StreakPalette.Redstone
            }
            text(day.date.dayOfWeek.name.take(1), rowY + 38f, 12f, labelColor, rowX + i * 48f + TILE / 2f, shadow = false)
        }

        val slide = easeInOut(progress(t, 2.05f, REPAIR))
        drawTotem(t, CENTER + (targetX - CENTER) * slide, 390f + 10f * slide)
        drawRing(t, REPAIR, targetX, rowY, 15f, 120f)
        drawSparks(t, targetX)
        drawRing(t, HEAL, CENTER, 200f, 20f, 200f)

        if (t >= TEXT_AT) {
            val p = progress(t, TEXT_AT, TEXT_AT + 0.2f)
            val drop = (1f - easeOut(p)) * 14f
            text(used, 566f + drop, 22f, GoldLight.copy(alpha = p))
            text("streak survived.", 596f + drop, 17f, Color(0xFFEAEAEF).copy(alpha = p))
        }
    }

    private fun DrawScope.text(
        value: String, y: Float, size: Float, color: Color, x: Float = CENTER, shadow: Boolean = true
    ) {
        textPaint.textSize = size
        val baseline = y - (textPaint.ascent() + textPaint.descent()) / 2f
        val canvas = drawContext.canvas.nativeCanvas
        if (shadow) {
            textPaint.color = Color.Black.copy(alpha = color.alpha).toArgb()
            canvas.drawText(value, x + 2f, baseline + 2f, textPaint)
        }
        textPaint.color = color.toArgb()
        canvas.drawText(value, x, baseline, textPaint)
    }

    private fun DrawScope.drawSprite(x: Float, y: Float, side: Float, alpha: Float = 1f) {
        val u = side / TotemSprite.SIZE
        for (r in TotemSprite.sprite.rects) {
            drawRect(r.color, Offset(x + r.x * u, y + r.y * u), Size(u + 0.2f, u + 0.2f), alpha)
        }
    }

    private fun DrawScope.drawSlots(t: Float, left: Int, used: Int) {
        val alpha = 1f - progress(t, 2.1f, 2.4f)
        if (alpha <= 0f) return
        text("TOTEMS", 610f, 14f, Cracked.copy(alpha = alpha), shadow = false)
        val before = (left + used).coerceAtMost(2)
        for (i in 0..1) {
            val x = CENTER - 58f + i * 64f
            drawRect(Color(0xFF26262C), Offset(x, 630f), Size(52f, 52f), alpha)
            drawRect(Color(0xFF373737), Offset(x, 630f), Size(52f, 52f), alpha, Stroke(3f))
            val filled = i < if (t < LAUNCH) before else left.coerceAtMost(before)
            if (i < before) drawSprite(x + 5f, 635f, 42f, if (filled) alpha else alpha * 0.13f)
        }
    }

    private fun DrawScope.drawNumber(t: Float, settle: Float) {
        val scale = (smallScale + (bigScale - smallScale) * settle) * pulse(t, HEAL, 0.3f)
        val cx = CENTER + shake(t, 0.5f, 4f)
        val cy = 200f + settle * 50f
        val spread = progress(t, HEAL, HEAL + 0.4f)
        val gap = 6f * progress(t, 0f, 0.08f) * (1f - progress(t, HEAL - 0.1f, HEAL))
        val side = 6f * scale + 0.35f
        for (shadow in listOf(true, false)) {
            for (b in blocks) {
                val reach = hypot(b.x + 3f, b.y + 3f) / 130f
                val length = hypot(b.x, b.y).coerceAtLeast(1f)
                val kick = if (spread > 0f && spread < 1f) {
                    sin(PI.toFloat() * ((spread - reach * 0.4f) * 1.7f).coerceIn(0f, 1f)) * 14f
                } else 0f
                val x = cx + b.x * scale + b.side * gap + b.x / length * kick
                val y = cy + b.y * scale + b.side * gap * 0.7f + b.y / length * kick
                if (shadow) {
                    drawRect(Color.Black, Offset(x + 4f * scale, y + 4f * scale), Size(side, side))
                } else {
                    val healed = spread > 0f && spread >= reach.coerceAtMost(1.2f) * 0.8f
                    drawRect(if (healed) b.color else Cracked, Offset(x, y), Size(side, side))
                }
            }
        }
    }

    private fun DrawScope.drawTile(x: Float, y: Float, side: Float, status: HeatmapDayStatus) {
        val u = side / 8f
        val frame = when (status) {
            HeatmapDayStatus.TODAY_PENDING, HeatmapDayStatus.TODAY_DONE -> StreakPalette.PrimaryGlow
            HeatmapDayStatus.SAVED -> GoldLight
            else -> Color(0xFF373737)
        }
        when (status) {
            HeatmapDayStatus.DONE, HeatmapDayStatus.TODAY_DONE -> {
                drawRect(StreakPalette.Grass, Offset(x, y), Size(side, side))
                drawRect(StreakPalette.Xp, Offset(x, y), Size(side, u * 2f))
            }
            HeatmapDayStatus.SAVED -> {
                drawRect(Gold, Offset(x, y), Size(side, side))
                drawRect(GoldLight, Offset(x, y), Size(side, u * 1.5f))
                drawSprite(x + side * 0.11f, y + side * 0.14f, side * 0.78f)
            }
            HeatmapDayStatus.MISSED -> {
                drawRect(StreakPalette.Dirt, Offset(x, y), Size(side, side))
                for (i in 2..5) {
                    drawRect(StreakPalette.DirtCrack, Offset(x + i * u, y + i * u), Size(u * 1.3f, u * 1.3f))
                }
            }
            HeatmapDayStatus.TODAY_PENDING -> {
                drawRect(Color(0xFF26262C), Offset(x, y), Size(side, side))
                text("?", y + side / 2f, 18f, StreakPalette.PrimaryGlow, x + side / 2f, shadow = false)
            }
        }
        drawRect(frame, Offset(x + 1f, y + 1f), Size(side - 2f, side - 2f), style = Stroke(2f))
    }

    private fun DrawScope.drawDiamond(x: Float, y: Float, radius: Int, color: Color) {
        val u = 3f
        val px = (x / u).roundToInt() * u
        val py = (y / u).roundToInt() * u
        for (row in -radius + 1 until radius) {
            val half = radius - abs(row)
            drawRect(color, Offset(px - (half - 0.5f) * u, py + row * u), Size((2 * half - 1) * u, u))
        }
    }

    private fun DrawScope.drawParticles(t: Float, cx: Float, cy: Float, behind: Boolean) {
        particles.forEachIndexed { i, p ->
            val age = t - LAUNCH - p.delay
            if ((i % 3 == 0) != behind || age < 0f || age > p.life) return@forEachIndexed
            val travel = (1f - exp(-3.4f * age)) / 3.4f
            val radius = ceil(p.size * (1f - 0.8f * age / p.life)).toInt().coerceAtLeast(1)
            drawDiamond(cx + p.vx * travel, cy + p.vy * travel + 95f * age * age, radius, p.color)
        }
    }

    private fun DrawScope.drawRing(t: Float, at: Float, cx: Float, cy: Float, from: Float, to: Float) {
        val p = progress(t, at, at + 0.45f)
        if (p <= 0f || p >= 1f) return
        val radius = from + (to - from) * easeOut(p)
        for (i in 0 until 28) {
            val a = i / 28f * 2f * PI.toFloat()
            drawDiamond(
                cx + cos(a) * radius, cy + sin(a) * radius,
                if (p < 0.5f) 2 else 1, if (i % 2 == 1) GoldLight else StreakPalette.Xp
            )
        }
    }

    private fun DrawScope.drawSparks(t: Float, fromX: Float) {
        for (i in 0 until 26) {
            val p = particles[i]
            val u = progress(t, REPAIR + 0.12f + i * 0.009f, REPAIR + 0.5f + i * 0.009f)
            if (u <= 0f || u >= 1f) continue
            val e = u * u * (3f - 2f * u)
            val arc = sin(u * PI.toFloat())
            drawDiamond(
                fromX + (CENTER - fromX) * e + p.vx * 0.13f * arc,
                400f - 200f * e + p.vy * 0.09f * arc,
                if (i % 3 == 0) 3 else 2, if (i % 2 == 1) GoldLight else StreakPalette.Xp
            )
        }
    }

    private fun DrawScope.drawTotem(t: Float, cx: Float, cy: Float) {
        drawParticles(t, cx, cy, behind = true)
        val f = (t - LAUNCH) / TOTEM_SECONDS
        if (f in 0f..0.999f) drawSlab(f, cx, cy)
        drawParticles(t, cx, cy, behind = false)
    }

    // the curve minecraft uses for its item activation, f runs 0 to 1 over 40 ticks
    private fun DrawScope.drawSlab(f: Float, cx: Float, cy: Float) {
        val k = (10.25f * f.pow(5) - 24.95f * f.pow(4) + 25.5f * f.pow(3) - 13.8f * f * f + 4f * f) * PI.toFloat()
        val swing = abs(sin(k * 2f))
        val scale = (50f + 175f * sin(k)) / 225f * 300f
        val x = cx + swingX * 90f * swing
        val y = cy + swingY * 150f * swing
        val yaw = (900f * abs(sin(k)) + 180f) * PI.toFloat() / 180f
        val tilt = 6f * cos(f * 8f) * PI.toFloat() / 180f
        val cosY = cos(yaw)
        val sinY = sin(yaw)
        val cosT = cos(tilt)
        val sinT = sin(tilt)

        fun screen(px: Float, py: Float, pz: Float): Offset {
            val x1 = px * cosT - py * sinT
            val y1 = px * sinT + py * cosT
            val y2 = y1 * cosT - pz * sinT
            val z2 = y1 * sinT + pz * cosT
            return Offset(x + (x1 * cosY + z2 * sinY) * scale, y + y2 * scale)
        }

        fun depth(px: Float, py: Float, pz: Float): Float {
            val x1 = px * cosT - py * sinT
            val y1 = px * sinT + py * cosT
            return -x1 * sinY + (y1 * sinT + pz * cosT) * cosY
        }

        val half = 0.5f / TotemSprite.SIZE
        for (e in edges) {
            if (depth(e.nx, e.ny, 0f) <= 0.0001f) continue
            val a = screen(e.x0, e.y0, -half)
            val b = screen(e.x1, e.y1, -half)
            val c = screen(e.x1, e.y1, half)
            val d = screen(e.x0, e.y0, half)
            val path = Path().apply {
                moveTo(a.x, a.y)
                lineTo(b.x, b.y)
                lineTo(c.x, c.y)
                lineTo(d.x, d.y)
                close()
            }
            drawPath(path, e.color)
            drawPath(path, e.color, style = Stroke(0.4f))
        }

        val front = if (depth(0f, 0f, 1f) > 0f) half else -half
        val origin = screen(-0.5f, -0.5f, front)
        val right = screen(0.5f, -0.5f, front)
        val down = screen(-0.5f, 0.5f, front)
        val n = TotemSprite.SIZE.toFloat()
        matrix.setValues(
            floatArrayOf(
                (right.x - origin.x) / n, (down.x - origin.x) / n, origin.x,
                (right.y - origin.y) / n, (down.y - origin.y) / n, origin.y,
                0f, 0f, 1f
            )
        )
        val canvas = drawContext.canvas.nativeCanvas
        canvas.save()
        canvas.concat(matrix)
        canvas.drawBitmap(face, 0f, 0f, facePaint)
        canvas.restore()
    }

    private fun buildEdges(): List<Edge> {
        val u = 1f / TotemSprite.SIZE
        val result = ArrayList<Edge>()
        for (r in 0 until TotemSprite.SIZE) for (c in 0 until TotemSprite.SIZE) {
            val base = TotemSprite.colorAt(r, c) ?: continue
            val color = Color(base.red * 0.7f, base.green * 0.7f, base.blue * 0.7f)
            val x = c * u - 0.5f
            val y = r * u - 0.5f
            if (TotemSprite.colorAt(r, c - 1) == null) result += Edge(x, y, x, y + u, -1f, 0f, color)
            if (TotemSprite.colorAt(r, c + 1) == null) result += Edge(x + u, y, x + u, y + u, 1f, 0f, color)
            if (TotemSprite.colorAt(r - 1, c) == null) result += Edge(x, y, x + u, y, 0f, -1f, color)
            if (TotemSprite.colorAt(r + 1, c) == null) result += Edge(x, y + u, x + u, y + u, 0f, 1f, color)
        }
        return result
    }

    // samples the font into 6px squares so the number can crack and heal block by block
    private fun buildBlocks(typeface: Typeface, number: String): List<Block> {
        val cols = 24 * number.length.coerceAtLeast(2)
        val rows = 22
        val width = cols * 6
        val bitmap = Bitmap.createBitmap(width, rows * 6, Bitmap.Config.ARGB_8888)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = typeface
            textSize = 96f
            textAlign = Paint.Align.CENTER
        }
        val baseline = rows * 3f - (paint.ascent() + paint.descent()) / 2f
        android.graphics.Canvas(bitmap).drawText(number, width / 2f, baseline, paint)
        val cells = ArrayList<Pair<Int, Int>>()
        for (r in 0 until rows) for (c in 0 until cols) {
            if (bitmap.getPixel(c * 6 + 3, r * 6 + 3) ushr 24 > 127) cells += r to c
        }
        bitmap.recycle()
        if (cells.isEmpty()) return emptyList()
        val top = cells.minOf { it.first }
        val height = cells.maxOf { it.first } + 1 - top
        val crack = floatArrayOf(26f, 18f, 10f, 2f, -4f, -12f, -20f, -28f)
        return cells.map { (r, c) ->
            val x = c * 6f - width / 2f
            val v = (r - top) / height.toFloat()
            Block(
                x = x,
                y = (r - top - height / 2f) * 6f,
                side = if (x + 3f < crack[(v * 8).toInt().coerceIn(0, 7)]) -1f else 1f,
                color = if (v < 0.42f) GoldLight else Gold
            )
        }
    }
}
