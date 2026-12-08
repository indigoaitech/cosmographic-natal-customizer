import { NextResponse } from "next/server";
import { canManageCenter } from "@/lib/center/access";
import { newId } from "@/lib/center/id";
import { getSessionUser } from "@/lib/center/session";
import { readStore, updateStore } from "@/lib/center/store";
import type { PersonList } from "@/lib/center/types";

export async function GET() {
  const user = await getSessionUser();
  if (!user) return NextResponse.json({ error: "unauthorized" }, { status: 401 });
  if (!canManageCenter(user)) {
    return NextResponse.json({ error: "forbidden" }, { status: 403 });
  }
  const store = await readStore();
  return NextResponse.json({ lists: store.lists });
}

export async function POST(req: Request) {
  const user = await getSessionUser();
  if (!user || !canManageCenter(user)) {
    return NextResponse.json({ error: "forbidden" }, { status: 403 });
  }
  const body = (await req.json()) as Partial<PersonList>;
  const list: PersonList = {
    id: newId("list"),
    name: String(body.name || "Liste").trim(),
    kind: body.kind || "custom",
    description: body.description,
  };
  await updateStore((s) => {
    s.lists.push(list);
  });
  return NextResponse.json({ list });
}
