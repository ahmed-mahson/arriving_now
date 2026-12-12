import subprocess, os
import imageio_ffmpeg
from PIL import Image
import numpy as np

ff = imageio_ffmpeg.get_ffmpeg_exe()
src = r'E:\arriving_now\them new\arriving_now_logo_drive_animation.mp4'
outdir = r'E:\arriving_now\prototype\drive_frames'
os.makedirs(outdir, exist_ok=True)
for t in ['0.5', '1.5', '2.5', '4.5']:
    out = os.path.join(outdir, f'drive_{t}.png')
    subprocess.run([ff, '-hide_banner', '-y', '-ss', t, '-i', src, '-frames:v', '1', out], capture_output=True)
    im = Image.open(out).convert('RGB')
    a = np.array(im)
    h, w, _ = a.shape
    print(t, im.size, 'corners', a[1, 1], a[1, w - 2], a[h - 2, 1], a[h - 2, w - 2], 'center', a[h // 2, w // 2])
