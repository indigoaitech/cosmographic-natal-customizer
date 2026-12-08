/**
 * Single private center configuration for Özlem Uysal.
 * Not a multi-tenant SaaS — values live here (or env) so they are not scattered.
 */

export const CENTER = {
  id: "ozlem-uysal-private",
  slug: "ozlem-uysal",
  name: {
    tr: "Özlem Uysal Özel Astroloji Merkezi",
    en: "Özlem Uysal Private Astrology Center",
  },
  shortName: {
    tr: "Özlem Uysal Merkezi",
    en: "Özlem Uysal Center",
  },
  astrologerDisplayName: "Özlem Uysal",
  /** Authorized astrologer account — only this identity receives admin privileges. */
  astrologerEmail: (
    process.env.CENTER_ASTROLOGER_EMAIL || "ozlem@example.invalid"
  ).toLowerCase(),
  defaultLocale: "tr" as const,
  supportedLocales: ["tr", "en"] as const,
  timezone: "Europe/Istanbul",
  /** Demo passphrase — replace via CENTER_ASTROLOGER_PASS in deployment. */
  astrologerPassEnv: "CENTER_ASTROLOGER_PASS",
  sessionCookie: "ouc_session",
  localeCookie: "ouc_locale",
} as const;

export type CenterLocale = (typeof CENTER.supportedLocales)[number];

export function getAstrologerPass(): string {
  return process.env.CENTER_ASTROLOGER_PASS || "demo-ozlem-only";
}
