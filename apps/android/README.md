# Cosmographic Fixed Star Cards (Android)

Offline fixed-star learning cards for personal use.  
Çevrimdışı sabit yıldız öğrenme kartları (kişisel kullanım).

**Brand / Marka:** Cosmographic Fixed Star Cards  
**Play Store distribution:** none / yok.

English is the default language. Turkish is fully supported (Settings → Language).  
Varsayılan dil İngilizce. Türkçe tam desteklenir (Ayarlar → Dil).

Version 3.2: full-screen Cosmographic cards with per-sign frames, name/sigil-first hierarchy, HorizontalPager + haptics, gesture coach, position indicators, filters, sign jump, a11y controls, last-position resume, WebP cache/preload, ~150 records.

## Requirements

- Android Studio Hedgehog+ (or Ladybug/Koala)
- JDK 17
- Android SDK 34

## Open / Build

1. Android Studio → **Open**
2. Folder: `apps/android`
3. Wait for Gradle sync

```bash
cd apps/android
./gradlew :app:assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

## Card navigation

- Card face: large star name + sigil + sign glyph/element; small teaser; subtle “tap for details” glow
- Tap (normal): opens full details page (interpretation, audio, sources, links)
- Horizontal swipe: previous / next star card
- Vertical swipe: previous / next zodiac-sign section
- Random mode: tap card = next random; **Details** button = full page; swipe right = previous random

## Card backgrounds

Procedural Cosmographic-palette WebP assets live in `app/src/main/assets/catalog/card_backgrounds/`.  
Regenerate / AI-prompt batch:

```bash
python3 tools/card-backgrounds/generate_card_backgrounds.py
# see tools/card-backgrounds/PROMPT_TEMPLATE.md
```

Missing images fall back to a vector-style navy/cyan/gold gradient.

## Content honesty

- Catalog: `app/src/main/assets/catalog/learning_content.json`
- English overlay: `app/src/main/assets/catalog/i18n/en.json`
- Medium list: 24 stars with approximate tropical longitudes (learning aids)
- Wide Western: ~150 Astrodienst fstarlist names; longitudes only where previously sourced — not invented
- Unverified fields are not invented

## Architecture

- Kotlin + Jetpack Compose
- `values` (EN default) / `values-tr` / `values-en` UI strings
- DataStore: favorites, learned, list, language
- Android TextToSpeech
