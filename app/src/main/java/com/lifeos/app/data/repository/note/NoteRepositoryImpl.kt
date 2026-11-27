package com.lifeos.app.data.repository.note

import com.lifeos.app.data.local.dao.NoteDao
import com.lifeos.app.data.local.entity.NoteEntity
import com.lifeos.app.data.local.entity.SyncStatus
import com.lifeos.app.data.repository.nowMillis
import com.lifeos.app.domain.repository.NoteRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NoteRepositoryImpl @Inject constructor(
    private val dao: NoteDao
) : NoteRepository {
    override fun observeAll(): Flow<List<NoteEntity>> = dao.observeAll()
    override suspend fun getById(id: String): NoteEntity? = dao.getById(id)

    override suspend fun save(note: NoteEntity) {
        dao.upsert(note.copy(updatedAt = nowMillis(), syncStatus = SyncStatus.PENDING))
    }

    override suspend fun softDelete(id: String) = dao.softDelete(id)
}
