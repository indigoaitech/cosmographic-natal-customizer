# Cosmographic Fixed Star Cards — background prompt template

Use this template for every star. Keep palette and technique fixed; vary only the star-specific motif.

## Palette (required)

- Deep navy / midnight space: `#070B18`, `#0D1430`, `#10182F`
- Electric / ice blue: `#22D3EE`, `#7DD3FC`
- Indigo: `#312E81`, `#4338CA`
- Warm gold / yellow star accents: `#FBBF24`, `#F59E0B`
- Soft white stardust: `#E8EEFF` at low opacity

## Technique (required)

Clean-contour, layered, semi-illustrative geometric / orbital line art on a deep space field.
Include subtle glows, fine stardust, and a gold delta (△) accent inspired by the Cosmographic mark.
No photoreal stars, no text, no watermarks, no crowded collage.

## Prompt skeleton

```text
Full-screen vertical phone wallpaper (9:16) for the fixed star {STAR_NAME} ({BAYER}).
Deep midnight navy space background with indigo depth.
Clean-contour layered semi-illustrative geometric orbital rings and constellation-suggestion lines
referencing {CONSTELLATION} without literal sky-map clutter.
A luminous ice-blue and electric-cyan core glow for the star, warm gold/yellow spark accents
and one small gold delta motif.
Soft stardust, high contrast, elegant Cosmographic brand look, no text, no watermark.
```

## Negative prompt (optional)

```text
text, letters, watermark, logo lockup, photoreal NASA photo, busy collage, purple neon overload, flat white background
```

## Output

- One image per star id: `{star_id}.png` then compress to `{star_id}.webp`
- Target: ≤120 KB WebP when possible; max ~200 KB
- Place finished WebP files in:
  `apps/android/app/src/main/assets/catalog/card_backgrounds/`

## Batch

```bash
# Procedural Cosmographic-palette generator (default on this repo):
python3 tools/card-backgrounds/generate_card_backgrounds.py

# Optional: AI generation via external API (set CARD_BG_API_URL + CARD_BG_API_KEY):
python3 tools/card-backgrounds/generate_card_backgrounds.py --mode api
```
