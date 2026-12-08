"use client";

import { useI18n } from "./I18nProvider";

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

export function AdminDashboardClient({
  influences,
  providerName,
  connected,
  licenseNote,
}: {
  influences: Influence[];
  providerName: string;
  connected: boolean;
  licenseNote: string;
}) {
  const { t, formatDateTime } = useI18n();

  return (
    <div className="ouc-grid ouc-grid-2">
      <section className="ouc-panel">
        <h2 style={{ marginTop: 0 }}>{t("dashboard.upcoming")}</h2>
        {influences.length === 0 ? (
          <p className="ouc-muted">{t("common.empty")}</p>
        ) : (
          <ul style={{ listStyle: "none", padding: 0, margin: 0 }}>
            {influences.map((inf) => (
              <li
                key={inf.id}
                style={{
                  padding: "0.7rem 0",
                  borderBottom: "1px solid rgba(212,175,106,0.12)",
                }}
              >
                <div style={{ display: "flex", gap: "0.4rem", flexWrap: "wrap" }}>
                  <span
                    className="ouc-badge"
                    data-level={inf.aspect === "square" ? "intense" : "active"}
                  >
                    {inf.aspect === "square"
                      ? t("influence.intense")
                      : t("influence.active")}
                  </span>
                  {inf.demo ? (
                    <span className="ouc-badge">{t("common.demo")}</span>
                  ) : null}
                </div>
                <strong>
                  {inf.transitBody} {inf.aspect} {inf.natalPoint}
                </strong>
                <div className="ouc-muted">
                  {inf.personName} · {formatDateTime(inf.at)} · orb{" "}
                  {inf.orb.toFixed(1)}°
                </div>
                <p className="ouc-muted" style={{ marginBottom: 0 }}>
                  {inf.reason}
                </p>
              </li>
            ))}
          </ul>
        )}
      </section>
      <section className="ouc-panel">
        <h2 style={{ marginTop: 0 }}>{t("ephemeris.provider")}</h2>
        <p>
          <strong>{providerName}</strong>
        </p>
        <p className="ouc-muted">
          {connected ? "API: connected" : "API: offline → demo fallback"}
        </p>
        <p className="ouc-notice">{licenseNote}</p>
        <p className="ouc-notice">{t("ephemeris.licenseNote")}</p>
      </section>
    </div>
  );
}
