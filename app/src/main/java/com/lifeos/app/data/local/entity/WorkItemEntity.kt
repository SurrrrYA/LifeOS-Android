package com.lifeos.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
@Entity(tableName = "work_items", indices = [Index("status")])
data class WorkItemEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val type: WorkType = WorkType.OTHER,
    val organization: String = "",
    val description: String = "",
    val status: WorkStatus = WorkStatus.PLANNED,
    val startDate: Long? = null,
    val endDate: Long? = null,
    val targetOutcome: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val syncStatus: SyncStatus = SyncStatus.PENDING,
    val deletedAt: Long? = null
)
