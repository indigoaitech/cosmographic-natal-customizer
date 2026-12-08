/** Demo password hashing — replace with a proper auth provider before production. */

export async function hashSecret(value: string): Promise<string> {
  const data = new TextEncoder().encode(`ouc:${value}`);
  const digest = await crypto.subtle.digest("SHA-256", data);
  return Array.from(new Uint8Array(digest))
    .map((b) => b.toString(16).padStart(2, "0"))
    .join("");
}

export async function verifySecret(
  value: string,
  hash: string | undefined,
): Promise<boolean> {
  if (!hash) return false;
  const next = await hashSecret(value);
  return next === hash;
}
