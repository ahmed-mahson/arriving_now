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
    var timeMs by remember { mutableLongStateOf(0L) }
    val duration = movie?.duration()?.toLong()?.takeIf { it > 0 } ?: 5150L

    LaunchedEffect(movie) {
        val startedAt = withFrameMillis { it }
        while (true) {
            withFrameMillis { now ->
                timeMs = (now - startedAt).coerceAtMost(duration)
            }
            if (timeMs >= duration) break
        }
        delay(120)
        vm.finishSplash()
    }

    Box(Modifier.fillMaxSize().background(velvetBrush())) {
        Canvas(Modifier.fillMaxSize()) {
            val gif = movie ?: return@Canvas
            gif.setTime((timeMs % duration).toInt())
            val scale = max(size.width / gif.width(), size.height / gif.height())
            val dx = (size.width - gif.width() * scale) / 2f
            val dy = (size.height - gif.height() * scale) / 2f
            withTransform({
                translate(dx, dy)
                scale(scale, scale, pivot = Offset.Zero)
            }) {
                gif.draw(drawContext.canvas.nativeCanvas)
            }
        }
        SplashFooter(Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun SplashFooter(modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            "تصميم وبرمجة م/احمد حسين محسون",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.9f),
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
                Modifier.size(14.dp).clip(CircleShape).background(Success.copy(alpha = 0.92f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(AppIcons.phone, contentDescription = "واتساب", tint = Color.White, modifier = Modifier.size(9.dp))
            }
            Spacer(Modifier.width(4.dp))
            Text("771421919", style = MaterialTheme.typography.labelSmall, color = AquaGlow)
            Spacer(Modifier.width(10.dp))
            Icon(AppIcons.send, contentDescription = "تليجرام", tint = AquaGlow, modifier = Modifier.size(14.dp))
        }
    }
}

'''
s = s[:start] + new + s[end:]
s = s.replace('painter = painterResource(R.drawable.logo_mark),', 'painter = painterResource(R.drawable.arriving_now_logo),')
open(p, 'w', encoding='utf-8').write(s)
print('ok')
