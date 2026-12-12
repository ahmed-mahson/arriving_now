p = r"E:\arriving_now\android\app\src\main\java\com\arrivingnow\app\ui\screens\AdminScreens.kt"
s = open(p, encoding='utf-8').read()
states = '''    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf<String?>(null) }
    var checking by remember { mutableStateOf(false) }

'''
assert states in s
s = s.replace(states, '', 1)
start = s.find('    SectionTitle("قاعدة البيانات")')
end = s.find('\n}', start)
assert start != -1 and end != -1
s = s[:start] + s[end + 1:]
open(p, 'w', encoding='utf-8').write(s)
print('ok')
