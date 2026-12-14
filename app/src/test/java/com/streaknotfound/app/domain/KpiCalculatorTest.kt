package com.streaknotfound.app.domain

import com.streaknotfound.app.domain.model.KpiItemInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KpiCalculatorTest {

    @Test
    fun `empty list produces zeros and no warning`() {
        val summary = KpiCalculator.calculate(emptyList())
        assertEquals(0, summary.earnedPoints)
        assertEquals(0, summary.totalPoints)
        assertEquals(0, summary.weightedPercent)
        assertFalse(summary.hasWeightWarning)
    }

    @Test
    fun `weights totaling 100 produce exact weighted completion with no warning`() {
        val items = listOf(
            KpiItemInput(points = 40, weightPercent = 40, isDone = true),
            KpiItemInput(points = 25, weightPercent = 25, isDone = true),
            KpiItemInput(points = 35, weightPercent = 35, isDone = false)
        )
        val summary = KpiCalculator.calculate(items)
        assertEquals(65, summary.earnedPoints)
        assertEquals(100, summary.totalPoints)
        assertEquals(100, summary.totalWeight)
        assertEquals(65, summary.weightedPercent)
        assertFalse(summary.hasWeightWarning)
    }

    @Test
    fun `weights not totaling 100 trigger warning and compute proportional ratio`() {
        val under100 = listOf(
            KpiItemInput(points = 20, weightPercent = 30, isDone = true),
            KpiItemInput(points = 40, weightPercent = 60, isDone = false)
        )
        val summaryUnder = KpiCalculator.calculate(under100)
        assertEquals(20, summaryUnder.earnedPoints)
        assertEquals(60, summaryUnder.totalPoints)
        assertEquals(90, summaryUnder.totalWeight)
        assertEquals(33, summaryUnder.weightedPercent) // 30 / 90 = 33.33% -> 33%
        assertTrue(summaryUnder.hasWeightWarning)

        val over100 = listOf(
            KpiItemInput(points = 50, weightPercent = 60, isDone = true),
            KpiItemInput(points = 50, weightPercent = 60, isDone = true)
        )
        val summaryOver = KpiCalculator.calculate(over100)
        assertEquals(120, summaryOver.totalWeight)
        assertEquals(100, summaryOver.weightedPercent)
        assertTrue(summaryOver.hasWeightWarning)
    }

    @Test
    fun `zero total weight avoids division by zero`() {
        val items = listOf(KpiItemInput(points = 10, weightPercent = 0, isDone = true))
        val summary = KpiCalculator.calculate(items)
        assertEquals(0, summary.weightedPercent)
        assertTrue(summary.hasWeightWarning)
    }
}
