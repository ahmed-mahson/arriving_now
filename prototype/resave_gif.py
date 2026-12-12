from PIL import Image
import os

src = r'E:\arriving_now\them new\arriving_now_logo_animation.gif'
dst = r'E:\arriving_now\prototype\gif_resaved.gif'
gif = Image.open(src)
frames = []
for i in range(gif.n_frames):
    gif.seek(i)
    frames.append(gif.copy().convert('P'))
print('frames', len(frames), 'orig', os.path.getsize(src))
frames[0].save(dst, save_all=True, append_images=frames[1:], duration=50, loop=0, optimize=True)
print('resaved', os.path.getsize(dst))
