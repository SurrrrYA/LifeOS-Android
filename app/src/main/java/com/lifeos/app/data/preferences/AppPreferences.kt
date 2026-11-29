package com.lifeos.app.data.preferences

data class AppPreferences(
    val userName: String = "Pengguna LifeOS",
    val userEmail: String = "",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val notificationsEnabled: Boolean = true,
    val taskNotifications: Boolean = true,
    val eventNotifications: Boolean = true,
    val birthdayNotifications: Boolean = true,
    val weatherCity: String = "Purwokerto",
    val weatherLatitude: Double = -7.4249,
    val weatherLongitude: Double = 109.2396,
    val lastSyncAt: Long = 0L,
    val syncConflictCount: Int = 0,
    val lastSyncMessage: String = "",
    val syncUserId: String = "",
    val syncVersion: Int = 0
)
