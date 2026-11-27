package com.lifeos.app.data.repository.calendar

import com.lifeos.app.data.local.dao.CalendarEventDao
import com.lifeos.app.data.local.dao.HolidayDao
import com.lifeos.app.data.local.entity.CalendarEventEntity
import com.lifeos.app.data.local.entity.HolidayEntity
import com.lifeos.app.data.local.entity.SyncStatus
import com.lifeos.app.data.repository.nowMillis
import com.lifeos.app.domain.repository.CalendarRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CalendarRepositoryImpl @Inject constructor(
    private val eventDao: CalendarEventDao,
    private val holidayDao: HolidayDao
) : CalendarRepository {
    override fun observeEvents(): Flow<List<CalendarEventEntity>> = eventDao.observeAll()
    override suspend fun getEvent(id: String): CalendarEventEntity? = eventDao.getById(id)

    override suspend fun saveEvent(event: CalendarEventEntity) {
        eventDao.upsert(event.copy(updatedAt = nowMillis(), syncStatus = SyncStatus.PENDING))
    }

    override suspend fun softDeleteEvent(id: String) = eventDao.softDelete(id)
    override fun observeHolidays(): Flow<List<HolidayEntity>> = holidayDao.observeAll()
    override suspend fun getHolidays(): List<HolidayEntity> = holidayDao.getAll()

    override fun observeHolidaysBetween(from: Long, to: Long): Flow<List<HolidayEntity>> =
        holidayDao.observeBetween(from, to)
}
