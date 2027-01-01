package com.cleberleonheart.weatherapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.lifecycleScope
import com.cleberleonheart.weatherapp.data.FavoritesRepository
import com.cleberleonheart.weatherapp.data.Place
import com.cleberleonheart.weatherapp.settings.AppSettings
import com.cleberleonheart.weatherapp.ui.WeatherApp
import com.cleberleonheart.weatherapp.ui.theme.WeatherAppTheme
import com.cleberleonheart.weatherapp.update.AppUpdater
import com.cleberleonheart.weatherapp.work.AlertsScheduler
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

const val SHORTCUT_ACTION = "com.cleberleonheart.weatherapp.SHORTCUT_ACTION"
const val SHORTCUT_SEARCH = "search"
const val SHORTCUT_LOCATION = "location"
const val SHORTCUT_FAVORITE = "favorite"

private const val EXTRA_ID = "com.cleberleonheart.weatherapp.EXTRA_ID"
private const val EXTRA_LATITUDE = "com.cleberleonheart.weatherapp.EXTRA_LATITUDE"
private const val EXTRA_LONGITUDE = "com.cleberleonheart.weatherapp.EXTRA_LONGITUDE"
private const val EXTRA_NAME = "com.cleberleonheart.weatherapp.EXTRA_NAME"
private const val EXTRA_ADMIN = "com.cleberleonheart.weatherapp.EXTRA_ADMIN"
private const val EXTRA_COUNTRY = "com.cleberleonheart.weatherapp.EXTRA_COUNTRY"

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    @ApplicationContext
    lateinit var context: android.content.Context

    @Inject
    lateinit var favoritesRepository: FavoritesRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppSettings.init(this)
        AppUpdater.cleanup(this)
        AlertsScheduler.schedulePeriodicCheck(this)
        AlertsScheduler.scheduleMorningSummary(this)
        AlertsScheduler.scheduleRainAtTime(this)

        val shortcutAction = intent.getStringExtra(SHORTCUT_ACTION)
        val shortcutPlace = when (shortcutAction) {
            SHORTCUT_FAVORITE -> Place(
                id = intent.getLongExtra(EXTRA_ID, 0),
                name = intent.getStringExtra(EXTRA_NAME) ?: "",
                admin = intent.getStringExtra(EXTRA_ADMIN) ?: "",
                country = intent.getStringExtra(EXTRA_COUNTRY) ?: "",
                latitude = intent.getDoubleExtra(EXTRA_LATITUDE, 0.0),
                longitude = intent.getDoubleExtra(EXTRA_LONGITUDE, 0.0)
            )
            else -> null
        }

        updateDynamicShortcuts()

        setContent {
            WeatherAppTheme(AppSettings.themeMode.value) {
                WeatherApp(shortcutAction = shortcutAction, shortcutPlace = shortcutPlace)
            }
        }
    }

    private fun updateDynamicShortcuts() = lifecycleScope.launch {
        val shortcuts = withContext(Dispatchers.IO) {
            try {
                favoritesRepository.refresh()
                val favorites = favoritesRepository.favorites.value
                val list = arrayListOf<ShortcutInfoCompat>()
                list.add(
                    ShortcutInfoCompat.Builder(context, SHORTCUT_SEARCH)
                        .setShortLabel(context.getString(R.string.shortcut_search_label))
                        .setLongLabel(context.getString(R.string.shortcut_search_long_label))
                        .setIcon(IconCompat.createWithResource(context, R.drawable.ic_launcher))
                        .setIntent(
                            Intent(context, MainActivity::class.java).apply {
                                action = SHORTCUT_ACTION
                                putExtra(SHORTCUT_ACTION, SHORTCUT_SEARCH)
                            }
                        )
                        .build()
                )
                list.add(
                    ShortcutInfoCompat.Builder(context, SHORTCUT_LOCATION)
                        .setShortLabel(context.getString(R.string.shortcut_location_label))
                        .setLongLabel(context.getString(R.string.shortcut_location_long_label))
                        .setIcon(IconCompat.createWithResource(context, R.drawable.ic_launcher))
                        .setIntent(
                            Intent(context, MainActivity::class.java).apply {
                                action = SHORTCUT_ACTION
                                putExtra(SHORTCUT_ACTION, SHORTCUT_LOCATION)
                            }
                        )
                        .build()
                )
                favorites.take(4).forEach { place ->
                    list.add(
                        ShortcutInfoCompat.Builder(context, "favorite_${place.id}")
                            .setShortLabel(place.name)
                            .setLongLabel(place.regionLine.takeIf { it.isNotEmpty() } ?: place.name)
                            .setIcon(IconCompat.createWithResource(context, R.drawable.ic_launcher))
                            .setIntent(
                                Intent(context, MainActivity::class.java).apply {
                                    action = SHORTCUT_FAVORITE
                                    putExtra(EXTRA_ID, place.id)
                                    putExtra(EXTRA_LATITUDE, place.latitude)
                                    putExtra(EXTRA_LONGITUDE, place.longitude)
                                    putExtra(EXTRA_NAME, place.name)
                                    putExtra(EXTRA_ADMIN, place.admin)
                                    putExtra(EXTRA_COUNTRY, place.country)
                                }
                            )
                            .build()
                    )
                }
                list
            } catch (e: Exception) {
                // atalhos são opcionais; nunca travam a inicialização
                emptyList()
            }
        }
        withContext(Dispatchers.Main) {
            ShortcutManagerCompat.setDynamicShortcuts(context, shortcuts)
        }
    }
}
