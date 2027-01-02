package com.streaknotfound.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class CheckInChangesTest {

    private val day = LocalDate.of(2027, 1, 2)

    private fun snapshot(vararg done: Boolean, xp: Int = 0, date: LocalDate = day) = CheckInSnapshot(
        today = date,
        checkedInToday = done.any { it },
        totalXp = xp,
        doneById = done.withIndex().associate { (i, d) -> i.toLong() to d }
    )

    @Test
    fun firstCheckInIsReported() {
        val c = CheckInChanges.between(snapshot(false, false), snapshot(true, false, xp = 20))
        assertEquals(setOf(0L), c.checked)
        assertTrue(c.firstOfDay)
        assertTrue(c.xpGained)
        assertFalse(c.allDone)
    }

    @Test
    fun lastHabitReportsAllDone() {
        val c = CheckInChanges.between(snapshot(true, false), snapshot(true, true))
        assertTrue(c.allDone)
        assertFalse(c.firstOfDay)
    }

    @Test
    fun uncheckingReportsNoCheckIn() {
        val c = CheckInChanges.between(snapshot(true, true, xp = 40), snapshot(true, false, xp = 20))
        assertTrue(c.checked.isEmpty())
        assertEquals(setOf(1L), c.unchecked)
        assertTrue(c.xpLost)
        assertFalse(c.allDone)
    }

    @Test
    fun newDayAndNewHabitsDoNotAnimate() {
        val nextDay = CheckInChanges.between(snapshot(false), snapshot(true, xp = 20, date = day.plusDays(1)))
        assertTrue(nextDay.checked.isEmpty())
        assertFalse(nextDay.xpGained)
        val loaded = CheckInChanges.between(snapshot(), snapshot(true, true))
        assertTrue(loaded.checked.isEmpty())
        assertFalse(loaded.allDone)
    }

    @Test
    fun changesFromOutsideHomeDoNotAnimate() {
        val added = CheckInChanges.between(snapshot(false, false), snapshot(true, true, xp = 40), fromHome = false)
        assertEquals(CheckInChanges(), added)
        val removed = CheckInChanges.between(snapshot(true, xp = 20), snapshot(false), fromHome = false)
        assertEquals(setOf(0L), removed.unchecked)
        assertTrue(removed.xpLost)
    }

    @Test
    fun xpFillsWithinOneLevel() {
        assertEquals(10, XpAnimation.frame(10, 30, 0f).progress.xpInLevel)
        assertEquals(20, XpAnimation.frame(10, 30, XpAnimation.FILL_SECONDS / 2).progress.xpInLevel)
        assertEquals(XpCalculator.calculateProgress(30), XpAnimation.frame(10, 30, XpAnimation.END).progress)
    }

    @Test
    fun levelUpFillsFlashesAndDrains() {
        val start = XpAnimation.frame(90, 110, 0f)
        assertEquals(1, start.progress.level)
        assertEquals(9, start.progress.filledSegments)
        val full = XpAnimation.frame(90, 110, 0.28f)
        assertEquals(1, full.progress.level)
        assertEquals(10, full.progress.filledSegments)
        assertEquals(100, full.progress.xpInLevel)
        val flash = XpAnimation.frame(90, 110, 0.35f)
        assertEquals(2, flash.progress.level)
        assertTrue(flash.flash)
        val end = XpAnimation.frame(90, 110, XpAnimation.END)
        assertEquals(XpCalculator.calculateProgress(110), end.progress)
        assertFalse(end.flash)
    }
}
