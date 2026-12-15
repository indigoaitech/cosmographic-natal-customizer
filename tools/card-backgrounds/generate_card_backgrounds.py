#!/usr/bin/env python3
"""Generate Cosmographic v3.5 fixed-star card backgrounds.

Raydium/Solana-inspired deep indigo + ice blue + neon accents.
Central hero: distinct icosahedron / stellated polyhedra per star.
Natal-chart rings + prominent zodiac glyph; 12 element atmospheres.
"""

from __future__ import annotations

import argparse
import hashlib
import json
import math
import os
import struct
import urllib.request
from pathlib import Path

from PIL import Image, ImageDraw, ImageFilter

REPO = Path(__file__).resolve().parents[2]
CATALOG = REPO / "apps/android/app/src/main/assets/catalog/learning_content.json"
OUT_DIR = REPO / "apps/android/app/src/main/assets/catalog/card_backgrounds"
PROMPT_PATH = Path(__file__).with_name("PROMPT_TEMPLATE.md")

# Raydium / Cosmographic palette
NAVY = (6, 8, 22)
DEEP_INDIGO = (18, 12, 48)
INDIGO = (49, 46, 129)
INDIGO2 = (88, 72, 210)
VIOLET = (124, 58, 237)
CYAN = (34, 211, 238)
ICE = (125, 211, 252)
NEON = (56, 189, 248)
NEON2 = (167, 139, 250)
GOLD = (251, 191, 36)
STAR_WHITE = (236, 242, 255)
CORAL = (251, 113, 133)
APRICOT = (253, 186, 116)
MINT = (110, 231, 183)
LILAC = (196, 181, 253)
AMBER = (252, 211, 77)
EMERALD = (52, 211, 153)

W, H = 720, 1280
SIGNS = [
    "Aries", "Taurus", "Gemini", "Cancer", "Leo", "Virgo",
    "Libra", "Scorpio", "Sagittarius", "Capricorn", "Aquarius", "Pisces",
]
ELEMENTS = {
    "Aries": "Fire", "Leo": "Fire", "Sagittarius": "Fire",
    "Taurus": "Earth", "Virgo": "Earth", "Capricorn": "Earth",
    "Gemini": "Air", "Libra": "Air", "Aquarius": "Air",
    "Cancer": "Water", "Scorpio": "Water", "Pisces": "Water",
    "Neutral": "Cosmos",
}

# Element atmospheres: (wash primary, wash secondary, neon accent, rim)
ATMOSPHERE = {
    "Aries": (CORAL, APRICOT, AMBER, (255, 90, 70)),
    "Taurus": (EMERALD, MINT, GOLD, (80, 200, 140)),
    "Gemini": (NEON, LILAC, ICE, (90, 200, 255)),
    "Cancer": (ICE, CYAN, LILAC, (160, 220, 255)),
    "Leo": (AMBER, APRICOT, GOLD, (255, 180, 60)),
    "Virgo": (MINT, ICE, EMERALD, (140, 230, 190)),
    "Libra": (LILAC, ICE, GOLD, (200, 180, 255)),
    "Scorpio": (VIOLET, CORAL, NEON2, (180, 60, 140)),
    "Sagittarius": (APRICOT, GOLD, NEON, (255, 140, 80)),
    "Capricorn": (EMERALD, INDIGO2, APRICOT, (100, 160, 140)),
    "Aquarius": (CYAN, NEON, LILAC, (60, 200, 255)),
    "Pisces": (LILAC, CYAN, MINT, (160, 140, 255)),
    "Neutral": (CYAN, NEON2, GOLD, (100, 180, 255)),
}


def rng(seed: str):
    h = hashlib.sha256(seed.encode()).digest()
    state = list(struct.unpack("4I", h[:16]))

    def next_u32():
        t = state[0] ^ ((state[0] << 11) & 0xFFFFFFFF)
        state[0], state[1], state[2] = state[1], state[2], state[3]
        state[3] = (state[3] ^ (state[3] >> 19) ^ (t ^ (t >> 8))) & 0xFFFFFFFF
        return state[3]

    def rand():
        return next_u32() / 0xFFFFFFFF

    def randint(a, b):
        return a + int(rand() * (b - a + 1))

    return rand, randint


def lerp(a, b, t):
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))


def mute(color, toward=NAVY, amount=0.45):
    return lerp(toward, color, 1.0 - amount)


def sign_from_longitude(lon: float | None) -> str:
    if lon is None:
        return "Neutral"
    n = ((lon % 360.0) + 360.0) % 360.0
    return SIGNS[int(n // 30.0)]


def paint_atmosphere(draw: ImageDraw.ImageDraw, sign: str, rand):
    """Deep indigo base with Raydium-style ice/neon wash themed by element."""
    p, s, neon, _ = ATMOSPHERE.get(sign, ATMOSPHERE["Neutral"])
    for y in range(H):
        t = y / (H - 1)
        # Vertical depth: deep indigo → navy → slight ice glow mid
        c = lerp(DEEP_INDIGO, NAVY, t * 0.55 + 0.1 * math.sin(t * math.pi * 2))
        mid = math.sin(t * math.pi) ** 1.2
        c = lerp(c, INDIGO, 0.35 * mid)
        c = lerp(c, p, 0.18 * mid + 0.04 * rand())
        c = lerp(c, s, 0.10 * mid)
        # Neon horizon band
        band = math.exp(-((t - 0.42) ** 2) / 0.018)
        c = lerp(c, neon, 0.12 * band)
        draw.line([(0, y), (W, y)], fill=c)

    # Soft radial neon bloom (center-upper)
    cx, cy = W // 2, int(H * 0.38)
    for r in range(280, 40, -12):
        a = 0.04 * (1 - r / 280)
        col = mute(neon, toward=DEEP_INDIGO, amount=1 - a)
        draw.ellipse([cx - r, cy - r, cx + r, cy + r], outline=col)


def add_aurora(img: Image.Image, sign: str, rand, randint):
    """Diagonal neon ribbons — Raydium liquidity feel."""
    _, _, neon, rim = ATMOSPHERE.get(sign, ATMOSPHERE["Neutral"])
    overlay = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    od = ImageDraw.Draw(overlay)
    for i in range(5):
        y0 = randint(120, H - 200)
        amp = randint(40, 90)
        phase = rand() * math.pi * 2
        pts = []
        for x in range(0, W, 8):
            yy = y0 + int(amp * math.sin(x / 90 + phase + i))
            pts.append((x, yy))
        col = (*lerp(neon, rim, i / 5), 28 + i * 8)
        if len(pts) > 2:
            od.line(pts, fill=col, width=3 + (i % 2))
    soft = overlay.filter(ImageFilter.GaussianBlur(6))
    composed = Image.alpha_composite(img.convert("RGBA"), soft).convert("RGB")
    img.paste(composed)


def add_stardust(img: Image.Image, rand, randint, n: int = 160):
    px = img.load()
    for _ in range(n):
        x, y = randint(30, W - 31), randint(50, H - 51)
        bright = randint(140, 255)
        a = randint(40, 160)
        neonish = rand() > 0.7
        base = CYAN if neonish else STAR_WHITE
        r = base[0] * a // 255
        g = base[1] * a // 255
        b = base[2] * a // 255
        for dx in (-1, 0, 1):
            for dy in (-1, 0, 1):
                xx, yy = x + dx, y + dy
                if 0 <= xx < W and 0 <= yy < H:
                    o = px[xx, yy]
                    f = 0.35 if dx or dy else 1.0
                    px[xx, yy] = (
                        min(255, int(o[0] + r * f * bright / 255)),
                        min(255, int(o[1] + g * f * bright / 255)),
                        min(255, int(o[2] + b * f * bright / 255)),
                    )


# ---------- Icosahedron / stellations ----------

def _rotate(p, ax, ay, az):
    x, y, z = p
    # Rx
    cos, sin = math.cos(ax), math.sin(ax)
    y, z = y * cos - z * sin, y * sin + z * cos
    # Ry
    cos, sin = math.cos(ay), math.sin(ay)
    x, z = x * cos + z * sin, -x * sin + z * cos
    # Rz
    cos, sin = math.cos(az), math.sin(az)
    x, y = x * cos - y * sin, x * sin + y * cos
    return (x, y, z)


def icosahedron_verts():
    """Regular icosahedron vertices (golden ratio)."""
    phi = (1 + math.sqrt(5)) / 2
    verts = []
    for i in (-1, 1):
        for j in (-1, 1):
            verts.append((0, i, j * phi))
            verts.append((i, j * phi, 0))
            verts.append((j * phi, 0, i))
    # normalize
    return [(x / math.sqrt(x * x + y * y + z * z),
             y / math.sqrt(x * x + y * y + z * z),
             z / math.sqrt(x * x + y * y + z * z)) for x, y, z in verts]


def stellation_verts(variant: int):
    """Distinct stellate forms derived from icosahedron."""
    base = icosahedron_verts()
    if variant == 0:
        # classic icosa
        return base, 1.0
    if variant == 1:
        # great stellated: push verts outward along radial
        return [(1.55 * x, 1.55 * y, 1.55 * z) for x, y, z in base], 0.85
    if variant == 2:
        # dual-ish: mid-edge spikes (dodeca feel)
        spikes = []
        for i, a in enumerate(base):
            for b in base[i + 1:]:
                d = sum((a[k] - b[k]) ** 2 for k in range(3))
                if 0.8 < d < 1.4:  # edge-ish
                    m = ((a[0] + b[0]) / 2, (a[1] + b[1]) / 2, (a[2] + b[2]) / 2)
                    n = math.sqrt(sum(c * c for c in m)) or 1
                    spikes.append((1.8 * m[0] / n, 1.8 * m[1] / n, 1.8 * m[2] / n))
        return base + spikes[:20], 0.9
    if variant == 3:
        # star tetrahedron feel: tetra subset + dual
        idxs = [0, 2, 5, 7, 9, 11]
        tetra = [base[i % len(base)] for i in idxs]
        dual = [(-x, -y, -z) for x, y, z in tetra]
        return [(1.4 * x, 1.4 * y, 1.4 * z) for x, y, z in tetra + dual], 1.05
    if variant == 4:
        # elongated stellate
        return [(x * 1.2, y * 1.7, z * 1.2) for x, y, z in base], 0.95
    # variant 5+: compound / crystalline
    extra = []
    for x, y, z in base:
        extra.append((1.35 * x, 1.35 * y, 1.35 * z))
        extra.append((0.55 * x, 0.55 * y, 0.55 * z))
    return base + extra, 0.88


def project(p, cx, cy, scale, perspective=2.8):
    x, y, z = p
    f = perspective / (perspective + z + 1.2)
    return (cx + x * scale * f, cy + y * scale * f, z)


def draw_icosa_stellation(draw, cx, cy, scale, variant, accent, neon, rand, randint):
    """Central geometric hero — original Cosmographic-style stellated icosa."""
    verts, scale_mul = stellation_verts(variant % 6)
    ax = 0.35 + rand() * 0.9
    ay = 0.55 + rand() * 1.2
    az = rand() * math.pi
    rot = [_rotate(v, ax, ay, az) for v in verts]
    proj = [project(v, cx, cy, scale * scale_mul) for v in rot]

    # Glow disc behind
    for r, a in ((int(scale * 1.35), 0.12), (int(scale * 1.05), 0.18), (int(scale * 0.7), 0.28)):
        draw.ellipse([cx - r, cy - r, cx + r, cy + r], fill=mute(neon, amount=1 - a))

    # Connect near neighbors (wireframe)
    n = len(proj)
    edges = []
    for i in range(n):
        dists = []
        for j in range(i + 1, n):
            d = (proj[i][0] - proj[j][0]) ** 2 + (proj[i][1] - proj[j][1]) ** 2
            # also prefer closer in 3d
            dz = abs(rot[i][2] - rot[j][2])
            dists.append((d + dz * 40, j))
        dists.sort()
        for _, j in dists[: min(5, len(dists))]:
            edges.append((i, j))

    # Depth-sorted edges
    def edge_z(e):
        return (rot[e[0]][2] + rot[e[1]][2]) / 2

    for i, j in sorted(edges, key=edge_z):
        z = edge_z((i, j))
        t = (z + 1.5) / 3.0
        col = lerp(mute(accent, amount=0.35), neon, 0.35 + 0.45 * t)
        w = 1 if z < 0 else 2
        draw.line([(proj[i][0], proj[i][1]), (proj[j][0], proj[j][1])], fill=col, width=w)

    # Facet triangles (few front-facing)
    for i in range(0, min(n, 12), 1):
        j = (i + 3) % n
        k = (i + 7) % n
        zavg = (rot[i][2] + rot[j][2] + rot[k][2]) / 3
        if zavg < 0.15:
            continue
        tri = [(proj[i][0], proj[i][1]), (proj[j][0], proj[j][1]), (proj[k][0], proj[k][1])]
        fill = mute(lerp(accent, neon, 0.4), amount=0.55 + 0.2 * rand())
        draw.polygon(tri, fill=fill, outline=mute(STAR_WHITE, amount=0.4))

    # Vertices as neon nodes
    for i, (x, y, z) in enumerate(proj):
        if rot[i][2] < -0.4:
            continue
        r = 3 if rot[i][2] > 0.3 else 2
        draw.ellipse([x - r, y - r, x + r, y + r], fill=lerp(STAR_WHITE, neon, 0.3))

    # Core star
    core_r = int(scale * 0.12)
    draw.ellipse([cx - core_r, cy - core_r, cx + core_r, cy + core_r], fill=STAR_WHITE)
    draw.ellipse([cx - core_r // 2, cy - core_r // 2, cx + core_r // 2, cy + core_r // 2], fill=GOLD)


# ---------- Natal chart rings + sign glyph ----------

def draw_natal_rings(draw, cx, cy, R, accent, neon, lon, rand):
    """Natal-chart–like concentric rings / aspect ticks (not a fake full chart)."""
    for i, rr in enumerate((R, int(R * 0.82), int(R * 0.64), int(R * 0.48))):
        col = mute(neon if i % 2 == 0 else accent, amount=0.15 + i * 0.08)
        draw.ellipse([cx - rr, cy - rr, cx + rr, cy + rr], outline=col, width=2 if i == 0 else 1)

    # House-like ticks (12)
    for k in range(12):
        ang = math.radians(k * 30 - 90)
        inner = R * 0.92
        outer = R * 1.02
        x0, y0 = cx + inner * math.cos(ang), cy + inner * math.sin(ang)
        x1, y1 = cx + outer * math.cos(ang), cy + outer * math.sin(ang)
        draw.line([(x0, y0), (x1, y1)], fill=mute(GOLD, amount=0.25), width=2)

    # Aspect chords (trine / square feel)
    aspects = [120, 90, 180, 60]
    base_ang = math.radians(((lon or 0) % 360) - 90)
    for a in aspects:
        ang2 = base_ang + math.radians(a)
        r = R * 0.64
        p1 = (cx + r * math.cos(base_ang), cy + r * math.sin(base_ang))
        p2 = (cx + r * math.cos(ang2), cy + r * math.sin(ang2))
        draw.line([p1, p2], fill=mute(neon, amount=0.45), width=1)

    # Planet marker on outer ring
    ang = base_ang
    px = cx + R * 0.82 * math.cos(ang)
    py = cy + R * 0.82 * math.sin(ang)
    draw.ellipse([px - 5, py - 5, px + 5, py + 5], fill=GOLD, outline=STAR_WHITE)


def draw_sign_glyph(draw, sign: str, cx, cy, size, accent, neon):
    """Prominent geometric zodiac glyph (original linework, not font glyphs)."""
    s = size
    col = lerp(accent, STAR_WHITE, 0.35)
    thick = max(3, size // 18)

    def line(a, b, w=None):
        draw.line([a, b], fill=col, width=w or thick)

    def arc(bbox, start, end, w=None):
        draw.arc(bbox, start, end, fill=col, width=w or thick)

    if sign == "Aries":
        # ram horns
        arc([cx - s, cy - s * 0.6, cx, cy + s * 0.4], 200, 20, thick + 1)
        arc([cx, cy - s * 0.6, cx + s, cy + s * 0.4], 160, 340, thick + 1)
        line((cx, cy - s * 0.15), (cx, cy + s * 0.55))
    elif sign == "Taurus":
        arc([cx - s * 0.55, cy - s * 0.2, cx + s * 0.55, cy + s * 0.9], 200, 340)
        line((cx - s * 0.7, cy - s * 0.55), (cx - s * 0.25, cy - s * 0.05))
        line((cx + s * 0.7, cy - s * 0.55), (cx + s * 0.25, cy - s * 0.05))
    elif sign == "Gemini":
        line((cx - s * 0.35, cy - s * 0.7), (cx - s * 0.35, cy + s * 0.7))
        line((cx + s * 0.35, cy - s * 0.7), (cx + s * 0.35, cy + s * 0.7))
        line((cx - s * 0.55, cy - s * 0.7), (cx + s * 0.55, cy - s * 0.7))
        line((cx - s * 0.55, cy + s * 0.7), (cx + s * 0.55, cy + s * 0.7))
    elif sign == "Cancer":
        arc([cx - s * 0.9, cy - s * 0.5, cx + s * 0.1, cy + s * 0.5], 40, 280)
        arc([cx - s * 0.1, cy - s * 0.5, cx + s * 0.9, cy + s * 0.5], 220, 100)
        draw.ellipse([cx - s * 0.55, cy - s * 0.15, cx - s * 0.25, cy + s * 0.15], fill=col)
        draw.ellipse([cx + s * 0.25, cy - s * 0.15, cx + s * 0.55, cy + s * 0.15], fill=col)
    elif sign == "Leo":
        arc([cx - s * 0.7, cy - s * 0.6, cx + s * 0.3, cy + s * 0.4], 200, 80)
        arc([cx - s * 0.1, cy - s * 0.1, cx + s * 0.7, cy + s * 0.7], 250, 90)
        draw.ellipse([cx + s * 0.35, cy + s * 0.35, cx + s * 0.65, cy + s * 0.65], outline=col, width=thick)
    elif sign == "Virgo":
        line((cx - s * 0.5, cy + s * 0.7), (cx - s * 0.5, cy - s * 0.5))
        line((cx - s * 0.15, cy + s * 0.7), (cx - s * 0.15, cy - s * 0.5))
        line((cx + s * 0.2, cy + s * 0.7), (cx + s * 0.2, cy - s * 0.5))
        arc([cx - s * 0.5, cy - s * 0.85, cx - s * 0.15, cy - s * 0.35], 180, 0)
        arc([cx - s * 0.15, cy - s * 0.85, cx + s * 0.2, cy - s * 0.35], 180, 0)
        arc([cx + s * 0.05, cy + s * 0.2, cx + s * 0.7, cy + s * 0.85], 270, 90)
        line((cx + s * 0.7, cy + s * 0.5), (cx + s * 0.7, cy + s * 0.85))
    elif sign == "Libra":
        line((cx - s * 0.7, cy + s * 0.35), (cx + s * 0.7, cy + s * 0.35))
        line((cx - s * 0.7, cy + s * 0.55), (cx + s * 0.7, cy + s * 0.55))
        arc([cx - s * 0.45, cy - s * 0.55, cx + s * 0.45, cy + s * 0.35], 200, 340)
    elif sign == "Scorpio":
        line((cx - s * 0.55, cy + s * 0.55), (cx - s * 0.55, cy - s * 0.4))
        line((cx - s * 0.2, cy + s * 0.55), (cx - s * 0.2, cy - s * 0.4))
        line((cx + s * 0.15, cy + s * 0.55), (cx + s * 0.15, cy - s * 0.4))
        arc([cx - s * 0.55, cy - s * 0.75, cx - s * 0.2, cy - s * 0.25], 180, 0)
        arc([cx - s * 0.2, cy - s * 0.75, cx + s * 0.15, cy - s * 0.25], 180, 0)
        line((cx + s * 0.15, cy - s * 0.5), (cx + s * 0.55, cy - s * 0.15))
        line((cx + s * 0.55, cy - s * 0.15), (cx + s * 0.35, cy + s * 0.05))
        line((cx + s * 0.55, cy - s * 0.15), (cx + s * 0.75, cy + s * 0.05))
    elif sign == "Sagittarius":
        line((cx - s * 0.55, cy + s * 0.55), (cx + s * 0.45, cy - s * 0.45))
        line((cx + s * 0.1, cy - s * 0.55), (cx + s * 0.55, cy - s * 0.1))
        line((cx + s * 0.1, cy - s * 0.55), (cx + s * 0.55, cy - s * 0.55))
        line((cx + s * 0.55, cy - s * 0.55), (cx + s * 0.55, cy - s * 0.1))
        line((cx - s * 0.15, cy - s * 0.15), (cx + s * 0.2, cy + s * 0.2))
    elif sign == "Capricorn":
        line((cx - s * 0.5, cy + s * 0.4), (cx - s * 0.5, cy - s * 0.3))
        arc([cx - s * 0.5, cy - s * 0.7, cx, cy - s * 0.1], 180, 0)
        arc([cx - s * 0.1, cy - s * 0.2, cx + s * 0.7, cy + s * 0.7], 250, 50)
        draw.ellipse([cx + s * 0.35, cy + s * 0.35, cx + s * 0.65, cy + s * 0.65], outline=col, width=thick)
    elif sign == "Aquarius":
        for dy in (-0.25, 0.25):
            pts = []
            for i in range(5):
                x = cx - s * 0.7 + i * s * 0.35
                y = cy + s * dy + (s * 0.15 if i % 2 else -s * 0.15)
                pts.append((x, y))
            draw.line(pts, fill=col, width=thick)
    elif sign == "Pisces":
        arc([cx - s * 0.85, cy - s * 0.7, cx + s * 0.05, cy + s * 0.7], 270, 90)
        arc([cx - s * 0.05, cy - s * 0.7, cx + s * 0.85, cy + s * 0.7], 90, 270)
        line((cx - s * 0.55, cy), (cx + s * 0.55, cy))
    else:
        # Neutral sparkle
        for k in range(8):
            ang = math.radians(k * 45)
            line((cx, cy), (cx + s * 0.6 * math.cos(ang), cy + s * 0.6 * math.sin(ang)), 2)

    # Soft neon halo
    draw.ellipse([cx - s * 1.15, cy - s * 1.15, cx + s * 1.15, cy + s * 1.15],
                 outline=mute(neon, amount=0.55), width=1)


def draw_frame(draw, accent, neon):
    m1 = 16
    draw.rectangle([m1, m1, W - 1 - m1, H - 1 - m1], outline=mute(neon, amount=0.1), width=2)
    draw.rectangle([m1 + 5, m1 + 5, W - 6 - m1, H - 6 - m1], outline=mute(accent, amount=0.25), width=1)
    m2 = 40
    draw.rectangle([m2, m2, W - 1 - m2, H - 1 - m2], outline=mute(GOLD, amount=0.2), width=2)
    draw.rectangle([m2 + 6, m2 + 6, W - 7 - m2, H - 7 - m2], outline=mute(neon, amount=0.35), width=1)
    # corner ornaments
    for fx, fy in ((1, 1), (-1, 1), (1, -1), (-1, -1)):
        ox = W // 2 + fx * (W // 2 - 52)
        oy = H // 2 + fy * (H // 2 - 52)
        draw.line([(ox, oy), (ox - fx * 28, oy), (ox, oy - fy * 28)], fill=mute(GOLD, amount=0.15), width=2)


def render_star(star: dict) -> Image.Image:
    sid = star["id"]
    lon = star.get("position", {}).get("longitudeDegrees")
    sign = sign_from_longitude(lon)
    rand, randint = rng(f"cosmographic-v35:{sign}:{sid}")
    p, s_col, neon, rim = ATMOSPHERE.get(sign, ATMOSPHERE["Neutral"])

    img = Image.new("RGB", (W, H), NAVY)
    draw = ImageDraw.Draw(img)
    paint_atmosphere(draw, sign, rand)
    add_aurora(img, sign, rand, randint)
    draw = ImageDraw.Draw(img)

    cx = W // 2 + randint(-18, 18)
    cy = int(H * (0.42 + rand() * 0.05))

    # Natal rings (outer)
    ring_r = int(min(W, H) * 0.36)
    draw_natal_rings(draw, cx, cy, ring_r, p, neon, lon, rand)

    # Icosahedron stellation hero — variant from star id hash
    variant = int(hashlib.sha256(sid.encode()).hexdigest()[:2], 16) % 6
    draw_icosa_stellation(draw, cx, cy, scale=155 + randint(-10, 25),
                          variant=variant, accent=p, neon=neon, rand=rand, randint=randint)

    # Prominent sign glyph (upper area, natal presentation)
    glyph_y = int(H * 0.16)
    draw_sign_glyph(draw, sign, W // 2, glyph_y, size=78, accent=p, neon=neon)

    # Small secondary glyph watermark lower
    draw_sign_glyph(draw, sign, W // 2, int(H * 0.88), size=36, accent=mute(s_col, amount=0.3), neon=mute(neon, amount=0.4))

    draw_frame(draw, accent=p, neon=neon)
    add_stardust(img, rand, randint, n=140 + randint(0, 50))

    # Soft vignette
    vig = Image.new("RGB", (W, H), NAVY)
    vdraw = ImageDraw.Draw(vig)
    for i in range(40):
        t = i / 40
        inset = int(t * 80)
        vdraw.rectangle([inset, inset, W - 1 - inset, H - 1 - inset],
                        outline=lerp(NAVY, (0, 0, 0), 0.4 * t))
    img = Image.blend(img, vig.filter(ImageFilter.GaussianBlur(12)), 0.18)
    return img


def build_prompt(star: dict) -> str:
    lon = star.get("position", {}).get("longitudeDegrees")
    sign = sign_from_longitude(lon)
    element = ELEMENTS[sign]
    name = star.get("nameLatin") or star.get("nameTr")
    bayer = star.get("bayerFlamsteed") or "n/a"
    return (
        f"Full-screen vertical phone wallpaper (9:16) for fixed star {name} ({bayer}) "
        f"in {sign} ({element}). Raydium/Solana deep indigo + ice blue + neon accents. "
        f"Central original Cosmographic icosahedron-stellation hero (not Wikimedia). "
        f"Natal-chart rings, prominent {sign} glyph, element atmosphere. No text."
    )


def generate_api(star: dict, out_png: Path) -> bool:
    url = os.environ.get("CARD_BG_API_URL")
    key = os.environ.get("CARD_BG_API_KEY")
    if not url or not key:
        return False
    payload = json.dumps({"prompt": build_prompt(star), "aspect_ratio": "9:16"}).encode()
    req = urllib.request.Request(
        url, data=payload,
        headers={"Authorization": f"Bearer {key}", "Content-Type": "application/json"},
        method="POST",
    )
    with urllib.request.urlopen(req, timeout=120) as resp:
        out_png.write_bytes(resp.read())
    return True


def save_webp(img: Image.Image, path: Path, quality: int = 70):
    path.parent.mkdir(parents=True, exist_ok=True)
    img.save(path, "WEBP", quality=quality, method=6)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--mode", choices=["procedural", "api"], default="procedural")
    ap.add_argument("--limit", type=int, default=0)
    ap.add_argument("--only", nargs="*")
    args = ap.parse_args()

    catalog = json.loads(CATALOG.read_text())
    stars = catalog["stars"]
    if args.only:
        wanted = set(args.only)
        stars = [s for s in stars if s["id"] in wanted]
    if args.limit:
        stars = stars[: args.limit]

    OUT_DIR.mkdir(parents=True, exist_ok=True)
    prompts = []
    by_sign = {s: 0 for s in SIGNS + ["Neutral"]}
    for i, star in enumerate(stars, 1):
        sid = star["id"]
        sign = sign_from_longitude(star.get("position", {}).get("longitudeDegrees"))
        by_sign[sign] = by_sign.get(sign, 0) + 1
        out = OUT_DIR / f"{sid}.webp"
        prompts.append({"id": sid, "sign": sign, "element": ELEMENTS[sign], "prompt": build_prompt(star)})
        if args.mode == "api":
            tmp = OUT_DIR / f"{sid}.api.png"
            if generate_api(star, tmp) and tmp.exists():
                Image.open(tmp).convert("RGB").save(out, "WEBP", quality=70, method=6)
                tmp.unlink(missing_ok=True)
                print(f"[{i}/{len(stars)}] api {sid} ({sign})")
                continue
            print(f"[{i}/{len(stars)}] api unavailable → procedural {sid} ({sign})")
        img = render_star(star)
        q = 70
        save_webp(img, out, quality=q)
        size = out.stat().st_size
        while size > 160_000 and q > 40:
            q -= 8
            save_webp(img, out, quality=q)
            size = out.stat().st_size
        print(f"[{i}/{len(stars)}] {sid} {sign} {size // 1024}KB q={q}")

    (OUT_DIR / "manifest.json").write_text(
        json.dumps(
            {
                "count": len(stars),
                "mode": args.mode,
                "version": "v35-icosa-natal",
                "bySign": by_sign,
                "prompt_template": str(PROMPT_PATH.relative_to(REPO)),
                "stars": [s["id"] for s in stars],
            },
            indent=2,
        )
        + "\n"
    )
    (OUT_DIR / "prompts.json").write_text(json.dumps(prompts, indent=2, ensure_ascii=False) + "\n")
    print("by_sign", by_sign)
    print(f"Wrote {len(stars)} backgrounds → {OUT_DIR}")


if __name__ == "__main__":
    main()
