package com.lifeos.app.domain.repository

import com.lifeos.app.data.local.entity.CalendarEventEntity
import com.lifeos.app.data.local.entity.HolidayEntity
import kotlinx.coroutines.flow.Flow

interface CalendarRepository {
    fun observeEvents(): Flow<List<CalendarEventEntity>>
    suspend fun getEvent(id: String): CalendarEventEntity?
    suspend fun saveEvent(event: CalendarEventEntity)
    suspend fun softDeleteEvent(id: String)

    fun observeHolidays(): Flow<List<HolidayEntity>>
    suspend fun getHolidays(): List<HolidayEntity>
    fun observeHolidaysBetween(from: Long, to: Long): Flow<List<HolidayEntity>>
}
