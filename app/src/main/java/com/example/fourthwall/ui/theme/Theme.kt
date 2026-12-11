package com.example.fourthwall.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val FourthWallColors = darkColorScheme(
    primary = AccentPink,
    onPrimary = OnAccent,
    background = BaseBlack,
    onBackground = TextPrimary,
    surface = BaseBlack,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceDark,
    onSurfaceVariant = TextSecondary,
    surfaceContainerHighest = SurfaceDark,
    outline = GlassStroke,
    error = ErrorSoft
)

// Desain Figma hanya punya tema gelap.
@Composable
fun FourthWallTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FourthWallColors,
        typography = Typography,
        content = content
    )
}