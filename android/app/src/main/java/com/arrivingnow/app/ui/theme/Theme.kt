package com.arrivingnow.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private val AppColorScheme = lightColorScheme(
    primary = Velvet,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE6FF),
    onPrimaryContainer = VelvetDeep,
    secondary = AquaCyan,
    onSecondary = Color.White,
    secondaryContainer = WaterMist,
    onSecondaryContainer = Ink,
    tertiary = AquaAccent,
    onTertiary = VelvetDeep,
    background = Snow,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = WaterMist,
    onSurfaceVariant = TextSecondary,
    outline = AquaGlow,
    outlineVariant = GlassBorderAqua,
    error = ErrorRed,
    onError = Color.White,
)

/**
 * ثيم واصل الآن: Cobalt Velvet + Aqua Glass، مع فرض اتجاه RTL في كل الشاشات.
 */
@Composable
fun ArrivingNowTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    // التطبيق يعمل بالهوية الفاتحة في كل الأوضاع حاليًا.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = AppColorScheme,
            typography = AppTypography,
            content = content,
        )
    }
}
