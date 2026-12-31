package com.cleberleonheart.weatherapp.data

import org.json.JSONArray
import org.json.JSONObject

/**
 * Serializes/deserializes a [WeatherReport] (plus optional air quality) to and from a JSON
 * payload for the forecast cache. Kept free of Android dependencies so it can be unit tested
 * on the JVM.
 */
object CachedReportCodec {

    const val CACHE_VERSION = 3

    fun encode(
        report: WeatherReport,
        airQuality: AirQuality?,
        savedAt: Long
    ): String {
        val root = JSONObject()
        root.put("version", CACHE_VERSION)
        root.put("place", placeToJson(report.place))
        root.put("timezone", report.timezone)
        root.put("current", currentToJson(report.current))
        root.put(
            "daily",
            JSONArray().apply {
                report.daily.forEach { put(dailyToJson(it)) }
            }
        )
        root.put(
            "hourly",
            JSONArray().apply {
                report.hourly.forEach { put(hourlyToJson(it)) }
            }
        )
        airQuality?.let { root.put("airQuality", airQualityToJson(it)) }
        root.put("savedAt", savedAt)
        return root.toString()
    }

    fun decode(raw: String): CachedWeather? = runCatching {
        val root = JSONObject(raw)
        if (root.optInt("version", 0) != CACHE_VERSION) return null
        val place = placeFromJson(root.optJSONObject("place")) ?: return null
        val current = currentFromJson(root.optJSONObject("current")) ?: return null
        val daily = buildList {
            val array = root.optJSONArray("daily")
            if (array != null) {
                for (index in 0 until array.length()) {
                    dailyFromJson(array.optJSONObject(index))?.let { add(it) }
                }
            }
        }
        val hourly = buildList {
            val array = root.optJSONArray("hourly")
            if (array != null) {
                for (index in 0 until array.length()) {
                    hourlyFromJson(array.optJSONObject(index))?.let { add(it) }
                }
            }
        }
        CachedWeather(
            report = WeatherReport(
                place = place,
                current = current,
                daily = daily,
                timezone = root.optString("timezone", "auto"),
                hourly = hourly
            ),
            airQuality = airQualityFromJson(root.optJSONObject("airQuality")),
            savedAt = root.optLong("savedAt", 0L)
        )
    }.getOrNull()

    private fun placeToJson(place: Place): JSONObject = JSONObject().apply {
        put("id", place.id)
        put("name", place.name)
        put("admin", place.admin)
        put("country", place.country)
        put("lat", place.latitude)
        put("lon", place.longitude)
    }

    private fun placeFromJson(json: JSONObject?): Place? {
        json ?: return null
        return Place(
            id = json.optLong("id"),
            name = json.optString("name"),
            admin = json.optString("admin"),
            country = json.optString("country"),
            latitude = json.optDouble("lat"),
            longitude = json.optDouble("lon")
        )
    }

    private fun currentToJson(current: CurrentWeather): JSONObject = JSONObject().apply {
        put("time", current.time)
        put("tempC", current.temperatureC)
        put("appC", current.apparentTemperatureC)
        put("humidity", current.humidityPercent)
        put("precip", current.precipitationMm)
        put("windKmh", current.windSpeedKmh)
        put("windDir", current.windDirectionDegrees)
        put("code", current.weatherCode)
        put("isDay", current.isDay)
        put("uv", current.uvIndex)
    }

    private fun currentFromJson(json: JSONObject?): CurrentWeather? {
        json ?: return null
        return CurrentWeather(
            time = json.optString("time"),
            temperatureC = json.optDouble("tempC"),
            apparentTemperatureC = json.optDouble("appC"),
            humidityPercent = json.optInt("humidity"),
            precipitationMm = json.optDouble("precip"),
            windSpeedKmh = json.optDouble("windKmh"),
            windDirectionDegrees = json.optInt("windDir"),
            weatherCode = json.optInt("code"),
            isDay = json.optBoolean("isDay"),
            uvIndex = json.optDouble("uv")
        )
    }

    private fun dailyToJson(day: DailyForecast): JSONObject = JSONObject().apply {
        put("date", day.date)
        put("code", day.weatherCode)
        put("max", day.maxTemperatureC)
        put("min", day.minTemperatureC)
        put("rain", day.precipitationProbabilityPercent)
        put("sunrise", day.sunrise)
        put("sunset", day.sunset)
        put("uvMax", day.uvIndexMax)
    }

    private fun dailyFromJson(json: JSONObject?): DailyForecast? {
        json ?: return null
        return DailyForecast(
            date = json.optString("date"),
            weatherCode = json.optInt("code"),
            maxTemperatureC = json.optDouble("max"),
            minTemperatureC = json.optDouble("min"),
            precipitationProbabilityPercent = json.optInt("rain"),
            sunrise = json.optString("sunrise"),
            sunset = json.optString("sunset"),
            uvIndexMax = json.optDouble("uvMax")
        )
    }

    private fun hourlyToJson(hour: HourlyForecast): JSONObject = JSONObject().apply {
        put("time", hour.time)
        put("temp", hour.temperatureC)
        put("code", hour.weatherCode)
        put("rain", hour.precipitationProbabilityPercent)
        put("isDay", hour.isDay)
        put("precip", hour.precipitationMm)
    }

    private fun hourlyFromJson(json: JSONObject?): HourlyForecast? {
        json ?: return null
        return HourlyForecast(
            time = json.optString("time"),
            temperatureC = json.optDouble("temp"),
            weatherCode = json.optInt("code"),
            precipitationProbabilityPercent = json.optInt("rain"),
            isDay = json.optBoolean("isDay"),
            precipitationMm = json.optDouble("precip")
        )
    }

    private fun airQualityToJson(air: AirQuality): JSONObject = JSONObject().apply {
        put("euAqi", air.europeanAqi)
        put("usAqi", air.usAqi)
        put("pm25", air.pm25)
        put("pm10", air.pm10)
        put("ozone", air.ozone)
    }

    private fun airQualityFromJson(json: JSONObject?): AirQuality? {
        json ?: return null
        return AirQuality(
            europeanAqi = json.optInt("euAqi"),
            usAqi = json.optInt("usAqi"),
            pm25 = json.optDouble("pm25"),
            pm10 = json.optDouble("pm10"),
            ozone = json.optDouble("ozone")
        )
    }
}