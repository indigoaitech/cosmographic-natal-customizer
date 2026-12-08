import type { Locale } from "./config";

export type Role = "astrologer" | "participant";

export type PersonRoleTag =
  | "client"
  | "student"
  | "family"
  | "close_contact"
  | "followed";

export type ListKind =
  | "clients"
  | "students"
  | "family"
  | "close_contacts"
  | "favorites"
  | "custom";

export type RelationshipType =
  | "spouse"
  | "mother"
  | "father"
  | "child"
  | "sibling"
  | "other";

export type ChartModelId =
  | "western_natal"
  | "vedic_natal"
  | "combined_western_vedic"
  | "transits"
  | "synastry"
  | "composite"
  | "progressions"
  | "solar_return";

export type ChartModelStatus = "available" | "partial" | "unavailable";

export type InfluenceLevel = "quiet" | "notable" | "strong";

export interface CenterUser {
  id: string;
  email: string;
  displayName: string;
  role: Role;
  locale: Locale;
  personId: string | null;
  createdAt: string;
}

export interface PersonRecord {
  id: string;
  displayName: string;
  photoUrl: string | null;
  birthDate: string | null;
  birthTime: string | null;
  birthCity: string | null;
  birthCountry: string | null;
  timezone: string | null;
  birthTimeConfidence: string | null;
  birthTimeSource: string | null;
  notes: string | null;
  eyeColor: string | null;
  hairColor: string | null;
  roles: PersonRoleTag[];
  linkedAccountUserId: string | null;
  /** Sharing: what this person may see of their own shared content */
  shareChartsWithSelf: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface PersonLink {
  id: string;
  fromPersonId: string;
  toPersonId: string;
  relationship: RelationshipType;
  note: string | null;
}

export interface PeopleList {
  id: string;
  name: string;
  kind: ListKind;
  personIds: string[];
}

export interface Invitation {
  id: string;
  code: string;
  label: string;
  singleUse: boolean;
  expiresAt: string | null;
  requiresApproval: boolean;
  maxUses: number | null;
  useCount: number;
  personId: string | null;
  createdAt: string;
  revoked: boolean;
}

export interface GroupRecord {
  id: string;
  name: string;
  kind: "family" | "students" | "clients" | "custom";
  description: string;
  wallEnabled: boolean;
  memberPersonIds: string[];
}

export interface WallPost {
  id: string;
  groupId: string;
  authorUserId: string;
  title: string;
  body: string;
  kind: "announcement" | "assignment" | "sky" | "discussion";
  createdAt: string;
}

export interface MessageThread {
  id: string;
  participantUserId: string;
  subject: string;
  updatedAt: string;
}

export interface Message {
  id: string;
  threadId: string;
  senderUserId: string;
  body: string;
  createdAt: string;
}

export interface ChartPreference {
  personId: string | null;
  visibleBodies: string[];
  showAspects: boolean;
  showFixedStars: boolean;
  houseSystem: string;
  zodiac: "tropical" | "sidereal";
  ayanamsha: string | null;
}

export interface SessionPayload {
  userId: string;
  role: Role;
  locale: Locale;
  exp: number;
}

export interface InfluenceSummary {
  level: InfluenceLevel;
  labelKey: string;
  detail: string;
}

export interface ChartModelInfo {
  id: ChartModelId;
  status: ChartModelStatus;
  notesKey: string;
}
