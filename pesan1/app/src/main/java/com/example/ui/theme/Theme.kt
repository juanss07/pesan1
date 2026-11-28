package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MidnightGalaxyColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = GalaxyBgPrimary,
    primaryContainer = GoldDark,
    onPrimaryContainer = GalaxyTextPrimary,
    secondary = GoldSecondary,
    onSecondary = GalaxyBgPrimary,
    secondaryContainer = GalaxyCardBg,
    onSecondaryContainer = GalaxyTextPrimary,
    tertiary = GoldSecondary,
    onTertiary = GalaxyBgPrimary,
    background = GalaxyBgPrimary,
    onBackground = GalaxyTextPrimary,
    surface = GalaxyCardBg,
    onSurface = GalaxyTextPrimary,
    surfaceVariant = GalaxyBgSecondary,
    onSurfaceVariant = GalaxyTextSecondary,
    outline = GoldBorder,
    outlineVariant = GalaxySliderBorder,
)

private val UniverseShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(20.dp),
)

@Composable
fun UniverseArchiveTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MidnightGalaxyColorScheme,
        typography = UniverseTypography,
        shapes = UniverseShapes,
        content = content
    )
}
