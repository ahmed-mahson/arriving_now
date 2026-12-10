p = r"E:\arriving_now\android\app\src\main\java\com\arrivingnow\app\ui\screens\EntryScreens.kt"
lines = open(p, encoding='utf-8', errors='replace').readlines()
lines[379] = '            text = page.cta,\n'
lines[445] = '            text = "متابعة",\n'
lines[577] = '            text = "إرسال رمز التحقق",\n'
lines[688] = '            text = "تأكيد الدخول",\n'
open(p, 'w', encoding='utf-8').write(''.join(lines))
print('ok')
