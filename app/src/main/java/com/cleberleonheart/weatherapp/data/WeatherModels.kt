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
    val isDay: Boolean,
    val uvIndex: Double = 0.0
)

data class DailyForecast(
    val date: String,
    val weatherCode: Int,
    val maxTemperatureC: Double,
    val minTemperatureC: Double,
    val precipitationProbabilityPercent: Int,
    val sunrise: String,
    val sunset: String,
    val uvIndexMax: Double = 0.0
)

data class HourlyForecast(
    val time: String,
    val temperatureC: Double,
    val weatherCode: Int,
    val precipitationProbabilityPercent: Int,
    val isDay: Boolean,
    val precipitationMm: Double = 0.0
)

data class AirQuality(
    val europeanAqi: Int,
    val usAqi: Int,
    val pm25: Double,
    val pm10: Double,
    val ozone: Double
)

data class HistoryDay(
    val date: String,
    val maxTemperatureC: Double,
    val minTemperatureC: Double,
    val precipitationMm: Double
)

data class NowcastSlice(
    val time: String,
    val precipitationMm: Double,
    val precipitationProbabilityPercent: Int
)

data class WeatherReport(
    val place: Place,
    val current: CurrentWeather,
    val daily: List<DailyForecast>,
    val timezone: String,
    val hourly: List<HourlyForecast> = emptyList()
)

enum class InmetSeverity {
    NONE,
    PERIGO_POTENCIAL,
    PERIGO,
    GRANDE_PERIGO;

    val rank: Int
        get() = when (this) {
            NONE -> 0
            PERIGO_POTENCIAL -> 1
            PERIGO -> 2
            GRANDE_PERIGO -> 3
        }

    companion object {
        fun fromText(text: String): InmetSeverity {
            val normalized = text.trim().lowercase()
            return when {
                normalized.contains("grande perigo") -> GRANDE_PERIGO
                normalized.contains("perigo potencial") -> PERIGO_POTENCIAL
                normalized.contains("perigo") -> PERIGO
                else -> NONE
            }
        }
    }
}

data class InmetAlert(
    val id: Long,
    val sequence: Int,
    val event: String,
    val severity: InmetSeverity,
    val colorHex: String,
    val start: String,
    val end: String,
    val risks: List<String>,
    val instructions: List<String>,
    val states: List<String>,
    val municipalities: List<String>,
    val rings: List<InmetRing>
) {
    fun covers(latitude: Double, longitude: Double): Boolean {
        if (rings.isEmpty()) return false
        var insideOutline = false
        var insideHole = false
        for (ring in rings) {
            if (ring.points.size < 3) continue
            if (pointInRing(longitude, latitude, ring.points)) {
                if (ring.isHole) {
                    insideHole = true
                } else {
                    insideOutline = true
                }
            }
        }
        return insideOutline && !insideHole
    }

    companion object {
        fun pointInRing(x: Double, y: Double, points: List<DoubleArray>): Boolean {
            var inside = false
            var j = points.size - 1
            for (i in points.indices) {
                val xi = points[i][0]
                val yi = points[i][1]
                val xj = points[j][0]
                val yj = points[j][1]
                if ((yi > y) != (yj > y) &&
                    x < (xj - xi) * (y - yi) / (yj - yi) + xi
                ) {
                    inside = !inside
                }
                j = i
            }
            return inside
        }
    }
}

data class InmetRing(
    val points: List<DoubleArray>,
    val isHole: Boolean
)
