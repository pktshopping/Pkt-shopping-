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

private val PktLightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = Color.White,
    primaryContainer = MintLeafContainer,
    onPrimaryContainer = OnMintLeafContainer,
    secondary = TurmericGold,
    onSecondary = Color(0xFF2B1C00),
    secondaryContainer = TurmericSoftContainer,
    onSecondaryContainer = OnTurmericContainer,
    tertiary = MasalaTerracotta,
    onTertiary = Color.White,
    tertiaryContainer = MasalaSoftContainer,
    onTertiaryContainer = OnMasalaContainer,
    background = WarmOffWhite,
    onBackground = EspressoInk,
    surface = CreamSurface,
    onSurface = EspressoInk,
    surfaceVariant = WarmParchment,
    onSurfaceVariant = OliveMutedInk,
    surfaceContainerLowest = CreamSurface,
    surfaceContainerLow = WarmOffWhite,
    surfaceContainer = WarmParchment,
    surfaceContainerHigh = WarmSand,
    outline = WarmBorder,
    outlineVariant = Color(0xFFE5DCCB),
    error = Color(0xFFB3261E),
    onError = Color.White,
    errorContainer = Color(0xFFFCE8E6),
    onErrorContainer = Color(0xFF410E0B)
)

private val PktDarkColorScheme = darkColorScheme(
    primary = DarkSagePrimary,
    onPrimary = Color(0xFF0A291A),
    primaryContainer = ForestGreen,
    onPrimaryContainer = MintLeafContainer,
    secondary = DarkTurmericSecondary,
    onSecondary = Color(0xFF332100),
    secondaryContainer = Color(0xFF4B3303),
    onSecondaryContainer = TurmericSoftContainer,
    tertiary = DarkTerracottaTertiary,
    onTertiary = Color(0xFF471206),
    tertiaryContainer = Color(0xFF6B2112),
    onTertiaryContainer = MasalaSoftContainer,
    background = DarkMossBackground,
    onBackground = DarkCreamText,
    surface = DarkMossSurface,
    onSurface = DarkCreamText,
    surfaceVariant = DarkMossSurfaceHigh,
    onSurfaceVariant = DarkMutedText,
    surfaceContainerLowest = Color(0xFF0D1410),
    surfaceContainerLow = DarkMossBackground,
    surfaceContainer = DarkMossSurface,
    surfaceContainerHigh = DarkMossSurfaceHigh,
    outline = Color(0xFF3E4E43),
    outlineVariant = Color(0xFF2B382F)
)

val PktShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PktStoreTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) PktDarkColorScheme else PktLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = PktShapes,
        content = content
    )
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    PktStoreTheme(darkTheme = darkTheme, content = content)
}
