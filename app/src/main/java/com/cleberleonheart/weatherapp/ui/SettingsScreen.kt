package com.cleberleonheart.weatherapp.ui

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import kotlin.math.roundToInt
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cleberleonheart.weatherapp.BuildConfig
import com.cleberleonheart.weatherapp.data.Place
import com.cleberleonheart.weatherapp.l10n.LocalStrings
import com.cleberleonheart.weatherapp.settings.AppSettings
import com.cleberleonheart.weatherapp.settings.AppLanguage
import com.cleberleonheart.weatherapp.settings.TempUnit
import com.cleberleonheart.weatherapp.settings.ThemeMode
import com.cleberleonheart.weatherapp.settings.WindUnit
import com.cleberleonheart.weatherapp.ui.theme.HyperGlass
import com.cleberleonheart.weatherapp.work.AlertsScheduler

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onUnitsChanged: () -> Unit,
    favorites: List<Place>,
    onRemoveFavorite: (Place) -> Unit,
    onClearFavorites: () -> Unit
) {
    val strings = LocalStrings.current
    val themeMode by AppSettings.themeMode.collectAsState()
    val tempUnit by AppSettings.tempUnit.collectAsState()
    val windUnit by AppSettings.windUnit.collectAsState()
    val language by AppSettings.language.collectAsState()
    val rainAlerts by AppSettings.rainAlerts.collectAsState()
    val tempAlerts by AppSettings.tempAlerts.collectAsState()
    val inmetAlerts by AppSettings.inmetAlerts.collectAsState()
    val morningSummary by AppSettings.morningSummary.collectAsState()
    val morningSummaryHour by AppSettings.morningSummaryHour.collectAsState()
    val imminentRain by AppSettings.imminentRain.collectAsState()
    val airQualityAlerts by AppSettings.airQualityAlerts.collectAsState()
    val rainTimeHour by AppSettings.rainTimeHour.collectAsState()
    val rainTime = rainTimeHour >= 0

    val context = LocalContext.current
    val dialogOpen = remember { mutableStateOf(false) }
    val editingKind = remember { mutableStateOf<String?>(null) }
    val sliderValue = remember { mutableStateOf(0f) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            Toast.makeText(
                context,
                strings.notificationsPermissionDenied,
                Toast.LENGTH_LONG
            ).show()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = strings.back)
                }
                Spacer(Modifier.size(4.dp))
                Text(
                    text = strings.settingsTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        item {
            SectionCard(title = strings.appearance) {
                Subtitle(strings.theme)
                OptionRow(
                    label = strings.themeSystem,
                    selected = themeMode == ThemeMode.SYSTEM,
                    onClick = { AppSettings.setThemeMode(ThemeMode.SYSTEM) }
                )
                OptionRow(
                    label = strings.themeLight,
                    selected = themeMode == ThemeMode.LIGHT,
                    onClick = { AppSettings.setThemeMode(ThemeMode.LIGHT) }
                )
                OptionRow(
                    label = strings.themeDark,
                    selected = themeMode == ThemeMode.DARK,
                    onClick = { AppSettings.setThemeMode(ThemeMode.DARK) }
                )
                OptionRow(
                    label = strings.themeHyperGlass,
                    selected = themeMode == ThemeMode.HYPERGLASS,
                    onClick = { AppSettings.setThemeMode(ThemeMode.HYPERGLASS) }
                )
            }
        }

        item {
            SectionCard(title = strings.language) {
                OptionRow(
                    label = "Português",
                    selected = language == AppLanguage.PT,
                    onClick = { AppSettings.setLanguage(AppLanguage.PT) }
                )
                OptionRow(
                    label = "English",
                    selected = language == AppLanguage.EN,
                    onClick = { AppSettings.setLanguage(AppLanguage.EN) }
                )
                OptionRow(
                    label = "Español",
                    selected = language == AppLanguage.ES,
                    onClick = { AppSettings.setLanguage(AppLanguage.ES) }
                )
            }
        }

        item {
            SectionCard(title = strings.units) {
                Subtitle(strings.temperature)
                OptionRow(
                    label = strings.celsius,
                    selected = tempUnit == TempUnit.CELSIUS,
                    onClick = {
                        AppSettings.setTempUnit(TempUnit.CELSIUS)
                        onUnitsChanged()
                    }
                )
                OptionRow(
                    label = strings.fahrenheit,
                    selected = tempUnit == TempUnit.FAHRENHEIT,
                    onClick = {
                        AppSettings.setTempUnit(TempUnit.FAHRENHEIT)
                        onUnitsChanged()
                    }
                )
                Spacer(Modifier.height(8.dp))
                Subtitle(strings.wind)
                OptionRow(
                    label = "km/h",
                    selected = windUnit == WindUnit.KMH,
                    onClick = {
                        AppSettings.setWindUnit(WindUnit.KMH)
                        onUnitsChanged()
                    }
                )
                OptionRow(
                    label = "mph",
                    selected = windUnit == WindUnit.MPH,
                    onClick = {
                        AppSettings.setWindUnit(WindUnit.MPH)
                        onUnitsChanged()
                    }
                )
            }
        }

        item {
            SectionCard(title = strings.alerts) {
                ToggleRow(
                    title = strings.rainStormAlerts,
                    subtitle = strings.rainStormAlertsDesc,
                    checked = rainAlerts,
                    onCheckedChange = { enabled ->
                        AppSettings.setRainAlerts(enabled)
                        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationPermissionLauncher.launch(
                                Manifest.permission.POST_NOTIFICATIONS
                            )
                        }
                    }
                )
                ToggleRow(
                    title = strings.extremeTempAlerts,
                    subtitle = strings.extremeTempAlertsDesc,
                    checked = tempAlerts,
                    onCheckedChange = { AppSettings.setTempAlerts(it) }
                )
                ToggleRow(
                    title = strings.inmet.settingTitle,
                    subtitle = strings.inmet.settingDescription,
                    checked = inmetAlerts,
                    onCheckedChange = { enabled ->
                        AppSettings.setInmetAlerts(enabled)
                        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationPermissionLauncher.launch(
                                Manifest.permission.POST_NOTIFICATIONS
                            )
                        }
                    }
                )
                Spacer(Modifier.height(6.dp))
                ToggleRow(
                    title = strings.settingMorningSummary,
                    subtitle = strings.settingMorningSummaryDesc,
                    checked = morningSummary,
                    onCheckedChange = { enabled ->
                        AppSettings.setMorningSummary(enabled)
                        AlertsScheduler.scheduleMorningSummary(context)
                    }
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.settingMorningSummaryHour,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${morningSummaryHour}:00",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.size(8.dp))
                    IconButton(
                        onClick = {
                            sliderValue.value = morningSummaryHour.toFloat()
                            editingKind.value = "morning"
                            dialogOpen.value = true
                        },
                        enabled = morningSummary
                    ) {
                        Text(
                            text = "\u23F0",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                ToggleRow(
                    title = strings.settingImminentRain,
                    subtitle = strings.settingImminentRainDesc,
                    checked = imminentRain,
                    onCheckedChange = { AppSettings.setImminentRain(it) }
                )
                ToggleRow(
                    title = strings.settingAirQualityAlerts,
                    subtitle = strings.settingAirQualityAlertsDesc,
                    checked = airQualityAlerts,
                    onCheckedChange = { AppSettings.setAirQualityAlerts(it) }
                )
                ToggleRow(
                    title = strings.settingRainTime,
                    subtitle = strings.settingRainTimeDesc,
                    checked = rainTime,
                    onCheckedChange = { enabled ->
                        val hour = if (enabled && rainTimeHour < 0) 18 else rainTimeHour
                        AppSettings.setRainTimeHour(hour)
                        AlertsScheduler.scheduleRainAtTime(context)
                    }
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.settingRainTimeHour,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (rainTimeHour >= 0) "${rainTimeHour}:00" else "--:--",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.size(8.dp))
                    IconButton(
                        onClick = {
                            sliderValue.value = rainTimeHour.coerceAtLeast(0).toFloat()
                            editingKind.value = "rain"
                            dialogOpen.value = true
                        },
                        enabled = rainTime
                    ) {
                        Text(
                            text = "\u23F0",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = strings.alertsNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            SectionCard(title = strings.favoriteCities) {
                if (favorites.isEmpty()) {
                    Text(
                        text = strings.noFavorites,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    favorites.forEach { place ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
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
                            IconButton(onClick = { onRemoveFavorite(place) }) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = strings.removeFavoriteOf.format(place.name),
                                    modifier = Modifier.size(20.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { onClearFavorites() }) {
                        Text(strings.clearFavorites)
                    }
                }
            }
        }

        item {
            SectionCard(title = strings.about) {
                Text(
                    text = "${strings.version} ${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = strings.aboutText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Spacer(Modifier.height(12.dp))
        }
    }

    if (dialogOpen.value) {
        val title = when (editingKind.value) {
            "rain" -> strings.settingRainTimeHour
            else -> strings.settingMorningSummaryHour
        }
        AlertDialog(
            onDismissRequest = { dialogOpen.value = false },
            title = { Text(title) },
            text = {
                Column {
                    Slider(
                        value = sliderValue.value,
                        onValueChange = { sliderValue.value = it },
                        valueRange = 0f..23f,
                        steps = 23
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "${sliderValue.value.roundToInt()}:00",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val hour = sliderValue.value.roundToInt()
                        when (editingKind.value) {
                            "morning" -> {
                                AppSettings.setMorningSummaryHour(hour)
                                AlertsScheduler.scheduleMorningSummary(context)
                            }
                            "rain" -> {
                                AppSettings.setRainTimeHour(hour)
                                AlertsScheduler.scheduleRainAtTime(context)
                            }
                        }
                        dialogOpen.value = false
                    }
                ) {
                    Text(strings.dialogConfirm)
                }
            },
            dismissButton = {
                TextButton(onClick = { dialogOpen.value = false }) {
                    Text(strings.dialogCancel)
                }
            }
        )
    }
}

@Composable
private fun Subtitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(4.dp))
}

@Composable
private fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, HyperGlass.Rim),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun OptionRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
        if (selected) {
            Icon(
                Icons.Default.Check,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.size(8.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}