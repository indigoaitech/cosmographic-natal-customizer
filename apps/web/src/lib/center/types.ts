import type { CenterLocale } from "./config";

export type UserRole = "astrologer" | "participant";

export type PersonRole =
  | "client"
  | "student"
  | "family"
  | "close_contact"
  | "followed";

export type RelationshipType =
  | "spouse"
  | "mother"
  | "father"
  | "child"
  | "sibling"
  | "other";

export type BirthTimeConfidence =
  | "exact"
  | "approximate"
  | "unknown"
  | "rectified";

export type ChartSystem = "western" | "vedic" | "combined";

export type ChartKind =
  | "natal"
  | "transit"
  | "synastry"
  | "composite"
  | "progression"
  | "solar_return"
  | "family_link";

export type ChartCapability = "available" | "partial" | "unavailable";

export interface PersonProfile {
  id: string;
  displayName: string;
  photoUrl?: string;
  birthDate?: string; // YYYY-MM-DD
  birthTime?: string; // HH:mm
  birthPlace?: string;
  timezone?: string;
  birthTimeConfidence?: BirthTimeConfidence;
  birthTimeSource?: string;
  notes?: string;
  eyeColor?: string;
  hairColor?: string;
  roles: PersonRole[];
  listIds: string[];
  groupIds: string[];
  linkedUserId?: string;
  createdAt: string;
  updatedAt: string;
}

export interface PersonLink {
  id: string;
  fromPersonId: string;
  toPersonId: string;
  relationship: RelationshipType;
  note?: string;
}

export interface PersonList {
  id: string;
  name: string;
  kind: "clients" | "students" | "family" | "close_contacts" | "favorites" | "custom";
  description?: string;
}

export interface Group {
  id: string;
  name: string;
  kind: "family" | "students" | "clients" | "custom";
  description?: string;
  wallEnabled: boolean;
  memberPersonIds: string[];
}

export interface Invitation {
  id: string;
  code: string;
  createdAt: string;
  expiresAt?: string;
  singleUse: boolean;
  usedAt?: string;
  usedByUserId?: string;
  requiresApproval: boolean;
  status: "active" | "pending_approval" | "approved" | "revoked" | "expired" | "used";
  intendedPersonId?: string;
  note?: string;
  sharingDisclosure: {
    shareBirthDataWithAstrologer: boolean;
    shareWithGroups: boolean;
  };
}

export interface CenterUser {
  id: string;
  email: string;
  displayName: string;
  role: UserRole;
  personId?: string;
  locale: CenterLocale;
  passwordHash?: string; // demo only — never log
  approved: boolean;
  createdAt: string;
}

export interface MessageThread {
  id: string;
  kind: "direct" | "group";
  participantUserIds: string[];
  groupId?: string;
  title: string;
  updatedAt: string;
}

export interface Message {
  id: string;
  threadId: string;
  senderUserId: string;
  body: string;
  createdAt: string;
  kind: "message" | "reminder" | "interpretation" | "announcement" | "assignment";
}

export interface WallPost {
  id: string;
  groupId: string;
  authorUserId: string;
  title: string;
  body: string;
  kind: "sky" | "announcement" | "discussion" | "assignment";
  createdAt: string;
}

export interface ChartPreference {
  id: string;
  scope: "default" | "person" | "chart";
  personId?: string;
  system: ChartSystem;
  houseSystem: string;
  zodiac: "tropical" | "sidereal";
  ayanamsha?: string;
  bodies: string[];
  showAspects: boolean;
  showFixedStars: boolean;
  aspectOrbs?: Record<string, number>;
}

export interface SharedChartAccess {
  id: string;
  personId: string;
  viewerUserId: string;
  chartKinds: ChartKind[];
  note?: string;
}

export interface SessionRecord {
  id: string;
  userId: string;
  createdAt: string;
  expiresAt: string;
}

export interface CenterStore {
  version: 1;
  users: CenterUser[];
  people: PersonProfile[];
  links: PersonLink[];
  lists: PersonList[];
  groups: Group[];
  invitations: Invitation[];
  threads: MessageThread[];
  messages: Message[];
  posts: WallPost[];
  chartPreferences: ChartPreference[];
  sharedAccess: SharedChartAccess[];
  sessions: SessionRecord[];
}

export interface InfluenceSummary {
  id: string;
  personId: string;
  label: string;
  level: "calm" | "active" | "intense";
  body: string;
  natalPoint: string;
  at: string;
  reason: string;
  demo: boolean;
}
