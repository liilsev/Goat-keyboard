package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val GoatDarkColorScheme = darkColorScheme(
    primary = GlacialCyan,
    onPrimary = ObsidianVoid,
    primaryContainer = ObsidianElevated,
    onPrimaryContainer = GlacialCyan,
    secondary = SoftAmethyst,
    onSecondary = ObsidianVoid,
    secondaryContainer = ObsidianElevated,
    onSecondaryContainer = CrystalWhite,
    tertiary = AuroraTeal,
    onTertiary = ObsidianVoid,
    background = ObsidianVoid,
    onBackground = CrystalWhite,
    surface = ObsidianDeep,
    onSurface = CrystalWhite,
    surfaceVariant = ObsidianSurface,
    onSurfaceVariant = FrostSecondary,
    outline = GlassRimMid,
    outlineVariant = GlassRimDim,
    error = GlassError,
    onError = ObsidianVoid
)

private val GoatShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GoatDarkColorScheme,
        typography = AppTypography,
        shapes = GoatShapes,
        content = content
    )
}
