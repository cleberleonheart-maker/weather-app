package com.cleberleonheart.weatherapp.data

import android.content.Context

class WeatherRepository(context: Context, private val api: WeatherApi = WeatherApi()) {

    private val prefs = context.getSharedPreferences("clima_last_place", Context.MODE_PRIVATE)

    suspend fun searchPlaces(query: String, language: String): List<Place> =
        api.searchPlaces(query, language)

    suspend fun loadReport(place: Place, temperatureUnit: String, windSpeedUnit: String): WeatherReport =
        api.getReport(place, temperatureUnit, windSpeedUnit)

    suspend fun loadAirQuality(place: Place): AirQuality? =
        runCatching { api.getAirQuality(place) }.getOrNull()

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
}