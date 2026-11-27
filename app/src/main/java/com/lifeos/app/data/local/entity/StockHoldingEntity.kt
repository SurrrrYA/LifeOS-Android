package com.lifeos.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
@Entity(tableName = "stock_holdings", indices = [Index(value = ["ticker"], unique = true)])
data class StockHoldingEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val ticker: String,
    val companyName: String = "",
    val takeProfit: Double? = null,
    val cutLoss: Double? = null,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val syncStatus: SyncStatus = SyncStatus.PENDING,
    val deletedAt: Long? = null
)
