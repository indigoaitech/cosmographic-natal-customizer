import { randomBytes, randomUUID } from "node:crypto";

import { centerConfig } from "./config";
import { loadDb, mutateDb } from "./json-db";
import type {
  CenterUser,
  ChartPreference,
  GroupRecord,
  Invitation,
  Message,
  MessageThread,
  PeopleList,
  PersonLink,
  PersonRecord,
  PersonRoleTag,
  RelationshipType,
  WallPost,
} from "./types";

function nowIso(): string {
  return new Date().toISOString();
}

function inviteCode(): string {
  return randomBytes(4).toString("hex").toUpperCase();
}

function seedIfNeeded() {
  const db = loadDb();
  if (db.meta.seeded === "1") return;

  const ts = nowIso();
  const astrologerId = randomUUID();
  const clientPersonId = randomUUID();
  const studentPersonId = randomUUID();
  const motherPersonId = randomUUID();
  const groupId = randomUUID();
  const inviteId = randomUUID();
  const threadId = randomUUID();

  db.users.push({
    id: astrologerId,
    email: "ozlem@example.invalid",
    displayName: "Özlem Uysal",
    role: "astrologer",
    locale: "tr",
    personId: null,
    createdAt: ts,
    passwordHash: null,
  });

  const peopleSeed: PersonRecord[] = [
    {
      id: clientPersonId,
      displayName: "Ayşe Demir (örnek)",
      photoUrl: null,
      birthDate: "1988-03-14",
      birthTime: "09:20",
      birthCity: "İstanbul",
      birthCountry: "Türkiye",
      timezone: "Europe/Istanbul",
      birthTimeConfidence: "yaklaşık",
      birthTimeSource: "aile notu",
      notes: "Örnek kayıt — gerçek kişisel veri değildir.",
      eyeColor: null,
      hairColor: null,
      roles: ["client"],
      linkedAccountUserId: null,
      shareChartsWithSelf: true,
      createdAt: ts,
      updatedAt: ts,
    },
    {
      id: studentPersonId,
      displayName: "Mert Yılmaz (örnek)",
      photoUrl: null,
      birthDate: "1995-11-02",
      birthTime: "16:45",
      birthCity: "Ankara",
      birthCountry: "Türkiye",
      timezone: "Europe/Istanbul",
      birthTimeConfidence: "yaklaşık",
      birthTimeSource: "aile notu",
      notes: "Örnek kayıt — gerçek kişisel veri değildir.",
      eyeColor: null,
      hairColor: null,
      roles: ["student"],
      linkedAccountUserId: null,
      shareChartsWithSelf: true,
      createdAt: ts,
      updatedAt: ts,
    },
    {
      id: motherPersonId,
      displayName: "Ayşe'nin annesi (örnek)",
      photoUrl: null,
      birthDate: "1962-07-21",
      birthTime: "06:10",
      birthCity: "İzmir",
      birthCountry: "Türkiye",
      timezone: "Europe/Istanbul",
      birthTimeConfidence: "yaklaşık",
      birthTimeSource: "aile notu",
      notes: "Örnek kayıt — gerçek kişisel veri değildir.",
      eyeColor: null,
      hairColor: null,
      roles: ["family", "close_contact"],
      linkedAccountUserId: null,
      shareChartsWithSelf: true,
      createdAt: ts,
      updatedAt: ts,
    },
  ];
  db.people.push(...peopleSeed);

  db.links.push({
    id: randomUUID(),
    fromPersonId: clientPersonId,
    toPersonId: motherPersonId,
    relationship: "mother",
    note: "Ayrı kişi kaydı; erişim otomatik açılmaz.",
  });

  db.lists.push(
    {
      id: randomUUID(),
      name: "Danışanlar",
      kind: "clients",
      personIds: [clientPersonId],
    },
    {
      id: randomUUID(),
      name: "Öğrenciler",
      kind: "students",
      personIds: [studentPersonId],
    },
    {
      id: randomUUID(),
      name: "Aile",
      kind: "family",
      personIds: [motherPersonId],
    },
  );

  db.groups.push({
    id: groupId,
    name: "İlkbahar sınıfı (örnek)",
    kind: "students",
    description: "Örnek sınıf grubu",
    wallEnabled: true,
    memberPersonIds: [studentPersonId],
  });

  db.wallPosts.push({
    id: randomUUID(),
    groupId,
    authorUserId: astrologerId,
    title: "Hoş geldiniz",
    body: "Bu bir örnek sınıf duyurusudur. Gerçek kişisel veri içermez.",
    kind: "announcement",
    createdAt: ts,
  });

  db.invitations.push({
    id: inviteId,
    code: "OZLEM-DEMO",
    label: "Örnek davet",
    singleUse: false,
    expiresAt: null,
    requiresApproval: false,
    maxUses: 25,
    useCount: 0,
    personId: clientPersonId,
    createdAt: ts,
    revoked: false,
  });

  db.threads.push({
    id: threadId,
    participantUserId: astrologerId,
    subject: "Örnek hatırlatma (henüz katılımcı bağlı değil)",
    updatedAt: ts,
  });

  db.messages.push({
    id: randomUUID(),
    threadId,
    senderUserId: astrologerId,
    body: "Örnek mesaj şablonu — katılımcı hesabı bağlandığında özel konuşmalar burada görünür.",
    createdAt: ts,
  });

  db.chartPrefs.push({
    personId: null,
    visibleBodies: [
      "sun",
      "moon",
      "mercury",
      "venus",
      "mars",
      "jupiter",
      "saturn",
      "uranus",
      "neptune",
      "pluto",
      "true_node",
      "chiron",
    ],
    showAspects: true,
    showFixedStars: true,
    houseSystem: "P",
    zodiac: "tropical",
    ayanamsha: null,
  });

  db.meta.seeded = "1";
  db.meta.demo = "1";
  mutateDb(() => {
    /* already mutated in place via loadDb cache */
  });
}

seedIfNeeded();

function publicUser(
  u: CenterUser & { passwordHash?: string | null },
): CenterUser {
  return {
    id: u.id,
    email: u.email,
    displayName: u.displayName,
    role: u.role,
    locale: u.locale,
    personId: u.personId,
    createdAt: u.createdAt,
  };
}

export function getUserById(userId: string): CenterUser | null {
  const u = loadDb().users.find((x) => x.id === userId);
  return u ? publicUser(u) : null;
}

export function getUserByEmail(email: string): CenterUser | null {
  const u = loadDb().users.find(
    (x) => x.email.toLowerCase() === email.toLowerCase(),
  );
  return u ? publicUser(u) : null;
}

export function verifyParticipantPassword(
  userId: string,
  password: string,
): boolean {
  const u = loadDb().users.find((x) => x.id === userId);
  const expected = `demo:${Buffer.from(password).toString("base64")}`;
  return Boolean(u?.passwordHash && u.passwordHash === expected);
}

export function updateUserLocale(userId: string, locale: "tr" | "en") {
  mutateDb((db) => {
    const u = db.users.find((x) => x.id === userId);
    if (u) u.locale = locale;
  });
}

export function listPeopleForAstrologer(): PersonRecord[] {
  return [...loadDb().people].sort((a, b) =>
    a.displayName.localeCompare(b.displayName, "tr"),
  );
}

export function getPersonForActor(
  personId: string,
  actor: CenterUser,
): PersonRecord | null {
  const person = loadDb().people.find((p) => p.id === personId) || null;
  if (!person) return null;
  if (actor.role === "astrologer") return person;
  if (actor.personId === person.id && person.shareChartsWithSelf) return person;
  return null;
}

export function createPerson(
  input: Partial<PersonRecord> & { displayName: string },
): PersonRecord {
  const ts = nowIso();
  const person: PersonRecord = {
    id: randomUUID(),
    displayName: input.displayName,
    photoUrl: input.photoUrl ?? null,
    birthDate: input.birthDate ?? null,
    birthTime: input.birthTime ?? null,
    birthCity: input.birthCity ?? null,
    birthCountry: input.birthCountry ?? null,
    timezone: input.timezone ?? null,
    birthTimeConfidence: input.birthTimeConfidence ?? null,
    birthTimeSource: input.birthTimeSource ?? null,
    notes: input.notes ?? null,
    eyeColor: input.eyeColor ?? null,
    hairColor: input.hairColor ?? null,
    roles: input.roles?.length ? input.roles : (["client"] as PersonRoleTag[]),
    linkedAccountUserId: null,
    shareChartsWithSelf: true,
    createdAt: ts,
    updatedAt: ts,
  };
  mutateDb((db) => {
    db.people.push(person);
  });
  return person;
}

export function updatePerson(
  id: string,
  patch: Partial<PersonRecord>,
): PersonRecord | null {
  let updated: PersonRecord | null = null;
  mutateDb((db) => {
    const idx = db.people.findIndex((p) => p.id === id);
    if (idx < 0) return;
    const current = db.people[idx]!;
    updated = {
      ...current,
      ...patch,
      id,
      updatedAt: nowIso(),
    };
    db.people[idx] = updated;
  });
  return updated;
}

export function listLinks(fromPersonId: string): PersonLink[] {
  return loadDb().links.filter((l) => l.fromPersonId === fromPersonId);
}

export function createLink(input: {
  fromPersonId: string;
  toPersonId: string;
  relationship: RelationshipType;
  note?: string;
}): PersonLink {
  const link: PersonLink = {
    id: randomUUID(),
    fromPersonId: input.fromPersonId,
    toPersonId: input.toPersonId,
    relationship: input.relationship,
    note: input.note ?? null,
  };
  mutateDb((db) => {
    db.links.push(link);
  });
  return link;
}

export function listLists(): PeopleList[] {
  return [...loadDb().lists];
}

export function listInvitations(): Invitation[] {
  return [...loadDb().invitations].sort((a, b) =>
    b.createdAt.localeCompare(a.createdAt),
  );
}

export function createInvitation(input: {
  label: string;
  singleUse: boolean;
  expiresAt: string | null;
  requiresApproval: boolean;
  maxUses: number | null;
  personId: string | null;
}): Invitation {
  const invitation: Invitation = {
    id: randomUUID(),
    code: inviteCode(),
    label: input.label,
    singleUse: input.singleUse,
    expiresAt: input.expiresAt,
    requiresApproval: input.requiresApproval,
    maxUses: input.maxUses,
    useCount: 0,
    personId: input.personId,
    createdAt: nowIso(),
    revoked: false,
  };
  mutateDb((db) => {
    db.invitations.push(invitation);
  });
  return invitation;
}

export function redeemInvitation(input: {
  code: string;
  email: string;
  displayName: string;
  password: string;
}): { user: CenterUser; invitation: Invitation } {
  const db = loadDb();
  const invitation = db.invitations.find(
    (i) => i.code.toLowerCase() === input.code.trim().toLowerCase(),
  );
  if (!invitation || invitation.revoked) {
    throw Object.assign(new Error("INVALID_INVITE"), { status: 400 });
  }
  if (invitation.expiresAt && new Date(invitation.expiresAt) < new Date()) {
    throw Object.assign(new Error("EXPIRED_INVITE"), { status: 400 });
  }
  if (
    invitation.maxUses != null &&
    invitation.useCount >= invitation.maxUses
  ) {
    throw Object.assign(new Error("INVITE_EXHAUSTED"), { status: 400 });
  }
  if (invitation.singleUse && invitation.useCount >= 1) {
    throw Object.assign(new Error("INVITE_EXHAUSTED"), { status: 400 });
  }
  if (getUserByEmail(input.email)) {
    throw Object.assign(new Error("EMAIL_TAKEN"), { status: 409 });
  }

  let personId = invitation.personId;
  if (!personId) {
    personId = createPerson({
      displayName: input.displayName,
      roles: ["client"],
    }).id;
  }

  const userId = randomUUID();
  const ts = nowIso();
  const userRow = {
    id: userId,
    email: input.email.toLowerCase(),
    displayName: input.displayName,
    role: "participant" as const,
    locale: "tr" as const,
    personId,
    createdAt: ts,
    passwordHash: `demo:${Buffer.from(input.password).toString("base64")}`,
  };

  mutateDb((d) => {
    d.users.push(userRow);
    const person = d.people.find((p) => p.id === personId);
    if (person) {
      person.linkedAccountUserId = userId;
      person.updatedAt = ts;
    }
    const inv = d.invitations.find((i) => i.id === invitation.id);
    if (inv) inv.useCount += 1;
  });

  return {
    user: publicUser(userRow),
    invitation: { ...invitation, useCount: invitation.useCount + 1 },
  };
}

export function listGroupsForActor(actor: CenterUser): GroupRecord[] {
  const all = loadDb().groups;
  if (actor.role === "astrologer") return [...all];
  if (!actor.personId) return [];
  return all.filter((g) => g.memberPersonIds.includes(actor.personId!));
}

export function listWallPosts(
  groupId: string,
  actor: CenterUser,
): WallPost[] {
  const groups = listGroupsForActor(actor);
  if (!groups.some((g) => g.id === groupId && g.wallEnabled)) return [];
  return loadDb()
    .wallPosts.filter((p) => p.groupId === groupId)
    .sort((a, b) => b.createdAt.localeCompare(a.createdAt));
}

export function createWallPost(
  actor: CenterUser,
  input: {
    groupId: string;
    title: string;
    body: string;
    kind: WallPost["kind"];
  },
): WallPost {
  if (actor.role !== "astrologer") {
    throw Object.assign(new Error("UNAUTHORIZED"), { status: 403 });
  }
  const post: WallPost = {
    id: randomUUID(),
    groupId: input.groupId,
    authorUserId: actor.id,
    title: input.title,
    body: input.body,
    kind: input.kind,
    createdAt: nowIso(),
  };
  mutateDb((db) => {
    db.wallPosts.push(post);
  });
  return post;
}

export function listThreadsForActor(actor: CenterUser): MessageThread[] {
  const threads = loadDb().threads;
  const filtered =
    actor.role === "astrologer"
      ? threads
      : threads.filter((t) => t.participantUserId === actor.id);
  return [...filtered].sort((a, b) => b.updatedAt.localeCompare(a.updatedAt));
}

export function listMessagesForThread(
  threadId: string,
  actor: CenterUser,
): Message[] {
  if (!listThreadsForActor(actor).some((t) => t.id === threadId)) return [];
  return loadDb()
    .messages.filter((m) => m.threadId === threadId)
    .sort((a, b) => a.createdAt.localeCompare(b.createdAt));
}

export function sendMessage(
  actor: CenterUser,
  input: {
    threadId?: string;
    participantUserId?: string;
    subject?: string;
    body: string;
  },
): { thread: MessageThread; message: Message } {
  let threadId = input.threadId;
  let thread: MessageThread | undefined;

  if (!threadId) {
    if (actor.role !== "astrologer" || !input.participantUserId) {
      throw Object.assign(new Error("UNAUTHORIZED"), { status: 403 });
    }
    threadId = randomUUID();
    thread = {
      id: threadId,
      participantUserId: input.participantUserId,
      subject: input.subject || "Mesaj",
      updatedAt: nowIso(),
    };
    mutateDb((db) => {
      db.threads.push(thread!);
    });
  } else if (!listThreadsForActor(actor).some((t) => t.id === threadId)) {
    throw Object.assign(new Error("UNAUTHORIZED"), { status: 403 });
  }

  const ts = nowIso();
  const message: Message = {
    id: randomUUID(),
    threadId: threadId!,
    senderUserId: actor.id,
    body: input.body,
    createdAt: ts,
  };

  mutateDb((db) => {
    db.messages.push(message);
    const th = db.threads.find((t) => t.id === threadId);
    if (th) th.updatedAt = ts;
  });

  thread =
    thread ||
    listThreadsForActor(actor).find((t) => t.id === threadId)!;

  return { thread, message };
}

export function getDefaultChartPrefs(
  personId: string | null,
): ChartPreference {
  const prefs = loadDb().chartPrefs;
  const found = personId
    ? prefs.find((p) => p.personId === personId)
    : prefs.find((p) => p.personId == null);
  if (found) return found;
  return {
    personId,
    visibleBodies: [
      "sun",
      "moon",
      "mercury",
      "venus",
      "mars",
      "jupiter",
      "saturn",
      "uranus",
      "neptune",
      "pluto",
      "true_node",
      "chiron",
    ],
    showAspects: true,
    showFixedStars: true,
    houseSystem: "P",
    zodiac: "tropical",
    ayanamsha: null,
  };
}

export function saveChartPrefs(prefs: ChartPreference): ChartPreference {
  mutateDb((db) => {
    db.chartPrefs = db.chartPrefs.filter((p) =>
      prefs.personId
        ? p.personId !== prefs.personId
        : p.personId != null,
    );
    db.chartPrefs.push(prefs);
  });
  return prefs;
}

export function isDemoStore(): boolean {
  return loadDb().meta.demo === "1" || centerConfig.demoMode;
}
