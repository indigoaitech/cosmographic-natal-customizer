import { NextRequest, NextResponse } from "next/server";

import { readSession } from "@/lib/center/session";
import {
  createLink,
  getPersonForActor,
  getUserById,
  listLinks,
  updatePerson,
} from "@/lib/center/store";
import type { RelationshipType } from "@/lib/center/types";

export const runtime = "nodejs";

type Ctx = { params: Promise<{ id: string }> };

export async function GET(_req: NextRequest, ctx: Ctx) {
  const { id } = await ctx.params;
  const session = await readSession();
  if (!session) return NextResponse.json({ error: "UNAUTHORIZED" }, { status: 401 });
  const user = getUserById(session.userId);
  if (!user) return NextResponse.json({ error: "UNAUTHORIZED" }, { status: 401 });
  const person = getPersonForActor(id, user);
  if (!person) return NextResponse.json({ error: "NOT_FOUND" }, { status: 404 });
  const links =
    user.role === "astrologer" ? listLinks(id) : [];
  return NextResponse.json({ person, links });
}

export async function PATCH(req: NextRequest, ctx: Ctx) {
  const { id } = await ctx.params;
  const session = await readSession();
  if (!session) return NextResponse.json({ error: "UNAUTHORIZED" }, { status: 401 });
  const user = getUserById(session.userId);
  if (!user || user.role !== "astrologer") {
    return NextResponse.json({ error: "UNAUTHORIZED" }, { status: 403 });
  }
  const body = await req.json().catch(() => ({}));
  const person = updatePerson(id, body);
  if (!person) return NextResponse.json({ error: "NOT_FOUND" }, { status: 404 });
  return NextResponse.json({ person });
}

export async function POST(req: NextRequest, ctx: Ctx) {
  const { id } = await ctx.params;
  const session = await readSession();
  if (!session) return NextResponse.json({ error: "UNAUTHORIZED" }, { status: 401 });
  const user = getUserById(session.userId);
  if (!user || user.role !== "astrologer") {
    return NextResponse.json({ error: "UNAUTHORIZED" }, { status: 403 });
  }
  const body = await req.json().catch(() => ({}));
  if (body.action !== "link") {
    return NextResponse.json({ error: "UNKNOWN_ACTION" }, { status: 400 });
  }
  const link = createLink({
    fromPersonId: id,
    toPersonId: String(body.toPersonId),
    relationship: body.relationship as RelationshipType,
    note: body.note,
  });
  return NextResponse.json({ link }, { status: 201 });
}
