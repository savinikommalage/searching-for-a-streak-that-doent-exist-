package com.streaknotfound.app.domain

import kotlin.math.roundToInt

/**
 * Pure-Kotlin bounds enforcement for Course episodes and Document 10%-block progress.
 */
object ProgressBounds {

    const val DOC_STEP = 10
    const val DOC_MIN = 0
    const val DOC_MAX = 100

    fun sanitizeTotalEpisodes(totalEpisodes: Int): Int = totalEpisodes.coerceAtLeast(1)

    fun clampDoneEpisodes(doneEpisodes: Int, totalEpisodes: Int): Int {
        val safeTotal = sanitizeTotalEpisodes(totalEpisodes)
        return doneEpisodes.coerceIn(0, safeTotal)
    }

    fun incrementEpisode(doneEpisodes: Int, totalEpisodes: Int): Int {
        val safeTotal = sanitizeTotalEpisodes(totalEpisodes)
        return (doneEpisodes + 1).coerceIn(0, safeTotal)
    }

    fun undoEpisode(doneEpisodes: Int, totalEpisodes: Int): Int {
        val safeTotal = sanitizeTotalEpisodes(totalEpisodes)
        return (doneEpisodes - 1).coerceIn(0, safeTotal)
    }

    fun courseProgressFraction(doneEpisodes: Int, totalEpisodes: Int): Float {
        val safeTotal = sanitizeTotalEpisodes(totalEpisodes)
        val safeDone = clampDoneEpisodes(doneEpisodes, safeTotal)
        return safeDone.toFloat() / safeTotal.toFloat()
    }

    fun isCourseComplete(doneEpisodes: Int, totalEpisodes: Int): Boolean {
        val safeTotal = sanitizeTotalEpisodes(totalEpisodes)
        return clampDoneEpisodes(doneEpisodes, safeTotal) >= safeTotal
    }

    /**
     * Snaps any integer into the allowed {0, 10, 20, ..., 100} set.
     */
    fun snapDocPercent(percent: Int): Int {
        val clamped = percent.coerceIn(DOC_MIN, DOC_MAX)
        return ((clamped / DOC_STEP.toDouble()).roundToInt() * DOC_STEP).coerceIn(DOC_MIN, DOC_MAX)
    }

    /**
     * Steps document progress by [deltaSteps] * 10% (+1 -> +10%, -1 -> -10%).
     */
    fun stepDocPercent(currentPercent: Int, deltaSteps: Int): Int {
        val current = snapDocPercent(currentPercent)
        return (current + deltaSteps * DOC_STEP).coerceIn(DOC_MIN, DOC_MAX)
    }

    /**
     * Tapping 1-based block [blockIndex] (1..10):
     * sets progress to blockIndex * 10, or if already exactly at blockIndex * 10, steps down by 10%
     * so users can clear back to 0% by tapping block 1 again.
     */
    fun tapDocBlock(currentPercent: Int, blockIndex: Int): Int {
        val safeBlock = blockIndex.coerceIn(1, 10)
        val current = snapDocPercent(currentPercent)
        val target = safeBlock * DOC_STEP
        return if (current == target) target - DOC_STEP else target
    }

    fun isDocComplete(percent: Int): Boolean = snapDocPercent(percent) >= DOC_MAX
}
