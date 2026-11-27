package com.lifeos.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
@Entity(tableName = "notifications", indices = [Index("isRead"), Index("createdAt")])
data class NotificationEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val type: ReminderType = ReminderType.GENERAL,
    val title: String,
    val message: String,
    val relatedRoute: String? = null,
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
