from PIL import Image
import numpy as np
import os

TEST = r'E:\arriving_now\prototype\logo_transparent_test.png'
OUT = r'E:\arriving_now\android\app\src\main\res\drawable'
im = Image.open(TEST).convert('RGBA')
w, h = im.size
arr = np.array(im)
alpha = arr[:, :, 3] > 18
rows = alpha.sum(axis=1)
# أدنى كثافة في النطاق بين 50% و80% من الارتفاع
lo, hi = int(h * 0.50), int(h * 0.80)
window = [(int(rows[y]), y) for y in range(lo, hi)]
window.sort()
print('min rows', window[:10])
split_y = window[0][1]
print('split at', split_y, f'{split_y / h:.2%}')

def trim(img):
    bb = img.getbbox()
    return img.crop(bb) if bb else img

mark = trim(im.crop((0, 0, w, split_y)))
words = trim(im.crop((0, split_y, w, h)))
full = trim(im)
os.makedirs(OUT, exist_ok=True)
mark.save(os.path.join(OUT, 'logo_mark.png'))
words.save(os.path.join(OUT, 'logo_wordmark.png'))
full.save(os.path.join(OUT, 'arriving_now_logo.png'))
print('mark', mark.size, 'words', words.size, 'full', full.size)

# معاينة
velvet = Image.new('RGBA', (w, h), (13, 43, 136, 255))
velvet.alpha_composite(im)
velvet.convert('RGB').resize((600, 600), Image.LANCZOS).save(r'E:\arriving_now\prototype\logo_transparent_preview.png')
