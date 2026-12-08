"use client";

import { useEffect, useState } from "react";
import { useI18n } from "@/components/center/I18nProvider";

type Influence = {
  id: string;
  at: string;
  transitBody: string;
  natalPoint: string;
  aspect: string;
  orb: number;
  reason: string;
  demo: boolean;
  personName: string;
};

export default function EphemerisPage() {
  const { t, formatDateTime } = useI18n();
  const [range, setRange] = useState<"today" | "week">("today");
  const [info, setInfo] = useState<{
    productName: string;
    packageName: string;
    connected: boolean;
    licenseNote: string;
    supports: Record<string, string>;
  } | null>(null);
  const [influences, setInfluences] = useState<Influence[]>([]);

  useEffect(() => {
    fetch(`/api/center/ephemeris?range=${range}`)
      .then((r) => r.json())
      .then((data) => {
        setInfo(data.info);
        setInfluences(data.influences || []);
      })
      .catch(() => undefined);
  }, [range]);

  return (
    <div>
      <div className="ouc-topbar">
        <h1 className="ouc-h1">{t("ephemeris.title")}</h1>
        <select
          className="ouc-select"
          style={{ maxWidth: 180 }}
          value={range}
          onChange={(e) => setRange(e.target.value === "week" ? "week" : "today")}
        >
          <option value="today">{t("ephemeris.today")}</option>
          <option value="week">{t("ephemeris.week")}</option>
        </select>
      </div>

      {info ? (
        <section className="ouc-panel" style={{ marginBottom: "1rem" }}>
          <h2 style={{ marginTop: 0 }}>{t("ephemeris.provider")}</h2>
          <p>
            <strong>{info.productName}</strong> · {info.packageName}
          </p>
          <p className="ouc-muted">
            {info.connected ? "connected" : "offline / demo fallback"}
          </p>
          <p className="ouc-notice">{info.licenseNote}</p>
          <p className="ouc-notice">{t("ephemeris.licenseNote")}</p>
          <table className="ouc-table">
            <thead>
              <tr>
                <th>Capability</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              {Object.entries(info.supports || {}).map(([k, v]) => (
                <tr key={k}>
                  <td>{k}</td>
                  <td>
                    {v === "unavailable" ? (
                      <span className="ouc-badge">{t("common.unavailable")}</span>
                    ) : (
                      v
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </section>
      ) : null}

      <section className="ouc-panel">
        <h2 style={{ marginTop: 0 }}>{t("dashboard.upcoming")}</h2>
        {influences.map((inf) => (
          <div
            key={inf.id}
            style={{
              padding: "0.7rem 0",
              borderBottom: "1px solid rgba(212,175,106,0.12)",
            }}
          >
            <div style={{ display: "flex", gap: "0.35rem" }}>
              <span
                className="ouc-badge"
                data-level={inf.aspect === "square" ? "intense" : "active"}
              >
                {inf.aspect === "square"
                  ? t("influence.intense")
                  : t("influence.active")}
              </span>
              {inf.demo ? <span className="ouc-badge">{t("common.demo")}</span> : null}
            </div>
            <strong>
              {inf.personName}: {inf.transitBody} {inf.aspect} {inf.natalPoint}
            </strong>
            <div className="ouc-muted">
              {formatDateTime(inf.at)} · orb {inf.orb.toFixed(1)}°
            </div>
            <p className="ouc-muted">{inf.reason}</p>
          </div>
        ))}
      </section>
    </div>
  );
}
