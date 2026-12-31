package com.cleberleonheart.weatherapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.cleberleonheart.weatherapp.l10n.LocalStrings
import com.cleberleonheart.weatherapp.l10n.L10n
import com.cleberleonheart.weatherapp.settings.AppSettings
import com.cleberleonheart.weatherapp.ui.WeatherApp
import com.cleberleonheart.weatherapp.ui.theme.WeatherAppTheme
import com.cleberleonheart.weatherapp.update.AppUpdater
import com.cleberleonheart.weatherapp.work.AlertsScheduler
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppSettings.init(this)
        AppUpdater.cleanup(this)
        AlertsScheduler.schedulePeriodicCheck(this)
        setContent {
            val themeMode by AppSettings.themeMode.collectAsState()
            val language by AppSettings.language.collectAsState()
            CompositionLocalProvider(LocalStrings provides L10n.strings(language)) {
                WeatherAppTheme(themeMode) {
                    WeatherApp()
                }
            }
        }
    }
}