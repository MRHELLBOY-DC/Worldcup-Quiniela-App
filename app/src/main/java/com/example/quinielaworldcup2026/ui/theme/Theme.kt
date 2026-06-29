package com.example.quinielaworldcup2026.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = WorldCupBlue700,
    onPrimary = WorldCupWhite,
    primaryContainer = WorldCupSky100,
    onPrimaryContainer = WorldCupBlue900,
    secondary = WorldCupGold500,
    onSecondary = WorldCupBlue900,
    secondaryContainer = WorldCupGold300,
    onSecondaryContainer = WorldCupBlue900,
    tertiary = WorldCupGreen500,
    onTertiary = WorldCupWhite,
    tertiaryContainer = WorldCupGreen100,
    onTertiaryContainer = WorldCupBlue900,
    error = WorldCupRed500,
    background = WorldCupSurfaceAlt,
    onBackground = WorldCupInk,
    surface = WorldCupWhite,
    onSurface = WorldCupInk,
    surfaceVariant = WorldCupSurface,
    onSurfaceVariant = WorldCupMuted,
    outline = WorldCupMuted,
    outlineVariant = WorldCupLine
)

private val DarkColorScheme = darkColorScheme(
    primary = WorldCupGold500,
    onPrimary = WorldCupBlue900,
    primaryContainer = WorldCupBlue800,
    onPrimaryContainer = WorldCupWhite,
    secondary = WorldCupGold300,
    onSecondary = WorldCupBlue900,
    secondaryContainer = WorldCupBlue700,
    onSecondaryContainer = WorldCupWhite,
    tertiary = WorldCupGreen500,
    onTertiary = WorldCupWhite,
    tertiaryContainer = WorldCupBlue800,
    onTertiaryContainer = WorldCupWhite,
    error = WorldCupRed500,
    background = WorldCupBlue900,
    onBackground = WorldCupWhite,
    surface = WorldCupBlue800,
    onSurface = WorldCupWhite,
    surfaceVariant = WorldCupBlue700,
    onSurfaceVariant = WorldCupSky100,
    outline = WorldCupGold300,
    outlineVariant = WorldCupBlue700
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun QuinelaWorldCup2026Theme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
