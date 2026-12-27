#!/usr/bin/env python3
"""Generate Android launcher icons from public/icons/512x512.png (reproducible)."""
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
SRC = ROOT / 'public' / 'icons' / '512x512.png'
RES = ROOT / 'android' / 'res'
LEGACY = {'mdpi': 48, 'hdpi': 72, 'xhdpi': 96, 'xxhdpi': 144, 'xxxhdpi': 192}
FOREGROUND = {'mdpi': 108, 'hdpi': 162, 'xhdpi': 216, 'xxhdpi': 324, 'xxxhdpi': 432}

icon = Image.open(SRC).convert('RGBA')
for density, size in LEGACY.items():
    out = icon.resize((size, size), Image.LANCZOS)
    out.save(RES / f'mipmap-{density}' / 'ic_launcher.png', optimize=True)

# Adaptive icon foreground: 108dp canvas, emblem occupies ~66dp inside safe zone,
# transparent margin lets the seal-red background show through.
for density, size in FOREGROUND.items():
    canvas = Image.new('RGBA', (size, size), (0, 0, 0, 0))
    inner = int(round(size * 0.64))
    emblem = icon.resize((inner, inner), Image.LANCZOS)
    offset = (size - inner) // 2
    canvas.alpha_composite(emblem, (offset, offset))
    canvas.save(RES / f'mipmap-{density}' / 'ic_launcher_foreground.png', optimize=True)
print('android icons generated')
