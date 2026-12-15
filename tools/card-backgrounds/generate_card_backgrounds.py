#!/usr/bin/env python3
"""Generate Cosmographic per-zodiac-sign card backgrounds for each fixed star.

Each of the 12 signs (+ Neutral) has a distinct frame/motif family in the
Cosmographic palette. Stars with tropical longitude use their sign design;
stars without longitude use Neutral. Within a family, star-id seed adds
small variation so cards are not pixel-clones.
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

NAVY = (7, 11, 24)
NAVY2 = (13, 20, 48)
INDIGO = (49, 46, 129)
INDIGO2 = (67, 56, 202)
CYAN = (34, 211, 238)
ICE = (125, 211, 252)
GOLD = (251, 191, 36)
GOLD2 = (245, 158, 11)
STAR_WHITE = (232, 238, 255)
# Brighter sign accents (still Cosmographic; break monochrome neon)
CORAL = (251, 113, 133)      # rose for contrast frames
APRICOT = (253, 186, 116)    # warm light
MINT = (110, 231, 183)
LILAC = (196, 181, 253)
SKY = (56, 189, 248)
AMBER = (252, 211, 77)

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
GLYPHS = {
    "Aries": "♈", "Taurus": "♉", "Gemini": "♊", "Cancer": "♋",
    "Leo": "♌", "Virgo": "♍", "Libra": "♎", "Scorpio": "♏",
    "Sagittarius": "♐", "Capricorn": "♑", "Aquarius": "♒", "Pisces": "♓",
    "Neutral": "✧",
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


def mute(color, toward=NAVY2, amount=0.45):
    return lerp(toward, color, 1.0 - amount)


def sign_from_longitude(lon: float | None) -> str:
    if lon is None:
        return "Neutral"
    n = ((lon % 360.0) + 360.0) % 360.0
    return SIGNS[int(n // 30.0)]


SIGN_TINT = {
    "Aries": APRICOT,
    "Taurus": lerp(AMBER, MINT, 0.35),
    "Gemini": SKY,
    "Cancer": ICE,
    "Leo": AMBER,
    "Virgo": lerp(MINT, ICE, 0.4),
    "Libra": lerp(SKY, LILAC, 0.35),
    "Scorpio": lerp(CORAL, INDIGO2, 0.45),
    "Sagittarius": lerp(APRICOT, GOLD, 0.5),
    "Capricorn": lerp(MINT, INDIGO, 0.4),
    "Aquarius": SKY,
    "Pisces": lerp(LILAC, CYAN, 0.45),
    "Neutral": CYAN,
}

# Contrasting frame pairs: (outer accent, inner secondary)
SIGN_FRAME = {
    "Aries": (CORAL, AMBER),
    "Taurus": (MINT, GOLD),
    "Gemini": (SKY, LILAC),
    "Cancer": (ICE, CORAL),
    "Leo": (AMBER, CORAL),
    "Virgo": (MINT, SKY),
    "Libra": (LILAC, GOLD),
    "Scorpio": (CORAL, ICE),
    "Sagittarius": (APRICOT, SKY),
    "Capricorn": (MINT, APRICOT),
    "Aquarius": (SKY, AMBER),
    "Pisces": (LILAC, MINT),
    "Neutral": (GOLD, CYAN),
}


def paint_base(draw: ImageDraw.ImageDraw, sign: str, rand):
    """Brighter per-sign wash on Cosmographic navy — readable, not monochrome neon."""
    tint = SIGN_TINT.get(sign, CYAN)
    for y in range(H):
        t = y / (H - 1)
        c = lerp(NAVY, NAVY2, t * 0.7 + 0.08 * math.sin(t * math.pi))
        mid = math.sin(t * math.pi)
        # Lift mid-field brightness for sign identity
        c = lerp(c, tint, 0.22 * mid + 0.06 * rand())
        c = lerp(c, STAR_WHITE, 0.04 * mid)
        draw.line([(0, y), (W, y)], fill=c)


def add_stardust(img: Image.Image, rand, randint, n: int = 140):
    px = img.load()
    for _ in range(n):
        x, y = randint(40, W - 41), randint(60, H - 61)
        bright = randint(120, 240)
        a = randint(35, 140)
        r = STAR_WHITE[0] * a // 255
        g = STAR_WHITE[1] * a // 255
        b = STAR_WHITE[2] * a // 255
        for dx in (-1, 0, 1):
            for dy in (-1, 0, 1):
                xx, yy = x + dx, y + dy
                if 0 <= xx < W and 0 <= yy < H:
                    o = px[xx, yy]
                    f = 0.3 if dx or dy else 1.0
                    px[xx, yy] = (
                        min(255, int(o[0] + r * f * bright / 255)),
                        min(255, int(o[1] + g * f * bright / 255)),
                        min(255, int(o[2] + b * f * bright / 255)),
                    )


def draw_double_frame(draw: ImageDraw.ImageDraw, accent=GOLD, secondary=CYAN):
    """Outer border + inner frame — contrasting pair for card/frame separation."""
    m1 = 18
    draw.rectangle([m1, m1, W - 1 - m1, H - 1 - m1], outline=mute(accent, amount=0.05), width=3)
    draw.rectangle([m1 + 4, m1 + 4, W - 5 - m1, H - 5 - m1], outline=mute(secondary, amount=0.2), width=1)
    m2 = 42
    draw.rectangle([m2, m2, W - 1 - m2, H - 1 - m2], outline=mute(secondary, amount=0.12), width=2)
    draw.rectangle([m2 + 5, m2 + 5, W - 6 - m2, H - 6 - m2], outline=mute(accent, amount=0.28), width=1)


def corner_delta(draw, x, y, size, fill=GOLD, flip_x=1, flip_y=1):
    pts = [
        (x, y),
        (x + flip_x * size, y),
        (x, y + flip_y * size),
    ]
    draw.polygon(pts, outline=fill)
    draw.line([(x + flip_x * 4, y + flip_y * 4), (x + flip_x * (size - 6), y + flip_y * 4)], fill=fill, width=1)
    draw.line([(x + flip_x * 4, y + flip_y * 4), (x + flip_x * 4, y + flip_y * (size - 6))], fill=fill, width=1)


def corner_arc(draw, x, y, r, start, end, fill=CYAN):
    draw.arc([x - r, y - r, x + r, y + r], start=start, end=end, fill=fill, width=2)


def draw_corners(draw: ImageDraw.ImageDraw, sign: str):
    """Distinct corner ornaments per sign."""
    s = 28
    inset = 22
    if sign == "Aries":
        for fx, fy, ox, oy in ((1, 1, inset, inset), (-1, 1, W - inset, inset),
                               (1, -1, inset, H - inset), (-1, -1, W - inset, H - inset)):
            corner_delta(draw, ox, oy, s, GOLD, fx, fy)
            draw.line([(ox, oy + fy * 14), (ox + fx * 18, oy + fy * 4)], fill=CYAN, width=1)
    elif sign == "Taurus":
        for cx, cy in ((48, 48), (W - 48, 48), (48, H - 48), (W - 48, H - 48)):
            draw.arc([cx - 16, cy - 10, cx + 16, cy + 14], 200, 340, fill=GOLD, width=2)
            draw.ellipse([cx - 4, cy - 4, cx + 4, cy + 4], outline=CYAN)
    elif sign == "Gemini":
        for cx, cy in ((46, 46), (W - 46, 46), (46, H - 46), (W - 46, H - 46)):
            draw.line([(cx - 8, cy - 12), (cx - 8, cy + 12)], fill=ICE, width=2)
            draw.line([(cx + 8, cy - 12), (cx + 8, cy + 12)], fill=ICE, width=2)
            draw.line([(cx - 8, cy), (cx + 8, cy)], fill=GOLD, width=1)
    elif sign == "Cancer":
        for cx, cy in ((50, 50), (W - 50, 50), (50, H - 50), (W - 50, H - 50)):
            draw.arc([cx - 14, cy - 14, cx + 6, cy + 6], 40, 280, fill=ICE, width=2)
            draw.arc([cx - 6, cy - 6, cx + 14, cy + 14], 220, 100, fill=GOLD, width=1)
    elif sign == "Leo":
        for cx, cy in ((50, 50), (W - 50, 50), (50, H - 50), (W - 50, H - 50)):
            for ang in range(0, 360, 45):
                rad = math.radians(ang)
                draw.line(
                    [(cx, cy), (cx + int(16 * math.cos(rad)), cy + int(16 * math.sin(rad)))],
                    fill=GOLD, width=1,
                )
            draw.ellipse([cx - 4, cy - 4, cx + 4, cy + 4], fill=mute(GOLD, amount=0.2))
    elif sign == "Virgo":
        for cx, cy in ((48, 48), (W - 48, 48), (48, H - 48), (W - 48, H - 48)):
            for i in range(3):
                draw.line([(cx - 10 + i * 4, cy + 10), (cx - 6 + i * 4, cy - 12)], fill=GOLD, width=1)
            draw.ellipse([cx - 2, cy + 10, cx + 2, cy + 14], fill=CYAN)
    elif sign == "Libra":
        for cx, cy in ((50, 48), (W - 50, 48), (50, H - 48), (W - 50, H - 48)):
            draw.line([(cx - 16, cy), (cx + 16, cy)], fill=GOLD, width=2)
            draw.arc([cx - 14, cy, cx - 2, cy + 12], 0, 180, fill=CYAN, width=1)
            draw.arc([cx + 2, cy, cx + 14, cy + 12], 0, 180, fill=CYAN, width=1)
            draw.line([(cx, cy - 10), (cx, cy)], fill=ICE, width=1)
    elif sign == "Scorpio":
        for cx, cy, flip in ((48, 48, 1), (W - 48, 48, -1), (48, H - 48, 1), (W - 48, H - 48, -1)):
            draw.arc([cx - 12, cy - 8, cx + 8, cy + 12], 200 if flip > 0 else 20, 40 if flip > 0 else 220, fill=CYAN, width=2)
            draw.line([(cx + flip * 8, cy + 4), (cx + flip * 16, cy - 8)], fill=GOLD, width=2)
    elif sign == "Sagittarius":
        for cx, cy, fx, fy in ((48, 48, 1, 1), (W - 48, 48, -1, 1), (48, H - 48, 1, -1), (W - 48, H - 48, -1, -1)):
            draw.line([(cx, cy), (cx + fx * 20, cy + fy * 20)], fill=GOLD, width=2)
            draw.polygon(
                [(cx + fx * 20, cy + fy * 20), (cx + fx * 12, cy + fy * 20), (cx + fx * 20, cy + fy * 12)],
                outline=CYAN,
            )
    elif sign == "Capricorn":
        for cx, cy in ((48, 48), (W - 48, 48), (48, H - 48), (W - 48, H - 48)):
            draw.rectangle([cx - 14, cy - 14, cx + 14, cy + 14], outline=GOLD, width=1)
            draw.rectangle([cx - 8, cy - 8, cx + 8, cy + 8], outline=CYAN, width=1)
            corner_delta(draw, cx, cy - 2, 10, GOLD2, 1, -1)
    elif sign == "Aquarius":
        for cx, cy in ((48, 48), (W - 48, 48), (48, H - 48), (W - 48, H - 48)):
            for dy in (-4, 4):
                pts = [(cx + i * 4 - 12, cy + dy + (4 if (i % 2) else -4)) for i in range(7)]
                draw.line(pts, fill=ICE, width=2)
    elif sign == "Pisces":
        for cx, cy in ((50, 50), (W - 50, 50), (50, H - 50), (W - 50, H - 50)):
            draw.arc([cx - 16, cy - 10, cx, cy + 10], 90, 270, fill=ICE, width=2)
            draw.arc([cx, cy - 10, cx + 16, cy + 10], 270, 90, fill=GOLD, width=2)
            draw.line([(cx - 2, cy), (cx + 2, cy)], fill=CYAN, width=1)
    else:  # Neutral
        for fx, fy, ox, oy in ((1, 1, inset, inset), (-1, 1, W - inset, inset),
                               (1, -1, inset, H - inset), (-1, -1, W - inset, H - inset)):
            corner_delta(draw, ox, oy, 22, GOLD, fx, fy)


def draw_star_core(draw, cx, cy, rand, accent=CYAN):
    for r, mix in ((70, 0.10), (42, 0.20), (22, 0.42), (10, 0.75)):
        draw.ellipse([cx - r, cy - r, cx + r, cy + r], fill=lerp(NAVY2, accent, mix))
    arm = 14 + int(rand() * 8)
    draw.line([(cx - arm, cy), (cx + arm, cy)], fill=GOLD, width=2)
    draw.line([(cx, cy - arm), (cx, cy + arm)], fill=GOLD, width=2)
    draw.ellipse([cx - 3, cy - 3, cx + 3, cy + 3], fill=STAR_WHITE)


# --- Sign-specific motif bodies -------------------------------------------------

def motif_aries(draw, cx, cy, rand):
    for i in range(5):
        y = cy + 40 + i * 36
        w = 40 + i * 28
        draw.polygon([(cx, y - 50), (cx - w, y), (cx + w, y)], outline=mute(GOLD, amount=0.2))
    for a in (-50, -25, 0, 25, 50):
        rad = math.radians(a - 90)
        draw.line([(cx, cy), (cx + int(220 * math.cos(rad)), cy + int(180 * math.sin(rad)))],
                  fill=mute(CYAN, amount=0.35), width=1)


def motif_taurus(draw, cx, cy, rand):
    for i, r in enumerate((60, 100, 150, 210)):
        col = mute(GOLD if i % 2 == 0 else CYAN, amount=0.3)
        draw.ellipse([cx - r, cy - int(r * 0.7), cx + r, cy + int(r * 0.7)], outline=col, width=1)
    # horn arcs
    draw.arc([cx - 180, cy - 160, cx - 20, cy + 20], 200, 340, fill=GOLD, width=2)
    draw.arc([cx + 20, cy - 160, cx + 180, cy + 20], 200, 340, fill=GOLD, width=2)
    for y in (cy + 160, cy + 200, cy + 240):
        draw.line([(80, y), (W - 80, y)], fill=mute(INDIGO2, amount=0.2), width=1)


def motif_gemini(draw, cx, cy, rand):
    for dx in (-90, 90):
        draw.line([(cx + dx, 120), (cx + dx, H - 140)], fill=mute(ICE, amount=0.25), width=2)
        draw.ellipse([cx + dx - 18, cy - 18, cx + dx + 18, cy + 18], outline=CYAN, width=1)
    for y in range(160, H - 160, 48):
        draw.line([(cx - 90, y), (cx + 90, y)], fill=mute(GOLD, amount=0.45), width=1)
    draw.ellipse([cx - 12, cy - 12, cx + 12, cy + 12], outline=GOLD, width=1)


def motif_cancer(draw, cx, cy, rand):
    for i, r in enumerate((40, 70, 110, 160)):
        draw.arc([cx - r, cy - r // 2, cx + r // 3, cy + r], 40, 300, fill=mute(ICE, amount=0.2 + i * 0.05), width=2)
        draw.arc([cx - r // 3, cy - r, cx + r, cy + r // 2], 200, 100, fill=mute(CYAN, amount=0.25), width=1)
    for i in range(4):
        yy = 200 + i * 180
        draw.arc([60, yy, W - 60, yy + 120], 200, 340, fill=mute(ICE, amount=0.4), width=1)


def motif_leo(draw, cx, cy, rand):
    cy2 = int(H * 0.32)
    for i in range(16):
        ang = i * (360 / 16)
        rad = math.radians(ang)
        r0, r1 = 50, 200 + int(40 * math.sin(i))
        draw.line(
            [(cx + int(r0 * math.cos(rad)), cy2 + int(r0 * math.sin(rad))),
             (cx + int(r1 * math.cos(rad)), cy2 + int(r1 * math.sin(rad)))],
            fill=mute(GOLD, amount=0.25), width=1,
        )
    draw.arc([cx - 120, cy2 - 40, cx + 120, cy2 + 80], 200, 340, fill=GOLD, width=2)
    draw.ellipse([cx - 28, cy2 - 28, cx + 28, cy2 + 28], outline=CYAN, width=2)


def motif_virgo(draw, cx, cy, rand):
    for x in range(90, W - 90, 28):
        draw.line([(x, 140), (x + 8, H - 160)], fill=mute(ICE, amount=0.5), width=1)
    for i in range(7):
        ang = -70 + i * 20
        rad = math.radians(ang)
        draw.line([(cx, cy + 80), (cx + int(160 * math.cos(rad)), cy + 80 + int(200 * math.sin(rad)))],
                  fill=mute(GOLD, amount=0.3), width=1)
    for i in range(12):
        draw.ellipse([100 + i * 40, cy + 200, 104 + i * 40, cy + 204], fill=GOLD)


def motif_libra(draw, cx, cy, rand):
    yb = cy - 40
    draw.line([(100, yb), (W - 100, yb)], fill=GOLD, width=3)
    draw.line([(cx, yb - 80), (cx, yb)], fill=ICE, width=2)
    draw.arc([120, yb, cx - 20, yb + 100], 0, 180, fill=CYAN, width=2)
    draw.arc([cx + 20, yb, W - 120, yb + 100], 0, 180, fill=CYAN, width=2)
    for r in (80, 140, 200):
        draw.ellipse([cx - r, cy + 40, cx + r, cy + 40 + int(r * 0.35)], outline=mute(INDIGO2, amount=0.3), width=1)


def motif_scorpio(draw, cx, cy, rand):
    # spiral hook
    pts = []
    for i in range(40):
        ang = i * 0.35
        rad = 20 + i * 5.5
        pts.append((cx + int(rad * math.cos(ang)), cy + int(rad * math.sin(ang) * 0.9)))
    if len(pts) > 1:
        draw.line(pts, fill=mute(CYAN, amount=0.15), width=2)
    tip = pts[-1] if pts else (cx, cy)
    draw.line([tip, (tip[0] + 30, tip[1] - 50)], fill=GOLD, width=2)
    draw.polygon([tip, (tip[0] + 36, tip[1] - 40), (tip[0] + 10, tip[1] - 20)], outline=GOLD)
    for r in (90, 150, 220):
        draw.ellipse([cx - r, cy - r, cx + r, cy + r], outline=mute(INDIGO2, amount=0.25), width=1)


def motif_sagittarius(draw, cx, cy, rand):
    # bow
    draw.arc([cx - 160, cy - 120, cx + 40, cy + 160], 300, 80, fill=GOLD, width=2)
    draw.line([(cx - 40, cy + 160), (cx + 200, cy - 180)], fill=CYAN, width=2)
    draw.polygon([(cx + 200, cy - 180), (cx + 160, cy - 160), (cx + 175, cy - 140)], outline=GOLD)
    draw.line([(70, H - 220), (W - 70, H - 220)], fill=mute(GOLD, amount=0.4), width=1)
    for i in range(5):
        y = 180 + i * 70
        draw.line([(80, y), (200 + i * 40, y - 40)], fill=mute(ICE, amount=0.4), width=1)


def motif_capricorn(draw, cx, cy, rand):
    # terraces
    base_y = H - 180
    for i in range(6):
        y = base_y - i * 55
        half = 80 + i * 45
        draw.polygon(
            [(cx - half, y), (cx + half, y), (cx + half - 30, y - 40), (cx - half + 30, y - 40)],
            outline=mute(GOLD if i % 2 == 0 else CYAN, amount=0.25),
        )
    # spiral
    pts = []
    for i in range(30):
        ang = i * 0.4 + 1.2
        rad = 15 + i * 4
        pts.append((cx - 40 + int(rad * math.cos(ang)), cy + 40 + int(rad * math.sin(ang))))
    if len(pts) > 1:
        draw.line(pts, fill=ICE, width=2)
    corner_delta(draw, cx, 160, 24, GOLD, 1, -1)


def motif_aquarius(draw, cx, cy, rand):
    for band, y0 in enumerate((cy - 80, cy - 20, cy + 40, cy + 100)):
        pts = []
        for x in range(70, W - 70, 12):
            wave = int(18 * math.sin(x * 0.04 + band))
            pts.append((x, y0 + wave))
        draw.line(pts, fill=mute(ICE if band % 2 == 0 else CYAN, amount=0.2), width=2)
    for x in range(100, W - 100, 50):
        for y in range(160, H - 160, 50):
            if (x // 50 + y // 50) % 3 == 0:
                draw.point((x, y), fill=mute(GOLD, amount=0.3))
                draw.ellipse([x - 1, y - 1, x + 1, y + 1], fill=GOLD)


def motif_pisces(draw, cx, cy, rand):
    draw.arc([cx - 160, cy - 70, cx, cy + 70], 90, 270, fill=ICE, width=2)
    draw.arc([cx, cy - 70, cx + 160, cy + 70], 270, 90, fill=GOLD, width=2)
    draw.ellipse([cx - 50, cy - 90, cx + 50, cy + 90], outline=mute(CYAN, amount=0.3), width=1)
    for r in (100, 160, 230):
        draw.ellipse([cx - r, cy - int(r * 0.55), cx + r, cy + int(r * 0.55)], outline=mute(INDIGO2, amount=0.35), width=1)
    # infinity hint
    draw.arc([cx - 80, cy + 120, cx, cy + 200], 0, 360, fill=mute(ICE, amount=0.4), width=1)
    draw.arc([cx, cy + 120, cx + 80, cy + 200], 0, 360, fill=mute(GOLD, amount=0.4), width=1)


def motif_neutral(draw, cx, cy, rand):
    for i, r in enumerate((50, 90, 140, 200, 270)):
        col = mute(CYAN if i % 2 == 0 else GOLD, amount=0.3)
        draw.ellipse([cx - r, cy - int(r * 1.15), cx + r, cy + int(r * 1.15)], outline=col, width=1)
    for i in range(8):
        ang = i * (math.tau / 8) + 0.2
        draw.line(
            [(cx + int(40 * math.cos(ang)), cy + int(40 * math.sin(ang))),
             (cx + int(240 * math.cos(ang)), cy + int(260 * math.sin(ang)))],
            fill=mute(ICE, amount=0.4), width=1,
        )
    corner_delta(draw, cx, cy - 120, 20, GOLD, 1, -1)


MOTIFS = {
    "Aries": motif_aries,
    "Taurus": motif_taurus,
    "Gemini": motif_gemini,
    "Cancer": motif_cancer,
    "Leo": motif_leo,
    "Virgo": motif_virgo,
    "Libra": motif_libra,
    "Scorpio": motif_scorpio,
    "Sagittarius": motif_sagittarius,
    "Capricorn": motif_capricorn,
    "Aquarius": motif_aquarius,
    "Pisces": motif_pisces,
    "Neutral": motif_neutral,
}

CORE_ACCENT = {
    "Aries": APRICOT, "Leo": AMBER, "Sagittarius": GOLD,
    "Taurus": MINT, "Virgo": lerp(MINT, ICE, 0.5), "Capricorn": APRICOT,
    "Gemini": SKY, "Libra": LILAC, "Aquarius": SKY,
    "Cancer": ICE, "Scorpio": CORAL, "Pisces": LILAC,
    "Neutral": CYAN,
}


def render_star(star: dict) -> Image.Image:
    sid = star["id"]
    lon = star.get("position", {}).get("longitudeDegrees")
    sign = sign_from_longitude(lon)
    rand, randint = rng(f"cosmographic-sign-v33:{sign}:{sid}")

    img = Image.new("RGB", (W, H), NAVY)
    draw = ImageDraw.Draw(img)
    paint_base(draw, sign, rand)

    cx = W // 2 + randint(-24, 24)
    cy = int(H * (0.40 + rand() * 0.08))

    MOTIFS[sign](draw, cx, cy, rand)
    draw_star_core(draw, cx, cy, rand, accent=CORE_ACCENT[sign])
    outer, inner = SIGN_FRAME.get(sign, (GOLD, CYAN))
    draw_double_frame(draw, accent=outer, secondary=inner)
    draw_corners(draw, sign)
    add_stardust(img, rand, randint, n=120 + randint(0, 60))

    # lighter vignette — keep contrast without crushing sign color
    vig = Image.new("RGB", (W, H), NAVY)
    vdraw = ImageDraw.Draw(vig)
    for i in range(36):
        t = i / 36
        inset = int(t * 70)
        vdraw.rectangle([inset, inset, W - 1 - inset, H - 1 - inset], outline=lerp(NAVY, (0, 0, 0), 0.35 * t))
    img = Image.blend(img, vig.filter(ImageFilter.GaussianBlur(10)), 0.16)
    return img


def build_prompt(star: dict) -> str:
    lon = star.get("position", {}).get("longitudeDegrees")
    sign = sign_from_longitude(lon)
    element = ELEMENTS[sign]
    name = star.get("nameLatin") or star.get("nameTr")
    bayer = star.get("bayerFlamsteed") or "n/a"
    return (
        f"Full-screen vertical phone wallpaper (9:16) for fixed star {name} ({bayer}) "
        f"in the {sign} Cosmographic card design ({element}). "
        f"Deep midnight navy with indigo depth; palette navy/ice-cyan/indigo/gold only. "
        f"Double mystic frame: outer border + inner ornamental frame with {sign} corner sigils. "
        f"See PROMPT_TEMPLATE.md § {sign}. "
        f"Ice-blue/gold star core, soft stardust, esoteric geometric feel, no text, readable center."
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
                "version": "sign-frames-v2",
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
