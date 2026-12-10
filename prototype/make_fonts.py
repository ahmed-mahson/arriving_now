import os
import urllib.request
from fontTools.ttLib import TTFont
from fontTools.varLib.instancer import instantiateVariableFont

URL = 'https://raw.githubusercontent.com/google/fonts/main/ofl/cairo/Cairo%5Bslnt%2Cwght%5D.ttf'
OUT = r'E:\arriving_now\android\app\src\main\res\font'
os.makedirs(OUT, exist_ok=True)
tmp = os.path.join(OUT, '_cairo_variable.ttf')
urllib.request.urlretrieve(URL, tmp)

for weight, name in [(600, 'cairo_600.ttf'), (700, 'cairo_700.ttf'), (800, 'cairo_800.ttf')]:
    font = TTFont(tmp)
    inst = instantiateVariableFont(font, {'wght': weight, 'slnt': 0}, inplace=False)
    inst.flavor = None
    path = os.path.join(OUT, name)
    inst.save(path)
    print(name, os.path.getsize(path))
os.remove(tmp)
