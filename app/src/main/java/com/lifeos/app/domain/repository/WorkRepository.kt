package com.lifeos.app.domain.repository

import com.lifeos.app.data.local.entity.MilestoneEntity
import com.lifeos.app.data.local.entity.WorkItemEntity
import kotlinx.coroutines.flow.Flow

interface WorkRepository {
    fun observeAll(): Flow<List<WorkItemEntity>>
    suspend fun getById(id: String): WorkItemEntity?
    suspend fun save(item: WorkItemEntity)
    suspend fun softDelete(id: String)

    fun observeMilestones(workItemId: String): Flow<List<MilestoneEntity>>
    fun observeAllMilestones(): Flow<List<MilestoneEntity>>
    suspend fun getMilestones(workItemId: String): List<MilestoneEntity>
    suspend fun getMilestone(id: String): MilestoneEntity?
    suspend fun saveMilestone(milestone: MilestoneEntity)
    suspend fun softDeleteMilestone(id: String)
}
