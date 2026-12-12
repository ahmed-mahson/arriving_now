import numpy as np, wave, os

sr = 44100

def horn_blast(dur=0.85):
    t = np.linspace(0, dur, int(sr * dur), endpoint=False)
    # مظروف سريع الهجوم مع استمرار ثم إغلاق
    attack = np.minimum(1.0, t / 0.012)
    release = np.minimum(1.0, (dur - t) / 0.09)
    env = attack * release
    # نغمتان قريبتان من صوت بوق سيارة + توافقيات
    freqs = [410.0, 523.0]
    wave_sum = np.zeros_like(t)
    for f in freqs:
        vibrato = 1.0 + 0.006 * np.sin(2 * np.pi * 4.5 * t)
        phase = 2 * np.pi * f * vibrato * t
        wave_sum += (
            0.55 * np.sin(phase)
            + 0.28 * np.sin(2 * phase)
            + 0.14 * np.sin(3 * phase)
            + 0.08 * np.sin(4 * phase)
        )
    # تنعيم بسيط (مرشح تمرير منخفض) لمحاكاة بوق كهربائي
    kernel = np.ones(9) / 9
    wave_sum = np.convolve(wave_sum, kernel, mode='same')
    return env * wave_sum

sig = horn_blast(0.85)
sig = sig / np.max(np.abs(sig)) * 0.92
pcm = (sig * 32767).astype(np.int16)

out = r'E:\arriving_now\android\app\src\main\res\raw\notification_horn.wav'
os.makedirs(os.path.dirname(out), exist_ok=True)
with wave.open(out, 'wb') as f:
    f.setnchannels(1)
    f.setsampwidth(2)
    f.setframerate(sr)
    f.writeframes(pcm.tobytes())
print('saved', out, round(len(pcm) / sr, 2), 'sec')
