package com.cleberleonheart.weatherapp.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class WeatherApi(
    private val geocodingBaseUrl: String = "https://geocoding-api.open-meteo.com/v1/search",
    private val forecastBaseUrl: String = "https://api.open-meteo.com/v1/forecast",
    private val airQualityBaseUrl: String = "https://air-quality-api.open-meteo.com/v1/air-quality",
    private val inmetAlertsUrl: String = "https://apiprevmet3.inmet.gov.br/avisos/ativos"
) {

    suspend fun searchPlaces(query: String, language: String = "pt"): List<Place> =
        withContext(Dispatchers.IO) {
            val encodedQuery = URLEncoder.encode(query.trim(), "UTF-8")
            val url = "$geocodingBaseUrl?name=$encodedQuery&count=8&language=$language&format=json"
            WeatherParser.parsePlaces(request(url))
        }

    suspend fun getReport(
        place: Place,
        temperatureUnit: String = "celsius",
        windSpeedUnit: String = "kmh"
    ): WeatherReport = withContext(Dispatchers.IO) {
        val latitude = String.format(java.util.Locale.US, "%.4f", place.latitude)
        val longitude = String.format(java.util.Locale.US, "%.4f", place.longitude)
        val currentFields = "temperature_2m,relative_humidity_2m,apparent_temperature,is_day," +
            "precipitation,weather_code,wind_speed_10m,wind_direction_10m"
        val hourlyFields = "temperature_2m,weather_code,precipitation_probability,is_day"
        val dailyFields = "weather_code,temperature_2m_max,temperature_2m_min," +
            "precipitation_probability_max,sunrise,sunset"
        val url = "$forecastBaseUrl?latitude=$latitude&longitude=$longitude" +
            "&current=$currentFields&hourly=$hourlyFields&daily=$dailyFields" +
            "&timezone=auto&forecast_days=7" +
            "&temperature_unit=$temperatureUnit&wind_speed_unit=$windSpeedUnit" +
            "&precipitation_unit=mm"
        WeatherParser.parseReport(request(url), place)
    }

    suspend fun getAirQuality(place: Place): AirQuality = withContext(Dispatchers.IO) {
        val latitude = String.format(java.util.Locale.US, "%.4f", place.latitude)
        val longitude = String.format(java.util.Locale.US, "%.4f", place.longitude)
        val url = "$airQualityBaseUrl?latitude=$latitude&longitude=$longitude" +
            "&current=european_aqi,us_aqi,pm2_5,pm10,ozone&timezone=auto"
        WeatherParser.parseAirQuality(request(url))
    }

    suspend fun getInmetAlerts(): List<InmetAlert> = withContext(Dispatchers.IO) {
        InmetParser.parse(request(inmetAlertsUrl))
    }

    private fun request(url: String): String {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 12_000
            readTimeout = 18_000
            instanceFollowRedirects = true
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "ClimaApp/1.0 Android")
        }

        return try {
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (status !in 200..299) {
                throw IOException("Weather service responded with status $status")
            }
            body
        } catch (error: IOException) {
            throw error
        } catch (error: Exception) {
            throw IOException("Could not access the weather service", error)
        } finally {
            connection.disconnect()
        }
    }
}
