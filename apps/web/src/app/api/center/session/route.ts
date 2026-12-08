import { NextRequest, NextResponse } from "next/server";

import {
  centerConfig,
  getAstrologerCredentials,
  type Locale,
} from "@/lib/center/config";
import {
  clearSessionCookieOptions,
  readSession,
  sessionCookieOptions,
  signSession,
} from "@/lib/center/session";
import {
  getUserByEmail,
  getUserById,
  isDemoStore,
  redeemInvitation,
  updateUserLocale,
  verifyParticipantPassword,
} from "@/lib/center/store";

export const runtime = "nodejs";

export async function GET() {
  const session = await readSession();
  if (!session) {
    return NextResponse.json({ authenticated: false, demo: isDemoStore() });
  }
  const user = getUserById(session.userId);
  if (!user) {
    return NextResponse.json({ authenticated: false, demo: isDemoStore() });
  }
  return NextResponse.json({
    authenticated: true,
    demo: isDemoStore() || centerConfig.demoMode,
    user,
  });
}

export async function POST(req: NextRequest) {
  const body = await req.json().catch(() => ({}));
  const mode = String(body.mode || "");

  if (mode === "astrologer") {
    const creds = getAstrologerCredentials();
    const email = String(body.email || "").toLowerCase().trim();
    const password = String(body.password || "");
    if (email !== creds.email || password !== creds.password) {
      return NextResponse.json(
        { error: "INVALID_CREDENTIALS" },
        { status: 401 },
      );
    }
    const user = getUserByEmail(creds.email);
    if (!user) {
      return NextResponse.json({ error: "ASTROLOGER_MISSING" }, { status: 500 });
    }
    const token = signSession({
      userId: user.id,
      role: "astrologer",
      locale: user.locale,
    });
    const res = NextResponse.json({
      ok: true,
      user,
      demoCredentials: creds.usingDefaults,
    });
    res.cookies.set(sessionCookieOptions(token));
    return res;
  }

  if (mode === "participant") {
    try {
      const { user } = redeemInvitation({
        code: String(body.code || ""),
        email: String(body.email || ""),
        displayName: String(body.displayName || ""),
        password: String(body.password || ""),
      });
      const token = signSession({
        userId: user.id,
        role: "participant",
        locale: user.locale,
      });
      const res = NextResponse.json({ ok: true, user });
      res.cookies.set(sessionCookieOptions(token));
      return res;
    } catch (err) {
      const status = (err as { status?: number }).status || 400;
      return NextResponse.json(
        { error: (err as Error).message || "JOIN_FAILED" },
        { status },
      );
    }
  }

  if (mode === "participant_login") {
    const email = String(body.email || "").toLowerCase().trim();
    const password = String(body.password || "");
    const user = getUserByEmail(email);
    if (
      !user ||
      user.role !== "participant" ||
      !verifyParticipantPassword(user.id, password)
    ) {
      return NextResponse.json({ error: "INVALID_CREDENTIALS" }, { status: 401 });
    }
    const token = signSession({
      userId: user.id,
      role: "participant",
      locale: user.locale,
    });
    const res = NextResponse.json({ ok: true, user });
    res.cookies.set(sessionCookieOptions(token));
    return res;
  }

  return NextResponse.json({ error: "UNKNOWN_MODE" }, { status: 400 });
}

export async function PATCH(req: NextRequest) {
  const session = await readSession();
  if (!session) {
    return NextResponse.json({ error: "UNAUTHORIZED" }, { status: 401 });
  }
  const body = await req.json().catch(() => ({}));
  const locale = body.locale as Locale | undefined;
  if (locale === "tr" || locale === "en") {
    updateUserLocale(session.userId, locale);
    const token = signSession({
      userId: session.userId,
      role: session.role,
      locale,
    });
    const res = NextResponse.json({ ok: true, locale });
    res.cookies.set(sessionCookieOptions(token));
    return res;
  }
  return NextResponse.json({ error: "INVALID" }, { status: 400 });
}

export async function DELETE() {
  const res = NextResponse.json({ ok: true });
  res.cookies.set(clearSessionCookieOptions());
  return res;
}
