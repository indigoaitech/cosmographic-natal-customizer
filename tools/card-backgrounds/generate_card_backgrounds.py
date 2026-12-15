#!/usr/bin/env python3
"""Generate Cosmographic-palette card backgrounds for each fixed star.

Default mode draws layered geometric / orbital art with Pillow (deterministic per star id)
and writes compressed WebP into the Android assets folder.

Optional --mode api posts the prompt template to CARD_BG_API_URL when configured.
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

# Cosmographic palette
NAVY = (7, 11, 24)
NAVY2 = (13, 20, 48)
INDIGO = (49, 46, 129)
CYAN = (34, 211, 238)
ICE = (125, 211, 252)
GOLD = (251, 191, 36)
GOLD2 = (245, 158, 11)
STAR_WHITE = (232, 238, 255)

W, H = 720, 1280  # 9:16 phone card


def rng(seed: str):
    h = hashlib.sha256(seed.encode()).digest()
    state = list(struct.unpack("4I", h[:16]))

    def next_u32():
        # xorshift-ish
        t = state[0] ^ ((state[0] << 11) & 0xFFFFFFFF)
        state[0] = state[1]
        state[1] = state[2]
        state[2] = state[3]
        state[3] = (state[3] ^ (state[3] >> 19) ^ (t ^ (t >> 8))) & 0xFFFFFFFF
        return state[3]

    def rand():
        return next_u32() / 0xFFFFFFFF

    def randint(a, b):
        return a + int(rand() * (b - a + 1))

    return rand, randint


def lerp(a, b, t):
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))


def paint_space(draw: ImageDraw.ImageDraw, rand, randint):
    # vertical gradient base
    for y in range(H):
        t = y / (H - 1)
        c = lerp(NAVY, NAVY2, t * 0.7 + 0.15 * math.sin(t * math.pi))
        # indigo wash mid
        if 0.25 < t < 0.75:
            mid = (t - 0.25) / 0.5
            c = lerp(c, INDIGO, 0.18 * math.sin(mid * math.pi))
        draw.line([(0, y), (W, y)], fill=c)


def add_stardust(img: Image.Image, rand, randint, n: int = 180):
    px = img.load()
    for _ in range(n):
        x, y = randint(0, W - 1), randint(0, H - 1)
        bright = randint(140, 255)
        a = randint(40, 160)
        r = min(255, STAR_WHITE[0] * a // 255)
        g = min(255, STAR_WHITE[1] * a // 255)
        b = min(255, STAR_WHITE[2] * a // 255)
        # soft point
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


def draw_orbits(draw: ImageDraw.ImageDraw, cx, cy, rand, randint):
    for i in range(4, 9):
        rx = int(80 + i * 42 + rand() * 30)
        ry = int(120 + i * 55 + rand() * 40)
        color = CYAN if i % 2 == 0 else ICE
        alpha_line = (*color, 90)
        # ImageDraw ellipses without alpha layer — approximate with muted colors
        muted = lerp(NAVY2, color, 0.35 + 0.08 * i)
        bbox = [cx - rx, cy - ry, cx + rx, cy + ry]
        draw.ellipse(bbox, outline=muted, width=1)
        # rotated hint: offset second ring
        if i % 3 == 0:
            draw.ellipse(
                [cx - rx + 12, cy - ry - 8, cx + rx - 12, cy + ry + 8],
                outline=lerp(NAVY2, GOLD, 0.25),
                width=1,
            )


def draw_delta(draw: ImageDraw.ImageDraw, x, y, size=28):
    pts = [
        (x, y - size),
        (x - int(size * 0.9), y + int(size * 0.7)),
        (x + int(size * 0.9), y + int(size * 0.7)),
    ]
    draw.polygon(pts, outline=GOLD, fill=lerp(NAVY, GOLD2, 0.35))
    draw.line(pts + [pts[0]], fill=GOLD, width=2)


def draw_star_core(draw: ImageDraw.ImageDraw, cx, cy, rand):
    # glow discs
    for r, mix in ((90, 0.12), (55, 0.22), (28, 0.45), (12, 0.8)):
        col = lerp(NAVY2, CYAN, mix)
        draw.ellipse([cx - r, cy - r, cx + r, cy + r], fill=col)
    # gold spark cross
    arm = 18 + int(rand() * 10)
    draw.line([(cx - arm, cy), (cx + arm, cy)], fill=GOLD, width=2)
    draw.line([(cx, cy - arm), (cx, cy + arm)], fill=GOLD, width=2)
    draw.ellipse([cx - 4, cy - 4, cx + 4, cy + 4], fill=STAR_WHITE)


def draw_geometric_motif(draw: ImageDraw.ImageDraw, cx, cy, rand, randint):
    # constellation-suggestion polyline
    pts = []
    n = randint(5, 8)
    for i in range(n):
        ang = (i / n) * math.tau + rand() * 0.4
        rad = 140 + rand() * 220
        pts.append((int(cx + math.cos(ang) * rad), int(cy + math.sin(ang) * rad * 1.15)))
    for a, b in zip(pts, pts[1:]):
        draw.line([a, b], fill=lerp(NAVY2, ICE, 0.45), width=1)
    for p in pts:
        draw.ellipse([p[0] - 2, p[1] - 2, p[0] + 2, p[1] + 2], fill=ICE)
    # outer frame arcs
    draw.arc([40, 80, W - 40, H - 80], start=200, end=340, fill=lerp(NAVY2, CYAN, 0.3), width=1)
    draw.arc([60, 120, W - 60, H - 100], start=20, end=160, fill=lerp(NAVY2, GOLD, 0.22), width=1)


def render_star(star: dict) -> Image.Image:
    sid = star["id"]
    rand, randint = rng(f"cosmographic-card-v1:{sid}")
    img = Image.new("RGB", (W, H), NAVY)
    draw = ImageDraw.Draw(img)
    paint_space(draw, rand, randint)
    cx = W // 2 + randint(-40, 40)
    cy = int(H * (0.38 + rand() * 0.12))
    draw_orbits(draw, cx, cy, rand, randint)
    draw_geometric_motif(draw, cx, cy, rand, randint)
    draw_star_core(draw, cx, cy, rand)
    # deltas
    draw_delta(draw, randint(70, 160), randint(160, 280), size=randint(18, 28))
    draw_delta(draw, randint(W - 180, W - 80), randint(H - 320, H - 180), size=randint(14, 22))
    add_stardust(img, rand, randint, n=160 + randint(0, 80))
    # soft vignette
    vig = Image.new("RGB", (W, H), NAVY)
    vdraw = ImageDraw.Draw(vig)
    for i in range(40):
        t = i / 40
        inset = int(t * 80)
        col = lerp(NAVY, (0, 0, 0), 0.35 * t)
        vdraw.rectangle([inset, inset, W - 1 - inset, H - 1 - inset], outline=col)
    img = Image.blend(img, vig.filter(ImageFilter.GaussianBlur(12)), 0.25)
    return img


def build_prompt(star: dict) -> str:
    return (
        f"Full-screen vertical phone wallpaper (9:16) for the fixed star "
        f"{star.get('nameLatin') or star.get('nameTr')} ({star.get('bayerFlamsteed') or 'n/a'}).\n"
        "Deep midnight navy space background with indigo depth.\n"
        "Clean-contour layered semi-illustrative geometric orbital rings and constellation-suggestion lines "
        f"referencing {star.get('constellation') or 'the night sky'} without literal sky-map clutter.\n"
        "A luminous ice-blue and electric-cyan core glow for the star, warm gold/yellow spark accents "
        "and one small gold delta motif.\n"
        "Soft stardust, high contrast, elegant Cosmographic brand look, no text, no watermark."
    )


def generate_api(star: dict, out_png: Path) -> bool:
    url = os.environ.get("CARD_BG_API_URL")
    key = os.environ.get("CARD_BG_API_KEY")
    if not url or not key:
        return False
    payload = json.dumps({"prompt": build_prompt(star), "aspect_ratio": "9:16"}).encode()
    req = urllib.request.Request(
        url,
        data=payload,
        headers={"Authorization": f"Bearer {key}", "Content-Type": "application/json"},
        method="POST",
    )
    with urllib.request.urlopen(req, timeout=120) as resp:
        out_png.write_bytes(resp.read())
    return True


def save_webp(img: Image.Image, path: Path, quality: int = 72):
    path.parent.mkdir(parents=True, exist_ok=True)
    img.save(path, "WEBP", quality=quality, method=6)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--mode", choices=["procedural", "api"], default="procedural")
    ap.add_argument("--limit", type=int, default=0, help="Optional max stars (0 = all)")
    ap.add_argument("--only", nargs="*", help="Optional star ids")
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
    for i, star in enumerate(stars, 1):
        sid = star["id"]
        out = OUT_DIR / f"{sid}.webp"
        prompts.append({"id": sid, "prompt": build_prompt(star)})
        if args.mode == "api":
            tmp = OUT_DIR / f"{sid}.api.png"
            ok = generate_api(star, tmp)
            if ok and tmp.exists():
                Image.open(tmp).convert("RGB").save(out, "WEBP", quality=72, method=6)
                tmp.unlink(missing_ok=True)
                print(f"[{i}/{len(stars)}] api {sid}")
                continue
            print(f"[{i}/{len(stars)}] api unavailable → procedural {sid}")
        img = render_star(star)
        save_webp(img, out)
        size = out.stat().st_size
        # recompress if large
        q = 72
        while size > 180_000 and q > 40:
            q -= 8
            save_webp(img, out, quality=q)
            size = out.stat().st_size
        print(f"[{i}/{len(stars)}] {sid} {size // 1024}KB q={q}")

    manifest = OUT_DIR / "manifest.json"
    manifest.write_text(
        json.dumps(
            {
                "count": len(stars),
                "mode": args.mode,
                "prompt_template": str(PROMPT_PATH.relative_to(REPO)),
                "stars": [s["id"] for s in stars],
            },
            indent=2,
        )
        + "\n"
    )
    (OUT_DIR / "prompts.json").write_text(json.dumps(prompts, indent=2, ensure_ascii=False) + "\n")
    print(f"Wrote {len(stars)} backgrounds → {OUT_DIR}")


if __name__ == "__main__":
    main()
