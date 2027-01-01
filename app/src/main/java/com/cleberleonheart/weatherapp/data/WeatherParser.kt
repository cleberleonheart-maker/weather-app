package com.cleberleonheart.weatherapp.data

import org.json.JSONArray
import org.json.JSONObject

object WeatherParser {

    fun parsePlaces(json: String): List<Place> {
        val results = JSONObject(json).optJSONArray("results") ?: return emptyList()
        return buildList {
            for (index in 0 until results.length()) {
                val item = results.optJSONObject(index) ?: continue
                val name = item.optString("name").trim()
                if (name.isBlank()) continue
                add(
                    Place(
                        id = item.optLong("id"),
                        name = name,
                        admin = item.optString("admin1").trim(),
                        country = item.optString("country").trim(),
                        latitude = item.optDouble("latitude"),
                        longitude = item.optDouble("longitude")
                    )
                )
            }
        }
    }

    fun parseReport(json: String, place: Place): WeatherReport {
        val root = JSONObject(json)
        val currentJson = root.optJSONObject("current")
            ?: throw IllegalArgumentException("Response does not contain current conditions")
        val current = CurrentWeather(
            time = currentJson.optString("time"),
            temperatureC = currentJson.optDouble("temperature_2m"),
            apparentTemperatureC = currentJson.optDouble("apparent_temperature"),
            humidityPercent = currentJson.optInt("relative_humidity_2m"),
            precipitationMm = currentJson.optDouble("precipitation"),
            windSpeedKmh = currentJson.optDouble("wind_speed_10m"),
            windDirectionDegrees = currentJson.optInt("wind_direction_10m"),
            weatherCode = currentJson.optInt("weather_code"),
            isDay = currentJson.optInt("is_day", 1) == 1,
            uvIndex = currentJson.optDouble("uv_index", 0.0)
        )

        val dailyJson = root.optJSONObject("daily")
        val daily = if (dailyJson == null) {
            emptyList()
        } else {
            parseDaily(dailyJson)
        }

        val hourlyJson = root.optJSONObject("hourly")
        val hourly = if (hourlyJson == null) {
            emptyList()
        } else {
            parseHourly(hourlyJson, current.time)
        }

        return WeatherReport(
            place = place,
            current = current,
            daily = daily,
            timezone = root.optString("timezone", "auto"),
            hourly = hourly
        )
    }

    fun parseAirQuality(json: String): AirQuality {
        val root = JSONObject(json)
        val currentJson = root.optJSONObject("current")
            ?: throw IllegalArgumentException("Response does not contain air quality")
        return AirQuality(
            europeanAqi = currentJson.optInt("european_aqi"),
            usAqi = currentJson.optInt("us_aqi"),
            pm25 = currentJson.optDouble("pm2_5"),
            pm10 = currentJson.optDouble("pm10"),
            ozone = currentJson.optDouble("ozone")
        )
    }

    /**
     * Parses the daily history block returned for a `past_days` request. The last date in the
     * array is "today" (the request also asks for one forecast day), so every earlier date is a
     * completed day and becomes a [HistoryDay].
     */
    fun parseHistory(json: String): List<HistoryDay> {
        val daily = JSONObject(json).optJSONObject("daily") ?: return emptyList()
        val dates = daily.optJSONArray("time") ?: return emptyList()
        val maximums = daily.optJSONArray("temperature_2m_max")
        val minimums = daily.optJSONArray("temperature_2m_min")
        val precipitations = daily.optJSONArray("precipitation_sum")

        val count = parallelLength(dates, maximums, minimums, precipitations)
        if (count < 2) return emptyList()
        val reference = dates.optString(count - 1)

        return buildList {
            for (index in 0 until count) {
                val date = dates.optString(index)
                if (date >= reference) continue
                add(
                    HistoryDay(
                        date = date,
                        maxTemperatureC = maximums.doubleValueAt(index, 0.0),
                        minTemperatureC = minimums.doubleValueAt(index, 0.0),
                        precipitationMm = precipitations.doubleValueAt(index, 0.0)
                    )
                )
            }
        }
    }

    /**
     * Parses the 15-minute precipitation series of a nowcast request, keeping only the slices
     * from [currentTime] onwards (up to 10 slices, i.e. the next two and a half hours). The
     * `current` block of the response carries the local time used as the comparison baseline.
     */
    fun parseNowcast(json: String): List<NowcastSlice> {
        val root = JSONObject(json)
        val currentTime = root.optJSONObject("current")?.optString("time").orEmpty()
        val minutely = root.optJSONObject("minutely_15") ?: return emptyList()
        val times = minutely.optJSONArray("time") ?: return emptyList()
        val precipitations = minutely.optJSONArray("precipitation")
        val probabilities = minutely.optJSONArray("precipitation_probability")

        val count = parallelLength(times, precipitations, probabilities)
        return buildList {
            for (index in 0 until count) {
                if (size >= 10) break
                val time = times.optString(index)
                if (currentTime.isNotEmpty() && time < currentTime) continue
                add(
                    NowcastSlice(
                        time = time,
                        precipitationMm = precipitations.doubleValueAt(index, 0.0),
                        precipitationProbabilityPercent = probabilities.intValueAt(index, 0)
                    )
                )
            }
        }
    }

    private fun parseHourly(hourly: JSONObject, currentTime: String): List<HourlyForecast> {
        val times = hourly.optJSONArray("time") ?: return emptyList()
        val codes = hourly.optJSONArray("weather_code")
        val temperatures = hourly.optJSONArray("temperature_2m")
        val probabilities = hourly.optJSONArray("precipitation_probability")
        val precipitations = hourly.optJSONArray("precipitation")
        val days = hourly.optJSONArray("is_day")

        val count = parallelLength(times, temperatures, codes, probabilities, precipitations, days)
        val startIndex = (0 until count).firstOrNull {
            times.optString(it) >= currentTime
        } ?: 0
        val endIndex = minOf(startIndex + 24, count)

        return buildList {
            for (index in startIndex until endIndex) {
                add(
                    HourlyForecast(
                        time = times.optString(index),
                        temperatureC = temperatures.doubleValueAt(index, 0.0),
                        weatherCode = codes.intValueAt(index, 0),
                        precipitationProbabilityPercent = probabilities.intValueAt(index, 0),
                        isDay = days.intValueAt(index, 1) == 1,
                        precipitationMm = precipitations.doubleValueAt(index, 0.0)
                    )
                )
            }
        }
    }

    private fun parseDaily(daily: JSONObject): List<DailyForecast> {
        val dates = daily.optJSONArray("time") ?: return emptyList()
        val codes = daily.optJSONArray("weather_code")
        val maximums = daily.optJSONArray("temperature_2m_max")
        val minimums = daily.optJSONArray("temperature_2m_min")
        val precipitation = daily.optJSONArray("precipitation_probability_max")
        val sunrises = daily.optJSONArray("sunrise")
        val sunsets = daily.optJSONArray("sunset")
        val uvMaxima = daily.optJSONArray("uv_index_max")

        val count = parallelLength(dates, codes, maximums, minimums, precipitation)

        return buildList {
            for (index in 0 until count) {
                add(
                    DailyForecast(
                        date = dates.optString(index),
                        weatherCode = codes.intValueAt(index, 0),
                        maxTemperatureC = maximums.doubleValueAt(index, 0.0),
                        minTemperatureC = minimums.doubleValueAt(index, 0.0),
                        precipitationProbabilityPercent = precipitation.intValueAt(index, 0),
                        sunrise = sunrises?.optString(index, "") ?: "",
                        sunset = sunsets?.optString(index, "") ?: "",
                        uvIndexMax = uvMaxima.doubleValueAt(index, 0.0)
                    )
                )
            }
        }
    }

    /**
     * Number of fully-populated entries across parallel arrays: the smallest length among the
     * arrays that are present. Iterating only up to this bound guarantees every emitted item has
     * real data for all core fields, instead of silently filling gaps with fallback values
     * (e.g. a missing weather code degrading to code 0 = "clear sky"). Null arrays are ignored so
     * a single absent optional series does not wipe out the whole forecast.
     */
    private fun parallelLength(vararg arrays: JSONArray?): Int {
        var length = Int.MAX_VALUE
        var present = false
        for (array in arrays) {
            if (array == null) continue
            present = true
            length = minOf(length, array.length())
        }
        return if (present) length else 0
    }

    private fun JSONArray?.intValueAt(index: Int, fallback: Int): Int {
        if (this == null || index >= length()) return fallback
        return optInt(index, fallback)
    }

    private fun JSONArray?.doubleValueAt(index: Int, fallback: Double): Double {
        if (this == null || index >= length()) return fallback
        return optDouble(index, fallback)
    }
}
