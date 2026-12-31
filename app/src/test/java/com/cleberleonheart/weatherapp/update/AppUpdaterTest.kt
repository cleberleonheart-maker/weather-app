package com.cleberleonheart.weatherapp.update

import org.junit.Assert.assertEquals
import org.junit.Test

class AppUpdaterTest {

    @Test
    fun progressFractionComputesRatio() {
        assertEquals(0.5f, AppUpdater.progressFraction(50, 100), 0.0001f)
        assertEquals(0f, AppUpdater.progressFraction(0, 100), 0.0001f)
        assertEquals(1f, AppUpdater.progressFraction(100, 100), 0.0001f)
    }

    @Test
    fun progressFractionClampsOutOfRange() {
        assertEquals(1f, AppUpdater.progressFraction(150, 100), 0.0001f)
        assertEquals(0f, AppUpdater.progressFraction(-10, 100), 0.0001f)
    }

    @Test
    fun progressFractionHandlesUnknownTotal() {
        assertEquals(0f, AppUpdater.progressFraction(10, 0), 0.0001f)
        assertEquals(0f, AppUpdater.progressFraction(10, -5), 0.0001f)
    }
}