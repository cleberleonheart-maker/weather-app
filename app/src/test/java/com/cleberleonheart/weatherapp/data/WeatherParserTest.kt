package com.cleberleonheart.weatherapp.data

import com.cleberleonheart.weatherapp.l10n.L10n
import com.cleberleonheart.weatherapp.settings.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WeatherParserTest {

    @Test
    fun parsePlacesReturnsSearchResults() {
        val json = """
            {
              "results": [
                {
                  "id": 1,
                  "name": "São Paulo",
                  "admin1": "São Paulo",
                  "country": "Brasil",
                  "latitude": -23.55,
                  "longitude": -46.63
                }
              ]
            }
        """.trimIndent()

        val places = WeatherParser.parsePlaces(json)

        assertEquals(1, places.size)
        assertEquals("São Paulo", places.first().name)
        assertEquals(-23.55, places.first().latitude, 0.001)
    }

    @Test
    fun parseReportReadsCurrentAndDailyData() {
        val place = Place(
            id = 1,
            name = "Recife",
            admin = "Pernambuco",
            country = "Brasil",
            latitude = -8.05,
            longitude = -34.88
        )
        val json = """
            {
              "timezone": "America/Recife",
              "current": {
                "time": "2026-12-18T10:30",
                "temperature_2m": 31.4,
                "relative_humidity_2m": 72,
                "apparent_temperature": 35.1,
                "is_day": 1,
                "precipitation": 0.2,
                "weather_code": 2,
                "wind_speed_10m": 14.2,
                "wind_direction_10m": 135,
                "uv_index": 9.3
              },
              "daily": {
                "time": ["2026-12-18", "2026-12-19"],
                "weather_code": [2, 61],
                "temperature_2m_max": [32.1, 30.8],
                "temperature_2m_min": [24.3, 23.9],
                "precipitation_probability_max": [20, 80],
                "sunrise": ["2026-12-18T05:03", "2026-12-19T05:03"],
                "sunset": ["2026-12-18T17:55", "2026-12-19T17:55"],
                "uv_index_max": [10.2, 4.1]
              }
            }
        """.trimIndent()

        val report = WeatherParser.parseReport(json, place)

        assertEquals(31.4, report.current.temperatureC, 0.001)
        assertEquals(72, report.current.humidityPercent)
        assertTrue(report.current.isDay)
        assertEquals(9.3, report.current.uvIndex, 0.001)
        assertEquals(2, report.daily.size)
        assertEquals(61, report.daily[1].weatherCode)
        assertEquals(80, report.daily[1].precipitationProbabilityPercent)
        assertEquals(10.2, report.daily[0].uvIndexMax, 0.001)
        assertEquals(4.1, report.daily[1].uvIndexMax, 0.001)
    }

    @Test
    fun parseReportDefaultsUvToZeroWhenAbsent() {
        val place = Place(1, "Recife", "Pernambuco", "Brasil", -8.05, -34.88)
        val json = """
            {
              "current": {
                "time": "2026-12-18T10:30",
                "temperature_2m": 30.0,
                "relative_humidity_2m": 70,
                "apparent_temperature": 33.0,
                "is_day": 1,
                "precipitation": 0,
                "weather_code": 1,
                "wind_speed_10m": 10,
                "wind_direction_10m": 90
              }
            }
        """.trimIndent()

        val report = WeatherParser.parseReport(json, place)

        assertEquals(0.0, report.current.uvIndex, 0.001)
    }

    @Test
    fun parseReportFiltersHourlyFromCurrentTime() {
        val place = Place(
            id = 2,
            name = "Salvador",
            admin = "Bahia",
            country = "Brasil",
            latitude = -12.97,
            longitude = -38.5
        )
        val json = """
            {
              "timezone": "America/Bahia",
              "current": {
                "time": "2026-12-18T10:30",
                "temperature_2m": 29.0,
                "relative_humidity_2m": 70,
                "apparent_temperature": 33.0,
                "is_day": 1,
                "precipitation": 0,
                "weather_code": 1,
                "wind_speed_10m": 10,
                "wind_direction_10m": 90
              },
              "hourly": {
                "time": [
                  "2026-12-18T09:00",
                  "2026-12-18T10:00",
                  "2026-12-18T11:00",
                  "2026-12-18T12:00"
                ],
                "temperature_2m": [27.0, 28.0, 29.5, 30.0],
                "weather_code": [1, 1, 2, 3],
                "precipitation_probability": [0, 0, 10, 20],
                "precipitation": [0.0, 0.0, 0.4, 1.6],
                "is_day": [1, 1, 1, 1]
              }
            }
        """.trimIndent()

        val report = WeatherParser.parseReport(json, place)

        assertEquals(2, report.hourly.size)
        assertEquals("2026-12-18T11:00", report.hourly.first().time)
        assertEquals(29.5, report.hourly.first().temperatureC, 0.001)
        assertEquals(10, report.hourly.first().precipitationProbabilityPercent)
        assertEquals(0.4, report.hourly.first().precipitationMm, 0.001)
        assertEquals(1.6, report.hourly[1].precipitationMm, 0.001)
    }

    @Test
    fun parseHourlyDefaultsPrecipitationToZeroWhenAbsent() {
        val place = Place(2, "Salvador", "Bahia", "Brasil", -12.97, -38.5)
        val json = """
            {
              "current": {
                "time": "2026-12-18T09:00",
                "temperature_2m": 29.0,
                "relative_humidity_2m": 70,
                "apparent_temperature": 33.0,
                "is_day": 1,
                "precipitation": 0,
                "weather_code": 1,
                "wind_speed_10m": 10,
                "wind_direction_10m": 90
              },
              "hourly": {
                "time": ["2026-12-18T09:00", "2026-12-18T10:00"],
                "temperature_2m": [27.0, 28.0],
                "weather_code": [1, 1],
                "precipitation_probability": [0, 0],
                "is_day": [1, 1]
              }
            }
        """.trimIndent()

        val report = WeatherParser.parseReport(json, place)

        assertEquals(2, report.hourly.size)
        assertEquals(0.0, report.hourly[0].precipitationMm, 0.001)
        assertEquals(0.0, report.hourly[1].precipitationMm, 0.001)
    }

    @Test
    fun parseAirQualityReadsCurrentPollutants() {
        val json = """
            {
              "current": {
                "european_aqi": 32,
                "us_aqi": 45,
                "pm2_5": 8.4,
                "pm10": 15.2,
                "ozone": 61.0
              }
            }
        """.trimIndent()

        val air = WeatherParser.parseAirQuality(json)

        assertEquals(32, air.europeanAqi)
        assertEquals(45, air.usAqi)
        assertEquals(8.4, air.pm25, 0.001)
        assertEquals(15.2, air.pm10, 0.001)
        assertEquals(61.0, air.ozone, 0.001)
        assertEquals(
            "Qualidade razoável",
            L10n.strings(AppLanguage.PT).airQualityDescriptions.forAqi(air.europeanAqi)
        )
    }

    @Test
    fun weatherDescriptionsAreLocalized() {
        val pt = L10n.strings(AppLanguage.PT)
        assertEquals("Chuva", pt.weather.forCode(63))
        assertEquals("Céu limpo", pt.weather.forCode(0))
        val en = L10n.strings(AppLanguage.EN)
        assertEquals("Rain", en.weather.forCode(63))
        val es = L10n.strings(AppLanguage.ES)
        assertEquals("Lluvia", es.weather.forCode(63))
    }

    @Test
    fun airQualityDescriptionsAreLocalized() {
        assertEquals("Qualidade boa", L10n.strings(AppLanguage.PT).airQualityDescriptions.forAqi(20))
        assertEquals("Good quality", L10n.strings(AppLanguage.EN).airQualityDescriptions.forAqi(20))
        assertEquals("Calidad muy mala", L10n.strings(AppLanguage.ES).airQualityDescriptions.forAqi(150))
    }

    @Test
    fun parsePlacesSkipsBlankNamesAndMissingResults() {
        val withBlank = """
            {
              "results": [
                { "name": "   " }
              ]
            }
        """.trimIndent()
        assertTrue(WeatherParser.parsePlaces(withBlank).isEmpty())

        assertTrue(WeatherParser.parsePlaces("{}").isEmpty())
    }

    @Test
    fun parseReportWithoutCurrentThrows() {
        try {
            WeatherParser.parseReport("{}", Place(1, "X", "", "", 0.0, 0.0))
            throw AssertionError("expected IllegalArgumentException")
        } catch (expected: IllegalArgumentException) {
            assertTrue(expected.message!!.isNotBlank())
        }
    }

    @Test
    fun parseAirQualityWithoutCurrentThrows() {
        try {
            WeatherParser.parseAirQuality("{}")
            throw AssertionError("expected IllegalArgumentException")
        } catch (expected: IllegalArgumentException) {
            assertTrue(expected.message!!.isNotBlank())
        }
    }

    @Test
    fun parseDailyTruncatesToShortestParallelArray() {
        val place = Place(1, "Recife", "Pernambuco", "Brasil", -8.05, -34.88)
        val json = """
            {
              "current": {
                "time": "2026-12-18T10:30",
                "temperature_2m": 30.0,
                "relative_humidity_2m": 70,
                "apparent_temperature": 33.0,
                "is_day": 1,
                "precipitation": 0,
                "weather_code": 1,
                "wind_speed_10m": 10,
                "wind_direction_10m": 90
              },
              "daily": {
                "time": ["2026-12-18", "2026-12-19", "2026-12-20"],
                "weather_code": [1, 2, 3],
                "temperature_2m_max": [31.0, 30.0],
                "temperature_2m_min": [24.0, 23.0, 22.0],
                "precipitation_probability_max": [10, 20, 30]
              }
            }
        """.trimIndent()

        val report = WeatherParser.parseReport(json, place)

        // temperature_2m_max carries only 2 entries, so only the 2 complete days are emitted;
        // the third (incomplete) day is dropped instead of being filled with fallback 0s.
        assertEquals(2, report.daily.size)
        assertEquals(31.0, report.daily[0].maxTemperatureC, 0.001)
        assertEquals(30.0, report.daily[1].maxTemperatureC, 0.001)
    }

    @Test
    fun parseHourlyTruncatesToShortestParallelArray() {
        val place = Place(2, "Salvador", "Bahia", "Brasil", -12.97, -38.5)
        val json = """
            {
              "current": {
                "time": "2026-12-18T09:00",
                "temperature_2m": 29.0,
                "relative_humidity_2m": 70,
                "apparent_temperature": 33.0,
                "is_day": 1,
                "precipitation": 0,
                "weather_code": 1,
                "wind_speed_10m": 10,
                "wind_direction_10m": 90
              },
              "hourly": {
                "time": ["2026-12-18T09:00", "2026-12-18T10:00", "2026-12-18T11:00"],
                "temperature_2m": [27.0, 28.0],
                "weather_code": [1, 1, 2],
                "precipitation_probability": [0, 0, 10],
                "is_day": [1, 1, 1]
              }
            }
        """.trimIndent()

        val report = WeatherParser.parseReport(json, place)

        // temperature_2m only has 2 entries, so at most 2 hours are emitted without crashing.
        assertEquals(2, report.hourly.size)
        assertEquals(27.0, report.hourly[0].temperatureC, 0.001)
        assertEquals(28.0, report.hourly[1].temperatureC, 0.001)
    }
}
