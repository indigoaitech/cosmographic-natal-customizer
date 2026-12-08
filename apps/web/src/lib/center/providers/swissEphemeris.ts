/**
 * Ephemeris provider adapter.
 * Product: Swiss Ephemeris (Astrodienst) via services/ephemeris (pyswisseph).
 * License: AGPL-3.0 or Swiss Ephemeris Professional — must be chosen before distribution.
 */
import type { ChartPayload } from "@/lib/chart/types";
import type {
  ChartCapability,
  ChartKind,
  ChartSystem,
} from "../types";
import type {
  EphemerisProvider,
  EphemerisProviderInfo,
  FixedStarPosition,
  NatalChartInput,
  TransitHit,
  TransitScanInput,
} from "./types";

const SIGNS = [
  "Aries",
  "Taurus",
  "Gemini",
  "Cancer",
  "Leo",
  "Virgo",
  "Libra",
  "Scorpio",
  "Sagittarius",
  "Capricorn",
  "Aquarius",
  "Pisces",
] as const;

const DEFAULT_STARS = [
  "Aldebaran",
  "Regulus",
  "Spica",
  "Antares",
  "Fomalhaut",
  "Sirius",
  "Vega",
];

function baseUrl(): string {
  return (
    process.env.EPHEMERIS_API_URL ||
    process.env.NEXT_PUBLIC_EPHEMERIS_API_URL ||
    "http://127.0.0.1:8000"
  ).replace(/\/$/, "");
}

async function healthOk(): Promise<boolean> {
  try {
    const res = await fetch(`${baseUrl()}/v1/health`, {
      signal: AbortSignal.timeout(2500),
      cache: "no-store",
    });
    return res.ok;
  } catch {
    return false;
  }
}

function lonToSign(lon: number): { sign: string; signDegree: number } {
  const n = ((lon % 360) + 360) % 360;
  return { sign: SIGNS[Math.floor(n / 30) % 12], signDegree: n % 30 };
}

function demoChart(input: NatalChartInput): ChartPayload {
  const base = 120;
  const bodies = [
    "sun",
    "moon",
    "mercury",
    "venus",
    "mars",
    "jupiter",
    "saturn",
    "uranus",
    "neptune",
    "pluto",
    "true_node",
  ];
  return {
    meta: {
      utc: `${input.dateOfBirth}T${input.timeOfBirth || "12:00"}:00Z`,
      lat: 41.0082,
      lon: 28.9784,
      timezone: "Europe/Istanbul",
      utcOffsetHours: 3,
      julianDay: 2451545,
      houseSystem: input.houseSystem || "P",
      placeLabel: `${input.city}, ${input.country}`,
    },
    planets: bodies.map((id, i) => {
      const lon = (base + i * 27.3) % 360;
      const { sign, signDegree } = lonToSign(lon);
      return {
        id,
        name: id.replace("_", " "),
        lon,
        lat: 0,
        speed: id === "mercury" ? -0.1 : 0.5,
        sign,
        signDegree,
        house: (i % 12) + 1,
        retrograde: id === "mercury",
      };
    }),
    houses: Array.from({ length: 12 }, (_, i) => {
      const cusp = (i * 30 + 15) % 360;
      const { sign } = lonToSign(cusp);
      return { house: i + 1, cusp, sign };
    }),
    angles: { asc: 15, mc: 105, dsc: 195, ic: 285 },
    aspects: [
      {
        a: "sun",
        b: "moon",
        type: "trine",
        angle: 120,
        orb: 1.2,
        applying: true,
      },
    ],
  };
}

function demoStars(): FixedStarPosition[] {
  return DEFAULT_STARS.map((name, i) => {
    const lon = (45 + i * 40) % 360;
    const { sign, signDegree } = lonToSign(lon);
    return {
      id: name.toLowerCase(),
      name,
      lon,
      lat: 0,
      sign,
      signDegree,
      magnitude: 1 + i * 0.2,
    };
  });
}

export const swissEphemerisProvider: EphemerisProvider = {
  async info(): Promise<EphemerisProviderInfo> {
    const connected = await healthOk();
    return {
      productName: "Swiss Ephemeris",
      packageName: "pyswisseph (services/ephemeris)",
      licenseNote:
        "Dual license: AGPL-3.0 or Swiss Ephemeris Professional License. Choose before distribution. Fixed stars require sefstars.txt.",
      connected,
      supports: {
        natalTropical: connected ? "available" : "partial",
        natalSidereal: "unavailable",
        transits: connected ? "partial" : "partial",
        synastry: "partial",
        composite: "unavailable",
        progression: "unavailable",
        solarReturn: "unavailable",
        fixedStars: connected ? "partial" : "partial",
        asteroids: connected ? "partial" : "unavailable",
      },
    };
  },

  capabilityFor(kind: ChartKind, system: ChartSystem): ChartCapability {
    if (system === "vedic" || system === "combined") {
      if (kind === "natal") return "unavailable";
    }
    if (kind === "natal") return "available";
    if (kind === "transit" || kind === "synastry" || kind === "family_link")
      return "partial";
    return "unavailable";
  },

  async natal(input) {
    if (input.zodiac === "sidereal") {
      return {
        ok: false,
        reason: "Sidereal / ayanamsha natal not connected yet",
        capability: "unavailable",
      };
    }
    const connected = await healthOk();
    if (!connected) {
      return { ok: true, chart: demoChart(input), demo: true };
    }
    try {
      const res = await fetch(`${baseUrl()}/v1/natal-chart`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          dateOfBirth: input.dateOfBirth,
          timeOfBirth: input.timeOfBirth || "12:00",
          location: { city: input.city, country: input.country },
          houseSystem: input.houseSystem || "P",
        }),
        signal: AbortSignal.timeout(15000),
        cache: "no-store",
      });
      if (!res.ok) {
        return { ok: true, chart: demoChart(input), demo: true };
      }
      const chart = (await res.json()) as ChartPayload;
      return { ok: true, chart, demo: false };
    } catch {
      return { ok: true, chart: demoChart(input), demo: true };
    }
  },

  async fixedStars(input) {
    const connected = await healthOk();
    // Prefer dedicated endpoint when present; otherwise labeled demo.
    if (connected) {
      try {
        const res = await fetch(`${baseUrl()}/v1/fixed-stars`, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({
            dateOfBirth: input.dateOfBirth,
            timeOfBirth: input.timeOfBirth || "12:00",
            location: { city: input.city, country: input.country },
            stars: input.stars || DEFAULT_STARS,
          }),
          signal: AbortSignal.timeout(15000),
          cache: "no-store",
        });
        if (res.ok) {
          const data = (await res.json()) as { stars: FixedStarPosition[] };
          return { ok: true, stars: data.stars, demo: false };
        }
      } catch {
        /* fall through to demo */
      }
    }
    return {
      ok: true,
      stars: demoStars(),
      demo: true,
    };
  },

  async scanTransits(_input: TransitScanInput): Promise<TransitHit[]> {
    // Real transit scan needs continuous ephemeris sampling — not wired yet.
    const day = new Date();
    return [
      {
        id: "demo_transit_1",
        at: day.toISOString(),
        transitBody: "Jupiter",
        natalPoint: "Sun",
        aspect: "trine",
        orb: 1.4,
        reason: "Genişleme teması — yorum aracı çıktısı; kesinlik iddiası yok.",
        demo: true,
      },
      {
        id: "demo_transit_2",
        at: new Date(day.getTime() + 86400000 * 2).toISOString(),
        transitBody: "Mars",
        natalPoint: "Moon",
        aspect: "square",
        orb: 0.8,
        reason: "Duygusal tempo artışı — astrolojik yorum, garanti değil.",
        demo: true,
      },
    ];
  },
};
