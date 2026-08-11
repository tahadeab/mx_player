package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.data.model.MXThemeMode

private val MXSophisticatedDarkColorScheme = darkColorScheme(
    primary = MXIndigoPrimary,
    onPrimary = Color.White,
    primaryContainer = MXIndigoPrimaryVariant,
    onPrimaryContainer = Color.White,
    secondary = MXIndigoAccent,
    onSecondary = Color.Black,
    tertiary = MXAmberAccent,
    background = MXSophisticatedBackground,
    onBackground = MXTextPrimary,
    surface = MXSophisticatedSurface,
    onSurface = MXTextPrimary,
    surfaceVariant = MXSophisticatedSurfaceVariant,
    onSurfaceVariant = MXTextSecondary,
    outline = MXSophisticatedBorder
)

private val MXClassicDarkColorScheme = darkColorScheme(
    primary = MXBluePrimary,
    onPrimary = Color.White,
    primaryContainer = MXBluePrimaryVariant,
    onPrimaryContainer = Color.White,
    secondary = MXCyanAccent,
    onSecondary = Color.Black,
    tertiary = MXGoldAccent,
    background = MXDarkBackground,
    onBackground = MXTextPrimary,
    surface = MXDarkSurface,
    onSurface = MXTextPrimary,
    surfaceVariant = MXDarkSurfaceVariant,
    onSurfaceVariant = MXTextSecondary
)

private val MXAmoledColorScheme = darkColorScheme(
    primary = MXIndigoPrimary,
    onPrimary = Color.White,
    secondary = MXIndigoAccent,
    tertiary = MXAmberAccent,
    background = MXAmoledBackground,
    onBackground = MXTextPrimary,
    surface = MXAmoledSurface,
    onSurface = MXTextPrimary,
    surfaceVariant = MXAmoledSurfaceVariant,
    onSurfaceVariant = MXTextSecondary
)

private val MXLightColorScheme = lightColorScheme(
    primary = MXIndigoPrimary,
    onPrimary = Color.White,
    secondary = MXIndigoAccent,
    tertiary = MXAmberAccent,
    background = MXLightBackground,
    onBackground = MXLightTextPrimary,
    surface = MXLightSurface,
    onSurface = MXLightTextPrimary,
    surfaceVariant = MXLightSurfaceVariant,
    onSurfaceVariant = MXLightTextSecondary
)

@Composable
fun MXPlayerTheme(
    themeMode: MXThemeMode = MXThemeMode.SOPHISTICATED_DARK,
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeMode) {
        MXThemeMode.SOPHISTICATED_DARK -> MXSophisticatedDarkColorScheme
        MXThemeMode.CLASSIC_DARK, MXThemeMode.CYBER_BLUE -> MXClassicDarkColorScheme
        MXThemeMode.AMOLED_BLACK -> MXAmoledColorScheme
        MXThemeMode.SUNSET_GOLD -> MXSophisticatedDarkColorScheme.copy(primary = MXAmberAccent)
        MXThemeMode.LIGHT_BLUE -> MXLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
