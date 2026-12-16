# Cosmographic Fixed Star Cards — background prompt template (per zodiac sign)

Every card keeps the **Cosmographic palette** and a **double frame** (outer border + inner frame) with ornamental corners.  
The **layout/motif family is unique per zodiac sign**; stars without a verified sign use the **Neutral** variant.

## Shared palette (required)

- Deep navy / midnight: `#070B18`, `#0D1430`, `#10182F`
- Electric / ice blue: `#22D3EE`, `#7DD3FC`
- Indigo: `#312E81`, `#4338CA`
- Warm gold / yellow: `#FBBF24`, `#F59E0B`
- Soft white stardust: `#E8EEFF` (low opacity)

## Shared frame (required on every card)

1. **Outer border** — thin gold/cyan line inset from the phone edge  
2. **Inner frame** — second parallel frame with a small gap (mystic “card within a card”)  
3. **Ornamental corners** — sign-flavored corner marks (not identical across signs)  
4. No text, no watermark, high contrast, readable when a dark scrim sits over the center

## Master prompt skeleton

```text
Full-screen vertical phone wallpaper (9:16) for fixed star {STAR_NAME} ({BAYER})
in the {SIGN} Cosmographic card design ({ELEMENT}).
Deep midnight navy field with indigo depth; Cosmographic palette only
(navy, ice/electric blue, indigo, warm gold).
Double mystic frame: outer border + inner ornamental frame with corner sigils.
{SIGN_MOTIF}
Luminous ice-blue star core with gold spark accents and soft stardust.
Semi-illustrative geometric/orbital line art, esoteric astrological feel,
no text, no watermark, keep the center dark enough for white UI text.
```

---

## Per-sign motif sections

### Aries · Fire · ♈
Ram / spear / ascending triangles; sharp chevrons; bold diagonal thrust lines; gold-forward accents; martial but clean.

```text
Aries motif: ascending gold triangles and spear-like orbital rays from a low-left
focus; chevron corner ornaments; energetic diagonal ice-blue strokes; ram-horn
curve hints — never a cartoon animal.
```

### Taurus · Earth · ♉
Stable circles / bull-horn arcs; grounded horizontal bands; earth-solid rings; gold discs; calm density.

```text
Taurus motif: nested stable circles and bull-horn arcs at the upper third;
horizontal grounding bands; soft gold discs; corner ornaments like bovine
crescents — geometric, not literal.
```

### Gemini · Air · ♊
Twin pillars / mirrored glyphs; parallel verticals; airy dotted bridges; dual cores linked by thin lines.

```text
Gemini motif: twin vertical pillars of ice-blue light mirrored left/right;
thin bridging orbital lines; double-dot glyphs in corners; airy lattice,
light and duplicative without clutter.
```

### Cancer · Water · ♋
Crescent moons / shell spirals; soft tidal curves; silver-cyan water arcs; protective roundels.

```text
Cancer motif: layered crescent moons and shell spirals; tidal ice-blue arcs
wrapping the inner frame; protective roundels at corners; liquid, reflective
glow — no photoreal ocean.
```

### Leo · Fire · ♌
Solar rays / crown arcs; radiant spokes from a high gold core; regal corner flourishes.

```text
Leo motif: solar gold rays and crown arcs from an upper-center core;
radiant spokes; regal corner flourishes; lion-mane suggestion as geometric
flame curves — majestic, not cartoon.
```

### Virgo · Earth · ♍
Wheat-sheaf / harvest lattice; fine vertical striations; careful geometric grid; modest gold seeds.

```text
Virgo motif: fine harvest lattice and wheat-sheaf chevrons; precise vertical
striations; small gold seed-dots; corner marks like stylized sheaves —
ordered, earthy, meticulous.
```

### Libra · Air · ♎
Balance scales / horizontal beam; mirrored pans; airy symmetry; elegant thin gold beam.

```text
Libra motif: horizontal balance beam with twin pan arcs; perfect left-right
symmetry; airy indigo wash; elegant thin gold scale geometry in corners.
```

### Scorpio · Water · ♏
Stinger / spiral dart; deep indigo pools; hooked orbital lines; intense cyan edge glow.

```text
Scorpio motif: hooked stinger spiral and dart-like orbital lines from a deep
indigo pool; intense cyan edge glow; corner glyphs like stylized scorpion
hooks — mysterious, concentrated.
```

### Sagittarius · Fire · ♐
Arrow / bow arc; ascending trajectory; distant horizon line; exploratory gold arrowhead.

```text
Sagittarius motif: bow arc and ascending arrow trajectory toward upper-right;
distant horizon orbital; gold arrowhead corner marks; exploratory fire-air
feel with long diagonal strokes.
```

### Capricorn · Earth · ♑
Mountain / sea-goat spiral; stepped terraces; sturdy geometry; gold summit mark.

```text
Capricorn motif: stepped mountain terraces and sea-goat spiral in the lower
third; sturdy rectangular corner brackets; gold summit delta; earthy structure
with a climbing orbital path.
```

### Aquarius · Air · ♒
Water-bearer waves / zig-zag air streams; twin wave bands; futuristic orbital grid.

```text
Aquarius motif: twin horizontal wave/zig-zag air streams; futuristic orbital
grid; ice-blue flowing bands; corner wave glyphs — electric, humanitarian,
not literal pouring water.
```

### Pisces · Water · ♓
Twin fish arcs / vesica; opposing curves; dreamy soft indigo mist; linked infinity hint.

```text
Pisces motif: twin opposing fish arcs forming a vesica-like center;
dreamy indigo mist; linked infinity-hint orbits; soft corner crescents —
mystical, fluid, dual.
```

### Neutral (no verified sign)
Cosmic mandala without sign-specific animal symbolism; balanced orbital rings; simple gold delta corners.

```text
Neutral motif: balanced Cosmographic mandala of orbital rings and a central
ice-blue core; simple gold delta corner ornaments; no zodiac animal symbolism;
same double frame language as sign cards.
```

---

## Negative prompt (optional)

```text
text, letters, watermark, logo lockup, photoreal NASA photo, busy collage,
purple neon overload, flat white background, identical template across signs,
cartoon zodiac animals, low-contrast muddy center
```

## Output & batch

- One WebP per star id: `apps/android/app/src/main/assets/catalog/card_backgrounds/{star_id}.webp`
- Target ≤120 KB / card when possible
- Sign design is chosen from tropical ecliptic longitude when present; otherwise Neutral

```bash
python3 tools/card-backgrounds/generate_card_backgrounds.py
python3 tools/card-backgrounds/generate_card_backgrounds.py --mode api   # needs CARD_BG_API_URL + KEY
```
