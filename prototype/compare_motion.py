import subprocess
import imageio_ffmpeg
from PIL import Image
import numpy as np

ff = imageio_ffmpeg.get_ffmpeg_exe()
loading = r'E:\arriving_now\them new\arriving_now_loading_transparent.webm'
drive = r'E:\arriving_now\them new\arriving_now_logo_drive_animation.mp4'

for t in ['1.5', '2.5', '4.0']:
    a_path = rf'E:\arriving_now\prototype\cmp_load_{t}.png'
    b_path = rf'E:\arriving_now\prototype\cmp_drive_{t}.png'
    subprocess.run([ff, '-hide_banner', '-y', '-c:v', 'libvpx-vp9', '-ss', t, '-i', loading,
                    '-frames:v', '1', '-vf', 'format=rgba', a_path], capture_output=True)
    subprocess.run([ff, '-hide_banner', '-y', '-ss', t, '-i', drive,
                    '-frames:v', '1', b_path], capture_output=True)
    a = np.array(Image.open(a_path).convert('RGBA')).astype(np.int16)
    b = np.array(Image.open(b_path).convert('RGB')).astype(np.int16)
    mask = a[:, :, 3] > 200
    if mask.sum() == 0:
        print(t, 'no opaque pixels')
        continue
    diff = np.abs(a[:, :, :3][mask] - b[mask]).mean()
    print(t, 'opaque', int(mask.sum()), 'mean rgb diff', round(float(diff), 2))
