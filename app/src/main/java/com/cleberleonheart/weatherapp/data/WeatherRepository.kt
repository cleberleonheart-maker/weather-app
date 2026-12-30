package com.cleberleonheart.weatherapp.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

data class CachedWeather(
    val report: WeatherReport,
    val airQuality: AirQuality?,
    val savedAt: Long = 0L
)

class WeatherRepository(
    private val prefs: SharedPreferences,
    private val api: WeatherApi = WeatherApi(),
    private val cacheTtlMs: Long = DEFAULT_CACHE_TTL_MS
) {

    constructor(
        context: Context,
        api: WeatherApi = WeatherApi(),
        cacheTtlMs: Long = DEFAULT_CACHE_TTL_MS
    ) : this(
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE),
        api,
        cacheTtlMs
    )

    suspend fun searchPlaces(query: String, language: String): List<Place> =
        api.searchPlaces(query, language)

    suspend fun loadReport(place: Place, temperatureUnit: String, windSpeedUnit: String): WeatherReport =
        api.getReport(place, temperatureUnit, windSpeedUnit)

    suspend fun loadAirQuality(place: Place): AirQuality? =
        runCatching { api.getAirQuality(place) }.getOrNull()

    suspend fun loadInmetAlerts(): List<InmetAlert> =
        runCatching { api.getInmetAlerts() }.getOrNull().orEmpty()

    fun saveLastPlace(place: Place) {
        prefs.edit()
            .putLong("id", place.id)
            .putString("name", place.name)
            .putString("admin", place.admin)
            .putString("country", place.country)
            .putFloat("lat", place.latitude.toFloat())
            .putFloat("lon", place.longitude.toFloat())
            .apply()
    }

    fun lastPlace(): Place? {
        val name = prefs.getString("name", null) ?: return null
        return Place(
            id = prefs.getLong("id", 0),
            name = name,
            admin = prefs.getString("admin", "") ?: "",
            country = prefs.getString("country", "") ?: "",
            latitude = prefs.getFloat("lat", 0f).toDouble(),
            longitude = prefs.getFloat("lon", 0f).toDouble()
        )
    }

    /**
     * Persists the cached report together with the units it was fetched in, so a later
     * [cachedReport] call can tell whether the cache still matches the active units.
     */
    fun saveCachedReport(
        report: WeatherReport,
        airQuality: AirQuality?,
        temperatureUnit: String? = null,
        windSpeedUnit: String? = null
    ) {
        runCatching {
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
            root.put("savedAt", System.currentTimeMillis())
            val editor = prefs.edit().putString(KEY_CACHED_REPORT, root.toString())
            if (temperatureUnit != null) editor.putString(KEY_CACHED_TEMP_UNIT, temperatureUnit)
            if (windSpeedUnit != null) editor.putString(KEY_CACHED_WIND_UNIT, windSpeedUnit)
            editor.apply()
        }
    }

    /** Clears any stored forecast cache (and the units it was fetched in). */
    fun invalidateCache() {
        prefs.edit()
            .remove(KEY_CACHED_REPORT)
            .remove(KEY_CACHED_TEMP_UNIT)
            .remove(KEY_CACHED_WIND_UNIT)
            .apply()
    }

    /**
     * Unit-aware cache lookup. Returns the cached report only when it is still fresh AND was not
     * fetched with a different temperature/wind unit than requested. A [null] argument on either
     * side means "unit not specified", which never triggers an invalidation.
     */
    fun cachedReport(temperatureUnit: String?, windSpeedUnit: String?): CachedWeather? {
        val storedTemp = prefs.getString(KEY_CACHED_TEMP_UNIT, null)
        val storedWind = prefs.getString(KEY_CACHED_WIND_UNIT, null)
        val unitMismatch =
            (storedTemp != null && temperatureUnit != null && storedTemp != temperatureUnit) ||
                (storedWind != null && windSpeedUnit != null && storedWind != windSpeedUnit)
        if (unitMismatch) return null
        return cachedReport()
    }

    fun cachedReport(): CachedWeather? = runCatching {
        val raw = prefs.getString(KEY_CACHED_REPORT, null) ?: return null
        val root = JSONObject(raw)
        if (root.optInt("version", 0) != CACHE_VERSION) return null
        val savedAt = root.optLong("savedAt", 0L)
        if (savedAt <= 0 || System.currentTimeMillis() - savedAt > cacheTtlMs) return null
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
        val airQuality = airQualityFromJson(root.optJSONObject("airQuality"))
        CachedWeather(
            report = WeatherReport(
                place = place,
                current = current,
                daily = daily,
                timezone = root.optString("timezone", "auto"),
                hourly = hourly
            ),
            airQuality = airQuality,
            savedAt = savedAt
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

    companion object {
        const val PREFS_NAME = "clima_last_place"
        const val DEFAULT_CACHE_TTL_MS = 3 * 60 * 60 * 1000L

        private const val KEY_CACHED_REPORT = "cached_report"
        private const val KEY_CACHED_TEMP_UNIT = "cached_temp_unit"
        private const val KEY_CACHED_WIND_UNIT = "cached_wind_unit"
        const val CACHE_VERSION = 3
    }
}
