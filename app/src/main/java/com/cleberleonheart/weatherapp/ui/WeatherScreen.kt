package com.cleberleonheart.weatherapp.ui

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.cleberleonheart.weatherapp.data.ActivityAdvisor
import com.cleberleonheart.weatherapp.data.ActivitySuggestion
import com.cleberleonheart.weatherapp.data.AirQuality
import com.cleberleonheart.weatherapp.data.DailyForecast
import com.cleberleonheart.weatherapp.data.HistoryDay
import com.cleberleonheart.weatherapp.data.HourlyForecast
import com.cleberleonheart.weatherapp.data.InmetAlert
import com.cleberleonheart.weatherapp.data.MoonPhase
import com.cleberleonheart.weatherapp.data.Place
import com.cleberleonheart.weatherapp.data.WeatherReport
import com.cleberleonheart.weatherapp.l10n.LocalStrings
import com.cleberleonheart.weatherapp.l10n.Strings
import com.cleberleonheart.weatherapp.settings.AppSettings
import com.cleberleonheart.weatherapp.settings.ThemeMode
import com.cleberleonheart.weatherapp.settings.WindUnit
import com.cleberleonheart.weatherapp.ui.theme.HyperGlass
import com.cleberleonheart.weatherapp.update.AppUpdater
import com.cleberleonheart.weatherapp.update.UpdateChecker
import com.cleberleonheart.weatherapp.update.UpdateDownload
import com.cleberleonheart.weatherapp.update.UpdateInfo
import com.cleberleonheart.weatherapp.SHORTCUT_FAVORITE
import com.cleberleonheart.weatherapp.SHORTCUT_LOCATION
import com.cleberleonheart.weatherapp.SHORTCUT_SEARCH
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

@Composable
fun WeatherApp(
    viewModel: WeatherViewModel = hiltViewModel(),
    shortcutAction: String? = null,
    shortcutPlace: Place? = null
) {
    val themeMode by AppSettings.themeMode.collectAsState()
    val navController = rememberNavController()

    val backgroundModifier = if (themeMode == ThemeMode.HYPERGLASS) {
        Modifier.background(
            Brush.verticalGradient(listOf(HyperGlass.BackgroundTop, HyperGlass.BackgroundBottom))
        )
    } else {
        Modifier.background(MaterialTheme.colorScheme.background)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(backgroundModifier)
            .statusBarsPadding()
    ) {
        NavHost(navController = navController, startDestination = "home") {
            composable("home") {
                HomeScreen(
                    viewModel = viewModel,
                    onOpenSettings = { navController.navigate("settings") },
                    shortcutAction = shortcutAction,
                    shortcutPlace = shortcutPlace
                )
            }
            composable("settings") {
                val favorites by viewModel.favorites.collectAsState()
                SettingsScreen(
                    onBack = { navController.navigateUp() },
                    onUnitsChanged = { viewModel.onUnitsChanged() },
                    favorites = favorites,
                    onRemoveFavorite = { viewModel.removeFavorite(it) },
                    onClearFavorites = { viewModel.clearFavorites() }
                )
            }
        }
    }
}

@Composable
private fun HomeScreen(
    viewModel: WeatherViewModel,
    onOpenSettings: () -> Unit,
    shortcutAction: String? = null,
    shortcutPlace: Place? = null
) {
    val strings = LocalStrings.current
    val uiState by viewModel.uiState.collectAsState()
    val favorites by viewModel.favorites.collectAsState()

    LaunchedEffect(shortcutAction, shortcutPlace) {
        when (shortcutAction) {
            SHORTCUT_SEARCH -> viewModel.onSearch()
            SHORTCUT_LOCATION -> viewModel.onUseMyLocation()
            SHORTCUT_FAVORITE -> if (shortcutPlace != null) viewModel.onPlaceSelected(shortcutPlace)
            else -> Unit
        }
    }

    val context = LocalContext.current
    var updateInfo by remember { mutableStateOf<UpdateInfo?>(null) }
    var updateDismissed by remember { mutableStateOf(false) }
    var updateDownload by remember { mutableStateOf<UpdateDownload>(UpdateDownload.Idle) }
    val updateScope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        if (AppSettings.shouldCheckForUpdate()) {
            AppSettings.markUpdateChecked()
            updateInfo = UpdateChecker.check()
        }
    }
    LaunchedEffect(updateInfo) {
        val info = updateInfo
        if (info != null) {
            AppUpdater.readyFile(context, info.latestVersion)?.let {
                updateDownload = UpdateDownload.Ready(it)
            }
        }
    }

    val onUpdateAction: () -> Unit = {
        val info = updateInfo
        val state = updateDownload
        if (info != null) {
            when (state) {
                is UpdateDownload.Ready -> runCatching { AppUpdater.install(context, state.file) }
                UpdateDownload.Idle, is UpdateDownload.Failed -> {
                    if (!AppUpdater.canInstallPackages(context)) {
                        Toast.makeText(
                            context,
                            strings.updatePermissionNeeded,
                            Toast.LENGTH_LONG
                        ).show()
                        runCatching {
                            context.startActivity(AppUpdater.manageInstallPermissionIntent(context))
                        }
                    } else {
                        updateScope.launch {
                            updateDownload = UpdateDownload.Downloading(0f)
                            AppUpdater.download(
                                context = context,
                                url = info.downloadUrl,
                                version = info.latestVersion
                            ) { progress ->
                                updateDownload = UpdateDownload.Downloading(progress)
                            }.onSuccess { file ->
                                updateDownload = UpdateDownload.Ready(file)
                                runCatching { AppUpdater.install(context, file) }
                                    .onFailure {
                                        updateDownload =
                                            UpdateDownload.Failed(strings.updateDownloadFailed)
                                    }
                            }.onFailure {
                                updateDownload = UpdateDownload.Failed(strings.updateDownloadFailed)
                            }
                        }
                    }
                }
                is UpdateDownload.Downloading -> Unit
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { granted ->
        if (granted.values.any { it }) {
            viewModel.onUseMyLocation()
        }
    }

    val requestLocation: () -> Unit = {
        if (viewModel.hasLocationPermission()) {
            viewModel.onUseMyLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 8.dp, top = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = strings.appTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = strings.appSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = { viewModel.onRefresh() },
                enabled = uiState.home !is HomeState.Loading
            ) {
                Icon(Icons.Default.Refresh, contentDescription = strings.refresh)
            }
            IconButton(onClick = onOpenSettings) {
                Icon(Icons.Default.Settings, contentDescription = strings.openSettings)
            }
        }

        val info = updateInfo
        if (info != null && !updateDismissed && !AppSettings.isUpdateDismissed(info.latestVersion)) {
            UpdateBanner(
                info = info,
                state = updateDownload,
                onDismiss = {
                    updateDismissed = true
                    AppSettings.dismissUpdate(info.latestVersion)
                },
                onAction = onUpdateAction
            )
        }

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = uiState.query,
            onValueChange = viewModel::onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            placeholder = { Text(strings.searchPlaceholder) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = strings.searchCity) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { viewModel.onSearch() })
        )

        Spacer(Modifier.height(12.dp))

        if (uiState.showSearchResults) {
            SearchResults(uiState, strings) { place -> viewModel.onPlaceSelected(place) }
        } else {
            when (val home = uiState.home) {
                is HomeState.Empty -> EmptyHome(strings, favorites, requestLocation) { place ->
                    viewModel.onPlaceSelected(place)
                }
                is HomeState.Loading -> CenteredLoading()
                is HomeState.Error -> ErrorContent(home.message, strings.refresh) {
                    viewModel.onRetry()
                }
                is HomeState.Ready -> WeatherContent(
                    report = home.report,
                    airQuality = home.airQuality,
                    inmetAlerts = home.inmetAlerts,
                    favorites = favorites,
                    history = uiState.history,
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
private fun UpdateBanner(
    info: UpdateInfo,
    state: UpdateDownload,
    onDismiss: () -> Unit,
    onAction: () -> Unit
) {
    val strings = LocalStrings.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(
                start = 16.dp,
                end = 4.dp,
                top = 12.dp,
                bottom = 12.dp
            )
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = strings.updateAvailable,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = strings.updateVersion.format(info.latestVersion),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                when (state) {
                    is UpdateDownload.Ready -> Button(onClick = onAction) {
                        Text(strings.updateInstall)
                    }
                    is UpdateDownload.Downloading -> IconButton(onClick = onAction, enabled = false) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    else -> Button(onClick = onAction) {
                        Text(
                            if (state is UpdateDownload.Failed) strings.updateRetry
                            else strings.updateNow
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = strings.updateDismiss,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            when (state) {
                is UpdateDownload.Downloading -> {
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = state.progress,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 12.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Text(
                        text = strings.updateDownloading.format((state.progress * 100).roundToInt()),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(end = 12.dp, top = 4.dp)
                    )
                }
                is UpdateDownload.Failed -> {
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(end = 12.dp, top = 4.dp)
                    )
                }
                else -> Unit
            }
        }
    }
}

@Composable
private fun SearchResults(
    uiState: WeatherUiState,
    strings: Strings,
    onSelect: (Place) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Text(
            text = strings.citiesFound,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        if (uiState.isSearching) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
        }
        if (!uiState.isSearching && uiState.searchResults.isEmpty()) {
            Text(
                text = strings.noResults,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        uiState.searchResults.forEach { place ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clickable { onSelect(place) },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Place,
                        contentDescription = strings.myLocation,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = place.name,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (place.regionLine.isNotBlank()) {
                            Text(
                                text = place.regionLine,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyHome(
    strings: Strings,
    favorites: List<Place>,
    requestLocation: () -> Unit,
    onSelectFavorite: (Place) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(32.dp))
        Text(
            text = strings.seeWeatherAroundYou,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = strings.useLocationDescription,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))
        Button(onClick = requestLocation) {
            Icon(Icons.Default.LocationOn, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(strings.useMyLocation)
        }
        Spacer(Modifier.height(32.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.favorites,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(Modifier.height(8.dp))
        if (favorites.isEmpty()) {
            Text(
                text = strings.noFavorites,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            favorites.forEach { place ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable { onSelectFavorite(place) },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = strings.addFavorite,
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = place.name,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (place.regionLine.isNotBlank()) {
                                Text(
                                    text = place.regionLine,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun CenteredLoading() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ErrorContent(message: String, retryLabel: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = onRetry) {
            Text(retryLabel)
        }
    }
}

@Composable
private fun WeatherContent(
    report: WeatherReport,
    airQuality: AirQuality?,
    inmetAlerts: List<InmetAlert>,
    favorites: List<Place>,
    history: List<HistoryDay>,
    viewModel: WeatherViewModel
) {
    val strings = LocalStrings.current
    val themeMode by AppSettings.themeMode.collectAsState()
    val glass = themeMode == ThemeMode.HYPERGLASS
    val current = report.current
    val today = report.daily.firstOrNull()
    val cardColors = if (glass) HyperGlass.GlassSurface else MaterialTheme.colorScheme.surface
    val cardBorder = if (glass) BorderStroke(1.dp, HyperGlass.Rim) else null

    val isTablet = LocalConfiguration.current.screenWidthDp >= 600

    if (isTablet) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(2f)
                    .verticalScroll(rememberScrollState())
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    border = cardBorder,
                    colors = CardDefaults.cardColors(containerColor = cardColors)
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = report.place.displayName.ifBlank { strings.myLocation },
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                if (current.time.length >= 16) {
                                    Text(
                                        text = strings.updatedAt.format(current.time.substring(11, 16)),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            val favorite = favorites.any { it.sameLocationAs(report.place) }
                            IconButton(onClick = { viewModel.toggleFavorite(report.place) }) {
                                Icon(
                                    imageVector = if (favorite) Icons.Default.Star else Icons.Default.FavoriteBorder,
                                    contentDescription = if (favorite) strings.removeFavorite else strings.addFavorite,
                                    tint = if (favorite) {
                                        MaterialTheme.colorScheme.tertiary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${current.temperatureC.roundToInt()}°",
                                fontSize = 56.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.width(16.dp))
                            WeatherIcon(
                                code = current.weatherCode,
                                isDay = current.isDay,
                                contentDescription = strings.weather.forCode(current.weatherCode),
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = strings.weather.forCode(current.weatherCode),
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    text = strings.feelsLike.format(current.apparentTemperatureC.roundToInt()),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(Modifier.height(20.dp))
                        val windLabel = if (AppSettings.windUnit.value == WindUnit.MPH) "mph" else "km/h"
                        val direction = strings.windDirections[
                            (((current.windDirectionDegrees % 360) + 22.5).toInt() / 45) % 8
                        ]
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                HumidityGlyph()
                                Spacer(Modifier.width(10.dp))
                                Text("${strings.humidity}: ${current.humidityPercent}%", style = MaterialTheme.typography.bodyMedium)
                                Spacer(Modifier.width(24.dp))
                                WindGlyph()
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    "${strings.wind}: ${current.windSpeedKmh.roundToInt()} $windLabel",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RainGlyph()
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    "${strings.rain}: ${String.format(strings.locale, "%.1f", current.precipitationMm)} mm",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Spacer(Modifier.width(24.dp))
                                CompassGlyph()
                                Spacer(Modifier.width(10.dp))
                                Text("${strings.direction}: $direction", style = MaterialTheme.typography.bodyMedium)
                            }
                            if (today != null && today.sunrise.length >= 16 && today.sunset.length >= 16) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    SunriseGlyph()
                                    Spacer(Modifier.width(10.dp))
                                    Text("${strings.sunrise}: ${today.sunrise.substring(11, 16)}", style = MaterialTheme.typography.bodyMedium)
                                    Spacer(Modifier.width(24.dp))
                                    SunsetGlyph()
                                    Spacer(Modifier.width(10.dp))
                                    Text("${strings.sunset}: ${today.sunset.substring(11, 16)}", style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                            val moonState = remember(current.time) {
                                MoonPhase.at(System.currentTimeMillis())
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                UvGlyph()
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    "${strings.uvIndex}: ${String.format(strings.locale, "%.1f", current.uvIndex)}" +
                                        " · ${strings.uvDescriptions.forIndex(current.uvIndex)}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                MoonPhaseGlyph(moonState.fraction.toFloat())
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    "${strings.moon}: ${strings.moonPhases.nameFor(moonState.phase)}" +
                                        " · ${strings.moonIllumination.format((moonState.illumination * 100).roundToInt())}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
                if (report.hourly.isNotEmpty()) {
                    if (report.hourly.size >= 2) {
                        TemperatureChart(report.hourly, cardColors, cardBorder, strings)
                        Spacer(Modifier.height(12.dp))
                    } else {
                        Text(
                            text = strings.nextHours,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(report.hourly) { hour ->
                            HourCard(hour, strings, cardColors, cardBorder)
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
                if (report.daily.isNotEmpty()) {
                    Text(
                        text = strings.sevenDayForecast,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(8.dp))
                    report.daily.forEach { day ->
                        DayRow(day, strings)
                    }
                }
                Spacer(Modifier.height(24.dp))
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                val suggestions = ActivityAdvisor.suggestions(report, airQuality)
                if (suggestions.isNotEmpty()) {
                    Spacer(Modifier.height(16.dp))
                    ActivitySuggestionCard(suggestions, strings, cardColors, cardBorder)
                }
                if (inmetAlerts.isNotEmpty()) {
                    Spacer(Modifier.height(16.dp))
                    InmetAlertsCard(inmetAlerts, cardColors, cardBorder)
                }
                if (airQuality != null) {
                    Spacer(Modifier.height(16.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        border = cardBorder,
                        colors = CardDefaults.cardColors(containerColor = cardColors)
                    ) {
                        Column(Modifier.padding(20.dp)) {
                            Text(
                                text = strings.airQuality,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = strings.airQualityDescriptions.forAqi(airQuality.europeanAqi),
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = strings.aqiIndices.format(airQuality.europeanAqi, airQuality.usAqi),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                                AirDetail("PM2.5", airQuality.pm25, strings.locale)
                                AirDetail("PM10", airQuality.pm10, strings.locale)
                                AirDetail(strings.ozone, airQuality.ozone, strings.locale)
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = strings.concentrationsUnit,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                if (history.isNotEmpty()) {
                    Spacer(Modifier.height(20.dp))
                    HistoryCard(history, strings, cardColors, cardBorder)
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                border = cardBorder,
                colors = CardDefaults.cardColors(containerColor = cardColors)
            ) {
                Column(Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = report.place.displayName.ifBlank { strings.myLocation },
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            if (current.time.length >= 16) {
                                Text(
                                    text = strings.updatedAt.format(current.time.substring(11, 16)),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        val favorite = favorites.any { it.sameLocationAs(report.place) }
                        IconButton(onClick = { viewModel.toggleFavorite(report.place) }) {
                            Icon(
                                imageVector = if (favorite) Icons.Default.Star else Icons.Default.FavoriteBorder,
                                contentDescription = if (favorite) strings.removeFavorite else strings.addFavorite,
                                tint = if (favorite) {
                                    MaterialTheme.colorScheme.tertiary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${current.temperatureC.roundToInt()}°",
                            fontSize = 56.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(16.dp))
                        WeatherIcon(
                            code = current.weatherCode,
                            isDay = current.isDay,
                            contentDescription = strings.weather.forCode(current.weatherCode),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = strings.weather.forCode(current.weatherCode),
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = strings.feelsLike.format(current.apparentTemperatureC.roundToInt()),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                    val windLabel = if (AppSettings.windUnit.value == WindUnit.MPH) "mph" else "km/h"
                    val direction = strings.windDirections[
                        (((current.windDirectionDegrees % 360) + 22.5).toInt() / 45) % 8
                    ]
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            HumidityGlyph()
                            Spacer(Modifier.width(10.dp))
                            Text("${strings.humidity}: ${current.humidityPercent}%", style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.width(24.dp))
                            WindGlyph()
                            Spacer(Modifier.width(10.dp))
                            Text(
                                "${strings.wind}: ${current.windSpeedKmh.roundToInt()} $windLabel",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RainGlyph()
                            Spacer(Modifier.width(10.dp))
                            Text(
                                "${strings.rain}: ${String.format(strings.locale, "%.1f", current.precipitationMm)} mm",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(Modifier.width(24.dp))
                            CompassGlyph()
                            Spacer(Modifier.width(10.dp))
                            Text("${strings.direction}: $direction", style = MaterialTheme.typography.bodyMedium)
                        }
                        if (today != null && today.sunrise.length >= 16 && today.sunset.length >= 16) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                SunriseGlyph()
                                Spacer(Modifier.width(10.dp))
                                Text("${strings.sunrise}: ${today.sunrise.substring(11, 16)}", style = MaterialTheme.typography.bodyMedium)
                                Spacer(Modifier.width(24.dp))
                                SunsetGlyph()
                                Spacer(Modifier.width(10.dp))
                                Text("${strings.sunset}: ${today.sunset.substring(11, 16)}", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        val moonState = remember(current.time) {
                            MoonPhase.at(System.currentTimeMillis())
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            UvGlyph()
                            Spacer(Modifier.width(10.dp))
                            Text(
                                "${strings.uvIndex}: ${String.format(strings.locale, "%.1f", current.uvIndex)}" +
                                    " · ${strings.uvDescriptions.forIndex(current.uvIndex)}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            MoonPhaseGlyph(moonState.fraction.toFloat())
                            Spacer(Modifier.width(10.dp))
                            Text(
                                "${strings.moon}: ${strings.moonPhases.nameFor(moonState.phase)}" +
                                    " · ${strings.moonIllumination.format((moonState.illumination * 100).roundToInt())}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            val suggestions = ActivityAdvisor.suggestions(report, airQuality)
            if (suggestions.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                ActivitySuggestionCard(suggestions, strings, cardColors, cardBorder)
            }

            if (inmetAlerts.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                InmetAlertsCard(inmetAlerts, cardColors, cardBorder)
            }

            if (airQuality != null) {
                Spacer(Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    border = cardBorder,
                    colors = CardDefaults.cardColors(containerColor = cardColors)
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Text(
                            text = strings.airQuality,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = strings.airQualityDescriptions.forAqi(airQuality.europeanAqi),
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = strings.aqiIndices.format(airQuality.europeanAqi, airQuality.usAqi),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                            AirDetail("PM2.5", airQuality.pm25, strings.locale)
                            AirDetail("PM10", airQuality.pm10, strings.locale)
                            AirDetail(strings.ozone, airQuality.ozone, strings.locale)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = strings.concentrationsUnit,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (report.hourly.isNotEmpty()) {
                Spacer(Modifier.height(20.dp))
                if (report.hourly.size >= 2) {
                    TemperatureChart(report.hourly, cardColors, cardBorder, strings)
                    Spacer(Modifier.height(12.dp))
                } else {
                    Text(
                        text = strings.nextHours,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(8.dp))
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(report.hourly) { hour ->
                        HourCard(hour, strings, cardColors, cardBorder)
                    }
                }
            }

            if (report.daily.isNotEmpty()) {
                Spacer(Modifier.height(20.dp))
                Text(
                    text = strings.sevenDayForecast,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(8.dp))
                report.daily.forEach { day ->
                    DayRow(day, strings)
                }
            }

            if (history.isNotEmpty()) {
                Spacer(Modifier.height(20.dp))
                HistoryCard(history, strings, cardColors, cardBorder)
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun AirDetail(label: String, value: Double, locale: Locale) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = String.format(locale, "%.1f", value),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun HourCard(
    hour: HourlyForecast,
    strings: Strings,
    containerColor: androidx.compose.ui.graphics.Color,
    border: BorderStroke?
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        border = border,
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (hour.time.length >= 16) hour.time.substring(11, 16) else hour.time,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            WeatherIcon(
                code = hour.weatherCode,
                isDay = hour.isDay,
                contentDescription = strings.weather.forCode(hour.weatherCode),
                modifier = Modifier.size(28.dp)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${hour.temperatureC.roundToInt()}°",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
            if (hour.precipitationProbabilityPercent > 0) {
                Text(
                    text = strings.rainChance.format(hour.precipitationProbabilityPercent),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun DayRow(day: DailyForecast, strings: Strings) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = dayLabel(day.date, strings.locale),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.width(64.dp)
        )
        WeatherIcon(
            code = day.weatherCode,
            contentDescription = strings.weather.forCode(day.weatherCode),
            modifier = Modifier.size(28.dp)
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = if (day.precipitationProbabilityPercent > 0) {
                strings.rainChance.format(day.precipitationProbabilityPercent)
            } else {
                ""
            },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.width(80.dp)
        )
        Text(
            text = "${day.minTemperatureC.roundToInt()}°",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(38.dp)
        )
        Text(
            text = if (day.uvIndexMax > 0) {
                "${strings.uvShort} ${day.uvIndexMax.roundToInt()}"
            } else {
                ""
            },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(42.dp)
        )
        Text(
            text = "${day.maxTemperatureC.roundToInt()}°",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

private fun dayLabel(date: String, locale: Locale): String {
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val formatter = SimpleDateFormat("EEE", locale)
        val parsed = parser.parse(date) ?: return date
        formatter.format(parsed).replace(".", "").replaceFirstChar { it.uppercase(locale) }
    } catch (e: Exception) {
        date
    }
}

@Composable
private fun InmetAlertsCard(
    alerts: List<InmetAlert>,
    containerColor: Color,
    border: BorderStroke?
) {
    val strings = LocalStrings.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        border = border,
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(
                text = strings.inmet.alertTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary
            )
            alerts.forEachIndexed { index, alert ->
                if (index > 0) Spacer(Modifier.height(14.dp))
                InmetAlertRow(alert, strings)
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = strings.inmet.source,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun InmetAlertRow(alert: InmetAlert, strings: Strings) {
    var expanded by remember(alert.id, alert.sequence) { mutableStateOf(false) }
    val accent = parseAlertColor(alert.colorHex) ?: MaterialTheme.colorScheme.error
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(width = 4.dp, height = 44.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(accent)
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = strings.inmet.eventName(alert.event),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${strings.inmet.severityName(alert.severity)} · ${alert.start} → ${alert.end}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                alert.risks.firstOrNull()?.let { risk ->
                    if (!expanded) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = risk,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            IconButton(onClick = { expanded = !expanded }) {
                Icon(
                    imageVector = if (expanded) {
                        Icons.Default.KeyboardArrowUp
                    } else {
                        Icons.Default.KeyboardArrowDown
                    },
                    contentDescription = if (expanded) {
                        strings.close
                    } else {
                        strings.inmet.instructions
                    },
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (expanded) {
            Column(Modifier.padding(start = 16.dp, top = 8.dp)) {
                alert.risks.forEach { risk ->
                    Text(
                        text = "• $risk",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                }
                if (alert.instructions.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = strings.inmet.instructions,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    alert.instructions.forEach { instruction ->
                        Text(
                            text = "• $instruction",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                    }
                }
            }
        }
    }
}

private fun parseAlertColor(hex: String): Color? = runCatching {
    val clean = hex.trim().removePrefix("#")
    if (clean.length == 6) {
        Color(0xFF000000.toInt() or clean.toLong(16).toInt())
    } else {
        null
    }
}.getOrNull()

@Composable
private fun ActivitySuggestionCard(
    suggestions: List<ActivitySuggestion>,
    strings: Strings,
    containerColor: Color,
    border: BorderStroke?
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        border = border,
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(
                text = strings.activitySuggestionsTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                suggestions.forEach { suggestion ->
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = suggestionIcon(suggestion),
                            fontSize = 24.sp
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = suggestionLabel(suggestion, strings),
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            maxLines = 2
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryCard(
    history: List<HistoryDay>,
    strings: Strings,
    containerColor: Color,
    border: BorderStroke?
) {
    val temps = history.flatMap { listOf(it.maxTemperatureC, it.minTemperatureC) }
    val globalMax = temps.maxOrNull() ?: 0.0
    val globalMin = temps.minOrNull() ?: 0.0
    val range = (globalMax - globalMin).takeIf { it > 0.001 } ?: 1.0

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        border = border,
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(
                text = strings.historyTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(Modifier.height(12.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                history.forEach { day ->
                    val barStart = ((day.minTemperatureC - globalMin) / range).toFloat()
                    val barWidth = ((day.maxTemperatureC - day.minTemperatureC) / range)
                        .coerceAtLeast(0.02).toFloat()
                    val barEnd = (1f - barStart - barWidth).coerceAtLeast(0f)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = dayLabel(day.date, strings.locale),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.width(56.dp)
                        )
                        if (barStart > 0.001f) {
                            Spacer(Modifier.weight(barStart))
                        }
                        Box(
                            modifier = Modifier
                                .weight(barWidth.coerceAtLeast(0.001f))
                                .height(10.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(MaterialTheme.colorScheme.primary)
                        )
                        if (barEnd > 0.001f) {
                            Spacer(Modifier.weight(barEnd))
                        }
                        Text(
                            text = "${day.minTemperatureC.roundToInt()}°–${day.maxTemperatureC.roundToInt()}°",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.width(72.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = strings.historyPrecipitation.format(
                                String.format(strings.locale, "%.1f", day.precipitationMm)
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.width(44.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun suggestionIcon(suggestion: ActivitySuggestion): String =
    when (suggestion) {
        ActivitySuggestion.STAY_INDOORS -> "🏠"
        ActivitySuggestion.DRESS_WARM -> "🧥"
        ActivitySuggestion.UMBRELLA -> "☂️"
        ActivitySuggestion.SUNSCREEN -> "🧴"
        ActivitySuggestion.RUN -> "🏃"
        ActivitySuggestion.LAUNDRY -> "🧺"
        ActivitySuggestion.CAR_WASH -> "🚗"
        ActivitySuggestion.MOSQUITO_RISK -> "🦟"
    }

private fun suggestionLabel(suggestion: ActivitySuggestion, strings: Strings): String =
    when (suggestion) {
        ActivitySuggestion.STAY_INDOORS -> strings.activityStayIndoors
        ActivitySuggestion.DRESS_WARM -> strings.activityDressWarm
        ActivitySuggestion.UMBRELLA -> strings.activityUmbrella
        ActivitySuggestion.SUNSCREEN -> strings.activitySunscreen
        ActivitySuggestion.RUN -> strings.activityRun
        ActivitySuggestion.LAUNDRY -> strings.activityLaundry
        ActivitySuggestion.CAR_WASH -> strings.activityCarWash
        ActivitySuggestion.MOSQUITO_RISK -> strings.activityMosquitoRisk
    }