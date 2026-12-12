p = r"E:\arriving_now\android\app\src\main\java\com\arrivingnow\app\ui\screens\EntryScreens.kt"
s = open(p, encoding='utf-8').read()

# ---- Login: drop the Supabase email card ----
start = s.find('        TextButton(onClick = { realOpen = !realOpen }')
end = s.find('        Spacer(Modifier.height(18.dp))', start)
assert start != -1 and end != -1
s = s[:start] + s[end:]

old_states = '''    var realOpen by remember { mutableStateOf(false) }
    var realEmail by remember { mutableStateOf("") }
    var realPassword by remember { mutableStateOf("") }
    var realBusy by remember { mutableStateOf(false) }
    var realNote by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
'''
assert old_states in s
s = s.replace(old_states, '', 1)

# ---- Register: username instead of email ----
s = s.replace('''    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var authNote by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
''', '''    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
''', 1)

old_field = '''        LabeledField(
            "البريد الإلكتروني",
            email,
            { email = it.trim() },
            placeholder = "name@example.com",
            keyboardType = KeyboardType.Email,
            ltr = true,
        )'''
new_field = '''        LabeledField(
            "اسم المستخدم",
            username,
            { username = it.trim() },
            placeholder = "مثال: ahmed_ali",
            ltr = true,
        )'''
assert old_field in s
s = s.replace(old_field, new_field, 1)

s = s.replace(
    '"يُنشأ الحساب الحقيقي على Supabase، ثم يُفعّل بعد تأكيد البريد وموافقة مدير النظام."',
    '"سيُنشأ الحساب ويُفعّل بعد موافقة مدير النظام، ويمكنك الدخول برقم الجوال أو اسم المستخدم."',
    1,
)

start = s.find('        if (authNote != null) {')
end = s.find('        Spacer(Modifier.height(10.dp))', start)
assert start != -1 and end != -1
new_button = '''        PrimaryButton(
            text = "إنشاء الحساب",
            onClick = {
                vm.registerAccount(name, phone, roles[roleIndex], vm.countryCode, password, username)
            },
        )
'''
s = s[:start] + new_button + s[end:]

open(p, 'w', encoding='utf-8').write(s)
print('ok')
