package com.cleberleonheart.weatherapp.work

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.cleberleonheart.weatherapp.data.WeatherRepository
import com.cleberleonheart.weatherapp.notifications.AlertsEvaluator
import com.cleberleonheart.weatherapp.settings.AppSettings
import com.cleberleonheart.weatherapp.widget.WeatherWidgetProvider

import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@HiltWorker
class WeatherAlertsWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val repository: WeatherRepository
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            AppSettings.init(applicationContext)
            val place = repository.lastPlace() ?: return@withContext Result.success()
            val temperatureUnit = AppSettings.tempUnit.value.apiParam
            val windSpeedUnit = AppSettings.windUnit.value.apiParam
            val report = repository.loadReport(place, temperatureUnit, windSpeedUnit)
            val airQuality = repository.loadAirQuality(place)
            val inmetAlerts = repository.loadInmetAlerts()
                .filter { it.covers(place.latitude, place.longitude) }
            repository.saveCachedReport(report, airQuality, temperatureUnit, windSpeedUnit)
            val nowcast = runCatching { repository.getNowcast(place) }.getOrDefault(emptyList())
            runCatching { WeatherWidgetProvider.updateAll(applicationContext, repository) }
            AlertsEvaluator.evaluate(applicationContext, report, inmetAlerts)
            AlertsEvaluator.evaluateAirQuality(applicationContext, airQuality)
            AlertsEvaluator.evaluateImminentRain(applicationContext, place.displayName, nowcast)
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