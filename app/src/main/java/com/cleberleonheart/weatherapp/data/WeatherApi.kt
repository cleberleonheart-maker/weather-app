package com.cleberleonheart.weatherapp.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class WeatherApi(
    private val geocodingBaseUrl: String = "https://geocoding-api.open-meteo.com/v1/search",
    private val forecastBaseUrl: String = "https://api.open-meteo.com/v1/forecast",
    private val airQualityBaseUrl: String = "https://air-quality-api.open-meteo.com/v1/air-quality",
    private val inmetAlertsUrl: String = "https://apiprevmet3.inmet.gov.br/avisos/ativos",
    private val connectTimeoutMillis: Int = 12_000,
    private val readTimeoutMillis: Int = 18_000,
    private val maxRetries: Int = 2,
    private val retryBaseDelayMillis: Long = 500L
) {

    suspend fun searchPlaces(query: String, language: String = "pt"): List<Place> =
        withContext(Dispatchers.IO) {
            val encodedQuery = URLEncoder.encode(query.trim(), "UTF-8")
            val url = "$geocodingBaseUrl?name=$encodedQuery&count=8&language=$language&format=json"
            parseBody("geocoding", fetchJson(url)) { WeatherParser.parsePlaces(it) }
        }

    suspend fun getReport(
        place: Place,
        temperatureUnit: String = "celsius",
        windSpeedUnit: String = "kmh"
    ): WeatherReport = withContext(Dispatchers.IO) {
        val latitude = String.format(java.util.Locale.US, "%.4f", place.latitude)
        val longitude = String.format(java.util.Locale.US, "%.4f", place.longitude)
        val currentFields = "temperature_2m,relative_humidity_2m,apparent_temperature,is_day," +
            "precipitation,weather_code,wind_speed_10m,wind_direction_10m,uv_index"
        val hourlyFields = "temperature_2m,weather_code,precipitation_probability,precipitation,is_day"
        val dailyFields = "weather_code,temperature_2m_max,temperature_2m_min," +
            "precipitation_probability_max,sunrise,sunset,uv_index_max"
        val url = "$forecastBaseUrl?latitude=$latitude&longitude=$longitude" +
            "&current=$currentFields&hourly=$hourlyFields&daily=$dailyFields" +
            "&timezone=auto&forecast_days=7" +
            "&temperature_unit=$temperatureUnit&wind_speed_unit=$windSpeedUnit" +
            "&precipitation_unit=mm"
        parseBody("forecast", fetchJson(url)) { WeatherParser.parseReport(it, place) }
    }

    suspend fun getAirQuality(place: Place): AirQuality = withContext(Dispatchers.IO) {
        val latitude = String.format(java.util.Locale.US, "%.4f", place.latitude)
        val longitude = String.format(java.util.Locale.US, "%.4f", place.longitude)
        val url = "$airQualityBaseUrl?latitude=$latitude&longitude=$longitude" +
            "&current=european_aqi,us_aqi,pm2_5,pm10,ozone&timezone=auto"
        parseBody("air quality", fetchJson(url)) { WeatherParser.parseAirQuality(it) }
    }

    suspend fun getInmetAlerts(): List<InmetAlert> = withContext(Dispatchers.IO) {
        parseBody("INMET alerts", fetchJson(inmetAlertsUrl)) { InmetParser.parse(it) }
    }

    /**
     * Daily history for the past 7 days. The request also asks for a single forecast day so the
     * parser can tell which date is "today" and drop it from the completed-day list.
     */
    suspend fun getHistory(place: Place, temperatureUnit: String = "celsius"): List<HistoryDay> =
        withContext(Dispatchers.IO) {
            val latitude = String.format(java.util.Locale.US, "%.4f", place.latitude)
            val longitude = String.format(java.util.Locale.US, "%.4f", place.longitude)
            val url = "$forecastBaseUrl?latitude=$latitude&longitude=$longitude" +
                "&daily=temperature_2m_max,temperature_2m_min,precipitation_sum" +
                "&timezone=auto&past_days=7&forecast_days=1" +
                "&temperature_unit=$temperatureUnit"
            parseBody("history", fetchJson(url)) { WeatherParser.parseHistory(it) }
        }

    /**
     * 15-minute precipitation for the coming hours. Two forecast days are requested so the series
     * still covers the next hours after local midnight.
     */
    suspend fun getNowcast(place: Place): List<NowcastSlice> = withContext(Dispatchers.IO) {
        val latitude = String.format(java.util.Locale.US, "%.4f", place.latitude)
        val longitude = String.format(java.util.Locale.US, "%.4f", place.longitude)
        val url = "$forecastBaseUrl?latitude=$latitude&longitude=$longitude" +
            "&current=temperature_2m&minutely_15=precipitation,precipitation_probability" +
            "&timezone=auto&forecast_days=2"
        parseBody("nowcast", fetchJson(url)) { WeatherParser.parseNowcast(it) }
    }

    /**
     * Parses an already-fetched [body], translating any JSON/shape failure into a
     * [ParseException] so callers can tell "the network failed" apart from
     * "the payload was unreadable". [parser] must be a plain (non-suspending) function.
     */
    private fun <T> parseBody(source: String, body: String, parser: (String) -> T): T = try {
        parser(body)
    } catch (error: WeatherDataException) {
        throw error
    } catch (error: Exception) {
        throw ParseException("Could not parse the $source response", error)
    }

    /**
     * Performs the blocking HTTP GET on the calling (IO) dispatcher, retrying transient
     * failures with exponential backoff. Non-retryable errors (client 4xx, malformed URL)
     * are surfaced immediately.
     */
    private suspend fun fetchJson(url: String): String {
        var attempt = 0
        while (true) {
            try {
                return request(url)
            } catch (error: NetworkException) {
                val canRetry = error.retryable && attempt < maxRetries
                if (!canRetry) throw error
                delay(retryBaseDelayMillis * (1L shl attempt))
                attempt++
            }
        }
    }

    private fun request(url: String): String {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = connectTimeoutMillis
            readTimeout = readTimeoutMillis
            instanceFollowRedirects = true
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "ClimaApp/1.0 Android")
        }

        return try {
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (status !in 200..299) {
                val retryable = status >= 500 || status == 429
                throw NetworkException(
                    "Weather service responded with status $status",
                    retryable = retryable
                )
            }
            body
        } catch (error: NetworkException) {
            throw error
        } catch (error: IOException) {
            throw NetworkException("Could not access the weather service", error, retryable = true)
        } catch (error: Exception) {
            throw NetworkException("Could not access the weather service", error, retryable = false)
        } finally {
            connection.disconnect()
        }
    }
}
