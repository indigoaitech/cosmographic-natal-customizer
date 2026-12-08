"use client";

import { FormEvent, useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import { CENTER } from "@/lib/center/config";
import { useI18n } from "@/components/center/I18nProvider";

export default function CenterGatePage() {
  const { t, locale, setLocale } = useI18n();
  const router = useRouter();
  const [mode, setMode] = useState<"astrologer" | "participant" | "join">(
    "astrologer",
  );
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    fetch("/api/center/session")
      .then((r) => r.json())
      .then((data) => {
        if (data.user?.role === "astrologer") router.replace("/center/admin");
        if (data.user?.role === "participant") router.replace("/center/me");
      })
      .catch(() => undefined);
  }, [router]);

  async function onSubmit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    setLoading(true);
    setError(null);
    const fd = new FormData(e.currentTarget);
    let action = "astrologer_signin";
    if (mode === "participant") action = "participant_signin";
    if (mode === "join") action = "join_invite";
    const payload: Record<string, string> = {
      action,
      email: String(fd.get("email") || ""),
      password: String(fd.get("password") || ""),
    };
    if (mode === "join") {
      payload.code = String(fd.get("code") || "");
      payload.displayName = String(fd.get("displayName") || "");
    }
    try {
      const res = await fetch("/api/center/session", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload),
      });
      const data = await res.json();
      if (!res.ok) {
        setError(data.error || "error");
        return;
      }
      router.push(data.role === "astrologer" ? "/center/admin" : "/center/me");
      router.refresh();
    } catch {
      setError("offline");
    } finally {
      setLoading(false);
    }
  }

  const brand = locale === "tr" ? CENTER.name.tr : CENTER.name.en;

  return (
    <div className="ouc-root">
      <div className="ouc-gate ouc-panel ouc-fade">
        <p className="ouc-muted" style={{ marginTop: 0 }}>
          {t("app.tagline")}
        </p>
        <h1 className="ouc-h1">{brand}</h1>
        <div style={{ display: "flex", gap: "0.4rem", margin: "1rem 0" }}>
          {(
            [
              ["astrologer", "auth.astrologer"],
              ["join", "auth.participant"],
              ["participant", "auth.signIn"],
            ] as const
          ).map(([id, key]) => (
            <button
              key={id}
              type="button"
              className="ouc-btn"
              data-active={mode === id ? "true" : "false"}
              onClick={() => setMode(id)}
              style={{
                background:
                  mode === id ? "rgba(212,175,106,0.25)" : undefined,
              }}
            >
              {t(key)}
            </button>
          ))}
        </div>

        <p className="ouc-notice">{t("auth.demoNotice")}</p>
        <div className="ouc-panel" style={{ marginBottom: "1rem" }}>
          <strong>{t("auth.sharingTitle")}</strong>
          <p className="ouc-muted" style={{ marginBottom: 0 }}>
            {t("auth.sharingBody")}
          </p>
        </div>

        <form onSubmit={onSubmit}>
          {mode === "join" ? (
            <>
              <div className="ouc-field">
                <label className="ouc-label" htmlFor="code">
                  {t("auth.inviteCode")}
                </label>
                <input
                  id="code"
                  name="code"
                  className="ouc-input"
                  required
                  defaultValue="DEMOJOIN1"
                />
              </div>
              <div className="ouc-field">
                <label className="ouc-label" htmlFor="displayName">
                  {t("auth.displayName")}
                </label>
                <input
                  id="displayName"
                  name="displayName"
                  className="ouc-input"
                  required
                />
              </div>
            </>
          ) : null}
          <div className="ouc-field">
            <label className="ouc-label" htmlFor="email">
              {t("auth.email")}
            </label>
            <input
              id="email"
              name="email"
              type="email"
              className="ouc-input"
              required
              defaultValue={
                mode === "astrologer" ? CENTER.astrologerEmail : ""
              }
            />
          </div>
          <div className="ouc-field">
            <label className="ouc-label" htmlFor="password">
              {t("auth.password")}
            </label>
            <input
              id="password"
              name="password"
              type="password"
              className="ouc-input"
              required
              defaultValue={mode === "astrologer" ? "demo-ozlem-only" : ""}
            />
          </div>
          {error ? (
            <p style={{ color: "var(--ouc-danger)", fontSize: "0.9rem" }}>
              {error === "unauthorized"
                ? t("auth.unauthorized")
                : error === "offline"
                  ? t("error.offline")
                  : t("common.error")}
            </p>
          ) : null}
          <button
            type="submit"
            className="ouc-btn ouc-btn-primary"
            disabled={loading}
            style={{ width: "100%" }}
          >
            {loading
              ? t("common.loading")
              : mode === "join"
                ? t("auth.join")
                : t("auth.signIn")}
          </button>
        </form>

        <div style={{ marginTop: "1rem" }}>
          <label className="ouc-label" htmlFor="gate-lang">
            {t("lang.switch")}
          </label>
          <select
            id="gate-lang"
            className="ouc-select"
            value={locale}
            onChange={(e) => setLocale(e.target.value === "en" ? "en" : "tr")}
          >
            <option value="tr">{t("lang.tr")}</option>
            <option value="en">{t("lang.en")}</option>
          </select>
        </div>
      </div>
    </div>
  );
}
