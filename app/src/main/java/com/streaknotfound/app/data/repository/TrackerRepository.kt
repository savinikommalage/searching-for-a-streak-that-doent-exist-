package com.streaknotfound.app.data.repository

import androidx.room.withTransaction
import com.streaknotfound.app.data.backup.AchievementBackupDto
import com.streaknotfound.app.data.backup.ArchivedKpiSnapshotItem
import com.streaknotfound.app.data.backup.BackupPayload
import com.streaknotfound.app.data.backup.CourseBackupDto
import com.streaknotfound.app.data.backup.DocumentBackupDto
import com.streaknotfound.app.data.backup.IdeaBackupDto
import com.streaknotfound.app.data.backup.JsonBackupSerializer
import com.streaknotfound.app.data.backup.KpiArchiveBackupDto
import com.streaknotfound.app.data.backup.KpiBackupDto
import com.streaknotfound.app.data.backup.ProgressLogBackupDto
import com.streaknotfound.app.data.backup.SourceBackupDto
import com.streaknotfound.app.data.backup.StreakBackupDto
import com.streaknotfound.app.data.local.AppDatabase
import com.streaknotfound.app.data.local.entity.AchievementUnlockEntity
import com.streaknotfound.app.data.local.entity.CourseEntity
import com.streaknotfound.app.data.local.entity.DocumentEntity
import com.streaknotfound.app.data.local.entity.IdeaEntity
import com.streaknotfound.app.data.local.entity.KpiArchiveEntity
import com.streaknotfound.app.data.local.entity.KpiEntity
import com.streaknotfound.app.data.local.entity.ProgressLogEntity
import com.streaknotfound.app.data.local.entity.SourceEntity
import com.streaknotfound.app.data.local.entity.StreakEntity
import com.streaknotfound.app.data.prefs.UserPrefsRepository
import com.streaknotfound.app.domain.AchievementEvaluator
import com.streaknotfound.app.domain.AppClock
import com.streaknotfound.app.domain.KpiCalculator
import com.streaknotfound.app.domain.ProgressBounds
import com.streaknotfound.app.domain.StreakCalculator
import com.streaknotfound.app.domain.TotemCalculator
import com.streaknotfound.app.domain.XpCalculator
import com.streaknotfound.app.domain.model.AchievementId
import com.streaknotfound.app.domain.model.GoalType
import com.streaknotfound.app.domain.model.IconId
import com.streaknotfound.app.domain.model.ItemType
import com.streaknotfound.app.domain.model.KpiItemInput
import com.streaknotfound.app.domain.model.ProgressEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate

data class CheckInOutcome(
    val wasFirstCheckInToday: Boolean,
    val xpEarned: Int,
    val newDailyStreak: Int,
    val newlyUnlocked: List<AchievementId>
)

class TrackerRepository(
    private val db: AppDatabase,
    val prefs: UserPrefsRepository,
    val clock: AppClock,
    private val onDataChanged: () -> Unit = {}
) {
    private val _unlockedAchievements = MutableSharedFlow<AchievementId>(extraBufferCapacity = 8)
    val unlockedAchievements: SharedFlow<AchievementId> = _unlockedAchievements.asSharedFlow()

    private val _firstCheckInEvents = MutableSharedFlow<CheckInOutcome>(extraBufferCapacity = 4)
    val firstCheckInEvents: SharedFlow<CheckInOutcome> = _firstCheckInEvents.asSharedFlow()

    private val _totemEarnedEvents = MutableSharedFlow<Int>(extraBufferCapacity = 4)
    val totemEarnedEvents: SharedFlow<Int> = _totemEarnedEvents.asSharedFlow()

    private val _clockRevision = MutableStateFlow(0)
    val clockRevision: StateFlow<Int> = _clockRevision.asStateFlow()

    fun notifyClockChanged() {
        _clockRevision.value += 1
        onDataChanged()
    }

    val streaks: Flow<List<StreakEntity>> = db.streakDao().observeAll()
    val sources: Flow<List<SourceEntity>> = db.sourceDao().observeAll()
    val courses: Flow<List<CourseEntity>> = db.courseDao().observeAll()
    val documents: Flow<List<DocumentEntity>> = db.documentDao().observeAll()
    val allKpis: Flow<List<KpiEntity>> = db.kpiDao().observeAll()
    val kpiArchives: Flow<List<KpiArchiveEntity>> = db.kpiDao().observeArchives()
    val progressLogs: Flow<List<ProgressLogEntity>> = db.progressLogDao().observeAll()
    val achievementUnlocks: Flow<List<AchievementUnlockEntity>> = db.achievementDao().observeAll()
    val ideas: Flow<List<IdeaEntity>> = db.ideaDao().observeAll()

    fun observeKpisForPeriod(period: String): Flow<List<KpiEntity>> =
        db.kpiDao().observeByPeriod(period)

    // --- Streaks / Hotbar ---

    suspend fun addStreak(
        name: String,
        icon: IconId,
        goalType: GoalType,
        weeklyTarget: Int = 1,
        reminderTimeMinutes: Int? = null
    ): Long {
        val trimmed = name.trim()
        require(trimmed.isNotEmpty()) { "Streak name cannot be blank" }
        val existingCount = db.streakDao().getAll().size
        val id = db.streakDao().insert(
            StreakEntity(
                name = trimmed,
                icon = icon.key,
                goalType = goalType.name,
                weeklyTarget = weeklyTarget.coerceIn(1, 7),
                reminderTimeMinutes = reminderTimeMinutes,
                hotbarOrder = existingCount,
                createdEpochDay = clock.today().toEpochDay()
            )
        )
        onDataChanged()
        return id
    }

    suspend fun updateStreak(
        id: Long,
        name: String,
        icon: IconId,
        goalType: GoalType,
        weeklyTarget: Int = 1
    ): Boolean {
        val existing = db.streakDao().getById(id) ?: return false
        val trimmed = name.trim()
        require(trimmed.isNotEmpty()) { "Streak name cannot be blank" }
        db.streakDao().update(
            existing.copy(
                name = trimmed,
                icon = icon.key,
                goalType = goalType.name,
                weeklyTarget = weeklyTarget.coerceIn(1, 7)
            )
        )
        onDataChanged()
        return true
    }

    suspend fun deleteStreak(id: Long) {
        db.streakDao().deleteById(id)
        onDataChanged()
    }

    suspend fun toggleStreakCheckInToday(streakId: Long): CheckInOutcome? {
        val today = clock.today()
        val existingLogs = db.progressLogDao().getAll().toDomainEntries()
        val alreadyCheckedToday = StreakCalculator.activeDatesFromLogs(existingLogs).contains(today)
        val doneIdsToday = StreakCalculator.completedStreakIdsOnDate(existingLogs, today)
        val isCurrentlyDone = streakId in doneIdsToday

        return if (isCurrentlyDone) {
            db.progressLogDao().insert(
                ProgressLogEntity(
                    date = today.toString(),
                    itemType = ItemType.STREAK.name,
                    itemId = streakId,
                    delta = -1,
                    xpDelta = -XpCalculator.XP_CHECK_IN,
                    createdAtMillis = clock.nowEpochMillis()
                )
            )
            onDataChanged()
            null
        } else {
            recordPositiveProgress(
                itemType = ItemType.STREAK,
                itemId = streakId,
                delta = 1,
                xpDelta = XpCalculator.XP_CHECK_IN,
                wasAlreadyCheckedInToday = alreadyCheckedToday
            )
        }
    }

    // --- Sources ---

    suspend fun addSource(name: String, colorIndex: Int): Long {
        val trimmed = name.trim()
        require(trimmed.isNotEmpty()) { "Source name cannot be blank" }
        val id = db.sourceDao().insert(
            SourceEntity(name = trimmed, colorIndex = colorIndex.coerceAtLeast(0))
        )
        onDataChanged()
        return id
    }

    suspend fun deleteSource(id: Long) {
        db.sourceDao().deleteById(id)
        onDataChanged()
    }

    // --- Courses ---

    suspend fun addCourse(
        name: String,
        sourceId: Long?,
        totalEpisodes: Int,
        icon: IconId = IconId.BOOK
    ): Long {
        val trimmed = name.trim()
        require(trimmed.isNotEmpty()) { "Course name cannot be blank" }
        val id = db.courseDao().insert(
            CourseEntity(
                name = trimmed,
                sourceId = sourceId,
                totalEpisodes = ProgressBounds.sanitizeTotalEpisodes(totalEpisodes),
                doneEpisodes = 0,
                icon = icon.key,
                updatedAtMillis = clock.nowEpochMillis()
            )
        )
        onDataChanged()
        return id
    }

    suspend fun updateCourse(
        courseId: Long,
        name: String,
        sourceId: Long?,
        totalEpisodes: Int,
        doneEpisodes: Int,
        icon: IconId? = null
    ): Boolean {
        val existing = db.courseDao().getById(courseId) ?: return false
        val trimmed = name.trim()
        require(trimmed.isNotEmpty()) { "Course name cannot be blank" }
        val safeTotal = ProgressBounds.sanitizeTotalEpisodes(totalEpisodes)
        val safeDone = ProgressBounds.clampDoneEpisodes(doneEpisodes, safeTotal)
        db.courseDao().update(
            existing.copy(
                name = trimmed,
                sourceId = sourceId,
                totalEpisodes = safeTotal,
                doneEpisodes = safeDone,
                icon = icon?.key ?: existing.icon,
                updatedAtMillis = clock.nowEpochMillis()
            )
        )
        onDataChanged()
        return true
    }

    suspend fun deleteCourse(id: Long) {
        db.courseDao().deleteById(id)
        onDataChanged()
    }

    suspend fun incrementCourseEpisode(courseId: Long): CheckInOutcome? {
        val course = db.courseDao().getById(courseId) ?: return null
        val nextDone = ProgressBounds.incrementEpisode(course.doneEpisodes, course.totalEpisodes)
        if (nextDone == course.doneEpisodes) return null

        val today = clock.today()
        val wasChecked = StreakCalculator.activeDatesFromLogs(
            db.progressLogDao().getAll().toDomainEntries()
        ).contains(today)

        val finishedNow = ProgressBounds.isCourseComplete(nextDone, course.totalEpisodes)
        val xp = XpCalculator.XP_CHECK_IN +
            if (finishedNow) XpCalculator.XP_COURSE_COMPLETE_BONUS else 0

        db.courseDao().update(
            course.copy(doneEpisodes = nextDone, updatedAtMillis = clock.nowEpochMillis())
        )
        return recordPositiveProgress(
            itemType = ItemType.COURSE,
            itemId = courseId,
            delta = 1,
            xpDelta = xp,
            wasAlreadyCheckedInToday = wasChecked
        )
    }

    suspend fun undoCourseEpisode(courseId: Long): Boolean {
        val course = db.courseDao().getById(courseId) ?: return false
        val prevDone = ProgressBounds.undoEpisode(course.doneEpisodes, course.totalEpisodes)
        if (prevDone == course.doneEpisodes) return false

        db.courseDao().update(
            course.copy(doneEpisodes = prevDone, updatedAtMillis = clock.nowEpochMillis())
        )
        db.progressLogDao().insert(
            ProgressLogEntity(
                date = clock.today().toString(),
                itemType = ItemType.COURSE.name,
                itemId = courseId,
                delta = -1,
                xpDelta = -XpCalculator.XP_CHECK_IN,
                createdAtMillis = clock.nowEpochMillis()
            )
        )
        onDataChanged()
        return true
    }

    // --- Documents ---

    suspend fun addDocument(title: String, icon: IconId = IconId.BOOK): Long {
        val trimmed = title.trim()
        require(trimmed.isNotEmpty()) { "Document title cannot be blank" }
        val id = db.documentDao().insert(
            DocumentEntity(
                title = trimmed,
                progressPercent = 0,
                icon = icon.key,
                updatedAtMillis = clock.nowEpochMillis()
            )
        )
        onDataChanged()
        return id
    }

    suspend fun renameDocument(id: Long, title: String) {
        val trimmed = title.trim()
        require(trimmed.isNotEmpty()) { "Document title cannot be blank" }
        val doc = db.documentDao().getById(id) ?: return
        // updatedAtMillis stays put so a rename does not reorder the queue
        db.documentDao().update(doc.copy(title = trimmed))
        onDataChanged()
    }

    suspend fun deleteDocument(id: Long) {
        db.documentDao().deleteById(id)
        onDataChanged()
    }

    suspend fun stepDocumentPercent(docId: Long, deltaSteps: Int): CheckInOutcome? {
        val doc = db.documentDao().getById(docId) ?: return null
        val target = ProgressBounds.stepDocPercent(doc.progressPercent, deltaSteps)
        return applyDocumentPercent(doc, target)
    }

    suspend fun tapDocumentBlock(docId: Long, blockIndex1Based: Int): CheckInOutcome? {
        val doc = db.documentDao().getById(docId) ?: return null
        val target = ProgressBounds.tapDocBlock(doc.progressPercent, blockIndex1Based)
        return applyDocumentPercent(doc, target)
    }

    private suspend fun applyDocumentPercent(doc: DocumentEntity, targetPercent: Int): CheckInOutcome? {
        val delta = targetPercent - doc.progressPercent
        if (delta == 0) return null

        val today = clock.today()
        val wasChecked = StreakCalculator.activeDatesFromLogs(
            db.progressLogDao().getAll().toDomainEntries()
        ).contains(today)

        db.documentDao().update(
            doc.copy(progressPercent = targetPercent, updatedAtMillis = clock.nowEpochMillis())
        )

        return if (delta > 0) {
            val completedNow = !ProgressBounds.isDocComplete(doc.progressPercent) &&
                ProgressBounds.isDocComplete(targetPercent)
            val xp = XpCalculator.XP_CHECK_IN +
                if (completedNow) XpCalculator.XP_DOC_COMPLETE_BONUS else 0
            recordPositiveProgress(
                itemType = ItemType.DOCUMENT,
                itemId = doc.id,
                delta = delta,
                xpDelta = xp,
                wasAlreadyCheckedInToday = wasChecked
            )
        } else {
            db.progressLogDao().insert(
                ProgressLogEntity(
                    date = today.toString(),
                    itemType = ItemType.DOCUMENT.name,
                    itemId = doc.id,
                    delta = delta,
                    xpDelta = 0,
                    createdAtMillis = clock.nowEpochMillis()
                )
            )
            onDataChanged()
            null
        }
    }

    // --- KPIs ---

    suspend fun addKpi(
        title: String,
        points: Int,
        weightPercent: Int,
        period: String = clock.currentPeriod()
    ): Long {
        val trimmed = title.trim()
        require(trimmed.isNotEmpty()) { "KPI title cannot be blank" }
        val id = db.kpiDao().insert(
            KpiEntity(
                title = trimmed,
                points = points.coerceAtLeast(0),
                weightPercent = weightPercent.coerceAtLeast(0),
                isDone = false,
                period = period
            )
        )
        onDataChanged()
        return id
    }

    suspend fun deleteKpi(id: Long) {
        db.kpiDao().deleteById(id)
        onDataChanged()
    }

    suspend fun toggleKpiDone(kpiId: Long): CheckInOutcome? {
        val kpi = db.kpiDao().getById(kpiId) ?: return null
        val nextDone = !kpi.isDone
        val today = clock.today()
        val wasChecked = StreakCalculator.activeDatesFromLogs(
            db.progressLogDao().getAll().toDomainEntries()
        ).contains(today)

        db.kpiDao().update(kpi.copy(isDone = nextDone))
        return if (nextDone) {
            recordPositiveProgress(
                itemType = ItemType.KPI,
                itemId = kpiId,
                delta = 1,
                xpDelta = XpCalculator.XP_KPI_TICK,
                wasAlreadyCheckedInToday = wasChecked
            )
        } else {
            db.progressLogDao().insert(
                ProgressLogEntity(
                    date = today.toString(),
                    itemType = ItemType.KPI.name,
                    itemId = kpiId,
                    delta = -1,
                    xpDelta = -XpCalculator.XP_KPI_TICK,
                    createdAtMillis = clock.nowEpochMillis()
                )
            )
            onDataChanged()
            null
        }
    }

    suspend fun archiveAndResetKpis(currentPeriod: String, nextPeriod: String): Long {
        val items = db.kpiDao().getByPeriod(currentPeriod)
        val summary = KpiCalculator.calculate(
            items.map { KpiItemInput(it.points, it.weightPercent, it.isDone) }
        )
        val snapshotJson = JsonBackupSerializer.encodeArchiveItems(
            items.map { ArchivedKpiSnapshotItem(it.title, it.points, it.weightPercent, it.isDone) }
        )
        val archiveId = db.withTransaction {
            val id = db.kpiDao().insertArchive(
                KpiArchiveEntity(
                    period = currentPeriod,
                    earnedPoints = summary.earnedPoints,
                    totalPoints = summary.totalPoints,
                    weightedPercent = summary.weightedPercent,
                    itemsJson = snapshotJson,
                    archivedAtMillis = clock.nowEpochMillis()
                )
            )
            db.kpiDao().resetAndAdvancePeriod(oldPeriod = currentPeriod, newPeriod = nextPeriod)
            id
        }
        onDataChanged()
        return archiveId
    }

    // --- Ideas ---

    suspend fun addIdea(title: String, note: String = ""): Long {
        val trimmed = title.trim()
        require(trimmed.isNotEmpty()) { "Idea title cannot be blank" }
        val now = clock.nowEpochMillis()
        val id = db.ideaDao().insert(
            IdeaEntity(
                title = trimmed,
                note = note.trim(),
                isDone = false,
                createdAtMillis = now,
                updatedAtMillis = now
            )
        )
        onDataChanged()
        return id
    }

    suspend fun updateIdea(id: Long, title: String, note: String): Boolean {
        val existing = db.ideaDao().getById(id) ?: return false
        val trimmed = title.trim()
        require(trimmed.isNotEmpty()) { "Idea title cannot be blank" }
        db.ideaDao().update(
            existing.copy(
                title = trimmed,
                note = note.trim(),
                updatedAtMillis = clock.nowEpochMillis()
            )
        )
        onDataChanged()
        return true
    }

    suspend fun toggleIdeaDone(id: Long): Boolean {
        val existing = db.ideaDao().getById(id) ?: return false
        db.ideaDao().update(
            existing.copy(
                isDone = !existing.isDone,
                updatedAtMillis = clock.nowEpochMillis()
            )
        )
        onDataChanged()
        return true
    }

    suspend fun deleteIdea(id: Long) {
        db.ideaDao().deleteById(id)
        onDataChanged()
    }

    // --- Backup / Restore / Reset ---

    suspend fun exportJson(): String {
        val payload = BackupPayload(
            schemaVersion = BackupPayload.CURRENT_SCHEMA_VERSION,
            exportedAtMillis = clock.nowEpochMillis(),
            darkTheme = prefs.current.darkTheme,
            totemStartDate = prefs.current.totemStartDate?.toString(),
            streaks = db.streakDao().getAll().map {
                StreakBackupDto(
                    id = it.id,
                    name = it.name,
                    icon = it.icon,
                    goalType = it.goalType,
                    weeklyTarget = it.weeklyTarget,
                    reminderTimeMinutes = it.reminderTimeMinutes,
                    hotbarOrder = it.hotbarOrder,
                    createdEpochDay = it.createdEpochDay
                )
            },
            sources = db.sourceDao().getAll().map { SourceBackupDto(it.id, it.name, it.colorIndex) },
            courses = db.courseDao().getAll().map {
                CourseBackupDto(
                    id = it.id,
                    name = it.name,
                    sourceId = it.sourceId,
                    totalEpisodes = it.totalEpisodes,
                    doneEpisodes = it.doneEpisodes,
                    icon = it.icon,
                    updatedAtMillis = it.updatedAtMillis
                )
            },
            documents = db.documentDao().getAll().map {
                DocumentBackupDto(it.id, it.title, it.progressPercent, it.icon, it.updatedAtMillis)
            },
            kpis = db.kpiDao().getAll().map {
                KpiBackupDto(it.id, it.title, it.points, it.weightPercent, it.isDone, it.period)
            },
            kpiArchives = db.kpiDao().getAllArchives().map {
                KpiArchiveBackupDto(
                    it.id,
                    it.period,
                    it.earnedPoints,
                    it.totalPoints,
                    it.weightedPercent,
                    it.itemsJson,
                    it.archivedAtMillis
                )
            },
            progressLogs = db.progressLogDao().getAll().map {
                ProgressLogBackupDto(
                    it.id,
                    it.date,
                    it.itemType,
                    it.itemId,
                    it.delta,
                    it.xpDelta,
                    it.createdAtMillis
                )
            },
            achievements = db.achievementDao().getAll().map {
                AchievementBackupDto(it.achievementId, it.unlockedAtMillis)
            },
            ideas = db.ideaDao().getAll().map {
                IdeaBackupDto(it.id, it.title, it.note, it.isDone, it.createdAtMillis, it.updatedAtMillis)
            }
        )
        return JsonBackupSerializer.encode(payload)
    }

    suspend fun importJson(rawJson: String): Result<Unit> {
        val parsed = JsonBackupSerializer.decodeAndSanitize(rawJson)
            .getOrElse { return Result.failure(it) }

        return runCatching {
            db.withTransaction {
                db.courseDao().deleteAll()
                db.sourceDao().deleteAll()
                db.streakDao().deleteAll()
                db.documentDao().deleteAll()
                db.kpiDao().deleteAll()
                db.kpiDao().deleteAllArchives()
                db.progressLogDao().deleteAll()
                db.achievementDao().deleteAll()
                db.ideaDao().deleteAll()

                val sourcesToRestore = parsed.sources.ifEmpty {
                    AppDatabase.DEFAULT_SOURCES.map { SourceBackupDto(it.id, it.name, it.colorIndex) }
                }
                db.sourceDao().insertAll(
                    sourcesToRestore.map { SourceEntity(it.id, it.name, it.colorIndex) }
                )
                db.streakDao().insertAll(
                    parsed.streaks.map {
                        StreakEntity(
                            it.id,
                            it.name,
                            it.icon,
                            it.goalType,
                            it.weeklyTarget,
                            it.reminderTimeMinutes,
                            it.hotbarOrder,
                            it.createdEpochDay
                        )
                    }
                )
                db.courseDao().insertAll(
                    parsed.courses.map {
                        CourseEntity(
                            it.id,
                            it.name,
                            it.sourceId,
                            it.totalEpisodes,
                            it.doneEpisodes,
                            it.icon,
                            it.updatedAtMillis
                        )
                    }
                )
                db.documentDao().insertAll(
                    parsed.documents.map {
                        DocumentEntity(it.id, it.title, it.progressPercent, it.icon, it.updatedAtMillis)
                    }
                )
                db.kpiDao().insertAll(
                    parsed.kpis.map {
                        KpiEntity(it.id, it.title, it.points, it.weightPercent, it.isDone, it.period)
                    }
                )
                db.kpiDao().insertAllArchives(
                    parsed.kpiArchives.map {
                        KpiArchiveEntity(
                            it.id,
                            it.period,
                            it.earnedPoints,
                            it.totalPoints,
                            it.weightedPercent,
                            it.itemsJson,
                            it.archivedAtMillis
                        )
                    }
                )
                db.progressLogDao().insertAll(
                    parsed.progressLogs.map {
                        ProgressLogEntity(
                            it.id,
                            it.date,
                            it.itemType,
                            it.itemId,
                            it.delta,
                            it.xpDelta,
                            it.createdAtMillis
                        )
                    }
                )
                db.achievementDao().insertAll(
                    parsed.achievements.map {
                        AchievementUnlockEntity(it.achievementId, it.unlockedAtMillis)
                    }
                )
                db.ideaDao().insertAll(
                    parsed.ideas.map {
                        IdeaEntity(it.id, it.title, it.note, it.isDone, it.createdAtMillis, it.updatedAtMillis)
                    }
                )
            }
            prefs.setDarkTheme(parsed.darkTheme)
            parsed.totemStartDate
                ?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
                ?.let { prefs.setTotemStart(it) }
            prefs.setLastShownTotemSave(clock.today().minusDays(1))
            onDataChanged()
        }
    }

    suspend fun resetAllData() {
        db.withTransaction {
            db.courseDao().deleteAll()
            db.sourceDao().deleteAll()
            db.streakDao().deleteAll()
            db.documentDao().deleteAll()
            db.kpiDao().deleteAll()
            db.kpiDao().deleteAllArchives()
            db.progressLogDao().deleteAll()
            db.achievementDao().deleteAll()
            db.ideaDao().deleteAll()
            db.sourceDao().insertAll(AppDatabase.DEFAULT_SOURCES)
        }
        prefs.resetAll()
        prefs.ensureTotemStart(clock.today())
        onDataChanged()
    }

    // --- Internal helpers ---

    private suspend fun recordPositiveProgress(
        itemType: ItemType,
        itemId: Long,
        delta: Int,
        xpDelta: Int,
        wasAlreadyCheckedInToday: Boolean
    ): CheckInOutcome {
        val now = clock.nowEpochMillis()
        val today = clock.today()

        db.progressLogDao().insert(
            ProgressLogEntity(
                date = today.toString(),
                itemType = itemType.name,
                itemId = itemId,
                delta = delta,
                xpDelta = xpDelta,
                createdAtMillis = now
            )
        )

        val allEntries = db.progressLogDao().getAll().toDomainEntries()
        val activeDates = StreakCalculator.activeDatesFromLogs(allEntries)
        val totemStart = prefs.current.totemStartDate
        val totems = TotemCalculator.calculate(activeDates, today, totemStart)
        val stats = StreakCalculator.calculateDailyStreak(activeDates, today, totems.savedDates)
        val maxHotbar = StreakCalculator.maxDistinctStreaksCompletedInOneDay(allEntries)

        val existingIds = db.achievementDao().getAll()
            .mapNotNull { AchievementId.fromName(it.achievementId) }
            .toSet()

        val newlyUnlocked = AchievementEvaluator.newlyUnlocked(
            alreadyUnlocked = existingIds,
            totalActiveDays = stats.totalActiveDays,
            bestDailyStreak = stats.best,
            maxHotbarSlotsInOneDay = maxHotbar
        )

        if (newlyUnlocked.isNotEmpty()) {
            db.achievementDao().insertAll(
                newlyUnlocked.map { AchievementUnlockEntity(it.name, now) }
            )
            newlyUnlocked.forEach { _unlockedAchievements.tryEmit(it) }
        }

        onDataChanged()
        val outcome = CheckInOutcome(
            wasFirstCheckInToday = !wasAlreadyCheckedInToday,
            xpEarned = xpDelta + newlyUnlocked.sumOf { it.xpReward },
            newDailyStreak = stats.current,
            newlyUnlocked = newlyUnlocked
        )
        if (outcome.wasFirstCheckInToday) {
            _firstCheckInEvents.tryEmit(outcome)
            val heldBefore = TotemCalculator.calculate(activeDates - today, today, totemStart).held
            if (totems.held > heldBefore) _totemEarnedEvents.tryEmit(totems.held)
        }
        return outcome
    }

    /**
     * Used by debug tooling to simulate a 5-day streak that broke 2 days ago.
     */
    suspend fun simulateBrokenStreakForDebug() {
        val today = clock.today()
        val now = clock.nowEpochMillis()
        db.progressLogDao().deleteAll()
        val logs = (2L..6L).map { daysAgo ->
            ProgressLogEntity(
                date = today.minusDays(daysAgo).toString(),
                itemType = ItemType.STREAK.name,
                itemId = 0L,
                delta = 1,
                xpDelta = XpCalculator.XP_CHECK_IN,
                createdAtMillis = now - daysAgo * 86_400_000L
            )
        }
        db.progressLogDao().insertAll(logs)
        prefs.clearBrokenStreakAck()
        onDataChanged()
    }

    suspend fun simulateTotemSaveForDebug(missedDays: Int) {
        val today = clock.today()
        val now = clock.nowEpochMillis()
        val streakLength = if (missedDays > 1) 15L else 12L
        db.progressLogDao().deleteAll()
        db.progressLogDao().insertAll(
            (1L..streakLength).map { it + missedDays }.map { daysAgo ->
                ProgressLogEntity(
                    date = today.minusDays(daysAgo).toString(),
                    itemType = ItemType.STREAK.name,
                    itemId = 0L,
                    delta = 1,
                    xpDelta = XpCalculator.XP_CHECK_IN,
                    createdAtMillis = now - daysAgo * 86_400_000L
                )
            }
        )
        prefs.setTotemStart(today.minusDays(30))
        prefs.setLastShownTotemSave(today.minusDays(30))
        onDataChanged()
    }
}

fun List<ProgressLogEntity>.toDomainEntries(): List<ProgressEntry> =
    mapNotNull { entity ->
        runCatching {
            ProgressEntry(
                date = LocalDate.parse(entity.date),
                itemType = ItemType.fromString(entity.itemType),
                itemId = entity.itemId,
                delta = entity.delta,
                xpDelta = entity.xpDelta
            )
        }.getOrNull()
    }
