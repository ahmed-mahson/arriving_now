from PIL import Image
import numpy as np, os

SRC = r'E:\arriving_now\prototype\logo_new_transparent.png'
OUT_RES = r'E:\arriving_now\android\app\src\main\res\drawable'
im = Image.open(SRC).convert('RGBA')
w, h = im.size
arr = np.array(im)
alpha = arr[:, :, 3] > 18
rows = alpha.sum(axis=1)
# find bands
bands = []
start = None
for y, c in enumerate(rows):
    if c > 0 and start is None:
        start = y
    if c == 0 and start is not None:
        bands.append((start, y))
        start = None
if start is not None:
    bands.append((start, h))
print('bands', bands)
# find biggest gap
gaps = []
for i in range(len(bands) - 1):
    gaps.append((bands[i+1][0]-bands[i][1], bands[i][1], bands[i+1][0]))
gaps.sort(reverse=True)
print('gaps', gaps[:5])

def trim(img):
    bb = img.getbbox()
    return img.crop(bb) if bb else img

if gaps and gaps[0][0] > 10:
    _, s, e = gaps[0]
    split_y = (s+e)//2
else:
    # fallback: min density in lower middle
    lo, hi = int(h*0.45), int(h*0.85)
    window = [(int(rows[y]), y) for y in range(lo, hi) if rows[y] > 0]
    window.sort()
    split_y = window[0][1]
    print('fallback split', split_y)
print('split_y', split_y, split_y/h)

mark = trim(im.crop((0,0,w,split_y)))
words = trim(im.crop((0,split_y,w,h)))
full = trim(im)
os.makedirs(OUT_RES, exist_ok=True)
mark.save(os.path.join(OUT_RES,'logo_mark.png'))
words.save(os.path.join(OUT_RES,'logo_wordmark.png'))
full.save(os.path.join(OUT_RES,'arriving_now_logo.png'))
# also keep copies in prototype
mark.save(r'E:\arriving_now\prototype\logo_mark_new.png')
words.save(r'E:\arriving_now\prototype\logo_wordmark_new.png')
full.save(r'E:\arriving_now\prototype\logo_full_new.png')
print('mark', mark.size, 'words', words.size, 'full', full.size)
