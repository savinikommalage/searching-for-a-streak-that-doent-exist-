package com.streaknotfound.app.ui.onboarding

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
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.streaknotfound.app.data.repository.TrackerRepository
import com.streaknotfound.app.designsystem.MascotSprite
import com.streaknotfound.app.designsystem.McButton
import com.streaknotfound.app.designsystem.McButtonStyle
import com.streaknotfound.app.designsystem.McInputField
import com.streaknotfound.app.designsystem.McStonePanel
import com.streaknotfound.app.designsystem.SpeechBubble
import com.streaknotfound.app.designsystem.SpeechBubbleVariant
import com.streaknotfound.app.designsystem.SpeechTailPosition
import com.streaknotfound.app.designsystem.StreakPalette
import com.streaknotfound.app.designsystem.StreakThemeDefaults
import com.streaknotfound.app.designsystem.StreakType
import com.streaknotfound.app.domain.model.IconId
import com.streaknotfound.app.domain.model.MascotId
import com.streaknotfound.app.domain.model.MascotPose
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(
    repository: TrackerRepository,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = StreakThemeDefaults.colors
    val sources by repository.sources.collectAsStateWithLifecycle(initialValue = emptyList())
    val scope = rememberCoroutineScope()

    var step by remember { mutableIntStateOf(1) }
    var newSourceName by remember { mutableStateOf("") }
    var firstItemType by remember { mutableStateOf("course") }
    var firstItemTitle by remember { mutableStateOf("") }
    var firstItemEpisodes by remember { mutableStateOf("10") }
    var firstItemPoints by remember { mutableStateOf("25") }
    var firstItemWeight by remember { mutableStateOf("25") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top step bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "STEP $step / 3",
                style = StreakType.labelMd,
                color = StreakPalette.PrimaryGlow
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (1..3).forEach { i ->
                    Box(
                        modifier = Modifier
                            .width(24.dp)
                            .height(10.dp)
                            .background(if (i == step) StreakPalette.Primary else StreakPalette.SurfaceDark)
                            .border(1.dp, StreakPalette.Outline)
                            .clickable { step = i }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        when (step) {
            1 -> {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "YOU SPAWNED",
                        style = StreakType.labelSm,
                        color = StreakPalette.Xp
                    )
                    SpeechBubble(
                        text = "i am you. day 1.",
                        variant = SpeechBubbleVariant.SHORT,
                        tail = SpeechTailPosition.BOTTOM_CENTER
                    )
                    MascotSprite(
                        mascot = MascotId.MAIN,
                        pose = MascotPose.IDLE,
                        modifier = Modifier.size(width = 104.dp, height = 136.dp),
                        shadowOffset = 4.dp
                    )
                    McStonePanel(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "no pre-filled grind.",
                            style = StreakType.headlineMd,
                            color = StreakPalette.OnSurfaceStone,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "everything here is yours. habits, courses, docs, monthly kpis. stored 100% offline.",
                            style = StreakType.bodyMd,
                            color = StreakPalette.OnSurfaceStone,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    McButton(
                        text = "OPEN STARTER CHEST",
                        onClick = { step = 2 },
                        style = McButtonStyle.PRIMARY,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            2 -> {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    McStonePanel(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "STARTER CHEST",
                                style = StreakType.headlineMd,
                                color = StreakPalette.OnSurfaceStone
                            )
                            Text(
                                text = "sources",
                                style = StreakType.labelSm,
                                color = StreakPalette.OnSurfaceStone
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "seeded sources are ready. add more where you study if you want:",
                            style = StreakType.bodyMd,
                            color = StreakPalette.OnSurfaceStone
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(StreakPalette.SurfaceDark)
                                .border(2.dp, StreakPalette.Outline)
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            sources.forEach { src ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(StreakPalette.sourceColor(src.colorIndex))
                                        .border(2.dp, StreakPalette.Outline)
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        text = "[x] ${src.name}",
                                        style = StreakType.labelSm,
                                        color = StreakPalette.OnPrimary
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        McInputField(
                            value = newSourceName,
                            onValueChange = { newSourceName = it },
                            label = "add custom source (optional)",
                            placeholder = "e.g. youtube / coursera"
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        McButton(
                            text = "+ ADD SOURCE",
                            onClick = {
                                val trimmed = newSourceName.trim()
                                if (trimmed.isNotEmpty()) {
                                    scope.launch {
                                        repository.addSource(trimmed, sources.size)
                                        newSourceName = ""
                                    }
                                }
                            },
                            style = McButtonStyle.SLOT,
                            compact = true
                        )
                    }
                    McButton(
                        text = "NEXT: FIRST ITEM",
                        onClick = { step = 3 },
                        style = McButtonStyle.PRIMARY,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            else -> {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    McStonePanel(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "CRAFT FIRST ITEM (OPTIONAL)",
                            style = StreakType.headlineMd,
                            color = StreakPalette.OnSurfaceStone
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("course", "doc", "kpi").forEach { t ->
                                val active = t == firstItemType
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(if (active) StreakPalette.Primary else StreakPalette.SurfaceSlot)
                                        .border(2.dp, StreakPalette.Outline)
                                        .clickable { firstItemType = t }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = t,
                                        style = StreakType.labelSm,
                                        color = if (active) StreakPalette.OnPrimary else StreakPalette.OnSurfaceSlot
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        McInputField(
                            value = firstItemTitle,
                            onValueChange = { firstItemTitle = it },
                            label = "title",
                            placeholder = "leave blank to start empty"
                        )
                        if (firstItemType == "course") {
                            Spacer(modifier = Modifier.height(8.dp))
                            McInputField(
                                value = firstItemEpisodes,
                                onValueChange = { firstItemEpisodes = it.filter(Char::isDigit) },
                                label = "episodes",
                                keyboardType = KeyboardType.Number
                            )
                        } else if (firstItemType == "kpi") {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                McInputField(
                                    value = firstItemPoints,
                                    onValueChange = { firstItemPoints = it.filter(Char::isDigit) },
                                    label = "points",
                                    keyboardType = KeyboardType.Number,
                                    modifier = Modifier.weight(1f)
                                )
                                McInputField(
                                    value = firstItemWeight,
                                    onValueChange = { firstItemWeight = it.filter(Char::isDigit) },
                                    label = "weight %",
                                    keyboardType = KeyboardType.Number,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    McButton(
                        text = "SPAWN IN HOME",
                        onClick = {
                            scope.launch {
                                val trimmed = firstItemTitle.trim()
                                if (trimmed.isNotEmpty()) {
                                    when (firstItemType) {
                                        "course" -> repository.addCourse(
                                            name = trimmed,
                                            sourceId = sources.firstOrNull()?.id,
                                            totalEpisodes = firstItemEpisodes.toIntOrNull() ?: 10,
                                            icon = IconId.BOOK
                                        )
                                        "doc" -> repository.addDocument(trimmed)
                                        "kpi" -> repository.addKpi(
                                            title = trimmed,
                                            points = firstItemPoints.toIntOrNull() ?: 25,
                                            weightPercent = firstItemWeight.toIntOrNull() ?: 25
                                        )
                                    }
                                }
                                repository.prefs.setOnboardingCompleted(true)
                                onFinish()
                            }
                        },
                        style = McButtonStyle.PRIMARY,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "skip to home >>",
                style = StreakType.labelSm,
                color = colors.outlineMuted,
                modifier = Modifier
                    .clickable {
                        repository.prefs.setOnboardingCompleted(true)
                        onFinish()
                    }
                    .padding(8.dp)
            )
        }
    }
}
