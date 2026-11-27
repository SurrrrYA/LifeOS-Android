package com.lifeos.app.core.notification

import com.lifeos.app.data.preferences.PreferencesRepository
import com.lifeos.app.domain.repository.CalendarRepository
import com.lifeos.app.domain.repository.ImportantDateRepository
import com.lifeos.app.domain.repository.NotificationRepository
import com.lifeos.app.domain.repository.TaskRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface ReminderEntryPoint {
    fun preferencesRepository(): PreferencesRepository
    fun taskRepository(): TaskRepository
    fun calendarRepository(): CalendarRepository
    fun importantDateRepository(): ImportantDateRepository
    fun notificationRepository(): NotificationRepository
}
