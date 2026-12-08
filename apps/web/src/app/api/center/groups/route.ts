import { NextResponse } from "next/server";
import {
  canManageCenter,
  canViewGroup,
  canViewPost,
  filterGroupsForUser,
} from "@/lib/center/access";
import { newId } from "@/lib/center/id";
import { getSessionUser } from "@/lib/center/session";
import { readStore, updateStore } from "@/lib/center/store";
import type { Group, WallPost } from "@/lib/center/types";

export async function GET(req: Request) {
  const user = await getSessionUser();
  if (!user) return NextResponse.json({ error: "unauthorized" }, { status: 401 });
  const store = await readStore();
  const { searchParams } = new URL(req.url);
  const id = searchParams.get("id");
  if (id) {
    const group = store.groups.find((g) => g.id === id);
    if (!group || !canViewGroup(user, group)) {
      return NextResponse.json({ error: "forbidden" }, { status: 403 });
    }
    const posts = store.posts
      .filter((p) => p.groupId === id && canViewPost(user, p, store))
      .sort((a, b) => b.createdAt.localeCompare(a.createdAt));
    return NextResponse.json({ group, posts });
  }
  return NextResponse.json({ groups: filterGroupsForUser(user, store) });
}

export async function POST(req: Request) {
  const user = await getSessionUser();
  if (!user || !canManageCenter(user)) {
    return NextResponse.json({ error: "forbidden" }, { status: 403 });
  }
  const body = (await req.json()) as Partial<Group> & {
    action?: string;
    post?: Partial<WallPost>;
  };

  if (body.action === "post" && body.post?.groupId) {
    const store = await readStore();
    const group = store.groups.find((g) => g.id === body.post!.groupId);
    if (!group) return NextResponse.json({ error: "not_found" }, { status: 404 });
    const post: WallPost = {
      id: newId("post"),
      groupId: body.post.groupId,
      authorUserId: user.id,
      title: String(body.post.title || ""),
      body: String(body.post.body || ""),
      kind: body.post.kind || "announcement",
      createdAt: new Date().toISOString(),
    };
    await updateStore((s) => {
      s.posts.push(post);
    });
    return NextResponse.json({ post });
  }

  const group: Group = {
    id: newId("group"),
    name: String(body.name || "Grup").trim(),
    kind: body.kind || "custom",
    description: body.description,
    wallEnabled: Boolean(body.wallEnabled),
    memberPersonIds: body.memberPersonIds || [],
  };
  await updateStore((s) => {
    s.groups.push(group);
  });
  return NextResponse.json({ group });
}

export async function PATCH(req: Request) {
  const user = await getSessionUser();
  if (!user || !canManageCenter(user)) {
    return NextResponse.json({ error: "forbidden" }, { status: 403 });
  }
  const body = (await req.json()) as Partial<Group> & { id: string };
  await updateStore((s) => {
    const g = s.groups.find((x) => x.id === body.id);
    if (!g) return;
    if (body.name) g.name = body.name;
    if (body.description !== undefined) g.description = body.description;
    if (body.wallEnabled !== undefined) g.wallEnabled = body.wallEnabled;
    if (body.memberPersonIds) g.memberPersonIds = body.memberPersonIds;
  });
  const group = (await readStore()).groups.find((g) => g.id === body.id);
  return NextResponse.json({ group });
}
