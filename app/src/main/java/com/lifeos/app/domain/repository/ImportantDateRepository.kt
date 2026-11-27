package com.lifeos.app.domain.repository

import com.lifeos.app.data.local.entity.ImportantDateEntity
import kotlinx.coroutines.flow.Flow

interface ImportantDateRepository {
    fun observeAll(): Flow<List<ImportantDateEntity>>
    suspend fun getById(id: String): ImportantDateEntity?
    suspend fun save(date: ImportantDateEntity)
    suspend fun softDelete(id: String)
}
