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

private val BiteRouteLightColorScheme = lightColorScheme(
    primary = CoralPrimary,
    onPrimary = Color.White,
    primaryContainer = CoralContainer,
    onPrimaryContainer = OnCoralContainer,
    secondary = SaffronSecondary,
    onSecondary = Color.White,
    secondaryContainer = SaffronContainer,
    onSecondaryContainer = OnSaffronContainer,
    tertiary = HerbGreen,
    onTertiary = Color.White,
    tertiaryContainer = HerbGreenContainer,
    onTertiaryContainer = OnHerbGreenContainer,
    background = WarmCanvas,
    onBackground = EspressoInk,
    surface = WarmSurface,
    onSurface = EspressoInk,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = MutedCocoa,
    outline = WarmOutline,
    outlineVariant = WarmSurfaceVariant
)

private val BiteRouteDarkColorScheme = darkColorScheme(
    primary = CoralPrimaryDark,
    onPrimary = Color(0xFF3E0A00),
    primaryContainer = DarkCoralContainer,
    onPrimaryContainer = CoralContainer,
    secondary = SaffronSecondary,
    onSecondary = Color(0xFF281500),
    secondaryContainer = Color(0xFF4A2C00),
    onSecondaryContainer = SaffronContainer,
    tertiary = Color(0xFF63D094),
    onTertiary = Color(0xFF00381C),
    tertiaryContainer = DarkHerbContainer,
    onTertiaryContainer = HerbGreenContainer,
    background = DarkCanvas,
    onBackground = WarmIvory,
    surface = DarkSurface,
    onSurface = WarmIvory,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = MutedSand,
    outline = DarkOutline,
    outlineVariant = DarkSurfaceVariant
)

val BiteRouteShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BiteRouteTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) BiteRouteDarkColorScheme else BiteRouteLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = BiteRouteTypography,
        shapes = BiteRouteShapes,
        content = content
    )
}
