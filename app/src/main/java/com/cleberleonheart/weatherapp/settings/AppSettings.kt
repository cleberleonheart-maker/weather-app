package com.cleberleonheart.weatherapp.settings

import android.content.Context
import android.content.SharedPreferences
import com.cleberleonheart.weatherapp.data.InmetAlert
import com.cleberleonheart.weatherapp.data.Place
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

enum class ThemeMode { SYSTEM, LIGHT, DARK, HYPERGLASS }

enum class TempUnit {
    CELSIUS, FAHRENHEIT;

    val apiParam: String
        get() = when (this) {
            CELSIUS -> "celsius"
            FAHRENHEIT -> "fahrenheit"
        }
}

enum class WindUnit {
    KMH, MPH;

    val apiParam: String
        get() = when (this) {
            KMH -> "kmh"
            MPH -> "mph"
        }
}

enum class DailyAlert { RAIN, HEAT, COLD }

enum class AppLanguage {
    PT, EN, ES;

    val code: String
        get() = when (this) {
            PT -> "pt"
            EN -> "en"
            ES -> "es"
        }

    val locale: Locale
        get() = when (this) {
            PT -> Locale("pt", "BR")
            EN -> Locale.ENGLISH
            ES -> Locale("es")
        }
}

object AppSettings {

    private const val PREFS_NAME = "clima_settings"
    private const val KEY_THEME = "theme"
    private const val KEY_TEMP_UNIT = "temp_unit"
    private const val KEY_WIND_UNIT = "wind_unit"
    private const val KEY_LANGUAGE = "language"
    private const val KEY_RAIN_ALERTS = "rain_alerts"
    private const val KEY_TEMP_ALERTS = "temp_alerts"
    private const val KEY_INMET_ALERTS = "inmet_alerts"
    private const val KEY_INMET_NOTIFIED = "inmet_notified"
    private const val KEY_LAST_RAIN_ALERT = "last_rain_alert_date"
    private const val KEY_LAST_HEAT_ALERT = "last_heat_alert_date"
    private const val KEY_LAST_COLD_ALERT = "last_cold_alert_date"
    private const val KEY_FAVORITES = "favorites"
    private const val KEY_UPDATE_DISMISSED = "update_dismissed_version"
    private const val KEY_UPDATE_LAST_CHECK = "update_last_check_at"
    private const val UPDATE_CHECK_INTERVAL_MS = 12 * 60 * 60 * 1000L

    private lateinit var prefs: SharedPreferences

    private val _themeMode = MutableStateFlow(ThemeMode.HYPERGLASS)
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _tempUnit = MutableStateFlow(TempUnit.CELSIUS)
    val tempUnit: StateFlow<TempUnit> = _tempUnit.asStateFlow()

    private val _windUnit = MutableStateFlow(WindUnit.KMH)
    val windUnit: StateFlow<WindUnit> = _windUnit.asStateFlow()

    private val _language = MutableStateFlow(AppLanguage.PT)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _rainAlerts = MutableStateFlow(true)
    val rainAlerts: StateFlow<Boolean> = _rainAlerts.asStateFlow()

    private val _tempAlerts = MutableStateFlow(true)
    val tempAlerts: StateFlow<Boolean> = _tempAlerts.asStateFlow()

    private val _inmetAlerts = MutableStateFlow(true)
    val inmetAlerts: StateFlow<Boolean> = _inmetAlerts.asStateFlow()

    private val _favorites = MutableStateFlow<List<Place>>(emptyList())
    val favorites: StateFlow<List<Place>> = _favorites.asStateFlow()

    fun init(context: Context) {
        if (this::prefs.isInitialized) return
        val stored = context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = stored
        _themeMode.value = enumOrDefault(stored.getString(KEY_THEME, null), ThemeMode.HYPERGLASS)
        _tempUnit.value = enumOrDefault(stored.getString(KEY_TEMP_UNIT, null), TempUnit.CELSIUS)
        _windUnit.value = enumOrDefault(stored.getString(KEY_WIND_UNIT, null), WindUnit.KMH)
        _language.value = enumOrDefault(stored.getString(KEY_LANGUAGE, null), AppLanguage.PT)
        _rainAlerts.value = stored.getBoolean(KEY_RAIN_ALERTS, true)
        _tempAlerts.value = stored.getBoolean(KEY_TEMP_ALERTS, true)
        _inmetAlerts.value = stored.getBoolean(KEY_INMET_ALERTS, true)
        _favorites.value = deserializeFavorites(
            stored.getStringSet(KEY_FAVORITES, emptySet()).orEmpty()
        )
    }

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
        prefs.edit().putString(KEY_THEME, mode.name).apply()
    }

    fun setTempUnit(unit: TempUnit) {
        _tempUnit.value = unit
        prefs.edit().putString(KEY_TEMP_UNIT, unit.name).apply()
    }

    fun setWindUnit(unit: WindUnit) {
        _windUnit.value = unit
        prefs.edit().putString(KEY_WIND_UNIT, unit.name).apply()
    }

    fun setLanguage(language: AppLanguage) {
        _language.value = language
        prefs.edit().putString(KEY_LANGUAGE, language.name).apply()
    }

    fun setRainAlerts(enabled: Boolean) {
        _rainAlerts.value = enabled
        prefs.edit().putBoolean(KEY_RAIN_ALERTS, enabled).apply()
    }

    fun setTempAlerts(enabled: Boolean) {
        _tempAlerts.value = enabled
        prefs.edit().putBoolean(KEY_TEMP_ALERTS, enabled).apply()
    }

    fun setInmetAlerts(enabled: Boolean) {
        _inmetAlerts.value = enabled
        prefs.edit().putBoolean(KEY_INMET_ALERTS, enabled).apply()
    }

    fun isInmetNotified(alert: InmetAlert): Boolean {
        val key = "${alert.id}:${alert.sequence}"
        return prefs.getStringSet(KEY_INMET_NOTIFIED, emptySet()).orEmpty().contains(key)
    }

    fun markInmetNotified(alerts: List<InmetAlert>, activeKeys: Set<String>) {
        val keys = linkedSetOf<String>()
        alerts.forEach { keys.add("${it.id}:${it.sequence}") }
        keys.addAll(activeKeys)
        val trimmed = keys.toList().take(100).toSet()
        prefs.edit().putStringSet(KEY_INMET_NOTIFIED, trimmed).apply()
    }

    fun shouldNotifyDaily(alert: DailyAlert): Boolean {
        val key = when (alert) {
            DailyAlert.RAIN -> KEY_LAST_RAIN_ALERT
            DailyAlert.HEAT -> KEY_LAST_HEAT_ALERT
            DailyAlert.COLD -> KEY_LAST_COLD_ALERT
        }
        val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
            .format(java.util.Date())
        if (prefs.getString(key, null) == today) return false
        prefs.edit().putString(key, today).apply()
        return true
    }

    fun shouldCheckForUpdate(): Boolean {
        val last = prefs.getLong(KEY_UPDATE_LAST_CHECK, 0L)
        return System.currentTimeMillis() - last >= UPDATE_CHECK_INTERVAL_MS
    }

    fun markUpdateChecked() {
        prefs.edit().putLong(KEY_UPDATE_LAST_CHECK, System.currentTimeMillis()).apply()
    }

    fun isUpdateDismissed(version: String): Boolean =
        prefs.getString(KEY_UPDATE_DISMISSED, null) == version

    fun dismissUpdate(version: String) {
        prefs.edit().putString(KEY_UPDATE_DISMISSED, version).apply()
    }

    fun isFavorite(place: Place): Boolean =
        _favorites.value.any { it.sameLocationAs(place) }

    fun toggleFavorite(place: Place) {
        _favorites.value = if (isFavorite(place)) {
            _favorites.value.filterNot { it.sameLocationAs(place) }
        } else {
            _favorites.value + place
        }
        persistFavorites()
    }

    fun removeFavorite(place: Place) {
        _favorites.value = _favorites.value.filterNot { it.sameLocationAs(place) }
        persistFavorites()
    }

    fun clearFavorites() {
        _favorites.value = emptyList()
        persistFavorites()
    }

    private fun persistFavorites() {
        val serialized = _favorites.value.map {
            "${it.name}~${it.admin}~${it.country}~${it.latitude}~${it.longitude}"
        }.toSet()
        prefs.edit().putStringSet(KEY_FAVORITES, serialized).apply()
    }

    private fun deserializeFavorites(raw: Set<String>): List<Place> = raw.mapNotNull { entry ->
        val parts = entry.split("~")
        if (parts.size != 5) return@mapNotNull null
        runCatching {
            Place(
                id = 0,
                name = parts[0],
                admin = parts[1],
                country = parts[2],
                latitude = parts[3].toDouble(),
                longitude = parts[4].toDouble()
            )
        }.getOrNull()
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(value: String?, default: T): T =
        value?.let { raw -> runCatching { enumValueOf<T>(raw) }.getOrNull() } ?: default
}