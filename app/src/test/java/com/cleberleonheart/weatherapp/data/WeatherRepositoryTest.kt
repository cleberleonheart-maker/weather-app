package com.cleberleonheart.weatherapp.data

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class WeatherRepositoryTest {

    private fun samplePlace() = Place(
        id = 1,
        name = "São Paulo",
        admin = "São Paulo",
        country = "Brasil",
        latitude = -23.55,
        longitude = -46.63
    )

    private fun sampleReport(place: Place = samplePlace()) = WeatherReport(
        place = place,
        current = CurrentWeather(
            time = "2026-12-18T10:30",
            temperatureC = 30.0,
            apparentTemperatureC = 33.0,
            humidityPercent = 70,
            precipitationMm = 0.0,
            windSpeedKmh = 10.0,
            windDirectionDegrees = 90,
            weatherCode = 1,
            isDay = true,
            uvIndex = 8.4
        ),
        daily = listOf(
            DailyForecast(
                date = "2026-12-18",
                weatherCode = 1,
                maxTemperatureC = 31.0,
                minTemperatureC = 24.0,
                precipitationProbabilityPercent = 10,
                sunrise = "2026-12-18T05:03",
                sunset = "2026-12-18T17:55",
                uvIndexMax = 9.1
            )
        ),
        timezone = "America/Sao_Paulo",
        hourly = listOf(
            HourlyForecast(
                time = "2026-12-18T11:00",
                temperatureC = 29.0,
                weatherCode = 61,
                precipitationProbabilityPercent = 40,
                isDay = true,
                precipitationMm = 1.2
            )
        )
    )

    private fun repository(cacheTtlMs: Long = WeatherRepository.DEFAULT_CACHE_TTL_MS) =
        WeatherRepository(FakeSharedPreferences(), FakeForecastCacheDao(), cacheTtlMs = cacheTtlMs)

    @Test
    fun saveAndReadCachedReportRoundTrips() = runBlocking {
        val repo = repository()

        repo.saveCachedReport(sampleReport(), null, "celsius", "kmh")

        val cached = repo.cachedReport()
        assertNotNull(cached)
        assertEquals("São Paulo", cached!!.report.place.name)
        assertEquals(30.0, cached.report.current.temperatureC, 0.001)
        assertEquals(1, cached.report.daily.size)
        assertEquals("America/Sao_Paulo", cached.report.timezone)
    }

    @Test
    fun cachedReportRoundTripsUvAndHourlyPrecipitation() = runBlocking {
        val repo = repository()

        repo.saveCachedReport(sampleReport(), null, "celsius", "kmh")

        val cached = repo.cachedReport()
        assertNotNull(cached)
        assertEquals(8.4, cached!!.report.current.uvIndex, 0.001)
        assertEquals(9.1, cached.report.daily[0].uvIndexMax, 0.001)
        assertEquals(1, cached.report.hourly.size)
        assertEquals(1.2, cached.report.hourly[0].precipitationMm, 0.001)
    }

    @Test
    fun cachedReportWithMatchingUnitsHits() = runBlocking {
        val repo = repository()
        repo.saveCachedReport(sampleReport(), null, "celsius", "kmh")

        assertNotNull(repo.cachedReport("celsius", "kmh"))
    }

    @Test
    fun cachedReportWithDifferentTempUnitMisses() = runBlocking {
        val repo = repository()
        repo.saveCachedReport(sampleReport(), null, "celsius", "kmh")

        assertNull(repo.cachedReport("fahrenheit", "kmh"))
    }

    @Test
    fun cachedReportWithDifferentWindUnitMisses() = runBlocking {
        val repo = repository()
        repo.saveCachedReport(sampleReport(), null, "celsius", "kmh")

        assertNull(repo.cachedReport("celsius", "mph"))
    }

    @Test
    fun cachedReportDoesNotInvalidateWhenUnitsUnspecified() = runBlocking {
        val repo = repository()
        repo.saveCachedReport(sampleReport(), null, "celsius", "kmh")

        assertNotNull(repo.cachedReport(null, null))
    }

    @Test
    fun legacyCacheWithoutUnitsStillReadable() = runBlocking {
        val repo = repository()
        // Save without units (as an older version would), then read with units specified.
        repo.saveCachedReport(sampleReport(), null)

        assertNotNull(repo.cachedReport("celsius", "kmh"))
    }

    @Test
    fun invalidateCacheClearsForecastButKeepsLastPlace() = runBlocking {
        val repo = repository()
        repo.saveCachedReport(sampleReport(), null, "celsius", "kmh")
        repo.saveLastPlace(samplePlace())

        repo.invalidateCache()

        assertNull(repo.cachedReport())
        assertNotNull(repo.lastPlace())
    }

    @Test
    fun saveAndReadLastPlaceRoundTrips() = runBlocking {
        val repo = repository()

        repo.saveLastPlace(samplePlace())

        val last = repo.lastPlace()
        assertNotNull(last)
        assertEquals("São Paulo", last!!.name)
        assertEquals(-23.55, last.latitude, 0.001)
        assertEquals(-46.63, last.longitude, 0.001)
    }

    @Test
    fun cachedReportExpiresAfterTtl() = runBlocking {
        val repo = repository(cacheTtlMs = -1)
        repo.saveCachedReport(sampleReport(), null, "celsius", "kmh")

        assertNull(repo.cachedReport())
    }
}