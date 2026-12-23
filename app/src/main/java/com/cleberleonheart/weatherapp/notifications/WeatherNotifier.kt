package com.cleberleonheart.weatherapp.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.cleberleonheart.weatherapp.MainActivity
import com.cleberleonheart.weatherapp.R
import com.cleberleonheart.weatherapp.data.InmetAlert
import com.cleberleonheart.weatherapp.data.InmetSeverity
import com.cleberleonheart.weatherapp.l10n.Strings

object WeatherNotifier {

    private const val CHANNEL_ID = "alertas_clima"
    private const val INMET_CHANNEL_ID = "alertas_inmet"

    fun notify(context: Context, title: String, message: String) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Alertas de clima",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            manager.createNotificationChannel(channel)
        }
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setContentIntent(mainActivityIntent(context))
            .setAutoCancel(true)
            .build()
        manager.notify(System.currentTimeMillis().toInt(), notification)
    }

    fun notifyInmet(context: Context, alert: InmetAlert, strings: Strings) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val high = alert.severity == InmetSeverity.PERIGO ||
            alert.severity == InmetSeverity.GRANDE_PERIGO
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                INMET_CHANNEL_ID,
                strings.inmet.channelName,
                if (high) {
                    NotificationManager.IMPORTANCE_HIGH
                } else {
                    NotificationManager.IMPORTANCE_DEFAULT
                }
            )
            manager.createNotificationChannel(channel)
        }
        val eventLabel = strings.inmet.eventName(alert.event)
        val title = "${strings.inmet.alertTitle} · $eventLabel"
        val body = alert.risks.firstOrNull() ?: strings.inmet.alertBody
        val fullText = buildString {
            append(body)
            if (alert.instructions.isNotEmpty()) {
                append("\n\n")
                append(strings.inmet.instructions)
                append(": ")
                append(alert.instructions.joinToString(" "))
            }
        }
        val notification = NotificationCompat.Builder(context, INMET_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(fullText))
            .setPriority(
                if (high) {
                    NotificationCompat.PRIORITY_HIGH
                } else {
                    NotificationCompat.PRIORITY_DEFAULT
                }
            )
            .setContentIntent(mainActivityIntent(context))
            .setAutoCancel(true)
            .build()
        manager.notify(alert.id.hashCode(), notification)
    }

    private fun mainActivityIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )
    }
}
