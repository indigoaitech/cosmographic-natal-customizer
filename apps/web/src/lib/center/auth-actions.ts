import { CENTER, getAstrologerPass } from "./config";
import { hashSecret, verifySecret } from "./crypto";
import { newId, newInviteCode } from "./id";
import { createSession, destroySession } from "./session";
import { readStore, updateStore } from "./store";
import type { CenterUser, Invitation } from "./types";

export async function signInAstrologer(
  email: string,
  password: string,
): Promise<{ ok: true; user: CenterUser } | { ok: false; error: string }> {
  const normalized = email.trim().toLowerCase();
  if (normalized !== CENTER.astrologerEmail) {
    return { ok: false, error: "unauthorized" };
  }
  if (password !== getAstrologerPass()) {
    return { ok: false, error: "unauthorized" };
  }
  const store = await readStore();
  let user = store.users.find((u) => u.role === "astrologer");
  if (!user) {
    await updateStore((s) => {
      s.users.push({
        id: newId("user"),
        email: CENTER.astrologerEmail,
        displayName: CENTER.astrologerDisplayName,
        role: "astrologer",
        locale: "tr",
        approved: true,
        createdAt: new Date().toISOString(),
      });
    });
    user = (await readStore()).users.find((u) => u.role === "astrologer")!;
  }
  await createSession(user.id);
  return { ok: true, user };
}

export async function joinWithInvite(input: {
  code: string;
  email: string;
  displayName: string;
  password: string;
}): Promise<{ ok: true; user: CenterUser } | { ok: false; error: string }> {
  const code = input.code.trim().toUpperCase();
  const email = input.email.trim().toLowerCase();
  const store = await readStore();
  const invite = store.invitations.find((i) => i.code === code);
  if (!invite || invite.status !== "active") {
    return { ok: false, error: "invite_invalid" };
  }
  if (invite.expiresAt && new Date(invite.expiresAt).getTime() < Date.now()) {
    return { ok: false, error: "invite_expired" };
  }
  if (invite.singleUse && invite.usedAt) {
    return { ok: false, error: "invite_used" };
  }

  const passwordHash = await hashSecret(input.password);
  const userId = newId("user");
  const personId = invite.intendedPersonId || newId("person");
  const approved = !invite.requiresApproval;
  const now = new Date().toISOString();

  await updateStore((s) => {
    const inv = s.invitations.find((i) => i.id === invite.id)!;
    if (invite.singleUse) {
      inv.status = "used";
      inv.usedAt = now;
      inv.usedByUserId = userId;
    } else if (invite.requiresApproval) {
      inv.status = "pending_approval";
    }

    if (!invite.intendedPersonId) {
      s.people.push({
        id: personId,
        displayName: input.displayName.trim() || email,
        roles: ["client"],
        listIds: [],
        groupIds: [],
        linkedUserId: userId,
        createdAt: now,
        updatedAt: now,
      });
    } else {
      const person = s.people.find((p) => p.id === personId);
      if (person) person.linkedUserId = userId;
    }

    s.users.push({
      id: userId,
      email,
      displayName: input.displayName.trim() || email,
      role: "participant",
      personId,
      locale: "tr",
      passwordHash,
      approved,
      createdAt: now,
    });
  });

  if (!approved) {
    return { ok: false, error: "pending_approval" };
  }
  await createSession(userId);
  const user = (await readStore()).users.find((u) => u.id === userId)!;
  return { ok: true, user };
}

export async function signInParticipant(
  email: string,
  password: string,
): Promise<{ ok: true; user: CenterUser } | { ok: false; error: string }> {
  const store = await readStore();
  const user = store.users.find(
    (u) => u.email === email.trim().toLowerCase() && u.role === "participant",
  );
  if (!user || !(await verifySecret(password, user.passwordHash))) {
    return { ok: false, error: "unauthorized" };
  }
  if (!user.approved) return { ok: false, error: "pending_approval" };
  await createSession(user.id);
  return { ok: true, user };
}

export async function signOut(): Promise<void> {
  await destroySession();
}

export async function createInvitation(input: {
  singleUse: boolean;
  requiresApproval: boolean;
  expiresAt?: string;
  note?: string;
  intendedPersonId?: string;
}): Promise<Invitation> {
  const invite: Invitation = {
    id: newId("invite"),
    code: newInviteCode(),
    createdAt: new Date().toISOString(),
    expiresAt: input.expiresAt,
    singleUse: input.singleUse,
    requiresApproval: input.requiresApproval,
    status: "active",
    intendedPersonId: input.intendedPersonId,
    note: input.note,
    sharingDisclosure: {
      shareBirthDataWithAstrologer: true,
      shareWithGroups: true,
    },
  };
  await updateStore((s) => {
    s.invitations.push(invite);
  });
  return invite;
}
