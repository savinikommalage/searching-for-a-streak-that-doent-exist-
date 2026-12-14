package com.streaknotfound.app.domain

import com.streaknotfound.app.domain.model.DialogueState
import java.time.LocalDate

/**
 * Deterministic date-based mascot line selector.
 * Rotates lines cleanly each calendar day without random flicker across recompositions.
 */
object MascotDialoguePicker {

    fun pickIndex(date: LocalDate, state: DialogueState, count: Int): Int {
        if (count <= 0) return 0
        val seed = date.toEpochDay() + state.ordinal * 31L
        return Math.floorMod(seed, count.toLong()).toInt()
    }

    fun pickLine(date: LocalDate, state: DialogueState, lines: List<String>): String {
        if (lines.isEmpty()) return ""
        return lines[pickIndex(date, state, lines.size)]
    }
}
