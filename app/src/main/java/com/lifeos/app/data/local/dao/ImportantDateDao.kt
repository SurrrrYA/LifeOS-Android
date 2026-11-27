package com.lifeos.app.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.lifeos.app.data.local.entity.ImportantDateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ImportantDateDao {
    @Query("SELECT * FROM important_dates WHERE deletedAt IS NULL ORDER BY monthDay ASC")
    fun observeAll(): Flow<List<ImportantDateEntity>>

    @Query("SELECT * FROM important_dates WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ImportantDateEntity?

    @Query("SELECT * FROM important_dates")
    suspend fun getAll(): List<ImportantDateEntity>

    @Upsert
    suspend fun upsert(date: ImportantDateEntity)

    @Upsert
    suspend fun upsertAll(dates: List<ImportantDateEntity>)

    @Query("UPDATE important_dates SET deletedAt = :now, updatedAt = :now, syncStatus = 'PENDING' WHERE id = :id")
    suspend fun softDelete(id: String, now: Long = System.currentTimeMillis())

    @Query("DELETE FROM important_dates")
    suspend fun clearAll()
}
