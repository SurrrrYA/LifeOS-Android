package com.lifeos.app.data.remote.weather

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeatherApi @Inject constructor(
    private val client: OkHttpClient,
    private val json: Json
) {
    private data class CacheEntry(val data: WeatherData, val cachedAt: Long)

    private val cache = ConcurrentHashMap<String, CacheEntry>()
    private val cacheDurationMs = 5 * 60_000L

    suspend fun getWeather(latitude: Double, longitude: Double): WeatherData? =
        withContext(Dispatchers.IO) {
            val key = "%.3f,%.3f".format(latitude, longitude)
            val cached = cache[key]
            if (cached != null && System.currentTimeMillis() - cached.cachedAt < cacheDurationMs) {
                return@withContext cached.data
            }
            val url = "https://api.open-meteo.com/v1/forecast" +
                "?latitude=$latitude&longitude=$longitude" +
                "&current=temperature_2m,relative_humidity_2m,apparent_temperature," +
                "weather_code,wind_speed_10m&timezone=Asia%2FJakarta"
            val request = Request.Builder().url(url).build()
            val data = runCatching {
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) return@use null
                    val body = response.body?.string() ?: return@use null
                    val parsed = json.decodeFromString<OpenMeteoResponse>(body)
                    val current = parsed.current ?: return@use null
                    val temperature = current.temperature_2m ?: return@use null
                    WeatherData(
                        temperature = temperature,
                        feelsLike = current.apparent_temperature,
                        humidity = current.relative_humidity_2m,
                        windSpeed = current.wind_speed_10m,
                        weatherCode = current.weather_code ?: 0
                    )
                }
            }.getOrNull()
            if (data != null) {
                cache[key] = CacheEntry(data, System.currentTimeMillis())
                data
            } else {
                cached?.data
            }
        }

    suspend fun searchCity(query: String): List<CityResult> = withContext(Dispatchers.IO) {
        if (query.isBlank()) return@withContext emptyList()
        val encoded = URLEncoder.encode(query, StandardCharsets.UTF_8.name())
        val url = "https://geocoding-api.open-meteo.com/v1/search?name=$encoded" +
            "&count=8&language=id&format=json"
        val request = Request.Builder().url(url).build()
        runCatching {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use emptyList()
                val body = response.body?.string() ?: return@use emptyList()
                val parsed = json.decodeFromString<GeocodingResponse>(body)
                parsed.results.orEmpty().mapNotNull { result ->
                    val name = result.name ?: return@mapNotNull null
                    val latitude = result.latitude ?: return@mapNotNull null
                    val longitude = result.longitude ?: return@mapNotNull null
                    CityResult(
                        name = name,
                        region = result.admin1,
                        country = result.country,
                        latitude = latitude,
                        longitude = longitude
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}

fun weatherDescription(code: Int): String = when (code) {
    0 -> "Cerah"
    1 -> "Sebagian cerah"
    2 -> "Berawan"
    3 -> "Mendung"
    45, 48 -> "Berkabut"
    51, 53, 55, 56, 57 -> "Gerimis"
    61, 63, 65, 66, 67 -> "Hujan"
    71, 73, 75, 77 -> "Salju"
    80, 81, 82 -> "Hujan lebat"
    85, 86 -> "Hujan salju"
    95, 96, 99 -> "Badai petir"
    else -> "Cuaca"
}
