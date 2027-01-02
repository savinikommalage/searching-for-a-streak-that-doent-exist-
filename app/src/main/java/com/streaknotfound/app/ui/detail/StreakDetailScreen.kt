package com.streaknotfound.app.ui.detail

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.streaknotfound.app.data.repository.TrackerRepository
import com.streaknotfound.app.data.repository.toDomainEntries
import com.streaknotfound.app.designsystem.FlipText
import com.streaknotfound.app.designsystem.FxColors
import com.streaknotfound.app.designsystem.FxRun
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
import com.streaknotfound.app.designsystem.awaitUncovered
import com.streaknotfound.app.designsystem.drawBurst
import com.streaknotfound.app.designsystem.hump
import com.streaknotfound.app.designsystem.mcPanel
import com.streaknotfound.app.designsystem.noise
import com.streaknotfound.app.designsystem.progress
import com.streaknotfound.app.designsystem.rememberMotionEnabled
import com.streaknotfound.app.domain.StreakCalculator
import com.streaknotfound.app.domain.model.GoalType
import com.streaknotfound.app.domain.model.HeatmapDay
import com.streaknotfound.app.domain.model.HeatmapDayStatus
import com.streaknotfound.app.domain.model.ItemType
import com.streaknotfound.app.domain.model.MascotId
import com.streaknotfound.app.domain.model.MascotPose
import com.streaknotfound.app.domain.model.StreakStats
import java.time.LocalDate
import kotlin.math.ceil
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter

@Composable
fun StreakDetailScreen(
    repository: TrackerRepository,
    modifier: Modifier = Modifier,
    covered: Boolean = false
) {
    val colors = StreakThemeDefaults.colors
    val streaks by repository.streaks.collectAsStateWithLifecycle(initialValue = emptyList())
    val loadedLogs by repository.progressLogs.collectAsStateWithLifecycle(initialValue = null)
    val logs = loadedLogs.orEmpty()
    val scope = rememberCoroutineScope()

    var selectedStreakId by remember { mutableStateOf<Long?>(null) }
    var chunkOffset by remember { mutableIntStateOf(0) } // 0 = latest 28 days, 1 = previous 28d, etc.

    val today = repository.clock.today()
    val domainLogs = remember(logs) { logs.toDomainEntries() }
    val selectedStreak = remember(streaks, selectedStreakId) {
        streaks.firstOrNull { it.id == selectedStreakId }
    }

    val filteredEntries = remember(domainLogs, selectedStreak) {
        if (selectedStreak == null) {
            domainLogs
        } else {
            domainLogs.filter { it.itemType == ItemType.STREAK && it.itemId == selectedStreak.id }
        }
    }
    val activeDates = remember(filteredEntries) { StreakCalculator.activeDatesFromLogs(filteredEntries) }
    val goalType = selectedStreak?.let { GoalType.fromString(it.goalType) } ?: GoalType.DAILY
    val stats = remember(activeDates, today, goalType, selectedStreak) {
        if (goalType == GoalType.WEEKLY && selectedStreak != null) {
            StreakCalculator.calculateWeeklyStreak(activeDates, today, selectedStreak.weeklyTarget)
        } else {
            StreakCalculator.calculateDailyStreak(activeDates, today)
        }
    }

    val chunkEnd = today.minusDays(chunkOffset * 28L)
    val heatmapDays = remember(activeDates, chunkEnd) {
        StreakCalculator.buildHeatmap(activeDates, chunkEnd, days = 28)
    }
    val motion = rememberMotionEnabled()
    val isCovered = rememberUpdatedState(covered)
    val checkedInAnywhere = remember(domainLogs, today) {
        today in StreakCalculator.activeDatesFromLogs(domainLogs)
    }
    val lastSeen = remember { arrayOfNulls<SeenStats>(1) }
    val growth = remember(loadedLogs != null, selectedStreakId, chunkOffset, today, stats) {
        val now = SeenStats(Triple(selectedStreakId, chunkOffset, today), stats, checkedInAnywhere)
        val old = lastSeen[0]
        lastSeen[0] = now.takeIf { loadedLogs != null }
        val justDone = old != null && old.view == now.view &&
            !old.stats.checkedInToday && stats.checkedInToday
        if (motion && justDone) Growth(old!!.stats, behindOverlay = !old.checkedInAnywhere) else null
    }
    LaunchedEffect(growth) {
        if (growth == null) return@LaunchedEffect
        if (growth.behindOverlay) awaitUncovered { isCovered.value }
        growth.run.play(1f)
        growth.finished = true
    }
    val before = growth?.takeIf { !it.finished }
    val rangeLabel = remember(heatmapDays) {
        val fmt = DateTimeFormatter.ofPattern("MMM d")
        if (heatmapDays.isNotEmpty()) {
            "${heatmapDays.first().date.format(fmt)} - ${heatmapDays.last().date.format(fmt)}"
        } else {
            "28d chunk"
        }
    }

    val commentLine = when {
        stats.checkedInToday -> "ok that was kinda w"
        stats.current >= 7 -> "solid grass chunk. dont break it."
        stats.current > 0 -> "one more block keeps the chunk green."
        else -> "mostly dirt right now. tap mark done."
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
                    text = "ProgressLog",
                    style = StreakType.labelSm,
                    color = StreakPalette.PrimaryGlow
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Streak selector chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DetailFilterChip(
                    label = "all activity",
                    selected = selectedStreakId == null,
                    onClick = { selectedStreakId = null }
                )
                streaks.forEach { s ->
                    DetailFilterChip(
                        label = s.name,
                        selected = selectedStreakId == s.id,
                        onClick = { selectedStreakId = s.id }
                    )
                }
            }

            // Title + Goal badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = (selectedStreak?.name ?: "OVERALL STREAK").uppercase(),
                        style = StreakType.headlineLg,
                        color = colors.onBackground
                    )
                    Text(
                        text = if (selectedStreak == null) {
                            "logged via hotbar, courses, docs & kpis"
                        } else if (goalType == GoalType.WEEKLY) {
                            "weekly goal: ${selectedStreak.weeklyTarget}d / week"
                        } else {
                            "daily habit slot"
                        },
                        style = StreakType.bodyMd,
                        color = colors.outlineMuted
                    )
                }
                Box(
                    modifier = Modifier
                        .background(StreakPalette.SurfaceDark)
                        .border(2.dp, StreakPalette.Outline)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = goalType.name,
                        style = StreakType.labelSm,
                        color = StreakPalette.PrimaryGlow
                    )
                }
            }

            // 3 Stat Tiles: CURRENT / BEST / TOTAL
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatTile("CURRENT", stats.current, before?.stats?.current, 0, before?.run, Modifier.weight(1f))
                StatTile("BEST", stats.best, before?.stats?.best, 1, before?.run, Modifier.weight(1f))
                StatTile("TOTAL", stats.totalActiveDays, before?.stats?.totalActiveDays, 2, before?.run, Modifier.weight(1f))
            }

            // Grass / Cracked Dirt Heatmap Card
            McStonePanel(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = rangeLabel.uppercase(),
                        style = StreakType.labelMd,
                        color = StreakPalette.OnSurfaceStone
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(StreakPalette.Grass)
                                .border(1.dp, StreakPalette.Outline)
                        )
                        Text("done", style = StreakType.labelSm, color = StreakPalette.OnSurfaceStone)
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(StreakPalette.Dirt)
                                .border(1.dp, StreakPalette.Outline)
                        )
                        Text("miss", style = StreakType.labelSm, color = StreakPalette.OnSurfaceStone)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                GrassDirtHeatmapGrid(days = heatmapDays, growing = before?.run?.takeIf { chunkOffset == 0 })

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    McButton(
                        text = "< PREV 28D",
                        onClick = { chunkOffset++ },
                        style = McButtonStyle.SLOT,
                        compact = true
                    )
                    McButton(
                        text = "NEXT 28D >",
                        onClick = { if (chunkOffset > 0) chunkOffset-- },
                        style = McButtonStyle.SLOT,
                        enabled = chunkOffset > 0,
                        compact = true
                    )
                }
            }

            // Mark Done button
            McButton(
                text = if (stats.checkedInToday) "CHECKED IN TODAY" else "MARK DONE",
                onClick = {
                    scope.launch {
                        val targetId = selectedStreak?.id ?: streaks.firstOrNull()?.id ?: 0L
                        repository.toggleStreakCheckInToday(targetId)
                    }
                },
                style = if (stats.checkedInToday) McButtonStyle.DARK else McButtonStyle.PRIMARY,
                modifier = Modifier.fillMaxWidth()
            )

            // Pointing Mascot + Comment Bubble
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.card)
                    .border(2.dp, colors.outline)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MascotSprite(
                    mascot = MascotId.MAIN,
                    pose = MascotPose.POINTING,
                    modifier = Modifier.size(width = 48.dp, height = 64.dp),
                    shadowOffset = 3.dp
                )
                SpeechBubble(
                    text = commentLine,
                    variant = SpeechBubbleVariant.MULTILINE,
                    tail = SpeechTailPosition.NONE,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: Int,
    oldValue: Int?,
    order: Int,
    run: FxRun?,
    modifier: Modifier = Modifier
) {
    McStonePanel(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, style = StreakType.labelSm, color = StreakPalette.OnSurfaceStone)
            FlipText(
                old = (oldValue ?: value).toString(),
                new = value.toString(),
                style = StreakType.headlineLg,
                color = StreakPalette.OnSurfaceStone,
                flip = { if (run == null) 1f else progress(run.time, 0.45f + order * 0.06f, 0.75f + order * 0.06f) }
            )
        }
    }
}

@Composable
private fun DetailFilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .background(if (selected) StreakPalette.SurfaceDark else StreakPalette.SurfaceStone)
            .border(2.dp, StreakPalette.Outline)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            style = StreakType.labelSm,
            color = if (selected) StreakPalette.PrimaryGlow else StreakPalette.OnSurfaceStone
        )
    }
}

@Composable
private fun GrassDirtHeatmapGrid(days: List<HeatmapDay>, growing: FxRun?) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(StreakPalette.SurfaceDark)
            .border(2.dp, StreakPalette.Outline)
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        days.chunked(7).forEach { weekRow ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                weekRow.forEach { day ->
                    val cell = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                    HeatmapBlockCell(
                        status = day.status,
                        modifier = if (growing != null && day.status == HeatmapDayStatus.TODAY_DONE) {
                            cell.drawWithContent {
                                if (growing.time < 0.95f) drawGrowingGrass(growing.time.coerceAtLeast(0f)) else drawContent()
                            }
                        } else {
                            cell
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun HeatmapBlockCell(
    status: HeatmapDayStatus,
    modifier: Modifier = Modifier
) {
    when (status) {
        HeatmapDayStatus.TODAY_PENDING -> {
            Box(
                modifier = modifier
                    .background(StreakPalette.SurfaceDark)
                    .border(2.dp, StreakPalette.PrimaryGlow),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "?", style = StreakType.labelSm, color = StreakPalette.PrimaryGlow)
            }
        }

        HeatmapDayStatus.DONE, HeatmapDayStatus.TODAY_DONE -> {
            val border = if (status == HeatmapDayStatus.TODAY_DONE) StreakPalette.PrimaryGlow else StreakPalette.Outline
            val borderW = if (status == HeatmapDayStatus.TODAY_DONE) 2.dp else 1.dp
            Canvas(
                modifier = modifier
                    .background(StreakPalette.Grass)
                    .border(borderW, border)
            ) {
                val lipH = (size.height * 0.24f).coerceAtLeast(3f)
                drawRect(
                    color = StreakPalette.Xp,
                    topLeft = Offset.Zero,
                    size = Size(size.width, lipH)
                )
            }
        }

        HeatmapDayStatus.MISSED -> {
            Canvas(
                modifier = modifier
                    .background(StreakPalette.Dirt)
                    .border(1.dp, StreakPalette.Outline)
            ) {
                val topH = (size.height * 0.16f).coerceAtLeast(2f)
                drawRect(
                    color = StreakPalette.DirtCrack,
                    topLeft = Offset.Zero,
                    size = Size(size.width, topH)
                )
                // Diagonal pixel crack
                val step = size.width / 5f
                for (i in 1..3) {
                    drawRect(
                        color = StreakPalette.DirtCrack,
                        topLeft = Offset(i * step, i * step),
                        size = Size(step, step)
                    )
                }
            }
        }
    }
}

private data class SeenStats(
    val view: Triple<Long?, Int, LocalDate>,
    val stats: StreakStats,
    val checkedInAnywhere: Boolean
)

private class Growth(val stats: StreakStats, val behindOverlay: Boolean) {
    val run = FxRun()
    var finished by mutableStateOf(false)
}

private fun DrawScope.drawGrowingGrass(t: Float) {
    val n = 10
    val u = size.width / n
    drawRect(StreakPalette.SurfaceDark)
    val dirtRows = ceil(progress(t, 0f, 0.18f) * n).toInt()
    val grown = progress(t, 0.2f, 0.65f)
    for (y in n - dirtRows until n) for (x in 0 until n) {
        val grass = grown > 0f && y / 10f * 0.72f + noise(x * 7f + y) * 0.28f < grown * 1.02f
        val color = when {
            grass && y < 3 -> StreakPalette.Xp
            grass -> StreakPalette.Grass
            y == 0 || (x == y && x in 3..6) -> StreakPalette.DirtCrack
            else -> StreakPalette.Dirt
        }
        drawRect(color, Offset(x * u, y * u), Size(u + 0.5f, u + 0.5f))
    }
    val line = 2.dp.toPx()
    drawRect(
        StreakPalette.PrimaryGlow,
        Offset(line / 2f, line / 2f),
        Size(size.width - line, size.height - line),
        style = Stroke(line)
    )
    val tall = hump(progress(t, 0.3f, 0.95f))
    for (i in 0 until 7) {
        val blade = tall * (5f + 8f * noise(i.toFloat())) * density
        drawRect(
            if (i % 2 == 1) StreakPalette.Xp else StreakPalette.Grass,
            Offset(3 * density + i * (size.width - 6 * density) / 7f, -blade),
            Size(2.6f * density, blade)
        )
    }
    drawBurst(
        t - 0.18f, Offset(size.width / 2f, size.height), FxColors.Soil, 12,
        speed = 110f, life = 0.45f, size = 4f, spread = size.width / density
    )
}
