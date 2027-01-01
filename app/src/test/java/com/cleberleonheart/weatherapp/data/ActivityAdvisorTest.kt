package com.cleberleonheart.weatherapp.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ActivityAdvisorTest {

    private fun current(
        temperatureC: Double = 25.0,
        apparentTemperatureC: Double = 25.0,
        humidityPercent: Int = 50,
        precipitationMm: Double = 0.0,
        windSpeedKmh: Double = 10.0,
        windDirectionDegrees: Int = 90,
        weatherCode: Int = 1,
        isDay: Boolean = true,
        uvIndex: Double = 5.0
    ) = CurrentWeather(
        time = "2026-12-18T10:30",
        temperatureC = temperatureC,
        apparentTemperatureC = apparentTemperatureC,
        humidityPercent = humidityPercent,
        precipitationMm = precipitationMm,
        windSpeedKmh = windSpeedKmh,
        windDirectionDegrees = windDirectionDegrees,
        weatherCode = weatherCode,
        isDay = isDay,
        uvIndex = uvIndex
    )

    private fun daily(
        maxTemperatureC: Double = 26.0,
        minTemperatureC: Double = 18.0,
        precipitationProbabilityPercent: Int = 10,
        uvIndexMax: Double = 5.0
    ) = DailyForecast(
        date = "2026-12-18",
        weatherCode = 1,
        maxTemperatureC = maxTemperatureC,
        minTemperatureC = minTemperatureC,
        precipitationProbabilityPercent = precipitationProbabilityPercent,
        sunrise = "2026-12-18T05:03",
        sunset = "2026-12-18T17:55",
        uvIndexMax = uvIndexMax
    )

    private fun hourly(
        temperatureC: Double = 25.0,
        precipitationProbabilityPercent: Int = 10,
        precipitationMm: Double = 0.0,
        isDay: Boolean = true
    ) = HourlyForecast(
        time = "2026-12-18T11:00",
        temperatureC = temperatureC,
        weatherCode = 1,
        precipitationProbabilityPercent = precipitationProbabilityPercent,
        isDay = isDay,
        precipitationMm = precipitationMm
    )

    private fun report(
        maxTemperatureC: Double = 26.0,
        minTemperatureC: Double = 18.0,
        precipitationProbabilityPercent: Int = 10,
        uvIndexMax: Double = 5.0,
        humidityPercent: Int = 50,
        windSpeedKmh: Double = 10.0,
        hourlyPrecipitationProbabilityPercent: Int = 10,
        hourlyPrecipitationMm: Double = 0.0,
        hourlyTemperatureC: Double = 25.0
    ) = WeatherReport(
        place = Place(1, "Recife", "Pernambuco", "Brasil", -8.05, -34.88),
        timezone = "America/Recife",
        current = current(
            humidityPercent = humidityPercent,
            windSpeedKmh = windSpeedKmh
        ),
        daily = listOf(
            daily(maxTemperatureC, minTemperatureC, precipitationProbabilityPercent, uvIndexMax)
        ),
        hourly = listOf(
            hourly(hourlyTemperatureC, hourlyPrecipitationProbabilityPercent, hourlyPrecipitationMm)
        )
    )

    private fun air(europeanAqi: Int = 30) = AirQuality(europeanAqi, 40, 8.0, 12.0, 40.0)

    @Test
    fun stayIndoorsWhenVeryHot() {
        assertEquals(
            listOf(ActivitySuggestion.STAY_INDOORS, ActivitySuggestion.LAUNDRY, ActivitySuggestion.CAR_WASH),
            ActivityAdvisor.suggestions(report(maxTemperatureC = 38.0), air())
        )
    }

    @Test
    fun stayIndoorsWhenVeryBadAir() {
        assertEquals(
            listOf(ActivitySuggestion.STAY_INDOORS, ActivitySuggestion.LAUNDRY, ActivitySuggestion.CAR_WASH),
            ActivityAdvisor.suggestions(report(), air(110))
        )
    }

    @Test
    fun dressWarmWhenCold() {
        assertEquals(
            listOf(ActivitySuggestion.DRESS_WARM, ActivitySuggestion.RUN, ActivitySuggestion.LAUNDRY),
            ActivityAdvisor.suggestions(report(minTemperatureC = 5.0), air())
        )
    }

    @Test
    fun umbrellaWhenRainLikely() {
        assertEquals(listOf(ActivitySuggestion.UMBRELLA),
            ActivityAdvisor.suggestions(report(precipitationProbabilityPercent = 60), air()))
    }

    @Test
    fun sunscreenWhenHighUv() {
        assertEquals(
            listOf(ActivitySuggestion.SUNSCREEN, ActivitySuggestion.RUN, ActivitySuggestion.LAUNDRY),
            ActivityAdvisor.suggestions(report(uvIndexMax = 6.0), air())
        )
    }

    @Test
    fun runWhenConditionsAreGood() {
        assertEquals(
            listOf(ActivitySuggestion.RUN, ActivitySuggestion.LAUNDRY, ActivitySuggestion.CAR_WASH),
            ActivityAdvisor.suggestions(report(hourlyPrecipitationProbabilityPercent = 5), air())
        )
    }

    @Test
    fun laundrySkippedWhenTooHumid() {
        assertEquals(
            listOf(ActivitySuggestion.RUN, ActivitySuggestion.CAR_WASH),
            ActivityAdvisor.suggestions(report(humidityPercent = 70), air())
        )
    }

    @Test
    fun carWashWhenNextTwoDaysAreDry() {
        val r = report(precipitationProbabilityPercent = 10)
        val withTomorrow = WeatherReport(
            place = r.place,
            timezone = r.timezone,
            current = r.current,
            daily = listOf(
                r.daily.first(),
                DailyForecast(
                    date = "2026-12-19",
                    weatherCode = 1,
                    maxTemperatureC = 27.0,
                    minTemperatureC = 19.0,
                    precipitationProbabilityPercent = 20,
                    sunrise = "2026-12-19T05:03",
                    sunset = "2026-12-19T17:55",
                    uvIndexMax = 5.0
                )
            ),
            hourly = r.hourly
        )
        assertEquals(
            listOf(ActivitySuggestion.RUN, ActivitySuggestion.LAUNDRY, ActivitySuggestion.CAR_WASH),
            ActivityAdvisor.suggestions(withTomorrow, air())
        )
    }

    @Test
    fun mosquitoRiskWhenWarmHumidAndRainPossible() {
        assertEquals(
            listOf(ActivitySuggestion.RUN, ActivitySuggestion.CAR_WASH, ActivitySuggestion.MOSQUITO_RISK),
            ActivityAdvisor.suggestions(
                report(maxTemperatureC = 26.0, precipitationProbabilityPercent = 30, humidityPercent = 80),
                air(),
                maxSuggestions = 3
            )
        )
    }

    @Test
    fun limitsToThreeSuggestionsInPriorityOrder() {
        val r = report(
            maxTemperatureC = 38.0,
            minTemperatureC = 5.0,
            precipitationProbabilityPercent = 60,
            uvIndexMax = 6.0
        )
        assertEquals(
            listOf(ActivitySuggestion.STAY_INDOORS, ActivitySuggestion.DRESS_WARM, ActivitySuggestion.UMBRELLA),
            ActivityAdvisor.suggestions(r, air())
        )
    }

    @Test
    fun normalDayReturnsSuggestions() {
        assertEquals(
            listOf(ActivitySuggestion.RUN, ActivitySuggestion.LAUNDRY, ActivitySuggestion.CAR_WASH),
            ActivityAdvisor.suggestions(report(), air())
        )
    }
}
