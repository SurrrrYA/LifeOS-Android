package com.lifeos.app.data.repository.project

import com.lifeos.app.data.local.dao.ProjectDao
import com.lifeos.app.data.local.entity.ProjectEntity
import com.lifeos.app.data.local.entity.SyncStatus
import com.lifeos.app.data.repository.nowMillis
import com.lifeos.app.domain.repository.ProjectRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProjectRepositoryImpl @Inject constructor(
    private val dao: ProjectDao
) : ProjectRepository {
    override fun observeAll(): Flow<List<ProjectEntity>> = dao.observeAll()
    override suspend fun getById(id: String): ProjectEntity? = dao.getById(id)

    override suspend fun save(project: ProjectEntity) {
        dao.upsert(project.copy(updatedAt = nowMillis(), syncStatus = SyncStatus.PENDING))
    }

    override suspend fun softDelete(id: String) = dao.softDelete(id)
}
