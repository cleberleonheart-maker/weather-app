package com.cleberleonheart.weatherapp.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.cleberleonheart.weatherapp.data.WeatherRepository
import com.cleberleonheart.weatherapp.notifications.AlertsEvaluator
import com.cleberleonheart.weatherapp.settings.AppSettings
import com.cleberleonheart.weatherapp.settings.TempUnit
import com.cleberleonheart.weatherapp.settings.WindUnit
import com.cleberleonheart.weatherapp.widget.WeatherWidgetProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WeatherAlertsWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            AppSettings.init(applicationContext)
            val repository = WeatherRepository(applicationContext)
            val place = repository.lastPlace() ?: return@withContext Result.success()
            val temperatureUnit = when (AppSettings.tempUnit.value) {
                TempUnit.CELSIUS -> "celsius"
                TempUnit.FAHRENHEIT -> "fahrenheit"
            }
            val windSpeedUnit = when (AppSettings.windUnit.value) {
                WindUnit.KMH -> "kmh"
                WindUnit.MPH -> "mph"
            }
            val report = repository.loadReport(place, temperatureUnit, windSpeedUnit)
            val airQuality = repository.loadAirQuality(place)
            val inmetAlerts = repository.loadInmetAlerts()
                .filter { it.covers(place.latitude, place.longitude) }
            repository.saveCachedReport(report, airQuality)
            runCatching { WeatherWidgetProvider.updateAll(applicationContext) }
            AlertsEvaluator.evaluate(applicationContext, report, inmetAlerts)
            Result.success()
        } catch (e: Exception) {
            if (runAttemptCount < 3) {
                Result.retry()
            } else {
                Result.failure()
            }
        }
    }
}