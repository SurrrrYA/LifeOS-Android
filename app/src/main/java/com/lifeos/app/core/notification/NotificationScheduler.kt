package com.lifeos.app.core.notification

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.lifeos.app.core.util.WIB
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

object NotificationScheduler {
    private const val PERIODIC_WORK = "lifeos_reminder_periodic"
    private const val ONE_TIME_WORK = "lifeos_reminder_now"

    fun schedule(context: Context) {
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(delayUntilNextReminder(), TimeUnit.MILLISECONDS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiresBatteryNotLow(false)
                    .build()
            )
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            PERIODIC_WORK,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun runNow(context: Context) {
        val request = OneTimeWorkRequestBuilder<ReminderWorker>().build()
        WorkManager.getInstance(context).enqueue(request)
    }

    private fun delayUntilNextReminder(): Long {
        val now = LocalDateTime.now(WIB)
        var target = now.toLocalDate().atTime(LocalTime.of(8, 0))
        if (now >= target) target = target.plusDays(1)
        return Duration.between(now, target).toMillis().coerceAtLeast(0)
    }
}
