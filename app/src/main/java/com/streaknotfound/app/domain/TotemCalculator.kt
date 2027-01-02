package com.streaknotfound.app.domain

import java.time.LocalDate

data class TotemState(
    val held: Int = 0,
    val daysToNext: Int = TotemCalculator.DAYS_PER_TOTEM,
    val savedDates: Set<LocalDate> = emptySet(),
    val currentStreakSaves: Set<LocalDate> = emptySet()
)

object TotemCalculator {

    const val DAYS_PER_TOTEM = 7
    const val MAX_TOTEMS = 2

    fun calculate(
        activeDates: Set<LocalDate>,
        today: LocalDate,
        startDate: LocalDate?
    ): TotemState {
        val saved = HashSet<LocalDate>()
        val streakSaves = HashSet<LocalDate>()
        var held = 0
        var run = 0
        var cursor: LocalDate? = null

        fun fillGapUntil(end: LocalDate) {
            var missed = cursor ?: return
            while (missed.isBefore(end)) {
                if (held == 0 || startDate == null || missed.isBefore(startDate)) {
                    // zeroed so streaks broken before totems existed leave nothing behind
                    held = 0
                    run = 0
                    streakSaves.clear()
                    return
                }
                held--
                saved.add(missed)
                streakSaves.add(missed)
                missed = missed.plusDays(1)
            }
        }

        for (date in activeDates.filter { !it.isAfter(today) }.sorted()) {
            fillGapUntil(date)
            run++
            if (run % DAYS_PER_TOTEM == 0 && held < MAX_TOTEMS) held++
            cursor = date.plusDays(1)
        }
        fillGapUntil(today)

        return TotemState(
            held = held,
            daysToNext = DAYS_PER_TOTEM - run % DAYS_PER_TOTEM,
            savedDates = saved,
            currentStreakSaves = streakSaves
        )
    }
}
