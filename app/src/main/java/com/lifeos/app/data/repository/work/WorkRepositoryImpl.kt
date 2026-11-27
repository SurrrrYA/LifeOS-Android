package com.lifeos.app.data.repository.work

import com.lifeos.app.data.local.dao.MilestoneDao
import com.lifeos.app.data.local.dao.WorkDao
import com.lifeos.app.data.local.entity.MilestoneEntity
import com.lifeos.app.data.local.entity.SyncStatus
import com.lifeos.app.data.local.entity.WorkItemEntity
import com.lifeos.app.data.repository.nowMillis
import com.lifeos.app.domain.repository.WorkRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WorkRepositoryImpl @Inject constructor(
    private val workDao: WorkDao,
    private val milestoneDao: MilestoneDao
) : WorkRepository {
    override fun observeAll(): Flow<List<WorkItemEntity>> = workDao.observeAll()
    override suspend fun getById(id: String): WorkItemEntity? = workDao.getById(id)

    override suspend fun save(item: WorkItemEntity) {
        workDao.upsert(item.copy(updatedAt = nowMillis(), syncStatus = SyncStatus.PENDING))
    }

    override suspend fun softDelete(id: String) = workDao.softDelete(id)

    override fun observeMilestones(workItemId: String): Flow<List<MilestoneEntity>> =
        milestoneDao.observeByWorkItem(workItemId)

    override fun observeAllMilestones(): Flow<List<MilestoneEntity>> = milestoneDao.observeAll()
    override suspend fun getMilestones(workItemId: String): List<MilestoneEntity> =
        milestoneDao.getByWorkItem(workItemId)

    override suspend fun getMilestone(id: String): MilestoneEntity? = milestoneDao.getById(id)

    override suspend fun saveMilestone(milestone: MilestoneEntity) {
        milestoneDao.upsert(milestone.copy(updatedAt = nowMillis(), syncStatus = SyncStatus.PENDING))
    }

    override suspend fun softDeleteMilestone(id: String) = milestoneDao.softDelete(id)
}
