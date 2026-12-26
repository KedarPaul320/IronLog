package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape

private val IronLogDarkColorScheme = darkColorScheme(
    primary = HevyBlue,
    onPrimary = Color.White,
    primaryContainer = HevyBlueContainerDark,
    onPrimaryContainer = Color(0xFF93C5FD),
    secondary = SetCompletedGreen,
    onSecondary = Color.White,
    secondaryContainer = SetCompletedGreenContainerDark,
    onSecondaryContainer = Color(0xFF6EE7B7),
    tertiary = PrGold,
    onTertiary = Color(0xFF1F1600),
    background = ObsidianBg,
    onBackground = ObsidianTextPrimary,
    surface = ObsidianSurface,
    onSurface = ObsidianTextPrimary,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = ObsidianTextSecondary,
    outline = ObsidianOutline,
    outlineVariant = Color(0xFF1E1E22),
    error = FailureCrimson,
    onError = Color.White,
)

private val IronLogLightColorScheme = lightColorScheme(
    primary = HevyBlueDark,
    onPrimary = Color.White,
    primaryContainer = HevyBlueContainerLight,
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = SetCompletedGreen,
    onSecondary = Color.White,
    secondaryContainer = SetCompletedGreenContainerLight,
    onSecondaryContainer = Color(0xFF065F46),
    tertiary = WarmupAmber,
    onTertiary = Color.White,
    background = CrispLightBg,
    onBackground = CrispLightTextPrimary,
    surface = CrispLightSurface,
    onSurface = CrispLightTextPrimary,
    surfaceVariant = CrispLightSurfaceVariant,
    onSurfaceVariant = CrispLightTextSecondary,
    outline = CrispLightOutline,
    outlineVariant = Color(0xFFE2E8F0),
    error = FailureCrimson,
    onError = Color.White,
)

val IronLogShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun IronLogTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) IronLogDarkColorScheme else IronLogLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = IronLogTypography,
        shapes = IronLogShapes,
        content = content
    )
}
