package com.lifeos.app.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.lifeos.app.data.local.entity.LearningTrackEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LearningTrackDao {
    @Query("SELECT * FROM learning_tracks WHERE deletedAt IS NULL ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<LearningTrackEntity>>

    @Query("SELECT * FROM learning_tracks WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): LearningTrackEntity?

    @Query("SELECT * FROM learning_tracks")
    suspend fun getAll(): List<LearningTrackEntity>

    @Upsert
    suspend fun upsert(track: LearningTrackEntity)

    @Upsert
    suspend fun upsertAll(tracks: List<LearningTrackEntity>)

    @Query("UPDATE learning_tracks SET deletedAt = :now, updatedAt = :now, syncStatus = 'PENDING' WHERE id = :id")
    suspend fun softDelete(id: String, now: Long = System.currentTimeMillis())

    @Query("DELETE FROM learning_tracks")
    suspend fun clearAll()
}
