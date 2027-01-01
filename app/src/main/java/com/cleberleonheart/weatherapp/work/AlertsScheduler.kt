package com.cleberleonheart.weatherapp.work

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.cleberleonheart.weatherapp.settings.AppSettings
import com.cleberleonheart.weatherapp.work.MorningSummaryWorker
import com.cleberleonheart.weatherapp.work.RainTimeWorker
import java.util.Calendar
import java.util.concurrent.TimeUnit

object AlertsScheduler {

    private const val WORK_NAME = "weather_alerts_periodic"
    private const val MORNING_SUMMARY_NAME = "weather_morning_summary"
    private const val RAIN_TIME_NAME = "weather_rain_at_time"

    fun schedulePeriodicCheck(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = PeriodicWorkRequestBuilder<WeatherAlertsWorker>(3, TimeUnit.HOURS)
            .setConstraints(constraints)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    /** Agenda o resumo matinal no horário selecionado (re-agendado a cada abertura do app). */
    fun scheduleMorningSummary(context: Context) {
        val hour = AppSettings.morningSummaryHour.value
        if (!AppSettings.morningSummary.value) {
            cancelMorningSummary(context)
            return
        }
        val delay = millisUntilNextHour(hour)
        val request = OneTimeWorkRequestBuilder<MorningSummaryWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            MORNING_SUMMARY_NAME,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun cancelMorningSummary(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(MORNING_SUMMARY_NAME)
    }

    /** Agenda o alerta de chuva no horário escolhido pelo usuário (re-agendado a cada abertura). */
    fun scheduleRainAtTime(context: Context) {
        val hour = AppSettings.rainTimeHour.value
        if (hour < 0) {
            cancelRainAtTime(context)
            return
        }
        val delay = millisUntilNextHour(hour)
        val request = OneTimeWorkRequestBuilder<RainTimeWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            RAIN_TIME_NAME,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun cancelRainAtTime(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(RAIN_TIME_NAME)
    }

    /** Millis até a próxima ocorrência do [hour] no fuso do dispositivo. */
    private fun millisUntilNextHour(hour: Int): Long {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance()
        target.set(Calendar.HOUR_OF_DAY, hour)
        target.set(Calendar.MINUTE, 0)
        target.set(Calendar.SECOND, 0)
        target.set(Calendar.MILLISECOND, 0)
        if (target.timeInMillis <= now.timeInMillis) {
            target.add(Calendar.DAY_OF_YEAR, 1)
        }
        return target.timeInMillis - now.timeInMillis
    }
}
