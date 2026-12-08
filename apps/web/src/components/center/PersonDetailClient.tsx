"use client";

import { FormEvent, useMemo, useState } from "react";

import { CenterChartWheel } from "@/components/center/CenterChartWheel";
import { PlacementTable } from "@/components/center/PlacementTable";
import {
  CHART_MODELS,
  DEFAULT_VISIBLE_BODIES,
  HOUSE_SYSTEMS,
} from "@/lib/center/chart-models";
import { useLocale } from "@/lib/center/i18n/LocaleProvider";
import type { MessageKey } from "@/lib/center/i18n/dictionaries";
import type {
  ChartModelInfo,
  PersonLink,
  PersonRecord,
  RelationshipType,
} from "@/lib/center/types";
import type { ChartPayload } from "@/lib/chart/types";

const MODEL_LABEL: Record<string, MessageKey> = {
  western_natal: "westernNatal",
  vedic_natal: "vedicNatal",
  combined_western_vedic: "combinedMode",
  transits: "transits",
  synastry: "synastry",
  composite: "composite",
  progressions: "progressions",
  solar_return: "solarReturn",
};

const STATUS_LABEL: Record<string, MessageKey> = {
  available: "statusAvailable",
  partial: "statusPartial",
  unavailable: "statusUnavailable",
};

const REL_LABEL: Record<RelationshipType, MessageKey> = {
  spouse: "rel_spouse",
  mother: "rel_mother",
  father: "rel_father",
  child: "rel_child",
  sibling: "rel_sibling",
  other: "rel_other",
};

export function PersonDetailClient({
  person,
  links,
  otherPeople,
  chartModels,
}: {
  person: PersonRecord;
  links: PersonLink[];
  otherPeople: PersonRecord[];
  chartModels: ChartModelInfo[];
}) {
  const { t, formatDate } = useLocale();
  const [mode, setMode] = useState("western_natal");
  const [houseSystem, setHouseSystem] = useState("P");
  const [visibleBodies, setVisibleBodies] = useState(DEFAULT_VISIBLE_BODIES);
  const [showAspects, setShowAspects] = useState(true);
  const [showFixedStars, setShowFixedStars] = useState(true);
  const [advanced, setAdvanced] = useState(false);
  const [chart, setChart] = useState<ChartPayload | null>(null);
  const [vedicChart, setVedicChart] = useState<ChartPayload | null>(null);
  const [source, setSource] = useState<"live" | "offline" | null>(null);
  const [audit, setAudit] = useState<Record<string, unknown> | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [linkNote, setLinkNote] = useState(links);

  const model = useMemo(
    () => chartModels.find((m) => m.id === mode) || CHART_MODELS[0]!,
    [chartModels, mode],
  );

  async function loadChart(selectedMode = mode) {
    const info = chartModels.find((m) => m.id === selectedMode);
    if (!info || info.status === "unavailable") {
      setError(t("statusUnavailable"));
      setChart(null);
      setVedicChart(null);
      return;
    }
    setLoading(true);
    setError(null);
    try {
      if (selectedMode === "combined_western_vedic") {
        const [west, vedic] = await Promise.all([
          fetch("/api/center/chart", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({
              personId: person.id,
              mode: "western_natal",
              houseSystem,
              includeFixedStars: showFixedStars,
            }),
          }),
          fetch("/api/center/chart", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({
              personId: person.id,
              mode: "vedic_natal",
              houseSystem,
              includeFixedStars: showFixedStars,
            }),
          }),
        ]);
        if (!west.ok || !vedic.ok) throw new Error("chart");
        const w = await west.json();
        const v = await vedic.json();
        setChart(w.chart);
        setVedicChart(v.chart);
        setSource(w.source);
        setAudit(w.audit);
      } else if (selectedMode === "synastry") {
        setError(t("statusPartial"));
        setChart(null);
        setVedicChart(null);
      } else {
        const res = await fetch("/api/center/chart", {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({
            personId: person.id,
            mode: selectedMode,
            houseSystem,
            includeFixedStars: showFixedStars,
          }),
        });
        if (!res.ok) throw new Error("chart");
        const data = await res.json();
        setChart(data.chart);
        setVedicChart(null);
        setSource(data.source);
        setAudit(data.audit);
      }
    } catch {
      setError(t("disconnected"));
    } finally {
      setLoading(false);
    }
  }

  async function onLink(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    const fd = new FormData(e.currentTarget);
    const res = await fetch(`/api/center/people/${person.id}`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        action: "link",
        toPersonId: fd.get("toPersonId"),
        relationship: fd.get("relationship"),
        note: fd.get("note"),
      }),
    });
    if (!res.ok) return;
    const data = await res.json();
    setLinkNote((prev) => [...prev, data.link]);
    e.currentTarget.reset();
  }

  function toggleBody(id: string) {
    setVisibleBodies((prev) =>
      prev.includes(id) ? prev.filter((x) => x !== id) : [...prev, id],
    );
  }

  return (
    <div className="ou-fade space-y-8">
      <header className="space-y-2">
        <h1 className="ou-heading text-3xl">{person.displayName}</h1>
        <p className="ou-muted text-sm">
          {person.birthDate ? formatDate(person.birthDate) : "—"}
          {person.birthTime ? ` · ${person.birthTime}` : ""}
          {person.birthCity
            ? ` · ${person.birthCity}, ${person.birthCountry}`
            : ""}
        </p>
        {person.notes && <p className="text-sm text-[var(--ou-text)]">{person.notes}</p>}
      </header>

      <section className="ou-panel space-y-4 p-5">
        <h2 className="ou-heading text-xl">{t("chartModels")}</h2>
        <p className="ou-muted text-sm">{t("combinedExplain")}</p>
        <div className="flex flex-wrap gap-2">
          {chartModels.map((m) => (
            <button
              key={m.id}
              type="button"
              className={`rounded-md border px-3 py-2 text-sm ${
                mode === m.id
                  ? "border-[var(--ou-amber)] bg-[var(--ou-amber)]/10 text-[var(--ou-amber)]"
                  : "border-[var(--ou-border)] text-[var(--ou-muted)]"
              }`}
              onClick={() => setMode(m.id)}
            >
              {t(MODEL_LABEL[m.id])}
              <span className="ml-2 text-[10px] uppercase tracking-wide opacity-70">
                {t(STATUS_LABEL[m.status])}
              </span>
            </button>
          ))}
        </div>

        <div className="grid gap-4 sm:grid-cols-2">
          <div>
            <h3 className="ou-label">{t("commonSettings")}</h3>
            <label className="mt-2 block">
              <span className="ou-label">{t("houseSystem")}</span>
              <select
                className="ou-input"
                value={houseSystem}
                onChange={(e) => setHouseSystem(e.target.value)}
              >
                {HOUSE_SYSTEMS.map((h) => (
                  <option key={h.id} value={h.id}>
                    {h.label}
                  </option>
                ))}
              </select>
            </label>
            <div className="mt-3 flex flex-wrap gap-3 text-sm">
              <label className="flex items-center gap-2">
                <input
                  type="checkbox"
                  checked={showAspects}
                  onChange={(e) => setShowAspects(e.target.checked)}
                />
                {t("aspects")}
              </label>
              <label className="flex items-center gap-2">
                <input
                  type="checkbox"
                  checked={showFixedStars}
                  onChange={(e) => setShowFixedStars(e.target.checked)}
                />
                {t("fixedStars")}
              </label>
            </div>
          </div>
          <div>
            <button
              type="button"
              className="ou-btn-ghost"
              onClick={() => setAdvanced((v) => !v)}
            >
              {t("advancedSettings")}
            </button>
            {advanced && (
              <div className="mt-3 flex flex-wrap gap-2">
                {DEFAULT_VISIBLE_BODIES.map((id) => (
                  <label key={id} className="ou-tag cursor-pointer">
                    <input
                      type="checkbox"
                      className="mr-1"
                      checked={visibleBodies.includes(id)}
                      onChange={() => toggleBody(id)}
                    />
                    {id}
                  </label>
                ))}
              </div>
            )}
          </div>
        </div>

        <button
          type="button"
          className="ou-btn-primary"
          disabled={loading || model.status === "unavailable"}
          onClick={() => loadChart(mode)}
        >
          {loading ? t("loading") : t("viewChart")}
        </button>
        {error && <p className="text-sm text-[var(--ou-strong)]">{error}</p>}
        {source && (
          <p className="text-xs text-[var(--ou-muted)]">
            {source === "live" ? t("realChartLabel") : t("fallbackChartLabel")}
          </p>
        )}
        {audit && (
          <dl className="grid gap-2 text-xs text-[var(--ou-muted)] sm:grid-cols-3">
            <div>
              <dt className="ou-label">{t("zodiac")}</dt>
              <dd>{String(audit.zodiac)}</dd>
            </div>
            <div>
              <dt className="ou-label">{t("ayanamsha")}</dt>
              <dd>{String(audit.ayanamsha ?? "—")}</dd>
            </div>
            <div>
              <dt className="ou-label">{t("calculationMethod")}</dt>
              <dd>{String(audit.calculationMethod)}</dd>
            </div>
          </dl>
        )}
      </section>

      {chart && (
        <section className="grid gap-6 lg:grid-cols-[1.1fr_0.9fr]">
          <CenterChartWheel
            chart={chart}
            visibleBodies={visibleBodies}
            showAspects={showAspects}
            showFixedStars={showFixedStars}
          />
          <PlacementTable
            chart={chart}
            visibleBodies={visibleBodies}
            showFixedStars={showFixedStars}
          />
        </section>
      )}

      {vedicChart && (
        <section className="space-y-3">
          <h2 className="ou-heading text-xl">{t("vedicNatal")}</h2>
          <p className="ou-muted text-sm">{t("combinedExplain")}</p>
          <div className="grid gap-6 lg:grid-cols-[1.1fr_0.9fr]">
            <CenterChartWheel
              chart={vedicChart}
              visibleBodies={visibleBodies}
              showAspects={showAspects}
              showFixedStars={showFixedStars}
            />
            <PlacementTable
              chart={vedicChart}
              visibleBodies={visibleBodies}
              showFixedStars={showFixedStars}
            />
          </div>
        </section>
      )}

      <section className="ou-panel space-y-4 p-5">
        <h2 className="ou-heading text-xl">{t("linkedFamily")}</h2>
        <p className="ou-muted text-sm">{t("linkDoesNotShare")}</p>
        <ul className="space-y-2 text-sm">
          {linkNote.map((l) => {
            const other = otherPeople.find((p) => p.id === l.toPersonId);
            return (
              <li key={l.id}>
                {t(REL_LABEL[l.relationship])} →{" "}
                {other?.displayName || l.toPersonId}
              </li>
            );
          })}
          {linkNote.length === 0 && <li className="ou-muted">{t("empty")}</li>}
        </ul>
        <form className="grid gap-3 sm:grid-cols-3" onSubmit={onLink}>
          <select className="ou-input" name="toPersonId" required>
            {otherPeople.map((p) => (
              <option key={p.id} value={p.id}>
                {p.displayName}
              </option>
            ))}
          </select>
          <select className="ou-input" name="relationship" defaultValue="mother">
            {(Object.keys(REL_LABEL) as RelationshipType[]).map((r) => (
              <option key={r} value={r}>
                {t(REL_LABEL[r])}
              </option>
            ))}
          </select>
          <button type="submit" className="ou-btn-ghost">
            {t("addLink")}
          </button>
        </form>
      </section>

      <p className="text-xs text-[var(--ou-muted)]">{t("interpretationDisclaimer")}</p>
    </div>
  );
}
