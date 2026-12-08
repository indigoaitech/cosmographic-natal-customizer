"use client";

import { FormEvent, useState } from "react";

import { DEFAULT_VISIBLE_BODIES, HOUSE_SYSTEMS } from "@/lib/center/chart-models";
import { useLocale } from "@/lib/center/i18n/LocaleProvider";
import type { ChartPreference } from "@/lib/center/types";

export function SettingsPageClient({ initial }: { initial: ChartPreference }) {
  const { t } = useLocale();
  const [prefs, setPrefs] = useState(initial);
  const [saved, setSaved] = useState(false);

  async function onSave(e: FormEvent) {
    e.preventDefault();
    const res = await fetch("/api/center/preferences", {
      method: "PUT",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ ...prefs, personId: null }),
    });
    if (!res.ok) return;
    const data = await res.json();
    setPrefs(data.prefs);
    setSaved(true);
  }

  function toggleBody(id: string) {
    setPrefs((p) => ({
      ...p,
      visibleBodies: p.visibleBodies.includes(id)
        ? p.visibleBodies.filter((x) => x !== id)
        : [...p.visibleBodies, id],
    }));
    setSaved(false);
  }

  return (
    <div className="ou-fade space-y-6">
      <h1 className="ou-heading text-3xl">{t("navSettings")}</h1>
      <p className="ou-muted text-sm">{t("providerNote")}</p>
      <form className="ou-panel max-w-2xl space-y-4 p-5" onSubmit={onSave}>
        <label className="block">
          <span className="ou-label">{t("houseSystem")}</span>
          <select
            className="ou-input"
            value={prefs.houseSystem}
            onChange={(e) => {
              setPrefs((p) => ({ ...p, houseSystem: e.target.value }));
              setSaved(false);
            }}
          >
            {HOUSE_SYSTEMS.map((h) => (
              <option key={h.id} value={h.id}>
                {h.label}
              </option>
            ))}
          </select>
        </label>
        <label className="block">
          <span className="ou-label">{t("zodiac")}</span>
          <select
            className="ou-input"
            value={prefs.zodiac}
            onChange={(e) => {
              setPrefs((p) => ({
                ...p,
                zodiac: e.target.value as ChartPreference["zodiac"],
              }));
              setSaved(false);
            }}
          >
            <option value="tropical">{t("tropical")}</option>
            <option value="sidereal">{t("sidereal")}</option>
          </select>
        </label>
        <div className="flex flex-wrap gap-4 text-sm">
          <label className="flex items-center gap-2">
            <input
              type="checkbox"
              checked={prefs.showAspects}
              onChange={(e) => {
                setPrefs((p) => ({ ...p, showAspects: e.target.checked }));
                setSaved(false);
              }}
            />
            {t("aspects")}
          </label>
          <label className="flex items-center gap-2">
            <input
              type="checkbox"
              checked={prefs.showFixedStars}
              onChange={(e) => {
                setPrefs((p) => ({ ...p, showFixedStars: e.target.checked }));
                setSaved(false);
              }}
            />
            {t("fixedStars")}
          </label>
        </div>
        <div>
          <p className="ou-label">{t("showLayers")}</p>
          <div className="mt-2 flex flex-wrap gap-2">
            {DEFAULT_VISIBLE_BODIES.map((id) => (
              <label key={id} className="ou-tag cursor-pointer">
                <input
                  type="checkbox"
                  className="mr-1"
                  checked={prefs.visibleBodies.includes(id)}
                  onChange={() => toggleBody(id)}
                />
                {id}
              </label>
            ))}
          </div>
        </div>
        <button type="submit" className="ou-btn-primary">
          {t("save")}
        </button>
        {saved && <p className="text-sm text-[var(--ou-success)]">OK</p>}
      </form>
    </div>
  );
}
