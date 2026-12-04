package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val GamingDarkColorScheme = darkColorScheme(
    primary = NeonGreen,
    onPrimary = OnNeonGreen,
    primaryContainer = NeonGreenDim,
    onPrimaryContainer = NeonGreen,
    secondary = ElectricBlue,
    onSecondary = OnElectricBlue,
    secondaryContainer = ElectricBlueDim,
    onSecondaryContainer = ElectricBlue,
    tertiary = CyberGold,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = PureIce,
    surface = DarkSlate,
    onSurface = PureIce,
    surfaceVariant = ElevatedSlate,
    onSurfaceVariant = MutedSlateText,
    surfaceContainer = ElevatedSlate,
    surfaceContainerHigh = GlassSurface,
    outline = CardOutline,
    outlineVariant = CardOutline.copy(alpha = 0.6f),
    error = CrimsonRed,
    onError = PureIce,
    errorContainer = CrimsonDim,
    onErrorContainer = CrimsonRed
)

private val GamingShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun AllGameIdStorTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GamingDarkColorScheme,
        typography = Typography,
        shapes = GamingShapes,
        content = content
    )
}
