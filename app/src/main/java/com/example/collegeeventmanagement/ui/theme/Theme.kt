package com.example.collegeeventmanagement.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = IndigoPrimaryLight,
    onPrimary = Color(0xFF1E1B4B),
    primaryContainer = IndigoContainerDark,
    onPrimaryContainer = Color(0xFFE0E7FF),
    secondary = CoralSecondaryLight,
    onSecondary = Color(0xFF500724),
    secondaryContainer = CoralContainerDark,
    onSecondaryContainer = Color(0xFFFCE7F3),
    tertiary = TealTertiaryLight,
    onTertiary = Color(0xFF042F2E),
    tertiaryContainer = TealContainerDark,
    onTertiaryContainer = Color(0xFFCCFBF1),
    background = CampusBackgroundDark,
    onBackground = Color(0xFFF1F5F9),
    surface = CampusSurfaceDark,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = CampusSurfaceVariantDark,
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0xFF475569)
)

private val LightColorScheme = lightColorScheme(
    primary = IndigoPrimary,
    onPrimary = Color.White,
    primaryContainer = IndigoContainer,
    onPrimaryContainer = OnIndigoContainer,
    secondary = CoralSecondary,
    onSecondary = Color.White,
    secondaryContainer = CoralContainer,
    onSecondaryContainer = OnCoralContainer,
    tertiary = TealTertiary,
    onTertiary = Color.White,
    tertiaryContainer = TealContainer,
    onTertiaryContainer = OnTealContainer,
    background = CampusBackgroundLight,
    onBackground = Color(0xFF111827),
    surface = CampusSurfaceLight,
    onSurface = Color(0xFF111827),
    surfaceVariant = CampusSurfaceVariantLight,
    onSurfaceVariant = Color(0xFF4B5563),
    outline = CampusOutlineLight
)

@Composable
fun CollegeeventmanagementTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
