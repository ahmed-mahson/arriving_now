from PIL import Image, ImageDraw
import numpy as np
import os
import sys

SRC = r'E:\arriving_now\them new\arriving_now_logo_cobalt_velvet.png'
OUT = r'E:\arriving_now\android\app\src\main\res\drawable'
THRESH = int(sys.argv[1]) if len(sys.argv) > 1 else 70

im = Image.open(SRC).convert('RGBA')
im.thumbnail((1400, 1400), Image.LANCZOS)
w, h = im.size

# إزالة خلفية الهالة الفاتحة المتصلة بالحواف فقط (حتى تبقى التفاصيل البيضاء داخل الشعار)
rgb = im.convert('RGB')
ImageDraw.floodfill(rgb, (0, 0), (255, 0, 255), thresh=THRESH)
arr = np.array(rgb)
bg_mask = (arr[:, :, 0] == 255) & (arr[:, :, 1] == 0) & (arr[:, :, 2] == 255)

rgba = np.array(im).copy()
rgba[:, :, 3] = np.where(bg_mask, 0, rgba[:, :, 3])
transparent = Image.fromarray(rgba)
transparent.save(r'E:\arriving_now\prototype\logo_transparent_test.png')

alpha = rgba[:, :, 3] > 18
rows = alpha.sum(axis=1)
bands = []
start = None
for y, count in enumerate(rows):
    if count > 0 and start is None:
        start = y
    if count == 0 and start is not None:
        bands.append((start, y))
        start = None
if start is not None:
    bands.append((start, h))
print('thresh', THRESH, 'bands', bands)

gaps = []
for i in range(len(bands) - 1):
    gaps.append((bands[i + 1][0] - bands[i][1], bands[i][1], bands[i + 1][0]))
gaps.sort(reverse=True)
print('biggest gaps', gaps[:3])

if gaps:
    _, split_start, split_end = gaps[0]
    split_y = (split_start + split_end) // 2
    mark = transparent.crop((0, 0, w, split_y))
    words = transparent.crop((0, split_y, w, h))

    def trim(img):
        bb = img.getbbox()
        return img.crop(bb) if bb else img

    mark = trim(mark)
    words = trim(words)
    full = trim(transparent)
    os.makedirs(OUT, exist_ok=True)
    mark.save(os.path.join(OUT, 'logo_mark.png'))
    words.save(os.path.join(OUT, 'logo_wordmark.png'))
    full.save(os.path.join(OUT, 'arriving_now_logo.png'))
    print('mark', mark.size, 'words', words.size, 'full', full.size)
