package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val NexaTubeDarkColorScheme = darkColorScheme(
    primary = NeonPurple,
    onPrimary = ObsidianBlack,
    primaryContainer = DeepVioletContainer,
    onPrimaryContainer = NeonVioletBright,
    secondary = ElectricCyan,
    onSecondary = ObsidianBlack,
    secondaryContainer = DeepBlueContainer,
    onSecondaryContainer = ElectricCyan,
    tertiary = IndigoGlow,
    onTertiary = TextPrimary,
    background = ObsidianBlack,
    onBackground = TextPrimary,
    surface = DeepSpace,
    onSurface = TextPrimary,
    surfaceVariant = ElevatedCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = DeepSpace,
    surfaceContainer = ElevatedCard,
    surfaceContainerHigh = GlassSurface,
    surfaceContainerHighest = SubtleBorder,
    outline = SubtleBorder,
    outlineVariant = GlassSurface,
    error = ErrorRose,
    onError = ObsidianBlack
)

val NexaTubeShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NexaTubeTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NexaTubeDarkColorScheme,
        typography = NexaTubeTypography,
        shapes = NexaTubeShapes,
        content = content
    )
}
