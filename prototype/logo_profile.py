from PIL import Image, ImageDraw
import numpy as np

SRC = r'E:\arriving_now\them new\arriving_now_logo_cobalt_velvet.png'
im = Image.open(SRC).convert('RGBA')
im.thumbnail((700, 700), Image.LANCZOS)
w, h = im.size
rgb = im.convert('RGB')
ImageDraw.floodfill(rgb, (0, 0), (255, 0, 255), thresh=30)
arr = np.array(rgb)
bg = (arr[:, :, 0] == 255) & (arr[:, :, 1] == 0) & (arr[:, :, 2] == 255)
alpha = (np.array(im)[:, :, 3] > 18) & (~bg)
print('w,h', w, h)
bands = [(0, .2), (.2, .5), (.5, .8), (.8, 1)]
print('row%  ' + '  '.join(f'{int(a*100)}-{int(b*100)}%' for a, b in bands))
for y in range(0, h, h // 40):
    row = alpha[y]
    counts = [int(row[int(a*w):int(b*w)].sum()) for a, b in bands]
    print(f'{y/h*100:5.1f} ' + '  '.join(f'{c:8d}' for c in counts))
