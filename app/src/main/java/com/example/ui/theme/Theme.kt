package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CryptoEndpointColorScheme = darkColorScheme(
    primary = BrandGreen,
    onPrimary = Color.Black,
    primaryContainer = BrandGreenContainer,
    onPrimaryContainer = OnBrandGreenContainer,
    secondary = AccentGold,
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF78350F),
    onSecondaryContainer = Color(0xFFFEF3C7),
    tertiary = AccentMoMo,
    onTertiary = Color.Black,
    background = DarkBg,
    onBackground = TextWhite,
    surface = DarkCard,
    onSurface = TextWhite,
    surfaceVariant = DarkBorder,
    onSurfaceVariant = TextMuted,
    outline = DarkBorder,
    outlineVariant = Color(0xFF374151)
)

@Composable
fun CryptoEndpointTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CryptoEndpointColorScheme,
        typography = Typography,
        content = content
    )
}
