package com.streaknotfound.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.streaknotfound.app.data.local.entity.CourseEntity
import com.streaknotfound.app.data.local.entity.DocumentEntity
import com.streaknotfound.app.data.local.entity.IdeaEntity
import com.streaknotfound.app.data.local.entity.KpiEntity
import com.streaknotfound.app.data.local.entity.SourceEntity
import com.streaknotfound.app.data.local.entity.StreakEntity
import com.streaknotfound.app.designsystem.CrewBanner
import com.streaknotfound.app.designsystem.DialogueStrings
import com.streaknotfound.app.designsystem.LivingMascot
import com.streaknotfound.app.designsystem.McButton
import com.streaknotfound.app.designsystem.McButtonStyle
import com.streaknotfound.app.designsystem.McCheckbox
import com.streaknotfound.app.designsystem.McInputField
import com.streaknotfound.app.designsystem.McStonePanel
import com.streaknotfound.app.designsystem.PixelItemIcon
import com.streaknotfound.app.designsystem.RgbSplitText
import com.streaknotfound.app.designsystem.SegmentedPixelBar
import com.streaknotfound.app.designsystem.SpeechBubble
import com.streaknotfound.app.designsystem.SpeechBubbleVariant
import com.streaknotfound.app.designsystem.SpeechTailPosition
import com.streaknotfound.app.designsystem.StreakPalette
import com.streaknotfound.app.designsystem.StreakThemeDefaults
import com.streaknotfound.app.designsystem.StreakType
import com.streaknotfound.app.designsystem.hump
import com.streaknotfound.app.designsystem.mcPanel
import com.streaknotfound.app.designsystem.mcSlotInset
import com.streaknotfound.app.designsystem.overshoot
import com.streaknotfound.app.designsystem.progress
import com.streaknotfound.app.domain.ProgressBounds
import com.streaknotfound.app.domain.model.DialogueState
import com.streaknotfound.app.domain.model.GoalType
import com.streaknotfound.app.domain.model.IconId
import com.streaknotfound.app.domain.model.MascotId
import com.streaknotfound.app.domain.model.MascotPose
import kotlinx.coroutines.flow.onEach

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenCraft: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenKpiSummary: () -> Unit,
    modifier: Modifier = Modifier,
    covered: Boolean = false,
    respawned: Boolean = false,
    onRespawnShown: () -> Unit = {}
) {
    val fx = rememberHomeFx(covered)
    // sees each state before the screen does, so a slot never shows purple before it breaks
    val watchedState = remember(viewModel, fx) { viewModel.uiState.onEach { fx.onState(it, fromHome = viewModel.actedJustNow()) } }
    val state by watchedState.collectAsStateWithLifecycle(initialValue = viewModel.uiState.value)
    LaunchedEffect(respawned) {
        if (respawned) {
            fx.wakeUp()
            onRespawnShown()
        }
    }
    val colors = StreakThemeDefaults.colors
    val context = LocalContext.current

    var editingCourse by remember { mutableStateOf<CourseEntity?>(null) }
    var editingHabit by remember { mutableStateOf<StreakEntity?>(null) }
    var editingIdea by remember { mutableStateOf<IdeaEntity?>(null) }
    var editingDoc by remember { mutableStateOf<DocumentEntity?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .homeFxLayer(fx)
            .background(colors.background)
    ) {
        // Shared App Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .mcPanel(
                    backgroundColor = StreakPalette.SurfaceStone,
                    shadowOffset = 0.dp
                )
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(StreakPalette.Primary)
                        .border(1.dp, StreakPalette.Outline)
                )
                Text(
                    text = "streak.exe",
                    style = StreakType.titleMd,
                    color = StreakPalette.OnSurfaceStone
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .background(StreakPalette.SurfaceDark)
                        .border(2.dp, StreakPalette.Outline)
                        .clickable { viewModel.toggleTheme() }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (state.darkTheme) "dark" else "light",
                        style = StreakType.labelSm,
                        color = StreakPalette.OnSurfaceDark
                    )
                }
                Box(
                    modifier = Modifier
                        .background(StreakPalette.SurfaceDark)
                        .border(2.dp, StreakPalette.Outline)
                        .clickable(onClick = onOpenSettings)
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "json",
                        style = StreakType.labelSm,
                        color = StreakPalette.PrimaryGlow
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Hero Streak + XP Bar + Mascot Row (or Evening-at-Risk Night Scene)
            item(key = "hero") {
                val bubbleLine = DialogueStrings.pick(context, state.today, state.dialogueState)
                if (state.isEveningRisk) {
                    EveningRiskHeroCard(
                        state = state,
                        fx = fx,
                        bubbleLine = bubbleLine,
                        onLockInNow = {
                            val firstHabit = state.hotbarSlots.firstOrNull { it.streak != null }?.streak
                            if (firstHabit != null) {
                                viewModel.toggleHotbarSlot(firstHabit)
                            } else {
                                onOpenCraft("streak")
                            }
                        }
                    )
                } else {
                    HeroStreakCard(
                        state = state,
                        fx = fx,
                        bubbleLine = bubbleLine
                    )
                }
            }

            // 2. 9-Slot Hotbar
            item(key = "hotbar") {
                HotbarSection(
                    slots = state.hotbarSlots,
                    fx = fx,
                    lastHint = state.lastActionHint,
                    onSlotClick = { slot ->
                        if (slot.streak != null) {
                            viewModel.toggleHotbarSlot(slot.streak)
                        } else {
                            onOpenCraft("streak")
                        }
                    },
                    onAddHabit = { onOpenCraft("streak") }
                )
            }

            // 3. LEARN / DOCS / KPIs Tab Strip
            item(key = "tabs") {
                HomeTabBar(
                    selected = state.selectedTab,
                    onSelect = viewModel::selectTab
                )
            }

            // 4. Tab Content
            when (state.selectedTab) {
                HomeTab.HABITS -> {
                    item(key = "habits_header") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "YOUR HABITS (${state.habits.count { it.isDoneToday }}/${state.habits.size})",
                                style = StreakType.labelMd,
                                color = colors.onBackground
                            )
                            McButton(
                                text = "+ ADD HABIT",
                                onClick = { onOpenCraft("streak") },
                                style = McButtonStyle.STONE,
                                compact = true
                            )
                        }
                    }
                    if (state.habits.isEmpty()) {
                        item(key = "habits_empty") {
                            EmptyInventoryCard(
                                message = "no habits yet. add a daily streak like github commits.",
                                ctaLabel = "+ CRAFT HABIT",
                                onCta = { onOpenCraft("streak") }
                            )
                        }
                    } else {
                        items(state.habits, key = { "habit_${it.streak.id}" }) { habit ->
                            HabitCard(
                                habit = habit,
                                fx = fx,
                                onToggle = { viewModel.toggleHotbarSlot(habit.streak) },
                                onEdit = { editingHabit = habit.streak }
                            )
                        }
                    }
                }

                HomeTab.LEARN -> {
                    item(key = "learn_banner") {
                        CrewBanner(
                            mascot = MascotId.PY_GLACE,
                            pose = if (state.courses.any { ProgressBounds.isCourseComplete(it.doneEpisodes, it.totalEpisodes) }) {
                                MascotPose.CELEBRATING
                            } else {
                                MascotPose.IDLE
                            },
                            line = "py glace: next episode wont watch itself"
                        )
                    }
                    item(key = "learn_sources") {
                        SourceFilterRow(
                            sources = state.sources,
                            selectedId = state.selectedSourceFilterId,
                            onSelect = viewModel::selectSourceFilter,
                            onAddCourse = { onOpenCraft("course") }
                        )
                    }
                    if (state.courses.isEmpty()) {
                        item(key = "learn_empty") {
                            EmptyInventoryCard(
                                message = DialogueStrings.pick(context, state.today, DialogueState.EMPTY),
                                ctaLabel = "+ CRAFT COURSE",
                                onCta = { onOpenCraft("course") }
                            )
                        }
                    } else {
                        items(state.courses, key = { "course_${it.id}" }) { course ->
                            val source = state.sources.firstOrNull { it.id == course.sourceId }
                            CourseCard(
                                course = course,
                                source = source,
                                onIncrement = { viewModel.incrementCourse(course) },
                                onUndo = { viewModel.undoCourse(course) },
                                onEdit = { editingCourse = course }
                            )
                        }
                    }
                }

                HomeTab.DOCS -> {
                    item(key = "docs_banner") {
                        CrewBanner(
                            mascot = MascotId.WEMBU,
                            pose = if (state.documents.any { ProgressBounds.isDocComplete(it.progressPercent) }) {
                                MascotPose.CELEBRATING
                            } else {
                                MascotPose.IDLE
                            },
                            line = "wembu: read 10% more. easy."
                        )
                    }
                    item(key = "docs_header") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "READING QUEUE",
                                style = StreakType.labelMd,
                                color = colors.onBackground
                            )
                            McButton(
                                text = "+ ADD DOC",
                                onClick = { onOpenCraft("doc") },
                                style = McButtonStyle.STONE,
                                compact = true
                            )
                        }
                    }
                    if (state.documents.isEmpty()) {
                        item(key = "docs_empty") {
                            EmptyInventoryCard(
                                message = "no docs in queue yet. add by title.",
                                ctaLabel = "+ CRAFT DOC",
                                onCta = { onOpenCraft("doc") }
                            )
                        }
                    } else {
                        items(state.documents, key = { "doc_${it.id}" }) { doc ->
                            DocumentCard(
                                doc = doc,
                                onTapBlock = { block -> viewModel.tapDocBlock(doc, block) },
                                onMinus10 = { viewModel.stepDoc(doc, -1) },
                                onPlus10 = { viewModel.stepDoc(doc, 1) },
                                onEdit = { editingDoc = doc }
                            )
                        }
                    }
                }

                HomeTab.KPIS -> {
                    item(key = "kpi_banner") {
                        CrewBanner(
                            mascot = MascotId.MACE,
                            pose = if (state.kpiSummary.weightedPercent >= 100) {
                                MascotPose.CELEBRATING
                            } else {
                                MascotPose.IDLE
                            },
                            line = DialogueStrings.pick(context, state.today, DialogueState.KPI_DONE)
                        )
                    }
                    item(key = "kpi_summary") {
                        KpiSummaryHeader(
                            earnedPoints = state.kpiSummary.earnedPoints,
                            totalPoints = state.kpiSummary.totalPoints,
                            weightedPercent = state.kpiSummary.weightedPercent,
                            totalWeight = state.kpiSummary.totalWeight,
                            hasWeightWarning = state.kpiSummary.hasWeightWarning,
                            period = state.currentPeriod,
                            onAddKpi = { onOpenCraft("kpi") }
                        )
                    }
                    if (state.kpis.isEmpty()) {
                        item(key = "kpi_empty") {
                            EmptyInventoryCard(
                                message = "no monthly kpis for ${state.currentPeriod} yet.",
                                ctaLabel = "+ CRAFT KPI",
                                onCta = { onOpenCraft("kpi") }
                            )
                        }
                    } else {
                        items(state.kpis, key = { "kpi_${it.id}" }) { kpi ->
                            KpiRowCard(
                                kpi = kpi,
                                onToggle = { viewModel.toggleKpi(kpi) }
                            )
                        }
                        item(key = "kpi_reset") {
                            McButton(
                                text = "MONTHLY SUMMARY & ARCHIVE (${state.currentPeriod})",
                                onClick = onOpenKpiSummary,
                                style = McButtonStyle.DARK,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                HomeTab.IDEAS -> {
                    item(key = "ideas_quick_add") {
                        IdeaQuickAddCard(
                            onSave = { title, note -> viewModel.addIdea(title, note) }
                        )
                    }
                    if (state.ideas.isEmpty()) {
                        item(key = "ideas_empty") {
                            McStonePanel(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "no ideas saved yet. jot down app ideas above whenever they hit.",
                                    style = StreakType.bodyMd,
                                    color = StreakPalette.OnSurfaceStone
                                )
                            }
                        }
                    } else {
                        items(state.ideas, key = { "idea_${it.id}" }) { idea ->
                            IdeaCard(
                                idea = idea,
                                onToggleDone = { viewModel.toggleIdeaDone(idea.id) },
                                onEdit = { editingIdea = idea },
                                onDelete = { viewModel.deleteIdea(idea.id) }
                            )
                        }
                    }
                }
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    editingCourse?.let { course ->
        EditCourseDialog(
            course = course,
            sources = state.sources,
            onDismiss = { editingCourse = null },
            onSave = { name, sourceId, total, done ->
                viewModel.updateCourse(course.id, name, sourceId, total, done)
                editingCourse = null
            },
            onDelete = {
                viewModel.deleteCourse(course.id)
                editingCourse = null
            }
        )
    }

    editingHabit?.let { streak ->
        EditHabitDialog(
            streak = streak,
            onDismiss = { editingHabit = null },
            onSave = { name, icon, goalType, weeklyTarget ->
                viewModel.updateHabit(streak.id, name, icon, goalType, weeklyTarget)
                editingHabit = null
            },
            onDelete = {
                viewModel.deleteHabit(streak.id)
                editingHabit = null
            }
        )
    }

    editingDoc?.let { doc ->
        EditDocumentDialog(
            doc = doc,
            onDismiss = { editingDoc = null },
            onSave = { title ->
                viewModel.renameDoc(doc, title)
                editingDoc = null
            },
            onDelete = {
                viewModel.deleteDoc(doc)
                editingDoc = null
            }
        )
    }

    editingIdea?.let { idea ->
        EditIdeaDialog(
            idea = idea,
            onDismiss = { editingIdea = null },
            onSave = { title, note ->
                viewModel.updateIdea(idea.id, title, note)
                editingIdea = null
            },
            onDelete = {
                viewModel.deleteIdea(idea.id)
                editingIdea = null
            }
        )
    }
}

@Composable
private fun EveningRiskHeroCard(
    state: HomeUiState,
    fx: HomeFx,
    bubbleLine: String,
    onLockInNow: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Redstone nudge banner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(StreakPalette.Surface)
                .border(2.dp, StreakPalette.Redstone)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "night is coming. check in.",
                style = StreakType.bodyMd,
                color = StreakPalette.OnSurface
            )
            Text(
                text = "${state.hoursUntilMidnight}h left",
                style = StreakType.labelSm,
                color = StreakPalette.Redstone
            )
        }

        // Night sky + pixel moon + mascot + bubble
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(StreakPalette.SurfaceDark)
                .border(2.dp, StreakPalette.Redstone)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Pixel stars & pixel moon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(modifier = Modifier.size(6.dp).background(StreakPalette.OnSurface))
                    Box(
                        modifier = Modifier
                            .padding(top = 10.dp)
                            .size(4.dp)
                            .background(StreakPalette.PrimaryGlow)
                    )
                    Box(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .size(6.dp)
                            .background(StreakPalette.OnSurface)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(StreakPalette.SurfaceStone)
                        .border(2.dp, StreakPalette.Outline),
                    contentAlignment = Alignment.Center
                ) {
                    Box(modifier = Modifier.size(14.dp).background(StreakPalette.BevelLight))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LivingMascot(
                    cheering = false,
                    nervous = true,
                    wake = fx.wake,
                    modifier = Modifier.size(width = 62.dp, height = 78.dp),
                    shadowOffset = 3.dp
                )
                SpeechBubble(
                    text = bubbleLine,
                    variant = SpeechBubbleVariant.MULTILINE,
                    tail = SpeechTailPosition.NONE,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, StreakPalette.Grass)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                RgbSplitText(
                    text = if (state.streakStats.current > 0) "STREAK: ${state.streakStats.current}" else "STREAK NOT FOUND",
                    style = StreakType.headlineMd,
                    color = StreakPalette.OnSurfaceDark
                )
                Text(
                    text = "0 logged today",
                    style = StreakType.labelSm,
                    color = StreakPalette.Redstone
                )
            }
        }

        McButton(
            text = "LOCK IN NOW",
            onClick = onLockInNow,
            style = McButtonStyle.PRIMARY,
            textStyle = StreakType.headlineMd,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun HeroStreakCard(
    state: HomeUiState,
    fx: HomeFx,
    bubbleLine: String
) {
    val colors = StreakThemeDefaults.colors
    val borderColor = if (state.isEveningRisk) StreakPalette.Redstone else colors.outline
    val streakHeadline = if (state.streakStats.current <= 0) {
        "STREAK NOT FOUND"
    } else {
        "STREAK FOUND: ${state.streakStats.current}"
    }
    val xp by remember(state.xpProgress.totalXp) {
        derivedStateOf { fx.xpFrame(state.xpProgress.totalXp) }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.card)
            .border(2.dp, borderColor)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = if (state.isEveningRisk) "AT RISK • CHECK IN" else "DAILY STREAK",
                style = StreakType.labelSm,
                color = if (state.isEveningRisk) StreakPalette.Redstone else colors.outlineMuted
            )
            RgbSplitText(
                text = streakHeadline,
                style = StreakType.headlineLg,
                color = colors.onCard,
                maxLines = 2
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "LVL ${xp.progress.level}",
                    style = StreakType.labelSm,
                    color = if (xp.flash) colors.onCard else StreakPalette.Xp,
                    modifier = Modifier.graphicsLayer {
                        val scale = 1f + 0.7f * hump(progress(fx.levelUpTime(), 0f, 0.39f))
                        transformOrigin = TransformOrigin(0f, 0.5f)
                        scaleX = scale
                        scaleY = scale
                    }
                )
                Text(
                    text = "${xp.progress.xpInLevel} / ${xp.progress.xpForNextLevel} XP",
                    style = StreakType.labelSm,
                    color = colors.outlineMuted
                )
            }
            SegmentedPixelBar(
                modifier = Modifier.fxAnchor(fx, "xp"),
                filledSegments = xp.progress.filledSegments,
                filledColor = if (xp.flash) Color.White else StreakPalette.Xp,
                barHeight = 12.dp
            )
        }

        Column(
            modifier = Modifier.width(106.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SpeechBubble(
                text = bubbleLine,
                variant = SpeechBubbleVariant.SHORT,
                tail = SpeechTailPosition.BOTTOM_CENTER,
                modifier = Modifier.graphicsLayer {
                    if (fx.wake.active) {
                        val scale = overshoot(progress(fx.wake.time, 1.4f, 1.65f))
                        transformOrigin = TransformOrigin(0.5f, 1f)
                        scaleX = scale
                        scaleY = scale
                    }
                }
            )
            LivingMascot(
                cheering = state.streakStats.checkedInToday,
                dance = fx.wave,
                wake = fx.wake,
                modifier = Modifier.size(width = 62.dp, height = 78.dp),
                shadowOffset = 3.dp
            )
        }
    }
}

@Composable
private fun HotbarSection(
    slots: List<HotbarSlotUi>,
    fx: HomeFx,
    lastHint: String?,
    onSlotClick: (HotbarSlotUi) -> Unit,
    onAddHabit: () -> Unit
) {
    val colors = StreakThemeDefaults.colors
    val activeCount = slots.count { it.streak != null }
    val doneCount = slots.count { it.isDoneToday }

    val waveGold by remember(colors) { derivedStateOf { waveGold(fx, colors.onBackground) } }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "HOTBAR ($doneCount/$activeCount)",
                style = StreakType.labelMd,
                color = waveGold,
                modifier = Modifier.graphicsLayer {
                    val scale = 1f + 0.25f * hump(progress(fx.wave.time, 0.3f, 0.6f))
                    transformOrigin = TransformOrigin(0f, 0.5f)
                    scaleX = scale
                    scaleY = scale
                }
            )
            Text(
                text = "+ habit",
                style = StreakType.labelSm,
                color = StreakPalette.PrimaryGlow,
                modifier = Modifier
                    .clickable(onClick = onAddHabit)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(StreakPalette.SurfaceDark)
                .border(2.dp, StreakPalette.Outline)
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            slots.forEach { slot ->
                val id = slot.streak?.id
                val cell = Modifier
                    .weight(1f)
                    .aspectRatio(1f)
                    .fxAnchor(fx, "place${slot.slotIndex}")
                    .then(if (id != null) Modifier.fxAnchor(fx, "slot$id") else Modifier)
                    .slotPop(fx, id, place = slot.slotIndex)
                val slotMod = if (fx.shownDone(id, slot.isDoneToday)) {
                    cell
                        .background(StreakPalette.PrimaryDeep)
                        .border(2.dp, StreakPalette.PrimaryGlow)
                } else {
                    cell
                        .mcSlotInset(bevelWidth = 2.dp, borderWidth = 1.dp)
                }

                Box(
                    modifier = slotMod.clickable { onSlotClick(slot) },
                    contentAlignment = Alignment.Center
                ) {
                    if (slot.icon != null) {
                        PixelItemIcon(
                            icon = slot.icon,
                            modifier = Modifier.size(22.dp)
                        )
                    } else {
                        Text(
                            text = "+",
                            style = StreakType.labelSm,
                            color = StreakPalette.Outline
                        )
                    }
                }
            }
        }

        if (!lastHint.isNullOrBlank()) {
            Text(
                text = lastHint.lowercase(),
                style = StreakType.labelSm,
                color = colors.outlineMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HomeTabBar(
    selected: HomeTab,
    onSelect: (HomeTab) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .mcPanel(backgroundColor = StreakPalette.SurfaceStone, shadowOffset = 3.dp)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        HomeTab.entries.forEach { tab ->
            val isSelected = tab == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(if (isSelected) StreakPalette.Primary else StreakPalette.SurfaceSlot)
                    .border(2.dp, StreakPalette.Outline)
                    .clickable { onSelect(tab) }
                    .padding(vertical = 9.dp, horizontal = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when (tab) {
                        HomeTab.HABITS -> "HABITS"
                        HomeTab.LEARN -> "LEARN"
                        HomeTab.DOCS -> "DOCS"
                        HomeTab.KPIS -> "KPIs"
                        HomeTab.IDEAS -> "IDEAS"
                    },
                    style = StreakType.pixelSm,
                    color = if (isSelected) StreakPalette.OnPrimary else StreakPalette.OnSurfaceSlot,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun SourceFilterRow(
    sources: List<SourceEntity>,
    selectedId: Long?,
    onSelect: (Long?) -> Unit,
    onAddCourse: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                label = "all",
                selected = selectedId == null,
                onClick = { onSelect(null) }
            )
            sources.forEach { source ->
                FilterChip(
                    label = source.name,
                    selected = selectedId == source.id,
                    onClick = { onSelect(source.id) }
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        McButton(
            text = "+ ADD",
            onClick = onAddCourse,
            style = McButtonStyle.STONE,
            compact = true
        )
    }
}

@Composable
private fun FilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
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
private fun CourseCard(
    course: CourseEntity,
    source: SourceEntity?,
    onIncrement: () -> Unit,
    onUndo: () -> Unit,
    onEdit: () -> Unit
) {
    val fraction = ProgressBounds.courseProgressFraction(course.doneEpisodes, course.totalEpisodes)
    val isComplete = ProgressBounds.isCourseComplete(course.doneEpisodes, course.totalEpisodes)
    val badgeColor = source?.let { StreakPalette.sourceColor(it.colorIndex) } ?: StreakPalette.SurfaceDark

    McStonePanel(
        modifier = Modifier.fillMaxWidth(),
        goldFrame = isComplete
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (source != null) {
                    Box(
                        modifier = Modifier
                            .background(badgeColor)
                            .border(1.dp, StreakPalette.Outline)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = source.name,
                            style = StreakType.labelSm,
                            color = StreakPalette.OnPrimary
                        )
                    }
                }
                Text(
                    text = course.name,
                    style = StreakType.titleMd,
                    color = StreakPalette.OnSurfaceStone
                )
            }
            Text(
                text = "${course.doneEpisodes}/${course.totalEpisodes}",
                style = StreakType.headlineMd,
                color = StreakPalette.OnSurfaceStone
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .background(StreakPalette.SurfaceDark)
                .border(1.dp, StreakPalette.Outline)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .height(12.dp)
                    .background(if (isComplete) StreakPalette.Grass else StreakPalette.Primary)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                McButton(
                    text = "UNDO",
                    onClick = onUndo,
                    style = McButtonStyle.SLOT,
                    enabled = course.doneEpisodes > 0,
                    compact = true
                )
                McButton(
                    text = "EDIT",
                    onClick = onEdit,
                    style = McButtonStyle.DARK,
                    compact = true
                )
            }
            McButton(
                text = if (isComplete) "CLEARED" else "+1 EPISODE",
                onClick = onIncrement,
                style = McButtonStyle.PRIMARY,
                enabled = !isComplete,
                compact = true
            )
        }
    }
}

@Composable
private fun DocumentCard(
    doc: DocumentEntity,
    onTapBlock: (Int) -> Unit,
    onMinus10: () -> Unit,
    onPlus10: () -> Unit,
    onEdit: () -> Unit
) {
    val isComplete = ProgressBounds.isDocComplete(doc.progressPercent)
    val filledBlocks = (doc.progressPercent / ProgressBounds.DOC_STEP).coerceIn(0, 10)

    McStonePanel(
        modifier = Modifier.fillMaxWidth(),
        goldFrame = isComplete
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = doc.title,
                style = StreakType.titleMd,
                color = StreakPalette.OnSurfaceStone,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${doc.progressPercent}%",
                style = StreakType.headlineMd,
                color = if (isComplete) StreakPalette.GoldDark else StreakPalette.OnSurfaceStone
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 10 tappable 10% blocks
        SegmentedPixelBar(
            filledSegments = filledBlocks,
            filledColor = if (isComplete) StreakPalette.GoldBase else StreakPalette.Primary,
            emptyColor = StreakPalette.SurfaceSlot,
            barHeight = 28.dp,
            onSegmentTap = onTapBlock
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            McButton(
                text = "-10%",
                onClick = onMinus10,
                style = McButtonStyle.SLOT,
                enabled = doc.progressPercent > 0,
                compact = true
            )
            McButton(
                text = "EDIT",
                onClick = onEdit,
                style = McButtonStyle.STONE,
                compact = true
            )
            McButton(
                text = "+10%",
                onClick = onPlus10,
                style = McButtonStyle.PRIMARY,
                enabled = doc.progressPercent < 100,
                compact = true
            )
        }
    }
}

@Composable
private fun KpiSummaryHeader(
    earnedPoints: Int,
    totalPoints: Int,
    weightedPercent: Int,
    totalWeight: Int,
    hasWeightWarning: Boolean,
    period: String,
    onAddKpi: () -> Unit
) {
    val colors = StreakThemeDefaults.colors
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "PERIOD: $period",
                style = StreakType.labelSm,
                color = colors.outlineMuted
            )
            McButton(
                text = "+ ADD KPI",
                onClick = onAddKpi,
                style = McButtonStyle.STONE,
                compact = true
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .background(colors.card)
                    .border(2.dp, colors.outline)
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "POINTS", style = StreakType.labelSm, color = colors.outlineMuted)
                Text(
                    text = "$earnedPoints / $totalPoints",
                    style = StreakType.headlineMd,
                    color = colors.onCard
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .background(colors.card)
                    .border(2.dp, colors.outline)
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "WEIGHTED %", style = StreakType.labelSm, color = colors.outlineMuted)
                Text(
                    text = "$weightedPercent%",
                    style = StreakType.headlineMd,
                    color = StreakPalette.Xp
                )
            }
        }

        if (hasWeightWarning) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StreakPalette.Error)
                    .border(2.dp, StreakPalette.Outline)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "ERR: weights sum to $totalWeight% (need 100%)",
                    style = StreakType.labelSm,
                    color = StreakPalette.OnError
                )
            }
        }
    }
}

@Composable
private fun KpiRowCard(
    kpi: KpiEntity,
    onToggle: () -> Unit
) {
    McStonePanel(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            McCheckbox(checked = kpi.isDone, onToggle = onToggle)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = kpi.title,
                    style = StreakType.titleMd,
                    color = StreakPalette.OnSurfaceStone
                )
                Text(
                    text = "${kpi.points} pts • ${kpi.weightPercent}% weight",
                    style = StreakType.bodyMd,
                    color = StreakPalette.OnSurfaceStone
                )
            }
        }
    }
}

@Composable
private fun EmptyInventoryCard(
    message: String,
    ctaLabel: String,
    onCta: () -> Unit
) {
    McStonePanel(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = message.lowercase(),
            style = StreakType.bodyMd,
            color = StreakPalette.OnSurfaceStone
        )
        Spacer(modifier = Modifier.height(10.dp))
        McButton(
            text = ctaLabel,
            onClick = onCta,
            style = McButtonStyle.PRIMARY,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun HabitCard(
    habit: HabitItemUi,
    fx: HomeFx,
    onToggle: () -> Unit,
    onEdit: () -> Unit
) {
    val id = habit.streak.id
    val isDone = fx.shownDone(id, habit.isDoneToday)
    val goalLabel = if (habit.streak.goalType == GoalType.WEEKLY.name) {
        "weekly • ${habit.streak.weeklyTarget}d/wk"
    } else {
        "daily habit"
    }

    McStonePanel(
        modifier = Modifier
            .fillMaxWidth()
            .fxAnchor(fx, "card$id"),
        goldFrame = isDone
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .fxAnchor(fx, "icon$id")
                    .slotPop(fx, id)
                    .then(
                        if (isDone) {
                            Modifier
                                .background(StreakPalette.PrimaryDeep)
                                .border(2.dp, StreakPalette.PrimaryGlow)
                        } else {
                            Modifier.mcSlotInset(bevelWidth = 2.dp, borderWidth = 1.dp)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                PixelItemIcon(icon = habit.icon, modifier = Modifier.size(24.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = habit.streak.name,
                    style = StreakType.titleMd,
                    color = StreakPalette.OnSurfaceStone
                )
                Text(
                    text = if (isDone) "$goalLabel • done today" else goalLabel,
                    style = StreakType.labelSm,
                    color = if (isDone) StreakPalette.Grass else StreakPalette.Outline
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            McButton(
                text = "EDIT",
                onClick = onEdit,
                style = McButtonStyle.DARK,
                compact = true
            )
            McButton(
                text = if (isDone) "DONE ✓" else "CHECK IN",
                onClick = onToggle,
                style = if (isDone) McButtonStyle.SLOT else McButtonStyle.PRIMARY,
                compact = true,
                modifier = Modifier.buttonPop(fx, id)
            )
        }
    }
}

@Composable
private fun IdeaQuickAddCard(
    onSave: (String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    McStonePanel(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "QUICK IDEA",
            style = StreakType.headlineMd,
            color = StreakPalette.OnSurfaceStone
        )
        Spacer(modifier = Modifier.height(8.dp))
        McInputField(
            value = title,
            onValueChange = { title = it },
            label = "app / project idea",
            placeholder = "e.g. offline pomodoro widget"
        )
        Spacer(modifier = Modifier.height(8.dp))
        McInputField(
            value = note,
            onValueChange = { note = it },
            label = "short note (optional)",
            placeholder = "rough thoughts, stack, why...",
            singleLine = false,
            minLines = 2
        )
        Spacer(modifier = Modifier.height(10.dp))
        McButton(
            text = "+ SAVE IDEA",
            onClick = {
                if (title.isNotBlank()) {
                    onSave(title, note)
                    title = ""
                    note = ""
                }
            },
            style = McButtonStyle.PRIMARY,
            enabled = title.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun IdeaCard(
    idea: IdeaEntity,
    onToggleDone: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    McStonePanel(
        modifier = Modifier.fillMaxWidth(),
        goldFrame = idea.isDone
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            McCheckbox(checked = idea.isDone, onToggle = onToggleDone)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = idea.title,
                    style = StreakType.titleMd.copy(
                        textDecoration = if (idea.isDone) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    color = StreakPalette.OnSurfaceStone
                )
                if (idea.note.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = idea.note,
                        style = StreakType.bodyMd,
                        color = StreakPalette.OnSurfaceStone
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End)
        ) {
            McButton(
                text = "EDIT",
                onClick = onEdit,
                style = McButtonStyle.DARK,
                compact = true
            )
            McButton(
                text = "DEL",
                onClick = onDelete,
                style = McButtonStyle.DANGER,
                compact = true
            )
        }
    }
}

@Composable
private fun EditCourseDialog(
    course: CourseEntity,
    sources: List<SourceEntity>,
    onDismiss: () -> Unit,
    onSave: (name: String, sourceId: Long?, totalEpisodes: Int, doneEpisodes: Int) -> Unit,
    onDelete: () -> Unit
) {
    var name by remember(course) { mutableStateOf(course.name) }
    var totalText by remember(course) { mutableStateOf(course.totalEpisodes.toString()) }
    var doneText by remember(course) { mutableStateOf(course.doneEpisodes.toString()) }
    var selectedSourceId by remember(course) { mutableStateOf(course.sourceId) }
    var confirmDelete by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        McStonePanel(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "EDIT COURSE",
                style = StreakType.headlineMd,
                color = StreakPalette.OnSurfaceStone
            )
            Spacer(modifier = Modifier.height(10.dp))
            McInputField(
                value = name,
                onValueChange = { name = it },
                label = "course title",
                placeholder = "course name"
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                McInputField(
                    value = doneText,
                    onValueChange = { doneText = it.filter(Char::isDigit) },
                    label = "done eps",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )
                McInputField(
                    value = totalText,
                    onValueChange = { totalText = it.filter(Char::isDigit) },
                    label = "total eps",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )
            }
            if (sources.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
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
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = src.name,
                                style = StreakType.labelSm,
                                color = if (active) StreakPalette.OnPrimary else StreakPalette.OnSurfaceSlot
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                McButton(
                    text = "CANCEL",
                    onClick = onDismiss,
                    style = McButtonStyle.SLOT,
                    compact = true,
                    modifier = Modifier.weight(1f)
                )
                McButton(
                    text = "SAVE",
                    onClick = {
                        val trimmed = name.trim()
                        if (trimmed.isNotEmpty()) {
                            val total = (totalText.toIntOrNull() ?: course.totalEpisodes).coerceAtLeast(1)
                            val done = (doneText.toIntOrNull() ?: course.doneEpisodes).coerceIn(0, total)
                            onSave(trimmed, selectedSourceId, total, done)
                        }
                    },
                    style = McButtonStyle.PRIMARY,
                    enabled = name.isNotBlank(),
                    compact = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (!confirmDelete) {
                McButton(
                    text = "DELETE COURSE",
                    onClick = { confirmDelete = true },
                    style = McButtonStyle.DANGER,
                    compact = true,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                McButton(
                    text = "TAP AGAIN TO DELETE",
                    onClick = onDelete,
                    style = McButtonStyle.DANGER,
                    compact = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun EditHabitDialog(
    streak: StreakEntity,
    onDismiss: () -> Unit,
    onSave: (name: String, icon: IconId, goalType: GoalType, weeklyTarget: Int) -> Unit,
    onDelete: () -> Unit
) {
    var name by remember(streak) { mutableStateOf(streak.name) }
    var selectedIcon by remember(streak) { mutableStateOf(IconId.fromKey(streak.icon)) }
    var goalType by remember(streak) {
        mutableStateOf(
            if (streak.goalType == GoalType.WEEKLY.name) GoalType.WEEKLY else GoalType.DAILY
        )
    }
    var weeklyTargetText by remember(streak) { mutableStateOf(streak.weeklyTarget.toString()) }
    var confirmDelete by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        McStonePanel(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "EDIT HABIT",
                style = StreakType.headlineMd,
                color = StreakPalette.OnSurfaceStone
            )
            Spacer(modifier = Modifier.height(10.dp))
            McInputField(
                value = name,
                onValueChange = { name = it },
                label = "habit name",
                placeholder = "e.g. github commit"
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "ICON",
                style = StreakType.pixelSm,
                color = StreakPalette.OnSurfaceStone
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconId.entries.take(9).forEach { icon ->
                    val picked = icon == selectedIcon
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .then(
                                if (picked) {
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
                        PixelItemIcon(icon = icon, modifier = Modifier.size(22.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GoalType.entries.forEach { g ->
                    val active = g == goalType
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(if (active) StreakPalette.Primary else StreakPalette.SurfaceSlot)
                            .border(2.dp, StreakPalette.Outline)
                            .clickable { goalType = g }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = g.name,
                            style = StreakType.labelSm,
                            color = if (active) StreakPalette.OnPrimary else StreakPalette.OnSurfaceSlot
                        )
                    }
                }
            }
            if (goalType == GoalType.WEEKLY) {
                Spacer(modifier = Modifier.height(8.dp))
                McInputField(
                    value = weeklyTargetText,
                    onValueChange = { weeklyTargetText = it.filter(Char::isDigit) },
                    label = "days per week (1-7)",
                    keyboardType = KeyboardType.Number
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                McButton(
                    text = "CANCEL",
                    onClick = onDismiss,
                    style = McButtonStyle.SLOT,
                    compact = true,
                    modifier = Modifier.weight(1f)
                )
                McButton(
                    text = "SAVE",
                    onClick = {
                        val trimmed = name.trim()
                        if (trimmed.isNotEmpty()) {
                            onSave(
                                trimmed,
                                selectedIcon,
                                goalType,
                                weeklyTargetText.toIntOrNull()?.coerceIn(1, 7) ?: 1
                            )
                        }
                    },
                    style = McButtonStyle.PRIMARY,
                    enabled = name.isNotBlank(),
                    compact = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (!confirmDelete) {
                McButton(
                    text = "DELETE HABIT",
                    onClick = { confirmDelete = true },
                    style = McButtonStyle.DANGER,
                    compact = true,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                McButton(
                    text = "TAP AGAIN TO DELETE",
                    onClick = onDelete,
                    style = McButtonStyle.DANGER,
                    compact = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun EditIdeaDialog(
    idea: IdeaEntity,
    onDismiss: () -> Unit,
    onSave: (title: String, note: String) -> Unit,
    onDelete: () -> Unit
) {
    var title by remember(idea) { mutableStateOf(idea.title) }
    var note by remember(idea) { mutableStateOf(idea.note) }

    Dialog(onDismissRequest = onDismiss) {
        McStonePanel(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "EDIT IDEA",
                style = StreakType.headlineMd,
                color = StreakPalette.OnSurfaceStone
            )
            Spacer(modifier = Modifier.height(10.dp))
            McInputField(
                value = title,
                onValueChange = { title = it },
                label = "idea title",
                placeholder = "app idea"
            )
            Spacer(modifier = Modifier.height(8.dp))
            McInputField(
                value = note,
                onValueChange = { note = it },
                label = "note",
                placeholder = "details...",
                singleLine = false,
                minLines = 3
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                McButton(
                    text = "CANCEL",
                    onClick = onDismiss,
                    style = McButtonStyle.SLOT,
                    compact = true,
                    modifier = Modifier.weight(1f)
                )
                McButton(
                    text = "SAVE",
                    onClick = {
                        if (title.isNotBlank()) onSave(title, note)
                    },
                    style = McButtonStyle.PRIMARY,
                    enabled = title.isNotBlank(),
                    compact = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            McButton(
                text = "DELETE IDEA",
                onClick = onDelete,
                style = McButtonStyle.DANGER,
                compact = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun EditDocumentDialog(
    doc: DocumentEntity,
    onDismiss: () -> Unit,
    onSave: (title: String) -> Unit,
    onDelete: () -> Unit
) {
    var title by remember(doc) { mutableStateOf(doc.title) }
    var confirmingDelete by remember(doc) { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        McStonePanel(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "EDIT DOC",
                style = StreakType.headlineMd,
                color = StreakPalette.OnSurfaceStone
            )
            Spacer(modifier = Modifier.height(10.dp))
            McInputField(
                value = title,
                onValueChange = { title = it },
                label = "document title"
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                McButton(
                    text = "CANCEL",
                    onClick = onDismiss,
                    style = McButtonStyle.SLOT,
                    compact = true,
                    modifier = Modifier.weight(1f)
                )
                McButton(
                    text = "SAVE",
                    onClick = { onSave(title) },
                    style = McButtonStyle.PRIMARY,
                    enabled = title.isNotBlank(),
                    compact = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            McButton(
                text = if (confirmingDelete) "TAP AGAIN TO DELETE" else "DELETE DOC",
                onClick = { if (confirmingDelete) onDelete() else confirmingDelete = true },
                style = McButtonStyle.DANGER,
                compact = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
