import subprocess, os
import imageio_ffmpeg
from PIL import Image

ff = imageio_ffmpeg.get_ffmpeg_exe()
tmp = r'E:\arriving_now\prototype\welcome_tmp'
os.makedirs(tmp, exist_ok=True)

# خلفية التطبيق الفاتحة (Aqua Glass): من #F4F8FB إلى #E0F2FE
W, H = 768, 1344
img = Image.new('RGB', (W, H))
px = img.load()
top = (0xF4, 0xF8, 0xFB)
bottom = (0xE0, 0xF2, 0xFE)
for y in range(H):
    t = y / max(1, H - 1)
    color = tuple(int(top[i] + (bottom[i] - top[i]) * t) for i in range(3))
    for x in range(W):
        px[x, y] = color
velvet = os.path.join(tmp, 'velvet_bg.png')
img.save(velvet)

loading = r'E:\arriving_now\them new\arriving_now_loading_transparent.webm'
drive = r'E:\arriving_now\them new\arriving_now_logo_drive_animation.mp4'
horn = r'E:\arriving_now\car-horn.mp3'
horn_stereo = os.path.join(tmp, 'horn_stereo.wav')
subprocess.run([ff, '-hide_banner', '-y', '-i', horn, '-ac', '2', horn_stereo], capture_output=True)

out = r'E:\arriving_now\android\app\src\main\res\raw\arriving_now_welcome.mp4'
cmd = [
    ff, '-hide_banner', '-y',
    '-c:v', 'libvpx-vp9', '-i', loading,
    '-loop', '1', '-i', velvet,
    '-i', drive,
    '-i', horn_stereo,
    '-filter_complex',
    '[0:v]trim=0:5.18,setpts=PTS-STARTPTS,format=rgba[fg];'
    '[1:v][fg]overlay=shortest=1:format=auto,format=yuv420p[v];'
    '[2:a]atrim=0:5.18,asetpts=PTS-STARTPTS[drive];'
    '[3:a]adelay=1700|1700[horn];'
    '[drive][horn]amix=inputs=2:duration=first:dropout_transition=0[a]',
    '-map', '[v]', '-map', '[a]',
    '-c:v', 'libx264', '-preset', 'medium', '-crf', '20', '-r', '20',
    '-c:a', 'aac', '-b:a', '160k', '-shortest', '-movflags', '+faststart',
    out,
]
r = subprocess.run(cmd, capture_output=True, text=True)
print('rc', r.returncode)
print(r.stderr[-600:])
print('size', os.path.getsize(out))
