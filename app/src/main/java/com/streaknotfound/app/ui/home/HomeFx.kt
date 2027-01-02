package com.streaknotfound.app.ui.home

import android.os.SystemClock
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import com.streaknotfound.app.designsystem.FxAnchors
import com.streaknotfound.app.designsystem.FxColors
import com.streaknotfound.app.designsystem.FxRun
import com.streaknotfound.app.designsystem.FxSound
import com.streaknotfound.app.designsystem.FxSounds
import com.streaknotfound.app.designsystem.LocalFxSounds
import com.streaknotfound.app.designsystem.StreakPalette
import com.streaknotfound.app.designsystem.awaitUncovered
import com.streaknotfound.app.designsystem.drawBurst
import com.streaknotfound.app.designsystem.drawCracks
import com.streaknotfound.app.designsystem.drawGlow
import com.streaknotfound.app.designsystem.drawOrb
import com.streaknotfound.app.designsystem.hump
import com.streaknotfound.app.designsystem.noise
import com.streaknotfound.app.designsystem.overshoot
import com.streaknotfound.app.designsystem.progress
import com.streaknotfound.app.designsystem.rememberMotionEnabled
import com.streaknotfound.app.designsystem.smooth
import com.streaknotfound.app.domain.CheckInChanges
import com.streaknotfound.app.domain.CheckInSnapshot
import com.streaknotfound.app.domain.XpAnimation
import com.streaknotfound.app.domain.XpCalculator
import com.streaknotfound.app.domain.XpFrame
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val BREAK = 0.18f
private const val ORBS_LAND = BREAK + 0.36f
private const val SLOT_COUNT = 9

private class SlotRun(val orbs: Boolean) {
    val run = FxRun()
    var job: Job? = null
}

@Stable
class HomeFx(
    private val scope: CoroutineScope,
    private val view: View,
    private val sounds: FxSounds?,
    private val enabled: Boolean,
    private val covered: State<Boolean>
) {
    val anchors = FxAnchors()
    val wave = FxRun()
    val wake = FxRun()

    private val slots = mutableStateMapOf<Long, SlotRun>()
    private val xpRun = FxRun()
    private var xpJob: Job? = null
    private var waveJob: Job? = null
    private var xpFrom by mutableIntStateOf(0)
    private var xpTo by mutableIntStateOf(0)
    private var xpDelay = 0f
    private var previous: CheckInSnapshot? = null
    private var firstCheckInAt = 0L

    fun onState(state: HomeUiState, fromHome: Boolean) {
        // the view model starts with no slots at all, before the database has answered
        if (!enabled || state.hotbarSlots.isEmpty()) return
        val now = CheckInSnapshot(
            today = state.today,
            checkedInToday = state.streakStats.checkedInToday,
            totalXp = state.xpProgress.totalXp,
            doneById = state.habits.associate { it.streak.id to it.isDoneToday }
        )
        val old = previous
        previous = now
        if (old == null) return
        val changes = CheckInChanges.between(old, now, fromHome)
        changes.unchecked.forEach { id -> slots.remove(id)?.job?.cancel() }
        if (changes.unchecked.isNotEmpty()) waveJob?.cancel()
        changes.checked.forEach { breakSlot(it, orbs = !changes.firstOfDay) }
        if (changes.xpLost) xpJob?.cancel()
        if (changes.firstOfDay) firstCheckInAt = SystemClock.uptimeMillis()
        // badge xp lands a moment later, the success screen counts that up too
        val overlayCounts = SystemClock.uptimeMillis() - firstCheckInAt < 1_000
        if (changes.xpGained && !overlayCounts) {
            fillXp(old.totalXp, now.totalXp, if (changes.checked.isEmpty()) 0f else ORBS_LAND)
        }
        if (changes.allDone) celebrate(afterOverlay = changes.firstOfDay)
    }

    private fun breakSlot(id: Long, orbs: Boolean) {
        slots.remove(id)?.job?.cancel()
        val slot = SlotRun(orbs)
        slot.run.arm()
        slots[id] = slot
        slot.job = scope.launch {
            slot.run.play(1f, listOf(BREAK to { buzz(HapticFeedbackConstants.VIRTUAL_KEY) }))
            if (slots[id] === slot) slots.remove(id)
        }
    }

    private fun fillXp(from: Int, to: Int, wait: Float) {
        if (xpRun.active && xpRun.time < xpDelay) {
            xpTo = to
            return
        }
        xpJob?.cancel()
        xpFrom = from
        xpTo = to
        xpDelay = wait
        val levelUp = XpCalculator.calculateProgress(from).level < XpCalculator.calculateProgress(to).level
        xpJob = scope.launch {
            val cues = buildList {
                add(wait to { sounds?.play(FxSound.ORB); Unit })
                if (levelUp) {
                    add(wait + XpAnimation.LEVEL_UP_AT to {
                        sounds?.play(FxSound.LEVEL_UP)
                        buzz(HapticFeedbackConstants.LONG_PRESS)
                    })
                }
            }
            xpRun.play(wait + 1.1f, cues)
        }
        xpRun.arm()
    }

    private fun celebrate(afterOverlay: Boolean) {
        waveJob?.cancel()
        waveJob = scope.launch {
            if (afterOverlay) awaitUncovered { covered.value } else delay(500)
            sounds?.play(FxSound.LEVEL_UP)
            buzz(HapticFeedbackConstants.LONG_PRESS)
            wave.play(2f)
        }
    }

    suspend fun wakeUp() {
        if (enabled) wake.play(1.7f, listOf(1.05f to { sounds?.play(FxSound.POP); Unit }))
    }

    private fun buzz(kind: Int) {
        view.performHapticFeedback(kind)
    }

    fun slotTime(id: Long?): Float = id?.let { slots[it]?.run?.time } ?: -1f

    fun xpFrame(actual: Int): XpFrame =
        if (xpRun.active) {
            XpAnimation.frame(xpFrom, xpTo, xpRun.time - xpDelay)
        } else {
            XpFrame(XpCalculator.calculateProgress(actual))
        }

    fun levelUpTime(): Float =
        if (xpRun.active && XpCalculator.calculateProgress(xpFrom).level < XpCalculator.calculateProgress(xpTo).level) {
            xpRun.time - xpDelay - XpAnimation.LEVEL_UP_AT
        } else {
            -1f
        }

    fun DrawScope.drawHomeFx() {
        slots.forEach { (id, slot) ->
            val t = slot.run.time
            drawBreak(t, anchors.rect("slot$id"), pieces = 14)
            drawBreak(t, anchors.rect("icon$id"), pieces = 16)
            if (slot.orbs) drawOrbs(t - BREAK, anchors.rect("slot$id"), anchors.rect("xp"))
            anchors.rect("card$id")?.let { drawGlow(it, progress(t, BREAK, 0.5f)) }
        }
        val levelUp = levelUpTime()
        if (levelUp >= 0f) {
            anchors.rect("xp")?.let {
                drawBurst(
                    levelUp, Offset(it.center.x, it.top + 6.dp.toPx()), FxColors.Level, 26,
                    speed = 150f, life = 0.7f, spread = it.width / density
                )
            }
        }
        if (wave.active) drawWave(wave.time)
    }

    private fun DrawScope.drawBreak(t: Float, area: Rect?, pieces: Int) {
        if (area == null || t < 0f) return
        if (t < BREAK) {
            drawCracks(area, progress(t, 0f, BREAK))
        } else {
            drawBurst(
                t - BREAK, area.center, FxColors.Stone, pieces,
                spread = area.width / density * 0.8f, seed = pieces
            )
        }
    }

    private fun DrawScope.drawOrbs(t: Float, from: Rect?, bar: Rect?) {
        if (from == null || bar == null || t < 0f) return
        for (i in 0 until 7) {
            val p = progress(t, i * 0.035f, 0.42f + i * 0.035f)
            if (p <= 0f || p >= 1f) continue
            val e = smooth(p)
            val startX = from.center.x + (noise(i.toFloat()) - 0.5f) * 40.dp.toPx() * hump(p)
            val endX = bar.left + bar.width * (0.45f + 0.5f * noise(i + 0.4f))
            val lift = hump(p) * (20f + 30f * noise(i + 0.6f)).dp.toPx()
            drawOrb(
                Offset(startX + (endX - startX) * e, from.center.y + (bar.center.y - from.center.y) * e - lift),
                6f + 3f * noise(i + 0.2f)
            )
        }
    }

    private fun DrawScope.drawWave(t: Float) {
        for (i in 0 until SLOT_COUNT) {
            val area = anchors.rect("place$i") ?: continue
            val p = progress(t, i * 0.055f, i * 0.055f + 0.28f)
            if (p > 0f && p < 1f) {
                drawRect(
                    StreakPalette.GoldLight.copy(alpha = hump(p) * 0.85f),
                    Offset(area.left, area.top - 9.dp.toPx() * hump(p)),
                    Size(area.width, area.height)
                )
            }
            drawBurst(
                t - i * 0.055f, Offset(area.center.x, area.top), FxColors.Party, 6,
                speed = 230f, life = 0.9f, spread = 16f, seed = i + 2
            )
        }
        previous?.doneById?.keys?.forEachIndexed { i, id ->
            anchors.rect("card$id")?.let { drawGlow(it, progress(t, 0.15f + i * 0.12f, 0.6f + i * 0.12f)) }
        }
    }
}

@Composable
fun rememberHomeFx(covered: Boolean): HomeFx {
    val scope = rememberCoroutineScope()
    val view = LocalView.current
    val sounds = LocalFxSounds.current
    val enabled = rememberMotionEnabled()
    val isCovered = rememberUpdatedState(covered)
    return remember { HomeFx(scope, view, sounds, enabled, isCovered) }
}

fun Modifier.homeFxLayer(fx: HomeFx): Modifier = this
    .onGloballyPositioned(fx.anchors::placeLayer)
    .drawWithContent {
        drawContent()
        clipRect { with(fx) { drawHomeFx() } }
    }
    // keeps the screen cached, so an effect frame does not redraw all of home
    .graphicsLayer()

// stays false until the blocks burst, so the cracks show on the old slot
@Composable
fun HomeFx.shownDone(id: Long?, done: Boolean): Boolean {
    val cracking by remember(id) { derivedStateOf { slotTime(id) in 0f..BREAK } }
    return done && !cracking
}

fun Modifier.fxAnchor(fx: HomeFx, key: String): Modifier =
    onGloballyPositioned { fx.anchors.place(key, it) }

fun Modifier.slotPop(fx: HomeFx, id: Long?, place: Int? = null): Modifier = graphicsLayer {
    val t = fx.slotTime(id)
    val scale = when {
        t < 0f -> 1f
        t < BREAK -> 1f - 0.12f * progress(t, 0f, BREAK)
        else -> 0.6f + 0.4f * overshoot(progress(t, BREAK, 0.46f))
    }
    scaleX = scale
    scaleY = scale
    if (place != null && fx.wave.active) {
        translationY = -9.dp.toPx() * hump(progress(fx.wave.time, place * 0.055f, place * 0.055f + 0.28f))
    }
}

fun Modifier.buttonPop(fx: HomeFx, id: Long): Modifier = graphicsLayer {
    val t = fx.slotTime(id)
    val scale = if (t < BREAK) 1f else 0.9f + 0.1f * overshoot(progress(t, BREAK, 0.42f))
    scaleX = scale
    scaleY = scale
}

fun waveGold(fx: HomeFx, normal: Color): Color =
    if (fx.wave.time > 0.3f && fx.wave.time < 1.4f) StreakPalette.GoldLight else normal
