# HANDOFF — Private Astrology Center (iskelet)

Bu belge, Antigravity / IDE ajanının veya geliştiricinin işi devralması içindir.
Görsel cila ve son rötuşlar bilinçli olarak bırakılmıştır; öncelik sağlam iskelettir.

## Merkez adı

Görünen ad **tek yerde** tutulur: `apps/web/src/lib/center/config.ts` → `CENTER.name` / `CENTER.shortName` / `CENTER.astrologerDisplayName`.
UI metinleri i18n anahtarlarından gelir (`app.brand` vb.); ürün adı değişince config (+ gerekirse i18n) yeterlidir.

## Ne inşa edildi

Tek Next.js uygulaması içinde rol tabanlı özel merkez (`/center`):

| Alan | Konum |
|------|--------|
| Plan | `docs/ozlem-uysal-center-plan.md` |
| Config | `apps/web/src/lib/center/config.ts` |
| Veri modeli | `apps/web/src/lib/center/types.ts` |
| Erişim kuralları | `apps/web/src/lib/center/access.ts` |
| JSON depo | `apps/web/src/lib/center/store.ts` (+ `.data/center/`) |
| i18n TR/EN | `apps/web/src/lib/center/i18n/messages.ts` |
| Oturum | `apps/web/src/lib/center/session.ts`, `/api/center/session` |
| Efemeris sağlayıcı arayüzü | `apps/web/src/lib/center/providers/*` |
| Sabit yıldız API | `services/ephemeris` → `POST /v1/fixed-stars` (+ `sefstars.txt` indirme) |
| Admin kabuğu | `/center/admin/*` |
| Katılımcı kabuğu | `/center/me/*` |
| Kapı / davet girişi | `/center` |

**Dağıtım hedefi:** mağaza (Play/App Store) yok; ödeme/çok kiracı yok. En basit yol: özel web (ileride PWA yeterli).

Mevcut Cosmographi POD akışı `/` altında olduğu gibi bırakıldı.

## Nasıl çalıştırılır

```bash
# 1) Ephemeris (isteğe bağlı; yoksa merkez demo etiketli veri kullanır)
cd services/ephemeris
python3 -m venv .venv && source .venv/bin/activate
pip install -r requirements.txt
./scripts/download_ephe.sh   # sepl/semo/seas + sefstars.txt
cp .env.example .env
uvicorn app.main:app --reload --port 8000

# 2) Web
cd ../..   # repo kökü
cp apps/web/.env.example apps/web/.env.local  # yoksa oluşturun
# EPHEMERIS_API_URL=http://127.0.0.1:8000
# CENTER_ASTROLOGER_EMAIL=ozlem@example.invalid
# CENTER_ASTROLOGER_PASS=demo-ozlem-only
npm install
npm run dev:web
```

Aç: [http://localhost:3000/center](http://localhost:3000/center)

Demo giriş:

- Astrolog: `CENTER_ASTROLOGER_EMAIL` + `CENTER_ASTROLOGER_PASS` (varsayılan `demo-ozlem-only`)
- Katılımcı davet kodu: `DEMOJOIN1` (seed)

Seed verisi **kurgusal**dır; gerçek kişi PII yoktur.

## Mimari karar (kısa)

- **Tek uygulama + rol** (admin / participant) — ayrı native paket yok
- Sunucu tarafı erişim denetimi her kayıt için (`access.ts` + API)
- Efemeris: `EphemerisProvider` arayüzü; şu an Swiss Ephemeris adaptörü
- Desteklenmeyen yöntemler (Vedik, composite, progression…) **üretilmez**; `unavailable` işaretlenir
- Birleşik Batı+Vedik: yan yana / açıklamalı; kurallar karıştırılmaz

## Ne çalışır (iskelet seviyesi)

- TR/EN dil geçişi + locale tarih formatı
- Astrolog / katılımcı kabukları ve navigasyon
- Kişi CRUD (temel), listeler, ilişki bağları (erişim vermez)
- Gruplar + isteğe bağlı duvar gönderileri
- Davet oluşturma / kod ile katılma
- Özel mesaj vs grup tartışması ayrımı (rozet)
- Natal harita tekerleği + yerleşim tablosu (API veya demo)
- Sabit yıldız sağlayıcı yolu + ephemeris endpoint
- Gökyüzü / transit listesi (şimdilik çoğu demo etiketli)
- Katılımcı: yalnızca kendi / paylaşılan içerik (API filtreleri)

## Bilinçli eksikler (Antigravity için sıradaki adımlar)

1. **Gerçek auth** (OAuth / magic link / passkey) — demo parola hash’i üretim için değil
2. **Kalıcı DB** (Postgres vb.) — JSON dosya deposunu değiştir
3. **Vedik / ayanamsha** hesap bağlama (veya kalıcı unavailable)
4. **Gerçek transit taraması** (örnekleme + önbellek; sürekli polling yok)
5. Synastry aspekt matrisi, composite/progression yalnızca sağlayıcı desteklerse
6. Foto yükleme, hesap silme / bağlantı sonlandırma akışı
7. PWA / tek cihaz kurulumu (mağaza değil)
8. Görsel cila, boş/hata durumlarının zenginleştirilmesi, a11y geçişi
9. **Swiss Ephemeris lisans seçimi** (AGPL-3.0 veya Professional) dağıtımdan önce
10. `sefstars.txt` üretim ortamında EPHE_PATH içinde doğrulanmalı

## Açık entegrasyon / lisans

| Konu | Durum |
|------|--------|
| Swiss Ephemeris (`pyswisseph`) | Bağlı / lokal servis |
| Sabit yıldızlar (`sefstars.txt`) | Endpoint + indirme script; lisans dual |
| Nominatim geocode | Mevcut ephemeris servisinde |
| E-posta / push bildirim | Yok |
| Ödeme / mağaza | Bilinçli olarak yok |

## Güvenlik notları

- API anahtarlarını istemciye veya repoya koymayın
- Loglara doğum PII yazmayın
- Davet kodu tek başına güvenlik değildir; oturum + `access.ts` zorunlu
- Admin yalnızca `CENTER.astrologerEmail` hesabına

## Dosya haritası (hızlı)

```text
apps/web/src/app/center/           UI routes
apps/web/src/app/api/center/       BFF + authz
apps/web/src/lib/center/           domain
apps/web/src/components/center/    shell, chart wheel, forms
services/ephemeris/                Swiss Ephemeris + fixed stars
docs/ozlem-uysal-center-plan.md    ilk plan
docs/CENTER_HANDOFF.md             bu belge
```
