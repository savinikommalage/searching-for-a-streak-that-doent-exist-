package com.streaknotfound.app.ui.achievements

import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.streaknotfound.app.data.repository.TrackerRepository
import com.streaknotfound.app.designsystem.CrewBanner
import com.streaknotfound.app.designsystem.FlipText
import com.streaknotfound.app.designsystem.FxColors
import com.streaknotfound.app.designsystem.FxRun
import com.streaknotfound.app.designsystem.FxSound
import com.streaknotfound.app.designsystem.LocalFxSounds
import com.streaknotfound.app.designsystem.McStonePanel
import com.streaknotfound.app.designsystem.PixelItemIcon
import com.streaknotfound.app.designsystem.StreakPalette
import com.streaknotfound.app.designsystem.StreakThemeDefaults
import com.streaknotfound.app.designsystem.StreakType
import com.streaknotfound.app.designsystem.drawBurst
import com.streaknotfound.app.designsystem.drawGlow
import com.streaknotfound.app.designsystem.easeOut
import com.streaknotfound.app.designsystem.flipScale
import com.streaknotfound.app.designsystem.hump
import com.streaknotfound.app.designsystem.mcPanel
import com.streaknotfound.app.designsystem.mcToastFrame
import com.streaknotfound.app.designsystem.progress
import com.streaknotfound.app.designsystem.rememberMotionEnabled
import com.streaknotfound.app.domain.model.AchievementId
import com.streaknotfound.app.domain.model.MascotId
import com.streaknotfound.app.domain.model.MascotPose
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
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

    val sounds = LocalFxSounds.current
    val motion = rememberMotionEnabled()
    val seenAtOpen = remember { repository.prefs.current.badgesSeenUntilMillis }
    val fresh = remember(unlocks) {
        if (!motion) emptyList() else unlocks.filter { it.unlockedAtMillis > seenAtOpen }
            .mapNotNull { AchievementId.fromName(it.achievementId) }
            .sorted()
    }
    val reveal = remember { FxRun() }
    var revealed by remember { mutableStateOf(false) }
    val intoView = remember { BringIntoViewRequester() }
    LaunchedEffect(unlocks) {
        val newest = unlocks.maxOfOrNull { it.unlockedAtMillis } ?: return@LaunchedEffect
        if (newest > repository.prefs.current.badgesSeenUntilMillis) repository.prefs.setBadgesSeenUntil(newest)
    }
    LaunchedEffect(fresh) {
        if (fresh.isEmpty() || revealed) return@LaunchedEffect
        selected = fresh.last()
        reveal.arm()
        // in its own job, since dragging the list cancels the scroll
        launch { intoView.bringIntoView() }.join()
        val cues = List(fresh.size) { i -> i * STAGGER + 0.85f to { sounds?.play(FxSound.ORB); Unit } }
        reveal.play((fresh.size - 1) * STAGGER + 1.6f, cues)
        revealed = true
    }
    fun revealTime(adv: AchievementId): Float = when {
        revealed || adv !in fresh -> REVEAL_DONE
        else -> reveal.time.coerceAtLeast(0f) - fresh.indexOf(adv) * STAGGER
    }
    val lastTime = { fresh.lastOrNull()?.let(::revealTime) ?: REVEAL_DONE }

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
                FlipText(
                    old = "${unlockedSet.size - if (revealed) 0 else fresh.size} / ${AchievementId.entries.size}",
                    new = "${unlockedSet.size} / ${AchievementId.entries.size}",
                    style = StreakType.labelSm,
                    color = StreakPalette.Xp,
                    flip = { progress(lastTime(), 1.05f, 1.3f) }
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
            val selectedRevealed by remember(fresh) { derivedStateOf { revealTime(selected) >= 1.15f } }
            val selectedUnlocked = selected in unlockedSet && selectedRevealed
            McStonePanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawWithContent {
                        drawContent()
                        drawGlow(Rect(Offset.Zero, size), progress(revealTime(selected), 1.15f, 1.5f))
                    },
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
                AdvancementRow(
                    adv = adv,
                    unlocked = adv in unlockedSet,
                    selected = adv == selected,
                    onClick = { selected = adv },
                    modifier = if (adv == fresh.lastOrNull()) Modifier.bringIntoViewRequester(intoView) else Modifier,
                    time = { revealTime(adv) }
                )
            }
        }
    }
}

private const val STAGGER = 0.35f
private const val REVEAL_DONE = 9f
private const val FLIP = 0.55f

@Composable
private fun AdvancementRow(
    adv: AchievementId,
    unlocked: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    time: () -> Float
) {
    val now by rememberUpdatedState(time)
    val sweeping by remember { derivedStateOf { now() < FLIP + 0.6f } }
    val iconShown by remember { derivedStateOf { now() >= FLIP + 0.15f } }
    val textLit by remember { derivedStateOf { now() >= FLIP + 0.3f } }
    val animating by remember { derivedStateOf { now() < 1.6f } }

    val frame = when {
        unlocked && sweeping -> Modifier.drawBehind {
            drawRect(StreakPalette.SurfaceSlot)
            drawRect(StreakPalette.SurfaceDark, size = Size(size.width * progress(now(), FLIP + 0.15f, FLIP + 0.6f), size.height))
            val line = 2.dp.toPx()
            drawRect(
                StreakPalette.Primary,
                Offset(line / 2f, line / 2f),
                Size(size.width - line, size.height - line),
                style = Stroke(line)
            )
        }
        unlocked -> Modifier.mcToastFrame(
            backgroundColor = StreakPalette.SurfaceDark,
            borderColor = if (selected) StreakPalette.Xp else StreakPalette.Primary
        )
        else -> Modifier
            .background(StreakPalette.SurfaceSlot)
            .border(
                width = 2.dp,
                color = if (selected) StreakPalette.Primary else StreakPalette.Outline
            )
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .zIndex(if (unlocked && animating) 1f else 0f)
            .drawWithContent {
                drawContent()
                if (unlocked && now() < 1.6f) drawUnlock(now())
            }
            .graphicsLayer {
                val t = now()
                if (unlocked && t > 0.25f && t < FLIP) {
                    translationX = if ((t * 28f).toInt() % 2 == 1) 3.dp.toPx() else -3.dp.toPx()
                }
            }
            .then(frame)
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .graphicsLayer {
                    val t = now()
                    if (unlocked && t < 1.15f) {
                        val p = progress(t, FLIP, FLIP + 0.3f)
                        val grow = if (p < 0.5f) 1f + 0.4f * p else 1f + 0.35f * hump(progress(t, FLIP + 0.15f, 1.15f))
                        scaleX = flipScale(p) * grow
                        scaleY = grow
                    }
                }
                .background(if (unlocked && iconShown) StreakPalette.Primary else StreakPalette.SurfaceSlot)
                .border(2.dp, StreakPalette.Outline),
            contentAlignment = Alignment.Center
        ) {
            if (unlocked && iconShown) {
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
                color = if (unlocked && textLit) StreakPalette.OnSurfaceDark else StreakPalette.OnSurfaceSlot
            )
            Text(
                text = adv.description,
                style = StreakType.bodyMd,
                color = if (unlocked && textLit) StreakPalette.OutlineMuted else StreakPalette.OnSurfaceSlot
            )
        }
        if (unlocked) {
            Text(
                text = "DONE",
                style = StreakType.labelSm,
                color = StreakPalette.Xp,
                modifier = Modifier.graphicsLayer {
                    val scale = 2.2f - 1.2f * easeOut(progress(now(), 1.05f, 1.25f))
                    alpha = progress(now(), 1.05f, 1.1f)
                    scaleX = scale
                    scaleY = scale
                }
            )
        }
    }
}

private fun DrawScope.drawUnlock(t: Float) {
    val icon = Offset(29.dp.toPx(), size.height / 2f)
    drawBurst(t - FLIP - 0.15f, icon, FxColors.Badge, 22, speed = 210f, life = 0.7f, spread = 30f)
    val p = progress(t, 0.95f, 1.35f)
    if (p <= 0f || p >= 1f) return
    val dp = density
    val x = -60f * dp + (size.width + 120f * dp) * p
    clipRect {
        for ((from, width) in listOf(0f to 26f, 34f to 8f)) {
            val left = x + from * dp
            val shine = Path().apply {
                moveTo(left, 0f)
                lineTo(left + width * dp, 0f)
                lineTo(left + (width - 24f) * dp, size.height)
                lineTo(left - 24f * dp, size.height)
                close()
            }
            drawPath(shine, Color.White.copy(alpha = 0.5f))
        }
    }
}
