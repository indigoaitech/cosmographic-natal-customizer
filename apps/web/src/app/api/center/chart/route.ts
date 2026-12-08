import { NextResponse } from "next/server";
import { canViewPerson } from "@/lib/center/access";
import { getEphemerisProvider } from "@/lib/center/providers";
import { getSessionUser } from "@/lib/center/session";
import { readStore } from "@/lib/center/store";
import type { ChartKind, ChartSystem } from "@/lib/center/types";

function splitPlace(place?: string): { city: string; country: string } {
  if (!place) return { city: "Istanbul", country: "Turkey" };
  const parts = place.split(",").map((p) => p.trim());
  if (parts.length >= 2) {
    return { city: parts[0], country: parts.slice(1).join(", ") };
  }
  return { city: place, country: "Turkey" };
}

export async function POST(req: Request) {
  const user = await getSessionUser();
  if (!user) return NextResponse.json({ error: "unauthorized" }, { status: 401 });

  const body = (await req.json()) as {
    personId: string;
    comparePersonId?: string;
    kind?: ChartKind;
    system?: ChartSystem;
    houseSystem?: string;
    zodiac?: "tropical" | "sidereal";
    ayanamsha?: string;
    includeFixedStars?: boolean;
  };

  const store = await readStore();
  const person = store.people.find((p) => p.id === body.personId);
  if (!person || !canViewPerson(user, person, store)) {
    return NextResponse.json({ error: "forbidden" }, { status: 403 });
  }

  // Shared access for participants: natal only unless shared
  if (user.role === "participant") {
    const share = store.sharedAccess.find(
      (s) => s.viewerUserId === user.id && s.personId === person.id,
    );
    const kind = body.kind || "natal";
    if (!share || !share.chartKinds.includes(kind)) {
      if (!(user.personId === person.id && kind === "natal")) {
        return NextResponse.json({ error: "forbidden" }, { status: 403 });
      }
    }
  }

  const kind = body.kind || "natal";
  const system = body.system || "western";
  const provider = getEphemerisProvider();
  const capability = provider.capabilityFor(kind, system);
  const info = await provider.info();

  if (kind === "composite" || kind === "progression" || kind === "solar_return") {
    return NextResponse.json({
      capability: "unavailable",
      info,
      message: "not_connected",
    });
  }

  if (system === "vedic" || system === "combined") {
    // Combined returns western + unavailable vedic panel metadata
    if (system === "vedic") {
      return NextResponse.json({
        capability: "unavailable",
        info,
        message: "vedic_not_connected",
        explanation:
          "Vedic / sidereal + ayanamsha calculation is not connected. No fabricated positions.",
      });
    }
  }

  if (!person.birthDate) {
    return NextResponse.json({ error: "missing_birth_data" }, { status: 400 });
  }

  const place = splitPlace(person.birthPlace);
  const natal = await provider.natal({
    dateOfBirth: person.birthDate,
    timeOfBirth: person.birthTime || "12:00",
    city: place.city,
    country: place.country,
    houseSystem: body.houseSystem || "P",
    zodiac: body.zodiac || "tropical",
    ayanamsha: body.ayanamsha,
  });

  if (!natal.ok) {
    return NextResponse.json({
      capability: natal.capability,
      info,
      message: natal.reason,
    });
  }

  let fixedStars = null;
  if (body.includeFixedStars !== false) {
    const stars = await provider.fixedStars({
      dateOfBirth: person.birthDate,
      timeOfBirth: person.birthTime || "12:00",
      city: place.city,
      country: place.country,
    });
    fixedStars = stars.ok
      ? { stars: stars.stars, demo: stars.demo }
      : { stars: [], demo: true, reason: stars.reason };
  }

  let synastry = null;
  if (kind === "synastry" && body.comparePersonId) {
    const other = store.people.find((p) => p.id === body.comparePersonId);
    if (!other || !canViewPerson(user, other, store) || !other.birthDate) {
      return NextResponse.json({ error: "compare_forbidden" }, { status: 403 });
    }
    const otherPlace = splitPlace(other.birthPlace);
    const otherNatal = await provider.natal({
      dateOfBirth: other.birthDate,
      timeOfBirth: other.birthTime || "12:00",
      city: otherPlace.city,
      country: otherPlace.country,
      houseSystem: body.houseSystem || "P",
    });
    if (otherNatal.ok) {
      synastry = {
        person: other,
        chart: otherNatal.chart,
        demo: otherNatal.demo,
      };
    }
  }

  return NextResponse.json({
    capability,
    info,
    demo: natal.demo,
    system,
    kind,
    person: {
      id: person.id,
      displayName: person.displayName,
      birthDate: person.birthDate,
      birthTime: person.birthTime,
      birthPlace: person.birthPlace,
      timezone: person.timezone,
    },
    chart: natal.chart,
    fixedStars,
    synastry,
    combined:
      system === "combined"
        ? {
            western: natal.chart,
            vedic: {
              capability: "unavailable" as const,
              message: "vedic_not_connected",
            },
            explanation:
              "Combined mode shows Western (connected) beside Vedic (not connected). Rules are not mixed.",
          }
        : null,
  });
}
