from PIL import Image, ImageDraw

SRC = r'E:\arriving_now\them new\arriving_now_logo_cobalt_velvet.png'
im = Image.open(SRC).convert('RGBA')
im.thumbnail((500, 500), Image.LANCZOS)
im.save(r'E:\arriving_now\prototype\logo_original_preview.png')
rgb = im.convert('RGB')
ImageDraw.floodfill(rgb, (0, 0), (255, 0, 255), thresh=30)
rgb.save(r'E:\arriving_now\prototype\logo_flood_preview.png')
print('saved', im.size)
