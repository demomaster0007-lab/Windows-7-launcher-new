package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val AeroLightColors = lightColorScheme(
    primary = AeroRoyalBlue,
    onPrimary = Color.White,
    primaryContainer = AeroRibbonBlue,
    onPrimaryContainer = AeroDeepBlue,
    secondary = AeroSkyBlue,
    onSecondary = Color.White,
    secondaryContainer = AeroIceHighlight,
    onSecondaryContainer = AeroDeepBlue,
    background = AeroWindowSurface,
    onBackground = AeroTextPrimary,
    surface = Color.White,
    onSurface = AeroTextPrimary,
    surfaceVariant = AeroSidebarBg,
    onSurfaceVariant = AeroTextSecondary,
    outline = AeroDivider,
    error = AeroCloseRed,
    onError = Color.White
)

private val AeroDarkColors = darkColorScheme(
    primary = AeroSkyBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1E3A5F),
    onPrimaryContainer = AeroIceHighlight,
    secondary = Color(0xFF38BDF8),
    onSecondary = DarkGlassTint,
    background = DarkWindowContent,
    onBackground = DarkTextPrimary,
    surface = DarkSlateSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
    error = AeroCloseRed,
    onError = Color.White
)

private val AeroShapes = Shapes(
    small = RoundedCornerShape(3.dp),
    medium = RoundedCornerShape(6.dp),
    large = RoundedCornerShape(8.dp)
)

@Composable
fun Aero7Theme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) AeroDarkColors else AeroLightColors,
        typography = AeroTypography,
        shapes = AeroShapes,
        content = content
    )
}
