p = r"E:\arriving_now\android\app\src\main\java\com\arrivingnow\app\ui\screens\EntryScreens.kt"
s = open(p, encoding='utf-8').read()
start = s.find('@Composable\nfun LoginScreen')
end = s.find('// ================================================================== إنشاء حساب')
assert start != -1 and end != -1
new = r'''@Composable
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

'''
s = s[:start] + new + s[end:]
open(p, 'w', encoding='utf-8').write(s)
print('ok')
