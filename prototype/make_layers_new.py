from PIL import Image, ImageFilter, ImageDraw
import numpy as np, os

MARK = r'E:\arriving_now\prototype\logo_mark_new.png'
OUT_RES = r'E:\arriving_now\android\app\src\main\res\drawable'
im = Image.open(MARK).convert('RGBA')
w, h = im.size
arr = np.array(im)
r = arr[:,:,0].astype(np.int16)
g = arr[:,:,1].astype(np.int16)
b = arr[:,:,2].astype(np.int16)
a = arr[:,:,3]

pin = np.zeros_like(arr)
scooter = np.zeros_like(arr)
speed = np.zeros_like(arr)

# classify pixels
# aqua/cyan: blue channel high relative, and greenish-blue
is_aqua = (a > 10) & (b > g * 0.9) & (g > r * 0.7) & (b > 120) & (r < 180)
# scooter is mostly dark navy/blue on right-lower side; pin is the big location marker on left/center
# use position + color: aqua -> speed layer; right side below mid -> scooter; rest -> pin
ys, xs = np.where(a > 10)
if len(xs) == 0:
    raise SystemExit('no pixels')
x0,x1,y0,y1 = xs.min(), xs.max(), ys.min(), ys.max()
bw,bh = x1-x0+1, y1-y0+1

for yy in range(y0, y1+1):
    for xx in range(x0, x1+1):
        aa = a[yy,xx]
        if aa <= 10:
            continue
        nx = (xx-x0)/bw
        ny = (yy-y0)/bh
        rr,gg,bb = int(r[yy,xx]), int(g[yy,xx]), int(b[yy,xx])
        # aqua speed lines / accent
        if bb > 150 and gg > 110 and rr < 160 and (bb - rr) > 30:
            speed[yy,xx] = arr[yy,xx]
        # scooter region: right side, lower portion
        elif nx > 0.45 and ny > 0.35:
            scooter[yy,xx] = arr[yy,xx]
        else:
            pin[yy,xx] = arr[yy,xx]

# any aqua pixels that ended up in pin/scooter but look like speed lines near left-bottom: keep as is

def save_layer(arr_img, name):
    img = Image.fromarray(arr_img, 'RGBA')
    bbx = img.getbbox()
    if not bbx:
        print('empty', name)
        return None
    cropped = img.crop(bbx)
    cropped.save(os.path.join(OUT_RES, name+'.png'))
    print(name, cropped.size)
    return cropped

pin_img = save_layer(pin, 'logo_pin')
scooter_img = save_layer(scooter, 'logo_scooter')
speed_img = save_layer(speed, 'logo_speed')

# also make a glowing version of the full mark for general use (white outline/glow)
def add_glow(img, glow_color=(255,255,255,180), blur=18, outline=3):
    base = img.convert('RGBA')
    alpha = base.split()[3]
    # outline
    outline_mask = alpha.copy()
    # grow by drawing shifted copies
    w2,h2 = base.size
    canvas = Image.new('RGBA',(w2+blur*4, h2+blur*4),(0,0,0,0))
    ox,oy = blur*2, blur*2
    # white outline
    for dx in range(-outline, outline+1):
        for dy in range(-outline, outline+1):
            if dx*dx+dy*dy <= outline*outline:
                canvas.paste((255,255,255,220), (ox+dx, oy+dy), alpha)
    # soft glow
    glow = Image.new('RGBA', canvas.size, (0,0,0,0))
    glow.paste((255,255,255,160), (ox,oy), alpha)
    glow = glow.filter(ImageFilter.GaussianBlur(blur))
    # compose
    result = Image.new('RGBA', canvas.size, (0,0,0,0))
    result.alpha_composite(glow)
    result.alpha_composite(canvas)
    result.alpha_composite(base, (ox,oy))
    return result

# glowing full mark
glow_mark = add_glow(Image.open(MARK).convert('RGBA'), blur=14, outline=2)
glow_mark.save(os.path.join(OUT_RES,'logo_mark_glow.png'))
# glowing full logo (mark+words) - use full
full = Image.open(r'E:\arriving_now\prototype\logo_full_new.png').convert('RGBA')
glow_full = add_glow(full, blur=12, outline=2)
# save as arriving_now_logo_glow for optional use; but main logo should be clean transparent
# actually user wants "white outline subtle and soft white lighting on all elements so they stand out"
# so apply subtle glow to the main logo used in app
glow_full.save(os.path.join(OUT_RES,'arriving_now_logo.png'))

# also save plain transparent full as backup
full.save(os.path.join(OUT_RES,'arriving_now_logo_plain.png'))

# make white-bg app icon (1024x1024)
icon_size = 1024
icon = Image.new('RGBA',(icon_size,icon_size),(255,255,255,255))
# fit mark centered
mark_src = Image.open(MARK).convert('RGBA')
# add subtle glow on white? no need, white bg
m = mark_src.copy()
m.thumbnail((760,760), Image.LANCZOS)
pos = ((icon_size-m.size[0])//2, (icon_size-m.size[1])//2 - 10)
icon.alpha_composite(m, pos)
icon.convert('RGB').save(r'E:\arriving_now\prototype\ic_launcher_white.png')
# also save as foreground for adaptive icon (transparent mark on transparent, with padding)
fg = Image.new('RGBA',(1024,1024),(0,0,0,0))
m2 = mark_src.copy()
m2.thumbnail((620,620), Image.LANCZOS)
pos2 = ((1024-m2.size[0])//2,(1024-m2.size[1])//2)
fg.alpha_composite(m2,pos2)
fg.save(r'E:\arriving_now\prototype\ic_launcher_foreground_new.png')
print('done')
