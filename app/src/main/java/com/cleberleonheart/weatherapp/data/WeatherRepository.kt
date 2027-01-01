package com.cleberleonheart.weatherapp.data

import android.content.SharedPreferences
import com.cleberleonheart.weatherapp.data.HistoryDay
import com.cleberleonheart.weatherapp.data.NowcastSlice
import com.cleberleonheart.weatherapp.data.local.ForecastCacheDao
import com.cleberleonheart.weatherapp.data.local.ForecastCacheEntity

data class CachedWeather(
    val report: WeatherReport,
    val airQuality: AirQuality?,
    val savedAt: Long = 0L
)

class WeatherRepository(
    private val prefs: SharedPreferences,
    private val cacheDao: ForecastCacheDao,
    private val api: WeatherApi = WeatherApi(),
    private val cacheTtlMs: Long = DEFAULT_CACHE_TTL_MS
) {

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
    suspend fun saveCachedReport(
        report: WeatherReport,
        airQuality: AirQuality?,
        temperatureUnit: String? = null,
        windSpeedUnit: String? = null
    ) {
        runCatching {
            val savedAt = System.currentTimeMillis()
            cacheDao.upsert(
                ForecastCacheEntity(
                    payload = CachedReportCodec.encode(report, airQuality, savedAt),
                    temperatureUnit = temperatureUnit,
                    windSpeedUnit = windSpeedUnit,
                    savedAt = savedAt
                )
            )
        }
    }

    /** Clears any stored forecast cache. */
    suspend fun invalidateCache() {
        runCatching { cacheDao.clear() }
    }

    suspend fun getHistory(place: Place, temperatureUnit: String): List<HistoryDay> =
        api.getHistory(place, temperatureUnit)

    suspend fun getNowcast(place: Place): List<NowcastSlice> =
        api.getNowcast(place)

    /**
     * Unit-aware cache lookup. Returns the cached report only when it is still fresh AND was not
     * fetched with a different temperature/wind unit than requested. A [null] argument on either
     * side means "unit not specified", which never triggers an invalidation.
     */
    suspend fun cachedReport(temperatureUnit: String?, windSpeedUnit: String?): CachedWeather? {
        val entity = cacheDao.get() ?: return null
        val storedTemp = entity.temperatureUnit
        val storedWind = entity.windSpeedUnit
        val unitMismatch =
            (storedTemp != null && temperatureUnit != null && storedTemp != temperatureUnit) ||
                (storedWind != null && windSpeedUnit != null && storedWind != windSpeedUnit)
        if (unitMismatch) return null
        return freshCachedWeather(entity)
    }

    suspend fun cachedReport(): CachedWeather? = freshCachedWeather(cacheDao.get())

    private fun freshCachedWeather(entity: ForecastCacheEntity?): CachedWeather? {
        entity ?: return null
        if (entity.savedAt <= 0 || System.currentTimeMillis() - entity.savedAt > cacheTtlMs) {
            return null
        }
        return CachedReportCodec.decode(entity.payload)
    }

    companion object {
        const val PREFS_NAME = "clima_last_place"
        const val DEFAULT_CACHE_TTL_MS = 3 * 60 * 60 * 1000L
    }
}