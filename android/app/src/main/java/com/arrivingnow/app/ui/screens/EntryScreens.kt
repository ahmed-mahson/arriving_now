package com.arrivingnow.app.ui.screens

import android.media.MediaPlayer
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arrivingnow.app.AppViewModel
import com.arrivingnow.app.R
import com.arrivingnow.app.data.UserRole
import com.arrivingnow.app.navigation.Screen
import com.arrivingnow.app.ui.components.AppIcons
import com.arrivingnow.app.ui.components.BrandBar
import com.arrivingnow.app.ui.components.Eyebrow
import com.arrivingnow.app.ui.components.GlassCard
import com.arrivingnow.app.ui.components.LabeledField
import com.arrivingnow.app.ui.components.PhoneField
import com.arrivingnow.app.ui.components.PrimaryButton
import com.arrivingnow.app.ui.components.ScreenColumn
import com.arrivingnow.app.ui.components.SectionTitle
import com.arrivingnow.app.ui.components.StepProgress
import com.arrivingnow.app.ui.theme.AquaAccent
import com.arrivingnow.app.ui.theme.AquaCyan
import com.arrivingnow.app.ui.theme.AquaGlow
import com.arrivingnow.app.ui.theme.GlassBorderAqua
import com.arrivingnow.app.ui.theme.IconInactive
import com.arrivingnow.app.ui.theme.Ink
import com.arrivingnow.app.ui.theme.Success
import com.arrivingnow.app.ui.theme.TextSecondary
import com.arrivingnow.app.ui.theme.Velvet
import com.arrivingnow.app.ui.theme.VelvetDeep
import com.arrivingnow.app.ui.theme.VelvetSheen
import com.arrivingnow.app.ui.theme.WaterMist
import com.arrivingnow.app.ui.theme.velvetBrush
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ================================================================== الشاشة الافتتاحية المتحركة

@Composable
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

    // 0-1s: الدبوس يسقط مع ارتداد + الغطاء يرتفع قليلاً (حركة الرمز كاملة)
    val dropY = remember { Animatable(-320f) }
    val dropScale = remember { Animatable(0.78f) }
    // 1-2s: انزلاق سريع من اليسار لليمين (إحساس وصول الدراجة)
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
        animationSpec = infiniteRepeatable(animation = tween(900, easing = FastOutSlowInEasing), repeatMode = RepeatMode.Reverse),
        label = "pulseValue",
    )
    val tilt by rememberInfiniteTransition(label = "tilt").animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(3200, easing = FastOutSlowInEasing), repeatMode = RepeatMode.Reverse),
        label = "tiltValue",
    )

    LaunchedEffect(Unit) {
        // 0.0 - 1.0: سقوط الدبوس مع ارتداد
        launch { symbolAlpha.animateTo(1f, tween(220)) }
        launch { dropScale.animateTo(1f, tween(700, easing = FastOutSlowInEasing)) }
        dropY.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        // 1.0 - 2.0: انزلاق من اليسار لليمين بسرعة
        slideX.animateTo(0f, tween(650, easing = FastOutSlowInEasing))
        // 2.0 - 3.0: خطوط السرعة تنزلق وتنبض
        speed.animateTo(1f, tween(900, easing = LinearEasing))
        // 3.0 - 4.0: "واصل الآن" يصعد ثم "Arriving Now" يظهر
        launch { textY.animateTo(0f, tween(600, easing = FastOutSlowInEasing)) }
        textAlpha.animateTo(1f, tween(500))
        delay(280)
        englishAlpha.animateTo(1f, tween(500))
        delay(900)
        vm.finishSplash()
    }

    Box(
        Modifier.fillMaxSize().background(velvetBrush()),
        contentAlignment = Alignment.Center,
    ) {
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
        ) { Text("تخطي", color = Color.White.copy(alpha = 0.75f)) }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(320.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(AquaAccent.copy(alpha = 0.28f + 0.22f * speed.value), Color.White.copy(alpha = 0.10f), Color.Transparent),
                        ),
                        radius = size.minDimension / 2.05f,
                    )
                }

                // خطوط السرعة (2-3 ثوانٍ)
                Canvas(Modifier.align(Alignment.CenterStart).offset(x = 6.dp, y = 18.dp).size(width = 130.dp, height = 90.dp)) {
                    val a = speed.value
                    val w = size.width
                    val h = size.height
                    val pulseA = (0.65f + 0.35f * pulse).coerceIn(0f, 1f)
                    val startX = (1f - a) * -40f
                    listOf(Triple(0.28f, 0.58f, 0.85f), Triple(0.48f, 0.82f, 1f), Triple(0.68f, 0.46f, 0.72f)).forEach { (yy, len, alpha) ->
                        drawLine(
                            color = AquaGlow.copy(alpha = a * alpha * pulseA),
                            start = androidx.compose.ui.geometry.Offset(startX, h * yy),
                            end = androidx.compose.ui.geometry.Offset(startX + w * len, h * yy),
                            strokeWidth = 10f,
                            cap = StrokeCap.Round,
                        )
                    }
                    drawCircle(color = AquaGlow.copy(alpha = a), radius = 7f, center = androidx.compose.ui.geometry.Offset(startX + w * 0.18f, h * 0.84f))
                }

                // الشعار بدون خلفية + توهج أبيض خفيف لإبرازه
                Box(
                    Modifier.graphicsLayer {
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
                    Image(
                        painter = painterResource(R.drawable.logo_mark),
                        contentDescription = null,
                        modifier = Modifier.size(250.dp).blur(26.dp).alpha(0.55f),
                        contentScale = ContentScale.Fit,
                    )
                    Image(
                        painter = painterResource(R.drawable.logo_mark),
                        contentDescription = null,
                        modifier = Modifier.size(250.dp).graphicsLayer { scaleX = 1.03f; scaleY = 1.03f }.alpha(0.20f),
                        contentScale = ContentScale.Fit,
                    )
                    Image(
                        painter = painterResource(R.drawable.logo_mark),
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
                Text("واصل الآن", style = MaterialTheme.typography.displaySmall, color = Color.White, fontWeight = FontWeight.W800)
                Spacer(Modifier.height(4.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text("ARRIVING NOW", style = MaterialTheme.typography.labelLarge, color = AquaGlow, letterSpacing = 5.sp, modifier = Modifier.alpha(englishAlpha.value))
                }
                Spacer(Modifier.height(12.dp))
                Text("طلباتك من مكان واحد.", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.78f))
            }
        }
    }
}

// ================================================================== الاستقبال

private data class OnboardPage(val eyebrow: String, val title: String, val text: String, val cta: String)

private val onboardPages = listOf(
    OnboardPage("من أول طلب… حتى باب العميل", "متجرك ومطعمك أقرب لعملائك", "اعرض نشاطك واستقبل طلبات عملائك وتابعها من مكان واحد.", "التالي"),
    OnboardPage("كل طلب له طريق", "لكل طلب طريق واضح", "تابع حالة الطلب، وتواصل مع المندوب حتى يكتمل التوصيل.", "التالي"),
    OnboardPage("اختر دورك، وواصل طريقك", "اختر دورك وابدأ الآن", "سجّل بصفتك صاحب متجر أو مطعم، أو انضم كمندوب توصيل.", "اختيار نوع الحساب"),
)

@Composable
fun OnboardingScreen(vm: AppViewModel) {
    val page = onboardPages[vm.onboardingStep.coerceIn(0, 2)]
    ScreenColumn {
        Spacer(Modifier.height(8.dp))
        BrandBar(onHelp = { vm.navigate(Screen.Support) })
        Spacer(Modifier.height(14.dp))
        StepProgress(step = vm.onboardingStep)
        Spacer(Modifier.height(22.dp))
        Eyebrow(page.eyebrow)
        Spacer(Modifier.height(10.dp))
        Text(page.title, style = MaterialTheme.typography.headlineMedium, color = Ink)
        Spacer(Modifier.height(8.dp))
        Text(page.text, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)

        Spacer(Modifier.height(22.dp))
        GlassCard(padding = 18.dp) {
            Box(Modifier.fillMaxWidth().height(190.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(listOf(AquaAccent.copy(alpha = 0.3f), Color.Transparent)),
                        radius = size.minDimension / 2,
                    )
                    drawCircle(
                        color = VelvetSheen.copy(alpha = 0.18f),
                        radius = size.minDimension * 0.34f,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f),
                    )
                    drawCircle(
                        color = AquaCyan.copy(alpha = 0.25f),
                        radius = size.minDimension * 0.43f,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f),
                    )
                }
                Image(
                    painter = painterResource(R.drawable.logo_symbol),
                    contentDescription = null,
                    modifier = Modifier.size(150.dp),
                    contentScale = ContentScale.Fit,
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.fillMaxWidth()) {
            repeat(3) { index ->
                Box(
                    Modifier
                        .height(7.dp)
                        .width(if (index == vm.onboardingStep) 26.dp else 7.dp)
                        .clip(CircleShape)
                        .background(if (index == vm.onboardingStep) Velvet else AquaAccent.copy(alpha = 0.3f))
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        PrimaryButton(
            text = page.cta,
            onClick = {
                when {
                    vm.onboardingStep < 2 -> vm.nextOnboarding()
                    else -> vm.navigate(Screen.RoleSelection)
                }
            },
        )
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = { vm.previousOnboarding() }, enabled = vm.onboardingStep > 0) {
                Text("السابق", color = if (vm.onboardingStep > 0) Velvet else IconInactive)
            }
            TextButton(onClick = { vm.skipOnboarding() }) { Text("تخطي", color = TextSecondary) }
        }
        if (vm.onboardingStep == 2) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Text("لدي حساب؟ ", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                Text(
                    "تسجيل الدخول",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Velvet,
                    fontWeight = FontWeight.W700,
                    modifier = Modifier.clickable { vm.navigate(Screen.RoleSelection) },
                )
            }
        }
        Spacer(Modifier.height(18.dp))
    }
}

// ================================================================== اختيار الدور

@Composable
fun RoleSelectionScreen(vm: AppViewModel) {
    ScreenColumn {
        Spacer(Modifier.height(8.dp))
        BrandBar(onHelp = { vm.navigate(Screen.Support) })
        Spacer(Modifier.height(14.dp))
        StepProgress(step = 1)
        Spacer(Modifier.height(24.dp))
        Eyebrow("ابدأ رحلتك مع واصل الآن")
        Spacer(Modifier.height(10.dp))
        Text("كيف تريد استخدام التطبيق؟", style = MaterialTheme.typography.headlineMedium, color = Ink)
        Spacer(Modifier.height(8.dp))
        Text("اختر نوع حسابك لنجهّز لك التجربة المناسبة.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Spacer(Modifier.height(22.dp))

        RoleCard(
            selected = vm.role == UserRole.Merchant,
            title = "صاحب متجر أو مطعم",
            description = "استقبل الطلبات وأدر نشاطك من مكان واحد.",
            icon = { Icon(AppIcons.store, null, tint = Velvet, modifier = Modifier.size(30.dp)) },
            onClick = { vm.selectRole(UserRole.Merchant) },
        )
        Spacer(Modifier.height(12.dp))
        RoleCard(
            selected = vm.role == UserRole.Courier,
            title = "مندوب توصيل",
            description = "تابع الطلبات واستلم فرص التوصيل بسهولة.",
            icon = { Icon(AppIcons.scooter, null, tint = Velvet, modifier = Modifier.size(30.dp)) },
            onClick = { vm.selectRole(UserRole.Courier) },
        )

        Spacer(Modifier.height(26.dp))
        PrimaryButton(
            text = "متابعة",
            onClick = { vm.continueFromRole() },
            enabled = vm.role != null,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            "يمكنك اختيار الدور المناسب لك ومتابعة التسجيل بخطوات بسيطة.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun RoleCard(
    selected: Boolean,
    title: String,
    description: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(22.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                if (selected) {
                    Brush.linearGradient(listOf(VelvetSheen.copy(alpha = 0.14f), Color.White.copy(alpha = 0.8f)))
                } else {
                    Brush.linearGradient(listOf(Color.White.copy(alpha = 0.7f), AquaAccent.copy(alpha = 0.1f)))
                }
            )
            .border(if (selected) 2.dp else 1.dp, if (selected) AquaAccent else GlassBorderAqua, shape)
            .clickable(onClick = onClick)
            .padding(17.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(60.dp).clip(RoundedCornerShape(18.dp)).background(AquaAccent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) { icon() }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = Ink)
            Spacer(Modifier.height(3.dp))
            Text(description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        if (selected) {
            Box(
                Modifier.size(24.dp).clip(CircleShape).background(Velvet),
                contentAlignment = Alignment.Center,
            ) {
                Icon(AppIcons.check, null, tint = Color.White, modifier = Modifier.size(14.dp))
            }
        }
    }
}

// ================================================================== تسجيل الدخول

@Composable
fun LoginScreen(vm: AppViewModel) {
    var phoneText by remember { mutableStateOf("") }
    var dialog by remember { mutableStateOf<String?>(null) }

    ScreenColumn {
        Spacer(Modifier.height(8.dp))
        BrandBar(onHelp = { vm.navigate(Screen.Support) })
        Spacer(Modifier.height(14.dp))
        StepProgress(step = 2)
        Spacer(Modifier.height(22.dp))
        Eyebrow("أهلاً بعودتك")
        Spacer(Modifier.height(10.dp))
        Text("سجّل دخولك وواصل", style = MaterialTheme.typography.headlineMedium, color = Ink)
        Spacer(Modifier.height(8.dp))
        Text("أدخل رقم جوالك لنرسل لك رمز تحقق آمن.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)

        Spacer(Modifier.height(16.dp))
        Row(
            Modifier
                .clip(CircleShape)
                .background(AquaAccent.copy(alpha = 0.16f))
                .border(1.dp, GlassBorderAqua, CircleShape)
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(if (vm.role == UserRole.Courier) AppIcons.scooter else AppIcons.store, null, tint = Velvet, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(vm.role?.label ?: "اختر الدور", style = MaterialTheme.typography.labelMedium, color = Velvet)
            Text(" · ", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            Text(
                "تغيير",
                style = MaterialTheme.typography.labelMedium,
                color = VelvetSheen,
                modifier = Modifier.clickable { vm.changeRole() },
            )
        }

        Spacer(Modifier.height(18.dp))
        Image(
            painter = painterResource(R.drawable.arriving_now_logo),
            contentDescription = null,
            modifier = Modifier.size(96.dp).clip(RoundedCornerShape(28.dp)).align(Alignment.CenterHorizontally),
            contentScale = ContentScale.Crop,
        )
        Spacer(Modifier.height(20.dp))

        PhoneField(
            value = phoneText,
            onValueChange = {
                phoneText = it
                vm.clearPhoneError()
            },
            countryCode = vm.countryCode,
            onCountryCodeChange = { vm.setCountryCode(it) },
            isError = vm.phoneError,
        )

        Spacer(Modifier.height(10.dp))
        Text(
            "بالمتابعة، أنت توافق على الشروط والأحكام وسياسة الخصوصية.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(18.dp))
        PrimaryButton(
            text = "إرسال رمز التحقق",
            onClick = { vm.submitPhone(phoneText) },
        )
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Text("ليس لديك حساب؟ ", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            Text(
                "إنشاء حساب جديد",
                style = MaterialTheme.typography.bodyMedium,
                color = Velvet,
                fontWeight = FontWeight.W700,
                modifier = Modifier.clickable { vm.navigate(Screen.Otp) },
            )
        }
        Spacer(Modifier.height(20.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Icon(AppIcons.lock, null, tint = TextSecondary, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(6.dp))
            Text("بياناتك محمية وتسجيلك بسيط", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        Spacer(Modifier.height(18.dp))
    }

    if (dialog != null) {
        AlertDialog(
            onDismissRequest = { dialog = null },
            confirmButton = { TextButton(onClick = { dialog = null }) { Text("حسنًا") } },
            title = { Text(dialog!!) },
            text = {
                Text(
                    if (dialog == "الشروط والأحكام") {
                        "باستخدامك واصل الآن توافق على تقديم بيانات صحيحة عن متجرك أو حسابك كمندوب توصيل، وعلى الالتزام بقواعد المنصة."
                    } else {
                        "تحمي واصل الآن بياناتك، ولا تشارك موقع التوصيل إلا أثناء تنفيذ الطلب وبموافقتك."
                    }
                )
            },
        )
    }
}

// ================================================================== رمز التحقق

@Composable
fun OtpScreen(vm: AppViewModel) {
    val digits = remember { mutableStateListOf("", "", "", "") }
    val focus = remember { List(4) { FocusRequester() } }
    val code = digits.joinToString("")

    ScreenColumn {
        Spacer(Modifier.height(4.dp))
        com.arrivingnow.app.ui.components.AppTopBar(
            title = "التحقق من رقمك",
            subtitle = "خطوة واحدة للدخول",
            onBack = { vm.goBack() },
        )
        Spacer(Modifier.height(10.dp))
        Eyebrow("رمز التحقق")
        Spacer(Modifier.height(10.dp))
        Text("أدخل الرمز المرسل إليك", style = MaterialTheme.typography.headlineMedium, color = Ink)
        Spacer(Modifier.height(8.dp))
        Text(
            "أرسلنا رمزًا مكوّنًا من 4 أرقام إلى ${vm.fullPhone.ifBlank { vm.countryCode + " 777 123 456" }}.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
        )
        Spacer(Modifier.height(24.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            repeat(4) { index ->
                OutlinedTextField(
                    value = digits[index],
                    onValueChange = { raw ->
                        val digit = raw.filter { it.isDigit() }.takeLast(1)
                        digits[index] = digit
                        vm.clearOtpError()
                        if (digit.isNotEmpty() && index < 3) focus[index + 1].requestFocus()
                    },
                    modifier = Modifier.weight(1f).focusRequester(focus[index]),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.headlineSmall.copy(textAlign = TextAlign.Center),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    shape = RoundedCornerShape(15.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = if (vm.otpError) com.arrivingnow.app.ui.theme.ErrorRed else VelvetSheen,
                        unfocusedBorderColor = if (vm.otpError) com.arrivingnow.app.ui.theme.ErrorRed else GlassBorderAqua,
                        focusedContainerColor = Color.White.copy(alpha = 0.8f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.65f),
                    ),
                )
            }
        }
        if (vm.otpError) {
            Spacer(Modifier.height(8.dp))
            Text(
                "الرمز غير صحيح. جرّب مرة أخرى.",
                style = MaterialTheme.typography.bodySmall,
                color = com.arrivingnow.app.ui.theme.ErrorRed,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(
            "للعرض التجريبي استخدم الرمز 1234",
            style = MaterialTheme.typography.bodySmall,
            color = Velvet,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        PrimaryButton(
            text = "تأكيد الدخول",
            onClick = { vm.verifyOtp(code) },
            enabled = code.length == 4,
        )
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = { vm.resendOtp() }) { Text("إعادة إرسال الرمز", color = Velvet) }
            TextButton(onClick = { vm.goBack() }) { Text("تعديل الرقم", color = TextSecondary) }
        }
    }
}
