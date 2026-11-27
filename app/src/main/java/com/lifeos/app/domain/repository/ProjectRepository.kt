package com.lifeos.app.domain.repository

import com.lifeos.app.data.local.entity.ProjectEntity
import kotlinx.coroutines.flow.Flow

interface ProjectRepository {
    fun observeAll(): Flow<List<ProjectEntity>>
    suspend fun getById(id: String): ProjectEntity?
    suspend fun save(project: ProjectEntity)
    suspend fun softDelete(id: String)
}
