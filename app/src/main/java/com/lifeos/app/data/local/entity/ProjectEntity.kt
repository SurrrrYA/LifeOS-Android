package com.lifeos.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
@Entity(tableName = "projects", indices = [Index("status"), Index("category")])
data class ProjectEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String = "",
    val category: String = "Umum",
    val status: ProjectStatus = ProjectStatus.PLANNED,
    val priority: Priority = Priority.MEDIUM,
    val startDate: Long? = null,
    val targetDate: Long? = null,
    val githubUrl: String = "",
    val demoUrl: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val syncStatus: SyncStatus = SyncStatus.PENDING,
    val deletedAt: Long? = null
)
