package com.streaknotfound.app.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

private val DarkM3Scheme = darkColorScheme(
    primary = StreakPalette.Primary,
    onPrimary = StreakPalette.OnPrimary,
    secondary = StreakPalette.Secondary,
    onSecondary = StreakPalette.OnSecondary,
    background = StreakPalette.Surface,
    onBackground = StreakPalette.OnSurface,
    surface = StreakPalette.SurfaceDark,
    onSurface = StreakPalette.OnSurfaceDark,
    error = StreakPalette.Error,
    onError = StreakPalette.OnError,
    outline = StreakPalette.Outline
)

private val LightM3Scheme = lightColorScheme(
    primary = StreakPalette.Primary,
    onPrimary = StreakPalette.OnPrimary,
    secondary = StreakPalette.Secondary,
    onSecondary = StreakPalette.OnSecondary,
    background = StreakPalette.SurfaceLight,
    onBackground = StreakPalette.OnSurfaceLight,
    surface = StreakPalette.SurfacePaper,
    onSurface = StreakPalette.OnSurfacePaper,
    error = StreakPalette.Error,
    onError = StreakPalette.OnError,
    outline = StreakPalette.Outline
)

@Composable
fun StreakTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val streakColors = if (darkTheme) DarkStreakColors else LightStreakColors
    val m3Scheme = if (darkTheme) DarkM3Scheme else LightM3Scheme

    CompositionLocalProvider(LocalStreakColors provides streakColors) {
        MaterialTheme(
            colorScheme = m3Scheme,
            typography = StreakMaterialTypography,
            content = content
        )
    }
}

object StreakThemeDefaults {
    val colors: StreakColors
        @Composable get() = LocalStreakColors.current
}
