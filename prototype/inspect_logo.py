from PIL import Image
from collections import Counter

im = Image.open(r'E:\arriving_now\them new\arriving_now_logo_cobalt_velvet.png').convert('RGBA')
w, h = im.size
print('size', w, h)
px = im.load()
cnt = Counter()
for y in range(0, h, 8):
    for x in range(0, w, 8):
        cnt[px[x, y]] += 1
for c, n in cnt.most_common(8):
    print(c, n)
print('corners', px[0, 0], px[w-1, 0], px[0, h-1], px[w-1, h-1])
# bbox of near-white
xs = []; ys = []
for y in range(0, h, 3):
    for x in range(0, w, 3):
        r, g, b, a = px[x, y]
        if r > 220 and g > 220 and b > 220 and a > 100:
            xs.append(x); ys.append(y)
print('white bbox', min(xs), min(ys), max(xs), max(ys))
