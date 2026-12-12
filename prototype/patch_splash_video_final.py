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

    LaunchedEffect(failed) { if (failed) vm.finishSplash() }

    Box(Modifier.fillMaxSize().background(Velvet)) {
        Box(Modifier.fillMaxSize().clipToBounds(), contentAlignment = Alignment.Center) {
            AndroidView(
                modifier = Modifier.fillMaxHeight().aspectRatio(4f / 7f),
                factory = { ctx ->
                    VideoView(ctx).apply {
                        setBackgroundColor(android.graphics.Color.TRANSPARENT)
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
s = s.replace('import androidx.compose.animation.core.Animatable\n', 'import android.net.Uri\nimport android.widget.VideoView\nimport androidx.compose.animation.core.Animatable\n', 1)
s = s.replace('import androidx.compose.foundation.layout.Spacer\n', 'import androidx.compose.foundation.layout.Spacer\nimport androidx.compose.foundation.layout.aspectRatio\nimport androidx.compose.foundation.layout.fillMaxHeight\n', 1)
s = s.replace('import androidx.compose.ui.draw.clip\n', 'import androidx.compose.ui.draw.clip\nimport androidx.compose.ui.draw.clipToBounds\n', 1)
s = s.replace('import androidx.compose.ui.unit.sp\n', 'import androidx.compose.ui.unit.sp\nimport androidx.compose.ui.viewinterop.AndroidView\n', 1)
for imp in ['import android.media.MediaPlayer\n', 'import androidx.compose.runtime.mutableLongStateOf\n', 'import androidx.compose.runtime.withFrameMillis\n', 'import androidx.compose.ui.geometry.Offset\n', 'import androidx.compose.ui.graphics.drawscope.withTransform\n', 'import androidx.compose.ui.graphics.nativeCanvas\n']:
    s = s.replace(imp, '')
open(p, 'w', encoding='utf-8').write(s)
print('ok')
