# Sabit Yıldızlar / Fixed Stars (Android)

Kişisel kullanım için çevrimdışı sabit yıldız öğrenme uygulaması.  
Offline fixed-star learning app for personal use.

**Play Store dağıtımı yok / No Play Store distribution.**  
Açık kaynak GitHub paylaşımı için uygundur; lisans dosyası eklenmedi — lisans seçimi repo sahibine aittir.

Türkçe varsayılan dildir. İngilizce arayüz ve içerik katmanı desteklenir (Ayarlar → Dil).  
Turkish is the default language. English UI + content overlay are supported (Settings → Language).

Sürüm 2.1: çoklu öğrenme listesi + EN i18n. Orta listede 24 sabit yıldız. Tam katalog değildir.

## Gereksinimler / Requirements

- Android Studio Hedgehog+ (veya Ladybug/Koala)
- JDK 17
- Android SDK 34

## Açma / Open

1. Android Studio → **Open**
2. Folder: `apps/android`
3. Wait for Gradle sync

```bash
cd apps/android
./gradlew :app:assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

## İçerik dürüstlüğü / Content honesty

- Katalog: `app/src/main/assets/catalog/learning_content.json`
- İngilizce içerik katmanı: `app/src/main/assets/catalog/i18n/en.json`
- Orta liste hazır (24); Dar Batı kaynak bekliyor; Geniş Batı kısmi (Brady 176 tamam değil)
- Doğrulanmayan alanlar uydurulmaz (“kaynak bekleniyor / unverified”)
- Medium list ready (24); Narrow Western source pending; Wide Western partial (not a completed Brady 176)
- Unverified fields are not invented

## Dil / Language

- Varsayılan: sistem diline uy; TR dışı ve EN olmayan sistem dillerinde Türkçe
- Elle: Ayarlar → Sistem / Türkçe / English (DataStore, çevrimdışı)
- TTS seçili dile göre; ses yoksa kullanıcıya bildirilir
- Latin arayüz paketi yok; yıldızların Latin yazımı `nameLatin` alanında zaten vardır (`i18n/la.README.json` gelecek yapı notu)

## Logo / ikon

Uygulama ikonu ve ana ekran logosu, ikosahedron yıldızlaşması geometrisinden esinlenen **özgün** tek renkli (cyan `#22D3EE`) VectorDrawable’dır. Wikimedia’daki PNG kopyalanmamıştır (CC BY-SA 3.0 share-alike nedeniyle). Dosyalar: `drawable/ic_launcher_foreground.xml`, `ic_launcher_monochrome.xml`, `ic_app_logo.xml`.

## Mimari

- Kotlin + Jetpack Compose
- `values` / `values-en` UI strings
- DataStore: favoriler, öğrendim, liste, dil
- Android TextToSpeech
