package com.lifeos.app.data.repository.notification

import com.lifeos.app.data.local.dao.NotificationDao
import com.lifeos.app.data.local.entity.NotificationEntity
import com.lifeos.app.domain.repository.NotificationRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationRepositoryImpl @Inject constructor(
    private val dao: NotificationDao
) : NotificationRepository {
    override fun observeAll(): Flow<List<NotificationEntity>> = dao.observeAll()
    override fun observeUnreadCount(): Flow<Int> = dao.observeUnreadCount()
    override suspend fun save(notification: NotificationEntity) = dao.upsert(notification)
    override suspend fun markRead(id: String) = dao.markRead(id)
    override suspend fun markAllRead() = dao.markAllRead()
    override suspend fun clearAll() = dao.clearAll()
}
