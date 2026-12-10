from PIL import Image, ImageFilter

SRC = r'E:\arriving_now\prototype\ic_launcher_foreground.png'
OUT = r'E:\arriving_now\android\app\src\main\res\drawable'

im = Image.open(SRC).convert('RGBA')
w, h = im.size
px = im.load()

# bbox of visible content
xs, ys = [], []
for y in range(h):
    for x in range(w):
        if px[x, y][3] > 10:
            xs.append(x); ys.append(y)
x0, x1, y0, y1 = min(xs), max(xs), min(ys), max(ys)
bw, bh = x1 - x0, y1 - y0
print('bbox', x0, y0, x1, y1, 'size', bw, bh)

pin = Image.new('RGBA', (w, h), (0, 0, 0, 0))
scooter = Image.new('RGBA', (w, h), (0, 0, 0, 0))
speed = Image.new('RGBA', (w, h), (0, 0, 0, 0))
pp, sp, cp = pin.load(), scooter.load(), speed.load()

for y in range(y0, y1 + 1):
    for x in range(x0, x1 + 1):
        r, g, b, a = px[x, y]
        if a <= 10:
            continue
        nx, ny = (x - x0) / bw, (y - y0) / bh
        if b > 170 and g > 120 and r < 150:      # aqua speed lines / dot
            cp[x, y] = (r, g, b, a)
        elif nx > 0.52 and ny > 0.38:            # right-lower region = scooter
            sp[x, y] = (r, g, b, a)
        else:
            pp[x, y] = (r, g, b, a)

# crop each layer to its own bbox for tight animation placement
def save_cropped(layer, name):
    bb = layer.getbbox()
    cropped = layer.crop(bb)
    cropped.save(f'{OUT}\\{name}.png')
    print(name, cropped.size, bb)

save_cropped(pin, 'logo_pin')
save_cropped(scooter, 'logo_scooter')
save_cropped(speed, 'logo_speed')

# combined symbol for general use
combined = Image.new('RGBA', (w, h), (0, 0, 0, 0))
combined.alpha_composite(pin)
combined.alpha_composite(scooter)
combined.alpha_composite(speed)
save_cropped(combined, 'logo_symbol')

# preview on velvet
velvet = Image.new('RGBA', (w, h), (13, 43, 136, 255))
velvet.alpha_composite(combined)
velvet.convert('RGB').resize((600, 600), Image.LANCZOS).save(r'E:\arriving_now\prototype\logo_on_velvet.png')
