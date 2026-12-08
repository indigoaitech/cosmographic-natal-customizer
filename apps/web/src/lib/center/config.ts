/**
 * Single private center configuration.
 * Not multi-tenant SaaS — one center, env-overridable identity.
 */

export const centerConfig = {
  id: "ozlem-uysal-private",
  slug: "ozlem-uysal",
  name: {
    tr: "Özlem Uysal Özel Astroloji Merkezi",
    en: "Özlem Uysal Private Astrology Center",
  },
  astrologerDisplayName: "Özlem Uysal",
  defaultLocale: "tr" as const,
  supportedLocales: ["tr", "en"] as const,
  /** Demo credentials only when env is unset — never for production. */
  demoMode: process.env.CENTER_DEMO_MODE !== "0",
  sessionCookie: "ou_center_session",
  sessionTtlDays: 14,
  dataDirEnv: "CENTER_DATABASE_PATH",
} as const;

export type Locale = (typeof centerConfig.supportedLocales)[number];

export function getAstrologerCredentials() {
  return {
    email: (
      process.env.CENTER_ASTROLOGER_EMAIL || "ozlem@example.invalid"
    ).toLowerCase(),
    password: process.env.CENTER_ASTROLOGER_PASSWORD || "demo-change-me",
    usingDefaults:
      !process.env.CENTER_ASTROLOGER_EMAIL ||
      !process.env.CENTER_ASTROLOGER_PASSWORD,
  };
}

export function getSessionSecret(): string {
  return (
    process.env.CENTER_SESSION_SECRET ||
    "demo-center-session-secret-not-for-production"
  );
}
