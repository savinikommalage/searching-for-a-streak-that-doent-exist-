package com.streaknotfound.app.domain

import com.streaknotfound.app.domain.model.HeatmapDayStatus
import com.streaknotfound.app.domain.model.ItemType
import com.streaknotfound.app.domain.model.ProgressEntry
import com.streaknotfound.app.domain.model.WidgetVisualState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime

class StreakCalculatorTest {

    @Test
    fun `empty logs yield zero streak and not checked in`() {
        val today = LocalDate.of(2026, 12, 13)
        val stats = StreakCalculator.calculateDailyStreak(emptySet(), today)
        assertEquals(0, stats.current)
        assertEquals(0, stats.best)
        assertEquals(0, stats.totalActiveDays)
        assertFalse(stats.checkedInToday)
        assertNull(stats.lastActiveDate)
    }

    @Test
    fun `consecutive days ending today count properly`() {
        val today = LocalDate.of(2026, 12, 13)
        val dates = setOf(
            today.minusDays(3),
            today.minusDays(2),
            today.minusDays(1),
            today
        )
        val stats = StreakCalculator.calculateDailyStreak(dates, today)
        assertEquals(4, stats.current)
        assertEquals(4, stats.best)
        assertEquals(4, stats.totalActiveDays)
        assertTrue(stats.checkedInToday)
    }

    @Test
    fun `streak stays alive if checked in yesterday before midnight rollover`() {
        val today = LocalDate.of(2026, 12, 13)
        val dates = setOf(
            today.minusDays(3),
            today.minusDays(2),
            today.minusDays(1)
        )
        val stats = StreakCalculator.calculateDailyStreak(dates, today)
        assertEquals(3, stats.current)
        assertEquals(3, stats.best)
        assertFalse(stats.checkedInToday)
    }

    @Test
    fun `missed full day breaks current streak while preserving best and total`() {
        val today = LocalDate.of(2026, 12, 13)
        val dates = setOf(
            today.minusDays(6),
            today.minusDays(5),
            today.minusDays(4),
            today.minusDays(3),
            today.minusDays(2) // missed yesterday (minusDays(1)) and today
        )
        val stats = StreakCalculator.calculateDailyStreak(dates, today)
        assertEquals(0, stats.current)
        assertEquals(5, stats.best)
        assertEquals(5, stats.totalActiveDays)
        assertFalse(stats.checkedInToday)
    }

    @Test
    fun `day rollover across midnight transitions checkedInToday and breaks after full missed day`() {
        val zone = ZoneId.of("UTC")
        val beforeMidnight = Clock.fixed(
            ZonedDateTime.of(2026, 12, 13, 23, 59, 59, 0, zone).toInstant(),
            zone
        )
        val afterMidnight = Clock.fixed(
            ZonedDateTime.of(2026, 12, 14, 0, 0, 1, 0, zone).toInstant(),
            zone
        )
        val nextMidnightMissed = Clock.fixed(
            ZonedDateTime.of(2026, 12, 15, 0, 0, 1, 0, zone).toInstant(),
            zone
        )

        val activeDates = setOf(LocalDate.of(2026, 12, 12), LocalDate.of(2026, 12, 13))

        val s1 = StreakCalculator.calculateDailyStreak(activeDates, LocalDate.now(beforeMidnight))
        assertEquals(2, s1.current)
        assertTrue(s1.checkedInToday)

        val s2 = StreakCalculator.calculateDailyStreak(activeDates, LocalDate.now(afterMidnight))
        assertEquals(2, s2.current)
        assertFalse(s2.checkedInToday)

        val s3 = StreakCalculator.calculateDailyStreak(activeDates, LocalDate.now(nextMidnightMissed))
        assertEquals(0, s3.current)
        assertEquals(2, s3.best)
    }

    @Test
    fun `DST spring forward 23-hour day preserves streak`() {
        val ny = ZoneId.of("America/New_York")
        // 2026-03-08 is US DST spring forward (02:00 -> 03:00, 23-hour day)
        val d1 = ZonedDateTime.of(2026, 3, 7, 22, 0, 0, 0, ny).toLocalDate()
        val d2 = ZonedDateTime.of(2026, 3, 8, 22, 0, 0, 0, ny).toLocalDate()
        val d3 = ZonedDateTime.of(2026, 3, 9, 8, 0, 0, 0, ny).toLocalDate()

        val stats = StreakCalculator.calculateDailyStreak(setOf(d1, d2, d3), d3)
        assertEquals(3, stats.current)
        assertEquals(3, stats.best)
    }

    @Test
    fun `DST fall back 25-hour day preserves streak without double counting`() {
        val ny = ZoneId.of("America/New_York")
        // 2026-11-01 is US DST fall back (02:00 -> 01:00, 25-hour day)
        val d1 = ZonedDateTime.of(2026, 10, 31, 23, 0, 0, 0, ny).toLocalDate()
        val d2Early = ZonedDateTime.of(2026, 11, 1, 1, 30, 0, 0, ny).toLocalDate()
        val d2Late = ZonedDateTime.of(2026, 11, 1, 23, 30, 0, 0, ny).toLocalDate()
        val d3 = ZonedDateTime.of(2026, 11, 2, 7, 0, 0, 0, ny).toLocalDate()

        val stats = StreakCalculator.calculateDailyStreak(setOf(d1, d2Early, d2Late, d3), d3)
        assertEquals(3, stats.current)
        assertEquals(3, stats.totalActiveDays)
    }

    @Test
    fun `timezone travel forward or backward does not corrupt historical logs`() {
        // User logs on Dec 12 in New York (UTC-5) and travels to Tokyo (UTC+9) on Dec 13
        val ny = ZoneId.of("America/New_York")
        val tokyo = ZoneId.of("Asia/Tokyo")

        val logDay1 = ZonedDateTime.of(2026, 12, 12, 20, 0, 0, 0, ny).toLocalDate()
        val logDay2 = ZonedDateTime.of(2026, 12, 13, 21, 0, 0, 0, tokyo).toLocalDate()
        val nowInTokyo = LocalDate.now(Clock.fixed(Instant.parse("2026-12-13T12:00:00Z"), tokyo))

        val stats = StreakCalculator.calculateDailyStreak(setOf(logDay1, logDay2), nowInTokyo)
        assertEquals(2, stats.current)
        assertTrue(stats.checkedInToday)

        // If user then flies west to Honolulu (UTC-10) where local date is still Dec 12,
        // future Dec 13 log is ignored cleanly without crashing and Dec 12 remains active.
        val honolulu = ZoneId.of("Pacific/Honolulu")
        val nowInHonolulu = LocalDate.now(Clock.fixed(Instant.parse("2026-12-13T08:00:00Z"), honolulu))
        assertEquals(LocalDate.of(2026, 12, 12), nowInHonolulu)
        val westStats = StreakCalculator.calculateDailyStreak(setOf(logDay1, logDay2), nowInHonolulu)
        assertEquals(1, westStats.current)
        assertTrue(westStats.checkedInToday)
    }

    @Test
    fun `weekly goals handle ISO weeks across year boundary and multi-day targets`() {
        // 2026-12-28 (Mon) .. 2027-01-03 (Sun) is one ISO week!
        val dates = setOf(
            // Week 1: Dec 21 (Mon), Dec 23 (Wed) -> 2 days (meets target 2)
            LocalDate.of(2026, 12, 21),
            LocalDate.of(2026, 12, 23),
            // Week 2 (crosses New Year): Dec 31 (Thu), Jan 2 (Sat) -> 2 days (meets target 2)
            LocalDate.of(2026, 12, 31),
            LocalDate.of(2027, 1, 2),
            // Week 3 (current week in progress): Jan 4 (Mon) -> 1 day so far (< 2)
            LocalDate.of(2027, 1, 4)
        )
        val statsInProgress = StreakCalculator.calculateWeeklyStreak(
            activeDates = dates,
            today = LocalDate.of(2027, 1, 5),
            weeklyTarget = 2
        )
        // Previous 2 completed weeks keep streak alive while Week 3 is still open
        assertEquals(2, statsInProgress.current)
        assertEquals(2, statsInProgress.best)

        // Completing 2nd day in Week 3 extends weekly streak to 3
        val statsCompleted = StreakCalculator.calculateWeeklyStreak(
            activeDates = dates + LocalDate.of(2027, 1, 6),
            today = LocalDate.of(2027, 1, 6),
            weeklyTarget = 2
        )
        assertEquals(3, statsCompleted.current)
        assertEquals(3, statsCompleted.best)

        // Skipping all of Week 3 breaks weekly streak on Monday of Week 4
        val statsBroken = StreakCalculator.calculateWeeklyStreak(
            activeDates = dates,
            today = LocalDate.of(2027, 1, 11),
            weeklyTarget = 2
        )
        assertEquals(0, statsBroken.current)
        assertEquals(2, statsBroken.best)
    }

    @Test
    fun `undoing an item cancels its check-in unless another item has positive progress`() {
        val d = LocalDate.of(2026, 12, 13)
        val undoneLogs = listOf(
            ProgressEntry(d, ItemType.COURSE, 1L, delta = 1),
            ProgressEntry(d, ItemType.COURSE, 1L, delta = -1)
        )
        assertTrue(StreakCalculator.activeDatesFromLogs(undoneLogs).isEmpty())

        val mixedLogs = undoneLogs + ProgressEntry(d, ItemType.DOCUMENT, 2L, delta = 10)
        assertEquals(setOf(d), StreakCalculator.activeDatesFromLogs(mixedLogs))
    }

    @Test
    fun `respawn detection reports previous streak length once until acknowledged`() {
        val today = LocalDate.of(2026, 12, 13)
        val dates = setOf(
            LocalDate.of(2026, 12, 8),
            LocalDate.of(2026, 12, 9),
            LocalDate.of(2026, 12, 10),
            LocalDate.of(2026, 12, 11) // missed Dec 12 and Dec 13
        )
        val firstCheck = StreakCalculator.detectBrokenStreak(dates, today, lastAcknowledgedBrokenDate = null)
        assertTrue(firstCheck.shouldShowRespawn)
        assertEquals(4, firstCheck.previousStreakLength)
        assertEquals(LocalDate.of(2026, 12, 11), firstCheck.lastActiveDate)

        // Once acknowledged for Dec 11, do not show again
        val afterAck = StreakCalculator.detectBrokenStreak(
            dates,
            today,
            lastAcknowledgedBrokenDate = LocalDate.of(2026, 12, 11)
        )
        assertFalse(afterAck.shouldShowRespawn)
    }

    @Test
    fun `evening at risk triggers at 18_00 when unchecked and clears after check-in`() {
        val before6pm = LocalDateTime.of(2026, 12, 13, 17, 59)
        val at6pm = LocalDateTime.of(2026, 12, 13, 18, 0)
        val lateNight = LocalDateTime.of(2026, 12, 13, 21, 40)

        assertFalse(StreakCalculator.isEveningAtRisk(checkedInToday = false, nowDateTime = before6pm))
        assertTrue(StreakCalculator.isEveningAtRisk(checkedInToday = false, nowDateTime = at6pm))
        assertFalse(StreakCalculator.isEveningAtRisk(checkedInToday = true, nowDateTime = lateNight))
        assertTrue(StreakCalculator.isEveningAtRisk(checkedInToday = false, nowDateTime = before6pm, forcedByDebug = true))
        assertEquals(3L, StreakCalculator.hoursUntilMidnight(lateNight))
    }

    @Test
    fun `widget state and heatmap reflect done, risk, and all-done states`() {
        assertEquals(WidgetVisualState.NOT_DONE, StreakCalculator.resolveWidgetState(false, false, false))
        assertEquals(WidgetVisualState.EVENING_AT_RISK, StreakCalculator.resolveWidgetState(false, false, true))
        assertEquals(WidgetVisualState.DONE, StreakCalculator.resolveWidgetState(true, false, false))
        assertEquals(WidgetVisualState.ALL_DONE, StreakCalculator.resolveWidgetState(true, true, false))

        val today = LocalDate.of(2026, 12, 13)
        val heatmap = StreakCalculator.buildHeatmap(setOf(today.minusDays(2)), today, days = 4)
        assertEquals(4, heatmap.size)
        assertEquals(HeatmapDayStatus.MISSED, heatmap[0].status)
        assertEquals(HeatmapDayStatus.DONE, heatmap[1].status)
        assertEquals(HeatmapDayStatus.MISSED, heatmap[2].status)
        assertEquals(HeatmapDayStatus.TODAY_PENDING, heatmap[3].status)
    }
}
