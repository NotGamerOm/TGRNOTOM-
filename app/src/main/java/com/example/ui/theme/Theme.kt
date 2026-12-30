package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = Color(0xFF141000),
    primaryContainer = GoldMuted,
    onPrimaryContainer = GoldBright,
    secondary = NeonOrange,
    onSecondary = Color(0xFF1A0800),
    secondaryContainer = Color(0xFF3A1A0A),
    onSecondaryContainer = Color(0xFFFFB88A),
    tertiary = NeonCrimson,
    onTertiary = Color.White,
    tertiaryContainer = NeonCrimsonSoft,
    onTertiaryContainer = Color(0xFFFF9AA3),
    background = ObsidianBg,
    onBackground = TextPrimaryDark,
    surface = ObsidianSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = ObsidianSurfaceElevated,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLowest = Color(0xFF050507),
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceElevated,
    surfaceContainerHigh = ObsidianSurfaceHigh,
    surfaceContainerHighest = Color(0xFF2B2B3B),
    outline = ObsidianBorder,
    outlineVariant = Color(0xFF22222C),
    error = NeonCrimson,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = GoldLightPrimary,
    onPrimary = Color.White,
    primaryContainer = GoldLightContainer,
    onPrimaryContainer = Color(0xFF2E1E00),
    secondary = OrangeLightSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFDFCC),
    onSecondaryContainer = Color(0xFF3D1200),
    tertiary = CrimsonLightError,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFDADF),
    onTertiaryContainer = Color(0xFF42000B),
    background = LightBg,
    onBackground = TextPrimaryLight,
    surface = LightSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = LightSurfaceElevated,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFBF9F3),
    surfaceContainer = LightSurfaceElevated,
    surfaceContainerHigh = LightSurfaceHigh,
    surfaceContainerHighest = Color(0xFFDDD5C2),
    outline = LightBorder,
    outlineVariant = Color(0xFFE5DECC),
    error = CrimsonLightError,
    onError = Color.White
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun FreeFireSensiTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
