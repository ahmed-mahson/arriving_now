from PIL import Image, ImageDraw
import shutil, os

them = r'E:\arriving_now\them new'
res = r'E:\arriving_now\android\app\src\main\res'

# welcome GIF
raw = os.path.join(res, 'raw')
os.makedirs(raw, exist_ok=True)
gif_src = os.path.join(them, 'arriving_now_logo_animation.gif')
if os.path.exists(gif_src):
    shutil.copyfile(gif_src, os.path.join(raw, 'arriving_now_logo_animation.gif'))
    print('gif copied')
old_video = os.path.join(raw, 'arriving_now_welcome.mp4')
if os.path.exists(old_video):
    os.remove(old_video)
    print('old welcome video removed')

# launcher icons from ico.ico
ico = Image.open(os.path.join(them, 'ico.ico')).convert('RGBA')
print('ico', ico.size)

def make_icon(size, round_mode=False):
    icon = Image.new('RGBA', (size, size), (255, 255, 255, 255))
    m = ico.copy()
    pad = int(size * 0.12)
    m.thumbnail((size - pad * 2, size - pad * 2), Image.LANCZOS)
    icon.alpha_composite(m, ((size - m.size[0]) // 2, (size - m.size[1]) // 2))
    if round_mode:
        mask = Image.new('L', (size, size), 0)
        ImageDraw.Draw(mask).ellipse((0, 0, size - 1, size - 1), fill=255)
        out = Image.new('RGBA', (size, size), (0, 0, 0, 0))
        out.paste(icon, (0, 0), mask)
        return out
    return icon

for folder, sz in {'mipmap-mdpi': 48, 'mipmap-hdpi': 72, 'mipmap-xhdpi': 96, 'mipmap-xxhdpi': 144, 'mipmap-xxxhdpi': 192}.items():
    d = os.path.join(res, folder)
    os.makedirs(d, exist_ok=True)
    make_icon(sz).convert('RGB').save(os.path.join(d, 'ic_launcher.png'))
    make_icon(sz, round_mode=True).save(os.path.join(d, 'ic_launcher_round.png'))

fg = Image.new('RGBA', (1024, 1024), (0, 0, 0, 0))
m = ico.copy()
m = m.resize((620, 620), Image.LANCZOS)
fg.alpha_composite(m, ((1024 - 620) // 2, (1024 - 620) // 2))
fg.save(os.path.join(res, 'drawable', 'ic_launcher_foreground.png'))
print('icons generated')
