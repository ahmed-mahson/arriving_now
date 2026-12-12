import re

# Merchant home
p = r"E:\arriving_now\android\app\src\main\java\com\arrivingnow\app\ui\screens\MerchantScreens.kt"
s = open(p, encoding='utf-8').read()
old = "    ScreenColumn(bottomBar = { BottomNav(UserRole.Merchant, 0) { vm.navigate(it) } }) {\n        VelvetHeader {"
new = "    ScreenColumn(\n        header = {\n            VelvetHeader {"
assert old in s
s = s.replace(old, new, 1)
old2 = "        }\n        SectionTitle(\"إجراءات سريعة\")"
new2 = "            }\n        },\n        bottomBar = { BottomNav(UserRole.Merchant, 0) { vm.navigate(it) } },\n    ) {\n        SectionTitle(\"إجراءات سريعة\")"
assert old2 in s
s = s.replace(old2, new2, 1)
open(p, 'w', encoding='utf-8').write(s)
print('merchant ok')

# Courier home
p = r"E:\arriving_now\android\app\src\main\java\com\arrivingnow\app\ui\screens\CourierAndSharedScreens.kt"
s = open(p, encoding='utf-8').read()
old = "    ScreenColumn(bottomBar = { BottomNav(UserRole.Courier, 0) { vm.navigate(it) } }) {\n        VelvetHeader {"
new = "    ScreenColumn(\n        header = {\n            VelvetHeader {"
assert old in s
s = s.replace(old, new, 1)
old2 = "        }\n        SectionTitle(\"التوصيل الحالي\", actionLabel = if (active != null) \"فتح\" else null) { vm.navigate(Screen.CourierActive) }"
new2 = "            }\n        },\n        bottomBar = { BottomNav(UserRole.Courier, 0) { vm.navigate(it) } },\n    ) {\n        SectionTitle(\"التوصيل الحالي\", actionLabel = if (active != null) \"فتح\" else null) { vm.navigate(Screen.CourierActive) }"
assert old2 in s
s = s.replace(old2, new2, 1)
open(p, 'w', encoding='utf-8').write(s)
print('courier ok')
