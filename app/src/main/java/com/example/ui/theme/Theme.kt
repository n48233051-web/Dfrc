package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val NvocShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(22.dp)
)

@Composable
fun NVOCTheme(
    darkTheme: Boolean = true,
    accentPrimary: Color = SolarGold,
    accentSecondary: Color = SingularityCyan,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = accentPrimary,
            onPrimary = ObsidianVoid,
            primaryContainer = accentPrimary.copy(alpha = 0.18f),
            onPrimaryContainer = accentPrimary,
            secondary = accentSecondary,
            onSecondary = ObsidianVoid,
            secondaryContainer = accentSecondary.copy(alpha = 0.16f),
            onSecondaryContainer = accentSecondary,
            background = ObsidianVoid,
            onBackground = TextPrimaryDark,
            surface = ObsidianBase,
            onSurface = TextPrimaryDark,
            surfaceVariant = ObsidianCard,
            onSurfaceVariant = TextSecondaryDark,
            outline = ObsidianBorder,
            outlineVariant = ObsidianBorderGlow,
            error = BlockedRed,
            onError = Color.White
        )
    } else {
        lightColorScheme(
            primary = accentPrimary,
            onPrimary = ObsidianVoid,
            primaryContainer = accentPrimary.copy(alpha = 0.18f),
            onPrimaryContainer = TextPrimaryLight,
            secondary = accentSecondary,
            onSecondary = ObsidianVoid,
            secondaryContainer = accentSecondary.copy(alpha = 0.16f),
            onSecondaryContainer = TextPrimaryLight,
            background = FrostedLightBg,
            onBackground = TextPrimaryLight,
            surface = FrostedLightSurface,
            onSurface = TextPrimaryLight,
            surfaceVariant = FrostedLightCard,
            onSurfaceVariant = TextSecondaryLight,
            outline = FrostedLightBorder,
            outlineVariant = accentPrimary.copy(alpha = 0.4f),
            error = BlockedRed,
            onError = Color.White
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = NvocTypography,
        shapes = NvocShapes,
        content = content
    )
}
