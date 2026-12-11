import subprocess, os
import imageio_ffmpeg
from PIL import Image
import numpy as np

ff = imageio_ffmpeg.get_ffmpeg_exe()
outdir = r'E:\arriving_now\prototype\new_assets'
os.makedirs(outdir, exist_ok=True)

# welcome video corners / dominant colors
welcome = r'E:\arriving_now\them new\arriving_now_full_motion_preview.mp4'
out = os.path.join(outdir, 'welcome_probe.png')
subprocess.run([ff, '-hide_banner', '-y', '-ss', '4', '-i', welcome, '-frames:v', '1', out], capture_output=True)
im = Image.open(out).convert('RGB')
a = np.array(im)
h, w, _ = a.shape
print('welcome size', im.size)
for x, y in [(1, 1), (w - 2, 1), (1, h - 2), (w - 2, h - 2), (w // 2, 1)]:
    print('  corner', (x, y), a[y, x])
colors, counts = np.unique(a.reshape(-1, 3), axis=0, return_counts=True)
for i in np.argsort(-counts)[:5]:
    print('  color', colors[i], f'{counts[i] / counts.sum():.1%}')

# loading contact sheet: first 2s every 0.25s
loading = r'E:\arriving_now\them new\arriving_now_loading_transparent.webm'
times = [0, 0.25, 0.5, 0.75, 1.0, 1.25, 1.5, 1.75]
frames = []
for t in times:
    p = os.path.join(outdir, f'load_{t}.png')
    subprocess.run([ff, '-hide_banner', '-y', '-c:v', 'libvpx-vp9', '-ss', str(t), '-i', loading,
                    '-frames:v', '1', '-vf', 'format=rgba', p], capture_output=True)
    fr = Image.open(p).convert('RGBA').resize((192, 336), Image.LANCZOS)
    bg = Image.new('RGBA', fr.size, (13, 43, 136, 255))
    bg.alpha_composite(fr)
    frames.append(bg.convert('RGB'))
sheet = Image.new('RGB', (192 * len(frames), 336), (13, 43, 136))
for i, fr in enumerate(frames):
    sheet.paste(fr, (192 * i, 0))
sheet.save(os.path.join(outdir, 'loading_sheet.png'))
print('sheet saved', sheet.size)
