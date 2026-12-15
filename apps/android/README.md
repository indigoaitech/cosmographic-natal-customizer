# Cosmographic Fixed Star Cards (Android)

Offline fixed-star learning cards for personal use.  
Çevrimdışı sabit yıldız öğrenme kartları (kişisel kullanım).

**Brand / Marka:** Cosmographic Fixed Star Cards  
**Play Store distribution:** none / yok.

English is the default language. Turkish is fully supported (Settings → Language).  
Varsayılan dil İngilizce. Türkçe tam desteklenir (Ayarlar → Dil).

Version 3.4: 36-star medium list covering all 12 tropical signs; Aries-first browse; sequential ↔/↕ and random ↔ with tap→details; brighter per-sign frames; ~150 named records.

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

- App opens on the first Aries card (no coach / how-to on launch)
- Top chrome: learning-list switcher only (Medium / Wide West / Vedic / Karma)
- Swipe ← next star · → previous star · ↑ next sign (first card) · ↓ previous sign
- Tap card → details
- Random: pulsing indicator only (tap to toggle). In random, ↔ among picks (no recent repeats); ↕ disabled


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
