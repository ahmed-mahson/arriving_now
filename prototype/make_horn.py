import numpy as np, wave, os

sr = 44100

def horn(freq, dur, amp):
    t = np.linspace(0, dur, int(sr * dur), endpoint=False)
    env = np.minimum(1.0, t / 0.015) * np.minimum(1.0, (dur - t) / 0.06)
    vibrato = 1.0 + 0.008 * np.sin(2 * np.pi * 6 * t)
    w = (
        0.60 * np.sin(2 * np.pi * freq * vibrato * t)
        + 0.25 * np.sin(2 * np.pi * freq * 2 * vibrato * t)
        + 0.15 * np.sin(2 * np.pi * freq * 3 * vibrato * t)
    )
    return amp * env * w

def honk(dur=0.32):
    return horn(420, dur, 0.55) + horn(525, dur, 0.38)

sig = np.concatenate([
    honk(0.32),
    np.zeros(int(sr * 0.10)),
    honk(0.20),
    np.zeros(int(sr * 0.05)),
])
sig = sig / np.max(np.abs(sig)) * 0.9
pcm = (sig * 32767).astype(np.int16)

out = r'E:\arriving_now\android\app\src\main\res\raw\motorcycle_horn.wav'
os.makedirs(os.path.dirname(out), exist_ok=True)
with wave.open(out, 'wb') as f:
    f.setnchannels(1)
    f.setsampwidth(2)
    f.setframerate(sr)
    f.writeframes(pcm.tobytes())
print('saved', out, len(pcm) / sr, 'sec')
