package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val AtlasDarkColorScheme = darkColorScheme(
    primary = AtlasBlue,
    onPrimary = AtlasTextWhite,
    primaryContainer = AtlasHeaderNavy,
    onPrimaryContainer = AtlasTextWhite,
    secondary = AtlasTeal,
    onSecondary = AtlasObsidian,
    secondaryContainer = AtlasTealBg,
    onSecondaryContainer = AtlasTeal,
    tertiary = AtlasGold,
    onTertiary = AtlasObsidian,
    tertiaryContainer = AtlasGoldBg,
    onTertiaryContainer = AtlasGold,
    background = AtlasObsidian,
    onBackground = AtlasTextPrimary,
    surface = AtlasPanel,
    onSurface = AtlasTextPrimary,
    surfaceVariant = AtlasBoxFill,
    onSurfaceVariant = AtlasLightBlue,
    surfaceContainerLowest = AtlasObsidian,
    surfaceContainerLow = AtlasPanel,
    surfaceContainer = AtlasPanelAlt,
    surfaceContainerHigh = AtlasBoxFill,
    surfaceContainerHighest = AtlasHeaderNavy,
    outline = AtlasBorder,
    outlineVariant = AtlasDivider,
    error = AtlasErrorRed,
    onError = AtlasObsidian,
    errorContainer = AtlasErrorBg,
    onErrorContainer = AtlasErrorRed
)

private val AtlasShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun AtlasPdfTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AtlasDarkColorScheme,
        typography = AtlasTypography,
        shapes = AtlasShapes,
        content = content
    )
}
