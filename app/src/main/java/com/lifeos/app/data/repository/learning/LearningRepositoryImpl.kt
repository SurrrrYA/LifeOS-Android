package com.lifeos.app.data.repository.learning

import com.lifeos.app.data.local.dao.LearningTrackDao
import com.lifeos.app.data.local.entity.LearningTrackEntity
import com.lifeos.app.data.local.entity.SyncStatus
import com.lifeos.app.data.repository.nowMillis
import com.lifeos.app.domain.repository.LearningRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LearningRepositoryImpl @Inject constructor(
    private val dao: LearningTrackDao
) : LearningRepository {
    override fun observeAll(): Flow<List<LearningTrackEntity>> = dao.observeAll()
    override suspend fun getById(id: String): LearningTrackEntity? = dao.getById(id)

    override suspend fun save(track: LearningTrackEntity) {
        dao.upsert(track.copy(updatedAt = nowMillis(), syncStatus = SyncStatus.PENDING))
    }

    override suspend fun softDelete(id: String) = dao.softDelete(id)
}
