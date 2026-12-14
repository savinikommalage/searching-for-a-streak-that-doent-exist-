package com.streaknotfound.app.ui.craft

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.streaknotfound.app.data.repository.TrackerRepository
import com.streaknotfound.app.designsystem.McButton
import com.streaknotfound.app.designsystem.McButtonStyle
import com.streaknotfound.app.designsystem.McInputField
import com.streaknotfound.app.designsystem.McStonePanel
import com.streaknotfound.app.designsystem.PixelItemIcon
import com.streaknotfound.app.designsystem.StreakPalette
import com.streaknotfound.app.designsystem.StreakThemeDefaults
import com.streaknotfound.app.designsystem.StreakType
import com.streaknotfound.app.designsystem.mcPanel
import com.streaknotfound.app.designsystem.mcSlotInset
import com.streaknotfound.app.domain.model.GoalType
import com.streaknotfound.app.domain.model.IconId
import kotlinx.coroutines.launch

enum class CraftType(val key: String, val label: String) {
    STREAK("streak", "habit"),
    COURSE("course", "course"),
    DOC("doc", "doc"),
    KPI("kpi", "kpi"),
    SOURCE("source", "source");

    companion object {
        fun fromKey(key: String?): CraftType =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: COURSE
    }
}

@Composable
fun CraftScreen(
    repository: TrackerRepository,
    initialTypeKey: String?,
    onCrafted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = StreakThemeDefaults.colors
    val sources by repository.sources.collectAsStateWithLifecycle(initialValue = emptyList())
    val scope = rememberCoroutineScope()

    var craftType by remember(initialTypeKey) { mutableStateOf(CraftType.fromKey(initialTypeKey)) }
    var selectedIcon by remember { mutableStateOf(IconId.MACE) }
    var title by remember { mutableStateOf("") }
    var selectedGoalType by remember { mutableStateOf(GoalType.DAILY) }
    var weeklyTargetText by remember { mutableStateOf("3") }
    var selectedSourceId by remember(sources) { mutableStateOf(sources.firstOrNull()?.id) }
    var totalEpisodesText by remember { mutableStateOf("12") }
    var kpiPointsText by remember { mutableStateOf("25") }
    var kpiWeightText by remember { mutableStateOf("25") }
    var sourceColorIndex by remember { mutableIntStateOf(2) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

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
                    text = "CRAFTING",
                    style = StreakType.labelSm,
                    color = StreakPalette.OnSurfaceDark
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
            Text(
                text = "CRAFT USER ITEM",
                style = StreakType.headlineMd,
                color = colors.onBackground
            )

            // Entity selector tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StreakPalette.SurfaceStone)
                    .border(2.dp, StreakPalette.Outline)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                CraftType.entries.forEach { type ->
                    val active = type == craftType
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(if (active) StreakPalette.Primary else StreakPalette.SurfaceSlot)
                            .border(1.dp, StreakPalette.Outline)
                            .clickable {
                                craftType = type
                                errorMsg = null
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = type.label,
                            style = StreakType.pixelSm,
                            color = if (active) StreakPalette.OnPrimary else StreakPalette.OnSurfaceSlot
                        )
                    }
                }
            }

            McStonePanel(modifier = Modifier.fillMaxWidth()) {
                // 3x3 icon picker + preview for Streak & Course
                if (craftType == CraftType.STREAK || craftType == CraftType.COURSE) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "PICK ICON (3X3)",
                            style = StreakType.labelMd,
                            color = StreakPalette.OnSurfaceStone
                        )
                        Text(
                            text = selectedIcon.label,
                            style = StreakType.bodyMd,
                            color = StreakPalette.OnSurfaceStone
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val pickerIcons = IconId.entries.take(9)
                        Column(
                            modifier = Modifier
                                .background(StreakPalette.SurfaceDark)
                                .border(2.dp, StreakPalette.Outline)
                                .padding(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for (row in 0 until 3) {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    for (col in 0 until 3) {
                                        val icon = pickerIcons[row * 3 + col]
                                        val isPicked = icon == selectedIcon
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .then(
                                                    if (isPicked) {
                                                        Modifier
                                                            .background(StreakPalette.PrimaryDeep)
                                                            .border(2.dp, StreakPalette.PrimaryGlow)
                                                    } else {
                                                        Modifier.mcSlotInset(bevelWidth = 2.dp, borderWidth = 1.dp)
                                                    }
                                                )
                                                .clickable { selectedIcon = icon },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            PixelItemIcon(
                                                icon = icon,
                                                modifier = Modifier.size(26.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Text(
                            text = "->",
                            style = StreakType.headlineLg,
                            color = StreakPalette.OnSurfaceStone
                        )

                        // Output preview slot
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .background(StreakPalette.SurfaceDark)
                                .border(2.dp, StreakPalette.Primary),
                            contentAlignment = Alignment.Center
                        ) {
                            PixelItemIcon(
                                icon = selectedIcon,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Title / Name input
                McInputField(
                    value = title,
                    onValueChange = {
                        title = it
                        errorMsg = null
                    },
                    label = when (craftType) {
                        CraftType.STREAK -> "habit name"
                        CraftType.COURSE -> "course name"
                        CraftType.DOC -> "document title"
                        CraftType.KPI -> "kpi title"
                        CraftType.SOURCE -> "source name"
                    },
                    placeholder = when (craftType) {
                        CraftType.STREAK -> "e.g. daily coding"
                        CraftType.COURSE -> "e.g. distributed systems"
                        CraftType.DOC -> "e.g. architecture notes"
                        CraftType.KPI -> "e.g. finish 30 problems"
                        CraftType.SOURCE -> "e.g. coursera"
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                when (craftType) {
                    CraftType.STREAK -> {
                        Text(
                            text = "GOAL TYPE",
                            style = StreakType.pixelSm,
                            color = StreakPalette.OnSurfaceStone
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GoalType.entries.forEach { g ->
                                val active = g == selectedGoalType
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(if (active) StreakPalette.Primary else StreakPalette.SurfaceSlot)
                                        .border(2.dp, StreakPalette.Outline)
                                        .clickable { selectedGoalType = g }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = g.name,
                                        style = StreakType.labelMd,
                                        color = if (active) StreakPalette.OnPrimary else StreakPalette.OnSurfaceSlot
                                    )
                                }
                            }
                        }
                        if (selectedGoalType == GoalType.WEEKLY) {
                            Spacer(modifier = Modifier.height(10.dp))
                            McInputField(
                                value = weeklyTargetText,
                                onValueChange = { weeklyTargetText = it.filter(Char::isDigit) },
                                label = "days per week (1-7)",
                                keyboardType = KeyboardType.Number
                            )
                        }
                    }

                    CraftType.COURSE -> {
                        Text(
                            text = "SOURCE",
                            style = StreakType.pixelSm,
                            color = StreakPalette.OnSurfaceStone
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            sources.forEach { src ->
                                val active = src.id == selectedSourceId
                                Box(
                                    modifier = Modifier
                                        .background(
                                            if (active) StreakPalette.sourceColor(src.colorIndex)
                                            else StreakPalette.SurfaceSlot
                                        )
                                        .border(2.dp, StreakPalette.Outline)
                                        .clickable { selectedSourceId = src.id }
                                        .padding(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = src.name,
                                        style = StreakType.labelSm,
                                        color = if (active) StreakPalette.OnPrimary else StreakPalette.OnSurfaceSlot
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        McInputField(
                            value = totalEpisodesText,
                            onValueChange = { totalEpisodesText = it.filter(Char::isDigit) },
                            label = "total episodes",
                            keyboardType = KeyboardType.Number
                        )
                    }

                    CraftType.DOC -> {
                        Text(
                            text = "starts at 0% (10 tappable blocks). gold frame at 100%.",
                            style = StreakType.bodyMd,
                            color = StreakPalette.OnSurfaceStone
                        )
                    }

                    CraftType.KPI -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            McInputField(
                                value = kpiPointsText,
                                onValueChange = { kpiPointsText = it.filter(Char::isDigit) },
                                label = "points",
                                keyboardType = KeyboardType.Number,
                                modifier = Modifier.weight(1f)
                            )
                            McInputField(
                                value = kpiWeightText,
                                onValueChange = { kpiWeightText = it.filter(Char::isDigit) },
                                label = "weight %",
                                keyboardType = KeyboardType.Number,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    CraftType.SOURCE -> {
                        Text(
                            text = "CHIP COLOR",
                            style = StreakType.pixelSm,
                            color = StreakPalette.OnSurfaceStone
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StreakPalette.SourceColors.forEachIndexed { idx, color ->
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(color)
                                        .border(
                                            width = if (idx == sourceColorIndex) 3.dp else 2.dp,
                                            color = if (idx == sourceColorIndex) StreakPalette.BevelLight else StreakPalette.Outline
                                        )
                                        .clickable { sourceColorIndex = idx }
                                )
                            }
                        }
                    }
                }

                if (errorMsg != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = errorMsg!!,
                        style = StreakType.labelSm,
                        color = StreakPalette.Error
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                McButton(
                    text = "CRAFT",
                    onClick = {
                        val trimmed = title.trim()
                        if (trimmed.isEmpty()) {
                            errorMsg = "enter a name first"
                            return@McButton
                        }
                        scope.launch {
                            when (craftType) {
                                CraftType.STREAK -> repository.addStreak(
                                    name = trimmed,
                                    icon = selectedIcon,
                                    goalType = selectedGoalType,
                                    weeklyTarget = weeklyTargetText.toIntOrNull()?.coerceIn(1, 7) ?: 1
                                )
                                CraftType.COURSE -> repository.addCourse(
                                    name = trimmed,
                                    sourceId = selectedSourceId,
                                    totalEpisodes = totalEpisodesText.toIntOrNull() ?: 1,
                                    icon = selectedIcon
                                )
                                CraftType.DOC -> repository.addDocument(
                                    title = trimmed,
                                    icon = IconId.BOOK
                                )
                                CraftType.KPI -> repository.addKpi(
                                    title = trimmed,
                                    points = kpiPointsText.toIntOrNull() ?: 10,
                                    weightPercent = kpiWeightText.toIntOrNull() ?: 10
                                )
                                CraftType.SOURCE -> repository.addSource(
                                    name = trimmed,
                                    colorIndex = sourceColorIndex
                                )
                            }
                            onCrafted()
                        }
                    },
                    style = McButtonStyle.PRIMARY,
                    textStyle = StreakType.headlineMd,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
