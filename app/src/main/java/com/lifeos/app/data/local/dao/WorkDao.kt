package com.lifeos.app.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.lifeos.app.data.local.entity.WorkItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkDao {
    @Query(
        """
        SELECT * FROM work_items WHERE deletedAt IS NULL
        ORDER BY CASE status WHEN 'ACTIVE' THEN 0 WHEN 'PLANNED' THEN 1 ELSE 2 END, createdAt DESC
        """
    )
    fun observeAll(): Flow<List<WorkItemEntity>>

    @Query("SELECT * FROM work_items WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): WorkItemEntity?

    @Query("SELECT * FROM work_items")
    suspend fun getAll(): List<WorkItemEntity>

    @Upsert
    suspend fun upsert(item: WorkItemEntity)

    @Upsert
    suspend fun upsertAll(items: List<WorkItemEntity>)

    @Query("UPDATE work_items SET deletedAt = :now, updatedAt = :now, syncStatus = 'PENDING' WHERE id = :id")
    suspend fun softDelete(id: String, now: Long = System.currentTimeMillis())

    @Query("DELETE FROM work_items")
    suspend fun clearAll()
}
