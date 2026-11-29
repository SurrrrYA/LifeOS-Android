package com.lifeos.app.domain.repository

import com.lifeos.app.data.local.entity.StockHoldingEntity
import com.lifeos.app.data.local.entity.StockTransactionEntity
import kotlinx.coroutines.flow.Flow

interface InvestmentRepository {
    fun observeHoldings(): Flow<List<StockHoldingEntity>>
    suspend fun getHolding(id: String): StockHoldingEntity?
    suspend fun getHoldingByTicker(ticker: String): StockHoldingEntity?
    suspend fun saveHolding(holding: StockHoldingEntity)
    suspend fun softDeleteHolding(id: String)

    fun observeTransactions(holdingId: String): Flow<List<StockTransactionEntity>>
    fun observeAllTransactions(): Flow<List<StockTransactionEntity>>
    suspend fun getTransactions(holdingId: String): List<StockTransactionEntity>
    suspend fun saveTransaction(transaction: StockTransactionEntity)
    suspend fun softDeleteTransaction(id: String)
}
