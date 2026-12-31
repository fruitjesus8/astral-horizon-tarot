package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val TwilightColorScheme = darkColorScheme(
    primary = MoonlitSilver,
    onPrimary = TwilightMidnight,
    primaryContainer = MidnightSlate,
    onPrimaryContainer = AlabasterStarlight,
    secondary = PeriwinkleMist,
    onSecondary = TwilightMidnight,
    secondaryContainer = ElevatedIndigo,
    onSecondaryContainer = CelestialStarlight,
    tertiary = ChampagnePearl,
    onTertiary = TwilightMidnight,
    tertiaryContainer = ColorTokens.ChampagneContainer,
    onTertiaryContainer = ChampagnePearl,
    background = TwilightMidnight,
    onBackground = AlabasterStarlight,
    surface = TwilightMidnight,
    onSurface = AlabasterStarlight,
    surfaceVariant = SmokedIndigo,
    onSurfaceVariant = MutedMoonGray,
    surfaceContainerLowest = TwilightDeep,
    surfaceContainerLow = TwilightNebula,
    surfaceContainer = SmokedIndigo,
    surfaceContainerHigh = MidnightSlate,
    surfaceContainerHighest = ElevatedIndigo,
    outline = SilverHairline,
    outlineVariant = SilverHairlineStrong,
    error = DustyRose,
    onError = TwilightMidnight,
    errorContainer = ColorTokens.RoseContainer,
    onErrorContainer = DustyRose
)

private object ColorTokens {
    val ChampagneContainer = androidx.compose.ui.graphics.Color(0xFF2B2836)
    val RoseContainer = androidx.compose.ui.graphics.Color(0xFF341E2B)
}

val AstralShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AstralHorizonTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TwilightColorScheme,
        typography = Typography,
        shapes = AstralShapes,
        content = content
    )
}
