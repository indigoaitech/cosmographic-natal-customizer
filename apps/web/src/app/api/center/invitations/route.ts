import { NextResponse } from "next/server";
import { canManageCenter } from "@/lib/center/access";
import { createInvitation } from "@/lib/center/auth-actions";
import { getSessionUser } from "@/lib/center/session";
import { readStore, updateStore } from "@/lib/center/store";

export async function GET() {
  const user = await getSessionUser();
  if (!user || !canManageCenter(user)) {
    return NextResponse.json({ error: "forbidden" }, { status: 403 });
  }
  const store = await readStore();
  return NextResponse.json({ invitations: store.invitations });
}

export async function POST(req: Request) {
  const user = await getSessionUser();
  if (!user || !canManageCenter(user)) {
    return NextResponse.json({ error: "forbidden" }, { status: 403 });
  }
  const body = (await req.json()) as {
    singleUse?: boolean;
    requiresApproval?: boolean;
    expiresAt?: string;
    note?: string;
    intendedPersonId?: string;
    action?: string;
    id?: string;
  };

  if (body.action === "revoke" && body.id) {
    await updateStore((s) => {
      const inv = s.invitations.find((i) => i.id === body.id);
      if (inv) inv.status = "revoked";
    });
    return NextResponse.json({ ok: true });
  }

  if (body.action === "approve_user" && body.id) {
    await updateStore((s) => {
      const u = s.users.find((x) => x.id === body.id);
      if (u) u.approved = true;
    });
    return NextResponse.json({ ok: true });
  }

  const invite = await createInvitation({
    singleUse: Boolean(body.singleUse),
    requiresApproval: Boolean(body.requiresApproval),
    expiresAt: body.expiresAt,
    note: body.note,
    intendedPersonId: body.intendedPersonId,
  });
  return NextResponse.json({ invitation: invite });
}
