import { NextRequest, NextResponse } from "next/server";

import { readSession } from "@/lib/center/session";
import {
  createWallPost,
  getUserById,
  listGroupsForActor,
  listWallPosts,
} from "@/lib/center/store";
import type { WallPost } from "@/lib/center/types";

export const runtime = "nodejs";

export async function GET(req: NextRequest) {
  const session = await readSession();
  if (!session) return NextResponse.json({ error: "UNAUTHORIZED" }, { status: 401 });
  const user = getUserById(session.userId);
  if (!user) return NextResponse.json({ error: "UNAUTHORIZED" }, { status: 401 });
  const groups = listGroupsForActor(user);
  const groupId = req.nextUrl.searchParams.get("groupId");
  if (groupId) {
    return NextResponse.json({
      groups,
      posts: listWallPosts(groupId, user),
    });
  }
  return NextResponse.json({ groups });
}

export async function POST(req: NextRequest) {
  const session = await readSession();
  if (!session) return NextResponse.json({ error: "UNAUTHORIZED" }, { status: 401 });
  const user = getUserById(session.userId);
  if (!user) return NextResponse.json({ error: "UNAUTHORIZED" }, { status: 401 });
  const body = await req.json().catch(() => ({}));
  try {
    const post = createWallPost(user, {
      groupId: String(body.groupId),
      title: String(body.title || ""),
      body: String(body.body || ""),
      kind: (body.kind || "announcement") as WallPost["kind"],
    });
    return NextResponse.json({ post }, { status: 201 });
  } catch (err) {
    const status = (err as { status?: number }).status || 400;
    return NextResponse.json({ error: (err as Error).message }, { status });
  }
}
