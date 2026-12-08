import { NextRequest, NextResponse } from "next/server";

import { readSession } from "@/lib/center/session";
import {
  getUserById,
  listMessagesForThread,
  listThreadsForActor,
  sendMessage,
} from "@/lib/center/store";

export const runtime = "nodejs";

export async function GET(req: NextRequest) {
  const session = await readSession();
  if (!session) return NextResponse.json({ error: "UNAUTHORIZED" }, { status: 401 });
  const user = getUserById(session.userId);
  if (!user) return NextResponse.json({ error: "UNAUTHORIZED" }, { status: 401 });
  const threads = listThreadsForActor(user);
  const threadId = req.nextUrl.searchParams.get("threadId");
  if (threadId) {
    return NextResponse.json({
      threads,
      messages: listMessagesForThread(threadId, user),
    });
  }
  return NextResponse.json({ threads });
}

export async function POST(req: NextRequest) {
  const session = await readSession();
  if (!session) return NextResponse.json({ error: "UNAUTHORIZED" }, { status: 401 });
  const user = getUserById(session.userId);
  if (!user) return NextResponse.json({ error: "UNAUTHORIZED" }, { status: 401 });
  const body = await req.json().catch(() => ({}));
  try {
    const result = sendMessage(user, {
      threadId: body.threadId,
      participantUserId: body.participantUserId,
      subject: body.subject,
      body: String(body.body || ""),
    });
    return NextResponse.json(result, { status: 201 });
  } catch (err) {
    const status = (err as { status?: number }).status || 400;
    return NextResponse.json({ error: (err as Error).message }, { status });
  }
}
