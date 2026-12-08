import { NextResponse } from "next/server";
import { canManageCenter, canViewPerson } from "@/lib/center/access";
import { getEphemerisProvider } from "@/lib/center/providers";
import { getSessionUser } from "@/lib/center/session";
import { readStore } from "@/lib/center/store";

export async function GET(req: Request) {
  const user = await getSessionUser();
  if (!user) return NextResponse.json({ error: "unauthorized" }, { status: 401 });

  const provider = getEphemerisProvider();
  const info = await provider.info();
  const { searchParams } = new URL(req.url);
  const range = searchParams.get("range") || "today";
  const personId = searchParams.get("personId");

  const now = new Date();
  const fromIso = now.toISOString();
  const to = new Date(now);
  to.setDate(to.getDate() + (range === "week" ? 7 : 1));
  const toIso = to.toISOString();

  const store = await readStore();
  const targets = personId
    ? store.people.filter((p) => p.id === personId)
    : canManageCenter(user)
      ? store.people.slice(0, 8)
      : store.people.filter((p) => p.id === user.personId);

  const influences = [];
  for (const person of targets) {
    if (!canViewPerson(user, person, store)) continue;
    const hits = await provider.scanTransits({
      natalPersonId: person.id,
      fromIso,
      toIso,
    });
    for (const hit of hits) {
      influences.push({
        ...hit,
        personId: person.id,
        personName: person.displayName,
      });
    }
  }

  return NextResponse.json({ info, range, influences });
}
