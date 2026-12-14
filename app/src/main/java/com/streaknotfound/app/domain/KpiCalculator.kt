package com.streaknotfound.app.domain

import com.streaknotfound.app.domain.model.KpiItemInput
import com.streaknotfound.app.domain.model.KpiSummary
import kotlin.math.roundToInt

/**
 * Pure-Kotlin KPI math:
 * - points earned out of total
 * - weighted completion = sum(weight of done) / sum(weight of all)
 * - warns whenever items exist and total weights != 100
 */
object KpiCalculator {

    fun calculate(items: List<KpiItemInput>): KpiSummary {
        var earnedPoints = 0
        var totalPoints = 0
        var doneWeight = 0
        var totalWeight = 0

        for (item in items) {
            val pts = item.points.coerceAtLeast(0)
            val wt = item.weightPercent.coerceAtLeast(0)
            totalPoints += pts
            totalWeight += wt
            if (item.isDone) {
                earnedPoints += pts
                doneWeight += wt
            }
        }

        val weightedPercent = if (totalWeight == 0) {
            0
        } else {
            ((doneWeight.toDouble() / totalWeight.toDouble()) * 100.0)
                .roundToInt()
                .coerceIn(0, 100)
        }

        return KpiSummary(
            earnedPoints = earnedPoints,
            totalPoints = totalPoints,
            doneWeight = doneWeight,
            totalWeight = totalWeight,
            weightedPercent = weightedPercent,
            hasWeightWarning = items.isNotEmpty() && totalWeight != 100
        )
    }
}
