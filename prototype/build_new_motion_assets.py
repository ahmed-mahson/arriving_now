import subprocess, os, shutil
import imageio_ffmpeg
from PIL import Image
import numpy as np

ff = imageio_ffmpeg.get_ffmpeg_exe()
them = r'E:\arriving_now\them new'
res_raw = r'E:\arriving_now\android\app\src\main\res\raw'
res_drawable = r'E:\arriving_now\android\app\src\main\res\drawable'
tmp = r'E:\arriving_now\prototype\motion_tmp'
os.makedirs(res_raw, exist_ok=True)
os.makedirs(res_drawable, exist_ok=True)
os.makedirs(tmp, exist_ok=True)

# ---------------------------------------------------------------- velvet background
W, H = 768, 1344
velvet = Image.new('RGB', (W, H))
px = velvet.load()
# linear gradient from top-left (#386BFF at 85%) -> #0D2B88 -> #071852 (bottom-right)
stops = [
    (0.0, (0x61, 0x8A, 0xFF)),   # 386BFF over velvet-ish
    (0.5, (0x0D, 0x2B, 0x88)),
    (1.0, (0x07, 0x18, 0x52)),
]
def lerp(a, b, t):
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))
for y in range(H):
    for x in range(W):
        t = (x / W + y / H) / 2
        if t <= 0.5:
            c = lerp(stops[0][1], stops[1][1], t / 0.5)
        else:
            c = lerp(stops[1][1], stops[2][1], (t - 0.5) / 0.5)
        px[x, y] = c
velvet_path = os.path.join(tmp, 'velvet_bg.png')
velvet.save(velvet_path)

# ---------------------------------------------------------------- welcome video (transparent motion over velvet)
loading = os.path.join(them, 'arriving_now_loading_transparent.webm')
welcome_out = os.path.join(res_raw, 'arriving_now_welcome.mp4')
cmd = [
    ff, '-hide_banner', '-y',
    '-c:v', 'libvpx-vp9', '-i', loading,
    '-loop', '1', '-i', velvet_path,
    '-filter_complex',
    '[0:v]format=rgba[fg];[1:v][fg]overlay=shortest=1:format=auto,format=yuv420p',
    '-c:v', 'libx264', '-preset', 'medium', '-crf', '22', '-r', '20',
    '-t', '10.2', '-an', '-movflags', '+faststart',
    welcome_out,
]
r = subprocess.run(cmd, capture_output=True, text=True)
print('welcome rc', r.returncode)
print(r.stderr[-1500:])

# ---------------------------------------------------------------- loading sprite (40 frames from the same webm)
frames_dir = os.path.join(tmp, 'load_frames')
if os.path.isdir(frames_dir):
    shutil.rmtree(frames_dir)
os.makedirs(frames_dir)
subprocess.run([
    ff, '-hide_banner', '-y', '-c:v', 'libvpx-vp9', '-i', loading,
    '-vf', 'fps=4,format=rgba', '-start_number', '0',
    os.path.join(frames_dir, 'f_%03d.png'),
], capture_output=True)

files = sorted(os.listdir(frames_dir))[:40]
imgs = [Image.open(os.path.join(frames_dir, f)).convert('RGBA') for f in files]
print('frames', len(imgs))

# common bbox
unions = [im.getbbox() for im in imgs if im.getbbox()]
x0 = min(b[0] for b in unions); y0 = min(b[1] for b in unions)
x1 = max(b[2] for b in unions); y1 = max(b[3] for b in unions)
bw, bh = x1 - x0, y1 - y0
print('bbox', x0, y0, x1, y1, bw, bh)

CELL = 160
COLS = 8
ROWS = (len(imgs) + COLS - 1) // COLS
sheet = Image.new('RGBA', (CELL * COLS, CELL * ROWS), (0, 0, 0, 0))
for i, im in enumerate(imgs):
    crop = im.crop((x0, y0, x1, y1))
    scale = min((CELL - 12) / bw, (CELL - 12) / bh)
    nw, nh = max(1, int(bw * scale)), max(1, int(bh * scale))
    crop = crop.resize((nw, nh), Image.LANCZOS)
    cx = (i % COLS) * CELL + (CELL - nw) // 2
    cy = (i // COLS) * CELL + (CELL - nh) // 2
    sheet.alpha_composite(crop, (cx, cy))
sheet.save(os.path.join(res_drawable, 'loading_sprite.png'))
print('sprite', sheet.size, 'frames', len(imgs))

# metadata for the Kotlin side
with open(os.path.join(tmp, 'sprite_meta.txt'), 'w') as f:
    f.write(f'frames={len(imgs)} cols={COLS} rows={ROWS} cell={CELL}\n')
