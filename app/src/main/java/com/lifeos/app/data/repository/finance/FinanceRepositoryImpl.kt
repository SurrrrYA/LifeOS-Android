package com.lifeos.app.data.repository.finance

import com.lifeos.app.data.local.dao.TransactionDao
import com.lifeos.app.data.local.entity.SyncStatus
import com.lifeos.app.data.local.entity.TransactionEntity
import com.lifeos.app.data.repository.nowMillis
import com.lifeos.app.domain.repository.FinanceRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FinanceRepositoryImpl @Inject constructor(
    private val dao: TransactionDao
) : FinanceRepository {
    override fun observeAll(): Flow<List<TransactionEntity>> = dao.observeAll()
    override suspend fun getById(id: String): TransactionEntity? = dao.getById(id)

    override suspend fun save(transaction: TransactionEntity) {
        dao.upsert(transaction.copy(updatedAt = nowMillis(), syncStatus = SyncStatus.PENDING))
    }

    override suspend fun softDelete(id: String) = dao.softDelete(id)
}
