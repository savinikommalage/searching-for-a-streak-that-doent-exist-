package com.streaknotfound.app.domain

import com.streaknotfound.app.domain.model.XpProgress
import java.time.LocalDate
import kotlin.math.ceil
import kotlin.math.roundToInt

data class CheckInSnapshot(
    val today: LocalDate,
    val checkedInToday: Boolean,
    val totalXp: Int,
    val doneById: Map<Long, Boolean>
)

data class CheckInChanges(
    val checked: Set<Long> = emptySet(),
    val unchecked: Set<Long> = emptySet(),
    val firstOfDay: Boolean = false,
    val allDone: Boolean = false,
    val xpGained: Boolean = false,
    val xpLost: Boolean = false
) {
    companion object {
        fun between(old: CheckInSnapshot, new: CheckInSnapshot, fromHome: Boolean = true): CheckInChanges {
            if (old.today != new.today) return CheckInChanges(xpLost = true)
            val unchecked = new.doneById.filter { (id, done) -> !done && old.doneById[id] == true }.keys
            val xpLost = new.totalXp < old.totalXp
            if (!fromHome) return CheckInChanges(unchecked = unchecked, xpLost = xpLost)
            val checked = new.doneById.filter { (id, done) -> done && old.doneById[id] == false }.keys
            return CheckInChanges(
                checked = checked,
                unchecked = unchecked,
                firstOfDay = !old.checkedInToday && new.checkedInToday,
                allDone = checked.isNotEmpty() && new.doneById.values.all { it },
                xpGained = new.totalXp > old.totalXp,
                xpLost = xpLost
            )
        }
    }
}

data class XpFrame(val progress: XpProgress, val flash: Boolean = false)

object XpAnimation {
    const val FILL_SECONDS = 0.26f
    const val LEVEL_UP_AT = 0.3f
    const val FLASH_UNTIL = 0.42f
    const val END = 0.7f

    fun frame(fromXp: Int, toXp: Int, t: Float): XpFrame {
        val from = XpCalculator.calculateProgress(fromXp)
        val to = XpCalculator.calculateProgress(toXp)
        val fill = (t / FILL_SECONDS).coerceIn(0f, 1f)
        if (from.level == to.level) {
            return XpFrame(XpCalculator.calculateProgress(fromXp + ((toXp - fromXp) * fill).roundToInt()))
        }
        if (t < LEVEL_UP_AT) {
            val missing = from.xpForNextLevel - from.xpInLevel
            return XpFrame(
                from.copy(
                    xpInLevel = from.xpInLevel + (missing * fill).roundToInt(),
                    filledSegments = if (fill < 1f) from.filledSegments else XpCalculator.BAR_SEGMENTS
                )
            )
        }
        val drain = ((t - FLASH_UNTIL) / (END - FLASH_UNTIL)).coerceIn(0f, 1f)
        val extra = ceil((XpCalculator.BAR_SEGMENTS - to.filledSegments) * (1f - drain)).toInt()
        return XpFrame(to.copy(filledSegments = to.filledSegments + extra), flash = t < FLASH_UNTIL)
    }
}
