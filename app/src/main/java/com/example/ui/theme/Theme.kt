package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val NoteMasterDarkColorScheme = darkColorScheme(
    primary = RoyalGold,
    onPrimary = ObsidianVoid,
    primaryContainer = IndigoElevated,
    onPrimaryContainer = AmberGlow,
    secondary = NeuralCyan,
    onSecondary = ObsidianVoid,
    secondaryContainer = CyanMuted,
    onSecondaryContainer = StarWhite,
    tertiary = EmeraldStudy,
    onTertiary = ObsidianVoid,
    background = ObsidianVoid,
    onBackground = StarWhite,
    surface = IndigoNight,
    onSurface = StarWhite,
    surfaceVariant = IndigoSurface,
    onSurfaceVariant = SlateSilver,
    outline = IndigoBorder,
    outlineVariant = IndigoElevated,
    error = RoseAlert,
    onError = ObsidianVoid
)

val NoteMasterShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NoteMasterTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NoteMasterDarkColorScheme,
        typography = NoteMasterTypography,
        shapes = NoteMasterShapes,
        content = content
    )
}
