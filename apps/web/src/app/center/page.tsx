"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { FormEvent, useState } from "react";

import { centerConfig, type Locale } from "@/lib/center/config";
import { LocaleProvider, useLocale } from "@/lib/center/i18n/LocaleProvider";

export default function CenterGatePage() {
  const [locale, setLocale] = useState<Locale>(centerConfig.defaultLocale);
  return (
    <LocaleProvider initialLocale={locale} onLocaleChange={setLocale}>
      <GateInner />
    </LocaleProvider>
  );
}

function GateInner() {
  const { t, locale, setLocale } = useLocale();
  const router = useRouter();
  const [tab, setTab] = useState<"astrologer" | "join" | "participant">(
    "astrologer",
  );
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  async function onAstrologer(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    setLoading(true);
    setError(null);
    const fd = new FormData(e.currentTarget);
    const res = await fetch("/api/center/session", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        mode: "astrologer",
        email: fd.get("email"),
        password: fd.get("password"),
      }),
    });
    setLoading(false);
    if (!res.ok) {
      setError(t("unauthorized"));
      return;
    }
    router.push("/center/admin");
    router.refresh();
  }

  async function onJoin(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    setLoading(true);
    setError(null);
    const fd = new FormData(e.currentTarget);
    const res = await fetch("/api/center/session", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        mode: "participant",
        code: fd.get("code"),
        email: fd.get("email"),
        displayName: fd.get("displayName"),
        password: fd.get("password"),
      }),
    });
    setLoading(false);
    if (!res.ok) {
      setError(t("error"));
      return;
    }
    router.push("/center/app");
    router.refresh();
  }

  async function onParticipantLogin(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    setLoading(true);
    setError(null);
    const fd = new FormData(e.currentTarget);
    const res = await fetch("/api/center/session", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        mode: "participant_login",
        email: fd.get("email"),
        password: fd.get("password"),
      }),
    });
    setLoading(false);
    if (!res.ok) {
      setError(t("unauthorized"));
      return;
    }
    router.push("/center/app");
    router.refresh();
  }

  return (
    <div className="ou-root">
      <div className="mx-auto flex min-h-screen max-w-5xl flex-col justify-center px-4 py-16 sm:px-6">
        <div className="ou-fade mb-10 max-w-2xl">
          <p className="font-[family-name:var(--font-display)] text-5xl leading-none tracking-tight text-[var(--ou-text)] sm:text-6xl">
            {t("brand")}
          </p>
          <p className="mt-3 text-lg text-[var(--ou-amber-soft)]">
            {t("brandSubtitle")}
          </p>
          <p className="mt-4 max-w-xl text-[var(--ou-muted)]">{t("tagline")}</p>
        </div>

        <div className="ou-panel ou-fade grid gap-8 p-6 sm:grid-cols-[1.1fr_0.9fr] sm:p-8">
          <div>
            <div className="mb-4 flex flex-wrap gap-2">
              {(
                [
                  ["astrologer", "loginAstrologer"],
                  ["join", "loginParticipant"],
                  ["participant", "signIn"],
                ] as const
              ).map(([id, key]) => (
                <button
                  key={id}
                  type="button"
                  className={`rounded-md px-3 py-2 text-sm ${
                    tab === id
                      ? "bg-[var(--ou-amber)]/15 text-[var(--ou-amber)]"
                      : "text-[var(--ou-muted)]"
                  }`}
                  onClick={() => setTab(id)}
                >
                  {t(key)}
                </button>
              ))}
            </div>

            {tab === "astrologer" && (
              <form className="space-y-3" onSubmit={onAstrologer}>
                <label className="block">
                  <span className="ou-label">{t("email")}</span>
                  <input
                    className="ou-input"
                    name="email"
                    type="email"
                    required
                    defaultValue="ozlem@example.invalid"
                    autoComplete="username"
                  />
                </label>
                <label className="block">
                  <span className="ou-label">{t("password")}</span>
                  <input
                    className="ou-input"
                    name="password"
                    type="password"
                    required
                    defaultValue="demo-change-me"
                    autoComplete="current-password"
                  />
                </label>
                <button className="ou-btn-primary w-full" disabled={loading}>
                  {loading ? t("loading") : t("signIn")}
                </button>
              </form>
            )}

            {tab === "join" && (
              <form className="space-y-3" onSubmit={onJoin}>
                <label className="block">
                  <span className="ou-label">{t("inviteCode")}</span>
                  <input
                    className="ou-input"
                    name="code"
                    required
                    defaultValue="OZLEM-DEMO"
                    autoComplete="off"
                  />
                </label>
                <label className="block">
                  <span className="ou-label">{t("displayName")}</span>
                  <input className="ou-input" name="displayName" required />
                </label>
                <label className="block">
                  <span className="ou-label">{t("email")}</span>
                  <input className="ou-input" name="email" type="email" required />
                </label>
                <label className="block">
                  <span className="ou-label">{t("password")}</span>
                  <input
                    className="ou-input"
                    name="password"
                    type="password"
                    required
                    minLength={4}
                  />
                </label>
                <button className="ou-btn-primary w-full" disabled={loading}>
                  {loading ? t("loading") : t("join")}
                </button>
              </form>
            )}

            {tab === "participant" && (
              <form className="space-y-3" onSubmit={onParticipantLogin}>
                <label className="block">
                  <span className="ou-label">{t("email")}</span>
                  <input className="ou-input" name="email" type="email" required />
                </label>
                <label className="block">
                  <span className="ou-label">{t("password")}</span>
                  <input
                    className="ou-input"
                    name="password"
                    type="password"
                    required
                  />
                </label>
                <button className="ou-btn-primary w-full" disabled={loading}>
                  {loading ? t("loading") : t("signIn")}
                </button>
              </form>
            )}

            {error && (
              <p className="mt-3 text-sm text-[var(--ou-strong)]" role="alert">
                {error}
              </p>
            )}
          </div>

          <aside className="space-y-4 text-sm text-[var(--ou-muted)]">
            <label className="block max-w-[12rem]">
              <span className="ou-label">{t("language")}</span>
              <select
                className="ou-input"
                value={locale}
                onChange={(e) => setLocale(e.target.value as Locale)}
              >
                <option value="tr">{t("turkish")}</option>
                <option value="en">{t("english")}</option>
              </select>
            </label>
            <p>{t("sharingExplain")}</p>
            <p>{t("demoBanner")}</p>
            <p>{t("providerNote")}</p>
            <Link href="/" className="inline-block underline underline-offset-2">
              {t("cosmographicLink")}
            </Link>
          </aside>
        </div>
      </div>
    </div>
  );
}
