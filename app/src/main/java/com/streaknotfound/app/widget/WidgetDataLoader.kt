package com.streaknotfound.app.widget

import android.content.Context
import com.streaknotfound.app.ClockProvider
import com.streaknotfound.app.data.local.AppDatabase
import com.streaknotfound.app.data.prefs.UserPrefsRepository
import com.streaknotfound.app.data.repository.toDomainEntries
import com.streaknotfound.app.designsystem.DialogueStrings
import com.streaknotfound.app.domain.KpiCalculator
import com.streaknotfound.app.domain.ProgressBounds
import com.streaknotfound.app.domain.StreakCalculator
import com.streaknotfound.app.domain.TotemCalculator
import com.streaknotfound.app.domain.model.DialogueState
import com.streaknotfound.app.domain.model.IconId
import com.streaknotfound.app.domain.model.KpiItemInput
import com.streaknotfound.app.domain.model.WidgetVisualState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

data class WidgetCourseItem(
    val id: Long,
    val name: String,
    val doneEpisodes: Int,
    val totalEpisodes: Int,
    val isComplete: Boolean
)

data class WidgetDocItem(
    val id: Long,
    val title: String,
    val progressPercent: Int
)

data class WidgetHotbarSlot(
    val streakId: Long?,
    val icon: IconId?,
    val isDoneToday: Boolean
)

data class WidgetHabitItem(
    val id: Long,
    val name: String,
    val icon: IconId,
    val isDoneToday: Boolean
)

data class FullWidgetSnapshot(
    val streakCount: Int,
    val checkedInToday: Boolean,
    val statusLabel: String,
    val bubbleLine: String,
    val visualState: WidgetVisualState,
    val darkTheme: Boolean,
    val kpiWeightedPercent: Int,
    val kpiFilledSegments: Int,
    val hotbarSlots: List<WidgetHotbarSlot>,
    val habits: List<WidgetHabitItem>,
    val topCourses: List<WidgetCourseItem>,
    val widgetCourses: List<WidgetCourseItem>,
    val nextUnfinishedDoc: WidgetDocItem?
)

object WidgetDataLoader {

    private val refreshMutex = Mutex()
    private val _latest = MutableStateFlow<FullWidgetSnapshot?>(null)
    val latest: StateFlow<FullWidgetSnapshot?> = _latest.asStateFlow()

    // glance does not rerun provideGlance while a session is alive, so widgets observe latest instead
    suspend fun refresh(context: Context): FullWidgetSnapshot = refreshMutex.withLock {
        load(context).also { _latest.value = it }
    }

    private suspend fun load(context: Context): FullWidgetSnapshot = withContext(Dispatchers.IO) {
        val db = AppDatabase.getInstance(context)
        val prefs = UserPrefsRepository(context).current
        val clock = ClockProvider.appClock
        val today = clock.today()
        val now = clock.nowDateTime()
        val period = clock.currentPeriod()

        val streaks = db.streakDao().getAll()
        val courses = db.courseDao().getAll()
        val docs = db.documentDao().getAll()
        val kpis = db.kpiDao().getByPeriod(period)
        val logs = db.progressLogDao().getAll().toDomainEntries()

        val activeDates = StreakCalculator.activeDatesFromLogs(logs)
        val totems = TotemCalculator.calculate(activeDates, today, prefs.totemStartDate)
        val stats = StreakCalculator.calculateDailyStreak(activeDates, today, totems.savedDates)
        val doneStreakIds = StreakCalculator.completedStreakIdsOnDate(logs, today)

        val hotbarSlots = (0 until 9).map { idx ->
            val s = streaks.getOrNull(idx)
            WidgetHotbarSlot(
                streakId = s?.id,
                icon = s?.let { IconId.fromKey(it.icon) },
                isDoneToday = s != null && s.id in doneStreakIds
            )
        }

        val widgetHabits = streaks.take(5).map { s ->
            WidgetHabitItem(
                id = s.id,
                name = s.name,
                icon = IconId.fromKey(s.icon),
                isDoneToday = s.id in doneStreakIds
            )
        }

        val allSortedCourses = courses.sortedWith(
            compareBy<com.streaknotfound.app.data.local.entity.CourseEntity> {
                ProgressBounds.isCourseComplete(it.doneEpisodes, it.totalEpisodes)
            }.thenByDescending { it.updatedAtMillis }
        ).map { c ->
            WidgetCourseItem(
                id = c.id,
                name = c.name,
                doneEpisodes = c.doneEpisodes,
                totalEpisodes = c.totalEpisodes,
                isComplete = ProgressBounds.isCourseComplete(c.doneEpisodes, c.totalEpisodes)
            )
        }
        val sortedCourses = allSortedCourses.take(2)
        val widgetCourses = allSortedCourses.take(4)

        val nextDoc = docs
            .firstOrNull { !ProgressBounds.isDocComplete(it.progressPercent) }
            ?.let { WidgetDocItem(it.id, it.title, it.progressPercent) }

        val kpiSummary = KpiCalculator.calculate(
            kpis.map { KpiItemInput(it.points, it.weightPercent, it.isDone) }
        )

        val allHotbarDone = streaks.isNotEmpty() && streaks.take(9).all { it.id in doneStreakIds }
        val isRisk = StreakCalculator.isEveningAtRisk(
            checkedInToday = stats.checkedInToday,
            nowDateTime = now,
            forcedByDebug = clock.isForcedEveningRisk()
        )
        val visualState = StreakCalculator.resolveWidgetState(
            checkedInToday = stats.checkedInToday,
            allHotbarDone = allHotbarDone,
            isEveningRisk = isRisk
        )

        val statusLabel = when (visualState) {
            WidgetVisualState.ALL_DONE -> "all done"
            WidgetVisualState.EVENING_AT_RISK -> "evening risk"
            WidgetVisualState.DONE -> "streak found"
            WidgetVisualState.NOT_DONE -> if (stats.current > 0) "streak found" else "streak not found"
        }

        val rawBubble = when (visualState) {
            WidgetVisualState.EVENING_AT_RISK -> "night is coming"
            WidgetVisualState.ALL_DONE -> "all slots cleared."
            else -> DialogueStrings.pick(context, today, DialogueState.WIDGET_SHORT)
        }
        val bubble = if (rawBubble.length > 28) rawBubble.take(28) else rawBubble

        FullWidgetSnapshot(
            streakCount = stats.current,
            checkedInToday = stats.checkedInToday,
            statusLabel = statusLabel,
            bubbleLine = bubble,
            visualState = visualState,
            darkTheme = prefs.darkTheme,
            kpiWeightedPercent = kpiSummary.weightedPercent,
            kpiFilledSegments = (kpiSummary.weightedPercent / 10).coerceIn(0, 10),
            hotbarSlots = hotbarSlots,
            habits = widgetHabits,
            topCourses = sortedCourses,
            widgetCourses = widgetCourses,
            nextUnfinishedDoc = nextDoc
        )
    }
}
