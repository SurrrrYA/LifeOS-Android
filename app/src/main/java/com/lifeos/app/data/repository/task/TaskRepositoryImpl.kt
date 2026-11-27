package com.lifeos.app.data.repository.task

import com.lifeos.app.data.local.dao.TaskDao
import com.lifeos.app.data.local.entity.SyncStatus
import com.lifeos.app.data.local.entity.TaskEntity
import com.lifeos.app.data.repository.nowMillis
import com.lifeos.app.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskRepositoryImpl @Inject constructor(
    private val dao: TaskDao
) : TaskRepository {
    override fun observeAll(): Flow<List<TaskEntity>> = dao.observeAll()
    override suspend fun getAllActive(): List<TaskEntity> = dao.getAllActive()
    override suspend fun getById(id: String): TaskEntity? = dao.getById(id)

    override suspend fun save(task: TaskEntity) {
        dao.upsert(task.copy(updatedAt = nowMillis(), syncStatus = SyncStatus.PENDING))
    }

    override suspend fun softDelete(id: String) = dao.softDelete(id)
}
