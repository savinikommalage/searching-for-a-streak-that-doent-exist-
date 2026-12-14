package com.streaknotfound.app.domain

import com.streaknotfound.app.data.backup.BackupPayload
import com.streaknotfound.app.data.backup.CourseBackupDto
import com.streaknotfound.app.data.backup.DocumentBackupDto
import com.streaknotfound.app.data.backup.JsonBackupSerializer
import com.streaknotfound.app.data.backup.KpiBackupDto
import com.streaknotfound.app.data.backup.SourceBackupDto
import com.streaknotfound.app.domain.model.DialogueState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Clock
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

class MascotDialogueAndBackupTest {

    @Test
    fun `dialogue picker is deterministic per date and rotates across days`() {
        val lines = listOf("line a", "line b", "line c", "line d")
        val d1 = LocalDate.of(2026, 12, 13)
        val d2 = LocalDate.of(2026, 12, 14)

        val pick1a = MascotDialoguePicker.pickLine(d1, DialogueState.IDLE, lines)
        val pick1b = MascotDialoguePicker.pickLine(d1, DialogueState.IDLE, lines)
        val pick2 = MascotDialoguePicker.pickLine(d2, DialogueState.IDLE, lines)

        assertEquals(pick1a, pick1b)
        assertTrue(pick1a != pick2)
        assertEquals("", MascotDialoguePicker.pickLine(d1, DialogueState.IDLE, emptyList()))
    }

    @Test
    fun `shiftable clock shifts days and overrides time cleanly`() {
        val zone = ZoneId.of("UTC")
        val fixed = Clock.fixed(ZonedDateTime.of(2026, 12, 13, 10, 0, 0, 0, zone).toInstant(), zone)
        val clock = ShiftableAppClock(fixed)

        assertEquals(LocalDate.of(2026, 12, 13), clock.today())
        clock.shiftDays(3)
        assertEquals(LocalDate.of(2026, 12, 16), clock.today())
        clock.overrideTimeOfDay = LocalTime.of(20, 30)
        assertEquals(20, clock.nowDateTime().hour)
        assertEquals(30, clock.nowDateTime().minute)
        clock.reset()
        assertEquals(LocalDate.of(2026, 12, 13), clock.today())
        assertEquals(10, clock.nowDateTime().hour)
    }

    @Test
    fun `json backup round trips and sanitizes out of range imported values`() {
        val payload = BackupPayload(
            schemaVersion = 1,
            exportedAtMillis = 123456789L,
            darkTheme = false,
            sources = listOf(SourceBackupDto(1, "IFS Academy", 0)),
            courses = listOf(CourseBackupDto(1, "OS", 1, totalEpisodes = 0, doneEpisodes = 99, updatedAtMillis = 1L)),
            documents = listOf(DocumentBackupDto(1, "Paper", progressPercent = 67, updatedAtMillis = 1L)),
            kpis = listOf(KpiBackupDto(1, "Ship", points = -10, weightPercent = 50, isDone = true, period = "2026-12"))
        )
        val encoded = JsonBackupSerializer.encode(payload)
        val decoded = JsonBackupSerializer.decodeAndSanitize(encoded).getOrThrow()

        assertEquals(false, decoded.darkTheme)
        assertEquals(1, decoded.courses.first().totalEpisodes)
        assertEquals(1, decoded.courses.first().doneEpisodes)
        assertEquals(70, decoded.documents.first().progressPercent)
        assertEquals(0, decoded.kpis.first().points)

        val invalidVersion = JsonBackupSerializer.decodeAndSanitize("""{"schemaVersion": 99}""")
        assertTrue(invalidVersion.isFailure)
    }
}
