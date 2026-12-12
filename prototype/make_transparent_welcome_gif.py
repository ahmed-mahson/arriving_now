from PIL import Image, ImageDraw
import numpy as np, os

src = r'E:\arriving_now\them new\arriving_now_logo_animation.gif'
dst = r'E:\arriving_now\android\app\src\main\res\raw\arriving_now_logo_animation.gif'
preview = r'E:\arriving_now\prototype\welcome_gif_preview.png'

gif = Image.open(src)
n = gif.n_frames
CROP = (0, 300, 768, 1050)

# 1) frames with the outer white background removed (keep white logo details)
cleaned = []
for i in range(n):
    gif.seek(i)
    rgba = gif.convert('RGBA')
    rgb = rgba.convert('RGB')
    for pt in [(0, 0), (rgb.width - 1, 0), (0, rgb.height - 1), (rgb.width - 1, rgb.height - 1)]:
        ImageDraw.floodfill(rgb, pt, (255, 0, 255), thresh=20)
    arr = np.array(rgb)
    bg = (arr[:, :, 0] == 255) & (arr[:, :, 1] == 0) & (arr[:, :, 2] == 255)
    a = np.array(rgba)
    a[:, :, 3] = np.where(bg, 0, a[:, :, 3])
    frame = Image.fromarray(a, 'RGBA').crop(CROP)
    cleaned.append(frame)

print('cleaned', len(cleaned), cleaned[0].size)

# 2) one shared palette for all frames + transparent index 255
gif.seek(min(n - 1, int(n * 0.6)))
pal_src = gif.convert('RGB').crop(CROP)
palette_img = pal_src.quantize(colors=63, method=Image.MEDIANCUT)
palette = palette_img.getpalette()

quantized = []
for frame in cleaned:
    alpha = np.array(frame.getchannel('A'))
    p = frame.convert('RGB').quantize(palette=palette_img, dither=Image.FLOYDSTEINBERG)
    p_arr = np.array(p)
    p_arr[alpha < 16] = 63
    q = Image.fromarray(p_arr, 'P')
    q.putpalette(palette[:63 * 3] + [0, 0, 0])
    quantized.append(q)

# 3) save animated GIF with transparency
half = quantized[::2]
half[0].save(
    dst, save_all=True, append_images=half[1:],
    duration=100, loop=0, transparency=63, disposal=2, optimize=True,
)
print('saved', dst, os.path.getsize(dst))

# 4) preview frame 40 over velvet
check = Image.open(dst)
check.seek(40)
fr = check.convert('RGBA')
bg = Image.new('RGBA', fr.size, (13, 43, 136, 255))
bg.alpha_composite(fr)
bg.convert('RGB').save(preview)
print('preview', preview)
