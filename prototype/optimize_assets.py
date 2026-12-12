from PIL import Image
import os

res = r'E:\arriving_now\android\app\src\main\res'
them = r'E:\arriving_now\them new'

# ---------- logo PNGs ----------
p = os.path.join(res, 'drawable', 'arriving_now_logo.png')
im = Image.open(p).convert('RGBA')
im.thumbnail((1000, 1000), Image.LANCZOS)
im.save(p, optimize=True)
print('logo', im.size, os.path.getsize(p))

fgp = os.path.join(res, 'drawable', 'ic_launcher_foreground.png')
fg = Image.open(fgp).convert('RGBA')
fg.thumbnail((512, 512), Image.LANCZOS)
fg.save(fgp, optimize=True)
print('foreground', fg.size, os.path.getsize(fgp))

sp = os.path.join(res, 'drawable', 'loading_sprite.png')
s = Image.open(sp).convert('RGBA')
s.save(sp, optimize=True)
print('sprite', s.size, os.path.getsize(sp))

for unused in ['logo_mark.png', 'logo_wordmark.png']:
    up = os.path.join(res, 'drawable', unused)
    if os.path.exists(up):
        os.remove(up)
        print('removed', unused)

# ---------- welcome GIF ----------
src = os.path.join(them, 'arriving_now_logo_animation.gif')
dst = os.path.join(res, 'raw', 'arriving_now_logo_animation.gif')
gif = Image.open(src)
n = gif.n_frames
print('gif frames', n, 'orig size', os.path.getsize(src))

# union bbox across frames
x0, y0, x1, y1 = 10**9, 10**9, 0, 0
for i in range(n):
    gif.seek(i)
    bb = gif.convert('RGB').getbbox()
    if bb:
        x0 = min(x0, bb[0]); y0 = min(y0, bb[1]); x1 = max(x1, bb[2]); y1 = max(y1, bb[3])
# pad a couple of pixels
bbox = (max(0, x0 - 4), max(0, y0 - 4), min(gif.width, x1 + 4), min(gif.height, y1 + 4))
print('bbox', bbox)

# palette from a representative frame
gif.seek(min(n - 1, int(n * 0.75)))
pal_src = gif.convert('RGB').crop(bbox)
palette = pal_src.quantize(colors=128, method=Image.MEDIANCUT)

frames = []
for i in range(n):
    gif.seek(i)
    fr = gif.convert('RGB').crop(bbox)
    frames.append(fr.quantize(palette=palette, dither=Image.FLOYDSTEINBERG))

frames[0].save(
    dst,
    save_all=True,
    append_images=frames[1:],
    duration=50,
    loop=0,
    optimize=True,
    disposal=2,
)
print('new gif size', os.path.getsize(dst), 'dims', frames[0].size)

# preview a mid frame
mid = frames[len(frames) // 2].convert('RGB')
mid.save(r'E:\arriving_now\prototype\gif_optimized_preview.png')
