package com.lifeos.app.core.notification

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build

object NotificationChannels {
    const val REMINDERS = "lifeos_reminders_v2"
    private const val LEGACY_REMINDERS = "lifeos_reminders"

    fun ensure(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return

        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val channel = NotificationChannel(
            REMINDERS,
            "Pengingat LifeOS",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Deadline tugas, agenda, interview, dan ulang tahun"
            setSound(soundUri, audioAttributes)
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 250, 200, 250)
            enableLights(true)
            lightColor = 0xFF34D399.toInt()
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            setShowBadge(true)
        }
        manager.createNotificationChannel(channel)

        // The old channel may have been changed to silent by the user. Removing it
        // avoids duplicate channels in Android settings after the upgrade.
        manager.deleteNotificationChannel(LEGACY_REMINDERS)
    }
}
