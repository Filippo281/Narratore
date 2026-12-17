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

private val StudioLightColorScheme = lightColorScheme(
    primary = StudioIndigo,
    onPrimary = Color.White,
    primaryContainer = StudioIndigoLight,
    onPrimaryContainer = StudioIndigoDark,
    secondary = CinemaCoral,
    onSecondary = Color.White,
    secondaryContainer = CinemaCoralLight,
    onSecondaryContainer = Color(0xFF5A160D),
    tertiary = BoothTeal,
    onTertiary = Color.White,
    tertiaryContainer = BoothTealLight,
    onTertiaryContainer = Color(0xFF063A35),
    background = WarmParchment,
    onBackground = InkDark,
    surface = StudioSurface,
    onSurface = InkDark,
    surfaceVariant = StudioSurfaceVariant,
    onSurfaceVariant = InkMuted,
    outline = StudioOutline,
    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorRedBg,
    onErrorContainer = Color(0xFF7F1D1D)
)

private val StudioDarkColorScheme = darkColorScheme(
    primary = DarkIndigo,
    onPrimary = StudioIndigoDark,
    primaryContainer = StudioIndigo,
    onPrimaryContainer = StudioIndigoLight,
    secondary = DarkCoral,
    onSecondary = Color(0xFF5A160D),
    secondaryContainer = Color(0xFF7A2418),
    onSecondaryContainer = CinemaCoralLight,
    tertiary = DarkTeal,
    onTertiary = Color(0xFF063A35),
    tertiaryContainer = Color(0xFF0B524C),
    onTertiaryContainer = BoothTealLight,
    background = DarkBackground,
    onBackground = Color(0xFFF3F4F6),
    surface = DarkSurface,
    onSurface = Color(0xFFF3F4F6),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0xFF475569),
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF7F1D1D),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2)
)

val StudioShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ChiRaccontaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) StudioDarkColorScheme else StudioLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = StudioShapes,
        content = content
    )
}
