p = r"E:\arriving_now\android\app\src\main\java\com\arrivingnow\app\ui\screens\EntryScreens.kt"
s = open(p, encoding='utf-8').read()
start = s.find('@Composable\nfun SplashScreen')
end = s.find('// ================================================================== الاستقبال')
assert start != -1 and end != -1
new = r'''@Composable
fun SplashScreen(vm: AppViewModel) {
    val context = LocalContext.current
    var ready by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    val horn = remember { runCatching { MediaPlayer.create(context, R.raw.motorcycle_horn) }.getOrNull() }

    DisposableEffect(Unit) {
        onDispose { runCatching { horn?.release() } }
    }
    LaunchedEffect(ready) {
        if (ready) {
            delay(1700) // لحظة وصول الدراجة النارية تقريبًا
            runCatching { horn?.start() }
        }
    }
    LaunchedEffect(failed) { if (failed) vm.finishSplash() }

    Box(Modifier.fillMaxSize().background(Color.White)) {
        Box(Modifier.fillMaxSize().clipToBounds(), contentAlignment = Alignment.Center) {
            AndroidView(
                modifier = Modifier.fillMaxWidth().aspectRatio(4f / 7f),
                factory = { ctx ->
                    VideoView(ctx).apply {
                        setBackgroundColor(android.graphics.Color.WHITE)
                        setVideoURI(
                            Uri.parse("android.resource://${ctx.packageName}/${R.raw.arriving_now_welcome}")
                        )
                        setOnPreparedListener { player ->
                            player.isLooping = false
                            player.setVolume(1f, 1f)
                            ready = true
                            start()
                        }
                        setOnCompletionListener { vm.finishSplash() }
                        setOnErrorListener { _, _, _ ->
                            failed = true
                            true
                        }
                    }
                },
                onRelease = { view -> view.stopPlayback() },
            )
            if (!ready && !failed) {
                com.arrivingnow.app.ui.components.BrandLoadingIndicator(size = 110.dp)
            }
        }
        SplashFooter(Modifier.align(Alignment.BottomCenter))
    }
}

'''
s = s[:start] + new + s[end:]

# imports: add media/video ones, drop gif-only ones
s = s.replace(
    "import androidx.compose.animation.core.Animatable\n",
    "import android.media.MediaPlayer\nimport android.net.Uri\nimport android.widget.VideoView\nimport androidx.compose.animation.core.Animatable\n",
    1,
)
s = s.replace(
    "import androidx.compose.foundation.layout.Spacer\nimport androidx.compose.foundation.layout.fillMaxSize\n",
    "import androidx.compose.foundation.layout.Spacer\nimport androidx.compose.foundation.layout.aspectRatio\nimport androidx.compose.foundation.layout.fillMaxSize\n",
    1,
)
s = s.replace(
    "import androidx.compose.ui.Modifier\nimport androidx.compose.ui.draw.alpha\n",
    "import androidx.compose.ui.Modifier\nimport androidx.compose.ui.draw.alpha\nimport androidx.compose.ui.draw.clipToBounds\n",
    1,
)
s = s.replace("import androidx.compose.ui.geometry.Offset\n", "")
s = s.replace("import androidx.compose.ui.graphics.drawscope.withTransform\n", "")
s = s.replace("import androidx.compose.ui.graphics.nativeCanvas\n", "")
s = s.replace("import androidx.compose.runtime.mutableLongStateOf\n", "")
s = s.replace("import androidx.compose.runtime.withFrameMillis\n", "")
s = s.replace("import kotlin.math.max\n", "")
s = s.replace(
    "import androidx.compose.ui.unit.sp\n",
    "import androidx.compose.ui.unit.sp\nimport androidx.compose.ui.viewinterop.AndroidView\n",
    1,
)
open(p, 'w', encoding='utf-8').write(s)
print('ok')
