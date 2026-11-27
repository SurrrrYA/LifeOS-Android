package com.lifeos.app.domain.repository

import com.lifeos.app.data.local.entity.ApplicationEventEntity
import com.lifeos.app.data.local.entity.ApplicationStatus
import com.lifeos.app.data.local.entity.JobApplicationEntity
import kotlinx.coroutines.flow.Flow

interface CareerRepository {
    fun observeApplications(): Flow<List<JobApplicationEntity>>
    suspend fun getApplication(id: String): JobApplicationEntity?
    suspend fun saveApplication(application: JobApplicationEntity)
    suspend fun softDeleteApplication(id: String)

    fun observeTimeline(applicationId: String): Flow<List<ApplicationEventEntity>>
    suspend fun addTimelineEvent(
        application: JobApplicationEntity,
        status: ApplicationStatus,
        note: String,
        date: Long
    )
}
