from PIL import Image, ImageDraw
import numpy as np, os

SRC = r'E:\logo.png'
OUT = r'E:\arriving_now\prototype'
im = Image.open(SRC).convert('RGBA')
im.thumbnail((1400, 1400), Image.LANCZOS)
w, h = im.size
rgb = im.convert('RGB')
for pt in [(0, 0), (w - 1, 0), (0, h - 1), (w - 1, h - 1), (w // 2, 0), (0, h // 2), (w // 2, h - 1)]:
    try:
        ImageDraw.floodfill(rgb, pt, (255, 0, 255), thresh=60)
    except Exception:
        pass
arr = np.array(rgb)
bg = (arr[:, :, 0] == 255) & (arr[:, :, 1] == 0) & (arr[:, :, 2] == 255)
rgba = np.array(im).copy()
rgba[:, :, 3] = np.where(bg, 0, rgba[:, :, 3])
out = Image.fromarray(rgba)
out.save(os.path.join(OUT, 'logo_new_transparent.png'))
velvet = Image.new('RGBA', (w, h), (13, 43, 136, 255))
velvet.alpha_composite(out)
velvet.convert('RGB').resize((700, 700), Image.LANCZOS).save(os.path.join(OUT, 'logo_new_preview.png'))
white = Image.new('RGBA', (w, h), (255, 255, 255, 255))
white.alpha_composite(out)
white.convert('RGB').resize((700, 700), Image.LANCZOS).save(os.path.join(OUT, 'logo_new_preview_white.png'))
print('size', w, h, 'bg_px', int(bg.sum()), 'total', w*h)
