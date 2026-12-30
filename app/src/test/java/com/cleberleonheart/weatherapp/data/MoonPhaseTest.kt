package com.cleberleonheart.weatherapp.data

import com.cleberleonheart.weatherapp.l10n.L10n
import com.cleberleonheart.weatherapp.settings.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class MoonPhaseTest {

    private fun utcMillis(year: Int, month: Int, day: Int, hour: Int = 0, minute: Int = 0): Long {
        val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        calendar.clear()
        calendar.set(year, month - 1, day, hour, minute, 0)
        return calendar.timeInMillis
    }

    @Test
    fun referenceNewMoonIsNew() {
        // 2000-01-06 18:14 UTC is the reference new moon used by the algorithm.
        val state = MoonPhase.at(utcMillis(2000, 1, 6, 18, 14))

        assertEquals(MoonPhase.Phase.NEW, state.phase)
        assertTrue(state.illumination < 0.01)
    }

    @Test
    fun twoWeeksLaterIsFullMoon() {
        val state = MoonPhase.at(utcMillis(2000, 1, 21, 12, 0))

        assertEquals(MoonPhase.Phase.FULL, state.phase)
        assertTrue(state.illumination > 0.99)
    }

    @Test
    fun firstQuarterAroundDaySeven() {
        val state = MoonPhase.at(utcMillis(2000, 1, 14, 0, 0))

        assertEquals(MoonPhase.Phase.FIRST_QUARTER, state.phase)
        assertTrue(state.illumination in 0.4..0.6)
    }

    @Test
    fun lastQuarterAroundDayTwentyTwo() {
        val state = MoonPhase.at(utcMillis(2000, 1, 28, 0, 0))

        assertEquals(MoonPhase.Phase.LAST_QUARTER, state.phase)
        assertTrue(state.illumination in 0.4..0.6)
    }

    @Test
    fun waxingCrescentBeforeFirstQuarter() {
        val state = MoonPhase.at(utcMillis(2000, 1, 10, 0, 0))

        assertEquals(MoonPhase.Phase.WAXING_CRESCENT, state.phase)
        assertTrue(state.fraction in 0.0..0.25)
    }

    @Test
    fun waningGibbousBetweenFullAndLastQuarter() {
        val state = MoonPhase.at(utcMillis(2000, 1, 24, 12, 0))

        assertEquals(MoonPhase.Phase.WANING_GIBBOUS, state.phase)
        assertTrue(state.fraction in 0.5..0.75)
    }

    @Test
    fun waningCrescentBeforeNextNewMoon() {
        val state = MoonPhase.at(utcMillis(2000, 1, 31, 12, 0))

        assertEquals(MoonPhase.Phase.WANING_CRESCENT, state.phase)
        assertTrue(state.fraction in 0.75..1.0)
    }

    @Test
    fun cycleRepeatsAfterSynodicMonth() {
        val start = utcMillis(2000, 1, 6, 18, 14)
        val oneCycleLater = start + (MoonPhase.SYNODIC_MONTH_DAYS * 86_400_000L).toLong()

        val first = MoonPhase.at(start)
        val second = MoonPhase.at(oneCycleLater)

        assertEquals(first.phase, second.phase)
        assertEquals(first.illumination, second.illumination, 0.01)
    }

    @Test
    fun illuminationGrowsFromNewToFull() {
        val newMoon = MoonPhase.at(utcMillis(2000, 1, 6, 18, 14))
        val quarter = MoonPhase.at(utcMillis(2000, 1, 14, 0, 0))
        val full = MoonPhase.at(utcMillis(2000, 1, 21, 12, 0))

        assertTrue(newMoon.illumination < quarter.illumination)
        assertTrue(quarter.illumination < full.illumination)
    }

    @Test
    fun moonPhaseNamesAreLocalized() {
        val pt = L10n.strings(AppLanguage.PT)
        assertEquals("Lua cheia", pt.moonPhases.nameFor(MoonPhase.Phase.FULL))
        assertEquals("Quarto crescente", pt.moonPhases.nameFor(MoonPhase.Phase.FIRST_QUARTER))
        val en = L10n.strings(AppLanguage.EN)
        assertEquals("Full moon", en.moonPhases.nameFor(MoonPhase.Phase.FULL))
        val es = L10n.strings(AppLanguage.ES)
        assertEquals("Luna llena", es.moonPhases.nameFor(MoonPhase.Phase.FULL))
    }

    @Test
    fun uvLevelsAreLocalized() {
        val pt = L10n.strings(AppLanguage.PT)
        assertEquals("Baixo", pt.uvDescriptions.forIndex(1.5))
        assertEquals("Moderado", pt.uvDescriptions.forIndex(4.0))
        assertEquals("Alto", pt.uvDescriptions.forIndex(7.0))
        assertEquals("Muito alto", pt.uvDescriptions.forIndex(9.0))
        assertEquals("Extremo", pt.uvDescriptions.forIndex(12.0))
        val en = L10n.strings(AppLanguage.EN)
        assertEquals("Very high", en.uvDescriptions.forIndex(9.0))
    }
}