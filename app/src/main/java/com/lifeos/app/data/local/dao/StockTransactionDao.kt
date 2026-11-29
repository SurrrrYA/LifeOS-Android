package com.lifeos.app.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.lifeos.app.data.local.entity.StockTransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StockTransactionDao {
    @Query(
        "SELECT * FROM stock_transactions WHERE holdingId = :holdingId AND deletedAt IS NULL ORDER BY date ASC, createdAt ASC"
    )
    fun observeByHolding(holdingId: String): Flow<List<StockTransactionEntity>>

    @Query(
        "SELECT * FROM stock_transactions WHERE holdingId = :holdingId AND deletedAt IS NULL ORDER BY date ASC, createdAt ASC"
    )
    suspend fun getByHolding(holdingId: String): List<StockTransactionEntity>

    @Query("SELECT * FROM stock_transactions WHERE deletedAt IS NULL ORDER BY date ASC")
    fun observeAllActive(): Flow<List<StockTransactionEntity>>

    @Query("SELECT * FROM stock_transactions WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): StockTransactionEntity?

    @Query("SELECT * FROM stock_transactions")
    suspend fun getAll(): List<StockTransactionEntity>

    @Upsert
    suspend fun upsert(transaction: StockTransactionEntity)

    @Upsert
    suspend fun upsertAll(transactions: List<StockTransactionEntity>)

    @Query("UPDATE stock_transactions SET deletedAt = :now, updatedAt = :now, syncStatus = 'PENDING' WHERE id = :id")
    suspend fun softDelete(id: String, now: Long = System.currentTimeMillis())

    @Query("DELETE FROM stock_transactions")
    suspend fun clearAll()
}
