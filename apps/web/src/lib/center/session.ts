import { cookies } from "next/headers";
import { CENTER, type CenterLocale } from "./config";
import { newId } from "./id";
import { readStore, updateStore } from "./store";
import type { CenterUser } from "./types";

const SESSION_TTL_MS = 1000 * 60 * 60 * 24 * 14;

export async function getLocale(): Promise<CenterLocale> {
  const jar = await cookies();
  const v = jar.get(CENTER.localeCookie)?.value;
  if (v === "en" || v === "tr") return v;
  return CENTER.defaultLocale;
}

export async function setLocaleCookie(locale: CenterLocale) {
  const jar = await cookies();
  jar.set(CENTER.localeCookie, locale, {
    httpOnly: false,
    sameSite: "lax",
    path: "/center",
    maxAge: 60 * 60 * 24 * 365,
  });
}

export async function createSession(userId: string): Promise<string> {
  const id = newId("sess");
  const now = Date.now();
  await updateStore((store) => {
    store.sessions = store.sessions.filter(
      (s) => new Date(s.expiresAt).getTime() > now,
    );
    store.sessions.push({
      id,
      userId,
      createdAt: new Date(now).toISOString(),
      expiresAt: new Date(now + SESSION_TTL_MS).toISOString(),
    });
  });
  const jar = await cookies();
  jar.set(CENTER.sessionCookie, id, {
    httpOnly: true,
    sameSite: "lax",
    path: "/",
    maxAge: SESSION_TTL_MS / 1000,
    secure: process.env.NODE_ENV === "production",
  });
  return id;
}

export async function destroySession(): Promise<void> {
  const jar = await cookies();
  const sid = jar.get(CENTER.sessionCookie)?.value;
  if (sid) {
    await updateStore((store) => {
      store.sessions = store.sessions.filter((s) => s.id !== sid);
    });
  }
  jar.delete(CENTER.sessionCookie);
}

export async function getSessionUser(): Promise<CenterUser | null> {
  const jar = await cookies();
  const sid = jar.get(CENTER.sessionCookie)?.value;
  if (!sid) return null;
  const store = await readStore();
  const session = store.sessions.find((s) => s.id === sid);
  if (!session) return null;
  if (new Date(session.expiresAt).getTime() < Date.now()) {
    await updateStore((s) => {
      s.sessions = s.sessions.filter((x) => x.id !== sid);
    });
    return null;
  }
  return store.users.find((u) => u.id === session.userId) ?? null;
}
