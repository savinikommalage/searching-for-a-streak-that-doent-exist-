package com.streaknotfound.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressBoundsTest {

    @Test
    fun `course episodes enforce bounds on increment, undo, and invalid totals`() {
        assertEquals(1, ProgressBounds.sanitizeTotalEpisodes(0))
        assertEquals(1, ProgressBounds.sanitizeTotalEpisodes(-5))

        assertEquals(0, ProgressBounds.undoEpisode(0, 10))
        assertEquals(10, ProgressBounds.incrementEpisode(10, 10))
        assertEquals(5, ProgressBounds.incrementEpisode(4, 10))
        assertEquals(3, ProgressBounds.undoEpisode(4, 10))
        assertEquals(10, ProgressBounds.clampDoneEpisodes(15, 10))
        assertEquals(0, ProgressBounds.clampDoneEpisodes(-3, 10))

        assertEquals(0.5f, ProgressBounds.courseProgressFraction(5, 10), 0.0001f)
        assertFalse(ProgressBounds.isCourseComplete(9, 10))
        assertTrue(ProgressBounds.isCourseComplete(10, 10))
    }

    @Test
    fun `document progress snaps strictly to multiples of 10 in 0 to 100`() {
        assertEquals(0, ProgressBounds.snapDocPercent(-20))
        assertEquals(0, ProgressBounds.snapDocPercent(4))
        assertEquals(10, ProgressBounds.snapDocPercent(6))
        assertEquals(60, ProgressBounds.snapDocPercent(60))
        assertEquals(100, ProgressBounds.snapDocPercent(150))

        assertEquals(0, ProgressBounds.stepDocPercent(0, -1))
        assertEquals(10, ProgressBounds.stepDocPercent(0, 1))
        assertEquals(100, ProgressBounds.stepDocPercent(100, 1))
        assertEquals(90, ProgressBounds.stepDocPercent(100, -1))
    }

    @Test
    fun `tapping document block sets percent or steps back when re-tapping active tip`() {
        assertEquals(60, ProgressBounds.tapDocBlock(currentPercent = 20, blockIndex = 6))
        assertEquals(50, ProgressBounds.tapDocBlock(currentPercent = 60, blockIndex = 6))
        assertEquals(0, ProgressBounds.tapDocBlock(currentPercent = 10, blockIndex = 1))
        assertEquals(100, ProgressBounds.tapDocBlock(currentPercent = 90, blockIndex = 10))
        assertTrue(ProgressBounds.isDocComplete(100))
        assertFalse(ProgressBounds.isDocComplete(90))
    }
}
