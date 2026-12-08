import { createHmac, timingSafeEqual } from "node:crypto";
import { cookies } from "next/headers";

import {
  centerConfig,
  getSessionSecret,
  type Locale,
} from "./config";
import type { Role, SessionPayload } from "./types";

function b64url(input: string | Buffer): string {
  return Buffer.from(input)
    .toString("base64")
    .replace(/=/g, "")
    .replace(/\+/g, "-")
    .replace(/\//g, "_");
}

function fromB64url(input: string): Buffer {
  const pad = input.length % 4 === 0 ? "" : "=".repeat(4 - (input.length % 4));
  const normalized = input.replace(/-/g, "+").replace(/_/g, "/") + pad;
  return Buffer.from(normalized, "base64");
}

export function signSession(payload: Omit<SessionPayload, "exp">): string {
  const exp =
    Math.floor(Date.now() / 1000) +
    centerConfig.sessionTtlDays * 24 * 60 * 60;
  const body: SessionPayload = { ...payload, exp };
  const data = b64url(JSON.stringify(body));
  const sig = createHmac("sha256", getSessionSecret())
    .update(data)
    .digest("base64url");
  return `${data}.${sig}`;
}

export function verifySession(token: string | undefined | null): SessionPayload | null {
  if (!token) return null;
  const [data, sig] = token.split(".");
  if (!data || !sig) return null;
  const expected = createHmac("sha256", getSessionSecret())
    .update(data)
    .digest("base64url");
  try {
    const a = Buffer.from(sig);
    const b = Buffer.from(expected);
    if (a.length !== b.length || !timingSafeEqual(a, b)) return null;
    const payload = JSON.parse(fromB64url(data).toString("utf8")) as SessionPayload;
    if (!payload.exp || payload.exp < Math.floor(Date.now() / 1000)) return null;
    return payload;
  } catch {
    return null;
  }
}

export async function readSession(): Promise<SessionPayload | null> {
  const jar = await cookies();
  return verifySession(jar.get(centerConfig.sessionCookie)?.value);
}

export function sessionCookieOptions(token: string) {
  return {
    name: centerConfig.sessionCookie,
    value: token,
    httpOnly: true,
    sameSite: "lax" as const,
    secure: process.env.NODE_ENV === "production",
    path: "/",
    maxAge: centerConfig.sessionTtlDays * 24 * 60 * 60,
  };
}

export function clearSessionCookieOptions() {
  return {
    name: centerConfig.sessionCookie,
    value: "",
    httpOnly: true,
    sameSite: "lax" as const,
    secure: process.env.NODE_ENV === "production",
    path: "/",
    maxAge: 0,
  };
}

export function assertRole(
  session: SessionPayload | null,
  role: Role,
): SessionPayload {
  if (!session || session.role !== role) {
    const err = new Error("UNAUTHORIZED");
    (err as Error & { status: number }).status = 403;
    throw err;
  }
  return session;
}

export function localeFromSession(session: SessionPayload | null): Locale {
  return session?.locale || centerConfig.defaultLocale;
}
