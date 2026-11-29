package com.lifeos.app.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.lifeos.app.data.local.entity.StockHoldingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StockHoldingDao {
    @Query("SELECT * FROM stock_holdings WHERE deletedAt IS NULL ORDER BY ticker ASC")
    fun observeAll(): Flow<List<StockHoldingEntity>>

    @Query("SELECT * FROM stock_holdings WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): StockHoldingEntity?

    @Query("SELECT * FROM stock_holdings WHERE ticker = :ticker LIMIT 1")
    suspend fun getByTicker(ticker: String): StockHoldingEntity?

    @Query("SELECT * FROM stock_holdings")
    suspend fun getAll(): List<StockHoldingEntity>

    @Upsert
    suspend fun upsert(holding: StockHoldingEntity)

    @Upsert
    suspend fun upsertAll(holdings: List<StockHoldingEntity>)

    @Query("UPDATE stock_holdings SET deletedAt = :now, updatedAt = :now, syncStatus = 'PENDING' WHERE id = :id")
    suspend fun softDelete(id: String, now: Long = System.currentTimeMillis())

    @Query("DELETE FROM stock_holdings")
    suspend fun clearAll()
}
