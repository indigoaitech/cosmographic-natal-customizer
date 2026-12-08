import { NextResponse } from "next/server";

import { readSession } from "@/lib/center/session";
import { getUserById, listLists } from "@/lib/center/store";

export const runtime = "nodejs";

export async function GET() {
  const session = await readSession();
  if (!session) return NextResponse.json({ error: "UNAUTHORIZED" }, { status: 401 });
  const user = getUserById(session.userId);
  if (!user || user.role !== "astrologer") {
    return NextResponse.json({ error: "UNAUTHORIZED" }, { status: 403 });
  }
  return NextResponse.json({ lists: listLists() });
}
