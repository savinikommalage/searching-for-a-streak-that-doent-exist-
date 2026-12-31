package com.streaknotfound.app.domain

import java.time.Duration
import java.time.Instant
import java.time.LocalTime
import java.time.ZonedDateTime

/**
 * Pure-Kotlin notification & midnight rollover scheduling logic (DST-safe via ZonedDateTime).
 */
object ReminderLogic {

    const val EVENING_NUDGE_HOUR = 18
    const val EVENING_NUDGE_MINUTE = 0

    fun millisUntilNextOccurrence(
        now: ZonedDateTime,
        targetHour: Int,
        targetMinute: Int
    ): Long {
        val safeHour = targetHour.coerceIn(0, 23)
        val safeMinute = targetMinute.coerceIn(0, 59)
        var target = now.toLocalDate()
            .atTime(LocalTime.of(safeHour, safeMinute))
            .atZone(now.zone)
        if (!target.isAfter(now)) {
            target = now.toLocalDate()
                .plusDays(1)
                .atTime(LocalTime.of(safeHour, safeMinute))
                .atZone(now.zone)
        }
        return ceilMillis(Duration.between(now, target)).coerceAtLeast(1_000L)
    }

    fun millisUntilNextMidnightRollover(now: ZonedDateTime): Long {
        val nextRollover = now.toLocalDate()
            .plusDays(1)
            .atTime(LocalTime.of(0, 1))
            .atZone(now.zone)
        return ceilMillis(Duration.between(now, nextRollover)).coerceAtLeast(1_000L)
    }

    // rounding down would fire just before the target and reschedule for the same minute
    private fun ceilMillis(duration: Duration): Long = duration.plusNanos(999_999).toMillis()

    fun isMissedToday(scheduledAtMillis: Long?, now: ZonedDateTime): Boolean {
        if (scheduledAtMillis == null) return false
        val scheduled = Instant.ofEpochMilli(scheduledAtMillis).atZone(now.zone)
        return !scheduled.isAfter(now) && scheduled.toLocalDate() == now.toLocalDate()
    }

    fun shouldPostDailyReminder(enabled: Boolean, checkedInToday: Boolean): Boolean =
        enabled && !checkedInToday

    fun shouldPostEveningNudge(enabled: Boolean, checkedInToday: Boolean): Boolean =
        enabled && !checkedInToday
}
