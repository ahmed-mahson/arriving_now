package com.arrivingnow.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.arrivingnow.app.R
import com.arrivingnow.app.ui.theme.AquaAccent

/**
 * مؤشر انتظار متحرك مبني من إطارات حركة العلامة التجارية
 * (المصدر: arriving_now_loading_transparent.webm في مجلد التصميم).
 */
@Composable
fun BrandLoadingIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 110.dp,
    halo: Boolean = true,
) {
    val context = LocalContext.current
    val sheet = remember {
        BitmapFactory.decodeResource(context.resources, R.drawable.loading_sprite)!!.asImageBitmap()
    }
    val columns = 8
    val frames = 40
    val cell = sheet.width / columns

    val transition = rememberInfiniteTransition(label = "brandLoading")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 10_200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "brandLoadingProgress",
    )

    Canvas(modifier.size(size)) {
        val side = minOf(this.size.width, this.size.height)
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        if (halo) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(AquaAccent.copy(alpha = 0.26f), Color.Transparent),
                    center = center,
                    radius = side / 2f,
                ),
                radius = side / 2f,
                center = center,
            )
        }
        val frame = (progress * frames).toInt().coerceIn(0, frames - 1)
        val srcX = (frame % columns) * cell
        val srcY = (frame / columns) * cell
        drawImage(
            image = sheet,
            srcOffset = IntOffset(srcX, srcY),
            srcSize = IntSize(cell, cell),
            dstOffset = IntOffset(((this.size.width - side) / 2f).toInt(), ((this.size.height - side) / 2f).toInt()),
            dstSize = IntSize(side.toInt(), side.toInt()),
        )
    }
}
