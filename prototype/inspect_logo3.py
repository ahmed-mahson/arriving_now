from PIL import Image

im = Image.open(r'E:\arriving_now\them new\arriving_now_logo_cobalt_velvet.png').convert('RGBA')
w, h = im.size
px = im.load()
step = 8
for y in range(0, h, h // 20):
    n = 0
    colors = []
    for x in range(0, w, step):
        r, g, b, a = px[x, y]
        if not (r > 240 and g > 240 and b > 240):
            n += 1
            if len(colors) < 3:
                colors.append((r, g, b))
    print(f'{y:4d} {n:4d} {colors}')
