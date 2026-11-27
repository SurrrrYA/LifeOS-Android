package com.lifeos.app.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.lifeos.app.data.local.entity.MilestoneEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MilestoneDao {
    @Query(
        """
        SELECT * FROM work_milestones WHERE workItemId = :workItemId AND deletedAt IS NULL
        ORDER BY isCompleted ASC, dueDate IS NULL, dueDate ASC, createdAt ASC
        """
    )
    fun observeByWorkItem(workItemId: String): Flow<List<MilestoneEntity>>

    @Query("SELECT * FROM work_milestones WHERE workItemId = :workItemId AND deletedAt IS NULL")
    suspend fun getByWorkItem(workItemId: String): List<MilestoneEntity>

    @Query("SELECT * FROM work_milestones WHERE deletedAt IS NULL")
    fun observeAll(): Flow<List<MilestoneEntity>>

    @Query("SELECT * FROM work_milestones WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): MilestoneEntity?

    @Query("SELECT * FROM work_milestones")
    suspend fun getAll(): List<MilestoneEntity>

    @Upsert
    suspend fun upsert(milestone: MilestoneEntity)

    @Upsert
    suspend fun upsertAll(milestones: List<MilestoneEntity>)

    @Query("UPDATE work_milestones SET deletedAt = :now, updatedAt = :now, syncStatus = 'PENDING' WHERE id = :id")
    suspend fun softDelete(id: String, now: Long = System.currentTimeMillis())

    @Query("DELETE FROM work_milestones")
    suspend fun clearAll()
}
