package com.streaknotfound.app.domain

import java.time.Clock
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId

/**
 * Pure-Kotlin clock abstraction (zero Android imports).
 * Allows deterministic JVM unit tests and debug-only time shifting without touching system time.
 */
interface AppClock {
    fun clock(): Clock
    fun zoneId(): ZoneId = clock().zone
    fun today(): LocalDate = LocalDate.now(clock())
    fun nowDateTime(): LocalDateTime = LocalDateTime.now(clock())
    fun nowTime(): LocalTime = nowDateTime().toLocalTime()
    fun nowEpochMillis(): Long = clock().millis()
    fun currentPeriod(): String = YearMonth.from(today()).toString()
    fun isForcedEveningRisk(): Boolean = false
}

class SystemAppClock : AppClock {
    override fun clock(): Clock = Clock.systemDefaultZone()
}

/**
 * Mutable/shiftable clock used by unit tests and debug-build testing tools.
 */
class ShiftableAppClock(
    private var baseClock: Clock = Clock.systemDefaultZone()
) : AppClock {
    @Volatile
    var dayOffset: Long = 0L

    @Volatile
    var overrideTimeOfDay: LocalTime? = null

    @Volatile
    var forcedEveningRisk: Boolean = false

    fun shiftDays(deltaDays: Long) {
        dayOffset += deltaDays
    }

    fun reset() {
        dayOffset = 0L
        overrideTimeOfDay = null
        forcedEveningRisk = false
    }

    fun setBaseClock(clock: Clock) {
        baseClock = clock
    }

    override fun clock(): Clock {
        val shifted = if (dayOffset == 0L) {
            baseClock
        } else {
            Clock.offset(baseClock, Duration.ofDays(dayOffset))
        }
        val fixedTime = overrideTimeOfDay ?: return shifted
        val zone = shifted.zone
        val date = LocalDate.now(shifted)
        val targetInstant = LocalDateTime.of(date, fixedTime).atZone(zone).toInstant()
        return Clock.fixed(targetInstant, zone)
    }

    override fun isForcedEveningRisk(): Boolean = forcedEveningRisk
}
