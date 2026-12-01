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

private val LightColorScheme = lightColorScheme(
    primary = CivicBlue,
    onPrimary = PureWhite,
    primaryContainer = CivicBlueLight,
    onPrimaryContainer = CivicBlueDark,
    secondary = TrustGreen,
    onSecondary = PureWhite,
    secondaryContainer = TrustGreenLight,
    onSecondaryContainer = TrustGreenDark,
    tertiary = PossiblyAmber,
    onTertiary = PureWhite,
    tertiaryContainer = PossiblyAmberBg,
    onTertiaryContainer = PossiblyAmber,
    error = NotEligibleRed,
    onError = PureWhite,
    errorContainer = NotEligibleRedBg,
    onErrorContainer = NotEligibleRed,
    background = BackgroundLight,
    onBackground = InkDark,
    surface = PureWhite,
    onSurface = InkDark,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = InkMuted,
    outline = OutlineLight
)

private val DarkColorScheme = darkColorScheme(
    primary = CivicBlueDarkPrimary,
    onPrimary = Color(0xFF003258),
    primaryContainer = CivicBlueDarkContainer,
    onPrimaryContainer = CivicBlueLight,
    secondary = TrustGreenDarkSecondary,
    onSecondary = Color(0xFF003821),
    secondaryContainer = TrustGreenDarkContainer,
    onSecondaryContainer = TrustGreenLight,
    tertiary = Color(0xFFFBBF24),
    onTertiary = Color(0xFF451A03),
    tertiaryContainer = Color(0xFF78350F),
    onTertiaryContainer = Color(0xFFFEF3C7),
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF7F1D1D),
    errorContainer = Color(0xFF991B1B),
    onErrorContainer = Color(0xFFFEE2E2),
    background = BackgroundDark,
    onBackground = Color(0xFFF1F5F9),
    surface = SurfaceDark,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0xFF334155)
)

val ShramShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ShramSurakshaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ShramTypography,
        shapes = ShramShapes,
        content = content
    )
}
