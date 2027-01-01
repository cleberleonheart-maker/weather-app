package com.cleberleonheart.weatherapp.work

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.cleberleonheart.weatherapp.data.Place
import com.cleberleonheart.weatherapp.data.WeatherRepository
import com.cleberleonheart.weatherapp.l10n.L10n
import com.cleberleonheart.weatherapp.settings.AppSettings
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

@HiltWorker
class MorningSummaryWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val repository: WeatherRepository
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            AppSettings.init(applicationContext)
            AlertsScheduler.scheduleMorningSummary(applicationContext)
            val place = repository.lastPlace() ?: return@withContext Result.success()
            val temperatureUnit = AppSettings.tempUnit.value.apiParam
            val windSpeedUnit = AppSettings.windUnit.value.apiParam
            val report = repository.loadReport(place, temperatureUnit, windSpeedUnit)
            val today = report.daily.firstOrNull() ?: return@withContext Result.success()
            val strings = L10n.strings(AppSettings.language.value)
            val placeName = report.place.displayName.ifBlank { strings.myLocation }
            val message = strings.morningSummaryMessage.format(
                today.maxTemperatureC.roundToInt(),
                today.minTemperatureC.roundToInt(),
                today.precipitationProbabilityPercent,
                today.uvIndexMax.roundToInt(),
                report.current.windSpeedKmh.roundToInt(),
                AppSettings.windUnit.value.apiParam,
                placeName
            )
            com.cleberleonheart.weatherapp.notifications.WeatherNotifier.notifyMorningSummary(
                applicationContext,
                strings.morningSummaryTitle.format(placeName),
                message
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
