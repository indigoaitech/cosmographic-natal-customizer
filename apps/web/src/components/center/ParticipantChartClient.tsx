"use client";

import { useEffect, useState } from "react";
import type { ChartPayload } from "@/lib/chart/types";
import { ChartWheel } from "./ChartWheel";
import { useI18n } from "./I18nProvider";

export function ParticipantChartClient({
  personId,
  personName,
}: {
  personId: string;
  personName: string;
}) {
  const { t } = useI18n();
  const [chart, setChart] = useState<ChartPayload | null>(null);
  const [demo, setDemo] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    fetch("/api/center/chart", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        personId,
        kind: "natal",
        system: "western",
        includeFixedStars: true,
      }),
    })
      .then(async (res) => {
        const data = await res.json();
        if (!res.ok) {
          setError(data.error || "error");
          return;
        }
        if (data.chart) {
          setChart(data.chart);
          setDemo(Boolean(data.demo));
        } else {
          setError(data.message || "unavailable");
        }
      })
      .catch(() => setError("offline"));
  }, [personId]);

  return (
    <div>
      <div className="ouc-topbar">
        <div>
          <h1 className="ouc-h1">{t("nav.myChart")}</h1>
          <p className="ouc-muted">
            {personName} · {t("participant.sharedOnly")}
          </p>
        </div>
      </div>
      {error ? (
        <p className="ouc-muted">
          {error === "forbidden"
            ? t("error.forbidden")
            : error === "offline"
              ? t("error.offline")
              : t("common.unavailable")}
        </p>
      ) : null}
      {chart ? (
        <div className="ouc-grid ouc-grid-2">
          <section className="ouc-panel">
            <ChartWheel chart={chart} demo={demo} />
          </section>
          <section className="ouc-panel">
            <h2 style={{ marginTop: 0 }}>{t("charts.placements")}</h2>
            <table className="ouc-table">
              <thead>
                <tr>
                  <th>Body</th>
                  <th>Sign</th>
                  <th>°</th>
                  <th>H</th>
                </tr>
              </thead>
              <tbody>
                {chart.planets.map((p) => (
                  <tr key={p.id}>
                    <td>{p.name}</td>
                    <td>{p.sign}</td>
                    <td>{p.signDegree.toFixed(2)}</td>
                    <td>{p.house ?? "—"}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </section>
        </div>
      ) : !error ? (
        <p className="ouc-muted">{t("common.loading")}</p>
      ) : null}
    </div>
  );
}
