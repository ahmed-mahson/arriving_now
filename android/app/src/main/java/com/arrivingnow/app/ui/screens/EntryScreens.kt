package com.arrivingnow.app.ui.screens

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.media.MediaPlayer
import android.net.Uri
import android.widget.VideoView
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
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
import androidx.compose.ui.viewinterop.AndroidView
import com.arrivingnow.app.AppViewModel
import com.arrivingnow.app.R
import com.arrivingnow.app.data.UserRole
import com.arrivingnow.app.navigation.Screen
import com.arrivingnow.app.ui.components.AppIcons
import com.arrivingnow.app.ui.components.BrandBar
import com.arrivingnow.app.ui.components.Eyebrow
import com.arrivingnow.app.ui.components.FilterTabs
import com.arrivingnow.app.ui.components.GhostButton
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

@Composable
private fun SplashFooter(modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 18.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            "تصميم وبرمجة م/احمد حسين محسون",
            style = MaterialTheme.typography.labelSmall,
            color = VelvetDeep,
        )
        Spacer(Modifier.height(5.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            Text(
                "رقم الجوال ",
                style = MaterialTheme.typography.labelSmall,
                color = VelvetDeep,
            )
            Text("734840710", style = MaterialTheme.typography.labelSmall, color = Velvet)
            Spacer(Modifier.width(10.dp))
            Box(
                Modifier.size(14.dp).clip(CircleShape).background(Color(0xFF25D366)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(AppIcons.phone, contentDescription = "واتساب", tint = Color.White, modifier = Modifier.size(9.dp))
            }
            Spacer(Modifier.width(4.dp))
            Text("771421919", style = MaterialTheme.typography.labelSmall, color = Velvet)
            Spacer(Modifier.width(10.dp))
            Icon(AppIcons.send, contentDescription = "تليجرام", tint = Color(0xFF229ED9), modifier = Modifier.size(14.dp))
        }
    }
}

// ================================================================== الاستقبال

private data class OnboardPage(val eyebrow: String, val title: String, val text: String, val cta: String)

private val onboardPages = listOf(
    OnboardPage("من أول طلب… حتى باب العميل", "متجرك ومطعمك أقرب لعملائك", "اعرض نشاطك واستقبل طلبات عملائك وتابعها من مكان واحد.", "التالي"),
    OnboardPage("كل طلب له طريق", "لكل طلب طريق واضح", "تابع حالة الطلب، وتواصل مع المندوب حتى يكتمل التوصيل.", "التالي"),
    OnboardPage("اختر دورك، وواصل طريقك", "اختر دورك وابدأ الآن", "سجّل بصفتك صاحب متجر أو مطعم، أو انضم كمندوب توصيل، أو اطلب كعميل.", "اختيار نوع الحساب"),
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
                    painter = painterResource(R.drawable.arriving_now_logo),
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
                    else -> vm.navigate(Screen.Login)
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
                    modifier = Modifier.clickable { vm.navigate(Screen.Login) },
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
        Spacer(Modifier.height(12.dp))
        RoleCard(
            selected = vm.role == UserRole.Customer,
            title = "عميل",
            description = "اطلب من متاجرك المفضلة وتابع التوصيل حتى بابك.",
            icon = { Icon(AppIcons.cart, null, tint = Velvet, modifier = Modifier.size(30.dp)) },
            onClick = { vm.selectRole(UserRole.Customer) },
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
    var identifier by remember { mutableStateOf(com.arrivingnow.app.data.SessionStore.savedIdentifier() ?: "") }
    var password by remember { mutableStateOf("") }
    var rememberLogin by remember { mutableStateOf(com.arrivingnow.app.data.SessionStore.hasSaved()) }

    var realOpen by remember { mutableStateOf(false) }
    var realEmail by remember { mutableStateOf("") }
    var realPassword by remember { mutableStateOf("") }
    var realBusy by remember { mutableStateOf(false) }
    var realNote by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val context = LocalContext.current
    val keyguard = remember { context.getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager }
    val credentialLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            if (!vm.loginWithSavedSession()) vm.notify("لا توجد جلسة محفوظة على هذا الجهاز")
        }
    }

    ScreenColumn {
        Spacer(Modifier.height(8.dp))
        BrandBar(onHelp = { vm.navigate(Screen.Support) })
        Spacer(Modifier.height(14.dp))
        StepProgress(step = 2)
        Spacer(Modifier.height(22.dp))
        Eyebrow("أهلًا بعودتك")
        Spacer(Modifier.height(10.dp))
        Text("سجّل دخولك وواصل", style = MaterialTheme.typography.headlineMedium, color = Ink)
        Spacer(Modifier.height(8.dp))
        Text(
            "ادخل برقم جوالك أو اسم المستخدم وكلمة المرور.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
        )
        Spacer(Modifier.height(18.dp))

        GlassCard {
            LabeledField(
                "رقم الجوال أو اسم المستخدم",
                identifier,
                { identifier = it },
                placeholder = "05X XXX XXXX أو احمد محسون",
            )
            Spacer(Modifier.height(10.dp))
            LabeledField("كلمة المرور", password, { password = it }, placeholder = "••••••••", password = true)
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = rememberLogin,
                    onCheckedChange = { rememberLogin = it },
                    colors = CheckboxDefaults.colors(checkedColor = Velvet),
                )
                Text("حفظ تسجيل الدخول", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Spacer(Modifier.weight(1f))
                Text(
                    "نسيت كلمة المرور؟",
                    style = MaterialTheme.typography.bodySmall,
                    color = Velvet,
                    modifier = Modifier.clickable {
                        vm.notify("اطلب من مدير النظام تصفير كلمة المرور من لوحة الإدارة")
                    },
                )
            }
            Spacer(Modifier.height(10.dp))
            PrimaryButton(
                text = "دخول",
                onClick = { vm.passwordLogin(identifier, password, rememberLogin) },
                enabled = identifier.isNotBlank() && password.isNotBlank(),
            )
            if (com.arrivingnow.app.data.SessionStore.hasSaved()) {
                Spacer(Modifier.height(8.dp))
                GhostButton(
                    "الدخول بالبصمة",
                    icon = AppIcons.lock,
                    onClick = {
                        val intent = keyguard.createConfirmDeviceCredentialIntent(
                            "الدخول بالبصمة",
                            "أكد هويتك للدخول إلى واصل الآن",
                        )
                        if (intent != null) credentialLauncher.launch(intent)
                        else vm.notify("الجهاز لا يدعم التحقق بالبصمة أو قفل الشاشة")
                    },
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Text("ليس لديك حساب؟ ", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            Text(
                "إنشاء حساب جديد",
                style = MaterialTheme.typography.bodyMedium,
                color = Velvet,
                fontWeight = FontWeight.W700,
                modifier = Modifier.clickable { vm.navigate(Screen.Register) },
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "تجربة سريعة: 777123456 / 123456",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(10.dp))
        TextButton(onClick = { realOpen = !realOpen }, modifier = Modifier.fillMaxWidth()) {
            Text(
                if (realOpen) "إخفاء دخول Supabase" else "تسجيل الدخول بالبريد الإلكتروني",
                color = Velvet,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        if (realOpen) {
            GlassCard {
                LabeledField(
                    "البريد الإلكتروني",
                    realEmail,
                    { realEmail = it.trim() },
                    placeholder = "name@example.com",
                    keyboardType = KeyboardType.Email,
                    ltr = true,
                )
                Spacer(Modifier.height(8.dp))
                LabeledField("كلمة المرور", realPassword, { realPassword = it }, password = true)
                if (realNote != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(realNote!!, style = MaterialTheme.typography.bodySmall, color = com.arrivingnow.app.ui.theme.ErrorRed)
                }
                Spacer(Modifier.height(12.dp))
                if (realBusy) {
                    Box(Modifier.fillMaxWidth().height(72.dp), contentAlignment = Alignment.Center) {
                        com.arrivingnow.app.ui.components.BrandLoadingIndicator(size = 56.dp)
                    }
                } else {
                    PrimaryButton("دخول", onClick = {
                        if (realEmail.isBlank() || realPassword.isBlank()) {
                            realNote = "أدخل البريد وكلمة المرور"
                        } else {
                            realBusy = true
                            realNote = null
                            scope.launch {
                                when (val result = com.arrivingnow.app.data.SupabaseClient.signIn(realEmail, realPassword)) {
                                    is com.arrivingnow.app.data.SupaResult.Success -> {
                                        val session = result.value
                                        vm.saveSupaSession(session)
                                        var roleName = session.role ?: "customer"
                                        var approved = true
                                        when (val profile = com.arrivingnow.app.data.SupabaseClient.select(
                                            "profiles",
                                            "id=eq.${session.userId}&select=approved,role",
                                            session.accessToken,
                                        )) {
                                            is com.arrivingnow.app.data.SupaResult.Success -> if (profile.value.length() > 0) {
                                                val row = profile.value.getJSONObject(0)
                                                approved = row.optBoolean("approved", true)
                                                roleName = row.optString("role", roleName)
                                            }
                                            is com.arrivingnow.app.data.SupaResult.Failure -> Unit
                                        }
                                        if (!approved) {
                                            realNote = "حسابك بانتظار موافقة مدير النظام"
                                        } else if (roleName == "admin") {
                                            vm.openAdminRoot()
                                            if (rememberLogin) com.arrivingnow.app.data.SessionStore.save(session.email, "ADMIN")
                                        } else {
                                            val target = when (roleName) {
                                                "merchant" -> UserRole.Merchant
                                                "courier" -> UserRole.Courier
                                                else -> UserRole.Customer
                                            }
                                            vm.openHomeFor(target)
                                            if (rememberLogin) com.arrivingnow.app.data.SessionStore.save(session.email, target.name.uppercase())
                                            vm.notify("مرحبًا ${session.fullName ?: ""}")
                                        }
                                    }
                                    is com.arrivingnow.app.data.SupaResult.Failure -> realNote = result.message
                                }
                                realBusy = false
                            }
                        }
                    })
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.height(18.dp))
    }
}

// ================================================================== إنشاء حساب

@Composable
fun RegisterScreen(vm: AppViewModel) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var authNote by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val roles = listOf(UserRole.Customer, UserRole.Merchant, UserRole.Courier)
    val labels = listOf("عميل", "صاحب متجر أو مطعم", "مندوب توصيل")
    var roleIndex by remember { mutableStateOf(roles.indexOf(vm.role ?: UserRole.Customer).coerceAtLeast(0)) }

    ScreenColumn {
        com.arrivingnow.app.ui.components.AppTopBar(
            title = "إنشاء حساب",
            subtitle = "خطوة واحدة وتبدأ",
            onBack = { vm.goBack() },
        )
        Spacer(Modifier.height(8.dp))
        Eyebrow("حساب جديد")
        Spacer(Modifier.height(10.dp))
        Text("أنشئ حسابك في واصل الآن", style = MaterialTheme.typography.headlineMedium, color = Ink)
        Spacer(Modifier.height(8.dp))
        Text(
            "اختر نوع حسابك وأدخل بياناتك، وسيراجع مدير النظام الحساب قبل تفعيل الدخول.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
        )
        Spacer(Modifier.height(18.dp))
        LabeledField("الاسم الكامل", name, { name = it }, placeholder = "مثال: أحمد علي")
        Spacer(Modifier.height(12.dp))
        PhoneField(
            value = phone,
            onValueChange = { phone = it },
            countryCode = vm.countryCode,
            onCountryCodeChange = { vm.changeCountryCode(it) },
        )
        Spacer(Modifier.height(14.dp))
        Text("نوع الحساب", style = MaterialTheme.typography.labelMedium, color = Ink)
        Spacer(Modifier.height(7.dp))
        FilterTabs(labels, roleIndex, onSelect = { roleIndex = it })
        Spacer(Modifier.height(14.dp))
        LabeledField(
            "البريد الإلكتروني",
            email,
            { email = it.trim() },
            placeholder = "name@example.com",
            keyboardType = KeyboardType.Email,
            ltr = true,
        )
        Spacer(Modifier.height(10.dp))
        LabeledField(
            "كلمة المرور",
            password,
            { password = it },
            placeholder = "6 أحرف على الأقل",
            password = true,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "يُنشأ الحساب الحقيقي على Supabase، ثم يُفعّل بعد تأكيد البريد وموافقة مدير النظام.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
        )
        if (authNote != null) {
            Spacer(Modifier.height(8.dp))
            Text(authNote!!, style = MaterialTheme.typography.bodySmall, color = com.arrivingnow.app.ui.theme.ErrorRed)
        }
        Spacer(Modifier.height(18.dp))
        if (busy) {
            Box(Modifier.fillMaxWidth().height(80.dp), contentAlignment = Alignment.Center) {
                com.arrivingnow.app.ui.components.BrandLoadingIndicator(size = 64.dp)
            }
        } else {
            PrimaryButton(
                text = "إنشاء الحساب",
                onClick = {
                    val selected = roles[roleIndex]
                    if (email.isBlank() || password.length < 6) {
                        authNote = "أدخل بريدًا إلكترونيًا صحيحًا وكلمة مرور من 6 أحرف على الأقل"
                    } else {
                        authNote = null
                        busy = true
                        scope.launch {
                            when (val result = com.arrivingnow.app.data.SupabaseClient.signUp(
                                email = email,
                                password = password,
                                fullName = name,
                                phone = "${vm.countryCode} ${phone.filter { it.isDigit() }}",
                                role = selected.name.lowercase(),
                            )) {
                                is com.arrivingnow.app.data.SupaResult.Success -> {
                                    if (vm.registerAccount(name, phone, selected, vm.countryCode, password, email)) {
                                        vm.notify(result.value)
                                    }
                                }
                                is com.arrivingnow.app.data.SupaResult.Failure -> authNote = result.message
                            }
                            busy = false
                        }
                    }
                },
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            "بالإنشاء أنت توافق على الشروط وسياسة الخصوصية، وسيتم التحقق من الحساب بموافقة الإدارة.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(18.dp))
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
        var verifying by remember { mutableStateOf(false) }
        LaunchedEffect(verifying) {
            if (verifying) {
                delay(900)
                verifying = false
                vm.verifyOtp(code)
            }
        }
        if (verifying) {
            Box(Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
                com.arrivingnow.app.ui.components.BrandLoadingIndicator(size = 84.dp)
            }
        } else {
            PrimaryButton(
                text = "تأكيد الدخول",
                onClick = { if (code.length == 4) verifying = true },
                enabled = code.length == 4,
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = { vm.resendOtp() }) { Text("إعادة إرسال الرمز", color = Velvet) }
            TextButton(onClick = { vm.goBack() }) { Text("تعديل الرقم", color = TextSecondary) }
        }
    }
}
