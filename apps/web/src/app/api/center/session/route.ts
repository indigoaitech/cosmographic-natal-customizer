import { NextResponse } from "next/server";
import {
  joinWithInvite,
  signInAstrologer,
  signInParticipant,
  signOut,
} from "@/lib/center/auth-actions";
import { getLocale, getSessionUser, setLocaleCookie } from "@/lib/center/session";
import type { CenterLocale } from "@/lib/center/config";

export async function GET() {
  const user = await getSessionUser();
  const locale = await getLocale();
  if (!user) {
    return NextResponse.json({ user: null, locale });
  }
  return NextResponse.json({
    user: {
      id: user.id,
      email: user.email,
      displayName: user.displayName,
      role: user.role,
      personId: user.personId,
      locale: user.locale,
      approved: user.approved,
    },
    locale: user.locale || locale,
  });
}

export async function POST(req: Request) {
  const body = (await req.json()) as Record<string, unknown>;
  const action = String(body.action || "");

  if (action === "set_locale") {
    const locale = body.locale === "en" ? "en" : "tr";
    await setLocaleCookie(locale as CenterLocale);
    return NextResponse.json({ ok: true, locale });
  }

  if (action === "signout") {
    await signOut();
    return NextResponse.json({ ok: true });
  }

  if (action === "astrologer_signin") {
    const result = await signInAstrologer(
      String(body.email || ""),
      String(body.password || ""),
    );
    if (!result.ok) {
      return NextResponse.json({ error: result.error }, { status: 401 });
    }
    return NextResponse.json({ ok: true, role: result.user.role });
  }

  if (action === "participant_signin") {
    const result = await signInParticipant(
      String(body.email || ""),
      String(body.password || ""),
    );
    if (!result.ok) {
      return NextResponse.json({ error: result.error }, { status: 401 });
    }
    return NextResponse.json({ ok: true, role: result.user.role });
  }

  if (action === "join_invite") {
    const result = await joinWithInvite({
      code: String(body.code || ""),
      email: String(body.email || ""),
      displayName: String(body.displayName || ""),
      password: String(body.password || ""),
    });
    if (!result.ok) {
      const status = result.error === "pending_approval" ? 202 : 400;
      return NextResponse.json({ error: result.error }, { status });
    }
    return NextResponse.json({ ok: true, role: result.user.role });
  }

  return NextResponse.json({ error: "unknown_action" }, { status: 400 });
}
