import type { ChartPayload } from "@/lib/chart/types";
import { fetchWithTimeout } from "@/lib/http/fetchWithTimeout";

import { DEFAULT_FIXED_STARS } from "./chart-models";

const EPHEMERIS_API_URL =
  process.env.EPHEMERIS_API_URL?.replace(/\/$/, "") || "http://localhost:8000";

export type ChartRequestBody = {
  dateOfBirth: string;
  timeOfBirth: string;
  location: { city: string; country: string; query?: string };
  houseSystem?: string;
  zodiac?: "tropical" | "sidereal";
  ayanamsha?: string | null;
  includeFixedStars?: boolean;
  fixedStars?: string[];
};

export async function fetchNatalChart(
  body: ChartRequestBody,
): Promise<{ chart: ChartPayload; source: "live" | "offline" }> {
  try {
    const upstream = await fetchWithTimeout(`${EPHEMERIS_API_URL}/v1/natal-chart`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        Accept: "application/json",
      },
      body: JSON.stringify({
        ...body,
        includeFixedStars: body.includeFixedStars ?? true,
        fixedStars: body.fixedStars ?? DEFAULT_FIXED_STARS,
      }),
      cache: "no-store",
    });
    if (!upstream.ok) {
      throw new Error(`ephemeris ${upstream.status}`);
    }
    const chart = (await upstream.json()) as ChartPayload;
    return { chart, source: "live" };
  } catch {
    return { chart: sampleChart(body), source: "offline" };
  }
}

export async function fetchSkyChart(input: {
  date: string;
  time?: string;
  location: { city: string; country: string };
  houseSystem?: string;
  includeFixedStars?: boolean;
}): Promise<{ chart: ChartPayload; source: "live" | "offline" }> {
  try {
    const upstream = await fetchWithTimeout(`${EPHEMERIS_API_URL}/v1/sky`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        Accept: "application/json",
      },
      body: JSON.stringify({
        date: input.date,
        time: input.time || "12:00",
        location: input.location,
        houseSystem: input.houseSystem || "P",
        includeFixedStars: input.includeFixedStars ?? false,
        fixedStars: DEFAULT_FIXED_STARS,
      }),
      cache: "no-store",
    });
    if (!upstream.ok) throw new Error(`sky ${upstream.status}`);
    return { chart: (await upstream.json()) as ChartPayload, source: "live" };
  } catch {
    return {
      chart: sampleChart({
        dateOfBirth: input.date,
        timeOfBirth: input.time || "12:00",
        location: input.location,
        houseSystem: input.houseSystem,
      }),
      source: "offline",
    };
  }
}

/** Clearly labeled offline fallback — fictional geometry, not a real chart. */
function sampleChart(body: ChartRequestBody): ChartPayload {
  const signs = [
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
  ];
  const ids = [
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
  ];
  const planets = ids.map((id, i) => {
    const lon = (i * 28 + 12) % 360;
    const sign = signs[Math.floor(lon / 30)];
    return {
      id,
      name: id[0]!.toUpperCase() + id.slice(1),
      lon,
      lat: 0,
      speed: 0.5,
      sign,
      signDegree: lon % 30,
      house: (i % 12) + 1,
      retrograde: false,
    };
  });
  return {
    meta: {
      utc: `${body.dateOfBirth}T${body.timeOfBirth}:00Z`,
      lat: 41.0,
      lon: 29.0,
      timezone: "Europe/Istanbul",
      utcOffsetHours: 3,
      julianDay: 0,
      houseSystem: body.houseSystem || "P",
      placeLabel: `${body.location.city}, ${body.location.country}`,
      zodiac: body.zodiac || "tropical",
      ayanamsha: body.ayanamsha ?? null,
      calculationMethod: "offline_sample_not_ephemeris",
    },
    planets,
    houses: Array.from({ length: 12 }, (_, i) => ({
      house: i + 1,
      cusp: i * 30,
      sign: signs[i]!,
    })),
    angles: { asc: 0, mc: 90, dsc: 180, ic: 270 },
    aspects: [],
    fixedStars: [],
    interpretations: [],
  };
}
