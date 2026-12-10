package com.arrivingnow.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.arrivingnow.app.R

/**
 * عائلة Cairo المرفقة: 600 للنصوص، 700 للعناوين والأزرار، 800 للعناوين الافتتاحية.
 * الوزنان 400 و500 غير متوفرين، لذلك تُستخدم 600 بدلًا منهما.
 */
val Cairo = FontFamily(
    Font(R.font.cairo_600, FontWeight.W600),
    Font(R.font.cairo_700, FontWeight.W700),
    Font(R.font.cairo_800, FontWeight.W800),
)

private fun cairo(
    size: Int,
    weight: FontWeight,
    lineHeight: Int = (size * 1.6).toInt(),
    letterSpacing: Double = 0.0,
) = TextStyle(
    fontFamily = Cairo,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = letterSpacing.sp,
)

val AppTypography = Typography(
    displayLarge = cairo(52, FontWeight.W800, 62),
    displayMedium = cairo(42, FontWeight.W800, 52),
    displaySmall = cairo(34, FontWeight.W800, 44),
    headlineLarge = cairo(30, FontWeight.W800, 42, -0.5),
    headlineMedium = cairo(26, FontWeight.W800, 38, -0.4),
    headlineSmall = cairo(22, FontWeight.W800, 32, -0.3),
    titleLarge = cairo(19, FontWeight.W700, 28),
    titleMedium = cairo(16, FontWeight.W700, 24),
    titleSmall = cairo(14, FontWeight.W700, 22),
    bodyLarge = cairo(15, FontWeight.W600, 26),
    bodyMedium = cairo(13, FontWeight.W600, 23),
    bodySmall = cairo(12, FontWeight.W600, 21),
    labelLarge = cairo(14, FontWeight.W700, 20),
    labelMedium = cairo(12, FontWeight.W700, 18),
    labelSmall = cairo(10, FontWeight.W700, 16),
)
