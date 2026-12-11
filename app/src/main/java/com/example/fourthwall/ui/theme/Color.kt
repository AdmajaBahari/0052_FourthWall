package com.example.fourthwall.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val BaseBlack = Color(0xFF0A0A0F)
val SurfaceDark = Color(0xFF1F1C26)
val AccentPink = Color(0xFFF27BAA)
val AccentPinkSoft = Color(0xFFF9B4CE)
val OnAccent = Color(0xFF1A0A12)
val TextPrimary = Color(0xFFF5F3F7)
val TextSecondary = Color(0xFFA8A3B3)
val GlassFill = Color(0x12FFFFFF)
val GlassFillStrong = Color(0x1FFFFFFF)
val GlassBarSurface = Color(0xD9221F2A)
val GlassStroke = Color(0x29FFFFFF)
val GlassAccentFill = Color(0x2EF27BAA)
val GlowPurple = Color(0xFF6E55C8)
val ErrorSoft = Color(0xFFFF8A8A)

// Token warna status sesuai variabel Figma.
val StatusReading = Color(0xFFF27BAA)
val StatusReadingBg = Color(0x2EF27BAA)
val StatusCompleted = Color(0xFF6EE7B7)
val StatusCompletedBg = Color(0x296EE7B7)
val StatusOnHold = Color(0xFFFCD34D)
val StatusOnHoldBg = Color(0x29FCD34D)
val StatusDropped = Color(0xFFFB7185)
val StatusDroppedBg = Color(0x29FB7185)

// Garis cahaya tipis di tepi atas kartu kaca (TopGlow di Figma).
val TopGlowBrush = Brush.horizontalGradient(
    colors = listOf(
        Color(0x00E87996),
        Color(0xFFF482AA),
        Color(0xFF968CF0),
        Color(0x00968CF0)
    )
)
