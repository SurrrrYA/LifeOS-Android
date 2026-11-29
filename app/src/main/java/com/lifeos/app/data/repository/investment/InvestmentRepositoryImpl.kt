package com.lifeos.app.data.repository.investment

import com.lifeos.app.data.local.dao.StockHoldingDao
import com.lifeos.app.data.local.dao.StockTransactionDao
import com.lifeos.app.data.local.entity.StockHoldingEntity
import com.lifeos.app.data.local.entity.StockTransactionEntity
import com.lifeos.app.data.local.entity.SyncStatus
import com.lifeos.app.data.repository.nowMillis
import com.lifeos.app.domain.repository.InvestmentRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InvestmentRepositoryImpl @Inject constructor(
    private val holdingDao: StockHoldingDao,
    private val transactionDao: StockTransactionDao
) : InvestmentRepository {
    override fun observeHoldings(): Flow<List<StockHoldingEntity>> = holdingDao.observeAll()
    override suspend fun getHolding(id: String): StockHoldingEntity? = holdingDao.getById(id)
    override suspend fun getHoldingByTicker(ticker: String): StockHoldingEntity? =
        holdingDao.getByTicker(ticker.trim().uppercase())

    override suspend fun saveHolding(holding: StockHoldingEntity) {
        holdingDao.upsert(holding.copy(updatedAt = nowMillis(), syncStatus = SyncStatus.PENDING))
    }

    override suspend fun softDeleteHolding(id: String) {
        holdingDao.softDelete(id)
        transactionDao.getByHolding(id).forEach { transactionDao.softDelete(it.id) }
    }

    override fun observeTransactions(holdingId: String): Flow<List<StockTransactionEntity>> =
        transactionDao.observeByHolding(holdingId)

    override fun observeAllTransactions(): Flow<List<StockTransactionEntity>> =
        transactionDao.observeAllActive()

    override suspend fun getTransactions(holdingId: String): List<StockTransactionEntity> =
        transactionDao.getByHolding(holdingId)

    override suspend fun saveTransaction(transaction: StockTransactionEntity) {
        transactionDao.upsert(transaction.copy(updatedAt = nowMillis(), syncStatus = SyncStatus.PENDING))
    }

    override suspend fun softDeleteTransaction(id: String) = transactionDao.softDelete(id)
}
