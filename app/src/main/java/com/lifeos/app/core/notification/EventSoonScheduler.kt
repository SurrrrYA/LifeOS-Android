package com.lifeos.app.core.notification

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit

object EventSoonScheduler {
    internal const val KEY_EVENT_ID = "eventId"
    private const val WORK_PREFIX = "lifeos_event_soon_"
    private const val LEAD_TIME_MS = 60 * 60 * 1000L

    fun schedule(context: Context, eventId: String, startAt: Long) {
        val delay = startAt - System.currentTimeMillis() - LEAD_TIME_MS
        if (delay <= 0L) return

        val request = OneTimeWorkRequestBuilder<EventSoonWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(KEY_EVENT_ID to eventId))
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            WORK_PREFIX + eventId,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun cancel(context: Context, eventId: String) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_PREFIX + eventId)
    }
}
