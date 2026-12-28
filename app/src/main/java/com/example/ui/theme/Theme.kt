package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorTokenHighest = androidx.compose.ui.graphics.Color(0xFF263652)
private val ColorTokenOutlineVariant = androidx.compose.ui.graphics.Color(0xFF1C283D)

private val SelvaDarkColorScheme = darkColorScheme(
    primary = ByteCyan,
    onPrimary = ObsidianBg,
    primaryContainer = ByteCyanContainer,
    onPrimaryContainer = OnByteCyanContainer,
    secondary = YouTubeCrimson,
    onSecondary = IceWhite,
    secondaryContainer = YouTubeCrimsonContainer,
    onSecondaryContainer = OnYouTubeCrimsonContainer,
    tertiary = EmeraldOk,
    onTertiary = ObsidianBg,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = IceWhite,
    background = ObsidianBg,
    onBackground = IceWhite,
    surface = DeepNavySurface,
    onSurface = IceWhite,
    surfaceVariant = ElevatedCard,
    onSurfaceVariant = SlateMuted,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = DeepNavySurface,
    surfaceContainer = ElevatedCard,
    surfaceContainerHigh = ElevatedCardHigh,
    surfaceContainerHighest = ColorTokenHighest,
    outline = OutlineSubtle,
    outlineVariant = ColorTokenOutlineVariant,
    error = YouTubeCrimson,
    onError = IceWhite,
    errorContainer = YouTubeCrimsonContainer,
    onErrorContainer = OnYouTubeCrimsonContainer,
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun SelvasByteCodeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SelvaDarkColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
