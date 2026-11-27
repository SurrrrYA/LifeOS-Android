package com.lifeos.app.core.notification

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.lifeos.app.R
import com.lifeos.app.core.util.formatDate
import com.lifeos.app.core.util.nextBirthday
import com.lifeos.app.core.util.relativeDayLabel
import com.lifeos.app.core.util.today
import com.lifeos.app.core.util.toLocalDate
import com.lifeos.app.data.local.entity.NotificationEntity
import com.lifeos.app.data.local.entity.ReminderType
import com.lifeos.app.data.local.entity.TaskStatus
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.first
import java.time.temporal.ChronoUnit
import java.util.concurrent.TimeUnit

class ReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val entryPoint = EntryPointAccessors.fromApplication(
            applicationContext,
            ReminderEntryPoint::class.java
        )
        val preferences = entryPoint.preferencesRepository().preferences.first()
        if (!preferences.notificationsEnabled) return Result.success()

        val notificationRepository = entryPoint.notificationRepository()
        val existing = runCatching { notificationRepository.observeAll().first().map { it.id }.toSet() }
            .getOrDefault(emptySet())
        val newNotifications = mutableListOf<NotificationEntity>()
        val now = System.currentTimeMillis()

        if (preferences.taskNotifications) {
            val tasks = entryPoint.taskRepository().getAllActive()
            tasks.forEach { task ->
                val due = task.dueDate ?: return@forEach
                val days = ChronoUnit.DAYS.between(today(), due.toLocalDate())
                if (days in 0..3 && task.status != TaskStatus.COMPLETED) {
                    val id = "task-${task.id}-${due / TimeUnit.DAYS.toMillis(1)}"
                    if (id !in existing) {
                        newNotifications += NotificationEntity(
                            id = id,
                            type = ReminderType.TASK,
                            title = "Deadline tugas",
                            message = "\"${task.title}\" ${relativeDayLabel(due).lowercase()}.",
                            relatedRoute = "tasks"
                        )
                    }
                }
            }
        }

        if (preferences.eventNotifications) {
            val events = runCatching { entryPoint.calendarRepository().observeEvents().first() }
                .getOrDefault(emptyList())
                .filter { it.endAt >= now }
            events.forEach { event ->
                val diff = event.startAt - now
                if (diff in 0..TimeUnit.HOURS.toMillis(24)) {
                    val isInterview = event.category.name == "INTERVIEW"
                    val id = "event-${event.id}-${event.startAt}"
                    if (id !in existing) {
                        newNotifications += NotificationEntity(
                            id = id,
                            type = if (isInterview) ReminderType.INTERVIEW else ReminderType.EVENT,
                            title = if (isInterview) "Jadwal interview" else "Agenda terdekat",
                            message = "${event.title} • ${formatDate(event.startAt)}.",
                            relatedRoute = "calendar"
                        )
                    }
                }
            }
        }

        if (preferences.birthdayNotifications) {
            val dates = runCatching { entryPoint.importantDateRepository().observeAll().first() }
                .getOrDefault(emptyList())
            val today = today()
            dates.forEach { item ->
                val next = nextBirthday(item.date, today)
                val days = ChronoUnit.DAYS.between(today, next)
                if (days in 0..7) {
                    val id = "birthday-${item.id}-${next.year}"
                    if (id !in existing) {
                        newNotifications += NotificationEntity(
                            id = id,
                            type = ReminderType.BIRTHDAY,
                            title = "Ulang tahun",
                            message = if (days == 0L) {
                                "Hari ini ulang tahun ${item.name}."
                            } else {
                                "${item.name} berulang tahun $days hari lagi."
                            },
                            relatedRoute = "birthdays"
                        )
                    }
                }
            }
        }

        newNotifications.forEach { notification ->
            runCatching { notificationRepository.save(notification) }
            postSystemNotification(notification)
        }
        return Result.success()
    }

    private fun postSystemNotification(notification: NotificationEntity) {
        if (Build.VERSION.SDK_INT >= 33) {
            val granted = ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }
        val manager = NotificationManagerCompat.from(applicationContext)
        if (!manager.areNotificationsEnabled()) return
        val builder = NotificationCompat.Builder(applicationContext, NotificationChannels.REMINDERS)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(0xFF34D399.toInt())
            .setContentTitle(notification.title)
            .setContentText(notification.message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(notification.message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
        runCatching {
            manager.notify(notification.id.hashCode(), builder.build())
        }
    }
}
