package com.streaknotfound.app.domain

import com.streaknotfound.app.domain.model.XpProgress

/**
 * Pure-Kotlin XP & Level progression calculator.
 * Progressive thresholds: Level 1 -> 100 XP, Level 2 -> 150 XP, Level 3 -> 200 XP, ...
 */
object XpCalculator {

    const val XP_CHECK_IN = 20
    const val XP_COURSE_COMPLETE_BONUS = 30
    const val XP_DOC_COMPLETE_BONUS = 30
    const val XP_KPI_TICK = 25
    const val XP_ACHIEVEMENT = 50
    const val BAR_SEGMENTS = 10

    fun xpRequiredForLevel(level: Int): Int {
        val safeLevel = level.coerceAtLeast(1)
        return 100 + (safeLevel - 1) * 50
    }

    fun calculateProgress(totalXp: Int): XpProgress {
        val safeXp = totalXp.coerceAtLeast(0)
        var level = 1
        var remaining = safeXp
        while (true) {
            val needed = xpRequiredForLevel(level)
            if (remaining < needed) {
                val filled = ((remaining.toDouble() / needed.toDouble()) * BAR_SEGMENTS)
                    .toInt()
                    .coerceIn(0, BAR_SEGMENTS)
                return XpProgress(
                    level = level,
                    xpInLevel = remaining,
                    xpForNextLevel = needed,
                    filledSegments = filled,
                    totalXp = safeXp
                )
            }
            remaining -= needed
            level++
        }
    }
}
