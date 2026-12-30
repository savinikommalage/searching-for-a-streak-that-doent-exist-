package com.streaknotfound.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.streaknotfound.app.data.local.entity.AchievementUnlockEntity
import com.streaknotfound.app.data.local.entity.CourseEntity
import com.streaknotfound.app.data.local.entity.DocumentEntity
import com.streaknotfound.app.data.local.entity.IdeaEntity
import com.streaknotfound.app.data.local.entity.KpiArchiveEntity
import com.streaknotfound.app.data.local.entity.KpiEntity
import com.streaknotfound.app.data.local.entity.ProgressLogEntity
import com.streaknotfound.app.data.local.entity.SourceEntity
import com.streaknotfound.app.data.local.entity.StreakEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StreakDao {
    @Query("SELECT * FROM streaks ORDER BY hotbarOrder ASC, id ASC")
    fun observeAll(): Flow<List<StreakEntity>>

    @Query("SELECT * FROM streaks ORDER BY hotbarOrder ASC, id ASC")
    suspend fun getAll(): List<StreakEntity>

    @Query("SELECT * FROM streaks WHERE id = :id")
    suspend fun getById(id: Long): StreakEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: StreakEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<StreakEntity>)

    @Update
    suspend fun update(entity: StreakEntity)

    @Query("DELETE FROM streaks WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM streaks")
    suspend fun deleteAll()
}

@Dao
interface SourceDao {
    @Query("SELECT * FROM sources ORDER BY id ASC")
    fun observeAll(): Flow<List<SourceEntity>>

    @Query("SELECT * FROM sources ORDER BY id ASC")
    suspend fun getAll(): List<SourceEntity>

    @Query("SELECT COUNT(*) FROM sources")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: SourceEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<SourceEntity>)

    @Query("DELETE FROM sources WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM sources")
    suspend fun deleteAll()
}

@Dao
interface CourseDao {
    @Query("SELECT * FROM courses ORDER BY updatedAtMillis DESC, id DESC")
    fun observeAll(): Flow<List<CourseEntity>>

    @Query("SELECT * FROM courses ORDER BY updatedAtMillis DESC, id DESC")
    suspend fun getAll(): List<CourseEntity>

    @Query("SELECT * FROM courses WHERE id = :id")
    suspend fun getById(id: Long): CourseEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: CourseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<CourseEntity>)

    @Update
    suspend fun update(entity: CourseEntity)

    @Query("DELETE FROM courses WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM courses")
    suspend fun deleteAll()
}

@Dao
interface DocumentDao {
    @Query("SELECT * FROM documents ORDER BY updatedAtMillis DESC, id DESC")
    fun observeAll(): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents ORDER BY updatedAtMillis DESC, id DESC")
    suspend fun getAll(): List<DocumentEntity>

    @Query("SELECT * FROM documents WHERE id = :id")
    suspend fun getById(id: Long): DocumentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: DocumentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<DocumentEntity>)

    @Update
    suspend fun update(entity: DocumentEntity)

    @Query("DELETE FROM documents WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM documents")
    suspend fun deleteAll()
}

@Dao
interface KpiDao {
    @Query("SELECT * FROM kpis WHERE period = :period ORDER BY id ASC")
    fun observeByPeriod(period: String): Flow<List<KpiEntity>>

    @Query("SELECT * FROM kpis ORDER BY period DESC, id ASC")
    fun observeAll(): Flow<List<KpiEntity>>

    @Query("SELECT * FROM kpis WHERE period = :period ORDER BY id ASC")
    suspend fun getByPeriod(period: String): List<KpiEntity>

    @Query("SELECT * FROM kpis ORDER BY id ASC")
    suspend fun getAll(): List<KpiEntity>

    @Query("SELECT * FROM kpis WHERE id = :id")
    suspend fun getById(id: Long): KpiEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: KpiEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<KpiEntity>)

    @Update
    suspend fun update(entity: KpiEntity)

    @Query("DELETE FROM kpis WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM kpis")
    suspend fun deleteAll()

    @Query("UPDATE kpis SET isDone = 0, period = :newPeriod WHERE period = :oldPeriod")
    suspend fun resetAndAdvancePeriod(oldPeriod: String, newPeriod: String)

    @Query("SELECT * FROM kpi_archives ORDER BY archivedAtMillis DESC")
    fun observeArchives(): Flow<List<KpiArchiveEntity>>

    @Query("SELECT * FROM kpi_archives ORDER BY archivedAtMillis DESC")
    suspend fun getAllArchives(): List<KpiArchiveEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArchive(archive: KpiArchiveEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllArchives(archives: List<KpiArchiveEntity>)

    @Query("DELETE FROM kpi_archives")
    suspend fun deleteAllArchives()
}

@Dao
interface ProgressLogDao {
    @Query("SELECT * FROM progress_logs ORDER BY createdAtMillis ASC, id ASC")
    fun observeAll(): Flow<List<ProgressLogEntity>>

    @Query("SELECT * FROM progress_logs ORDER BY createdAtMillis ASC, id ASC")
    suspend fun getAll(): List<ProgressLogEntity>

    @Query("SELECT * FROM progress_logs WHERE date = :date ORDER BY createdAtMillis ASC")
    suspend fun getByDate(date: String): List<ProgressLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ProgressLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<ProgressLogEntity>)

    @Query("DELETE FROM progress_logs")
    suspend fun deleteAll()
}

@Dao
interface AchievementDao {
    @Query("SELECT * FROM achievement_unlocks ORDER BY unlockedAtMillis ASC")
    fun observeAll(): Flow<List<AchievementUnlockEntity>>

    @Query("SELECT * FROM achievement_unlocks")
    suspend fun getAll(): List<AchievementUnlockEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(entities: List<AchievementUnlockEntity>)

    @Query("DELETE FROM achievement_unlocks")
    suspend fun deleteAll()
}

@Dao
interface IdeaDao {
    @Query("SELECT * FROM ideas ORDER BY isDone ASC, updatedAtMillis DESC, id DESC")
    fun observeAll(): Flow<List<IdeaEntity>>

    @Query("SELECT * FROM ideas ORDER BY id ASC")
    suspend fun getAll(): List<IdeaEntity>

    @Query("SELECT * FROM ideas WHERE id = :id")
    suspend fun getById(id: Long): IdeaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: IdeaEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<IdeaEntity>)

    @Update
    suspend fun update(entity: IdeaEntity)

    @Query("DELETE FROM ideas WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM ideas")
    suspend fun deleteAll()
}
