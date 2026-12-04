package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val RevaLightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = Color.White,
    primaryContainer = BlueprintTint,
    onPrimaryContainer = NavyDeep,
    secondary = RoyalPurple,
    onSecondary = Color.White,
    secondaryContainer = LavenderContainer,
    onSecondaryContainer = Color(0xFF2B106D),
    tertiary = BlueprintBlue,
    onTertiary = Color.White,
    tertiaryContainer = ParkGreenTint,
    onTertiaryContainer = ParkGreen,
    background = CanvasLight,
    onBackground = TextPrimaryLight,
    surface = SurfaceWhite,
    onSurface = TextPrimaryLight,
    surfaceVariant = Color(0xFFEDF1FA),
    onSurfaceVariant = TextSecondaryLight,
    outline = CardBorderLight,
    error = AlertCoral,
    onError = Color.White,
    errorContainer = AlertCoralTint,
    onErrorContainer = AlertCoral
)

private val RevaDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = NavyDeep,
    primaryContainer = Color(0xFF1A3A7A),
    onPrimaryContainer = Color(0xFFDCE7FF),
    secondary = DarkSecondary,
    onSecondary = Color(0xFF240F5E),
    secondaryContainer = Color(0xFF3A2478),
    onSecondaryContainer = LavenderContainer,
    tertiary = Color(0xFF66B9FF),
    onTertiary = NavyDeep,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = Color(0xFF2B3E66),
    error = Color(0xFFFF8A95),
    onError = Color(0xFF560A15)
)

val RevaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun RevaCampusTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) RevaDarkColorScheme else RevaLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = RevaTypography,
        shapes = RevaShapes,
        content = content
    )
}
