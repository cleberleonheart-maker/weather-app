package com.cleberleonheart.weatherapp.data

import kotlin.math.cos
import kotlin.math.floor

/**
 * Moon phase computed locally from the elapsed time since a reference new moon, so no extra
 * network call is needed. Accuracy is within a few hours of almanac values, which is plenty for
 * displaying the current phase name and illuminated fraction.
 */
object MoonPhase {

    /** Mean synodic month (new moon to new moon) in days. */
    const val SYNODIC_MONTH_DAYS = 29.53058867

    /** Julian day of the reference new moon: 2000-01-06 18:14 UTC. */
    private const val REFERENCE_JULIAN_DAY = 2451550.26

    /** Julian day of the Unix epoch (1970-01-01 00:00 UTC). */
    private const val EPOCH_JULIAN_DAY = 2440587.5

    private const val MILLIS_PER_DAY = 86_400_000.0

    enum class Phase {
        NEW,
        WAXING_CRESCENT,
        FIRST_QUARTER,
        WAXING_GIBBOUS,
        FULL,
        WANING_GIBBOUS,
        LAST_QUARTER,
        WANING_CRESCENT
    }

    data class State(
        /** Position within the synodic cycle: 0.0 = new moon, 0.5 = full moon. */
        val fraction: Double,
        val phase: Phase,
        /** Illuminated fraction of the disc, from 0.0 (new) to 1.0 (full). */
        val illumination: Double
    )

    fun at(epochMillis: Long): State {
        val julianDay = epochMillis / MILLIS_PER_DAY + EPOCH_JULIAN_DAY
        val age = (((julianDay - REFERENCE_JULIAN_DAY) % SYNODIC_MONTH_DAYS) +
            SYNODIC_MONTH_DAYS) % SYNODIC_MONTH_DAYS
        val fraction = age / SYNODIC_MONTH_DAYS
        val illumination = (1 - cos(2 * Math.PI * fraction)) / 2
        val phase = when (floor(fraction * 8 + 0.5).toInt() % 8) {
            0 -> Phase.NEW
            1 -> Phase.WAXING_CRESCENT
            2 -> Phase.FIRST_QUARTER
            3 -> Phase.WAXING_GIBBOUS
            4 -> Phase.FULL
            5 -> Phase.WANING_GIBBOUS
            6 -> Phase.LAST_QUARTER
            else -> Phase.WANING_CRESCENT
        }
        return State(fraction = fraction, phase = phase, illumination = illumination)
    }
}