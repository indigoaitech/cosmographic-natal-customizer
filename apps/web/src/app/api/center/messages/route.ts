import { NextResponse } from "next/server";
import {
  canManageCenter,
  canViewThread,
  filterThreadsForUser,
} from "@/lib/center/access";
import { newId } from "@/lib/center/id";
import { getSessionUser } from "@/lib/center/session";
import { readStore, updateStore } from "@/lib/center/store";
import type { Message, MessageThread } from "@/lib/center/types";

export async function GET(req: Request) {
  const user = await getSessionUser();
  if (!user) return NextResponse.json({ error: "unauthorized" }, { status: 401 });
  const store = await readStore();
  const { searchParams } = new URL(req.url);
  const threadId = searchParams.get("threadId");
  const threads = filterThreadsForUser(user, store);

  if (threadId) {
    const thread = threads.find((t) => t.id === threadId);
    if (!thread) return NextResponse.json({ error: "forbidden" }, { status: 403 });
    const messages = store.messages
      .filter((m) => m.threadId === threadId)
      .sort((a, b) => a.createdAt.localeCompare(b.createdAt));
    return NextResponse.json({ thread, messages });
  }

  return NextResponse.json({ threads });
}

export async function POST(req: Request) {
  const user = await getSessionUser();
  if (!user) return NextResponse.json({ error: "unauthorized" }, { status: 401 });
  const body = (await req.json()) as {
    action?: string;
    threadId?: string;
    body?: string;
    kind?: Message["kind"];
    title?: string;
    participantUserId?: string;
    groupId?: string;
  };

  if (body.action === "create_direct" && body.participantUserId) {
    if (!canManageCenter(user) && body.participantUserId !== user.id) {
      // participants can only message astrologer — find astrologer
    }
    const store = await readStore();
    const astrologer = store.users.find((u) => u.role === "astrologer");
    const otherId = canManageCenter(user)
      ? body.participantUserId
      : astrologer?.id;
    if (!otherId) {
      return NextResponse.json({ error: "not_found" }, { status: 404 });
    }
    const existing = store.threads.find(
      (t) =>
        t.kind === "direct" &&
        t.participantUserIds.includes(user.id) &&
        t.participantUserIds.includes(otherId),
    );
    if (existing) return NextResponse.json({ thread: existing });
    const thread: MessageThread = {
      id: newId("thread"),
      kind: "direct",
      participantUserIds: [user.id, otherId],
      title: body.title || "Özel mesaj",
      updatedAt: new Date().toISOString(),
    };
    await updateStore((s) => {
      s.threads.push(thread);
    });
    return NextResponse.json({ thread });
  }

  if (!body.threadId || !body.body?.trim()) {
    return NextResponse.json({ error: "invalid" }, { status: 400 });
  }
  const store = await readStore();
  const thread = store.threads.find((t) => t.id === body.threadId);
  if (!thread || !canViewThread(user, thread, store)) {
    return NextResponse.json({ error: "forbidden" }, { status: 403 });
  }

  const message: Message = {
    id: newId("msg"),
    threadId: body.threadId,
    senderUserId: user.id,
    body: body.body.trim(),
    createdAt: new Date().toISOString(),
    kind: body.kind || "message",
  };
  await updateStore((s) => {
    s.messages.push(message);
    const t = s.threads.find((x) => x.id === body.threadId);
    if (t) t.updatedAt = message.createdAt;
  });
  return NextResponse.json({ message });
}
