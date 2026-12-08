import fs from "node:fs";
import path from "node:path";
import { randomBytes, randomUUID } from "node:crypto";
import { DatabaseSync } from "node:sqlite";

import { centerConfig } from "./config";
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

let dbSingleton: DatabaseSync | null = null;

function resolveDbPath(): string {
  const configured = process.env[centerConfig.dataDirEnv]?.trim();
  if (configured) return configured;
  const dir = path.join(process.cwd(), "data");
  fs.mkdirSync(dir, { recursive: true });
  return path.join(dir, "center.sqlite");
}

function getDb(): DatabaseSync {
  if (dbSingleton) return dbSingleton;
  const file = resolveDbPath();
  const db = new DatabaseSync(file);
  db.exec(`
    PRAGMA journal_mode = WAL;
    CREATE TABLE IF NOT EXISTS meta (
      key TEXT PRIMARY KEY,
      value TEXT NOT NULL
    );
    CREATE TABLE IF NOT EXISTS users (
      id TEXT PRIMARY KEY,
      email TEXT NOT NULL COLLATE NOCASE UNIQUE,
      display_name TEXT NOT NULL,
      role TEXT NOT NULL,
      locale TEXT NOT NULL,
      person_id TEXT,
      password_hash TEXT,
      created_at TEXT NOT NULL
    );
    CREATE TABLE IF NOT EXISTS people (
      id TEXT PRIMARY KEY,
      display_name TEXT NOT NULL,
      photo_url TEXT,
      birth_date TEXT,
      birth_time TEXT,
      birth_city TEXT,
      birth_country TEXT,
      timezone TEXT,
      birth_time_confidence TEXT,
      birth_time_source TEXT,
      notes TEXT,
      eye_color TEXT,
      hair_color TEXT,
      roles_json TEXT NOT NULL,
      linked_account_user_id TEXT,
      share_charts_with_self INTEGER NOT NULL DEFAULT 1,
      created_at TEXT NOT NULL,
      updated_at TEXT NOT NULL
    );
    CREATE TABLE IF NOT EXISTS person_links (
      id TEXT PRIMARY KEY,
      from_person_id TEXT NOT NULL,
      to_person_id TEXT NOT NULL,
      relationship TEXT NOT NULL,
      note TEXT
    );
    CREATE TABLE IF NOT EXISTS lists (
      id TEXT PRIMARY KEY,
      name TEXT NOT NULL,
      kind TEXT NOT NULL,
      person_ids_json TEXT NOT NULL
    );
    CREATE TABLE IF NOT EXISTS invitations (
      id TEXT PRIMARY KEY,
      code TEXT NOT NULL UNIQUE,
      label TEXT NOT NULL,
      single_use INTEGER NOT NULL,
      expires_at TEXT,
      requires_approval INTEGER NOT NULL,
      max_uses INTEGER,
      use_count INTEGER NOT NULL,
      person_id TEXT,
      created_at TEXT NOT NULL,
      revoked INTEGER NOT NULL DEFAULT 0
    );
    CREATE TABLE IF NOT EXISTS groups (
      id TEXT PRIMARY KEY,
      name TEXT NOT NULL,
      kind TEXT NOT NULL,
      description TEXT NOT NULL,
      wall_enabled INTEGER NOT NULL,
      member_person_ids_json TEXT NOT NULL
    );
    CREATE TABLE IF NOT EXISTS wall_posts (
      id TEXT PRIMARY KEY,
      group_id TEXT NOT NULL,
      author_user_id TEXT NOT NULL,
      title TEXT NOT NULL,
      body TEXT NOT NULL,
      kind TEXT NOT NULL,
      created_at TEXT NOT NULL
    );
    CREATE TABLE IF NOT EXISTS threads (
      id TEXT PRIMARY KEY,
      participant_user_id TEXT NOT NULL,
      subject TEXT NOT NULL,
      updated_at TEXT NOT NULL
    );
    CREATE TABLE IF NOT EXISTS messages (
      id TEXT PRIMARY KEY,
      thread_id TEXT NOT NULL,
      sender_user_id TEXT NOT NULL,
      body TEXT NOT NULL,
      created_at TEXT NOT NULL
    );
    CREATE TABLE IF NOT EXISTS chart_prefs (
      id TEXT PRIMARY KEY,
      person_id TEXT,
      visible_bodies_json TEXT NOT NULL,
      show_aspects INTEGER NOT NULL,
      show_fixed_stars INTEGER NOT NULL,
      house_system TEXT NOT NULL,
      zodiac TEXT NOT NULL,
      ayanamsha TEXT
    );
  `);
  dbSingleton = db;
  seedIfNeeded(db);
  return db;
}

function nowIso(): string {
  return new Date().toISOString();
}

function inviteCode(): string {
  return randomBytes(4).toString("hex").toUpperCase();
}

function mapUser(row: Record<string, unknown>): CenterUser {
  return {
    id: String(row.id),
    email: String(row.email),
    displayName: String(row.display_name),
    role: row.role as CenterUser["role"],
    locale: row.locale as CenterUser["locale"],
    personId: row.person_id ? String(row.person_id) : null,
    createdAt: String(row.created_at),
  };
}

function mapPerson(row: Record<string, unknown>): PersonRecord {
  return {
    id: String(row.id),
    displayName: String(row.display_name),
    photoUrl: row.photo_url ? String(row.photo_url) : null,
    birthDate: row.birth_date ? String(row.birth_date) : null,
    birthTime: row.birth_time ? String(row.birth_time) : null,
    birthCity: row.birth_city ? String(row.birth_city) : null,
    birthCountry: row.birth_country ? String(row.birth_country) : null,
    timezone: row.timezone ? String(row.timezone) : null,
    birthTimeConfidence: row.birth_time_confidence
      ? String(row.birth_time_confidence)
      : null,
    birthTimeSource: row.birth_time_source
      ? String(row.birth_time_source)
      : null,
    notes: row.notes ? String(row.notes) : null,
    eyeColor: row.eye_color ? String(row.eye_color) : null,
    hairColor: row.hair_color ? String(row.hair_color) : null,
    roles: JSON.parse(String(row.roles_json || "[]")) as PersonRoleTag[],
    linkedAccountUserId: row.linked_account_user_id
      ? String(row.linked_account_user_id)
      : null,
    shareChartsWithSelf: Boolean(row.share_charts_with_self),
    createdAt: String(row.created_at),
    updatedAt: String(row.updated_at),
  };
}

function seedIfNeeded(db: DatabaseSync) {
  const row = db
    .prepare("SELECT value FROM meta WHERE key = 'seeded'")
    .get() as { value?: string } | undefined;
  if (row?.value === "1") return;

  const ts = nowIso();
  const astrologerId = randomUUID();
  const clientPersonId = randomUUID();
  const studentPersonId = randomUUID();
  const motherPersonId = randomUUID();
  const listClients = randomUUID();
  const listStudents = randomUUID();
  const listFamily = randomUUID();
  const groupId = randomUUID();
  const inviteId = randomUUID();
  const threadId = randomUUID();

  db.prepare(
    `INSERT INTO users (id, email, display_name, role, locale, person_id, password_hash, created_at)
     VALUES (?, ?, ?, 'astrologer', 'tr', NULL, NULL, ?)`,
  ).run(astrologerId, "ozlem@example.invalid", "Özlem Uysal", ts);

  const people: Array<{
    id: string;
    name: string;
    roles: PersonRoleTag[];
    city: string;
    country: string;
    date: string;
    time: string;
  }> = [
    {
      id: clientPersonId,
      name: "Ayşe Demir (örnek)",
      roles: ["client"],
      city: "İstanbul",
      country: "Türkiye",
      date: "1988-03-14",
      time: "09:20",
    },
    {
      id: studentPersonId,
      name: "Mert Yılmaz (örnek)",
      roles: ["student"],
      city: "Ankara",
      country: "Türkiye",
      date: "1995-11-02",
      time: "16:45",
    },
    {
      id: motherPersonId,
      name: "Ayşe'nin annesi (örnek)",
      roles: ["family", "close_contact"],
      city: "İzmir",
      country: "Türkiye",
      date: "1962-07-21",
      time: "06:10",
    },
  ];

  const insertPerson = db.prepare(
    `INSERT INTO people (
      id, display_name, photo_url, birth_date, birth_time, birth_city, birth_country,
      timezone, birth_time_confidence, birth_time_source, notes, eye_color, hair_color,
      roles_json, linked_account_user_id, share_charts_with_self, created_at, updated_at
    ) VALUES (?, ?, NULL, ?, ?, ?, ?, 'Europe/Istanbul', 'yaklaşık', 'aile notu', ?, NULL, NULL, ?, NULL, 1, ?, ?)`,
  );

  for (const p of people) {
    insertPerson.run(
      p.id,
      p.name,
      p.date,
      p.time,
      p.city,
      p.country,
      "Örnek kayıt — gerçek kişisel veri değildir.",
      JSON.stringify(p.roles),
      ts,
      ts,
    );
  }

  db.prepare(
    `INSERT INTO person_links (id, from_person_id, to_person_id, relationship, note)
     VALUES (?, ?, ?, 'mother', ?)`,
  ).run(
    randomUUID(),
    clientPersonId,
    motherPersonId,
    "Ayrı kişi kaydı; erişim otomatik açılmaz.",
  );

  db.prepare(
    `INSERT INTO lists (id, name, kind, person_ids_json) VALUES (?, 'Danışanlar', 'clients', ?)`,
  ).run(listClients, JSON.stringify([clientPersonId]));
  db.prepare(
    `INSERT INTO lists (id, name, kind, person_ids_json) VALUES (?, 'Öğrenciler', 'students', ?)`,
  ).run(listStudents, JSON.stringify([studentPersonId]));
  db.prepare(
    `INSERT INTO lists (id, name, kind, person_ids_json) VALUES (?, 'Aile', 'family', ?)`,
  ).run(listFamily, JSON.stringify([motherPersonId]));

  db.prepare(
    `INSERT INTO groups (id, name, kind, description, wall_enabled, member_person_ids_json)
     VALUES (?, 'İlkbahar sınıfı (örnek)', 'students', 'Örnek sınıf grubu', 1, ?)`,
  ).run(groupId, JSON.stringify([studentPersonId]));

  db.prepare(
    `INSERT INTO wall_posts (id, group_id, author_user_id, title, body, kind, created_at)
     VALUES (?, ?, ?, ?, ?, 'announcement', ?)`,
  ).run(
    randomUUID(),
    groupId,
    astrologerId,
    "Hoş geldiniz",
    "Bu bir örnek sınıf duyurusudur. Gerçek kişisel veri içermez.",
    ts,
  );

  db.prepare(
    `INSERT INTO invitations (id, code, label, single_use, expires_at, requires_approval, max_uses, use_count, person_id, created_at, revoked)
     VALUES (?, ?, 'Örnek davet', 0, NULL, 0, 25, 0, ?, ?, 0)`,
  ).run(inviteId, "OZLEM-DEMO", clientPersonId, ts);

  db.prepare(
    `INSERT INTO threads (id, participant_user_id, subject, updated_at) VALUES (?, ?, ?, ?)`,
  ).run(threadId, astrologerId, "Örnek hatırlatma (henüz katılımcı bağlı değil)", ts);

  db.prepare(
    `INSERT INTO messages (id, thread_id, sender_user_id, body, created_at) VALUES (?, ?, ?, ?, ?)`,
  ).run(
    randomUUID(),
    threadId,
    astrologerId,
    "Örnek mesaj şablonu — katılımcı hesabı bağlandığında özel konuşmalar burada görünür.",
    ts,
  );

  db.prepare(
    `INSERT INTO chart_prefs (id, person_id, visible_bodies_json, show_aspects, show_fixed_stars, house_system, zodiac, ayanamsha)
     VALUES (?, NULL, ?, 1, 1, 'P', 'tropical', NULL)`,
  ).run(
    randomUUID(),
    JSON.stringify([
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
    ]),
  );

  db.prepare(
    `INSERT INTO meta (key, value) VALUES ('seeded', '1'), ('demo', '1')`,
  ).run();
}

/** Access helpers — never rely on UI alone. */

export function getUserById(userId: string): CenterUser | null {
  const row = getDb()
    .prepare("SELECT * FROM users WHERE id = ?")
    .get(userId) as Record<string, unknown> | undefined;
  return row ? mapUser(row) : null;
}

export function getUserByEmail(email: string): CenterUser | null {
  const row = getDb()
    .prepare("SELECT * FROM users WHERE email = ?")
    .get(email.toLowerCase()) as Record<string, unknown> | undefined;
  return row ? mapUser(row) : null;
}

/** Demo-only credential check; replace with proper auth before production. */
export function verifyParticipantPassword(
  userId: string,
  password: string,
): boolean {
  const row = getDb()
    .prepare("SELECT password_hash FROM users WHERE id = ?")
    .get(userId) as { password_hash?: string } | undefined;
  const expected = `demo:${Buffer.from(password).toString("base64")}`;
  return Boolean(row?.password_hash && row.password_hash === expected);
}

export function updateUserLocale(userId: string, locale: "tr" | "en") {
  getDb()
    .prepare("UPDATE users SET locale = ? WHERE id = ?")
    .run(locale, userId);
}

export function listPeopleForAstrologer(): PersonRecord[] {
  const rows = getDb()
    .prepare("SELECT * FROM people ORDER BY display_name COLLATE NOCASE")
    .all() as Record<string, unknown>[];
  return rows.map(mapPerson);
}

export function getPersonForActor(
  personId: string,
  actor: CenterUser,
): PersonRecord | null {
  const row = getDb()
    .prepare("SELECT * FROM people WHERE id = ?")
    .get(personId) as Record<string, unknown> | undefined;
  if (!row) return null;
  const person = mapPerson(row);
  if (actor.role === "astrologer") return person;
  if (actor.personId === person.id && person.shareChartsWithSelf) return person;
  return null;
}

export function createPerson(
  input: Partial<PersonRecord> & { displayName: string },
): PersonRecord {
  const id = randomUUID();
  const ts = nowIso();
  const roles = input.roles?.length ? input.roles : (["client"] as PersonRoleTag[]);
  getDb()
    .prepare(
      `INSERT INTO people (
        id, display_name, photo_url, birth_date, birth_time, birth_city, birth_country,
        timezone, birth_time_confidence, birth_time_source, notes, eye_color, hair_color,
        roles_json, linked_account_user_id, share_charts_with_self, created_at, updated_at
      ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NULL, 1, ?, ?)`,
    )
    .run(
      id,
      input.displayName,
      input.photoUrl ?? null,
      input.birthDate ?? null,
      input.birthTime ?? null,
      input.birthCity ?? null,
      input.birthCountry ?? null,
      input.timezone ?? null,
      input.birthTimeConfidence ?? null,
      input.birthTimeSource ?? null,
      input.notes ?? null,
      input.eyeColor ?? null,
      input.hairColor ?? null,
      JSON.stringify(roles),
      ts,
      ts,
    );
  return getPersonUnchecked(id)!;
}

function getPersonUnchecked(id: string): PersonRecord | null {
  const row = getDb()
    .prepare("SELECT * FROM people WHERE id = ?")
    .get(id) as Record<string, unknown> | undefined;
  return row ? mapPerson(row) : null;
}

export function updatePerson(
  id: string,
  patch: Partial<PersonRecord>,
): PersonRecord | null {
  const current = getPersonUnchecked(id);
  if (!current) return null;
  const next = { ...current, ...patch, id, updatedAt: nowIso() };
  getDb()
    .prepare(
      `UPDATE people SET
        display_name = ?, photo_url = ?, birth_date = ?, birth_time = ?,
        birth_city = ?, birth_country = ?, timezone = ?, birth_time_confidence = ?,
        birth_time_source = ?, notes = ?, eye_color = ?, hair_color = ?,
        roles_json = ?, share_charts_with_self = ?, updated_at = ?
       WHERE id = ?`,
    )
    .run(
      next.displayName,
      next.photoUrl,
      next.birthDate,
      next.birthTime,
      next.birthCity,
      next.birthCountry,
      next.timezone,
      next.birthTimeConfidence,
      next.birthTimeSource,
      next.notes,
      next.eyeColor,
      next.hairColor,
      JSON.stringify(next.roles),
      next.shareChartsWithSelf ? 1 : 0,
      next.updatedAt,
      id,
    );
  return getPersonUnchecked(id);
}

export function listLinks(fromPersonId: string): PersonLink[] {
  const rows = getDb()
    .prepare("SELECT * FROM person_links WHERE from_person_id = ?")
    .all(fromPersonId) as Record<string, unknown>[];
  return rows.map((r) => ({
    id: String(r.id),
    fromPersonId: String(r.from_person_id),
    toPersonId: String(r.to_person_id),
    relationship: r.relationship as RelationshipType,
    note: r.note ? String(r.note) : null,
  }));
}

export function createLink(input: {
  fromPersonId: string;
  toPersonId: string;
  relationship: RelationshipType;
  note?: string;
}): PersonLink {
  const id = randomUUID();
  getDb()
    .prepare(
      `INSERT INTO person_links (id, from_person_id, to_person_id, relationship, note)
       VALUES (?, ?, ?, ?, ?)`,
    )
    .run(
      id,
      input.fromPersonId,
      input.toPersonId,
      input.relationship,
      input.note ?? null,
    );
  return {
    id,
    fromPersonId: input.fromPersonId,
    toPersonId: input.toPersonId,
    relationship: input.relationship,
    note: input.note ?? null,
  };
}

export function listLists(): PeopleList[] {
  const rows = getDb().prepare("SELECT * FROM lists").all() as Record<
    string,
    unknown
  >[];
  return rows.map((r) => ({
    id: String(r.id),
    name: String(r.name),
    kind: r.kind as PeopleList["kind"],
    personIds: JSON.parse(String(r.person_ids_json || "[]")) as string[],
  }));
}

export function listInvitations(): Invitation[] {
  const rows = getDb()
    .prepare("SELECT * FROM invitations ORDER BY created_at DESC")
    .all() as Record<string, unknown>[];
  return rows.map((r) => ({
    id: String(r.id),
    code: String(r.code),
    label: String(r.label),
    singleUse: Boolean(r.single_use),
    expiresAt: r.expires_at ? String(r.expires_at) : null,
    requiresApproval: Boolean(r.requires_approval),
    maxUses: r.max_uses == null ? null : Number(r.max_uses),
    useCount: Number(r.use_count),
    personId: r.person_id ? String(r.person_id) : null,
    createdAt: String(r.created_at),
    revoked: Boolean(r.revoked),
  }));
}

export function createInvitation(input: {
  label: string;
  singleUse: boolean;
  expiresAt: string | null;
  requiresApproval: boolean;
  maxUses: number | null;
  personId: string | null;
}): Invitation {
  const id = randomUUID();
  const code = inviteCode();
  const ts = nowIso();
  getDb()
    .prepare(
      `INSERT INTO invitations (id, code, label, single_use, expires_at, requires_approval, max_uses, use_count, person_id, created_at, revoked)
       VALUES (?, ?, ?, ?, ?, ?, ?, 0, ?, ?, 0)`,
    )
    .run(
      id,
      code,
      input.label,
      input.singleUse ? 1 : 0,
      input.expiresAt,
      input.requiresApproval ? 1 : 0,
      input.maxUses,
      input.personId,
      ts,
    );
  return listInvitations().find((i) => i.id === id)!;
}

export function redeemInvitation(input: {
  code: string;
  email: string;
  displayName: string;
  password: string;
}): { user: CenterUser; invitation: Invitation } {
  const db = getDb();
  const invRow = db
    .prepare("SELECT * FROM invitations WHERE code = ? COLLATE NOCASE")
    .get(input.code.trim()) as Record<string, unknown> | undefined;
  if (!invRow || Number(invRow.revoked) === 1) {
    throw Object.assign(new Error("INVALID_INVITE"), { status: 400 });
  }
  const invitation = listInvitations().find((i) => i.id === String(invRow.id))!;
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

  const existing = getUserByEmail(input.email);
  if (existing) {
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
  db.prepare(
    `INSERT INTO users (id, email, display_name, role, locale, person_id, password_hash, created_at)
     VALUES (?, ?, ?, 'participant', 'tr', ?, ?, ?)`,
  ).run(
    userId,
    input.email.toLowerCase(),
    input.displayName,
    personId,
    // Demo store: password stored as opaque marker only (not production-grade hashing service).
    `demo:${Buffer.from(input.password).toString("base64")}`,
    ts,
  );
  db.prepare(
    `UPDATE people SET linked_account_user_id = ?, updated_at = ? WHERE id = ?`,
  ).run(userId, ts, personId);
  db.prepare(
    `UPDATE invitations SET use_count = use_count + 1 WHERE id = ?`,
  ).run(invitation.id);

  return { user: getUserById(userId)!, invitation };
}

export function listGroupsForActor(actor: CenterUser): GroupRecord[] {
  const rows = getDb().prepare("SELECT * FROM groups").all() as Record<
    string,
    unknown
  >[];
  const all = rows.map((r) => ({
    id: String(r.id),
    name: String(r.name),
    kind: r.kind as GroupRecord["kind"],
    description: String(r.description),
    wallEnabled: Boolean(r.wall_enabled),
    memberPersonIds: JSON.parse(
      String(r.member_person_ids_json || "[]"),
    ) as string[],
  }));
  if (actor.role === "astrologer") return all;
  if (!actor.personId) return [];
  return all.filter((g) => g.memberPersonIds.includes(actor.personId!));
}

export function listWallPosts(
  groupId: string,
  actor: CenterUser,
): WallPost[] {
  const groups = listGroupsForActor(actor);
  if (!groups.some((g) => g.id === groupId && g.wallEnabled)) return [];
  const rows = getDb()
    .prepare(
      "SELECT * FROM wall_posts WHERE group_id = ? ORDER BY created_at DESC",
    )
    .all(groupId) as Record<string, unknown>[];
  return rows.map((r) => ({
    id: String(r.id),
    groupId: String(r.group_id),
    authorUserId: String(r.author_user_id),
    title: String(r.title),
    body: String(r.body),
    kind: r.kind as WallPost["kind"],
    createdAt: String(r.created_at),
  }));
}

export function createWallPost(
  actor: CenterUser,
  input: { groupId: string; title: string; body: string; kind: WallPost["kind"] },
): WallPost {
  if (actor.role !== "astrologer") {
    throw Object.assign(new Error("UNAUTHORIZED"), { status: 403 });
  }
  const id = randomUUID();
  const ts = nowIso();
  getDb()
    .prepare(
      `INSERT INTO wall_posts (id, group_id, author_user_id, title, body, kind, created_at)
       VALUES (?, ?, ?, ?, ?, ?, ?)`,
    )
    .run(id, input.groupId, actor.id, input.title, input.body, input.kind, ts);
  return {
    id,
    groupId: input.groupId,
    authorUserId: actor.id,
    title: input.title,
    body: input.body,
    kind: input.kind,
    createdAt: ts,
  };
}

export function listThreadsForActor(actor: CenterUser): MessageThread[] {
  const db = getDb();
  const rows =
    actor.role === "astrologer"
      ? (db
          .prepare("SELECT * FROM threads ORDER BY updated_at DESC")
          .all() as Record<string, unknown>[])
      : (db
          .prepare(
            "SELECT * FROM threads WHERE participant_user_id = ? ORDER BY updated_at DESC",
          )
          .all(actor.id) as Record<string, unknown>[]);
  return rows.map((r) => ({
    id: String(r.id),
    participantUserId: String(r.participant_user_id),
    subject: String(r.subject),
    updatedAt: String(r.updated_at),
  }));
}

export function listMessagesForThread(
  threadId: string,
  actor: CenterUser,
): Message[] {
  const threads = listThreadsForActor(actor);
  if (!threads.some((t) => t.id === threadId)) return [];
  const rows = getDb()
    .prepare(
      "SELECT * FROM messages WHERE thread_id = ? ORDER BY created_at ASC",
    )
    .all(threadId) as Record<string, unknown>[];
  return rows.map((r) => ({
    id: String(r.id),
    threadId: String(r.thread_id),
    senderUserId: String(r.sender_user_id),
    body: String(r.body),
    createdAt: String(r.created_at),
  }));
}

export function sendMessage(
  actor: CenterUser,
  input: { threadId?: string; participantUserId?: string; subject?: string; body: string },
): { thread: MessageThread; message: Message } {
  const db = getDb();
  let threadId = input.threadId;
  if (!threadId) {
    if (actor.role !== "astrologer" || !input.participantUserId) {
      throw Object.assign(new Error("UNAUTHORIZED"), { status: 403 });
    }
    threadId = randomUUID();
    const ts = nowIso();
    db.prepare(
      `INSERT INTO threads (id, participant_user_id, subject, updated_at) VALUES (?, ?, ?, ?)`,
    ).run(
      threadId,
      input.participantUserId,
      input.subject || "Mesaj",
      ts,
    );
  } else {
    const allowed = listThreadsForActor(actor).some((t) => t.id === threadId);
    if (!allowed) throw Object.assign(new Error("UNAUTHORIZED"), { status: 403 });
  }
  const msgId = randomUUID();
  const ts = nowIso();
  db.prepare(
    `INSERT INTO messages (id, thread_id, sender_user_id, body, created_at) VALUES (?, ?, ?, ?, ?)`,
  ).run(msgId, threadId, actor.id, input.body, ts);
  db.prepare(`UPDATE threads SET updated_at = ? WHERE id = ?`).run(ts, threadId);
  const thread = listThreadsForActor(actor).find((t) => t.id === threadId)!;
  return {
    thread,
    message: {
      id: msgId,
      threadId,
      senderUserId: actor.id,
      body: input.body,
      createdAt: ts,
    },
  };
}

export function getDefaultChartPrefs(personId: string | null): ChartPreference {
  const row = getDb()
    .prepare(
      personId
        ? "SELECT * FROM chart_prefs WHERE person_id = ? LIMIT 1"
        : "SELECT * FROM chart_prefs WHERE person_id IS NULL LIMIT 1",
    )
    .get(...(personId ? [personId] : [])) as Record<string, unknown> | undefined;
  if (!row) {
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
  return {
    personId: row.person_id ? String(row.person_id) : null,
    visibleBodies: JSON.parse(String(row.visible_bodies_json)) as string[],
    showAspects: Boolean(row.show_aspects),
    showFixedStars: Boolean(row.show_fixed_stars),
    houseSystem: String(row.house_system),
    zodiac: row.zodiac as ChartPreference["zodiac"],
    ayanamsha: row.ayanamsha ? String(row.ayanamsha) : null,
  };
}

export function saveChartPrefs(prefs: ChartPreference): ChartPreference {
  const db = getDb();
  if (prefs.personId) {
    db.prepare("DELETE FROM chart_prefs WHERE person_id = ?").run(prefs.personId);
  } else {
    db.prepare("DELETE FROM chart_prefs WHERE person_id IS NULL").run();
  }
  db.prepare(
    `INSERT INTO chart_prefs (id, person_id, visible_bodies_json, show_aspects, show_fixed_stars, house_system, zodiac, ayanamsha)
     VALUES (?, ?, ?, ?, ?, ?, ?, ?)`,
  ).run(
    randomUUID(),
    prefs.personId,
    JSON.stringify(prefs.visibleBodies),
    prefs.showAspects ? 1 : 0,
    prefs.showFixedStars ? 1 : 0,
    prefs.houseSystem,
    prefs.zodiac,
    prefs.ayanamsha,
  );
  return prefs;
}

export function isDemoStore(): boolean {
  const row = getDb()
    .prepare("SELECT value FROM meta WHERE key = 'demo'")
    .get() as { value?: string } | undefined;
  return row?.value === "1" || centerConfig.demoMode;
}
