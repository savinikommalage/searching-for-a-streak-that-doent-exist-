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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.streaknotfound.app.data.repository.CheckInOutcome
import com.streaknotfound.app.data.repository.TrackerRepository
import com.streaknotfound.app.data.repository.toDomainEntries
import com.streaknotfound.app.designsystem.MascotSprite
import com.streaknotfound.app.designsystem.McButton
import com.streaknotfound.app.designsystem.McButtonStyle
import com.streaknotfound.app.designsystem.McStonePanel
import com.streaknotfound.app.designsystem.SpeechBubble
import com.streaknotfound.app.designsystem.SpeechBubbleVariant
import com.streaknotfound.app.designsystem.SpeechTailPosition
import com.streaknotfound.app.designsystem.PixelSpriteCanvas
import com.streaknotfound.app.designsystem.SpritePalette
import com.streaknotfound.app.designsystem.StreakPalette
import com.streaknotfound.app.designsystem.TotemSprite
import com.streaknotfound.app.designsystem.StreakThemeDefaults
import com.streaknotfound.app.designsystem.StreakType
import com.streaknotfound.app.designsystem.mcPanel
import com.streaknotfound.app.domain.StreakCalculator
import com.streaknotfound.app.domain.TotemCalculator
import com.streaknotfound.app.domain.model.GoalType
import com.streaknotfound.app.domain.model.HeatmapDay
import com.streaknotfound.app.domain.model.HeatmapDayStatus
import com.streaknotfound.app.domain.model.ItemType
import com.streaknotfound.app.domain.model.MascotId
import com.streaknotfound.app.domain.model.MascotPose
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter

@Composable
fun StreakDetailScreen(
    repository: TrackerRepository,
    onFirstCheckInToday: (CheckInOutcome) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = StreakThemeDefaults.colors
    val streaks by repository.streaks.collectAsStateWithLifecycle(initialValue = emptyList())
    val logs by repository.progressLogs.collectAsStateWithLifecycle(initialValue = emptyList())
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
    val prefs by repository.prefs.state.collectAsStateWithLifecycle()
    val savedDates = remember(activeDates, today, selectedStreak, prefs.totemStartDate) {
        if (selectedStreak == null) {
            TotemCalculator.calculate(activeDates, today, prefs.totemStartDate).savedDates
        } else {
            emptySet()
        }
    }
    val goalType = selectedStreak?.let { GoalType.fromString(it.goalType) } ?: GoalType.DAILY
    val stats = remember(activeDates, today, goalType, selectedStreak, savedDates) {
        if (goalType == GoalType.WEEKLY && selectedStreak != null) {
            StreakCalculator.calculateWeeklyStreak(activeDates, today, selectedStreak.weeklyTarget)
        } else {
            StreakCalculator.calculateDailyStreak(activeDates, today, savedDates)
        }
    }

    val chunkEnd = today.minusDays(chunkOffset * 28L)
    val heatmapDays = remember(activeDates, chunkEnd, savedDates) {
        StreakCalculator.buildHeatmap(activeDates, chunkEnd, days = 28, savedDates = savedDates)
    }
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
                StatTile("CURRENT", stats.current.toString(), Modifier.weight(1f))
                StatTile("BEST", stats.best.toString(), Modifier.weight(1f))
                StatTile("TOTAL", stats.totalActiveDays.toString(), Modifier.weight(1f))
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
                        if (heatmapDays.any { it.status == HeatmapDayStatus.SAVED }) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(SpritePalette.GoldCrown)
                                    .border(1.dp, StreakPalette.Outline)
                            )
                            Text("saved", style = StreakType.labelSm, color = StreakPalette.OnSurfaceStone)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                GrassDirtHeatmapGrid(days = heatmapDays)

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
                        val outcome = repository.toggleStreakCheckInToday(targetId)
                        if (outcome != null && outcome.wasFirstCheckInToday) {
                            onFirstCheckInToday(outcome)
                        }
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
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    McStonePanel(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, style = StreakType.labelSm, color = StreakPalette.OnSurfaceStone)
            Text(text = value, style = StreakType.headlineLg, color = StreakPalette.OnSurfaceStone)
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
private fun GrassDirtHeatmapGrid(days: List<HeatmapDay>) {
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
                    HeatmapBlockCell(
                        status = day.status,
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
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

        HeatmapDayStatus.SAVED -> {
            Box(
                modifier = modifier
                    .background(SpritePalette.GoldCrown)
                    .border(1.dp, StreakPalette.Outline),
                contentAlignment = Alignment.Center
            ) {
                PixelSpriteCanvas(
                    sprite = TotemSprite.sprite,
                    modifier = Modifier.fillMaxSize(0.8f),
                    shadowOffset = 0.dp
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
