package com.streaknotfound.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "streaks")
data class StreakEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val icon: String,
    val goalType: String,
    val weeklyTarget: Int = 1,
    val reminderTimeMinutes: Int? = null,
    val hotbarOrder: Int = 0,
    val createdEpochDay: Long
)

@Entity(tableName = "sources")
data class SourceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val colorIndex: Int
)

@Entity(
    tableName = "courses",
    foreignKeys = [
        ForeignKey(
            entity = SourceEntity::class,
            parentColumns = ["id"],
            childColumns = ["sourceId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("sourceId")]
)
data class CourseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val sourceId: Long?,
    val totalEpisodes: Int,
    val doneEpisodes: Int = 0,
    val icon: String = "book",
    val updatedAtMillis: Long
)

@Entity(tableName = "documents")
data class DocumentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val progressPercent: Int = 0,
    val icon: String = "book",
    val updatedAtMillis: Long
)

@Entity(
    tableName = "kpis",
    indices = [Index("period")]
)
data class KpiEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val points: Int,
    val weightPercent: Int,
    val isDone: Boolean = false,
    val period: String
)

@Entity(
    tableName = "kpi_archives",
    indices = [Index("period")]
)
data class KpiArchiveEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val period: String,
    val earnedPoints: Int,
    val totalPoints: Int,
    val weightedPercent: Int,
    val itemsJson: String,
    val archivedAtMillis: Long
)

@Entity(
    tableName = "progress_logs",
    indices = [Index("date"), Index(value = ["itemType", "itemId"])]
)
data class ProgressLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val itemType: String,
    val itemId: Long,
    val delta: Int,
    val xpDelta: Int = 0,
    val createdAtMillis: Long
)

@Entity(tableName = "achievement_unlocks")
data class AchievementUnlockEntity(
    @PrimaryKey val achievementId: String,
    val unlockedAtMillis: Long
)

@Entity(tableName = "ideas")
data class IdeaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val note: String = "",
    val isDone: Boolean = false,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)
