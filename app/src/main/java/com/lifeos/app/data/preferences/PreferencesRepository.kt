package com.lifeos.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.lifeOSDataStore: DataStore<Preferences> by preferencesDataStore(name = "lifeos_preferences")

private object Keys {
    val userName = stringPreferencesKey("user_name")
    val userEmail = stringPreferencesKey("user_email")
    val themeMode = stringPreferencesKey("theme_mode")
    val notificationsEnabled = booleanPreferencesKey("notifications_enabled")
    val taskNotifications = booleanPreferencesKey("task_notifications")
    val eventNotifications = booleanPreferencesKey("event_notifications")
    val birthdayNotifications = booleanPreferencesKey("birthday_notifications")
    val weatherCity = stringPreferencesKey("weather_city")
    val weatherLatitude = doublePreferencesKey("weather_latitude")
    val weatherLongitude = doublePreferencesKey("weather_longitude")
}

@Singleton
class PreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    val preferences: Flow<AppPreferences> = context.lifeOSDataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { prefs ->
            AppPreferences(
                userName = prefs[Keys.userName] ?: "Pengguna LifeOS",
                userEmail = prefs[Keys.userEmail] ?: "",
                themeMode = runCatching {
                    ThemeMode.valueOf(prefs[Keys.themeMode] ?: ThemeMode.SYSTEM.name)
                }.getOrDefault(ThemeMode.SYSTEM),
                notificationsEnabled = prefs[Keys.notificationsEnabled] ?: true,
                taskNotifications = prefs[Keys.taskNotifications] ?: true,
                eventNotifications = prefs[Keys.eventNotifications] ?: true,
                birthdayNotifications = prefs[Keys.birthdayNotifications] ?: true,
                weatherCity = prefs[Keys.weatherCity] ?: "Purwokerto",
                weatherLatitude = prefs[Keys.weatherLatitude] ?: -7.4249,
                weatherLongitude = prefs[Keys.weatherLongitude] ?: 109.2396
            )
        }

    suspend fun updateProfile(name: String, email: String) {
        context.lifeOSDataStore.edit {
            it[Keys.userName] = name.trim().ifBlank { "Pengguna LifeOS" }
            it[Keys.userEmail] = email.trim()
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.lifeOSDataStore.edit { it[Keys.themeMode] = mode.name }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.lifeOSDataStore.edit { it[Keys.notificationsEnabled] = enabled }
    }

    suspend fun setTaskNotifications(enabled: Boolean) {
        context.lifeOSDataStore.edit { it[Keys.taskNotifications] = enabled }
    }

    suspend fun setEventNotifications(enabled: Boolean) {
        context.lifeOSDataStore.edit { it[Keys.eventNotifications] = enabled }
    }

    suspend fun setBirthdayNotifications(enabled: Boolean) {
        context.lifeOSDataStore.edit { it[Keys.birthdayNotifications] = enabled }
    }

    suspend fun setWeatherLocation(city: String, latitude: Double, longitude: Double) {
        context.lifeOSDataStore.edit {
            it[Keys.weatherCity] = city
            it[Keys.weatherLatitude] = latitude
            it[Keys.weatherLongitude] = longitude
        }
    }
}
