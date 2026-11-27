package com.lifeos.app.domain.repository

import com.lifeos.app.data.local.entity.LearningTrackEntity
import kotlinx.coroutines.flow.Flow

interface LearningRepository {
    fun observeAll(): Flow<List<LearningTrackEntity>>
    suspend fun getById(id: String): LearningTrackEntity?
    suspend fun save(track: LearningTrackEntity)
    suspend fun softDelete(id: String)
}
