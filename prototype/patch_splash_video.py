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

    LaunchedEffect(failed) {
        if (failed) vm.finishSplash()
    }

    Box(Modifier.fillMaxSize().background(velvetBrush())) {
        // الفيديو يملأ الشاشة مع قصّ الجانبين للحفاظ على النسبة
        Box(Modifier.fillMaxSize().clipToBounds(), contentAlignment = Alignment.Center) {
            AndroidView(
                modifier = Modifier.fillMaxHeight().aspectRatio(4f / 7f),
                factory = { ctx ->
                    VideoView(ctx).apply {
                        setBackgroundColor(android.graphics.Color.TRANSPARENT)
                        setVideoURI(
                            Uri.parse("android.resource://${ctx.packageName}/${R.raw.arriving_now_welcome}")
                        )
                        setOnPreparedListener { mp ->
                            mp.isLooping = false
                            mp.setVolume(0f, 0f)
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
                com.arrivingnow.app.ui.components.BrandLoadingIndicator(size = 150.dp)
            }
        }

        TextButton(
            onClick = { vm.finishSplash() },
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 14.dp, end = 18.dp),
        ) {
            Text("تخطي", color = Color.White.copy(alpha = 0.82f))
        }
    }
}

'''
open(p, 'w', encoding='utf-8').write(s[:start] + new + s[end:])
print('ok')
