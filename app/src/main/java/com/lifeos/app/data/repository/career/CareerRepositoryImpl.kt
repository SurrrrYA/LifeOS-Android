package com.lifeos.app.data.repository.career

import com.lifeos.app.data.local.dao.ApplicationEventDao
import com.lifeos.app.data.local.dao.JobApplicationDao
import com.lifeos.app.data.local.entity.ApplicationEventEntity
import com.lifeos.app.data.local.entity.ApplicationStatus
import com.lifeos.app.data.local.entity.JobApplicationEntity
import com.lifeos.app.data.local.entity.SyncStatus
import com.lifeos.app.data.repository.nowMillis
import com.lifeos.app.domain.repository.CareerRepository
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CareerRepositoryImpl @Inject constructor(
    private val applicationDao: JobApplicationDao,
    private val eventDao: ApplicationEventDao
) : CareerRepository {
    override fun observeApplications(): Flow<List<JobApplicationEntity>> = applicationDao.observeAll()
    override suspend fun getApplication(id: String): JobApplicationEntity? = applicationDao.getById(id)

    override suspend fun saveApplication(application: JobApplicationEntity) {
        applicationDao.upsert(application.copy(updatedAt = nowMillis(), syncStatus = SyncStatus.PENDING))
    }

    override suspend fun softDeleteApplication(id: String) = applicationDao.softDelete(id)

    override fun observeTimeline(applicationId: String): Flow<List<ApplicationEventEntity>> =
        eventDao.observeByApplication(applicationId)

    override suspend fun addTimelineEvent(
        application: JobApplicationEntity,
        status: ApplicationStatus,
        note: String,
        date: Long
    ) {
        eventDao.upsert(
            ApplicationEventEntity(
                id = UUID.randomUUID().toString(),
                applicationId = application.id,
                status = status,
                note = note,
                eventDate = date
            )
        )
        applicationDao.upsert(
            application.copy(status = status, updatedAt = nowMillis(), syncStatus = SyncStatus.PENDING)
        )
    }
}
