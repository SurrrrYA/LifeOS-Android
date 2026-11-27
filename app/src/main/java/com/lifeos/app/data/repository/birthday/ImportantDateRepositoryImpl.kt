package com.lifeos.app.data.repository.birthday

import com.lifeos.app.data.local.dao.ImportantDateDao
import com.lifeos.app.data.local.entity.ImportantDateEntity
import com.lifeos.app.data.local.entity.SyncStatus
import com.lifeos.app.data.repository.nowMillis
import com.lifeos.app.domain.repository.ImportantDateRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ImportantDateRepositoryImpl @Inject constructor(
    private val dao: ImportantDateDao
) : ImportantDateRepository {
    override fun observeAll(): Flow<List<ImportantDateEntity>> = dao.observeAll()
    override suspend fun getById(id: String): ImportantDateEntity? = dao.getById(id)

    override suspend fun save(date: ImportantDateEntity) {
        dao.upsert(date.copy(updatedAt = nowMillis(), syncStatus = SyncStatus.PENDING))
    }

    override suspend fun softDelete(id: String) = dao.softDelete(id)
}
