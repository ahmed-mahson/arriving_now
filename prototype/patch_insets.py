p = r"E:\arriving_now\android\app\src\main\java\com\arrivingnow\app\ui\components\Components.kt"
s = open(p, encoding='utf-8').read()

# imports
s = s.replace(
    "import androidx.compose.foundation.layout.height\n",
    "import androidx.compose.foundation.layout.height\nimport androidx.compose.foundation.layout.imePadding\nimport androidx.compose.foundation.layout.navigationBarsPadding\nimport androidx.compose.foundation.layout.statusBarsPadding\n",
    1,
)

old = '''    Column(modifier.fillMaxSize().background(ScreenGradient)) {
        val contentModifier = if (scrollable) {
            Modifier.weight(1f).verticalScroll(rememberScrollState())
        } else {
            Modifier.weight(1f)
        }
        Column(
            modifier = contentModifier.fillMaxWidth().padding(horizontal = horizontalPadding),
            content = content,
        )'''
new = '''    Column(modifier.fillMaxSize().background(ScreenGradient).imePadding()) {
        val contentModifier = if (scrollable) {
            Modifier.weight(1f).verticalScroll(rememberScrollState())
        } else {
            Modifier.weight(1f)
        }
        Column(
            modifier = contentModifier
                .fillMaxWidth()
                .then(if (bottomBar == null) Modifier.navigationBarsPadding() else Modifier)
                .padding(horizontal = horizontalPadding),
            content = content,
        )'''
assert old in s
s = s.replace(old, new)

old = '''        modifier = modifier.fillMaxWidth().background(velvetBrush()).padding(horizontal = 22.dp, vertical = 14.dp),'''
new = '''        modifier = modifier
            .fillMaxWidth()
            .background(velvetBrush())
            .statusBarsPadding()
            .padding(horizontal = 22.dp, vertical = 14.dp),'''
assert old in s
s = s.replace(old, new)

old = '''    Row(
        modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(R.drawable.arriving_now_logo),'''
new = '''    Row(
        modifier.fillMaxWidth().statusBarsPadding(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(R.drawable.arriving_now_logo),'''
assert old in s
s = s.replace(old, new)

old = '''    Row(modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {'''
new = '''    Row(modifier.fillMaxWidth().statusBarsPadding().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {'''
assert old in s
s = s.replace(old, new)

old = '''    Surface(color = Color.White.copy(alpha = 0.92f), shadowElevation = 14.dp, modifier = modifier.fillMaxWidth()) {'''
new = '''    Surface(
        color = Color.White.copy(alpha = 0.92f),
        shadowElevation = 14.dp,
        modifier = modifier.fillMaxWidth().navigationBarsPadding(),
    ) {'''
assert old in s
s = s.replace(old, new)

open(p, 'w', encoding='utf-8').write(s)
print('ok')
