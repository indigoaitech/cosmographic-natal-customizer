# Sabit Yıldızlar (Android)

Türkçe arayüzlü, çevrimdışı sabit yıldız öğrenme uygulaması.  
Sürüm 2: çoklu öğrenme listesi (Orta / Dar Batı / Geniş Batı / Vedik nakşatra / Karma). Orta listede 24 sabit yıldız. Tam katalog değildir; `tier=extended` ile genişletilebilir.

## Gereksinimler

- Android Studio Hedgehog+ (veya Ladybug/Koala)
- JDK 17
- Android SDK 34

## Açma

1. Android Studio → **Open**
2. Klasör: `apps/android`
3. Gradle senkronizasyonunu bekleyin

Komut satırından:

```bash
cd apps/android
./gradlew :app:assembleDebug
```

## APK üretme

### Android Studio

1. **Build → Build Bundle(s) / APK(s) → Build APK(s)**
2. Çıktı: `app/build/outputs/apk/debug/app-debug.apk`  
   Release için: **Build → Generate Signed Bundle / APK**

### Gradle

```bash
./gradlew :app:assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk

./gradlew :app:assembleRelease
# APK: app/build/outputs/apk/release/app-release-unsigned.apk
```

## İçerik

- Katalog: `app/src/main/assets/catalog/learning_content.json`
- Alanlar: kaynaklar, gelenek/ekol, epoch, koordinat sistemi, doğrulama, `tier` (core/extended), `coreReason`
- v1 arayüz yalnızca `tier=core` gösterir
- Doğrulanmayan alanlar uydurulmaz; “kaynak bekleniyor / bilgi doğrulanmadı” gösterilir

## Mimari (basit)

- Kotlin + Jetpack Compose
- Yerel JSON katalog
- DataStore: favoriler / öğrendim
- Android TextToSpeech (Türkçe)
- `transit/DailyTransitProvider`: gerçek transit yoksa alan boş kalır (örnek veri yok)
