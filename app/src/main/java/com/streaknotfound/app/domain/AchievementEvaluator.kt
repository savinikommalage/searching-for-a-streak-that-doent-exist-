package com.streaknotfound.app.domain

import com.streaknotfound.app.domain.model.AchievementId

/**
 * Pure-Kotlin evaluator for all 7 Minecraft-style advancements:
 * - first check-in: Taking Inventory
 * - 3 days: Getting Wood
 * - 7 days: Stone Age
 * - 14 days: Acquire Hardware
 * - 30 days: Diamonds!
 * - 100 days: Unstable
 * - 9 hotbar slots completed in one day: Full Hotbar
 */
object AchievementEvaluator {

    const val FULL_HOTBAR_SLOTS = 9

    fun evaluateUnlocked(
        totalActiveDays: Int,
        bestDailyStreak: Int,
        maxHotbarSlotsInOneDay: Int
    ): Set<AchievementId> {
        val unlocked = LinkedHashSet<AchievementId>()
        if (totalActiveDays >= 1) unlocked.add(AchievementId.TAKING_INVENTORY)
        if (bestDailyStreak >= 3) unlocked.add(AchievementId.GETTING_WOOD)
        if (bestDailyStreak >= 7) unlocked.add(AchievementId.STONE_AGE)
        if (bestDailyStreak >= 14) unlocked.add(AchievementId.ACQUIRE_HARDWARE)
        if (bestDailyStreak >= 30) unlocked.add(AchievementId.DIAMONDS)
        if (bestDailyStreak >= 100) unlocked.add(AchievementId.UNSTABLE)
        if (maxHotbarSlotsInOneDay >= FULL_HOTBAR_SLOTS) unlocked.add(AchievementId.FULL_HOTBAR)
        return unlocked
    }

    fun newlyUnlocked(
        alreadyUnlocked: Set<AchievementId>,
        totalActiveDays: Int,
        bestDailyStreak: Int,
        maxHotbarSlotsInOneDay: Int
    ): List<AchievementId> {
        val nowUnlocked = evaluateUnlocked(
            totalActiveDays = totalActiveDays,
            bestDailyStreak = bestDailyStreak,
            maxHotbarSlotsInOneDay = maxHotbarSlotsInOneDay
        )
        return AchievementId.entries.filter { it in nowUnlocked && it !in alreadyUnlocked }
    }
}
