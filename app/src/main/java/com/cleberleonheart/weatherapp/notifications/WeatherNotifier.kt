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
import com.cleberleonheart.weatherapp.l10n.L10n
import com.cleberleonheart.weatherapp.l10n.Strings
import com.cleberleonheart.weatherapp.settings.AppSettings

object WeatherNotifier {

    private const val CHANNEL_ID = "alertas_clima"
    private const val INMET_CHANNEL_ID = "alertas_inmet"
    private const val SUMMARY_CHANNEL_ID = "resumo_clima"

    // Notification channels are immutable once created, so they are built a single time per
    // process instead of on every notification.
    @Volatile
    private var channelsReady = false

    fun notify(context: Context, title: String, message: String) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        ensureChannels(manager)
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
        ensureChannels(manager)
        val high = alert.severity == InmetSeverity.PERIGO ||
            alert.severity == InmetSeverity.GRANDE_PERIGO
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
        manager.notify(inmetNotificationId(alert), notification)
    }

    /**
     * Daily weather summary. A fixed notification id makes a new day's summary replace the
     * previous one instead of stacking up.
     */
    fun notifyMorningSummary(context: Context, title: String, message: String) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        ensureChannels(manager)
        val notification = NotificationCompat.Builder(context, SUMMARY_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setContentIntent(mainActivityIntent(context))
            .setAutoCancel(true)
            .build()
        manager.notify(1001, notification)
    }

    /**
     * Builds the notification channels once with fixed settings. The INMET channel uses HIGH
     * importance because INMET avisos are official severe-weather warnings that must not be
     * silently downgraded; the previous code passed a severity-dependent importance on every call,
     * but a channel's importance is locked at first creation, so the first alert decided it. Users
     * can still fine-tune the channel from system settings.
     */
    private fun ensureChannels(manager: NotificationManager) {
        if (channelsReady || Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            channelsReady = true
            return
        }
        val strings = L10n.strings(AppSettings.language.value)
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                "Alertas de clima",
                NotificationManager.IMPORTANCE_DEFAULT
            )
        )
        manager.createNotificationChannel(
            NotificationChannel(
                INMET_CHANNEL_ID,
                strings.inmet.channelName,
                NotificationManager.IMPORTANCE_HIGH
            )
        )
        manager.createNotificationChannel(
            NotificationChannel(
                SUMMARY_CHANNEL_ID,
                strings.morningSummaryChannelName,
                NotificationManager.IMPORTANCE_DEFAULT
            )
        )
        channelsReady = true
    }

    /**
     * Stable notification id derived from the alert id and sequence, so re-notifying the same
     * alert replaces it instead of stacking, and distinct alerts do not collide the way a bare
     * [Long.hashCode] could.
     */
    private fun inmetNotificationId(alert: InmetAlert): Int {
        val combined = alert.id * 100_003L + alert.sequence.toLong()
        return (combined % Int.MAX_VALUE).toInt()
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
