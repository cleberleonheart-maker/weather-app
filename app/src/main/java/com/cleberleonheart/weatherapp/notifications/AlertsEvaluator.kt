package com.cleberleonheart.weatherapp.notifications

import android.content.Context
import com.cleberleonheart.weatherapp.data.AirQuality
import com.cleberleonheart.weatherapp.data.InmetAlert
import com.cleberleonheart.weatherapp.data.InmetParser
import com.cleberleonheart.weatherapp.data.NowcastSlice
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

    /** Notifica qualidade do ar uma vez por dia por nível de severidade. */
    fun evaluateAirQuality(context: Context, airQuality: AirQuality?) {
        if (airQuality == null || !AppSettings.airQualityAlerts.value) return
        if (!AppSettings.airQualityAlerts.value) return
        val bandKey = airQualityBandKey(airQuality.europeanAqi) ?: return
        val dedupeKey = "${todayKey()}:$bandKey"
        if (AppSettings.lastAirAlertKey() == dedupeKey) return
        val strings = L10n.strings(AppSettings.language.value)
        WeatherNotifier.notify(
            context,
            strings.airQualityAlertTitle,
            strings.airQualityAlertMessage.format(
                strings.airQualityDescriptions.forAqi(airQuality.europeanAqi),
                airQuality.pm25.roundToInt(),
                airQuality.usAqi
            )
        )
        AppSettings.markAirAlertNotified(dedupeKey)
    }

    /** Alerta quando há previsão de chuva nas próximas duas horas (cooldown de 3 horas). */
    fun evaluateImminentRain(
        context: Context,
        placeName: String,
        nowcast: List<NowcastSlice>
    ) {
        if (!AppSettings.imminentRain.value || nowcast.isEmpty()) return
        val window = nowcast.take(8) // ~2 horas a intervalos de 15 min
        val rainy = window.filter { it.precipitationMm >= 0.2 || it.precipitationProbabilityPercent >= 60 }
        if (rainy.isEmpty()) return
        if (!AppSettings.shouldNotifyImminentRain(System.currentTimeMillis(), 3 * 60 * 60 * 1000L)) return
        val strings = L10n.strings(AppSettings.language.value)
        WeatherNotifier.notify(
            context,
            strings.imminentRainTitle,
            strings.imminentRainMessage.format(placeName)
        )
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

    private fun airQualityBandKey(europeanAqi: Int): String? = when {
        europeanAqi >= 101 -> "veryPoor"
        europeanAqi >= 76 -> "weak"
        else -> null
    }

    private fun todayKey(): String =
        java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
}
