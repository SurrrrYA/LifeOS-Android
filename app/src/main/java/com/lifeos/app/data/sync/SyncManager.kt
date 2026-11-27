package com.lifeos.app.data.sync

import com.lifeos.app.data.local.dao.NoteDao
import com.lifeos.app.data.local.dao.ProjectDao
import com.lifeos.app.data.local.dao.TaskDao
import com.lifeos.app.data.local.dao.WorkDao
import com.lifeos.app.data.local.entity.SyncStatus
import com.lifeos.app.data.auth.SessionRepository
import com.lifeos.app.data.preferences.PreferencesRepository
import com.lifeos.app.data.remote.supabase.SupabaseDataApi
import com.lifeos.app.data.remote.supabase.toEntity
import com.lifeos.app.data.remote.supabase.toRemote
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

data class SyncSummary(
    val pushed: Int,
    val pulled: Int,
    val conflicts: Int
) {
    val message: String
        get() = buildString {
            append("Sinkronisasi selesai: $pushed dikirim, $pulled diterima")
            if (conflicts > 0) append(", $conflicts konflik")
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
    private val workDao: WorkDao
) {
    private val mutex = Mutex()

    suspend fun sync(): Result<SyncSummary> = mutex.withLock {
        if (!dataApi.configured) {
            return@withLock Result.failure(IllegalStateException("Supabase belum dikonfigurasi"))
        }
        val session = sessionRepository.validSession()
            ?: return@withLock Result.failure(IllegalStateException("Belum masuk ke akun cloud"))

        val prefs = preferencesRepository.preferences.first()
        val sameUser = prefs.syncUserId == session.userId
        val lastSyncAt = if (sameUser) prefs.lastSyncAt else 0L
        val since = if (lastSyncAt > 0L) {
            Instant.ofEpochMilli((lastSyncAt - 2_000L).coerceAtLeast(0L)).toString()
        } else {
            null
        }
        val startedAt = System.currentTimeMillis()
        var conflicts = 0
        var pulled = 0
        var pushed = 0

        try {
            // Pull remote first (work/projects before tasks because of foreign keys).
            val remoteWorks = dataApi.pullWorkItems(session, since).getOrThrow()
            remoteWorks.forEach { remote ->
                val local = workDao.getById(remote.id)
                val entity = remote.toEntity()
                if (local == null || entity.updatedAt > local.updatedAt) {
                    if (local != null && local.syncStatus == SyncStatus.PENDING) conflicts++
                    workDao.upsert(entity)
                    pulled++
                } else if (local.updatedAt > entity.updatedAt && local.syncStatus == SyncStatus.PENDING) {
                    conflicts++
                }
            }

            val remoteProjects = dataApi.pullProjects(session, since).getOrThrow()
            remoteProjects.forEach { remote ->
                val local = projectDao.getById(remote.id)
                val entity = remote.toEntity()
                if (local == null || entity.updatedAt > local.updatedAt) {
                    if (local != null && local.syncStatus == SyncStatus.PENDING) conflicts++
                    projectDao.upsert(entity)
                    pulled++
                } else if (local.updatedAt > entity.updatedAt && local.syncStatus == SyncStatus.PENDING) {
                    conflicts++
                }
            }

            val remoteTasks = dataApi.pullTasks(session, since).getOrThrow()
            remoteTasks.forEach { remote ->
                val local = taskDao.getById(remote.id)
                val entity = remote.toEntity()
                if (local == null || entity.updatedAt > local.updatedAt) {
                    if (local != null && local.syncStatus == SyncStatus.PENDING) conflicts++
                    taskDao.upsert(entity)
                    pulled++
                } else if (local.updatedAt > entity.updatedAt && local.syncStatus == SyncStatus.PENDING) {
                    conflicts++
                }
            }

            val remoteNotes = dataApi.pullNotes(session, since).getOrThrow()
            remoteNotes.forEach { remote ->
                val local = noteDao.getById(remote.id)
                val entity = remote.toEntity()
                if (local == null || entity.updatedAt > local.updatedAt) {
                    if (local != null && local.syncStatus == SyncStatus.PENDING) conflicts++
                    noteDao.upsert(entity)
                    pulled++
                } else if (local.updatedAt > entity.updatedAt && local.syncStatus == SyncStatus.PENDING) {
                    conflicts++
                }
            }

            // Push local pending rows (work/projects before tasks).
            val pendingWorks = workDao.getAll().filter { it.syncStatus == SyncStatus.PENDING }
            if (pendingWorks.isNotEmpty()) {
                dataApi.pushWorkItems(session, pendingWorks.map { it.toRemote(session.userId) }).getOrThrow()
                workDao.upsertAll(pendingWorks.map { it.copy(syncStatus = SyncStatus.SYNCED) })
                pushed += pendingWorks.size
            }

            val pendingProjects = projectDao.getAll().filter { it.syncStatus == SyncStatus.PENDING }
            if (pendingProjects.isNotEmpty()) {
                dataApi.pushProjects(session, pendingProjects.map { it.toRemote(session.userId) }).getOrThrow()
                projectDao.upsertAll(pendingProjects.map { it.copy(syncStatus = SyncStatus.SYNCED) })
                pushed += pendingProjects.size
            }

            val pendingTasks = taskDao.getAll().filter { it.syncStatus == SyncStatus.PENDING }
            if (pendingTasks.isNotEmpty()) {
                dataApi.pushTasks(session, pendingTasks.map { it.toRemote(session.userId) }).getOrThrow()
                taskDao.upsertAll(pendingTasks.map { it.copy(syncStatus = SyncStatus.SYNCED) })
                pushed += pendingTasks.size
            }

            val pendingNotes = noteDao.getAll().filter { it.syncStatus == SyncStatus.PENDING }
            if (pendingNotes.isNotEmpty()) {
                dataApi.pushNotes(session, pendingNotes.map { it.toRemote(session.userId) }).getOrThrow()
                noteDao.upsertAll(pendingNotes.map { it.copy(syncStatus = SyncStatus.SYNCED) })
                pushed += pendingNotes.size
            }

            preferencesRepository.setSyncUserId(session.userId)
            val summary = SyncSummary(pushed = pushed, pulled = pulled, conflicts = conflicts)
            preferencesRepository.recordSyncSuccess(startedAt, conflicts, summary.message)
            Result.success(summary)
        } catch (error: Exception) {
            val message = error.message ?: "Sinkronisasi gagal"
            preferencesRepository.recordSyncError(message)
            Result.failure(error)
        }
    }
}
