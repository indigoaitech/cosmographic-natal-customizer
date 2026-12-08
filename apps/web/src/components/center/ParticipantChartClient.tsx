"use client";

import { useState } from "react";

import { CenterChartWheel } from "@/components/center/CenterChartWheel";
import { PlacementTable } from "@/components/center/PlacementTable";
import { DEFAULT_VISIBLE_BODIES } from "@/lib/center/chart-models";
import { useLocale } from "@/lib/center/i18n/LocaleProvider";
import type { PersonRecord } from "@/lib/center/types";
import type { ChartPayload } from "@/lib/chart/types";

export function ParticipantChartClient({ person }: { person: PersonRecord }) {
  const { t } = useLocale();
  const [chart, setChart] = useState<ChartPayload | null>(null);
  const [source, setSource] = useState<"live" | "offline" | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  async function load() {
    setLoading(true);
    setError(null);
    try {
      const res = await fetch("/api/center/chart", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          personId: person.id,
          mode: "western_natal",
          includeFixedStars: true,
        }),
      });
      if (!res.ok) throw new Error("fail");
      const data = await res.json();
      setChart(data.chart);
      setSource(data.source);
    } catch {
      setError(t("disconnected"));
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="ou-fade space-y-6">
      <div>
        <h1 className="ou-heading text-3xl">{t("navMyChart")}</h1>
        <p className="ou-muted mt-1">{person.displayName}</p>
      </div>
      <button type="button" className="ou-btn-primary" disabled={loading} onClick={load}>
        {loading ? t("loading") : t("viewChart")}
      </button>
      {error && <p className="text-sm text-[var(--ou-strong)]">{error}</p>}
      {source && (
        <p className="text-xs text-[var(--ou-muted)]">
          {source === "live" ? t("realChartLabel") : t("fallbackChartLabel")}
        </p>
      )}
      {chart && (
        <div className="grid gap-6 lg:grid-cols-[1.1fr_0.9fr]">
          <CenterChartWheel
            chart={chart}
            visibleBodies={DEFAULT_VISIBLE_BODIES}
            showAspects
            showFixedStars
          />
          <PlacementTable
            chart={chart}
            visibleBodies={DEFAULT_VISIBLE_BODIES}
            showFixedStars
          />
        </div>
      )}
      <p className="text-xs text-[var(--ou-muted)]">{t("interpretationDisclaimer")}</p>
    </div>
  );
}
