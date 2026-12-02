package com.fixmate.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val FixMateColors = lightColorScheme(
    primary = Brand,
    onPrimary = Color.White,
    primaryContainer = BrandSoft,
    onPrimaryContainer = BrandDark,
    secondary = Ink,
    onSecondary = Color.White,
    tertiary = Gold,
    background = Bg,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = BrandSoft,
    onSurfaceVariant = Muted,
    surfaceTint = Color.Transparent,
    outline = Line,
    outlineVariant = Line,
    error = Danger,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color.White,
    surfaceContainerHighest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainerLowest = Color.White
)

@Composable
fun FixMateTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = FixMateColors, typography = Typography, content = content)
}
