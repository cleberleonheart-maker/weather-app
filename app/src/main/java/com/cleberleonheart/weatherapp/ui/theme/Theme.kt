package com.cleberleonheart.weatherapp.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import com.cleberleonheart.weatherapp.settings.ThemeMode

object HyperGlass {
    val Rim = Color(0x3DFFFFFF)
    val GlassSurface = Color(0xD90E1E33)
    val Glow = Color(0x404C8DFF)
    val BackgroundTop = Color(0xFF0B1A2E)
    val BackgroundBottom = Color(0xFF060D18)
    val Accent = Color(0xFF4C8DFF)
    val Sun = Color(0xFFFFD166)
}

private val DarkColors = darkColorScheme(
    primary = Color(0xFF7FB0FF),
    secondary = Color(0xFF9FC3FF),
    tertiary = HyperGlass.Sun,
    background = Color(0xFF07121F),
    surface = Color(0xFF0E1E33),
    onPrimary = Color(0xFF04101E),
    onSecondary = Color(0xFF04101E),
    onBackground = Color(0xFFF2F6FC),
    onSurface = Color(0xFFF2F6FC),
    onSurfaceVariant = Color(0xFF9FB0C3)
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF2563EB),
    secondary = Color(0xFF3B82F6),
    tertiary = Color(0xFFD97706),
    background = Color(0xFFF4F7FC),
    surface = Color(0xFFFFFFFF),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF101828),
    onSurface = Color(0xFF101828),
    onSurfaceVariant = Color(0xFF5B6B82)
)

@Composable
fun WeatherAppTheme(themeMode: ThemeMode, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK, ThemeMode.HYPERGLASS -> true
    }
    val colorScheme = when {
        themeMode == ThemeMode.HYPERGLASS -> if (dark) DarkColors else LightColors
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        else -> if (dark) DarkColors else LightColors
    }
    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
