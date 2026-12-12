import subprocess, os
import imageio_ffmpeg
from PIL import Image

ff = imageio_ffmpeg.get_ffmpeg_exe()
tmp = r'E:\arriving_now\prototype\welcome_tmp'
os.makedirs(tmp, exist_ok=True)

# velvet background 768x1344 (same diagonal gradient as the app)
W, H = 768, 1344
img = Image.new('RGB', (W, H))
px = img.load()
stops = [(0.0, (0x61, 0x8A, 0xFF)), (0.5, (0x0D, 0x2B, 0x88)), (1.0, (0x07, 0x18, 0x52))]
def lerp(a, b, t):
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))
for y in range(H):
    for x in range(W):
        t = (x / W + y / H) / 2
        c = lerp(stops[0][1], stops[1][1], t / 0.5) if t <= 0.5 else lerp(stops[1][1], stops[2][1], (t - 0.5) / 0.5)
        px[x, y] = c
velvet = os.path.join(tmp, 'velvet_bg.png')
img.save(velvet)

loading = r'E:\arriving_now\them new\arriving_now_loading_transparent.webm'
drive = r'E:\arriving_now\them new\arriving_now_logo_drive_animation.mp4'
horn = r'E:\arriving_now\prototype\horn_stereo.wav'

# stereo horn
subprocess.run([ff, '-hide_banner', '-y', '-i', r'E:\arriving_now\android\app\src\main\res\raw\motorcycle_horn.wav',
                '-ac', '2', horn], capture_output=True)

out = r'E:\arriving_now\android\app\src\main\res\raw\arriving_now_welcome.mp4'
cmd = [
    ff, '-hide_banner', '-y',
    '-c:v', 'libvpx-vp9', '-i', loading,
    '-loop', '1', '-i', velvet,
    '-i', drive,
    '-i', horn,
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
print(r.stderr[-1200:])
print('size', os.path.getsize(out))
