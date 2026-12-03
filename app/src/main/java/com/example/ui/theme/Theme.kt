package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val NusaColorScheme = lightColorScheme(
    primary = KairoTeal,
    onPrimary = Color.White,
    primaryContainer = KairoTealSoft,
    onPrimaryContainer = KairoTealDark,
    secondary = KairoGold,
    onSecondary = SepiaInk,
    secondaryContainer = KairoGoldSoft,
    onSecondaryContainer = SepiaInk,
    tertiary = KairoLavender,
    onTertiary = Color.White,
    tertiaryContainer = KairoLavenderSoft,
    onTertiaryContainer = SepiaInk,
    background = CreamCanvas,
    onBackground = SepiaInk,
    surface = CreamCard,
    onSurface = SepiaInk,
    surfaceVariant = CreamWarm,
    onSurfaceVariant = SepiaMuted,
    outline = CreamBorder,
    outlineVariant = SepiaOutline,
    error = KairoCoral,
    onError = Color.White,
    errorContainer = KairoCoralSoft,
    onErrorContainer = SepiaInk
)

private val NusaShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun NusaHitungTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NusaColorScheme,
        typography = NusaTypography,
        shapes = NusaShapes,
        content = content
    )
}
