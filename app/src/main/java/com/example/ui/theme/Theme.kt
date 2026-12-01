package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    DARK("Dark"),
    LIGHT("Light")
}

private val DarkColorScheme = darkColorScheme(
    primary = StudioAmber,
    onPrimary = ObsidianBg,
    primaryContainer = Color(0xFF332012),
    onPrimaryContainer = StudioAmberLight,
    secondary = StudioTeal,
    onSecondary = ObsidianBg,
    secondaryContainer = Color(0xFF12302E),
    onSecondaryContainer = StudioTeal,
    tertiary = StudioAmberLight,
    background = ObsidianBg,
    onBackground = ObsidianTextPrimary,
    surface = ObsidianSurface,
    onSurface = ObsidianTextPrimary,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = ObsidianTextSecondary,
    outline = ObsidianBorder,
    error = StudioCoral,
    onError = ObsidianBg
)

private val LightColorScheme = lightColorScheme(
    primary = StudioAmberDeep,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE4D1),
    onPrimaryContainer = StudioAmberDeep,
    secondary = StudioTealDark,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCFBF1),
    onSecondaryContainer = StudioTealDark,
    tertiary = StudioAmber,
    background = CeramicBg,
    onBackground = CeramicTextPrimary,
    surface = CeramicSurface,
    onSurface = CeramicTextPrimary,
    surfaceVariant = CeramicSurfaceHigh,
    onSurfaceVariant = CeramicTextSecondary,
    outline = CeramicBorder,
    error = StudioCoralDark,
    onError = Color.White
)

private val ApexShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

val LocalCalcPalette = staticCompositionLocalOf { DarkCalcPalette }

object ApexTheme {
    val calcPalette: CalcPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalCalcPalette.current
}

@Composable
fun ApexCalcTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    val colorScheme = if (isDark) DarkColorScheme else LightColorScheme
    val calcPalette = if (isDark) DarkCalcPalette else LightCalcPalette

    CompositionLocalProvider(LocalCalcPalette provides calcPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ApexTypography,
            shapes = ApexShapes,
            content = content
        )
    }
}
