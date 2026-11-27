package com.lifeos.app.domain.repository

import com.lifeos.app.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

interface FinanceRepository {
    fun observeAll(): Flow<List<TransactionEntity>>
    suspend fun getById(id: String): TransactionEntity?
    suspend fun save(transaction: TransactionEntity)
    suspend fun softDelete(id: String)
}
