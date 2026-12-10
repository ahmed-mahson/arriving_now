from PIL import Image

im = Image.open(r'E:\arriving_now\them new\arriving_now_logo_cobalt_velvet.png').convert('RGBA')
w, h = im.size
px = im.load()
rows = []
for y in range(0, h, 2):
    n = 0
    for x in range(0, w, 2):
        r, g, b, a = px[x, y]
        if not (r > 240 and g > 240 and b > 240):
            n += 1
    rows.append((y, n))
# print row bands with content
band = None
for y, n in rows:
    if n > 0 and band is None:
        band = y
    if n == 0 and band is not None:
        print('content band', band, '->', y)
        band = None
if band is not None:
    print('content band', band, '->', h)
# overall bbox
xs = []; ys = []
for y in range(0, h, 2):
    for x in range(0, w, 2):
        r, g, b, a = px[x, y]
        if not (r > 240 and g > 240 and b > 240):
            xs.append(x); ys.append(y)
print('bbox', min(xs), min(ys), max(xs), max(ys))
