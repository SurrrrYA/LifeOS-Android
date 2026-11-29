package com.lifeos.app.data.sync

import com.lifeos.app.data.auth.SessionRepository
import com.lifeos.app.data.local.dao.ApplicationEventDao
import com.lifeos.app.data.local.dao.CalendarEventDao
import com.lifeos.app.data.local.dao.ImportantDateDao
import com.lifeos.app.data.local.dao.JobApplicationDao
import com.lifeos.app.data.local.dao.LearningTrackDao
import com.lifeos.app.data.local.dao.MilestoneDao
import com.lifeos.app.data.local.dao.NoteDao
import com.lifeos.app.data.local.dao.ProjectDao
import com.lifeos.app.data.local.dao.StockHoldingDao
import com.lifeos.app.data.local.dao.StockTransactionDao
import com.lifeos.app.data.local.dao.TaskDao
import com.lifeos.app.data.local.dao.TransactionDao
import com.lifeos.app.data.local.dao.WorkDao
import com.lifeos.app.data.local.entity.SyncStatus
import com.lifeos.app.data.preferences.PreferencesRepository
import com.lifeos.app.data.remote.supabase.SupabaseDataApi
import com.lifeos.app.data.remote.supabase.toEntity
import com.lifeos.app.data.remote.supabase.toEpochMillis
import com.lifeos.app.data.remote.supabase.toRemote
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.IOException
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

class SyncAccountMismatchException(message: String) : IllegalStateException(message)

data class SyncSummary(
    val pushed: Int,
    val pulled: Int,
    val conflicts: Int,
    val repaired: Int = 0
) {
    val message: String
        get() = buildString {
            append("Sinkronisasi selesai: $pushed dikirim, $pulled diterima")
            if (conflicts > 0) append(", $conflicts konflik")
            if (repaired > 0) append(", $repaired data lokal dirapikan")
        }
}

@Singleton
class SyncManager @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val dataApi: SupabaseDataApi,
    private val preferencesRepository: PreferencesRepository,
    private val taskDao: TaskDao,
    private val noteDao: NoteDao,
    private val projectDao: ProjectDao,
    private val workDao: WorkDao,
    private val milestoneDao: MilestoneDao,
    private val calendarEventDao: CalendarEventDao,
    private val importantDateDao: ImportantDateDao,
    private val transactionDao: TransactionDao,
    private val learningTrackDao: LearningTrackDao,
    private val jobApplicationDao: JobApplicationDao,
    private val applicationEventDao: ApplicationEventDao,
    private val stockHoldingDao: StockHoldingDao,
    private val stockTransactionDao: StockTransactionDao
) {
    private val mutex = Mutex()

    private data class PullResult(val pulled: Int, val conflicts: Int)

    private companion object {
        // Bump when new tables are added so the next sync performs a full pull.
        const val CURRENT_SYNC_VERSION = 2
    }

    suspend fun sync(): Result<SyncSummary> = mutex.withLock {
        if (!dataApi.configured) {
            return@withLock Result.failure(IllegalStateException("Supabase belum dikonfigurasi"))
        }
        val session = sessionRepository.validSession()
            ?: return@withLock Result.failure(IllegalStateException("Belum masuk ke akun cloud"))

        val prefs = preferencesRepository.preferences.first()
        if (prefs.syncUserId.isNotBlank() && prefs.syncUserId != session.userId) {
            val message = "Akun cloud berbeda. Data lokal tidak disinkronkan agar tidak tercampur. " +
                "Backup lalu hapus data lokal sebelum memakai akun lain."
            preferencesRepository.recordSyncError(message)
            return@withLock Result.failure(SyncAccountMismatchException(message))
        }

        val sameUser = prefs.syncUserId == session.userId
        val requiresFullSync = prefs.syncVersion < CURRENT_SYNC_VERSION
        val lastSyncAt = if (sameUser && !requiresFullSync) prefs.lastSyncAt else 0L
        val since = if (lastSyncAt > 0L) {
            Instant.ofEpochMilli((lastSyncAt - 2_000L).coerceAtLeast(0L)).toString()
        } else {
            null
        }
        val startedAt = System.currentTimeMillis()
        var pulled = 0
        var pushed = 0
        var conflicts = 0
        val repaired = runCatching { repairOrphans() }.getOrDefault(0)

        fun recordPull(result: PullResult) {
            pulled += result.pulled
            conflicts += result.conflicts
        }

        try {
            val pullResult = retrying {
                pulled = 0
                conflicts = 0
                // Pull parent rows before children because of foreign keys.
                recordPull(
                pullTable(
                    dataApi.pullWorkItems(session, since).getOrThrow(),
                    workDao::getById,
                    { it.updatedAt },
                    { it.syncStatus },
                    { it.id },
                    { it.updatedAt.toEpochMillis() ?: 0L },
                    { it.toEntity() },
                    workDao::upsert
                )
            )
            recordPull(
                pullTable(
                    dataApi.pullMilestones(session, since).getOrThrow(),
                    milestoneDao::getById,
                    { it.updatedAt },
                    { it.syncStatus },
                    { it.id },
                    { it.updatedAt.toEpochMillis() ?: 0L },
                    { it.toEntity() },
                    milestoneDao::upsert
                )
            )
            recordPull(
                pullTable(
                    dataApi.pullProjects(session, since).getOrThrow(),
                    projectDao::getById,
                    { it.updatedAt },
                    { it.syncStatus },
                    { it.id },
                    { it.updatedAt.toEpochMillis() ?: 0L },
                    { it.toEntity() },
                    projectDao::upsert
                )
            )
            recordPull(
                pullTable(
                    dataApi.pullTasks(session, since).getOrThrow(),
                    taskDao::getById,
                    { it.updatedAt },
                    { it.syncStatus },
                    { it.id },
                    { it.updatedAt.toEpochMillis() ?: 0L },
                    { it.toEntity() },
                    taskDao::upsert
                )
            )
            recordPull(
                pullTable(
                    dataApi.pullNotes(session, since).getOrThrow(),
                    noteDao::getById,
                    { it.updatedAt },
                    { it.syncStatus },
                    { it.id },
                    { it.updatedAt.toEpochMillis() ?: 0L },
                    { it.toEntity() },
                    noteDao::upsert
                )
            )
            recordPull(
                pullTable(
                    dataApi.pullCalendarEvents(session, since).getOrThrow(),
                    calendarEventDao::getById,
                    { it.updatedAt },
                    { it.syncStatus },
                    { it.id },
                    { it.updatedAt.toEpochMillis() ?: 0L },
                    { it.toEntity() },
                    calendarEventDao::upsert
                )
            )
            recordPull(
                pullTable(
                    dataApi.pullImportantDates(session, since).getOrThrow(),
                    importantDateDao::getById,
                    { it.updatedAt },
                    { it.syncStatus },
                    { it.id },
                    { it.updatedAt.toEpochMillis() ?: 0L },
                    { it.toEntity() },
                    importantDateDao::upsert
                )
            )
            recordPull(
                pullTable(
                    dataApi.pullTransactions(session, since).getOrThrow(),
                    transactionDao::getById,
                    { it.updatedAt },
                    { it.syncStatus },
                    { it.id },
                    { it.updatedAt.toEpochMillis() ?: 0L },
                    { it.toEntity() },
                    transactionDao::upsert
                )
            )
            recordPull(
                pullTable(
                    dataApi.pullLearningTracks(session, since).getOrThrow(),
                    learningTrackDao::getById,
                    { it.updatedAt },
                    { it.syncStatus },
                    { it.id },
                    { it.updatedAt.toEpochMillis() ?: 0L },
                    { it.toEntity() },
                    learningTrackDao::upsert
                )
            )
            recordPull(
                pullTable(
                    dataApi.pullJobApplications(session, since).getOrThrow(),
                    jobApplicationDao::getById,
                    { it.updatedAt },
                    { it.syncStatus },
                    { it.id },
                    { it.updatedAt.toEpochMillis() ?: 0L },
                    { it.toEntity() },
                    jobApplicationDao::upsert
                )
            )
            recordPull(
                pullTable(
                    dataApi.pullApplicationEvents(session, since).getOrThrow(),
                    applicationEventDao::getById,
                    { it.updatedAt },
                    { it.syncStatus },
                    { it.id },
                    { it.updatedAt.toEpochMillis() ?: 0L },
                    { it.toEntity() },
                    applicationEventDao::upsert
                )
            )
            recordPull(
                pullTable(
                    dataApi.pullStockHoldings(session, since).getOrThrow(),
                    stockHoldingDao::getById,
                    { it.updatedAt },
                    { it.syncStatus },
                    { it.id },
                    { it.updatedAt.toEpochMillis() ?: 0L },
                    { it.toEntity() },
                    stockHoldingDao::upsert
                )
            )
            recordPull(
                pullTable(
                    dataApi.pullStockTransactions(session, since).getOrThrow(),
                    stockTransactionDao::getById,
                    { it.updatedAt },
                    { it.syncStatus },
                    { it.id },
                    { it.updatedAt.toEpochMillis() ?: 0L },
                    { it.toEntity() },
                    stockTransactionDao::upsert
                )
            )
            }
            if (pullResult.isFailure) {
                val error = pullResult.exceptionOrNull()
                    ?: IllegalStateException("Sinkronisasi gagal")
                val message = "Sinkronisasi gagal: ${error.message ?: "koneksi bermasalah"}. Coba lagi."
                preferencesRepository.setSyncUserId(session.userId)
                preferencesRepository.recordSyncError(message)
                return@withLock Result.failure(IllegalStateException(message, error))
            }

            // Push pending local rows, parent rows first.
            val pushResult = retrying {
                pushed = 0
                pushed += pushTable(
                workDao.getAll(),
                { it.syncStatus },
                { it.toRemote(session.userId) },
                { dataApi.pushWorkItems(session, it).getOrThrow() },
                { workDao.upsertAll(it.map { row -> row.copy(syncStatus = SyncStatus.SYNCED) }) }
            )
            pushed += pushTable(
                milestoneDao.getAll(),
                { it.syncStatus },
                { it.toRemote(session.userId) },
                { dataApi.pushMilestones(session, it).getOrThrow() },
                { milestoneDao.upsertAll(it.map { row -> row.copy(syncStatus = SyncStatus.SYNCED) }) }
            )
            pushed += pushTable(
                projectDao.getAll(),
                { it.syncStatus },
                { it.toRemote(session.userId) },
                { dataApi.pushProjects(session, it).getOrThrow() },
                { projectDao.upsertAll(it.map { row -> row.copy(syncStatus = SyncStatus.SYNCED) }) }
            )
            pushed += pushTable(
                taskDao.getAll(),
                { it.syncStatus },
                { it.toRemote(session.userId) },
                { dataApi.pushTasks(session, it).getOrThrow() },
                { taskDao.upsertAll(it.map { row -> row.copy(syncStatus = SyncStatus.SYNCED) }) }
            )
            pushed += pushTable(
                noteDao.getAll(),
                { it.syncStatus },
                { it.toRemote(session.userId) },
                { dataApi.pushNotes(session, it).getOrThrow() },
                { noteDao.upsertAll(it.map { row -> row.copy(syncStatus = SyncStatus.SYNCED) }) }
            )
            pushed += pushTable(
                calendarEventDao.getAll(),
                { it.syncStatus },
                { it.toRemote(session.userId) },
                { dataApi.pushCalendarEvents(session, it).getOrThrow() },
                { calendarEventDao.upsertAll(it.map { row -> row.copy(syncStatus = SyncStatus.SYNCED) }) }
            )
            pushed += pushTable(
                importantDateDao.getAll(),
                { it.syncStatus },
                { it.toRemote(session.userId) },
                { dataApi.pushImportantDates(session, it).getOrThrow() },
                { importantDateDao.upsertAll(it.map { row -> row.copy(syncStatus = SyncStatus.SYNCED) }) }
            )
            pushed += pushTable(
                transactionDao.getAll(),
                { it.syncStatus },
                { it.toRemote(session.userId) },
                { dataApi.pushTransactions(session, it).getOrThrow() },
                { transactionDao.upsertAll(it.map { row -> row.copy(syncStatus = SyncStatus.SYNCED) }) }
            )
            pushed += pushTable(
                learningTrackDao.getAll(),
                { it.syncStatus },
                { it.toRemote(session.userId) },
                { dataApi.pushLearningTracks(session, it).getOrThrow() },
                { learningTrackDao.upsertAll(it.map { row -> row.copy(syncStatus = SyncStatus.SYNCED) }) }
            )
            pushed += pushTable(
                jobApplicationDao.getAll(),
                { it.syncStatus },
                { it.toRemote(session.userId) },
                { dataApi.pushJobApplications(session, it).getOrThrow() },
                { jobApplicationDao.upsertAll(it.map { row -> row.copy(syncStatus = SyncStatus.SYNCED) }) }
            )
            pushed += pushTable(
                applicationEventDao.getAll(),
                { it.syncStatus },
                { it.toRemote(session.userId) },
                { dataApi.pushApplicationEvents(session, it).getOrThrow() },
                { applicationEventDao.upsertAll(it.map { row -> row.copy(syncStatus = SyncStatus.SYNCED) }) }
            )
            pushed += pushTable(
                stockHoldingDao.getAll(),
                { it.syncStatus },
                { it.toRemote(session.userId) },
                { dataApi.pushStockHoldings(session, it).getOrThrow() },
                { stockHoldingDao.upsertAll(it.map { row -> row.copy(syncStatus = SyncStatus.SYNCED) }) }
            )
            pushed += pushTable(
                stockTransactionDao.getAll(),
                { it.syncStatus },
                { it.toRemote(session.userId) },
                { dataApi.pushStockTransactions(session, it).getOrThrow() },
                { stockTransactionDao.upsertAll(it.map { row -> row.copy(syncStatus = SyncStatus.SYNCED) }) }
            )
            }
            if (pushResult.isFailure) {
                val error = pushResult.exceptionOrNull()
                    ?: IllegalStateException("Sinkronisasi gagal")
                val message = "Sinkronisasi gagal: ${error.message ?: "koneksi bermasalah"}. Coba lagi."
                preferencesRepository.setSyncUserId(session.userId)
                preferencesRepository.recordSyncError(message)
                return@withLock Result.failure(IllegalStateException(message, error))
            }

            preferencesRepository.setSyncUserId(session.userId)
            preferencesRepository.setSyncVersion(CURRENT_SYNC_VERSION)
            val summary = SyncSummary(
                pushed = pushed,
                pulled = pulled,
                conflicts = conflicts,
                repaired = repaired
            )
            preferencesRepository.recordSyncSuccess(startedAt, conflicts, summary.message)
            Result.success(summary)
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            val message = error.message ?: "Sinkronisasi gagal"
            preferencesRepository.recordSyncError(message)
            Result.failure(error)
        }
    }

    private suspend fun <T> retrying(block: suspend () -> T): Result<T> {
        var lastError: Throwable? = null
        repeat(3) { attempt ->
            val result = runCatching { block() }
            if (result.isSuccess) return result

            val error = result.exceptionOrNull()
            if (error is CancellationException) throw error
            lastError = error
            if (error?.isRetryable() != true) return result
            if (attempt < 2) delay(1_000L * (attempt + 1))
        }
        return Result.failure(lastError ?: IllegalStateException("Sinkronisasi gagal"))
    }

    private fun Throwable?.isRetryable(): Boolean = when (this) {
        is IOException -> true
        is IllegalStateException -> {
            val text = message.orEmpty()
            text.contains("timeout", ignoreCase = true) ||
                text.contains("Supabase error (5")
        }

        else -> false
    }

    /**
     * Prevents foreign-key failures for rows whose parent no longer exists.
     * Tasks with missing links are detached; orphan children are archived
     * locally and marked synced so they do not block the whole sync forever.
     */
    private suspend fun repairOrphans(): Int {
        val now = System.currentTimeMillis()
        var repaired = 0

        val workIds = workDao.getAll().map { it.id }.toSet()
        val projectIds = projectDao.getAll().map { it.id }.toSet()
        taskDao.getAll().forEach { task ->
            val workId = task.workItemId?.takeIf { it in workIds }
            val projectId = task.projectId?.takeIf { it in projectIds }
            if (workId != task.workItemId || projectId != task.projectId) {
                taskDao.upsert(
                    task.copy(
                        workItemId = workId,
                        projectId = projectId,
                        updatedAt = now,
                        syncStatus = SyncStatus.PENDING
                    )
                )
                repaired++
            }
        }

        milestoneDao.getAll().forEach { milestone ->
            if (milestone.workItemId !in workIds && milestone.syncStatus == SyncStatus.PENDING) {
                milestoneDao.upsert(
                    milestone.copy(
                        deletedAt = milestone.deletedAt ?: now,
                        updatedAt = now,
                        syncStatus = SyncStatus.SYNCED
                    )
                )
                repaired++
            }
        }

        val applicationIds = jobApplicationDao.getAll().map { it.id }.toSet()
        applicationEventDao.getAll().forEach { event ->
            if (event.applicationId !in applicationIds &&
                event.syncStatus == SyncStatus.PENDING
            ) {
                applicationEventDao.upsert(
                    event.copy(
                        deletedAt = event.deletedAt ?: now,
                        updatedAt = now,
                        syncStatus = SyncStatus.SYNCED
                    )
                )
                repaired++
            }
        }

        val holdingIds = stockHoldingDao.getAll().map { it.id }.toSet()
        stockTransactionDao.getAll().forEach { transaction ->
            if (transaction.holdingId !in holdingIds &&
                transaction.syncStatus == SyncStatus.PENDING
            ) {
                stockTransactionDao.upsert(
                    transaction.copy(
                        deletedAt = transaction.deletedAt ?: now,
                        updatedAt = now,
                        syncStatus = SyncStatus.SYNCED
                    )
                )
                repaired++
            }
        }

        return repaired
    }

    private suspend fun <L, R> pullTable(
        remoteRows: List<R>,
        localById: suspend (String) -> L?,
        localUpdatedAt: (L) -> Long,
        localSyncStatus: (L) -> SyncStatus,
        remoteId: (R) -> String,
        remoteUpdatedAt: (R) -> Long,
        toLocal: (R) -> L,
        upsertLocal: suspend (L) -> Unit
    ): PullResult {
        var pulled = 0
        var conflicts = 0
        remoteRows.forEach { remote ->
            val local = localById(remoteId(remote))
            val entity = toLocal(remote)
            val remoteTime = remoteUpdatedAt(remote)
            when {
                local == null || remoteTime > localUpdatedAt(local) -> {
                    if (local != null && localSyncStatus(local) == SyncStatus.PENDING) {
                        conflicts++
                    }
                    upsertLocal(entity)
                    pulled++
                }

                localUpdatedAt(local) > remoteTime &&
                    localSyncStatus(local) == SyncStatus.PENDING -> conflicts++
            }
        }
        return PullResult(pulled, conflicts)
    }

    private suspend fun <L, R> pushTable(
        localRows: List<L>,
        localSyncStatus: (L) -> SyncStatus,
        toRemote: (L) -> R,
        pushRemote: suspend (List<R>) -> Unit,
        markSynced: suspend (List<L>) -> Unit
    ): Int {
        val pending = localRows.filter { localSyncStatus(it) == SyncStatus.PENDING }
        if (pending.isEmpty()) return 0
        pushRemote(pending.map(toRemote))
        markSynced(pending)
        return pending.size
    }
}
