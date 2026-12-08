# Özlem Uysal Private Astrology Center

Private digital workspace for Astrologer Özlem Uysal (invited clients, students, close contacts). Not a multi-astrologer SaaS product.

## App packaging decision

**One Next.js app with role-based experiences** (`/center/admin` vs `/center/app`).

Reasons: existing chart/ephemeris stack already lives here; one deploy surface; shared TypeScript contracts; simpler privacy reviews than two packages. Cosmographi natal customizer remains at `/`.

## Ephemeris provider (verified)

| Item | Fact |
|------|------|
| Product | Swiss Ephemeris (Astrodienst), Python binding `pyswisseph` |
| API | Local FastAPI `services/ephemeris` — `/v1/natal-chart`, `/v1/sky` |
| Fixed stars | `sefstars.txt` + `swe_fixstar` (~800 stars); download via `scripts/download_ephe.sh` |
| License | Dual: AGPL-3.0 **or** Swiss Ephemeris Professional (CHF 700 / 6 years) |
| Quotas | None (self-hosted CPU/disk); Nominatim geocode has rate limits |

Owner must choose AGPL vs Professional before any public or distributed service.

## Still needs configuration

- `CENTER_ASTROLOGER_EMAIL` / `CENTER_ASTROLOGER_PASSWORD` / `CENTER_SESSION_SECRET`
- `EPHEMERIS_API_URL` + ephemeris files including `sefstars.txt`
- License choice for Swiss Ephemeris
- Production auth (OAuth/email) and hosted DB if demo JSON/`/tmp` store is insufficient
- Composite / progressions / solar return marked unavailable until implemented
- Synastry UI partial; Vedic/combined are side-by-side sidereal panels, not a mixed rule engine
