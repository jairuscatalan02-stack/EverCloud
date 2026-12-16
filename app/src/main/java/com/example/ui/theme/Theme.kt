package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = CyanPrimary,
    onPrimary = OnCyanPrimary,
    primaryContainer = CyanContainer,
    onPrimaryContainer = OnCyanContainer,
    secondary = SkySecondary,
    onSecondary = OnSkySecondary,
    secondaryContainer = SkyContainer,
    onSecondaryContainer = OnSkyContainer,
    tertiary = EmeraldTertiary,
    onTertiary = OnEmeraldTertiary,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = OnEmeraldContainer,
    background = ObsidianBg,
    onBackground = TextPrimaryDark,
    surface = ObsidianSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceVariant,
    surfaceContainerHigh = ObsidianCardElevated,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineSubtle,
    error = RoseError,
    onError = OnRoseError,
    errorContainer = RoseErrorContainer,
    onErrorContainer = OnRoseErrorContainer
)

private val LightColorScheme = lightColorScheme(
    primary = CyanPrimaryLight,
    onPrimary = CloudLightSurface,
    primaryContainer = OnCyanContainer,
    onPrimaryContainer = OnCyanPrimary,
    secondary = SkySecondaryLight,
    onSecondary = CloudLightSurface,
    secondaryContainer = OnSkyContainer,
    onSecondaryContainer = OnSkySecondary,
    tertiary = EmeraldTertiaryLight,
    onTertiary = CloudLightSurface,
    tertiaryContainer = OnEmeraldContainer,
    onTertiaryContainer = OnEmeraldTertiary,
    background = CloudLightBg,
    onBackground = TextPrimaryLight,
    surface = CloudLightSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = CloudLightSurfaceVariant,
    onSurfaceVariant = TextSecondaryLight,
    outline = CloudLightOutline,
    error = RoseError,
    onError = CloudLightSurface
)

val EverCloudShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun EverCloudTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = EverCloudTypography,
        shapes = EverCloudShapes,
        content = content
    )
}
