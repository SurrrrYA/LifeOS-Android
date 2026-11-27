package com.lifeos.app.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.lifeos.app.data.local.entity.JobApplicationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface JobApplicationDao {
    @Query("SELECT * FROM job_applications WHERE deletedAt IS NULL ORDER BY appliedDate DESC")
    fun observeAll(): Flow<List<JobApplicationEntity>>

    @Query("SELECT * FROM job_applications WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): JobApplicationEntity?

    @Query("SELECT * FROM job_applications")
    suspend fun getAll(): List<JobApplicationEntity>

    @Upsert
    suspend fun upsert(application: JobApplicationEntity)

    @Upsert
    suspend fun upsertAll(applications: List<JobApplicationEntity>)

    @Query("UPDATE job_applications SET deletedAt = :now, updatedAt = :now, syncStatus = 'PENDING' WHERE id = :id")
    suspend fun softDelete(id: String, now: Long = System.currentTimeMillis())

    @Query("DELETE FROM job_applications")
    suspend fun clearAll()
}
