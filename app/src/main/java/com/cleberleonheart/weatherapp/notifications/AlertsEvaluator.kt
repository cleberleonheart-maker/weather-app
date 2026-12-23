package com.cleberleonheart.weatherapp.notifications

import android.content.Context
import com.cleberleonheart.weatherapp.data.InmetAlert
import com.cleberleonheart.weatherapp.data.InmetParser
import com.cleberleonheart.weatherapp.data.WeatherReport
import com.cleberleonheart.weatherapp.l10n.L10n
import com.cleberleonheart.weatherapp.settings.AppSettings
import com.cleberleonheart.weatherapp.settings.DailyAlert
import com.cleberleonheart.weatherapp.settings.TempUnit
import kotlin.math.roundToInt

object AlertsEvaluator {

    fun evaluate(context: Context, report: WeatherReport, inmetAlerts: List<InmetAlert>) {
        evaluateRainAndTemp(context, report)
        evaluateInmet(context, inmetAlerts)
    }

    private fun evaluateRainAndTemp(context: Context, report: WeatherReport) {
        val strings = L10n.strings(AppSettings.language.value)
        val today = report.daily.firstOrNull() ?: return
        val placeName = report.place.displayName.ifBlank { strings.myLocation }
        if (
            AppSettings.rainAlerts.value &&
            today.precipitationProbabilityPercent >= 60 &&
            AppSettings.shouldNotifyDaily(DailyAlert.RAIN)
        ) {
            WeatherNotifier.notify(
                context,
                strings.rainAlertTitle,
                strings.rainAlertMessage.format(today.precipitationProbabilityPercent, placeName)
            )
        }
        if (AppSettings.tempAlerts.value) {
            val fahrenheit = AppSettings.tempUnit.value == TempUnit.FAHRENHEIT
            val hotThreshold = if (fahrenheit) 95.0 else 35.0
            val coldThreshold = if (fahrenheit) 41.0 else 5.0
            if (
                today.maxTemperatureC >= hotThreshold &&
                AppSettings.shouldNotifyDaily(DailyAlert.HEAT)
            ) {
                WeatherNotifier.notify(
                    context,
                    strings.extremeHeatTitle,
                    strings.extremeHeatMessage.format(today.maxTemperatureC.roundToInt(), placeName)
                )
            }
            if (
                today.minTemperatureC <= coldThreshold &&
                AppSettings.shouldNotifyDaily(DailyAlert.COLD)
            ) {
                WeatherNotifier.notify(
                    context,
                    strings.extremeColdTitle,
                    strings.extremeColdMessage.format(today.minTemperatureC.roundToInt(), placeName)
                )
            }
        }
    }

    private fun evaluateInmet(context: Context, inmetAlerts: List<InmetAlert>) {
        if (!AppSettings.inmetAlerts.value) return
        val storms = inmetAlerts.filter { InmetParser.isStormEvent(it.event) }
        if (storms.isEmpty()) return
        val activeKeys = inmetAlerts.map { "${it.id}:${it.sequence}" }.toSet()
        val fresh = storms.filterNot { AppSettings.isInmetNotified(it) }
        if (fresh.isEmpty()) {
            AppSettings.markInmetNotified(emptyList(), activeKeys)
            return
        }
        val strings = L10n.strings(AppSettings.language.value)
        fresh.sortedWith(
            compareByDescending<InmetAlert> { it.severity.rank }.thenBy { it.start }
        ).take(3).forEach { alert ->
            WeatherNotifier.notifyInmet(context, alert, strings)
        }
        AppSettings.markInmetNotified(fresh, activeKeys)
    }
}