package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val NanOSofrehDarkColorScheme = darkColorScheme(
    primary = GoldenYellow,
    onPrimary = CharcoalBlack,
    primaryContainer = GoldenYellowContainer,
    onPrimaryContainer = GoldenYellowSoft,
    secondary = SuccessGreen,
    onSecondary = PureWhite,
    secondaryContainer = SuccessGreenContainer,
    onSecondaryContainer = PureWhite,
    tertiary = GoldenYellowSoft,
    onTertiary = CharcoalBlack,
    background = CharcoalBlack,
    onBackground = SoftCreamText,
    surface = DarkGraySurface,
    onSurface = SoftCreamText,
    surfaceVariant = DarkGrayElevated,
    onSurfaceVariant = MutedWarmGray,
    outline = DarkGrayBorder,
    outlineVariant = DarkGrayBorder,
    error = ErrorRed,
    onError = PureWhite,
    errorContainer = ErrorRedContainer,
    onErrorContainer = PureWhite
)

private val NanOSofrehLightColorScheme = lightColorScheme(
    primary = GoldenYellow,
    onPrimary = CharcoalBlack,
    primaryContainer = LightGoldenContainer,
    onPrimaryContainer = CharcoalBlack,
    secondary = SuccessGreen,
    onSecondary = PureWhite,
    secondaryContainer = Color(0xFFDDF7E6),
    onSecondaryContainer = Color(0xFF0A4721),
    tertiary = CharcoalBlack,
    onTertiary = PureWhite,
    background = LightCreamBackground,
    onBackground = LightCharcoalText,
    surface = LightCardSurface,
    onSurface = LightCharcoalText,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightMutedText,
    outline = Color(0xFFDCD6C9),
    error = ErrorRed,
    onError = PureWhite
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NanOSofrehTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) NanOSofrehDarkColorScheme else NanOSofrehLightColorScheme

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
