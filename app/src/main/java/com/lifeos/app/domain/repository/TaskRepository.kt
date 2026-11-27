package com.lifeos.app.domain.repository

import com.lifeos.app.data.local.entity.TaskEntity
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun observeAll(): Flow<List<TaskEntity>>
    suspend fun getAllActive(): List<TaskEntity>
    suspend fun getById(id: String): TaskEntity?
    suspend fun save(task: TaskEntity)
    suspend fun softDelete(id: String)
}
