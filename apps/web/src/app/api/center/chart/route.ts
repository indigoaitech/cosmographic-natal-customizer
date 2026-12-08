import { NextRequest, NextResponse } from "next/server";

import { fetchNatalChart, fetchSkyChart } from "@/lib/center/ephemeris";
import { readSession } from "@/lib/center/session";
import {
  getDefaultChartPrefs,
  getPersonForActor,
  getUserById,
} from "@/lib/center/store";

export const runtime = "nodejs";

export async function POST(req: NextRequest) {
  const session = await readSession();
  if (!session) return NextResponse.json({ error: "UNAUTHORIZED" }, { status: 401 });
  const user = getUserById(session.userId);
  if (!user) return NextResponse.json({ error: "UNAUTHORIZED" }, { status: 401 });

  const body = await req.json().catch(() => ({}));
  const personId = String(body.personId || "");
  const person = getPersonForActor(personId, user);
  if (!person) {
    return NextResponse.json({ error: "NOT_FOUND" }, { status: 404 });
  }
  if (!person.birthDate || !person.birthTime || !person.birthCity || !person.birthCountry) {
    return NextResponse.json(
      { error: "INCOMPLETE_BIRTH_DATA" },
      { status: 422 },
    );
  }

  const prefs = getDefaultChartPrefs(personId);
  const mode = String(body.mode || "western_natal");
  const houseSystem = String(body.houseSystem || prefs.houseSystem || "P");

  if (mode === "transits") {
    const today = new Date();
    const date = String(
      body.date ||
        `${today.getUTCFullYear()}-${String(today.getUTCMonth() + 1).padStart(2, "0")}-${String(today.getUTCDate()).padStart(2, "0")}`,
    );
    const { chart, source } = await fetchSkyChart({
      date,
      time: body.time || "12:00",
      location: { city: person.birthCity, country: person.birthCountry },
      houseSystem,
      includeFixedStars: Boolean(body.includeFixedStars ?? prefs.showFixedStars),
    });
    return NextResponse.json({
      chart,
      source,
      mode,
      prefs,
      audit: {
        zodiac: chart.meta.zodiac || "tropical",
        ayanamsha: chart.meta.ayanamsha ?? null,
        houseSystem: chart.meta.houseSystem,
        calculationMethod: chart.meta.calculationMethod,
        timezone: chart.meta.timezone,
        coordinates: { lat: chart.meta.lat, lon: chart.meta.lon },
      },
    });
  }

  const zodiac =
    mode === "vedic_natal" || body.zodiac === "sidereal"
      ? "sidereal"
      : ((body.zodiac || prefs.zodiac) as "tropical" | "sidereal");

  const { chart, source } = await fetchNatalChart({
    dateOfBirth: person.birthDate,
    timeOfBirth: person.birthTime,
    location: {
      city: person.birthCity,
      country: person.birthCountry,
    },
    houseSystem,
    zodiac,
    ayanamsha: body.ayanamsha || prefs.ayanamsha || "lahiri",
    includeFixedStars: Boolean(body.includeFixedStars ?? prefs.showFixedStars),
  });

  return NextResponse.json({
    chart,
    source,
    mode,
    prefs,
    combinedNote:
      mode === "combined_western_vedic"
        ? "combined_side_by_side"
        : undefined,
    audit: {
      zodiac: chart.meta.zodiac || zodiac,
      ayanamsha: chart.meta.ayanamsha ?? null,
      houseSystem: chart.meta.houseSystem,
      calculationMethod: chart.meta.calculationMethod,
      timezone: chart.meta.timezone,
      coordinates: { lat: chart.meta.lat, lon: chart.meta.lon },
    },
  });
}
