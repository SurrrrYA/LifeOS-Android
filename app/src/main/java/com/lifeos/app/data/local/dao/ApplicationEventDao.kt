package com.lifeos.app.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.lifeos.app.data.local.entity.ApplicationEventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ApplicationEventDao {
    @Query(
        "SELECT * FROM application_events WHERE applicationId = :applicationId AND deletedAt IS NULL ORDER BY eventDate ASC"
    )
    fun observeByApplication(applicationId: String): Flow<List<ApplicationEventEntity>>

    @Query("SELECT * FROM application_events WHERE applicationId = :applicationId AND deletedAt IS NULL")
    suspend fun getByApplication(applicationId: String): List<ApplicationEventEntity>

    @Query("SELECT * FROM application_events WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ApplicationEventEntity?

    @Query("SELECT * FROM application_events")
    suspend fun getAll(): List<ApplicationEventEntity>

    @Upsert
    suspend fun upsert(event: ApplicationEventEntity)

    @Upsert
    suspend fun upsertAll(events: List<ApplicationEventEntity>)

    @Query("UPDATE application_events SET deletedAt = :now, updatedAt = :now, syncStatus = 'PENDING' WHERE id = :id")
    suspend fun softDelete(id: String, now: Long = System.currentTimeMillis())

    @Query("DELETE FROM application_events")
    suspend fun clearAll()
}
