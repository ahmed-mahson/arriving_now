from PIL import Image

im = Image.open(r'E:\arriving_now\arriving_now_logo.png').convert('RGBA')
w, h = im.size
px = im.load()
pts = []
for y in range(h):
    for x in range(w):
        r, g, b, a = px[x, y]
        if a > 40 and r > 140 and g < 110 and b < 120:
            pts.append((x, y))
print('red px', len(pts))
if pts:
    xs = [p[0] for p in pts]; ys = [p[1] for p in pts]
    print('bbox', min(xs), min(ys), max(xs), max(ys), 'of', w, h)
