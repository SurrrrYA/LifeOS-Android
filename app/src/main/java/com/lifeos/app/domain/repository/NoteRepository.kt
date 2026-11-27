package com.lifeos.app.domain.repository

import com.lifeos.app.data.local.entity.NoteEntity
import kotlinx.coroutines.flow.Flow

interface NoteRepository {
    fun observeAll(): Flow<List<NoteEntity>>
    suspend fun getById(id: String): NoteEntity?
    suspend fun save(note: NoteEntity)
    suspend fun softDelete(id: String)
}
