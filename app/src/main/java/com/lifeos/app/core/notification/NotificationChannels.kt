package com.lifeos.app.core.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context

object NotificationChannels {
    const val REMINDERS = "lifeos_reminders"

    fun ensure(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(
            REMINDERS,
            "Pengingat LifeOS",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Deadline tugas, agenda, interview, dan ulang tahun"
        }
        manager.createNotificationChannel(channel)
    }
}
