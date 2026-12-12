p = r"E:\arriving_now\android\app\src\main\java\com\arrivingnow\app\ui\screens\EntryScreens.kt"
s = open(p, encoding='utf-8').read()
marker = '// ================================================================== رمز التحقق'
assert marker in s
new = r'''// ================================================================== إنشاء حساب

@Composable
fun RegisterScreen(vm: AppViewModel) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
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
        Spacer(Modifier.height(22.dp))
        PrimaryButton(
            text = "إنشاء الحساب",
            onClick = { vm.registerAccount(name, phone, roles[roleIndex], vm.countryCode) },
        )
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

'''
s = s.replace(marker, new + marker, 1)
open(p, 'w', encoding='utf-8').write(s)
print('ok')
