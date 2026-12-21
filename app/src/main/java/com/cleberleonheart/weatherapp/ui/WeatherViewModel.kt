package com.cleberleonheart.weatherapp.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.cleberleonheart.weatherapp.data.AirQuality
import com.cleberleonheart.weatherapp.data.Place
import com.cleberleonheart.weatherapp.data.WeatherRepository
import com.cleberleonheart.weatherapp.data.WeatherReport
import com.cleberleonheart.weatherapp.l10n.L10n
import com.cleberleonheart.weatherapp.location.LocationProvider
import com.cleberleonheart.weatherapp.notifications.WeatherNotifier
import com.cleberleonheart.weatherapp.settings.AppSettings
import com.cleberleonheart.weatherapp.settings.TempUnit
import com.cleberleonheart.weatherapp.settings.WindUnit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

sealed interface HomeState {
    data object Empty : HomeState
    data object Loading : HomeState
    data class Error(val message: String) : HomeState
    data class Ready(val report: WeatherReport, val airQuality: AirQuality?) : HomeState
}

data class WeatherUiState(
    val home: HomeState = HomeState.Empty,
    val query: String = "",
    val searchResults: List<Place> = emptyList(),
    val showSearchResults: Boolean = false,
    val isSearching: Boolean = false
)

class WeatherViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = WeatherRepository(app)
    private val locationProvider = LocationProvider(app)
    private var lastPlace: Place? = null

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    init {
        repository.lastPlace()?.let { loadPlace(it) }
    }

    fun hasLocationPermission(): Boolean = locationProvider.hasPermission()

    fun onQueryChange(value: String) {
        _uiState.update { it.copy(query = value) }
    }

    fun onSearch() {
        val query = _uiState.value.query.trim()
        if (query.isEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSearching = true, showSearchResults = true) }
            try {
                val results = repository.searchPlaces(query, AppSettings.language.value.code)
                _uiState.update {
                    it.copy(isSearching = false, searchResults = results, showSearchResults = true)
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isSearching = false, home = HomeState.Error(strings().connectionError))
                }
            }
        }
    }

    fun onPlaceSelected(place: Place) {
        _uiState.update { it.copy(query = "", showSearchResults = false, searchResults = emptyList()) }
        loadPlace(place)
    }

    fun onUseMyLocation() {
        viewModelScope.launch {
            _uiState.update { it.copy(home = HomeState.Loading, showSearchResults = false) }
            val coords = locationProvider.lastKnown()
            if (coords == null) {
                val message = if (locationProvider.hasPermission()) {
                    strings().couldNotGetLocation
                } else {
                    strings().locationPermissionDenied
                }
                _uiState.update { it.copy(home = HomeState.Error(message)) }
                return@launch
            }
            val place = Place(
                id = 0,
                name = strings().myLocation,
                admin = "",
                country = "",
                latitude = coords.first,
                longitude = coords.second
            )
            loadPlace(place)
        }
    }

    fun onRefresh() {
        val place = (_uiState.value.home as? HomeState.Ready)?.report?.place ?: lastPlace ?: return
        loadPlace(place)
    }

    fun onRetry() {
        val place = lastPlace
        when {
            place != null -> loadPlace(place)
            _uiState.value.query.isNotBlank() -> onSearch()
            else -> _uiState.update { it.copy(home = HomeState.Empty) }
        }
    }

    fun onUnitsChanged() {
        onRefresh()
    }

    fun toggleFavorite(place: Place) {
        AppSettings.toggleFavorite(place)
    }

    fun isFavorite(place: Place): Boolean = AppSettings.isFavorite(place)

    private fun loadPlace(place: Place) {
        lastPlace = place
        viewModelScope.launch {
            _uiState.update { it.copy(home = HomeState.Loading, showSearchResults = false) }
            try {
                val temperatureUnit = when (AppSettings.tempUnit.value) {
                    TempUnit.CELSIUS -> "celsius"
                    TempUnit.FAHRENHEIT -> "fahrenheit"
                }
                val windSpeedUnit = when (AppSettings.windUnit.value) {
                    WindUnit.KMH -> "kmh"
                    WindUnit.MPH -> "mph"
                }
                val report = repository.loadReport(place, temperatureUnit, windSpeedUnit)
                val airQuality = repository.loadAirQuality(place)
                repository.saveLastPlace(place)
                _uiState.update { it.copy(home = HomeState.Ready(report, airQuality)) }
                checkAlerts(report)
            } catch (e: Exception) {
                _uiState.update { it.copy(home = HomeState.Error(strings().connectionError)) }
            }
        }
    }

    private fun checkAlerts(report: WeatherReport) {
        val today = report.daily.firstOrNull() ?: return
        val context = getApplication<Application>()
        val strings = strings()
        val placeName = report.place.displayName.ifBlank { strings.myLocation }
        if (AppSettings.rainAlerts.value && today.precipitationProbabilityPercent >= 60) {
            WeatherNotifier.notify(
                context,
                strings.rainAlertTitle,
                strings.rainAlertMessage.format(today.precipitationProbabilityPercent, placeName)
            )
        }
        if (AppSettings.tempAlerts.value) {
            val fahrenheit = AppSettings.tempUnit.value == TempUnit.FAHRENHEIT
            val hotThreshold = if (fahrenheit) 95.0 else 35.0
            val coldThreshold = if (fahrenheit) 41.0 else 5.0
            if (today.maxTemperatureC >= hotThreshold) {
                WeatherNotifier.notify(
                    context,
                    strings.extremeHeatTitle,
                    strings.extremeHeatMessage.format(today.maxTemperatureC.roundToInt(), placeName)
                )
            }
            if (today.minTemperatureC <= coldThreshold) {
                WeatherNotifier.notify(
                    context,
                    strings.extremeColdTitle,
                    strings.extremeColdMessage.format(today.minTemperatureC.roundToInt(), placeName)
                )
            }
        }
    }

    private fun strings() = L10n.strings(AppSettings.language.value)
}