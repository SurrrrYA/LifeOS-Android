package com.lifeos.app.core.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.lifeos.app.core.util.formatTime
import com.lifeos.app.data.local.entity.NotificationEntity
import com.lifeos.app.data.local.entity.ReminderType
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.first

class EventSoonWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val eventId = inputData.getString(EventSoonScheduler.KEY_EVENT_ID)
            ?: return Result.success()
        val entryPoint = EntryPointAccessors.fromApplication(
            applicationContext,
            ReminderEntryPoint::class.java
        )
        val preferences = entryPoint.preferencesRepository().preferences.first()
        if (!preferences.notificationsEnabled || !preferences.eventNotifications) {
            return Result.success()
        }

        val event = entryPoint.calendarRepository().getEvent(eventId)
            ?: return Result.success()
        if (event.startAt <= System.currentTimeMillis()) return Result.success()

        val notificationRepository = entryPoint.notificationRepository()
        val existing = runCatching {
            notificationRepository.observeAll().first().map { it.id }.toSet()
        }.getOrDefault(emptySet())
        val id = "event-${event.id}-${event.startAt}-1h"
        if (id in existing) return Result.success()

        val isInterview = event.category.name == "INTERVIEW"
        val notification = NotificationEntity(
            id = id,
            type = if (isInterview) ReminderType.INTERVIEW else ReminderType.EVENT,
            title = if (isInterview) "Interview 1 jam lagi" else "Agenda 1 jam lagi",
            message = "${event.title} • ${formatTime(event.startAt)}.",
            relatedRoute = "calendar"
        )
        runCatching { notificationRepository.save(notification) }
        NotificationPresenter.notify(applicationContext, notification)
        return Result.success()
    }
}
