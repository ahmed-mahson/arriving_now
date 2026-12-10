import re, sys
p = r"E:\arriving_now\android\app\src\main\java\com\arrivingnow\app\ui\screens\EntryScreens.kt"
s = open(p, encoding='utf-8').read()

old = r'''@Composable
fun SplashScreen(vm: AppViewModel) {
    val context = LocalContext.current
    val mediaPlayer = remember {
        try {
            MediaPlayer.create(context, R.raw.arriving_now_intro)?.apply {
                setVolume(1f, 1f)
                isLooping = false
            }
        } catch (_: Throwable) {
            null
        }
    }
    DisposableEffect(Unit) {
        mediaPlayer?.start()
        onDispose {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
    }

    val pinY = remember { Animatable(-260f) }
    val pinScale = remember { Animatable(0.72f) }
    val scooterX = remember { Animatable(-200f) }
    val scooterAlpha = remember { Animatable(0f) }
    val speed = remember { Animatable(0f) }
    val textY = remember { Animatable(46f) }
    val textAlpha = remember { Animatable(0f) }
    val englishAlpha = remember { Animatable(0f) }

    val tilt by rememberInfiniteTransition(label = "tilt").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "tiltValue",
    )

    LaunchedEffect(Unit) {
        launch {
            pinY.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        }
        launch { pinScale.animateTo(1f, tween(700, easing = FastOutSlowInEasing)) }
        delay(1000)
        launch { scooterX.animateTo(0f, tween(650, easing = FastOutSlowInEasing)) }
        scooterAlpha.animateTo(1f, tween(220))
        delay(1000)
        speed.animateTo(1f, tween(900, easing = LinearEasing))
        delay(1000)
        launch { textY.animateTo(0f, tween(600, easing = FastOutSlowInEasing)) }
        textAlpha.animateTo(1f, tween(500))
        delay(350)
        englishAlpha.animateTo(1f, tween(500))
        delay(1100)
        vm.finishSplash()
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(velvetBrush())
            .clickable(enabled = false) {},
        contentAlignment = Alignment.Center,
    ) {
        TextButton(
            onClick = { vm.finishSplash() },
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 8.dp, end = 12.dp),
        ) {
            Text("تخطي", color = Color.White.copy(alpha = 0.75f))
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(310.dp), contentAlignment = Alignment.Center) {
                // هالة الإضاءة البيضاء/المائية
                Canvas(Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(
                                AquaAccent.copy(alpha = 0.35f + 0.25f * speed.value),
                                Color.White.copy(alpha = 0.06f),
                                Color.Transparent,
                            ),
                        ),
                        radius = size.minDimension / 2,
                    )
                }

                // خطوط السرعة + نقطة الوصول
                Canvas(
                    Modifier
                        .align(Alignment.CenterStart)
                        .offset(x = 8.dp)
                        .size(width = 120.dp, height = 90.dp)
                ) {
                    val a = speed.value
                    val w = size.width
                    val h = size.height
                    val startX = (1f - a) * -30f
                    val rows = listOf(
                        Triple(0.30f, 0.55f, 0.85f),
                        Triple(0.48f, 0.75f, 1f),
                        Triple(0.66f, 0.42f, 0.7f),
                    )
                    rows.forEach { (y, len, alpha) ->
                        drawLine(
                            color = AquaAccent.copy(alpha = a * alpha),
                            start = androidx.compose.ui.geometry.Offset(startX, h * y),
                            end = androidx.compose.ui.geometry.Offset(startX + w * len, h * y),
                            strokeWidth = 10f,
                            cap = StrokeCap.Round,
                        )
                    }
                    drawCircle(
                        color = AquaGlow.copy(alpha = a),
                        radius = 6f,
                        center = androidx.compose.ui.geometry.Offset(startX + w * 0.22f, h * 0.82f),
                    )
                }

                // الدبوس
                Box(
                    Modifier
                        .align(Alignment.Center)
                        .offset(x = (-20).dp, y = (-26).dp)
                        .graphicsLayer {
                            translationY = pinY.value.dp.toPx()
                            scaleX = pinScale.value
                            scaleY = pinScale.value
                            rotationY = (tilt - 0.5f) * 12f
                            rotationX = (0.5f - tilt) * 6f
                            cameraDistance = 14f * density
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(R.drawable.logo_pin),
                        contentDescription = null,
                        modifier = Modifier.size(150.dp, 176.dp).graphicsLayer { scaleX = 1.06f; scaleY = 1.06f }.alpha(0.22f),
                    )
                    Image(
                        painter = painterResource(R.drawable.logo_pin),
                        contentDescription = null,
                        modifier = Modifier.size(150.dp, 176.dp).blur(22.dp).alpha(0.55f),
                    )
                    Image(
                        painter = painterResource(R.drawable.logo_pin),
                        contentDescription = null,
                        modifier = Modifier.size(150.dp, 176.dp),
                    )
                }

                // الدراجة
                Box(
                    Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 6.dp, y = (-8).dp)
                        .graphicsLayer {
                            translationX = scooterX.value.dp.toPx()
                            alpha = scooterAlpha.value
                            rotationZ = -4f + (1f - scooterAlpha.value) * -8f
                            rotationY = (tilt - 0.5f) * 16f
                            cameraDistance = 14f * density
                        },
                ) {
                    Image(
                        painter = painterResource(R.drawable.logo_scooter),
                        contentDescription = null,
                        modifier = Modifier.size(112.dp, 138.dp).blur(20.dp).alpha(0.5f),
                    )
                    Image(
                        painter = painterResource(R.drawable.logo_scooter),
                        contentDescription = null,
                        modifier = Modifier.size(112.dp, 138.dp),
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    translationY = textY.value.dp.toPx()
                    alpha = textAlpha.value
                },
            ) {
                Text(
                    "واصل الآن",
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White,
                    fontWeight = FontWeight.W800,
                )
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        "ARRIVING NOW",
                        style = MaterialTheme.typography.labelLarge,
                        color = AquaGlow,
                        letterSpacing = 5.sp,
                        modifier = Modifier.alpha(englishAlpha.value),
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "طلباتك من مكان واحد.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.75f),
                )
            }
        }
    }
}'''

new = r'''@Composable
fun SplashScreen(vm: AppViewModel) {
    val context = LocalContext.current
    val mediaPlayer = remember {
        try {
            MediaPlayer.create(context, R.raw.arriving_now_intro)?.apply {
                setVolume(1f, 1f)
                isLooping = false
            }
        } catch (_: Throwable) {
            null
        }
    }
    DisposableEffect(Unit) {
        mediaPlayer?.start()
        onDispose {
            runCatching { mediaPlayer?.stop() }
            runCatching { mediaPlayer?.release() }
        }
    }

    // 0-1s: الدبوس يسقط مع ارتداد + الغطاء يرتفع قليلاً (يُحاكى بحركة الرمز الكاملة)
    val dropY = remember { Animatable(-320f) }
    val dropScale = remember { Animatable(0.78f) }
    // 1-2s: انزلاق أفقي سريع (إحساس وصول الدراجة)
    val slideX = remember { Animatable(-90f) }
    val symbolAlpha = remember { Animatable(0f) }
    // 2-3s: خطوط السرعة
    val speed = remember { Animatable(0f) }
    // 3-4s: النص
    val textY = remember { Animatable(56f) }
    val textAlpha = remember { Animatable(0f) }
    val englishAlpha = remember { Animatable(0f) }

    val pulse by rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 0.92f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulseValue",
    )
    val tilt by rememberInfiniteTransition(label = "tilt").animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "tiltValue",
    )

    LaunchedEffect(Unit) {
        // 0.0 - 1.0: سقوط الدبوس مع ارتداد
        launch { symbolAlpha.animateTo(1f, tween(220)) }
        launch { dropScale.animateTo(1f, tween(700, easing = FastOutSlowInEasing)) }
        dropY.animateTo(
            0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow,
            ),
        )
        // 1.0 - 2.0: انزلاق الدراجة/الرمز من اليسار لليمين بسرعة
        slideX.animateTo(0f, tween(650, easing = FastOutSlowInEasing))
        // 2.0 - 3.0: خطوط السرعة تنزلق وتنبض
        speed.animateTo(1f, tween(900, easing = LinearEasing))
        // 3.0 - 4.0: النص يصعد ثم يظهر الإنجليزي
        launch { textY.animateTo(0f, tween(600, easing = FastOutSlowInEasing)) }
        textAlpha.animateTo(1f, tween(500))
        delay(280)
        englishAlpha.animateTo(1f, tween(500))
        delay(900)
        vm.finishSplash()
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(velvetBrush()),
        contentAlignment = Alignment.Center,
    ) {
        // هالات ضوء خلفية
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(AquaAccent.copy(alpha = 0.22f), Color.Transparent),
                    center = androidx.compose.ui.geometry.Offset(size.width * 0.5f, size.height * 0.42f),
                    radius = size.minDimension * 0.55f,
                ),
                radius = size.minDimension * 0.55f,
                center = androidx.compose.ui.geometry.Offset(size.width * 0.5f, size.height * 0.42f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color.White.copy(alpha = 0.08f), Color.Transparent),
                    center = androidx.compose.ui.geometry.Offset(size.width * 0.5f, size.height * 0.44f),
                    radius = size.minDimension * 0.28f,
                ),
                radius = size.minDimension * 0.28f,
                center = androidx.compose.ui.geometry.Offset(size.width * 0.5f, size.height * 0.44f),
            )
        }

        TextButton(
            onClick = { vm.finishSplash() },
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 10.dp, end = 14.dp),
        ) {
            Text("تخطي", color = Color.White.copy(alpha = 0.75f))
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(320.dp), contentAlignment = Alignment.Center) {
                // هالة الإضاءة البيضاء/المائية حول الشعار
                Canvas(Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(
                                AquaAccent.copy(alpha = 0.28f + 0.22f * speed.value),
                                Color.White.copy(alpha = 0.10f),
                                Color.Transparent,
                            ),
                        ),
                        radius = size.minDimension / 2.05f,
                    )
                }

                // خطوط السرعة (2-3 ثوانٍ) + نقطة وصول
                Canvas(
                    Modifier
                        .align(Alignment.CenterStart)
                        .offset(x = 6.dp, y = 18.dp)
                        .size(width = 130.dp, height = 90.dp)
                ) {
                    val a = speed.value
                    val w = size.width
                    val h = size.height
                    val pulseA = (0.65f + 0.35f * pulse).coerceIn(0f, 1f)
                    val startX = (1f - a) * -40f
                    val rows = listOf(
                        Triple(0.28f, 0.58f, 0.85f),
                        Triple(0.48f, 0.82f, 1f),
                        Triple(0.68f, 0.46f, 0.72f),
                    )
                    rows.forEach { (y, len, alpha) ->
                        drawLine(
                            color = AquaGlow.copy(alpha = a * alpha * pulseA),
                            start = androidx.compose.ui.geometry.Offset(startX, h * y),
                            end = androidx.compose.ui.geometry.Offset(startX + w * len, h * y),
                            strokeWidth = 10f,
                            cap = StrokeCap.Round,
                        )
                    }
                    drawCircle(
                        color = AquaGlow.copy(alpha = a),
                        radius = 7f,
                        center = androidx.compose.ui.geometry.Offset(startX + w * 0.18f, h * 0.84f),
                    )
                }

                // الشعار (بدون خلفية) مع توهج أبيض خفيف
                Box(
                    Modifier
                        .graphicsLayer {
                            translationY = dropY.value.dp.toPx()
                            translationX = slideX.value.dp.toPx()
                            scaleX = dropScale.value
                            scaleY = dropScale.value
                            rotationY = tilt * 8f
                            rotationX = -tilt * 3f
                            cameraDistance = 14f * density
                            alpha = symbolAlpha.value
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    // توهج أبيض خلف الشعار لإبرازه فوق الخلفية المخملية
                    Image(
                        painter = painterResource(R.drawable.logo_mark),
                        contentDescription = null,
                        modifier = Modifier
                            .size(250.dp)
                            .blur(26.dp)
                            .alpha(0.55f),
                        contentScale = ContentScale.Fit,
                    )
                    Image(
                        painter = painterResource(R.drawable.logo_mark),
                        contentDescription = null,
                        modifier = Modifier
                            .size(250.dp)
                            .graphicsLayer { scaleX = 1.03f; scaleY = 1.03f }
                            .alpha(0.20f),
                        contentScale = ContentScale.Fit,
                    )
                    Image(
                        painter = painterResource(R.drawable.arriving_now_logo),
                        contentDescription = "شعار واصل الآن",
                        modifier = Modifier.size(250.dp),
                        contentScale = ContentScale.Fit,
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    translationY = textY.value.dp.toPx()
                    alpha = textAlpha.value
                },
            ) {
                Text(
                    "واصل الآن",
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White,
                    fontWeight = FontWeight.W800,
                )
                Spacer(Modifier.height(4.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        "ARRIVING NOW",
                        style = MaterialTheme.typography.labelLarge,
                        color = AquaGlow,
                        letterSpacing = 5.sp,
                        modifier = Modifier.alpha(englishAlpha.value),
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    "طلباتك من مكان واحد.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.78f),
                )
            }
        }
    }
}'''
if old not in s:
    print('NOT FOUND')
    # debug
    import difflib
    # find approximate location
    idx = s.find('fun SplashScreen')
    print('idx', idx)
    sys.exit(1)
open(p,'w',encoding='utf-8').write(s.replace(old, new))
print('ok')
