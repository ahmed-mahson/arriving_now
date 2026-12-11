p = r'E:\arriving_now\android\app\src\main\java\com\arrivingnow\app\AppViewModel.kt'
lines = open(p, encoding='utf-8').read().splitlines(keepends=True)
# 1-based inclusive ranges to delete, bottom-up
for a, b in [(229, 261), (197, 214), (181, 190)]:
    del lines[a - 1:b]
open(p, 'w', encoding='utf-8').write(''.join(lines))
print('remaining lines', len(lines))
