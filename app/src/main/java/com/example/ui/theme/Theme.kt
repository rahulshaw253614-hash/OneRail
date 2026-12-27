package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val OneRailLightColorScheme = lightColorScheme(
    primary = RailCobalt,
    onPrimary = Color.White,
    primaryContainer = RailIce,
    onPrimaryContainer = RailDeepNavy,
    secondary = RailSky,
    onSecondary = Color.White,
    secondaryContainer = RailIceStrong,
    onSecondaryContainer = RailDeepNavy,
    tertiary = RailCyan,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = Color(0xFFE4ECF6),
    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorRedBg
)

private val OneRailDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = RailDeepNavy,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = RailIce,
    secondary = Color(0xFF8AB4F8),
    onSecondary = RailDeepNavy,
    secondaryContainer = Color(0xFF1A3A6E),
    onSecondaryContainer = RailIce,
    tertiary = Color(0xFF38BDF8),
    onTertiary = Color(0xFF003549),
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = Color(0xFF1F3356),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

private val OneRailShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun OneRailTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    isHindi: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) OneRailDarkColorScheme else OneRailLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = buildOneRailTypography(isHindi = isHindi),
        shapes = OneRailShapes,
        content = content
    )
}
