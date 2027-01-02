package com.streaknotfound.app.ui.home

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.streaknotfound.app.data.local.entity.CourseEntity
import com.streaknotfound.app.data.local.entity.DocumentEntity
import com.streaknotfound.app.data.local.entity.IdeaEntity
import com.streaknotfound.app.data.local.entity.KpiEntity
import com.streaknotfound.app.data.local.entity.SourceEntity
import com.streaknotfound.app.data.local.entity.StreakEntity
import com.streaknotfound.app.data.repository.TrackerRepository
import com.streaknotfound.app.data.repository.toDomainEntries
import com.streaknotfound.app.domain.KpiCalculator
import com.streaknotfound.app.domain.ProgressBounds
import com.streaknotfound.app.domain.StreakCalculator
import com.streaknotfound.app.domain.XpCalculator
import com.streaknotfound.app.domain.model.DialogueState
import com.streaknotfound.app.domain.model.GoalType
import com.streaknotfound.app.domain.model.IconId
import com.streaknotfound.app.domain.model.KpiItemInput
import com.streaknotfound.app.domain.model.KpiSummary
import com.streaknotfound.app.domain.model.StreakStats
import com.streaknotfound.app.domain.model.XpProgress
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

enum class HomeTab {
    HABITS,
    LEARN,
    DOCS,
    KPIS,
    IDEAS
}

data class HabitItemUi(
    val streak: StreakEntity,
    val icon: IconId,
    val isDoneToday: Boolean
)

data class HotbarSlotUi(
    val slotIndex: Int,
    val streak: StreakEntity?,
    val icon: IconId?,
    val isDoneToday: Boolean
)

data class HomeUiState(
    val today: LocalDate = LocalDate.now(),
    val currentPeriod: String = "",
    val darkTheme: Boolean = true,
    val streakStats: StreakStats = StreakStats(0, 0, 0, false, null),
    val isEveningRisk: Boolean = false,
    val hoursUntilMidnight: Long = 0L,
    val xpProgress: XpProgress = XpCalculator.calculateProgress(0),
    val dialogueState: DialogueState = DialogueState.IDLE,
    val hotbarSlots: List<HotbarSlotUi> = emptyList(),
    val habits: List<HabitItemUi> = emptyList(),
    val selectedTab: HomeTab = HomeTab.HABITS,
    val sources: List<SourceEntity> = emptyList(),
    val selectedSourceFilterId: Long? = null,
    val courses: List<CourseEntity> = emptyList(),
    val documents: List<DocumentEntity> = emptyList(),
    val kpis: List<KpiEntity> = emptyList(),
    val kpiSummary: KpiSummary = KpiCalculator.calculate(emptyList()),
    val ideas: List<IdeaEntity> = emptyList(),
    val lastActionHint: String? = null
)

class HomeViewModel(
    private val repository: TrackerRepository
) : ViewModel() {

    private val selectedTab = MutableStateFlow(HomeTab.HABITS)
    private val selectedSourceFilterId = MutableStateFlow<Long?>(null)
    private val transientDialogue = MutableStateFlow<DialogueState?>(null)
    private val lastActionHint = MutableStateFlow<String?>(null)
    private var lastActionAt = -2_000L

    private val baseDataFlow = combine(
        repository.streaks,
        repository.sources,
        repository.courses,
        repository.documents,
        repository.allKpis
    ) { streaks, sources, courses, documents, kpis ->
        BaseData(streaks, sources, courses, documents, kpis)
    }

    private val logAndPrefFlow = combine(
        repository.progressLogs,
        repository.achievementUnlocks,
        repository.prefs.state,
        repository.clockRevision,
        repository.ideas
    ) { logs, unlocks, prefs, _, ideas ->
        LogAndPrefData(logs, unlocks, prefs, ideas)
    }

    private val uiControlsFlow = combine(
        selectedTab,
        selectedSourceFilterId,
        transientDialogue,
        lastActionHint
    ) { tab, sourceFilter, dialogue, hint ->
        UiControls(tab, sourceFilter, dialogue, hint)
    }

    val uiState: StateFlow<HomeUiState> = combine(
        baseDataFlow,
        logAndPrefFlow,
        uiControlsFlow
    ) { data, aux, controls ->
        val logs = aux.logs
        val unlocks = aux.unlocks
        val prefs = aux.prefs
        val ideas = aux.ideas
        val today = repository.clock.today()
        val nowDateTime = repository.clock.nowDateTime()
        val period = repository.clock.currentPeriod()
        val domainEntries = logs.toDomainEntries()
        val activeDates = StreakCalculator.activeDatesFromLogs(domainEntries)
        val stats = StreakCalculator.calculateDailyStreak(activeDates, today)
        val isRisk = StreakCalculator.isEveningAtRisk(
            checkedInToday = stats.checkedInToday,
            nowDateTime = nowDateTime,
            forcedByDebug = repository.clock.isForcedEveningRisk()
        )
        val doneStreakIds = StreakCalculator.completedStreakIdsOnDate(domainEntries, today)

        val totalXp = (logs.sumOf { it.xpDelta } + unlocks.size * XpCalculator.XP_ACHIEVEMENT)
            .coerceAtLeast(0)
        val xpProgress = XpCalculator.calculateProgress(totalXp)

        val hotbarSlots = (0 until 9).map { idx ->
            val streak = data.streaks.getOrNull(idx)
            HotbarSlotUi(
                slotIndex = idx,
                streak = streak,
                icon = streak?.let { IconId.fromKey(it.icon) },
                isDoneToday = streak != null && streak.id in doneStreakIds
            )
        }

        val habits = data.streaks.map { streak ->
            HabitItemUi(
                streak = streak,
                icon = IconId.fromKey(streak.icon),
                isDoneToday = streak.id in doneStreakIds
            )
        }

        val filteredCourses = if (controls.sourceFilterId == null) {
            data.courses
        } else {
            data.courses.filter { it.sourceId == controls.sourceFilterId }
        }

        val periodKpis = data.kpis.filter { it.period == period }
        val kpiSummary = KpiCalculator.calculate(
            periodKpis.map { KpiItemInput(it.points, it.weightPercent, it.isDone) }
        )

        val defaultDialogue = when {
            isRisk -> DialogueState.EVENING_RISK
            stats.checkedInToday -> DialogueState.CHECK_IN
            data.streaks.isEmpty() && data.courses.isEmpty() && data.documents.isEmpty() && periodKpis.isEmpty() ->
                DialogueState.EMPTY
            else -> DialogueState.IDLE
        }

        HomeUiState(
            today = today,
            currentPeriod = period,
            darkTheme = prefs.darkTheme,
            streakStats = stats,
            isEveningRisk = isRisk,
            hoursUntilMidnight = StreakCalculator.hoursUntilMidnight(nowDateTime),
            xpProgress = xpProgress,
            dialogueState = controls.dialogue ?: defaultDialogue,
            hotbarSlots = hotbarSlots,
            habits = habits,
            selectedTab = controls.tab,
            sources = data.sources,
            selectedSourceFilterId = controls.sourceFilterId,
            courses = filteredCourses,
            documents = data.documents,
            kpis = periodKpis,
            kpiSummary = kpiSummary,
            ideas = ideas,
            lastActionHint = controls.hint
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(
            today = repository.clock.today(),
            currentPeriod = repository.clock.currentPeriod(),
            darkTheme = repository.prefs.current.darkTheme
        )
    )

    // imports, widgets and old cached state also change the data, only taps here should animate
    fun actedJustNow(): Boolean = SystemClock.uptimeMillis() - lastActionAt < 2_000

    fun selectTab(tab: HomeTab) {
        selectedTab.value = tab
    }

    fun selectSourceFilter(sourceId: Long?) {
        selectedSourceFilterId.value = sourceId
    }

    fun toggleTheme() {
        repository.prefs.toggleTheme()
    }

    fun toggleHotbarSlot(streak: StreakEntity) {
        lastActionAt = SystemClock.uptimeMillis()
        viewModelScope.launch {
            val outcome = repository.toggleStreakCheckInToday(streak.id)
            if (outcome != null) {
                transientDialogue.value = DialogueState.CHECK_IN
                lastActionHint.value = "${streak.name}: checked in (+${outcome.xpEarned} XP)"
            } else {
                transientDialogue.value = DialogueState.IDLE
                lastActionHint.value = "${streak.name}: unchecked"
            }
        }
    }

    fun incrementCourse(course: CourseEntity) {
        lastActionAt = SystemClock.uptimeMillis()
        viewModelScope.launch {
            val outcome = repository.incrementCourseEpisode(course.id) ?: return@launch
            val nextDone = ProgressBounds.incrementEpisode(course.doneEpisodes, course.totalEpisodes)
            val finished = ProgressBounds.isCourseComplete(nextDone, course.totalEpisodes)
            transientDialogue.value = if (finished) DialogueState.COURSE_FINISHED else DialogueState.CHECK_IN
            lastActionHint.value = "${course.name}: $nextDone/${course.totalEpisodes} (+${outcome.xpEarned} XP)"
        }
    }

    fun undoCourse(course: CourseEntity) {
        viewModelScope.launch {
            if (repository.undoCourseEpisode(course.id)) {
                lastActionHint.value = "${course.name}: undone"
            }
        }
    }

    fun updateCourse(
        courseId: Long,
        name: String,
        sourceId: Long?,
        totalEpisodes: Int,
        doneEpisodes: Int
    ) {
        viewModelScope.launch {
            if (repository.updateCourse(courseId, name, sourceId, totalEpisodes, doneEpisodes)) {
                lastActionHint.value = "updated course: ${name.trim()}"
            }
        }
    }

    fun deleteCourse(courseId: Long) {
        viewModelScope.launch {
            repository.deleteCourse(courseId)
            lastActionHint.value = "course removed"
        }
    }

    fun updateHabit(
        streakId: Long,
        name: String,
        icon: IconId,
        goalType: GoalType,
        weeklyTarget: Int
    ) {
        viewModelScope.launch {
            if (repository.updateStreak(streakId, name, icon, goalType, weeklyTarget)) {
                lastActionHint.value = "updated habit: ${name.trim()}"
            }
        }
    }

    fun deleteHabit(streakId: Long) {
        viewModelScope.launch {
            repository.deleteStreak(streakId)
            lastActionHint.value = "habit removed"
        }
    }

    fun addIdea(title: String, note: String) {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            repository.addIdea(trimmed, note)
            lastActionHint.value = "saved idea: $trimmed"
        }
    }

    fun updateIdea(id: Long, title: String, note: String) {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            if (repository.updateIdea(id, trimmed, note)) {
                lastActionHint.value = "updated idea: $trimmed"
            }
        }
    }

    fun toggleIdeaDone(id: Long) {
        viewModelScope.launch {
            repository.toggleIdeaDone(id)
        }
    }

    fun deleteIdea(id: Long) {
        viewModelScope.launch {
            repository.deleteIdea(id)
            lastActionHint.value = "idea removed"
        }
    }

    fun tapDocBlock(doc: DocumentEntity, blockIndex1Based: Int) {
        lastActionAt = SystemClock.uptimeMillis()
        viewModelScope.launch {
            val target = ProgressBounds.tapDocBlock(doc.progressPercent, blockIndex1Based)
            val outcome = repository.tapDocumentBlock(doc.id, blockIndex1Based)
            if (outcome != null) {
                transientDialogue.value = if (ProgressBounds.isDocComplete(target)) {
                    DialogueState.DOC_100
                } else {
                    DialogueState.CHECK_IN
                }
                lastActionHint.value = "${doc.title}: $target% (+${outcome.xpEarned} XP)"
            } else {
                lastActionHint.value = "${doc.title}: $target%"
            }
        }
    }

    fun stepDoc(doc: DocumentEntity, deltaSteps: Int) {
        lastActionAt = SystemClock.uptimeMillis()
        viewModelScope.launch {
            val target = ProgressBounds.stepDocPercent(doc.progressPercent, deltaSteps)
            val outcome = repository.stepDocumentPercent(doc.id, deltaSteps)
            if (outcome != null) {
                transientDialogue.value = if (ProgressBounds.isDocComplete(target)) {
                    DialogueState.DOC_100
                } else {
                    DialogueState.CHECK_IN
                }
                lastActionHint.value = "${doc.title}: $target% (+${outcome.xpEarned} XP)"
            } else {
                lastActionHint.value = "${doc.title}: $target%"
            }
        }
    }

    fun renameDoc(doc: DocumentEntity, title: String) {
        viewModelScope.launch {
            repository.renameDocument(doc.id, title)
            lastActionHint.value = "${title.trim()}: renamed"
        }
    }

    fun deleteDoc(doc: DocumentEntity) {
        viewModelScope.launch {
            repository.deleteDocument(doc.id)
            lastActionHint.value = "${doc.title}: deleted"
        }
    }

    fun toggleKpi(kpi: KpiEntity) {
        lastActionAt = SystemClock.uptimeMillis()
        viewModelScope.launch {
            val outcome = repository.toggleKpiDone(kpi.id)
            if (outcome != null) {
                transientDialogue.value = DialogueState.KPI_DONE
                lastActionHint.value = "${kpi.title}: done (+${outcome.xpEarned} XP)"
            }
        }
    }

    fun archiveAndResetCurrentKpis() {
        viewModelScope.launch {
            val current = repository.clock.currentPeriod()
            val next = runCatching { YearMonth.parse(current).plusMonths(1).toString() }
                .getOrDefault(current)
            repository.archiveAndResetKpis(currentPeriod = current, nextPeriod = next)
            lastActionHint.value = "archived $current -> reset for $next"
        }
    }

    private data class BaseData(
        val streaks: List<StreakEntity>,
        val sources: List<SourceEntity>,
        val courses: List<CourseEntity>,
        val documents: List<DocumentEntity>,
        val kpis: List<KpiEntity>
    )

    private data class LogAndPrefData(
        val logs: List<com.streaknotfound.app.data.local.entity.ProgressLogEntity>,
        val unlocks: List<com.streaknotfound.app.data.local.entity.AchievementUnlockEntity>,
        val prefs: com.streaknotfound.app.data.prefs.UserPrefs,
        val ideas: List<IdeaEntity>
    )

    private data class UiControls(
        val tab: HomeTab,
        val sourceFilterId: Long?,
        val dialogue: DialogueState?,
        val hint: String?
    )

    class Factory(private val repository: TrackerRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = HomeViewModel(repository) as T
    }
}
