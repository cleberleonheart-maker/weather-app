package com.cleberleonheart.weatherapp.l10n

import androidx.compose.runtime.staticCompositionLocalOf
import com.cleberleonheart.weatherapp.data.InmetSeverity
import com.cleberleonheart.weatherapp.data.MoonPhase
import com.cleberleonheart.weatherapp.settings.AppLanguage
import java.text.Normalizer
import java.util.Locale

data class WeatherStrings(
    val clear: String,
    val mostlyClear: String,
    val partlyCloudy: String,
    val overcast: String,
    val fog: String,
    val drizzle: String,
    val freezingDrizzle: String,
    val rain: String,
    val freezingRain: String,
    val snow: String,
    val snowGrains: String,
    val rainShowers: String,
    val snowShowers: String,
    val thunderstorm: String,
    val thunderstormHail: String,
    val unknown: String
) {
    fun forCode(code: Int): String = when (code) {
        0 -> clear
        1 -> mostlyClear
        2 -> partlyCloudy
        3 -> overcast
        45, 48 -> fog
        51, 53, 55 -> drizzle
        56, 57 -> freezingDrizzle
        61, 63, 65 -> rain
        66, 67 -> freezingRain
        71, 73, 75 -> snow
        77 -> snowGrains
        80, 81, 82 -> rainShowers
        85, 86 -> snowShowers
        95 -> thunderstorm
        96, 99 -> thunderstormHail
        else -> unknown
    }
}

data class AirQualityStrings(
    val good: String,
    val fair: String,
    val regular: String,
    val weak: String,
    val veryPoor: String
) {
    fun forAqi(aqi: Int): String = when {
        aqi <= 25 -> good
        aqi <= 50 -> fair
        aqi <= 75 -> regular
        aqi <= 100 -> weak
        else -> veryPoor
    }
}

data class UvStrings(
    val low: String,
    val moderate: String,
    val high: String,
    val veryHigh: String,
    val extreme: String
) {
    fun forIndex(uv: Double): String = when {
        uv < 3 -> low
        uv < 6 -> moderate
        uv < 8 -> high
        uv < 11 -> veryHigh
        else -> extreme
    }
}

data class MoonStrings(
    val newMoon: String,
    val waxingCrescent: String,
    val firstQuarter: String,
    val waxingGibbous: String,
    val fullMoon: String,
    val waningGibbous: String,
    val lastQuarter: String,
    val waningCrescent: String
) {
    fun nameFor(phase: MoonPhase.Phase): String = when (phase) {
        MoonPhase.Phase.NEW -> newMoon
        MoonPhase.Phase.WAXING_CRESCENT -> waxingCrescent
        MoonPhase.Phase.FIRST_QUARTER -> firstQuarter
        MoonPhase.Phase.WAXING_GIBBOUS -> waxingGibbous
        MoonPhase.Phase.FULL -> fullMoon
        MoonPhase.Phase.WANING_GIBBOUS -> waningGibbous
        MoonPhase.Phase.LAST_QUARTER -> lastQuarter
        MoonPhase.Phase.WANING_CRESCENT -> waningCrescent
    }
}

data class InmetStrings(
    val channelName: String,
    val alertTitle: String,
    val alertBody: String,
    val instructions: String,
    val source: String,
    val settingTitle: String,
    val settingDescription: String,
    val potential: String,
    val danger: String,
    val greatDanger: String,
    val unknownSeverity: String,
    val cyclone: String,
    val thunderstorm: String,
    val heavyRain: String,
    val strongWind: String,
    val hail: String,
    val lowHumidity: String
) {
    fun severityName(severity: InmetSeverity): String = when (severity) {
        InmetSeverity.PERIGO_POTENCIAL -> potential
        InmetSeverity.PERIGO -> danger
        InmetSeverity.GRANDE_PERIGO -> greatDanger
        else -> unknownSeverity
    }

    fun eventName(event: String): String {
        val key = Normalizer.normalize(event.trim().lowercase(), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
        return when {
            key.contains("ciclone") || key.contains("furacao") -> cyclone
            key.contains("tempestade") || key.contains("temporal") -> thunderstorm
            key.contains("chuva") -> heavyRain
            key.contains("vendaval") || key.contains("vento") -> strongWind
            key.contains("granizo") -> hail
            key.contains("umidade") -> lowHumidity
            else -> event
        }
    }
}

data class Strings(
    val locale: Locale,
    val appTitle: String,
    val appSubtitle: String,
    val refresh: String,
    val openSettings: String,
    val back: String,
    val searchCity: String,
    val searchPlaceholder: String,
    val citiesFound: String,
    val noResults: String,
    val favorites: String,
    val seeWeatherAroundYou: String,
    val useLocationDescription: String,
    val useMyLocation: String,
    val myLocation: String,
    val feelsLike: String,
    val updatedAt: String,
    val now: String,
    val humidity: String,
    val wind: String,
    val rain: String,
    val direction: String,
    val sunrise: String,
    val sunset: String,
    val uvIndex: String,
    val uvShort: String,
    val moon: String,
    val moonIllumination: String,
    val temperatureChartTitle: String,
    val rainNext24h: String,
    val highLabel: String,
    val lowLabel: String,
    val nextHours: String,
    val sevenDayForecast: String,
    val rainChance: String,
    val airQuality: String,
    val aqiIndices: String,
    val concentrationsUnit: String,
    val ozone: String,
    val close: String,
    val addFavorite: String,
    val removeFavorite: String,
    val removeFavoriteOf: String,
    val noFavorites: String,
    val clearFavorites: String,
    val couldNotGetLocation: String,
    val locationPermissionDenied: String,
    val notificationsPermissionDenied: String,
    val locationRequired: String,
    val connectionError: String,
    val dataError: String,
    val updateAvailable: String,
    val updateVersion: String,
    val updateNow: String,
    val updateDismiss: String,
    val updateDownloading: String,
    val updateInstall: String,
    val updateRetry: String,
    val updateDownloadFailed: String,
    val updatePermissionNeeded: String,
    val rainAlertTitle: String,
    val rainAlertMessage: String,
    val extremeHeatTitle: String,
    val extremeHeatMessage: String,
    val extremeColdTitle: String,
    val extremeColdMessage: String,
    val settingsTitle: String,
    val appearance: String,
    val theme: String,
    val themeSystem: String,
    val themeLight: String,
    val themeDark: String,
    val themeHyperGlass: String,
    val units: String,
    val temperature: String,
    val celsius: String,
    val fahrenheit: String,
    val alerts: String,
    val rainStormAlerts: String,
    val rainStormAlertsDesc: String,
    val extremeTempAlerts: String,
    val extremeTempAlertsDesc: String,
    val alertsNote: String,
    val favoriteCities: String,
    val about: String,
    val version: String,
    val aboutText: String,
    val language: String,
    val windDirections: List<String>,
    val weather: WeatherStrings,
    val uvDescriptions: UvStrings,
    val moonPhases: MoonStrings,
    val airQualityDescriptions: AirQualityStrings,
    val inmet: InmetStrings
)

val LocalStrings = staticCompositionLocalOf { L10n.strings(AppLanguage.PT) }

object L10n {

    fun strings(language: AppLanguage): Strings = when (language) {
        AppLanguage.PT -> pt
        AppLanguage.EN -> en
        AppLanguage.ES -> es
    }

    private val pt = Strings(
        locale = Locale("pt", "BR"),
        appTitle = "Clima",
        appSubtitle = "Previsão atual e dos próximos dias",
        refresh = "Atualizar",
        openSettings = "Configurações",
        back = "Voltar",
        searchCity = "Buscar cidade",
        searchPlaceholder = "Ex.: São Paulo",
        citiesFound = "Cidades encontradas",
        noResults = "Nenhuma cidade encontrada para a sua busca.",
        favorites = "Favoritas",
        seeWeatherAroundYou = "Veja o clima ao seu redor",
        useLocationDescription = "Use a localização do dispositivo para obter a previsão automaticamente.",
        useMyLocation = "Usar minha localização",
        myLocation = "Minha localização",
        feelsLike = "Sensação de %1\$d°",
        updatedAt = "Atualizado às %s",
        now = "Agora",
        humidity = "Umidade",
        wind = "Vento",
        rain = "Chuva",
        direction = "Direção",
        sunrise = "Nascer do sol",
        sunset = "Poente",
        uvIndex = "Índice UV",
        uvShort = "UV",
        moon = "Lua",
        moonIllumination = "%1\$d%%",
        temperatureChartTitle = "Temperatura — próximas 24 horas",
        rainNext24h = "Chuva (24h)",
        highLabel = "Máx",
        lowLabel = "Mín",
        nextHours = "Próximas horas",
        sevenDayForecast = "Previsão para 7 dias",
        rainChance = "%1\$d%% chuva",
        airQuality = "Qualidade do ar",
        aqiIndices = "Índice europeu %1\$d · EUA %2\$d",
        concentrationsUnit = "Concentrações em µg/m³",
        ozone = "Ozônio",
        close = "Fechar",
        addFavorite = "Adicionar aos favoritos",
        removeFavorite = "Remover dos favoritos",
        removeFavoriteOf = "Remover %s",
        noFavorites = "Nenhuma cidade salva. Toque na estrela no clima para favoritar.",
        couldNotGetLocation = "Não foi possível obter sua localização",
        locationPermissionDenied = "A permissão de localização foi negada",
        notificationsPermissionDenied = "A permissão de notificações foi negada. Os alertas de clima não chegarão.",
        locationRequired = "Ative a localização nas configurações do dispositivo",
        connectionError = "Não foi possível conectar ao serviço de clima. Verifique sua internet.",
        dataError = "Os dados do serviço de clima parecem estar incompletos ou inválidos. Tente novamente.",
        updateAvailable = "Nova versão disponível",
        updateVersion = "Versão %s",
        updateNow = "Atualizar",
        updateDismiss = "Ignorar",
        updateDownloading = "Baixando atualização… %1\$d%%",
        updateInstall = "Instalar",
        updateRetry = "Tentar novamente",
        updateDownloadFailed = "Não foi possível baixar a atualização. Verifique sua internet.",
        updatePermissionNeeded = "Permita instalar apps para atualizar pelo Clima",
        rainAlertTitle = "Chance de chuva",
        rainAlertMessage = "Probabilidade de %1\$d%% hoje em %2\$s",
        extremeHeatTitle = "Calor extremo",
        extremeHeatMessage = "Máxima de %1\$d° hoje em %2\$s",
        extremeColdTitle = "Frio extremo",
        extremeColdMessage = "Mínima de %1\$d° hoje em %2\$s",
        settingsTitle = "Configurações",
        appearance = "Aparência",
        theme = "Tema",
        themeSystem = "Tema do sistema",
        themeLight = "Claro",
        themeDark = "Escuro",
        themeHyperGlass = "HyperGlass (vidro)",
        units = "Unidades",
        temperature = "Temperatura",
        celsius = "Celsius (°C)",
        fahrenheit = "Fahrenheit (°F)",
        alerts = "Alertas",
        rainStormAlerts = "Chuva e tempestade",
        rainStormAlertsDesc = "Avisa quando a chance de chuva for de 60% ou mais",
        extremeTempAlerts = "Temperatura extrema",
        extremeTempAlertsDesc = "Avisa máximas de 35° ou mais e mínimas de 5° ou menos",
        alertsNote = "Os alertas aparecem quando o app carrega ou atualiza o clima.",
        favoriteCities = "Cidades favoritas",
        about = "Sobre",
        version = "Versão",
        clearFavorites = "Limpar tudo",
        aboutText = "Previsão e qualidade do ar por Open-Meteo.",
        language = "Idioma",
        windDirections = listOf("N", "NE", "L", "SE", "S", "SO", "O", "NO"),
        weather = WeatherStrings(
            clear = "Céu limpo",
            mostlyClear = "Predominantemente limpo",
            partlyCloudy = "Parcialmente nublado",
            overcast = "Encoberto",
            fog = "Névoa",
            drizzle = "Garoa",
            freezingDrizzle = "Garoa congelante",
            rain = "Chuva",
            freezingRain = "Chuva congelante",
            snow = "Neve",
            snowGrains = "Grãos de neve",
            rainShowers = "Pancadas de chuva",
            snowShowers = "Pancadas de neve",
            thunderstorm = "Trovoada",
            thunderstormHail = "Trovoada com granizo",
            unknown = "Condição desconhecida"
        ),
        uvDescriptions = UvStrings(
            low = "Baixo",
            moderate = "Moderado",
            high = "Alto",
            veryHigh = "Muito alto",
            extreme = "Extremo"
        ),
        moonPhases = MoonStrings(
            newMoon = "Lua nova",
            waxingCrescent = "Crescente",
            firstQuarter = "Quarto crescente",
            waxingGibbous = "Gibosa crescente",
            fullMoon = "Lua cheia",
            waningGibbous = "Gibosa minguante",
            lastQuarter = "Quarto minguante",
            waningCrescent = "Minguante"
        ),
        airQualityDescriptions = AirQualityStrings(
            good = "Qualidade boa",
            fair = "Qualidade razoável",
            regular = "Qualidade regular",
            weak = "Qualidade fraca",
            veryPoor = "Qualidade muito ruim"
        ),
        inmet = InmetStrings(
            channelName = "Alertas do INMET",
            alertTitle = "Avisos do INMET",
            alertBody = "Há um aviso meteorológico ativo para esta localização.",
            instructions = "Instruções",
            source = "Fonte: INMET — Aviso Meteorológico",
            settingTitle = "Avisos do INMET",
            settingDescription = "Avisa sobre temporais, chuvas intensas, vendavais, granizo e ciclones na sua localização",
            potential = "Perigo Potencial",
            danger = "Perigo",
            greatDanger = "Grande Perigo",
            unknownSeverity = "Severidade desconhecida",
            cyclone = "Ciclone",
            thunderstorm = "Tempestade",
            heavyRain = "Chuva intensa",
            strongWind = "Vendaval",
            hail = "Granizo",
            lowHumidity = "Baixa umidade"
        )
    )

    private val en = Strings(
        locale = Locale.ENGLISH,
        appTitle = "Weather",
        appSubtitle = "Current forecast and the coming days",
        refresh = "Refresh",
        openSettings = "Settings",
        back = "Back",
        searchCity = "Search city",
        searchPlaceholder = "e.g. São Paulo",
        citiesFound = "Cities found",
        noResults = "No cities found for your search.",
        favorites = "Favorites",
        seeWeatherAroundYou = "See the weather around you",
        useLocationDescription = "Use device location to get the forecast automatically.",
        useMyLocation = "Use my location",
        myLocation = "My location",
        feelsLike = "Feels like %1\$d°",
        updatedAt = "Updated at %s",
        now = "Now",
        humidity = "Humidity",
        wind = "Wind",
        rain = "Rain",
        direction = "Direction",
        sunrise = "Sunrise",
        sunset = "Sunset",
        uvIndex = "UV index",
        uvShort = "UV",
        moon = "Moon",
        moonIllumination = "%1\$d%%",
        temperatureChartTitle = "Temperature — next 24 hours",
        rainNext24h = "Rain (24h)",
        highLabel = "Max",
        lowLabel = "Min",
        nextHours = "Next hours",
        sevenDayForecast = "7-day forecast",
        rainChance = "%1\$d%% rain",
        airQuality = "Air quality",
        aqiIndices = "European index %1\$d · US %2\$d",
        concentrationsUnit = "Concentrations in µg/m³",
        ozone = "Ozone",
        close = "Close",
        addFavorite = "Add to favorites",
        removeFavorite = "Remove from favorites",
        removeFavoriteOf = "Remove %s",
        noFavorites = "No saved cities. Tap the star on the weather card to favorite it.",
        couldNotGetLocation = "Could not get your location",
        locationPermissionDenied = "Location permission was denied",
        notificationsPermissionDenied = "Notification permission was denied. Weather alerts won't arrive.",
        locationRequired = "Enable location in your device settings",
        connectionError = "Could not connect to the weather service. Check your internet.",
        dataError = "The weather service data looks incomplete or invalid. Please try again.",
        updateAvailable = "New version available",
        updateVersion = "Version %s",
        updateNow = "Update",
        updateDismiss = "Dismiss",
        updateDownloading = "Downloading update… %1\$d%%",
        updateInstall = "Install",
        updateRetry = "Retry",
        updateDownloadFailed = "Could not download the update. Check your connection.",
        updatePermissionNeeded = "Allow app installs to update from Clima",
        rainAlertTitle = "Rain chance",
        rainAlertMessage = "%1\$d%% chance of rain today in %2\$s",
        extremeHeatTitle = "Extreme heat",
        extremeHeatMessage = "High of %1\$d° today in %2\$s",
        extremeColdTitle = "Extreme cold",
        extremeColdMessage = "Low of %1\$d° today in %2\$s",
        settingsTitle = "Settings",
        appearance = "Appearance",
        theme = "Theme",
        themeSystem = "System theme",
        themeLight = "Light",
        themeDark = "Dark",
        themeHyperGlass = "HyperGlass (glass)",
        units = "Units",
        temperature = "Temperature",
        celsius = "Celsius (°C)",
        fahrenheit = "Fahrenheit (°F)",
        alerts = "Alerts",
        rainStormAlerts = "Rain and storms",
        rainStormAlertsDesc = "Alerts when the rain chance is 60% or higher",
        extremeTempAlerts = "Extreme temperature",
        extremeTempAlertsDesc = "Alerts on highs of 35° or more and lows of 5° or less",
        alertsNote = "Alerts appear when the app loads or refreshes the weather.",
        favoriteCities = "Favorite cities",
        about = "About",
        version = "Version",
        clearFavorites = "Clear all",
        aboutText = "Forecast and air quality by Open-Meteo.",
        language = "Language",
        windDirections = listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW"),
        weather = WeatherStrings(
            clear = "Clear sky",
            mostlyClear = "Mainly clear",
            partlyCloudy = "Partly cloudy",
            overcast = "Overcast",
            fog = "Fog",
            drizzle = "Drizzle",
            freezingDrizzle = "Freezing drizzle",
            rain = "Rain",
            freezingRain = "Freezing rain",
            snow = "Snow",
            snowGrains = "Snow grains",
            rainShowers = "Rain showers",
            snowShowers = "Snow showers",
            thunderstorm = "Thunderstorm",
            thunderstormHail = "Thunderstorm with hail",
            unknown = "Unknown condition"
        ),
        uvDescriptions = UvStrings(
            low = "Low",
            moderate = "Moderate",
            high = "High",
            veryHigh = "Very high",
            extreme = "Extreme"
        ),
        moonPhases = MoonStrings(
            newMoon = "New moon",
            waxingCrescent = "Waxing crescent",
            firstQuarter = "First quarter",
            waxingGibbous = "Waxing gibbous",
            fullMoon = "Full moon",
            waningGibbous = "Waning gibbous",
            lastQuarter = "Last quarter",
            waningCrescent = "Waning crescent"
        ),
        airQualityDescriptions = AirQualityStrings(
            good = "Good quality",
            fair = "Fair quality",
            regular = "Moderate quality",
            weak = "Poor quality",
            veryPoor = "Very poor quality"
        ),
        inmet = InmetStrings(
            channelName = "INMET alerts",
            alertTitle = "INMET warnings",
            alertBody = "There is an active weather warning for this location.",
            instructions = "Instructions",
            source = "Source: INMET — Weather Warning",
            settingTitle = "INMET warnings",
            settingDescription = "Alerts about storms, heavy rain, strong winds, hail and cyclones in your area",
            potential = "Danger Potential",
            danger = "Danger",
            greatDanger = "Great Danger",
            unknownSeverity = "Unknown severity",
            cyclone = "Cyclone",
            thunderstorm = "Thunderstorm",
            heavyRain = "Heavy rain",
            strongWind = "Strong wind",
            hail = "Hail",
            lowHumidity = "Low humidity"
        )
    )

    private val es = Strings(
        locale = Locale("es"),
        appTitle = "Clima",
        appSubtitle = "Pronóstico actual y de los próximos días",
        refresh = "Actualizar",
        openSettings = "Configuración",
        back = "Volver",
        searchCity = "Buscar ciudad",
        searchPlaceholder = "Ej.: São Paulo",
        citiesFound = "Ciudades encontradas",
        noResults = "No se encontraron ciudades para tu búsqueda.",
        favorites = "Favoritas",
        seeWeatherAroundYou = "Ve el clima a tu alrededor",
        useLocationDescription = "Usa la ubicación del dispositivo para obtener el pronóstico automáticamente.",
        useMyLocation = "Usar mi ubicación",
        myLocation = "Mi ubicación",
        feelsLike = "Sensación de %1\$d°",
        updatedAt = "Actualizado a las %s",
        now = "Ahora",
        humidity = "Humedad",
        wind = "Viento",
        rain = "Lluvia",
        direction = "Dirección",
        sunrise = "Salida del sol",
        sunset = "Puesta del sol",
        uvIndex = "Índice UV",
        uvShort = "UV",
        moon = "Luna",
        moonIllumination = "%1\$d%%",
        temperatureChartTitle = "Temperatura — próximas 24 horas",
        rainNext24h = "Lluvia (24h)",
        highLabel = "Máx",
        lowLabel = "Mín",
        nextHours = "Próximas horas",
        sevenDayForecast = "Pronóstico de 7 días",
        rainChance = "%1\$d%% lluvia",
        airQuality = "Calidad del aire",
        aqiIndices = "Índice europeo %1\$d · EE. UU. %2\$d",
        concentrationsUnit = "Concentraciones en µg/m³",
        ozone = "Ozono",
        close = "Cerrar",
        addFavorite = "Añadir a favoritos",
        removeFavorite = "Quitar de favoritos",
        removeFavoriteOf = "Quitar %s",
        noFavorites = "Ninguna ciudad guardada. Toca la estrella en el clima para guardarla.",
        couldNotGetLocation = "No se pudo obtener tu ubicación",
        locationPermissionDenied = "Se denegó el permiso de ubicación",
        notificationsPermissionDenied = "Se denegó el permiso de notificaciones. Los alertas del clima no llegarán.",
        locationRequired = "Activa la ubicación en los ajustes del dispositivo",
        connectionError = "No se pudo conectar con el servicio del clima. Revisa tu internet.",
        dataError = "Los datos del servicio del clima parecen incompletos o inválidos. Inténtalo de nuevo.",
        updateAvailable = "Nueva versión disponible",
        updateVersion = "Versión %s",
        updateNow = "Actualizar",
        updateDismiss = "Omitir",
        updateDownloading = "Descargando la actualización… %1\$d%%",
        updateInstall = "Instalar",
        updateRetry = "Reintentar",
        updateDownloadFailed = "No se pudo descargar la actualización. Verifica tu conexión.",
        updatePermissionNeeded = "Permite instalar apps para actualizar desde Clima",
        rainAlertTitle = "Probabilidad de lluvia",
        rainAlertMessage = "%1\$d%% de probabilidad de lluvia hoy en %2\$s",
        extremeHeatTitle = "Calor extremo",
        extremeHeatMessage = "Máxima de %1\$d° hoy en %2\$s",
        extremeColdTitle = "Frío extremo",
        extremeColdMessage = "Mínima de %1\$d° hoy en %2\$s",
        settingsTitle = "Configuración",
        appearance = "Apariencia",
        theme = "Tema",
        themeSystem = "Tema del sistema",
        themeLight = "Claro",
        themeDark = "Oscuro",
        themeHyperGlass = "HyperGlass (vidrio)",
        units = "Unidades",
        temperature = "Temperatura",
        celsius = "Celsius (°C)",
        fahrenheit = "Fahrenheit (°F)",
        alerts = "Alertas",
        rainStormAlerts = "Lluvia y tormentas",
        rainStormAlertsDesc = "Avisa cuando la probabilidad de lluvia sea del 60% o más",
        extremeTempAlerts = "Temperatura extrema",
        extremeTempAlertsDesc = "Avisa máximas de 35° o más y mínimas de 5° o menos",
        alertsNote = "Las alertas aparecen cuando la app carga o actualiza el clima.",
        favoriteCities = "Ciudades favoritas",
        about = "Acerca de",
        version = "Versión",
        clearFavorites = "Borrar todo",
        aboutText = "Pronóstico y calidad del aire por Open-Meteo.",
        language = "Idioma",
        windDirections = listOf("N", "NE", "E", "SE", "S", "SO", "O", "NO"),
        weather = WeatherStrings(
            clear = "Cielo despejado",
            mostlyClear = "Mayormente despejado",
            partlyCloudy = "Parcialmente nublado",
            overcast = "Cubierto",
            fog = "Niebla",
            drizzle = "Llovizna",
            freezingDrizzle = "Llovizna helada",
            rain = "Lluvia",
            freezingRain = "Lluvia helada",
            snow = "Nieve",
            snowGrains = "Granos de nieve",
            rainShowers = "Chubascos de lluvia",
            snowShowers = "Chubascos de nieve",
            thunderstorm = "Tormenta eléctrica",
            thunderstormHail = "Tormenta con granizo",
            unknown = "Condición desconocida"
        ),
        uvDescriptions = UvStrings(
            low = "Bajo",
            moderate = "Moderado",
            high = "Alto",
            veryHigh = "Muy alto",
            extreme = "Extremo"
        ),
        moonPhases = MoonStrings(
            newMoon = "Luna nueva",
            waxingCrescent = "Creciente",
            firstQuarter = "Cuarto creciente",
            waxingGibbous = "Gibosa creciente",
            fullMoon = "Luna llena",
            waningGibbous = "Gibosa menguante",
            lastQuarter = "Cuarto menguante",
            waningCrescent = "Menguante"
        ),
        airQualityDescriptions = AirQualityStrings(
            good = "Calidad buena",
            fair = "Calidad razonable",
            regular = "Calidad regular",
            weak = "Calidad débil",
            veryPoor = "Calidad muy mala"
        ),
        inmet = InmetStrings(
            channelName = "Alertas del INMET",
            alertTitle = "Avisos del INMET",
            alertBody = "Hay un aviso meteorológico activo para esta ubicación.",
            instructions = "Instrucciones",
            source = "Fuente: INMET — Aviso Meteorológico",
            settingTitle = "Avisos del INMET",
            settingDescription = "Avisa sobre tormentas, lluvias intensas, vendavales, granizo y ciclones en tu ubicación",
            potential = "Peligro Potencial",
            danger = "Peligro",
            greatDanger = "Gran Peligro",
            unknownSeverity = "Severidad desconocida",
            cyclone = "Ciclón",
            thunderstorm = "Tormenta",
            heavyRain = "Lluvia intensa",
            strongWind = "Vendaval",
            hail = "Granizo",
            lowHumidity = "Baja humedad"
        )
    )
}
