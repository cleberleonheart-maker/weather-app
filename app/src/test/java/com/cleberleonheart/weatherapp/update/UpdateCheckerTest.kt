package com.cleberleonheart.weatherapp.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateCheckerTest {

    @Test
    fun parseVersionHandlesVPrefixAndPlain() {
        assertEquals(listOf(1, 1, 0), parseVersion("v1.1.0"))
        assertEquals(listOf(1, 0, 0), parseVersion("1.0.0"))
        assertEquals(listOf(1, 2), parseVersion("v1.2"))
    }

    @Test
    fun parseVersionStripsPreReleaseSuffixes() {
        assertEquals(listOf(2, 0, 0), parseVersion("v2.0.0-beta1"))
        assertEquals(listOf(1, 0, 0), parseVersion("v1.0.0-rc"))
    }

    @Test
    fun parseVersionIgnoresNonNumeric() {
        assertEquals(emptyList<Int>(), parseVersion("abc"))
        assertEquals(emptyList<Int>(), parseVersion(""))
    }

    @Test
    fun compareVersionsOrdersNewerHigher() {
        assertTrue(compareVersions(parseVersion("v1.2.0"), parseVersion("v1.1.0")) > 0)
        assertTrue(compareVersions(parseVersion("v1.0.0"), parseVersion("v1.0.1")) < 0)
        assertEquals(0, compareVersions(parseVersion("v1.1.0"), parseVersion("1.1.0")))
    }

    @Test
    fun compareVersionsHandlesDifferentLengthsAndDoubleDigits() {
        assertTrue(compareVersions(parseVersion("v1.10.0"), parseVersion("v1.9.0")) > 0)
        assertTrue(compareVersions(parseVersion("v2"), parseVersion("v1.9.9")) > 0)
        assertEquals(0, compareVersions(parseVersion("v1.1"), parseVersion("v1.1.0")))
    }
}