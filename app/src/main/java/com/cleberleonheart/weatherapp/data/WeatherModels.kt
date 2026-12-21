package com.cleberleonheart.weatherapp.data

import kotlin.math.abs

data class Place(
    val id: Long,
    val name: String,
    val admin: String,
    val country: String,
    val latitude: Double,
    val longitude: Double
) {
    fun sameLocationAs(other: Place): Boolean =
        abs(latitude - other.latitude) < 0.01 &&
            abs(longitude - other.longitude) < 0.01
    val displayName: String
        get() = listOf(name, admin, country)
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString(", ")

    val regionLine: String
        get() = listOf(admin, country)
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString(", ")
}

data class CurrentWeather(
    val time: String,
    val temperatureC: Double,
    val apparentTemperatureC: Double,
    val humidityPercent: Int,
    val precipitationMm: Double,
    val windSpeedKmh: Double,
    val windDirectionDegrees: Int,
    val weatherCode: Int,
    val isDay: Boolean
)

data class DailyForecast(
    val date: String,
    val weatherCode: Int,
    val maxTemperatureC: Double,
    val minTemperatureC: Double,
    val precipitationProbabilityPercent: Int,
    val sunrise: String,
    val sunset: String
)

data class HourlyForecast(
    val time: String,
    val temperatureC: Double,
    val weatherCode: Int,
    val precipitationProbabilityPercent: Int,
    val isDay: Boolean
)

data class AirQuality(
    val europeanAqi: Int,
    val usAqi: Int,
    val pm25: Double,
    val pm10: Double,
    val ozone: Double
)

data class WeatherReport(
    val place: Place,
    val current: CurrentWeather,
    val daily: List<DailyForecast>,
    val timezone: String,
    val hourly: List<HourlyForecast> = emptyList()
)
