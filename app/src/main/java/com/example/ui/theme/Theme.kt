package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

val LocalUltronAccent = staticCompositionLocalOf { AccentPreset.ARC_CYAN }

val UltronShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun UltronTheme(
    accentPreset: AccentPreset = AccentPreset.ARC_CYAN,
    content: @Composable () -> Unit
) {
    val colorScheme = darkColorScheme(
        primary = accentPreset.primary,
        onPrimary = ObsidianBlack,
        primaryContainer = accentPreset.secondary.copy(alpha = 0.22f),
        onPrimaryContainer = TextPrimary,
        secondary = accentPreset.secondary,
        onSecondary = TextPrimary,
        secondaryContainer = MidnightPanel,
        onSecondaryContainer = TextPrimary,
        tertiary = accentPreset.tertiary,
        onTertiary = ObsidianBlack,
        tertiaryContainer = accentPreset.tertiary.copy(alpha = 0.2f),
        onTertiaryContainer = TextPrimary,
        background = ObsidianBlack,
        onBackground = TextPrimary,
        surface = DeepSpaceNavy,
        onSurface = TextPrimary,
        surfaceVariant = MidnightPanel,
        onSurfaceVariant = TextSecondary,
        surfaceContainerLowest = ObsidianBlack,
        surfaceContainerLow = ColorAlpha(DeepSpaceNavy, 0.92f),
        surfaceContainer = MidnightPanel,
        surfaceContainerHigh = GlassSurfaceElevated,
        surfaceContainerHighest = GlassSurfaceElevated,
        outline = accentPreset.primary.copy(alpha = 0.35f),
        outlineVariant = GlassBorderSubtle,
        error = AlertCoral,
        onError = TextPrimary,
        errorContainer = AlertCoral.copy(alpha = 0.18f),
        onErrorContainer = TextPrimary
    )

    CompositionLocalProvider(LocalUltronAccent provides accentPreset) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = UltronTypography,
            shapes = UltronShapes,
            content = content
        )
    }
}

private fun ColorAlpha(color: androidx.compose.ui.graphics.Color, alpha: Float) =
    color.copy(alpha = alpha)
