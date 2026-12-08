import { NextRequest, NextResponse } from "next/server";

import { readSession } from "@/lib/center/session";
import {
  createPerson,
  getUserById,
  listPeopleForAstrologer,
} from "@/lib/center/store";
import type { PersonRoleTag } from "@/lib/center/types";

export const runtime = "nodejs";

export async function GET() {
  const session = await readSession();
  if (!session) return NextResponse.json({ error: "UNAUTHORIZED" }, { status: 401 });
  const user = getUserById(session.userId);
  if (!user || user.role !== "astrologer") {
    return NextResponse.json({ error: "UNAUTHORIZED" }, { status: 403 });
  }
  return NextResponse.json({ people: listPeopleForAstrologer() });
}

export async function POST(req: NextRequest) {
  const session = await readSession();
  if (!session) return NextResponse.json({ error: "UNAUTHORIZED" }, { status: 401 });
  const user = getUserById(session.userId);
  if (!user || user.role !== "astrologer") {
    return NextResponse.json({ error: "UNAUTHORIZED" }, { status: 403 });
  }
  const body = await req.json().catch(() => ({}));
  const displayName = String(body.displayName || "").trim();
  if (!displayName) {
    return NextResponse.json({ error: "NAME_REQUIRED" }, { status: 400 });
  }
  const person = createPerson({
    displayName,
    birthDate: body.birthDate || null,
    birthTime: body.birthTime || null,
    birthCity: body.birthCity || null,
    birthCountry: body.birthCountry || null,
    timezone: body.timezone || null,
    birthTimeConfidence: body.birthTimeConfidence || null,
    birthTimeSource: body.birthTimeSource || null,
    notes: body.notes || null,
    eyeColor: body.eyeColor || null,
    hairColor: body.hairColor || null,
    roles: Array.isArray(body.roles)
      ? (body.roles as PersonRoleTag[])
      : ["client"],
  });
  return NextResponse.json({ person }, { status: 201 });
}
