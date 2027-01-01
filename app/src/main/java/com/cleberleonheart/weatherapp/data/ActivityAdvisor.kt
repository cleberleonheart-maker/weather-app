package com.cleberleonheart.weatherapp.data

/**
 * Rule-based suggestions derived from an already-fetched forecast. Kept free of Android
 * dependencies so the rules can be unit tested on the JVM.
 */
enum class ActivitySuggestion {
    STAY_INDOORS,
    DRESS_WARM,
    UMBRELLA,
    SUNSCREEN,
    RUN,
    LAUNDRY,
    CAR_WASH,
    MOSQUITO_RISK
}

object ActivityAdvisor {

    /**
     * Returns up to [maxSuggestions] suggestions, ordered by urgency. [hourly] is expected to
     * start at the current local time (as produced by the forecast parser); only the first few
     * entries are inspected for the "next hours" rules.
     */
    fun suggestions(
        report: WeatherReport,
        airQuality: AirQuality?,
        maxSuggestions: Int = 3
    ): List<ActivitySuggestion> {
        val today = report.daily.firstOrNull() ?: return emptyList()
        val nextHours = report.hourly.take(3)
        val maxRainProbability = nextHours.maxOfOrNull { it.precipitationProbabilityPercent } ?: 0
        val nextRainMm = nextHours.sumOf { it.precipitationMm }
        val aqi = airQuality?.europeanAqi ?: 0
        val humidity = report.current.humidityPercent
        val result = mutableListOf<ActivitySuggestion>()

        fun add(suggestion: ActivitySuggestion) {
            if (result.size < maxSuggestions && !result.contains(suggestion)) {
                result.add(suggestion)
            }
        }

        if (today.maxTemperatureC >= 38.0 || aqi > 100) {
            add(ActivitySuggestion.STAY_INDOORS)
        }
        if (today.minTemperatureC <= 8.0) {
            add(ActivitySuggestion.DRESS_WARM)
        }
        if (maxRainProbability >= 60 || nextRainMm >= 1.0 || today.precipitationProbabilityPercent >= 60) {
            add(ActivitySuggestion.UMBRELLA)
        }
        if (today.uvIndexMax >= 6.0) {
            add(ActivitySuggestion.SUNSCREEN)
        }
        if (
            today.precipitationProbabilityPercent < 40 &&
                maxRainProbability < 30 &&
                nextRainMm < 0.2 &&
                today.maxTemperatureC in 8.0..31.9 &&
                report.current.windSpeedKmh < 40.0 &&
                aqi <= 50
        ) {
            add(ActivitySuggestion.RUN)
        }
        if (today.precipitationProbabilityPercent <= 20 && humidity <= 60) {
            add(ActivitySuggestion.LAUNDRY)
        }
        val tomorrowRain = report.daily.getOrNull(1)?.precipitationProbabilityPercent ?: 0
        if (today.precipitationProbabilityPercent <= 30 && tomorrowRain <= 30) {
            add(ActivitySuggestion.CAR_WASH)
        }
        if (today.maxTemperatureC >= 25.0 && humidity >= 75 && today.precipitationProbabilityPercent >= 30) {
            add(ActivitySuggestion.MOSQUITO_RISK)
        }
        return result
    }
}