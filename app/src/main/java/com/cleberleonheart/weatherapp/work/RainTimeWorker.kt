package com.cleberleonheart.weatherapp.work

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.cleberleonheart.weatherapp.data.WeatherReport
import com.cleberleonheart.weatherapp.data.WeatherRepository
import com.cleberleonheart.weatherapp.l10n.L10n
import com.cleberleonheart.weatherapp.settings.AppSettings
import com.cleberleonheart.weatherapp.settings.DailyAlert
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@HiltWorker
class RainTimeWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val repository: WeatherRepository
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            AppSettings.init(applicationContext)
            val hour = AppSettings.rainTimeHour.value
            if (hour < 0) return@withContext Result.success()
            AlertsScheduler.scheduleRainAtTime(applicationContext)
            if (AppSettings.hasNotifiedDaily(DailyAlert.RAIN_TIME)) return@withContext Result.success()
            val place = repository.lastPlace() ?: return@withContext Result.success()
            val temperatureUnit = AppSettings.tempUnit.value.apiParam
            val windSpeedUnit = AppSettings.windUnit.value.apiParam
            val report: WeatherReport = runCatching {
                repository.cachedReport(temperatureUnit, windSpeedUnit)?.report
            }.getOrNull()
                ?: repository.loadReport(place, temperatureUnit, windSpeedUnit)
            val todayPrefix = report.daily.firstOrNull()?.date ?: return@withContext Result.success()
            val target = report.hourly.firstOrNull {
                it.time.length >= 13 &&
                    it.time.startsWith(todayPrefix) &&
                    it.time.substring(11, 13).toIntOrNull() == hour
            }
            val probability = target?.precipitationProbabilityPercent ?: 0
            if (probability < 50) return@withContext Result.success()
            val strings = L10n.strings(AppSettings.language.value)
            val placeName = report.place.displayName.ifBlank { strings.myLocation }
            com.cleberleonheart.weatherapp.notifications.WeatherNotifier.notify(
                applicationContext,
                strings.rainTimeTitle,
                strings.rainTimeMessage.format(hour, probability, placeName)
            )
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
