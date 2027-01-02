package com.streaknotfound.app.domain

import com.streaknotfound.app.domain.model.HeatmapDay
import com.streaknotfound.app.domain.model.HeatmapDayStatus
import com.streaknotfound.app.domain.model.ItemType
import com.streaknotfound.app.domain.model.ProgressEntry
import com.streaknotfound.app.domain.model.RespawnCheckResult
import com.streaknotfound.app.domain.model.StreakStats
import com.streaknotfound.app.domain.model.WidgetVisualState
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

/**
 * Pure-Kotlin streak calculation engine.
 * Operates strictly on calendar LocalDates so DST 23h/25h transitions and timezone changes
 * never corrupt historical streaks or cause off-by-one rollovers.
 */
object StreakCalculator {

    const val EVENING_RISK_START_HOUR: Int = 18

    /**
     * Resolves dates that have net positive progress for at least one (itemType, itemId).
     * Ensures undoing an action completely on an otherwise empty day does not leave a ghost check-in.
     */
    fun activeDatesFromLogs(entries: List<ProgressEntry>): Set<LocalDate> {
        if (entries.isEmpty()) return emptySet()
        val netByDateAndItem = HashMap<Triple<LocalDate, ItemType, Long>, Int>()
        for (entry in entries) {
            val key = Triple(entry.date, entry.itemType, entry.itemId)
            netByDateAndItem[key] = (netByDateAndItem[key] ?: 0) + entry.delta
        }
        val active = HashSet<LocalDate>()
        for ((key, netDelta) in netByDateAndItem) {
            if (netDelta > 0) {
                active.add(key.first)
            }
        }
        return active
    }

    /**
     * Returns the set of streak IDs with net positive check-ins on [date].
     */
    fun completedStreakIdsOnDate(entries: List<ProgressEntry>, date: LocalDate): Set<Long> {
        val netById = HashMap<Long, Int>()
        for (entry in entries) {
            if (entry.date == date && entry.itemType == ItemType.STREAK) {
                netById[entry.itemId] = (netById[entry.itemId] ?: 0) + entry.delta
            }
        }
        return netById.filterValues { it > 0 }.keys
    }

    /**
     * Maximum number of distinct streak slots completed in any single calendar day.
     */
    fun maxDistinctStreaksCompletedInOneDay(entries: List<ProgressEntry>): Int {
        val netByDateAndStreak = HashMap<Pair<LocalDate, Long>, Int>()
        for (entry in entries) {
            if (entry.itemType == ItemType.STREAK) {
                val key = entry.date to entry.itemId
                netByDateAndStreak[key] = (netByDateAndStreak[key] ?: 0) + entry.delta
            }
        }
        val countsPerDay = HashMap<LocalDate, Int>()
        for ((key, net) in netByDateAndStreak) {
            if (net > 0) {
                countsPerDay[key.first] = (countsPerDay[key.first] ?: 0) + 1
            }
        }
        return countsPerDay.values.maxOrNull() ?: 0
    }

    /**
     * Calculates daily streak stats up to [today] (ignores future-dated entries if clock shifted back).
     */
    fun calculateDailyStreak(
        activeDates: Set<LocalDate>,
        today: LocalDate,
        savedDates: Set<LocalDate> = emptySet()
    ): StreakStats {
        val validDates = activeDates.filter { !it.isAfter(today) }.toSet()
        if (validDates.isEmpty()) {
            return StreakStats(
                current = 0,
                best = 0,
                totalActiveDays = 0,
                checkedInToday = false,
                lastActiveDate = null
            )
        }

        val checkedInToday = today in validDates
        val yesterday = today.minusDays(1)
        val anchor = when {
            checkedInToday -> today
            yesterday in validDates || yesterday in savedDates -> yesterday
            else -> null
        }

        val current = if (anchor != null) runLengthEndingOn(anchor, validDates, savedDates) else 0

        val sorted = validDates.sorted()
        var best = 0
        var run = 0
        var prev: LocalDate? = null
        for (date in sorted) {
            var next = prev?.plusDays(1)
            while (next != null && next != date && next in savedDates) next = next.plusDays(1)
            run = if (next == date) run + 1 else 1
            if (run > best) best = run
            prev = date
        }

        return StreakStats(
            current = current,
            best = best,
            totalActiveDays = validDates.size,
            checkedInToday = checkedInToday,
            lastActiveDate = sorted.last()
        )
    }

    /**
     * Calculates weekly streak stats using ISO Monday-Sunday weeks.
     * A week is satisfied when at least [weeklyTarget] distinct days are logged within that week.
     * Current streak counts consecutive satisfied weeks ending on the current week (if already met)
     * or the immediately preceding week (while the current week is still open).
     */
    fun calculateWeeklyStreak(
        activeDates: Set<LocalDate>,
        today: LocalDate,
        weeklyTarget: Int = 1
    ): StreakStats {
        val target = weeklyTarget.coerceIn(1, 7)
        val validDates = activeDates.filter { !it.isAfter(today) }.toSet()
        if (validDates.isEmpty()) {
            return StreakStats(
                current = 0,
                best = 0,
                totalActiveDays = 0,
                checkedInToday = false,
                lastActiveDate = null
            )
        }

        val daysPerWeekStart = HashMap<LocalDate, Int>()
        for (date in validDates) {
            val weekStart = startOfIsoWeek(date)
            daysPerWeekStart[weekStart] = (daysPerWeekStart[weekStart] ?: 0) + 1
        }

        val completedWeeks = daysPerWeekStart
            .filterValues { it >= target }
            .keys
            .toSet()

        val thisWeek = startOfIsoWeek(today)
        val lastWeek = thisWeek.minusWeeks(1)

        val anchorWeek = when {
            thisWeek in completedWeeks -> thisWeek
            lastWeek in completedWeeks -> lastWeek
            else -> null
        }

        var current = 0
        if (anchorWeek != null) {
            var cursor: LocalDate = anchorWeek
            while (cursor in completedWeeks) {
                current++
                cursor = cursor.minusWeeks(1)
            }
        }

        val sortedWeeks = completedWeeks.sorted()
        var best = 0
        var run = 0
        var prevWeek: LocalDate? = null
        for (week in sortedWeeks) {
            run = if (prevWeek?.plusWeeks(1) == week) run + 1 else 1
            if (run > best) best = run
            prevWeek = week
        }

        return StreakStats(
            current = current,
            best = best,
            totalActiveDays = validDates.size,
            checkedInToday = today in validDates,
            lastActiveDate = validDates.maxOrNull()
        )
    }

    /**
     * Detects whether a previously active daily streak broke (missed at least one full day)
     * and has not yet been acknowledged via the Respawn screen.
     */
    fun detectBrokenStreak(
        activeDates: Set<LocalDate>,
        today: LocalDate,
        lastAcknowledgedBrokenDate: LocalDate?,
        savedDates: Set<LocalDate> = emptySet()
    ): RespawnCheckResult {
        val validDates = activeDates.filter { !it.isAfter(today) }.toSet()
        if (validDates.isEmpty()) {
            return RespawnCheckResult(false, 0, null)
        }
        val stats = calculateDailyStreak(validDates, today, savedDates)
        if (stats.current > 0) {
            return RespawnCheckResult(false, 0, stats.lastActiveDate)
        }
        val lastDate = stats.lastActiveDate ?: return RespawnCheckResult(false, 0, null)
        if (lastAcknowledgedBrokenDate != null && !lastDate.isAfter(lastAcknowledgedBrokenDate)) {
            return RespawnCheckResult(false, 0, lastDate)
        }
        val previousRun = runLengthEndingOn(lastDate, validDates, savedDates)
        return RespawnCheckResult(
            shouldShowRespawn = previousRun > 0,
            previousStreakLength = previousRun,
            lastActiveDate = lastDate
        )
    }

    /**
     * Evening-at-risk is active after 18:00 local time whenever the user has not checked in today.
     */
    fun isEveningAtRisk(
        checkedInToday: Boolean,
        nowDateTime: LocalDateTime,
        forcedByDebug: Boolean = false
    ): Boolean {
        if (checkedInToday) return false
        if (forcedByDebug) return true
        return nowDateTime.hour >= EVENING_RISK_START_HOUR
    }

    fun hoursUntilMidnight(nowDateTime: LocalDateTime): Long {
        val nextMidnight = nowDateTime.toLocalDate().plusDays(1).atStartOfDay()
        val minutes = ChronoUnit.MINUTES.between(nowDateTime, nextMidnight).coerceAtLeast(0)
        return (minutes + 59) / 60
    }

    fun resolveWidgetState(
        checkedInToday: Boolean,
        allHotbarDone: Boolean,
        isEveningRisk: Boolean
    ): WidgetVisualState = when {
        allHotbarDone && checkedInToday -> WidgetVisualState.ALL_DONE
        checkedInToday -> WidgetVisualState.DONE
        isEveningRisk -> WidgetVisualState.EVENING_AT_RISK
        else -> WidgetVisualState.NOT_DONE
    }

    /**
     * Builds a chronological list of [days] heatmap cells ending on [today].
     */
    fun buildHeatmap(
        activeDates: Set<LocalDate>,
        today: LocalDate,
        days: Int = 28,
        savedDates: Set<LocalDate> = emptySet()
    ): List<HeatmapDay> {
        val count = days.coerceAtLeast(1)
        val start = today.minusDays((count - 1).toLong())
        return (0 until count).map { offset ->
            val date = start.plusDays(offset.toLong())
            val done = date in activeDates
            val status = when {
                date == today && done -> HeatmapDayStatus.TODAY_DONE
                date == today -> HeatmapDayStatus.TODAY_PENDING
                done -> HeatmapDayStatus.DONE
                date in savedDates -> HeatmapDayStatus.SAVED
                else -> HeatmapDayStatus.MISSED
            }
            HeatmapDay(date = date, status = status)
        }
    }

    private fun runLengthEndingOn(
        end: LocalDate,
        activeDates: Set<LocalDate>,
        savedDates: Set<LocalDate>
    ): Int {
        var length = 0
        var cursor = end
        while (true) {
            if (cursor in activeDates) length++ else if (cursor !in savedDates) return length
            cursor = cursor.minusDays(1)
        }
    }

    private fun startOfIsoWeek(date: LocalDate): LocalDate =
        date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
}
