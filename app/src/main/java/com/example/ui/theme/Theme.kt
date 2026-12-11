package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val AtelierColorScheme = darkColorScheme(
    primary = BurnishedSaffron,
    onPrimary = DeepObsidianText,
    primaryContainer = SaffronWash,
    onPrimaryContainer = SaffronWashText,
    secondary = TandoorRust,
    onSecondary = Color.White,
    secondaryContainer = RustWash,
    onSecondaryContainer = RustWashText,
    tertiary = CardamomEmerald,
    onTertiary = Color(0xFF042617),
    tertiaryContainer = EmeraldWash,
    onTertiaryContainer = EmeraldWashText,
    background = ObsidianCanvas,
    onBackground = BoneIvory,
    surface = SmokedBasalt,
    onSurface = BoneIvory,
    surfaceVariant = ElevatedBasalt,
    onSurfaceVariant = StoneAsh,
    outline = HairlineBronze,
    outlineVariant = HairlineBronze,
    error = CrimsonAlert,
    onError = Color(0xFF2B0000),
    errorContainer = CrimsonWash,
    onErrorContainer = CrimsonWashText
)

val BiteRouteShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun BiteRouteTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AtelierColorScheme,
        typography = BiteRouteTypography,
        shapes = BiteRouteShapes,
        content = content
    )
}
