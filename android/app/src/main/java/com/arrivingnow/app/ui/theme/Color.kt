package com.arrivingnow.app.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Cobalt Velvet
val Velvet = Color(0xFF0D2B88)
val VelvetSheen = Color(0xFF386BFF)
val VelvetDeep = Color(0xFF071852)

// Aqua Glass
val AquaAccent = Color(0xFF38BDF8)
val AquaCyan = Color(0xFF06B6D4)
val AquaGlow = Color(0xFF7DD3FC)

// Surfaces
val Snow = Color(0xFFF4F8FB)
val WaterMist = Color(0xFFE0F2FE)
val GlassWhite = Color(0xCCFFFFFF)
val GlassBorderLight = Color(0xA6FFFFFF)
val GlassBorderAqua = Color(0x597DD3FC)

// Text
val Ink = Color(0xFF091540)
val TextSecondary = Color(0xFF475569)
val IconInactive = Color(0xFF64748B)

// Semantic
val Success = Color(0xFF176B52)
val Warning = Color(0xFF9A5A00)
val ErrorRed = Color(0xFFB42318)

/** التدرج المخملي للهيدر والبطاقات البارزة. */
fun velvetBrush(): Brush = Brush.linearGradient(
    colors = listOf(VelvetSheen.copy(alpha = 0.85f), Velvet, VelvetDeep),
)

/** خلفية الشاشة: ثلج في الأعلى، ماء باهت في الأسفل. */
val ScreenGradient: Brush = Brush.verticalGradient(listOf(Snow, WaterMist))

/** بطاقة زجاجية مائية. */
val GlassGradient: Brush = Brush.linearGradient(
    colors = listOf(GlassWhite, AquaAccent.copy(alpha = 0.18f)),
)
