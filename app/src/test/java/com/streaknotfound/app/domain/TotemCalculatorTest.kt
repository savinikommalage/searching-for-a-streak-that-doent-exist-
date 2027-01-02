package com.streaknotfound.app.domain

import com.streaknotfound.app.domain.model.HeatmapDayStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class TotemCalculatorTest {

    private val start = LocalDate.of(2027, 1, 1)
    private fun day(n: Int): LocalDate = start.plusDays((n - 1).toLong())
    private fun days(vararg ranges: IntRange): Set<LocalDate> = ranges.flatMap { r -> r.map(::day) }.toSet()
    private fun calc(active: Set<LocalDate>, today: Int, from: LocalDate? = start) =
        TotemCalculator.calculate(active, day(today), from)

    private fun streak(active: Set<LocalDate>, today: Int): Int =
        StreakCalculator.calculateDailyStreak(active, day(today), calc(active, today).savedDates).current

    @Test
    fun `no history means no totems`() {
        val s = calc(emptySet(), 1)
        assertEquals(0, s.held)
        assertEquals(7, s.daysToNext)
    }

    @Test
    fun `first totem arrives on day 7 and not before`() {
        assertEquals(0, calc(days(1..6), 6).held)
        assertEquals(1, calc(days(1..6), 6).daysToNext)
        assertEquals(1, calc(days(1..7), 7).held)
        assertEquals(7, calc(days(1..7), 7).daysToNext)
    }

    @Test
    fun `never holds more than two`() {
        assertEquals(2, calc(days(1..14), 14).held)
        assertEquals(2, calc(days(1..28), 28).held)
    }

    @Test
    fun `undoing the day 7 check in takes the totem back`() {
        assertEquals(1, calc(days(1..7), 7).held)
        assertEquals(0, calc(days(1..7) - day(7), 7).held)
    }

    @Test
    fun `today is not missed until it is over`() {
        val s = calc(days(1..7), 8)
        assertEquals(1, s.held)
        assertTrue(s.savedDates.isEmpty())
    }

    @Test
    fun `one missed day uses one totem and keeps the streak`() {
        val active = days(1..7)
        val s = calc(active, 9)
        assertEquals(setOf(day(8)), s.savedDates)
        assertEquals(0, s.held)
        assertEquals(7, streak(active, 9))
        assertEquals(8, streak(active + day(9), 9))
    }

    @Test
    fun `saved day does not count towards the next totem`() {
        val active = days(1..7, 9..14)
        assertEquals(0, calc(active, 14).held)
        assertEquals(1, calc(active, 14).daysToNext)
        assertEquals(1, calc(active + day(15), 15).held)
    }

    @Test
    fun `two missed days use both totems`() {
        val active = days(1..14)
        val s = calc(active, 17)
        assertEquals(setOf(day(15), day(16)), s.savedDates)
        assertEquals(0, s.held)
        assertEquals(14, streak(active, 17))
    }

    @Test
    fun `third missed day breaks the streak and shows respawn`() {
        val active = days(1..14)
        val saved = calc(active, 18).savedDates
        assertEquals(0, streak(active, 18))
        val respawn = StreakCalculator.detectBrokenStreak(active, day(18), null, saved)
        assertTrue(respawn.shouldShowRespawn)
        assertEquals(14, respawn.previousStreakLength)
    }

    @Test
    fun `saved streak does not show respawn`() {
        val active = days(1..7)
        val saved = calc(active, 9).savedDates
        assertFalse(StreakCalculator.detectBrokenStreak(active, day(9), null, saved).shouldShowRespawn)
    }

    @Test
    fun `respawn reports the whole streak when an earlier day was saved`() {
        val active = days(1..7, 9..10)
        val saved = calc(active, 12).savedDates
        assertEquals(9, StreakCalculator.detectBrokenStreak(active, day(12), null, saved).previousStreakLength)
    }

    @Test
    fun `streak under seven days breaks as before`() {
        val s = calc(days(1..6), 8)
        assertTrue(s.savedDates.isEmpty())
        assertEquals(0, streak(days(1..6), 8))
    }

    @Test
    fun `saves from a broken streak do not belong to the new one`() {
        val s = calc(days(1..7, 11..12), 12)
        assertEquals(setOf(day(8)), s.savedDates)
        assertTrue(s.currentStreakSaves.isEmpty())
        assertEquals(setOf(day(8)), calc(days(1..7, 9..10), 10).currentStreakSaves)
    }

    @Test
    fun `days missed before totems existed are never saved`() {
        val active = days(1..10, 12..15)
        val s = calc(active, 15, from = day(15))
        assertTrue(s.savedDates.isEmpty())
        assertEquals(0, s.held)
        assertEquals(4, StreakCalculator.calculateDailyStreak(active, day(15), s.savedDates).current)
    }

    @Test
    fun `current streak earns its totems when the feature arrives`() {
        assertEquals(2, calc(days(1..15), 15, from = day(15)).held)
    }

    @Test
    fun `no start date saves nothing`() {
        assertTrue(calc(days(1..7), 9, from = null).savedDates.isEmpty())
    }

    @Test
    fun `future check ins are ignored`() {
        assertEquals(0, calc(days(1..7), 5).held)
    }

    @Test
    fun `best streak runs through a saved day and total stays real`() {
        val active = days(1..7, 9..12)
        val stats = StreakCalculator.calculateDailyStreak(active, day(12), calc(active, 12).savedDates)
        assertEquals(11, stats.best)
        assertEquals(11, stats.totalActiveDays)
        assertEquals(day(12), stats.lastActiveDate)
    }

    @Test
    fun `heatmap marks the saved day`() {
        val active = days(1..7)
        val map = StreakCalculator.buildHeatmap(active, day(9), 3, setOf(day(8)))
        assertEquals(
            listOf(HeatmapDayStatus.DONE, HeatmapDayStatus.SAVED, HeatmapDayStatus.TODAY_PENDING),
            map.map { it.status }
        )
    }
}
