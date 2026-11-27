package com.lifeos.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
@Entity(tableName = "stock_transactions", indices = [Index("holdingId"), Index("date")])
data class StockTransactionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val holdingId: String,
    val type: StockTransactionType = StockTransactionType.BUY,
    val date: Long,
    val lots: Int,
    val pricePerShare: Double,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val syncStatus: SyncStatus = SyncStatus.PENDING,
    val deletedAt: Long? = null
)
