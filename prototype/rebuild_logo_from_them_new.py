from PIL import Image, ImageDraw
import numpy as np, os

SRC = r'E:\arriving_now\them new\no-bg-logo.png'
ICO = r'E:\arriving_now\them new\logo.ico'
OUT_RES = r'E:\arriving_now\android\app\src\main\res\drawable'
OUT_BRAND = r'E:\arriving_now\brand'
os.makedirs(OUT_BRAND, exist_ok=True)

im = Image.open(SRC).convert('RGBA')
im.thumbnail((1600, 1600), Image.LANCZOS)
w, h = im.size
arr = np.array(im)
alpha = arr[:, :, 3]

rows = (alpha > 18).sum(axis=1)
lo, hi = int(h * 0.52), int(h * 0.86)
candidates = [(int(rows[y]), y) for y in range(lo, hi) if rows[y] > 0]
candidates.sort()
split_y = candidates[0][1]
print('split_y', split_y, f'{split_y / h:.1%}', 'density', candidates[0][0])

def trim(img):
    bb = img.getbbox()
    return img.crop(bb) if bb else img

full = trim(im)
mark = trim(im.crop((0, 0, w, split_y)))
words = trim(im.crop((0, split_y, w, h)))

full.save(os.path.join(OUT_BRAND, 'arriving_now_logo.png'))
mark.save(os.path.join(OUT_BRAND, 'arriving_now_mark.png'))
words.save(os.path.join(OUT_BRAND, 'arriving_now_wordmark.png'))

full.save(os.path.join(OUT_RES, 'arriving_now_logo.png'))
mark.save(os.path.join(OUT_RES, 'logo_mark.png'))
words.save(os.path.join(OUT_RES, 'logo_wordmark.png'))
print('full', full.size, 'mark', mark.size, 'words', words.size)

# provided app icon
ico = Image.open(ICO).convert('RGBA')
print('ico', ico.size)

def make_icon(size, round_mode=False, source=None):
    icon = Image.new('RGBA', (size, size), (255, 255, 255, 255))
    m = (source or mark).copy()
    pad = int(size * 0.15)
    m.thumbnail((size - pad * 2, size - pad * 2), Image.LANCZOS)
    pos = ((size - m.size[0]) // 2, (size - m.size[1]) // 2)
    icon.alpha_composite(m, pos)
    if round_mode:
        mask = Image.new('L', (size, size), 0)
        ImageDraw.Draw(mask).ellipse((0, 0, size - 1, size - 1), fill=255)
        out = Image.new('RGBA', (size, size), (0, 0, 0, 0))
        out.paste(icon, (0, 0), mask)
        return out
    return icon

sizes = {'mipmap-mdpi': 48, 'mipmap-hdpi': 72, 'mipmap-xhdpi': 96, 'mipmap-xxhdpi': 144, 'mipmap-xxxhdpi': 192}
for folder, sz in sizes.items():
    d = os.path.join(r'E:\arriving_now\android\app\src\main\res', folder)
    os.makedirs(d, exist_ok=True)
    make_icon(sz, source=ico).convert('RGB').save(os.path.join(d, 'ic_launcher.png'))
    make_icon(sz, round_mode=True, source=ico).save(os.path.join(d, 'ic_launcher_round.png'))

fg = Image.new('RGBA', (1024, 1024), (0, 0, 0, 0))
m = mark.copy()
m.thumbnail((620, 620), Image.LANCZOS)
fg.alpha_composite(m, ((1024 - m.size[0]) // 2, (1024 - m.size[1]) // 2))
fg.save(os.path.join(OUT_RES, 'ic_launcher_foreground.png'))
print('done')
