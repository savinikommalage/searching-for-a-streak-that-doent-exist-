package com.streaknotfound.app.data.backup

import com.streaknotfound.app.domain.ProgressBounds
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class BackupPayload(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val exportedAtMillis: Long = 0L,
    val darkTheme: Boolean = true,
    val totemStartDate: String? = null,
    val streaks: List<StreakBackupDto> = emptyList(),
    val sources: List<SourceBackupDto> = emptyList(),
    val courses: List<CourseBackupDto> = emptyList(),
    val documents: List<DocumentBackupDto> = emptyList(),
    val kpis: List<KpiBackupDto> = emptyList(),
    val kpiArchives: List<KpiArchiveBackupDto> = emptyList(),
    val progressLogs: List<ProgressLogBackupDto> = emptyList(),
    val achievements: List<AchievementBackupDto> = emptyList(),
    val ideas: List<IdeaBackupDto> = emptyList()
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 2
    }
}

@Serializable
data class StreakBackupDto(
    val id: Long,
    val name: String,
    val icon: String,
    val goalType: String,
    val weeklyTarget: Int = 1,
    val reminderTimeMinutes: Int? = null,
    val hotbarOrder: Int = 0,
    val createdEpochDay: Long
)

@Serializable
data class SourceBackupDto(
    val id: Long,
    val name: String,
    val colorIndex: Int
)

@Serializable
data class CourseBackupDto(
    val id: Long,
    val name: String,
    val sourceId: Long? = null,
    val totalEpisodes: Int,
    val doneEpisodes: Int,
    val icon: String = "book",
    val updatedAtMillis: Long
)

@Serializable
data class DocumentBackupDto(
    val id: Long,
    val title: String,
    val progressPercent: Int,
    val icon: String = "book",
    val updatedAtMillis: Long
)

@Serializable
data class KpiBackupDto(
    val id: Long,
    val title: String,
    val points: Int,
    val weightPercent: Int,
    val isDone: Boolean,
    val period: String
)

@Serializable
data class KpiArchiveBackupDto(
    val id: Long,
    val period: String,
    val earnedPoints: Int,
    val totalPoints: Int,
    val weightedPercent: Int,
    val itemsJson: String,
    val archivedAtMillis: Long
)

@Serializable
data class ProgressLogBackupDto(
    val id: Long,
    val date: String,
    val itemType: String,
    val itemId: Long,
    val delta: Int,
    val xpDelta: Int = 0,
    val createdAtMillis: Long
)

@Serializable
data class AchievementBackupDto(
    val achievementId: String,
    val unlockedAtMillis: Long
)

@Serializable
data class IdeaBackupDto(
    val id: Long,
    val title: String,
    val note: String = "",
    val isDone: Boolean = false,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

@Serializable
data class ArchivedKpiSnapshotItem(
    val title: String,
    val points: Int,
    val weightPercent: Int,
    val isDone: Boolean
)

/**
 * Pure-Kotlin serializer & sanitizer for JSON export/import.
 * Easily unit-tested on JVM without Android dependencies.
 */
object JsonBackupSerializer {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun encode(payload: BackupPayload): String = json.encodeToString(payload)

    fun decodeAndSanitize(rawJson: String): Result<BackupPayload> = runCatching {
        val parsed = json.decodeFromString<BackupPayload>(rawJson.trim())
        require(parsed.schemaVersion in 1..BackupPayload.CURRENT_SCHEMA_VERSION) {
            "Unsupported backup schema version: ${parsed.schemaVersion}"
        }
        parsed.copy(
            courses = parsed.courses.map { course ->
                val safeTotal = ProgressBounds.sanitizeTotalEpisodes(course.totalEpisodes)
                course.copy(
                    totalEpisodes = safeTotal,
                    doneEpisodes = ProgressBounds.clampDoneEpisodes(course.doneEpisodes, safeTotal)
                )
            },
            documents = parsed.documents.map { doc ->
                doc.copy(progressPercent = ProgressBounds.snapDocPercent(doc.progressPercent))
            },
            kpis = parsed.kpis.map { kpi ->
                kpi.copy(
                    points = kpi.points.coerceAtLeast(0),
                    weightPercent = kpi.weightPercent.coerceAtLeast(0)
                )
            }
        )
    }

    fun encodeArchiveItems(items: List<ArchivedKpiSnapshotItem>): String =
        json.encodeToString(items)

    fun decodeArchiveItems(raw: String): List<ArchivedKpiSnapshotItem> =
        runCatching { json.decodeFromString<List<ArchivedKpiSnapshotItem>>(raw) }
            .getOrDefault(emptyList())
}
