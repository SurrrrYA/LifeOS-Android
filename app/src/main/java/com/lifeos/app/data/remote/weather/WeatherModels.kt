package com.lifeos.app.data.remote.weather

import kotlinx.serialization.Serializable

data class WeatherData(
    val temperature: Double,
    val feelsLike: Double?,
    val humidity: Int?,
    val windSpeed: Double?,
    val weatherCode: Int,
    val fetchedAt: Long = System.currentTimeMillis()
)

data class CityResult(
    val name: String,
    val region: String?,
    val country: String?,
    val latitude: Double,
    val longitude: Double
) {
    val displayName: String
        get() = listOfNotNull(name, region, country).distinct().joinToString(", ")
}

@Serializable
internal data class OpenMeteoResponse(
    val current: OpenMeteoCurrent? = null
)

@Serializable
internal data class OpenMeteoCurrent(
    val temperature_2m: Double? = null,
    val relative_humidity_2m: Int? = null,
    val apparent_temperature: Double? = null,
    val weather_code: Int? = null,
    val wind_speed_10m: Double? = null
)

@Serializable
internal data class GeocodingResponse(
    val results: List<GeocodingResult>? = null
)

@Serializable
internal data class GeocodingResult(
    val name: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val country: String? = null,
    val admin1: String? = null
)
