import os
from PIL import Image

BASE = r'E:\arriving_now\android\app\src\main\res'
FG = r'E:\arriving_now\prototype\ic_launcher_foreground.png'
LOGO = r'E:\arriving_now\arriving_now_logo.png'

os.makedirs(os.path.join(BASE, 'drawable'), exist_ok=True)
img = Image.open(LOGO).convert('RGBA')
img.save(os.path.join(BASE, 'drawable', 'arriving_now_logo.png'))

fg = Image.open(FG).convert('RGBA')
# legacy launcher icons: blue circle background with the white symbol centered
for folder, size in [('mipmap-mdpi', 48), ('mipmap-hdpi', 72), ('mipmap-xhdpi', 96),
                     ('mipmap-xxhdpi', 144), ('mipmap-xxxhdpi', 192)]:
    d = os.path.join(BASE, folder)
    os.makedirs(d, exist_ok=True)
    canvas = Image.new('RGBA', (512, 512), (13, 43, 136, 255))
    mark = fg.resize((400, 400), Image.LANCZOS)
    canvas.alpha_composite(mark, (56, 56))
    canvas.convert('RGB').resize((size, size), Image.LANCZOS).save(
        os.path.join(d, 'ic_launcher.png'))
    round_canvas = Image.new('RGBA', (512, 512), (13, 43, 136, 255))
    mask = Image.new('L', (512, 512), 0)
    from PIL import ImageDraw
    ImageDraw.Draw(mask).ellipse((0, 0, 511, 511), fill=255)
    bg = Image.new('RGBA', (512, 512), (0, 0, 0, 0))
    bg.paste(round_canvas, (0, 0), mask)
    bg.alpha_composite(mark, (56, 56))
    mask2 = Image.new('L', (512, 512), 0)
    ImageDraw.Draw(mask2).ellipse((0, 0, 511, 511), fill=255)
    out = Image.new('RGBA', (512, 512), (0, 0, 0, 0))
    out.paste(bg, (0, 0), mask2)
    out.convert('RGB').resize((size, size), Image.LANCZOS).save(
        os.path.join(d, 'ic_launcher_round.png'))
    print(folder, size)

os.makedirs(os.path.join(BASE, 'drawable'), exist_ok=True)
fg.resize((432, 432), Image.LANCZOS).save(
    os.path.join(BASE, 'drawable', 'ic_launcher_foreground.png'))
print('assets ready')
