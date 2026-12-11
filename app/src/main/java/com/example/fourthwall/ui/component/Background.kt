package com.example.fourthwall.ui.component

import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.fourthwall.ui.theme.AccentPink
import com.example.fourthwall.ui.theme.BaseBlack
import com.example.fourthwall.ui.theme.GlowPurple

// Latar hitam dengan tiga cahaya lembut seperti di Figma.
fun Modifier.fourthWallBackground(): Modifier = this
    .background(BaseBlack)
    .drawBehind {
        glow(AccentPink.copy(alpha = 0.30f), 0.15f, 0.08f)
        glow(GlowPurple.copy(alpha = 0.40f), 0.90f, 0.52f)
        glow(AccentPink.copy(alpha = 0.18f), 0.17f, 0.86f)
    }

private fun DrawScope.glow(color: Color, x: Float, y: Float) {
    val center = Offset(size.width * x, size.height * y)
    val radius = size.width * 0.65f
    drawCircle(
        brush = Brush.radialGradient(listOf(color, Color.Transparent), center, radius),
        radius = radius,
        center = center
    )
}