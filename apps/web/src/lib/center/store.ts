import { promises as fs } from "fs";
import path from "path";
import { createSeedStore } from "./seed";
import type { CenterStore } from "./types";

const DATA_DIR =
  process.env.CENTER_DATA_DIR ||
  path.join(process.cwd(), ".data", "center");
const STORE_FILE = path.join(DATA_DIR, "store.json");

let memory: CenterStore | null = null;
let writeChain: Promise<void> = Promise.resolve();

async function ensureDir() {
  await fs.mkdir(DATA_DIR, { recursive: true });
}

export async function readStore(): Promise<CenterStore> {
  if (memory) return structuredClone(memory);
  try {
    const raw = await fs.readFile(STORE_FILE, "utf8");
    memory = JSON.parse(raw) as CenterStore;
    return structuredClone(memory);
  } catch {
    memory = createSeedStore();
    await persist(memory);
    return structuredClone(memory);
  }
}

async function persist(store: CenterStore): Promise<void> {
  await ensureDir();
  const tmp = `${STORE_FILE}.tmp`;
  await fs.writeFile(tmp, JSON.stringify(store, null, 2), "utf8");
  await fs.rename(tmp, STORE_FILE);
}

export async function updateStore(
  mutator: (store: CenterStore) => void | Promise<void>,
): Promise<CenterStore> {
  const run = writeChain.then(async () => {
    const store = await readStore();
    await mutator(store);
    memory = store;
    await persist(store);
    return structuredClone(store);
  });
  writeChain = run.then(
    () => undefined,
    () => undefined,
  );
  return run;
}

export async function resetStore(): Promise<CenterStore> {
  memory = createSeedStore();
  await persist(memory);
  return structuredClone(memory);
}
