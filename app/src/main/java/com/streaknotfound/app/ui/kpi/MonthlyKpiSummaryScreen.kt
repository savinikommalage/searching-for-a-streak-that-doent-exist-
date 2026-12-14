package com.streaknotfound.app.ui.kpi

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.streaknotfound.app.data.backup.JsonBackupSerializer
import com.streaknotfound.app.data.repository.TrackerRepository
import com.streaknotfound.app.designsystem.CrewBanner
import com.streaknotfound.app.designsystem.McButton
import com.streaknotfound.app.designsystem.McButtonStyle
import com.streaknotfound.app.designsystem.McStonePanel
import com.streaknotfound.app.designsystem.StreakPalette
import com.streaknotfound.app.designsystem.StreakThemeDefaults
import com.streaknotfound.app.designsystem.StreakType
import com.streaknotfound.app.domain.KpiCalculator
import com.streaknotfound.app.domain.model.KpiItemInput
import com.streaknotfound.app.domain.model.MascotId
import com.streaknotfound.app.domain.model.MascotPose
import kotlinx.coroutines.launch
import java.time.YearMonth

@Composable
fun MonthlyKpiSummaryScreen(
    repository: TrackerRepository,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = StreakThemeDefaults.colors
    val currentPeriod = repository.clock.currentPeriod()
    val kpis by repository.observeKpisForPeriod(currentPeriod).collectAsStateWithLifecycle(initialValue = emptyList())
    val archives by repository.kpiArchives.collectAsStateWithLifecycle(initialValue = emptyList())
    val scope = rememberCoroutineScope()

    var statusBanner by remember { mutableStateOf<String?>(null) }

    val summary = remember(kpis) {
        KpiCalculator.calculate(kpis.map { KpiItemInput(it.points, it.weightPercent, it.isDone) })
    }
    val nextPeriod = remember(currentPeriod) {
        runCatching { YearMonth.parse(currentPeriod).plusMonths(1).toString() }.getOrDefault(currentPeriod)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "PERIOD COMPLETE",
                style = StreakType.labelSm,
                color = StreakPalette.PrimaryGlow
            )
            Text(
                text = currentPeriod,
                style = StreakType.labelSm,
                color = colors.outlineMuted
            )
        }

        CrewBanner(
            mascot = MascotId.MACE,
            pose = if (summary.weightedPercent >= 70) MascotPose.CELEBRATING else MascotPose.IDLE,
            line = if (summary.weightedPercent >= 70) {
                "mace: solid month. archive it."
            } else {
                "mace: archive this month and lock in next."
            }
        )

        McStonePanel(
            modifier = Modifier.fillMaxWidth(),
            goldFrame = summary.weightedPercent >= 100
        ) {
            Text(
                text = "MONTHLY KPI SUMMARY",
                style = StreakType.headlineMd,
                color = StreakPalette.OnSurfaceStone
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(StreakPalette.SurfaceDark)
                        .border(2.dp, StreakPalette.Outline)
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("POINTS", style = StreakType.labelSm, color = StreakPalette.OutlineMuted)
                    Text(
                        "${summary.earnedPoints} / ${summary.totalPoints}",
                        style = StreakType.headlineMd,
                        color = StreakPalette.OnSurfaceDark
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(StreakPalette.SurfaceDark)
                        .border(2.dp, StreakPalette.Outline)
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("WEIGHTED", style = StreakType.labelSm, color = StreakPalette.OutlineMuted)
                    Text(
                        "${summary.weightedPercent}%",
                        style = StreakType.headlineMd,
                        color = StreakPalette.Xp
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            if (kpis.isEmpty()) {
                Text(
                    text = "no kpis logged for $currentPeriod.",
                    style = StreakType.bodyMd,
                    color = StreakPalette.OnSurfaceStone
                )
            } else {
                kpis.forEach { kpi ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${if (kpi.isDone) "[x]" else "[ ]"} ${kpi.title}",
                            style = StreakType.bodyMd,
                            color = StreakPalette.OnSurfaceStone,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${kpi.weightPercent}%",
                            style = StreakType.labelSm,
                            color = StreakPalette.OnSurfaceStone
                        )
                    }
                }
            }
        }

        if (statusBanner != null) {
            Text(
                text = statusBanner!!,
                style = StreakType.labelSm,
                color = StreakPalette.Xp
            )
        }

        McButton(
            text = "ARCHIVE & RESET TICKS ($nextPeriod)",
            onClick = {
                scope.launch {
                    repository.archiveAndResetKpis(currentPeriod, nextPeriod)
                    statusBanner = "archived $currentPeriod -> ticks reset for $nextPeriod"
                }
            },
            style = McButtonStyle.PRIMARY,
            enabled = kpis.isNotEmpty(),
            modifier = Modifier.fillMaxWidth()
        )

        McButton(
            text = "BACK TO HOME",
            onClick = onDone,
            style = McButtonStyle.SLOT,
            modifier = Modifier.fillMaxWidth()
        )

        if (archives.isNotEmpty()) {
            Text(
                text = "PAST ARCHIVES (${archives.size})",
                style = StreakType.headlineMd,
                color = colors.onBackground
            )
            archives.forEach { archive ->
                var expanded by remember(archive.id) { mutableStateOf(false) }
                McStonePanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expanded = !expanded }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = archive.period,
                            style = StreakType.titleMd,
                            color = StreakPalette.OnSurfaceStone
                        )
                        Text(
                            text = "${archive.earnedPoints}/${archive.totalPoints} pts • ${archive.weightedPercent}%",
                            style = StreakType.labelSm,
                            color = StreakPalette.PrimaryDeep
                        )
                    }
                    if (expanded) {
                        Spacer(modifier = Modifier.height(6.dp))
                        val snapshotItems = remember(archive.itemsJson) {
                            JsonBackupSerializer.decodeArchiveItems(archive.itemsJson)
                        }
                        snapshotItems.forEach { item ->
                            Text(
                                text = "${if (item.isDone) "[x]" else "[ ]"} ${item.title} (${item.weightPercent}%)",
                                style = StreakType.bodyMd,
                                color = StreakPalette.OnSurfaceStone
                            )
                        }
                    }
                }
            }
        }
    }
}
