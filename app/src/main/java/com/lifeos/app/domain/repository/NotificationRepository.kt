package com.lifeos.app.domain.repository

import com.lifeos.app.data.local.entity.NotificationEntity
import kotlinx.coroutines.flow.Flow

interface NotificationRepository {
    fun observeAll(): Flow<List<NotificationEntity>>
    fun observeUnreadCount(): Flow<Int>
    suspend fun save(notification: NotificationEntity)
    suspend fun markRead(id: String)
    suspend fun markAllRead()
    suspend fun clearAll()
}
