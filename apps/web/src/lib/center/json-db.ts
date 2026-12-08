/**
 * Portable JSON document store for the private center.
 * Avoids node:sqlite so Vercel (and older Node) builds stay green.
 * On Vercel, persists under /tmp (ephemeral per instance — demo mode).
 */
import fs from "node:fs";
import path from "node:path";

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
  WallPost,
} from "./types";

export type CenterDb = {
  meta: Record<string, string>;
  users: Array<CenterUser & { passwordHash: string | null }>;
  people: PersonRecord[];
  links: PersonLink[];
  lists: PeopleList[];
  invitations: Invitation[];
  groups: GroupRecord[];
  wallPosts: WallPost[];
  threads: MessageThread[];
  messages: Message[];
  chartPrefs: ChartPreference[];
};

let cache: CenterDb | null = null;
let resolvedPath: string | null = null;

function resolvePath(): string {
  if (resolvedPath) return resolvedPath;
  const configured = process.env[centerConfig.dataDirEnv]?.trim();
  if (configured) {
    resolvedPath = configured.endsWith(".json")
      ? configured
      : path.join(configured, "center.json");
    return resolvedPath;
  }
  if (process.env.VERCEL || process.env.AWS_LAMBDA_FUNCTION_NAME) {
    resolvedPath = path.join("/tmp", "ozlem-center.json");
    return resolvedPath;
  }
  const dir = path.join(/*turbopackIgnore: true*/ process.cwd(), "data");
  fs.mkdirSync(dir, { recursive: true });
  resolvedPath = path.join(dir, "center.json");
  return resolvedPath;
}

export function emptyDb(): CenterDb {
  return {
    meta: {},
    users: [],
    people: [],
    links: [],
    lists: [],
    invitations: [],
    groups: [],
    wallPosts: [],
    threads: [],
    messages: [],
    chartPrefs: [],
  };
}

export function loadDb(): CenterDb {
  if (cache) return cache;
  const file = resolvePath();
  try {
    if (fs.existsSync(file)) {
      cache = JSON.parse(fs.readFileSync(file, "utf8")) as CenterDb;
      return cache;
    }
  } catch {
    /* fall through to empty */
  }
  cache = emptyDb();
  return cache;
}

export function saveDb(db: CenterDb): void {
  cache = db;
  const file = resolvePath();
  try {
    fs.mkdirSync(path.dirname(file), { recursive: true });
    fs.writeFileSync(file, JSON.stringify(db), "utf8");
  } catch (err) {
    // Read-only FS: keep in-memory cache for this process
    if (process.env.NODE_ENV !== "production") {
      console.warn("[center] persist skipped", (err as Error).message);
    }
  }
}

export function mutateDb(mutator: (db: CenterDb) => void): CenterDb {
  const db = loadDb();
  mutator(db);
  saveDb(db);
  return db;
}
