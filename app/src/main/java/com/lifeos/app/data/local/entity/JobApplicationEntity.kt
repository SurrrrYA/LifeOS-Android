package com.lifeos.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
@Entity(tableName = "job_applications", indices = [Index("status"), Index("appliedDate")])
data class JobApplicationEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val company: String,
    val position: String,
    val source: String = "",
    val appliedDate: Long,
    val status: ApplicationStatus = ApplicationStatus.APPLIED,
    val jobUrl: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val syncStatus: SyncStatus = SyncStatus.PENDING,
    val deletedAt: Long? = null
)
