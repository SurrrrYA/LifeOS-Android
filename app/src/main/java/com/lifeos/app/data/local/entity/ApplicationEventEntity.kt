package com.lifeos.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
@Entity(tableName = "application_events", indices = [Index("applicationId"), Index("eventDate")])
data class ApplicationEventEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val applicationId: String,
    val status: ApplicationStatus,
    val note: String = "",
    val eventDate: Long,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val syncStatus: SyncStatus = SyncStatus.PENDING,
    val deletedAt: Long? = null
)
