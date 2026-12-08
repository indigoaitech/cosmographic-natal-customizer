import { NextRequest, NextResponse } from "next/server";

import { readSession } from "@/lib/center/session";
import {
  getDefaultChartPrefs,
  getUserById,
  saveChartPrefs,
} from "@/lib/center/store";
import type { ChartPreference } from "@/lib/center/types";

export const runtime = "nodejs";

export async function GET(req: NextRequest) {
  const session = await readSession();
  if (!session) return NextResponse.json({ error: "UNAUTHORIZED" }, { status: 401 });
  const user = getUserById(session.userId);
  if (!user || user.role !== "astrologer") {
    return NextResponse.json({ error: "UNAUTHORIZED" }, { status: 403 });
  }
  const personId = req.nextUrl.searchParams.get("personId");
  return NextResponse.json({
    prefs: getDefaultChartPrefs(personId),
  });
}

export async function PUT(req: NextRequest) {
  const session = await readSession();
  if (!session) return NextResponse.json({ error: "UNAUTHORIZED" }, { status: 401 });
  const user = getUserById(session.userId);
  if (!user || user.role !== "astrologer") {
    return NextResponse.json({ error: "UNAUTHORIZED" }, { status: 403 });
  }
  const body = (await req.json().catch(() => ({}))) as ChartPreference;
  const prefs = saveChartPrefs({
    personId: body.personId ?? null,
    visibleBodies: body.visibleBodies || [],
    showAspects: Boolean(body.showAspects),
    showFixedStars: Boolean(body.showFixedStars),
    houseSystem: body.houseSystem || "P",
    zodiac: body.zodiac || "tropical",
    ayanamsha: body.ayanamsha ?? null,
  });
  return NextResponse.json({ prefs });
}
