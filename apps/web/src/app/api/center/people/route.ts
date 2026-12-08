import { NextResponse } from "next/server";
import {
  canEditPerson,
  canManageCenter,
  canViewPerson,
  filterPeopleForUser,
} from "@/lib/center/access";
import { newId } from "@/lib/center/id";
import { getSessionUser } from "@/lib/center/session";
import { readStore, updateStore } from "@/lib/center/store";
import type { PersonProfile, PersonRole, RelationshipType } from "@/lib/center/types";

export async function GET(req: Request) {
  const user = await getSessionUser();
  if (!user) return NextResponse.json({ error: "unauthorized" }, { status: 401 });
  const store = await readStore();
  const { searchParams } = new URL(req.url);
  const id = searchParams.get("id");
  if (id) {
    const person = store.people.find((p) => p.id === id);
    if (!person || !canViewPerson(user, person, store)) {
      return NextResponse.json({ error: "forbidden" }, { status: 403 });
    }
    const links = store.links.filter(
      (l) => l.fromPersonId === id || l.toPersonId === id,
    );
    return NextResponse.json({ person, links, lists: store.lists });
  }
  const q = (searchParams.get("q") || "").toLowerCase();
  const listId = searchParams.get("listId");
  let people = filterPeopleForUser(user, store);
  if (listId) people = people.filter((p) => p.listIds.includes(listId));
  if (q) people = people.filter((p) => p.displayName.toLowerCase().includes(q));
  return NextResponse.json({
    people,
    lists: canManageCenter(user) ? store.lists : store.lists.filter((l) =>
      people.some((p) => p.listIds.includes(l.id)),
    ),
    links: canManageCenter(user)
      ? store.links
      : store.links.filter((l) =>
          people.some((p) => p.id === l.fromPersonId || p.id === l.toPersonId),
        ),
  });
}

export async function POST(req: Request) {
  const user = await getSessionUser();
  if (!user || !canManageCenter(user)) {
    return NextResponse.json({ error: "forbidden" }, { status: 403 });
  }
  const body = (await req.json()) as Partial<PersonProfile> & {
    action?: string;
    link?: {
      fromPersonId: string;
      toPersonId: string;
      relationship: RelationshipType;
      note?: string;
    };
  };

  if (body.action === "link" && body.link) {
    const link = {
      id: newId("link"),
      ...body.link,
    };
    await updateStore((s) => {
      s.links.push(link);
    });
    return NextResponse.json({ link });
  }

  const now = new Date().toISOString();
  const person: PersonProfile = {
    id: newId("person"),
    displayName: String(body.displayName || "").trim() || "Adsız",
    photoUrl: body.photoUrl,
    birthDate: body.birthDate,
    birthTime: body.birthTime,
    birthPlace: body.birthPlace,
    timezone: body.timezone || "Europe/Istanbul",
    birthTimeConfidence: body.birthTimeConfidence,
    birthTimeSource: body.birthTimeSource,
    notes: body.notes,
    eyeColor: body.eyeColor,
    hairColor: body.hairColor,
    roles: (body.roles as PersonRole[]) || ["client"],
    listIds: body.listIds || [],
    groupIds: body.groupIds || [],
    createdAt: now,
    updatedAt: now,
  };
  await updateStore((s) => {
    s.people.push(person);
  });
  return NextResponse.json({ person });
}

export async function PATCH(req: Request) {
  const user = await getSessionUser();
  if (!user) return NextResponse.json({ error: "unauthorized" }, { status: 401 });
  const body = (await req.json()) as Partial<PersonProfile> & { id: string };
  const store = await readStore();
  const person = store.people.find((p) => p.id === body.id);
  if (!person || !canEditPerson(user, person)) {
    return NextResponse.json({ error: "forbidden" }, { status: 403 });
  }
  // Participants may only edit limited own fields
  const allowAll = canManageCenter(user);
  await updateStore((s) => {
    const p = s.people.find((x) => x.id === body.id);
    if (!p) return;
    if (body.displayName) p.displayName = body.displayName;
    if (allowAll) {
      Object.assign(p, {
        birthDate: body.birthDate ?? p.birthDate,
        birthTime: body.birthTime ?? p.birthTime,
        birthPlace: body.birthPlace ?? p.birthPlace,
        timezone: body.timezone ?? p.timezone,
        birthTimeConfidence: body.birthTimeConfidence ?? p.birthTimeConfidence,
        birthTimeSource: body.birthTimeSource ?? p.birthTimeSource,
        notes: body.notes ?? p.notes,
        eyeColor: body.eyeColor ?? p.eyeColor,
        hairColor: body.hairColor ?? p.hairColor,
        roles: body.roles ?? p.roles,
        listIds: body.listIds ?? p.listIds,
        groupIds: body.groupIds ?? p.groupIds,
      });
    }
    p.updatedAt = new Date().toISOString();
  });
  const updated = (await readStore()).people.find((p) => p.id === body.id);
  return NextResponse.json({ person: updated });
}
