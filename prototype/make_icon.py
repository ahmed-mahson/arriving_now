from PIL import Image

SRC = r'E:\arriving_now\arriving_now_logo.png'
im = Image.open(SRC).convert('RGBA')
w, h = im.size
px = im.load()
pts = []
for y in range(0, int(h * 0.585), 2):
    for x in range(0, w, 2):
        r, g, b, a = px[x, y]
        if a < 40:
            continue
        if (r > 205 and g > 205 and b > 205) or (r > 140 and g < 110 and b < 120):
            pts.append((x, y))
xs = [p[0] for p in pts]
ys = [p[1] for p in pts]
print('bbox', min(xs), min(ys), max(xs), max(ys))

# Crop to the symbol box with a little padding, then keep only white/red marks.
pad = int(w * 0.02)
box = (max(0, min(xs) - pad), max(0, min(ys) - pad),
       min(w, max(xs) + pad), min(h, max(ys) + pad))
print('crop', box)
sym = im.crop(box)
sp = sym.load()
sw, sh = sym.size
out = Image.new('RGBA', (sw, sh), (0, 0, 0, 0))
op = out.load()
for y in range(sh):
    for x in range(sw):
        r, g, b, a = sp[x, y]
        if a < 40:
            continue
        if r > 205 and g > 205 and b > 205:
            op[x, y] = (255, 255, 255, 255)
        elif r > 140 and g < 110 and b < 120:
            op[x, y] = (56, 189, 248, 255)  # Aqua Accent لنقطة الوصول
# Pad to square, centered, with transparent margins for the adaptive safe zone
side = max(sw, sh)
canvas = Image.new('RGBA', (side, side), (0, 0, 0, 0))
canvas.paste(out, ((side - sw) // 2, (side - sh) // 2))
# leave ~12% safe padding around the symbol
final_side = int(side / 0.76)
final = Image.new('RGBA', (final_side, final_side), (0, 0, 0, 0))
big = canvas.resize((int(side / 0.76), int(side / 0.76)), Image.LANCZOS)
final.paste(big, (0, 0))
final.save(r'E:\arriving_now\prototype\ic_launcher_foreground.png')
print('saved', final.size)
