import subprocess, os
import imageio_ffmpeg
from PIL import Image
import numpy as np

ff = imageio_ffmpeg.get_ffmpeg_exe()
outdir = r'E:\arriving_now\prototype\new_assets'
os.makedirs(outdir, exist_ok=True)

welcome = r'E:\arriving_now\them new\arriving_now_full_motion_preview.mp4'
for t in ['1', '4', '8']:
    out = os.path.join(outdir, f'welcome_{t}.png')
    subprocess.run([ff, '-hide_banner', '-y', '-ss', t, '-i', welcome, '-frames:v', '1', out], capture_output=True)
    im = Image.open(out)
    print('welcome', t, im.size, im.mode)

loading = r'E:\arriving_now\them new\arriving_now_loading_transparent.webm'
for t in ['0.5', '2.5', '5', '8']:
    out = os.path.join(outdir, f'loading_{t}.png')
    subprocess.run([ff, '-hide_banner', '-y', '-c:v', 'libvpx-vp9', '-ss', t, '-i', loading,
                    '-frames:v', '1', '-vf', 'format=rgba', out], capture_output=True)
    im = Image.open(out).convert('RGBA')
    a = np.array(im)[:, :, 3]
    print('loading', t, im.size, 'transparent %', round(float((a < 10).mean()) * 100, 1))
    bg = Image.new('RGBA', im.size, (13, 43, 136, 255))
    bg.alpha_composite(im)
    bg.convert('RGB').resize((384, 672), Image.LANCZOS).save(os.path.join(outdir, f'loading_{t}_preview.png'))

# logo preview
logo = Image.open(r'E:\arriving_now\them new\no-bg-logo.png').convert('RGBA')
logo.thumbnail((600, 600), Image.LANCZOS)
bg = Image.new('RGBA', logo.size, (13, 43, 136, 255))
bg.alpha_composite(logo)
bg.convert('RGB').save(os.path.join(outdir, 'logo_preview_velvet.png'))
