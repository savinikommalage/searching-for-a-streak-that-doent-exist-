package com.streaknotfound.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class ReminderLogicTest {

    @Test
    fun `schedules same day when target is still ahead and next day when passed`() {
        val utc = ZoneId.of("UTC")
        val morning = ZonedDateTime.of(2026, 12, 14, 8, 0, 0, 0, utc)
        assertEquals(60 * 60 * 1000L, ReminderLogic.millisUntilNextOccurrence(morning, 9, 0))

        val afternoon = ZonedDateTime.of(2026, 12, 14, 10, 0, 0, 0, utc)
        assertEquals(23 * 60 * 60 * 1000L, ReminderLogic.millisUntilNextOccurrence(afternoon, 9, 0))
    }

    @Test
    fun `DST spring forward computes exact 23-hour wall-clock delay`() {
        val ny = ZoneId.of("America/New_York")
        // 2026-03-07 09:00 EST -> 2026-03-08 09:00 EDT is 23 real hours
        val beforeDst = ZonedDateTime.of(2026, 3, 7, 9, 0, 0, 0, ny)
        assertEquals(23 * 60 * 60 * 1000L, ReminderLogic.millisUntilNextOccurrence(beforeDst, 9, 0))
    }

    @Test
    fun `midnight rollover targets 00_01 next local day`() {
        val utc = ZoneId.of("UTC")
        val late = ZonedDateTime.of(2026, 12, 14, 23, 50, 0, 0, utc)
        assertEquals(11 * 60 * 1000L, ReminderLogic.millisUntilNextMidnightRollover(late))
    }

    @Test
    fun `notifications are suppressed when user already checked in today`() {
        assertTrue(ReminderLogic.shouldPostDailyReminder(enabled = true, checkedInToday = false))
        assertFalse(ReminderLogic.shouldPostDailyReminder(enabled = true, checkedInToday = true))
        assertFalse(ReminderLogic.shouldPostDailyReminder(enabled = false, checkedInToday = false))

        assertTrue(ReminderLogic.shouldPostEveningNudge(enabled = true, checkedInToday = false))
        assertFalse(ReminderLogic.shouldPostEveningNudge(enabled = true, checkedInToday = true))
        assertFalse(ReminderLogic.shouldPostEveningNudge(enabled = false, checkedInToday = false))
    }

    @Test
    fun `overdue alarm from earlier today is missed`() {
        val utc = ZoneId.of("UTC")
        val scheduled = ZonedDateTime.of(2026, 12, 14, 18, 0, 0, 0, utc)
        assertTrue(ReminderLogic.isMissedToday(scheduled.toInstant().toEpochMilli(), scheduled.plusMinutes(7)))
        assertTrue(ReminderLogic.isMissedToday(scheduled.toInstant().toEpochMilli(), scheduled))
    }

    @Test
    fun `future or stale or absent alarms are not missed`() {
        val utc = ZoneId.of("UTC")
        val scheduled = ZonedDateTime.of(2026, 12, 14, 18, 0, 0, 0, utc)
        val millis = scheduled.toInstant().toEpochMilli()
        assertFalse(ReminderLogic.isMissedToday(millis, scheduled.minusMinutes(1)))
        assertFalse(ReminderLogic.isMissedToday(millis, scheduled.plusHours(7)))
        assertFalse(ReminderLogic.isMissedToday(null, scheduled))
    }

    @Test
    fun `missed check uses the local day not the UTC day`() {
        val ny = ZoneId.of("America/New_York")
        // 18:00 and 23:30 in New York fall on different UTC dates
        val scheduled = ZonedDateTime.of(2026, 12, 14, 18, 0, 0, 0, ny)
        assertTrue(
            ReminderLogic.isMissedToday(scheduled.toInstant().toEpochMilli(), scheduled.withHour(23).withMinute(30))
        )
    }

    @Test
    fun `sub-millisecond delays round up so the alarm never lands early`() {
        val utc = ZoneId.of("UTC")
        val now = ZonedDateTime.of(2026, 12, 14, 8, 59, 0, 300, utc)
        assertEquals(60_000L, ReminderLogic.millisUntilNextOccurrence(now, 9, 0))
    }
}
