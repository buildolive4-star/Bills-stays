package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = NavyDeep,
    onPrimary = PureWhite,
    primaryContainer = NavyContainer,
    onPrimaryContainer = NavyDeep,
    secondary = OrangeAccent,
    onSecondary = PureWhite,
    secondaryContainer = OrangeContainer,
    onSecondaryContainer = OrangeDeep,
    tertiary = NavyLight,
    onTertiary = PureWhite,
    background = SnowSurface,
    onBackground = InkPrimary,
    surface = PureWhite,
    onSurface = InkPrimary,
    surfaceVariant = MistSurface,
    onSurfaceVariant = InkSecondary,
    outline = SlateBorder,
    outlineVariant = MistSurface,
    error = CrimsonError,
    onError = PureWhite,
    errorContainer = CrimsonSoft,
    onErrorContainer = CrimsonError
)

private val DarkColorScheme = darkColorScheme(
    primary = ColorTokens.DarkPrimary,
    onPrimary = NavyDeep,
    primaryContainer = NavyPrimary,
    onPrimaryContainer = PureWhite,
    secondary = OrangeAccent,
    onSecondary = PureWhite,
    secondaryContainer = OrangeDeep,
    onSecondaryContainer = OrangeContainer,
    tertiary = NavyLight,
    onTertiary = PureWhite,
    background = DarkNavyBg,
    onBackground = PureWhite,
    surface = DarkNavySurface,
    onSurface = PureWhite,
    surfaceVariant = DarkNavyCard,
    onSurfaceVariant = ColorTokens.DarkTextSecondary,
    outline = DarkBorder,
    outlineVariant = DarkNavyCard,
    error = CrimsonError,
    onError = PureWhite,
    errorContainer = ColorTokens.DarkErrorContainer,
    onErrorContainer = CrimsonSoft
)

private object ColorTokens {
    val DarkPrimary = androidx.compose.ui.graphics.Color(0xFF9EC5F8)
    val DarkTextSecondary = androidx.compose.ui.graphics.Color(0xFFB7C7DA)
    val DarkErrorContainer = androidx.compose.ui.graphics.Color(0xFF5C1515)
}

val StayEaseShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun StayEaseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = StayEaseTypography,
        shapes = StayEaseShapes,
        content = content
    )
}
