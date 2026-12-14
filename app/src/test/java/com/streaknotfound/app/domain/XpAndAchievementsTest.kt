package com.streaknotfound.app.domain

import com.streaknotfound.app.domain.model.AchievementId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class XpAndAchievementsTest {

    @Test
    fun `xp levels progress cleanly with 10-segment bar`() {
        val zero = XpCalculator.calculateProgress(0)
        assertEquals(1, zero.level)
        assertEquals(0, zero.xpInLevel)
        assertEquals(100, zero.xpForNextLevel)
        assertEquals(0, zero.filledSegments)

        val level1Half = XpCalculator.calculateProgress(50)
        assertEquals(1, level1Half.level)
        assertEquals(5, level1Half.filledSegments)

        val level2Start = XpCalculator.calculateProgress(100)
        assertEquals(2, level2Start.level)
        assertEquals(0, level2Start.xpInLevel)
        assertEquals(150, level2Start.xpForNextLevel)

        // Negative XP clamped to 0
        assertEquals(1, XpCalculator.calculateProgress(-40).level)
        assertEquals(0, XpCalculator.calculateProgress(-40).totalXp)
    }

    @Test
    fun `all 7 minecraft advancements unlock at exact thresholds`() {
        assertTrue(AchievementEvaluator.evaluateUnlocked(0, 0, 0).isEmpty())

        assertEquals(
            setOf(AchievementId.TAKING_INVENTORY),
            AchievementEvaluator.evaluateUnlocked(totalActiveDays = 1, bestDailyStreak = 1, maxHotbarSlotsInOneDay = 1)
        )
        assertEquals(
            setOf(AchievementId.TAKING_INVENTORY, AchievementId.GETTING_WOOD),
            AchievementEvaluator.evaluateUnlocked(3, 3, 2)
        )
        assertEquals(
            setOf(AchievementId.TAKING_INVENTORY, AchievementId.GETTING_WOOD, AchievementId.STONE_AGE),
            AchievementEvaluator.evaluateUnlocked(7, 7, 2)
        )
        assertEquals(
            setOf(
                AchievementId.TAKING_INVENTORY,
                AchievementId.GETTING_WOOD,
                AchievementId.STONE_AGE,
                AchievementId.ACQUIRE_HARDWARE
            ),
            AchievementEvaluator.evaluateUnlocked(14, 14, 2)
        )
        assertEquals(
            setOf(
                AchievementId.TAKING_INVENTORY,
                AchievementId.GETTING_WOOD,
                AchievementId.STONE_AGE,
                AchievementId.ACQUIRE_HARDWARE,
                AchievementId.DIAMONDS
            ),
            AchievementEvaluator.evaluateUnlocked(30, 30, 2)
        )
        assertEquals(
            AchievementId.entries.toSet(),
            AchievementEvaluator.evaluateUnlocked(100, 100, 9)
        )
    }

    @Test
    fun `newlyUnlocked filters out already unlocked badges`() {
        val newly = AchievementEvaluator.newlyUnlocked(
            alreadyUnlocked = setOf(AchievementId.TAKING_INVENTORY, AchievementId.GETTING_WOOD),
            totalActiveDays = 7,
            bestDailyStreak = 7,
            maxHotbarSlotsInOneDay = 9
        )
        assertEquals(listOf(AchievementId.STONE_AGE, AchievementId.FULL_HOTBAR), newly)
    }
}
