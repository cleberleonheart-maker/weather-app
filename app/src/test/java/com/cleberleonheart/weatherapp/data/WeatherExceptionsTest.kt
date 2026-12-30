package com.cleberleonheart.weatherapp.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WeatherExceptionsTest {

    @Test
    fun networkExceptionDefaultsToRetryable() {
        val error = NetworkException("boom")
        assertTrue(error.retryable)
    }

    @Test
    fun networkExceptionCanBeNonRetryable() {
        val error = NetworkException("client error", retryable = false)
        assertFalse(error.retryable)
    }

    @Test
    fun parseExceptionCarriesMessage() {
        val error: WeatherDataException = ParseException("bad payload")
        assertEquals("bad payload", error.message)
    }
}
