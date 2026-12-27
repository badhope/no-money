#!/usr/bin/env python3
"""生成第一课 3D 办事桌使用的可平铺高清材质贴图（固定随机种子，可复现）。
用法：python3 scripts/gen-first-lesson-textures.py
输出：public/textures/first-lesson/{paper,paper-bump,wood,wood-bump,cloth,brass,kraft}.jpg
"""
from pathlib import Path
import math
import random

import numpy as np
from PIL import Image, ImageDraw, ImageFilter

OUT = Path(__file__).resolve().parent.parent / 'public' / 'textures' / 'first-lesson'
OUT.mkdir(parents=True, exist_ok=True)
rng = random.Random(20261227)
nprng = np.random.default_rng(20261227)


def blur_noise(size, blur, rng):
    arr = rng.normal(0, 1, (size, size))
    img = Image.fromarray(((arr - arr.min()) / (arr.max() - arr.min()) * 255).astype('uint8'))
    return np.asarray(img.filter(ImageFilter.GaussianBlur(blur)), dtype=np.float32) / 255.0


def save_rgb(name, arr):
    Image.fromarray(np.clip(arr, 0, 255).astype('uint8'), 'RGB').save(OUT / name, quality=90, subsampling=0)
    print('wrote', name, arr.shape)


def save_gray(name, arr):
    Image.fromarray(np.clip(arr, 0, 255).astype('uint8'), 'L').save(OUT / name, quality=90)
    print('wrote', name, arr.shape)


def periodic_lines(size, count, length_range, width_range, color, alpha_range, base_img):
    """在 1024 画布上画可平铺短纤维（四份偏移实现无缝）。"""
    overlay = Image.new('RGBA', (size, size), (0, 0, 0, 0))
    d = ImageDraw.Draw(overlay)
    for _ in range(count):
        x = rng.random() * size
        y = rng.random() * size
        ang = rng.uniform(0, math.pi)
        length = rng.uniform(*length_range)
        dx, dy = math.cos(ang) * length, math.sin(ang) * length
        alpha = int(rng.uniform(*alpha_range))
        w = int(rng.uniform(*width_range))
        for ox in (-size, 0, size):
            for oy in (-size, 0, size):
                d.line([(x + ox, y + oy), (x + dx + ox, y + dy + oy)], fill=color + (alpha,), width=w)
    overlay = overlay.filter(ImageFilter.GaussianBlur(0.4))
    return Image.alpha_composite(base_img.convert('RGBA'), overlay).convert('RGB')


# ---------- 纸张 ----------
S = 1024
yy, xx = np.mgrid[0:S, 0:S].astype(np.float32)
low = blur_noise(S, 48, nprng)
mid = blur_noise(S, 4, nprng)
fine = nprng.normal(0, 1, (S, S)).astype(np.float32)
base = np.zeros((S, S, 3), dtype=np.float32)
tone = 239 + (low - 0.5) * 16 + (mid - 0.5) * 7 + fine * 2.2
base[..., 0] = tone + 1
base[..., 1] = tone - 7
base[..., 2] = tone - 23
pimg = Image.fromarray(np.clip(base, 0, 255).astype('uint8'), 'RGB')
pimg = periodic_lines(S, 1400, (10, 46), (1, 2), (188, 170, 138), (16, 44), pimg)
pimg = periodic_lines(S, 700, (12, 38), (1, 2), (252, 246, 232), (20, 50), pimg)
# speckles
sp = Image.new('RGBA', (S, S), (0, 0, 0, 0)); sd = ImageDraw.Draw(sp)
for _ in range(420):
    x, y = rng.random() * S, rng.random() * S
    r = rng.uniform(0.5, 1.6)
    sd.ellipse([x - r, y - r, x + r, y + r], fill=(120, 96, 64, rng.randint(16, 42)))
sp = sp.filter(ImageFilter.GaussianBlur(0.3))
pimg = Image.alpha_composite(pimg.convert('RGBA'), sp).convert('RGB')
pimg.save(OUT / 'paper.jpg', quality=90, subsampling=0)
print('wrote paper.jpg')
# bump
bump = 128 + (mid - 0.5) * 110 + fine * 18
save_gray('paper-bump.jpg', bump)

# ---------- 胡桃木桌面 ----------
S2 = 1024
ty, tx = np.mgrid[0:S2, 0:S2].astype(np.float32)
warp = (blur_noise(S2, 90, nprng) - 0.5) * 1.15
warp_fine = (blur_noise(S2, 12, nprng) - 0.5) * 0.32
xxn = tx / S2
yyn = ty / S2
major = 0.5 + 0.5 * np.sin(2 * math.pi * (yyn * 4.0 + warp * 1.25 + 0.10 * np.sin(2 * math.pi * xxn)))
fine = 0.5 + 0.5 * np.sin(2 * math.pi * (yyn * 22.0 + warp * 3.4 + warp_fine))
high = 0.5 + 0.5 * np.sin(2 * math.pi * (yyn * 61.0 + warp * 5.0 + 0.15 * np.sin(2 * math.pi * xxn * 3)))
mottle = blur_noise(S2, 36, nprng)
pores = (nprng.random((S2, S2)) > 0.9972).astype(np.float32)
pores_n = np.asarray(Image.fromarray((pores * 255).astype('uint8')).filter(ImageFilter.GaussianBlur(3.0)), dtype=np.float32) / 255.0
# 几个木节（周期平铺放置）
knot = np.zeros((S2, S2), dtype=np.float32)
for cx, cy, r in [(0.24, 0.36, 0.11), (0.74, 0.68, 0.14), (0.48, 0.92, 0.08)]:
    dx = np.minimum(np.abs(xxn - cx), 1 - np.abs(xxn - cx))
    dy = np.minimum(np.abs(yyn - cy), 1 - np.abs(yyn - cy))
    dist = np.sqrt(dx * dx + (dy * 0.55) ** 2) / r
    rings = 0.5 + 0.5 * np.sin(dist * 14 + (warp - 0.5) * 4)
    knot += np.clip(1 - dist, 0, 1) ** 2 * (0.55 + 0.45 * rings)
v = 0.36 + 0.27 * major + 0.09 * fine + 0.04 * high + 0.26 * (mottle - 0.5) - pores_n * 0.6 + knot * 0.16
v = np.clip(v, 0, 1)
wood = np.zeros((S2, S2, 3), dtype=np.float32)
wood[..., 0] = 58 + v * 96
wood[..., 1] = 38 + v * 66
wood[..., 2] = 24 + v * 44
wood[..., 0] += 7 * (major - 0.5)
wood[..., 1] += 4 * (major - 0.5)
save_rgb('wood.jpg', wood)
save_gray('wood-bump.jpg', 128 + (major - 0.5) * 90 + (fine - 0.5) * 60 + (high - 0.5) * 34 - pores_n * 90 + knot * 50)

# ---------- 墨绿亚麻布 ----------
B = 512
by, bx = np.mgrid[0:B, 0:B].astype(np.float32)
threads = 46
weave = 0.5 + 0.25 * np.sin(2 * math.pi * bx / B * threads) + 0.25 * np.sin(2 * math.pi * by / B * threads)
cross = 0.5 + 0.5 * np.cos(2 * math.pi * (bx + by) / B * threads / 2)
fiber = blur_noise(B, 1.2, nprng)
noise_lo = blur_noise(B, 40, nprng)
v_c = 0.34 + 0.24 * weave + 0.10 * cross + 0.10 * (fiber - 0.5) + 0.22 * (noise_lo - 0.5)
cloth = np.zeros((B, B, 3), dtype=np.float32)
cloth[..., 0] = 20 + v_c * 54
cloth[..., 1] = 40 + v_c * 68
cloth[..., 2] = 35 + v_c * 56
save_rgb('cloth.jpg', cloth)

# ---------- 黄铜拉丝 ----------
bs = 512
by2, bx2 = np.mgrid[0:bs, 0:bs].astype(np.float32)
streak = blur_noise(bs, 0.6, nprng)
streak = np.repeat(streak[:, :1], bs, axis=1) * 0.35 + streak * 0.25
streak = np.asarray(Image.fromarray(((streak - streak.min()) / (streak.max() - streak.min()) * 255).astype('uint8')).filter(ImageFilter.GaussianBlur(0.4)), dtype=np.float32) / 255.0
fx = 0.5 + 0.5 * np.sin(2 * math.pi * bx2 / bs * 3 + 0.4 * np.sin(2 * math.pi * by2 / bs))
brass = np.zeros((bs, bs, 3), dtype=np.float32)
vv = 0.38 + 0.36 * streak + 0.18 * fx + 0.12 * (blur_noise(bs, 20, nprng) - 0.5)
brass[..., 0] = 128 + vv * 112
brass[..., 1] = 92 + vv * 90
brass[..., 2] = 38 + vv * 58
save_rgb('brass.jpg', brass)

# ---------- 牛皮纸档案袋 ----------
ks = 512
ky, kx = np.mgrid[0:ks, 0:ks].astype(np.float32)
kgrain = blur_noise(ks, 2, nprng)
klo = blur_noise(ks, 40, nprng)
kimg_arr = np.zeros((ks, ks, 3), dtype=np.float32)
kv = 0.42 + 0.28 * (kgrain - 0.5) + 0.24 * (klo - 0.5) + nprng.normal(0, 1, (ks, ks)) * 0.03
kimg_arr[..., 0] = 152 + kv * 58
kimg_arr[..., 1] = 110 + kv * 46
kimg_arr[..., 2] = 68 + kv * 34
kimg = Image.fromarray(np.clip(kimg_arr, 0, 255).astype('uint8'), 'RGB')
kimg = periodic_lines(ks, 500, (8, 30), (1, 2), (96, 62, 32), (14, 38), kimg)
kimg = periodic_lines(ks, 260, (8, 26), (1, 2), (226, 190, 140), (16, 40), kimg)
kimg.save(OUT / 'kraft.jpg', quality=90, subsampling=0)
print('wrote kraft.jpg')
