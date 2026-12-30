package com.streaknotfound.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.streaknotfound.app.data.local.dao.AchievementDao
import com.streaknotfound.app.data.local.dao.CourseDao
import com.streaknotfound.app.data.local.dao.DocumentDao
import com.streaknotfound.app.data.local.dao.IdeaDao
import com.streaknotfound.app.data.local.dao.KpiDao
import com.streaknotfound.app.data.local.dao.ProgressLogDao
import com.streaknotfound.app.data.local.dao.SourceDao
import com.streaknotfound.app.data.local.dao.StreakDao
import com.streaknotfound.app.data.local.entity.AchievementUnlockEntity
import com.streaknotfound.app.data.local.entity.CourseEntity
import com.streaknotfound.app.data.local.entity.DocumentEntity
import com.streaknotfound.app.data.local.entity.IdeaEntity
import com.streaknotfound.app.data.local.entity.KpiArchiveEntity
import com.streaknotfound.app.data.local.entity.KpiEntity
import com.streaknotfound.app.data.local.entity.ProgressLogEntity
import com.streaknotfound.app.data.local.entity.SourceEntity
import com.streaknotfound.app.data.local.entity.StreakEntity

@Database(
    entities = [
        StreakEntity::class,
        SourceEntity::class,
        CourseEntity::class,
        DocumentEntity::class,
        KpiEntity::class,
        KpiArchiveEntity::class,
        ProgressLogEntity::class,
        AchievementUnlockEntity::class,
        IdeaEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun streakDao(): StreakDao
    abstract fun sourceDao(): SourceDao
    abstract fun courseDao(): CourseDao
    abstract fun documentDao(): DocumentDao
    abstract fun kpiDao(): KpiDao
    abstract fun progressLogDao(): ProgressLogDao
    abstract fun achievementDao(): AchievementDao
    abstract fun ideaDao(): IdeaDao

    companion object {
        const val DB_NAME = "streak_not_found.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `ideas` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `note` TEXT NOT NULL,
                        `isDone` INTEGER NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL,
                        `updatedAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val DEFAULT_SOURCES = listOf(
            SourceEntity(id = 1, name = "IFS Academy", colorIndex = 0),
            SourceEntity(id = 2, name = "OmniByte", colorIndex = 1)
        )

        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: buildDatabase(context.applicationContext).also { instance = it }
            }

        private fun buildDatabase(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, DB_NAME)
                .addMigrations(MIGRATION_1_2)
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        db.execSQL(
                            "INSERT INTO sources (id, name, colorIndex) VALUES (1, 'IFS Academy', 0)"
                        )
                        db.execSQL(
                            "INSERT INTO sources (id, name, colorIndex) VALUES (2, 'OmniByte', 1)"
                        )
                    }
                })
                .build()
    }
}
