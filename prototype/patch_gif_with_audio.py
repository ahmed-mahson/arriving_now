p = r"E:\arriving_now\android\app\src\main\java\com\arrivingnow\app\ui\screens\EntryScreens.kt"
s = open(p, encoding='utf-8').read()
start = s.find('@Composable\nfun SplashScreen')
end = s.find('// ================================================================== الاستقبال')
assert start != -1 and end != -1
new = r'''@Composable
fun SplashScreen(vm: AppViewModel) {
    val context = LocalContext.current
    val movie = remember {
        runCatching {
            context.resources.openRawResource(R.raw.arriving_now_logo_animation).use {
                android.graphics.Movie.decodeStream(it)
            }
        }.getOrNull()
    }
    val audio = remember {
        runCatching { MediaPlayer.create(context, R.raw.arriving_now_welcome) }.getOrNull()
    }
    var timeMs by remember { mutableLongStateOf(0L) }
    val duration = movie?.duration()?.toLong()?.takeIf { it > 0 } ?: 5200L

    DisposableEffect(Unit) {
        runCatching { audio?.start() }
        onDispose {
            runCatching { audio?.stop() }
            runCatching { audio?.release() }
        }
    }

    LaunchedEffect(movie) {
        val startedAt = withFrameMillis { it }
        while (true) {
            withFrameMillis { now ->
                timeMs = (now - startedAt).coerceAtMost(duration)
            }
            if (timeMs >= duration) break
        }
        delay(100)
        vm.finishSplash()
    }

    Box(Modifier.fillMaxSize().background(velvetBrush())) {
        Canvas(Modifier.fillMaxSize()) {
            val gif = movie ?: return@Canvas
            gif.setTime((timeMs % duration).toInt())
            val factor = (size.width / gif.width()).coerceAtMost(1.2f)
            val dx = (size.width - gif.width() * factor) / 2f
            val dy = (size.height - gif.height() * factor) / 2f
            withTransform({
                translate(dx, dy)
                scale(factor, factor, pivot = Offset.Zero)
            }) {
                gif.draw(drawContext.canvas.nativeCanvas, 0f, 0f)
            }
        }
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(130.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.45f)),
                    )
                )
        )
        SplashFooter(Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun SplashFooter(modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 18.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            "تصميم وبرمجة م/احمد حسين محسون",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
        )
        Spacer(Modifier.height(5.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            Text(
                "رقم الجوال ",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.9f),
            )
            Text("734840710", style = MaterialTheme.typography.labelSmall, color = AquaGlow)
            Spacer(Modifier.width(10.dp))
            Box(
                Modifier.size(14.dp).clip(CircleShape).background(Color(0xFF25D366)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(AppIcons.phone, contentDescription = "واتساب", tint = Color.White, modifier = Modifier.size(9.dp))
            }
            Spacer(Modifier.width(4.dp))
            Text("771421919", style = MaterialTheme.typography.labelSmall, color = AquaGlow)
            Spacer(Modifier.width(10.dp))
            Icon(AppIcons.send, contentDescription = "تليجرام", tint = Color(0xFF229ED9), modifier = Modifier.size(14.dp))
        }
    }
}

'''
s = s[:start] + new + s[end:]

# imports
if 'import android.media.MediaPlayer' not in s:
    s = s.replace('import androidx.compose.animation.core.Animatable\n', 'import android.media.MediaPlayer\nimport androidx.compose.animation.core.Animatable\n', 1)
for imp in [
    'import androidx.compose.runtime.mutableLongStateOf',
    'import androidx.compose.runtime.withFrameMillis',
    'import androidx.compose.ui.geometry.Offset',
    'import androidx.compose.ui.graphics.drawscope.withTransform',
    'import androidx.compose.ui.graphics.nativeCanvas',
]:
    if imp not in s:
        anchor = 'import androidx.compose.runtime.remember\n' if 'runtime' in imp else ('import androidx.compose.ui.draw.clip\n' if 'geometry' in imp else ('import androidx.compose.ui.graphics.graphicsLayer\n' if 'graphics' in imp else 'import androidx.compose.ui.graphics.StrokeCap\n'))
        s = s.replace(anchor, anchor + imp + '\n', 1)
# drop video-only imports
for imp in ['import android.net.Uri\n', 'import android.widget.VideoView\n', 'import androidx.compose.foundation.layout.aspectRatio\n', 'import androidx.compose.foundation.layout.fillMaxHeight\n', 'import androidx.compose.ui.draw.clipToBounds\n', 'import androidx.compose.ui.viewinterop.AndroidView\n']:
    s = s.replace(imp, '')
open(p, 'w', encoding='utf-8').write(s)
print('ok')
