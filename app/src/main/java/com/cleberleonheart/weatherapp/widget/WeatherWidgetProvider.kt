package com.cleberleonheart.weatherapp.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.cleberleonheart.weatherapp.MainActivity
import com.cleberleonheart.weatherapp.R
import com.cleberleonheart.weatherapp.data.CachedWeather
import com.cleberleonheart.weatherapp.data.WeatherRepository
import com.cleberleonheart.weatherapp.l10n.L10n
import com.cleberleonheart.weatherapp.settings.AppSettings
import kotlin.math.roundToInt

class WeatherWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        updateAll(context, appWidgetIds)
    }

    companion object {

        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context) ?: return
            val ids = manager.getAppWidgetIds(
                ComponentName(context, WeatherWidgetProvider::class.java)
            )
            if (ids.isNotEmpty()) {
                updateAll(context, ids)
            }
        }

        fun updateAll(context: Context, appWidgetIds: IntArray) {
            val manager = AppWidgetManager.getInstance(context) ?: return
            AppSettings.init(context)
            val cached = runCatching {
                WeatherRepository(context).cachedReport(
                    AppSettings.tempUnit.value.apiParam,
                    AppSettings.windUnit.value.apiParam
                )
            }.getOrNull()
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_IMMUTABLE
            )
            appWidgetIds.forEach { appWidgetId ->
                val views = RemoteViews(context.packageName, R.layout.widget_weather)
                populate(views, cached)
                views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)
                manager.updateAppWidget(appWidgetId, views)
            }
        }

        private fun populate(views: RemoteViews, cached: CachedWeather?) {
            val strings = L10n.strings(AppSettings.language.value)
            if (cached == null) {
                views.setTextViewText(R.id.widget_location, strings.appTitle)
                views.setTextViewText(R.id.widget_temp, "--°")
                views.setTextViewText(R.id.widget_desc, " ")
                views.setTextViewText(R.id.widget_details, " ")
                return
            }
            val report = cached.report
            views.setTextViewText(
                R.id.widget_location,
                report.place.displayName.ifBlank { strings.myLocation }
            )
            views.setTextViewText(
                R.id.widget_temp,
                "${report.current.temperatureC.roundToInt()}°"
            )
            views.setTextViewText(
                R.id.widget_desc,
                strings.weather.forCode(report.current.weatherCode)
            )
            val details = buildString {
                append(strings.feelsLike.format(report.current.apparentTemperatureC.roundToInt()))
                val rain = report.daily.firstOrNull()?.precipitationProbabilityPercent
                if (rain != null && rain > 0) {
                    append(" · ")
                    append(strings.rainChance.format(rain))
                }
            }
            views.setTextViewText(R.id.widget_details, details)
            if (cached.savedAt > 0) {
                val updated = java.text.SimpleDateFormat("HH:mm", strings.locale)
                    .format(java.util.Date(cached.savedAt))
                views.setTextViewText(
                    R.id.widget_updated,
                    strings.updatedAt.format(updated)
                )
            }
        }
    }
}