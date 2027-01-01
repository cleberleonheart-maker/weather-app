package com.cleberleonheart.weatherapp.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cleberleonheart.weatherapp.data.AirQuality
import com.cleberleonheart.weatherapp.data.FavoritesRepository
import com.cleberleonheart.weatherapp.data.InmetAlert
import com.cleberleonheart.weatherapp.data.ParseException
import com.cleberleonheart.weatherapp.data.Place
import com.cleberleonheart.weatherapp.data.HistoryDay
import com.cleberleonheart.weatherapp.data.WeatherRepository
import com.cleberleonheart.weatherapp.data.WeatherReport
import com.cleberleonheart.weatherapp.l10n.L10n
import com.cleberleonheart.weatherapp.location.LocationProvider
import com.cleberleonheart.weatherapp.notifications.AlertsEvaluator
import com.cleberleonheart.weatherapp.settings.AppSettings
import com.cleberleonheart.weatherapp.widget.WeatherWidgetProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface HomeState {
    data object Empty : HomeState
    data object Loading : HomeState
    data class Error(val message: String) : HomeState
    data class Ready(
        val report: WeatherReport,
        val airQuality: AirQuality?,
        val inmetAlerts: List<InmetAlert> = emptyList()
    ) : HomeState
}

data class WeatherUiState(
    val home: HomeState = HomeState.Empty,
    val query: String = "",
    val searchResults: List<Place> = emptyList(),
    val showSearchResults: Boolean = false,
    val isSearching: Boolean = false,
    val history: List<HistoryDay> = emptyList()
)

@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val repository: WeatherRepository,
    private val favoritesRepository: FavoritesRepository,
    private val locationProvider: LocationProvider,
    @ApplicationContext private val appContext: Context
) : ViewModel() {

    private var lastPlace: Place? = null

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    val favorites: StateFlow<List<Place>> = favoritesRepository.favorites

    init {
        viewModelScope.launch {
            favoritesRepository.refresh()
            val cached = repository.cachedReport(
                AppSettings.tempUnit.value.apiParam,
                AppSettings.windUnit.value.apiParam
            )
            if (cached != null) {
                _uiState.update {
                    it.copy(home = HomeState.Ready(cached.report, cached.airQuality))
                }
            }
            repository.lastPlace()?.let { place ->
                loadPlace(place, silent = cached != null)
            }
        }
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
                    it.copy(
                        isSearching = false,
                        showSearchResults = false,
                        searchResults = emptyList(),
                        home = HomeState.Error(strings().connectionError)
                    )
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
        viewModelScope.launch {
            repository.invalidateCache()
            onRefresh()
        }
    }

    fun toggleFavorite(place: Place) {
        viewModelScope.launch { favoritesRepository.toggle(place) }
    }

    fun isFavorite(place: Place): Boolean = favoritesRepository.isFavorite(place)

    fun removeFavorite(place: Place) {
        viewModelScope.launch { favoritesRepository.remove(place) }
    }

    fun clearFavorites() {
        viewModelScope.launch { favoritesRepository.clearAll() }
    }

    private fun loadPlace(place: Place, silent: Boolean = false) {
        lastPlace = place
        viewModelScope.launch {
            if (!silent) {
                _uiState.update { it.copy(home = HomeState.Loading, showSearchResults = false) }
            }
            try {
                val inmetDeferred = async { repository.loadInmetAlerts() }
                val temperatureUnit = AppSettings.tempUnit.value.apiParam
                val windSpeedUnit = AppSettings.windUnit.value.apiParam
                val report = repository.loadReport(place, temperatureUnit, windSpeedUnit)
                val airQuality = repository.loadAirQuality(place)
                val inmetAlerts = inmetDeferred.await()
                    .filter { it.covers(place.latitude, place.longitude) }
                repository.saveLastPlace(place)
                repository.saveCachedReport(report, airQuality, temperatureUnit, windSpeedUnit)
                val history = runCatching {
                    repository.getHistory(place, temperatureUnit)
                }.getOrDefault(emptyList())
                runCatching { WeatherWidgetProvider.updateAll(appContext, repository) }
                AlertsEvaluator.evaluate(appContext, report, inmetAlerts)
                airQuality?.let { AlertsEvaluator.evaluateAirQuality(appContext, it) }
                _uiState.update {
                    it.copy(home = HomeState.Ready(report, airQuality, inmetAlerts), history = history)
                }
            } catch (e: Exception) {
                val message = when (e) {
                    is ParseException -> strings().dataError
                    else -> strings().connectionError
                }
                val keepCached = silent && _uiState.value.home is HomeState.Ready
                if (!keepCached) {
                    _uiState.update { it.copy(home = HomeState.Error(message)) }
                }
            }
        }
    }

    private fun strings() = L10n.strings(AppSettings.language.value)
}