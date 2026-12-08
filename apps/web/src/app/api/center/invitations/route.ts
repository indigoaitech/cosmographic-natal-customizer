import { NextRequest, NextResponse } from "next/server";

import { readSession } from "@/lib/center/session";
import {
  createInvitation,
  getUserById,
  listInvitations,
} from "@/lib/center/store";

export const runtime = "nodejs";

export async function GET() {
  const session = await readSession();
  if (!session) return NextResponse.json({ error: "UNAUTHORIZED" }, { status: 401 });
  const user = getUserById(session.userId);
  if (!user || user.role !== "astrologer") {
    return NextResponse.json({ error: "UNAUTHORIZED" }, { status: 403 });
  }
  return NextResponse.json({ invitations: listInvitations() });
}

export async function POST(req: NextRequest) {
  const session = await readSession();
  if (!session) return NextResponse.json({ error: "UNAUTHORIZED" }, { status: 401 });
  const user = getUserById(session.userId);
  if (!user || user.role !== "astrologer") {
    return NextResponse.json({ error: "UNAUTHORIZED" }, { status: 403 });
  }
  const body = await req.json().catch(() => ({}));
  const invitation = createInvitation({
    label: String(body.label || "Davet"),
    singleUse: Boolean(body.singleUse),
    expiresAt: body.expiresAt || null,
    requiresApproval: Boolean(body.requiresApproval),
    maxUses: body.maxUses == null ? null : Number(body.maxUses),
    personId: body.personId || null,
  });
  return NextResponse.json({ invitation }, { status: 201 });
}
