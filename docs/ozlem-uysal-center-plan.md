# Özlem Uysal Özel Astroloji Merkezi — Değerlendirme ve Plan

## Mevcut depo değerlendirmesi

| Katman | Durum |
|--------|--------|
| Web | Next.js App Router + TypeScript + Tailwind (`apps/web`) |
| Ephemeris | Python FastAPI + **Swiss Ephemeris** (`pyswisseph`), Nominatim, timezonefinder |
| Paylaşılan sözleşmeler | `packages/shared` natal chart tipleri |
| Mevcut ürün | Cosmographi mağaza / POD doğum haritası akışı (`/` kökü) |

**Karar:** Mevcut teknoloji korunur. Cosmographi POD akışı `/` üzerinde kalır; özel merkez `/center` altında aynı Next.js uygulamasında **rol tabanlı** deneyim olarak eklenir. Ayrı paket/dağıtım şimdilik gereksiz karmaşıklık ekler; tek uygulama + sunucu tarafı yetkilendirme en basit güvenli seçenektir.

## Astro.com araştırma notu (erişildi: 2026-12-08)

`https://www.astro.com/` erişilebilir. Gözlemlenen kapsam (marka/metin/layout kopyalanmaz):

- Geniş dil desteği (Türkçe dahil)
- Natal / transit / ilişki / çocuk / tahmin raporları
- Extended Chart Selection, ephemeris (9000 yıl), current planets
- Swiss Ephemeris’in Astrodienst tarafından sağlandığı belirtiliyor
- Kullanıcı profili, doğum verisi saklama/silme
- Chart of the moment, planet tabloları

Extended Chart Selection form sayfası oturum olmadan içerik döndürmedi; bu nedenle o formdaki her onay kutusu tek tek doğrulanamadı. Merkez seçenekleri Swiss Ephemeris API kapsamına ve sektör standardına göre tasarlanır; desteklenmeyen yöntemler **“henüz bağlı değil”** olarak işaretlenir.

## Uygulama mimarisi (v1)

```text
/center                  → giriş / davet kapısı
/center/admin/*          → astrolog (Özlem) paneli
/center/me/*             → katılımcı paneli
/api/center/*            → BFF + erişim denetimi
services/ephemeris       → natal (+ sabit yıldızlar uzantısı)
```

### Roller

- **astrologer** — tek yetkili yönetici hesabı (merkez yapılandırmasında kimlik)
- **participant** — yalnızca davetle; kendi verisi + paylaşılan içerik

### Veri

- Sunucu tarafı JSON depo (demo) + net `provider` arayüzleri
- Gerçek kimlik sağlayıcı / kalıcı DB yapılandırması teslimatta açıkça “bekliyor” olarak işaretlenir
- Örnek kayıtlar tamamen kurgusal; gerçek kişi PII yok

### i18n

- Varsayılan dil: **Türkçe**
- İngilizce geçiş; tercih kullanıcı oturumunda saklanır
- Tarih/saat `tr-TR` / `en-GB` locale ile

### Harita sistemleri

| Sistem | v1 durumu |
|--------|-----------|
| Batı natal | Bağlı (Swiss Ephemeris tropikal) |
| Vedik / ayanamsha | UI + parametreler; hesap henüz bağlı değilse işaretli |
| Batı+Vedik birleşik | Açıklamalı karşılaştırma modu; kurallar sessizce karıştırılmaz |
| Transit / gökyüzü akışı | Ephemeris üzerinden seçilebilir tarih; demo yedek etiketli |
| Synastry | İki kişi seçimi + aspect tablosu (desteklenen ölçüde) |
| Composite / progression / return | Desteklenmiyorsa “henüz bağlı değil” |
| Sabit yıldızlar | Swiss Ephemeris `fixstar` + `sefstars.txt` (lisans notu zorunlu) |

### Swiss Ephemeris / lisans

- Ürün adı: **Swiss Ephemeris** (Astrodienst), paket: `pyswisseph`
- Sabit yıldızlar: `sefstars.txt` + `swe_fixstar_ut` / `fixstar2_ut`
- Lisans: **AGPL-3.0** veya **Swiss Ephemeris Professional License** — dağıtımdan önce seçim zorunlu
- API anahtarları istemcide tutulmaz

## İnşa sırası

1. Merkez yapılandırması, i18n, oturum/rol, erişim kuralları
2. Kişiler, listeler, ilişki bağları, kartlar
3. Harita görüntüleme (çizim + tablo), tercihler, sabit yıldızlar
4. Davetler, katılımcı deneyimi
5. Mesajlar, sınıflar/gruplar, duvar
6. Ephemeris / gökyüzü akışı paneli
7. Gözden geçirme, PR, Türkçe teslim özeti

## Bilinçli sınırlar (v1)

- Ödeme / App Store / Play Store / çoklu astrolog kaydı yok (kişisel hediye; mağaza paketi hedef değil)
- Dağıtım: özel web / ileride PWA yeterli
- Görsel cila ve son rötuşlar Antigravity’ye bırakılabilir — iskelet + HANDOFF öncelikli (`docs/CENTER_HANDOFF.md`)
- Merkez görünen adı yalnızca `apps/web/src/lib/center/config.ts` içinde
- Gerçek e-posta/SMS bildirimi yok (arayüz + demo)
- Kalıcı üretim veritabanı ve OAuth yapılandırması dış bağımlılık olarak bekler
