package com.lifeos.app.data.remote.weather

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeatherCache @Inject constructor() {

    data class Entry(
        val data: WeatherData,
        val latitude: Double,
        val longitude: Double,
        val fetchedAt: Long
    )

    private val _entries = MutableStateFlow<Map<String, Entry>>(emptyMap())

    fun get(latitude: Double, longitude: Double, maxAgeMs: Long = 10 * 60_000L): WeatherData? {
        val entry = _entries.value[key(latitude, longitude)] ?: return null
        val age = System.currentTimeMillis() - entry.fetchedAt
        return if (age in 0..maxAgeMs) entry.data else null
    }

    fun put(latitude: Double, longitude: Double, data: WeatherData) {
        _entries.value = _entries.value + (
            key(latitude, longitude) to Entry(
                data = data,
                latitude = latitude,
                longitude = longitude,
                fetchedAt = System.currentTimeMillis()
            )
            )
    }

    private fun key(latitude: Double, longitude: Double): String =
        "%.3f,%.3f".format(latitude, longitude)
}
