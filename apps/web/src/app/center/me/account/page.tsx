"use client";

import { useEffect, useState } from "react";
import { useI18n } from "@/components/center/I18nProvider";

export default function AccountPage() {
  const { t, locale, setLocale } = useI18n();
  const [email, setEmail] = useState("");
  const [name, setName] = useState("");

  useEffect(() => {
    fetch("/api/center/session")
      .then((r) => r.json())
      .then((data) => {
        setEmail(data.user?.email || "");
        setName(data.user?.displayName || "");
      })
      .catch(() => undefined);
  }, []);

  return (
    <div>
      <div className="ouc-topbar">
        <h1 className="ouc-h1">{t("settings.title")}</h1>
      </div>
      <section className="ouc-panel">
        <p>
          <strong>{name}</strong>
        </p>
        <p className="ouc-muted">{email}</p>
        <p className="ouc-notice">{t("auth.sharingBody")}</p>
        <div className="ouc-field">
          <label className="ouc-label">{t("settings.locale")}</label>
          <select
            className="ouc-select"
            value={locale}
            onChange={(e) => setLocale(e.target.value === "en" ? "en" : "tr")}
          >
            <option value="tr">{t("lang.tr")}</option>
            <option value="en">{t("lang.en")}</option>
          </select>
        </div>
        <button type="button" className="ouc-btn" disabled>
          {t("settings.endConnection")}
        </button>
      </section>
    </div>
  );
}
