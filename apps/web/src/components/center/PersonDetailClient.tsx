"use client";

import Link from "next/link";
import { FormEvent, useState } from "react";
import { useRouter } from "next/navigation";
import type { ChartPayload } from "@/lib/chart/types";
import type {
  PersonLink,
  PersonList,
  PersonProfile,
  RelationshipType,
} from "@/lib/center/types";
import { ChartWheel } from "./ChartWheel";
import { useI18n } from "./I18nProvider";

type ChartResponse = {
  capability?: string;
  demo?: boolean;
  chart?: ChartPayload;
  fixedStars?: { stars: Array<{ name: string; sign: string; signDegree: number }>; demo: boolean };
  message?: string;
  explanation?: string;
  combined?: {
    explanation: string;
    vedic: { capability: string; message: string };
  };
  info?: { productName: string; connected: boolean; licenseNote: string };
  synastry?: { person: PersonProfile; chart: ChartPayload; demo: boolean };
};

export function PersonDetailClient({
  person,
  people,
  lists,
  links,
}: {
  person: PersonProfile;
  people: PersonProfile[];
  lists: PersonList[];
  links: PersonLink[];
}) {
  const { t, formatDate } = useI18n();
  const router = useRouter();
  const [system, setSystem] = useState<"western" | "vedic" | "combined">(
    "western",
  );
  const [kind, setKind] = useState<"natal" | "transit" | "synastry" | "composite">(
    "natal",
  );
  const [compareId, setCompareId] = useState("");
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState<ChartResponse | null>(null);
  const [showAdvanced, setShowAdvanced] = useState(false);
  const [houseSystem, setHouseSystem] = useState("P");

  async function loadChart() {
    setLoading(true);
    try {
      const res = await fetch("/api/center/chart", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          personId: person.id,
          system,
          kind,
          houseSystem,
          comparePersonId: compareId || undefined,
          includeFixedStars: true,
        }),
      });
      const data = await res.json();
      setResult(data);
    } finally {
      setLoading(false);
    }
  }

  async function addLink(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    const fd = new FormData(e.currentTarget);
    await fetch("/api/center/people", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        action: "link",
        link: {
          fromPersonId: person.id,
          toPersonId: String(fd.get("toPersonId")),
          relationship: String(fd.get("relationship")) as RelationshipType,
          note: String(fd.get("note") || ""),
        },
      }),
    });
    router.refresh();
  }

  return (
    <div>
      <div className="ouc-topbar">
        <div>
          <Link href="/center/admin/people" className="ouc-muted">
            ← {t("common.back")}
          </Link>
          <h1 className="ouc-h1">{person.displayName}</h1>
          <p className="ouc-muted">
            {person.birthDate ? formatDate(person.birthDate) : "—"}
            {person.birthTime ? ` · ${person.birthTime}` : ""}
            {person.birthPlace ? ` · ${person.birthPlace}` : ""}
          </p>
        </div>
        <button
          type="button"
          className="ouc-btn ouc-btn-primary"
          onClick={loadChart}
          disabled={loading}
        >
          {loading ? t("common.loading") : t("people.openChart")}
        </button>
      </div>

      <div className="ouc-grid ouc-grid-2" style={{ marginBottom: "1rem" }}>
        <section className="ouc-panel">
          <h2 style={{ marginTop: 0 }}>{t("people.roles")}</h2>
          <div style={{ display: "flex", gap: "0.3rem", flexWrap: "wrap" }}>
            {person.roles.map((r) => (
              <span key={r} className="ouc-badge">
                {t(`role.${r}` as "role.client")}
              </span>
            ))}
          </div>
          <p className="ouc-muted">
            {t("people.confidence")}: {person.birthTimeConfidence || "—"}
          </p>
          <p className="ouc-muted">
            {t("people.source")}: {person.birthTimeSource || "—"}
          </p>
          <p className="ouc-muted">{person.notes || t("common.empty")}</p>
          <p className="ouc-muted">
            {lists
              .filter((l) => person.listIds.includes(l.id))
              .map((l) => l.name)
              .join(", ") || t("people.lists")}
          </p>
        </section>

        <section className="ouc-panel">
          <h2 style={{ marginTop: 0 }}>{t("people.links")}</h2>
          <p className="ouc-notice">{t("people.noAccessNote")}</p>
          <ul style={{ paddingLeft: "1.1rem" }}>
            {links.map((l) => {
              const otherId =
                l.fromPersonId === person.id ? l.toPersonId : l.fromPersonId;
              const other = people.find((p) => p.id === otherId);
              return (
                <li key={l.id}>
                  <Link href={`/center/admin/people/${otherId}`}>
                    {t(`rel.${l.relationship}` as "rel.spouse")} —{" "}
                    {other?.displayName || otherId}
                  </Link>
                </li>
              );
            })}
          </ul>
          <form onSubmit={addLink} className="ouc-grid ouc-grid-2">
            <div className="ouc-field">
              <label className="ouc-label">{t("people.linkType")}</label>
              <select name="relationship" className="ouc-select">
                {(
                  [
                    "spouse",
                    "mother",
                    "father",
                    "child",
                    "sibling",
                    "other",
                  ] as const
                ).map((r) => (
                  <option key={r} value={r}>
                    {t(`rel.${r}`)}
                  </option>
                ))}
              </select>
            </div>
            <div className="ouc-field">
              <label className="ouc-label">{t("people.name")}</label>
              <select name="toPersonId" className="ouc-select" required>
                {people
                  .filter((p) => p.id !== person.id)
                  .map((p) => (
                    <option key={p.id} value={p.id}>
                      {p.displayName}
                    </option>
                  ))}
              </select>
            </div>
            <button type="submit" className="ouc-btn">
              {t("people.addLink")}
            </button>
          </form>
        </section>
      </div>

      <section className="ouc-panel" style={{ marginBottom: "1rem" }}>
        <h2 style={{ marginTop: 0 }}>{t("charts.title")}</h2>
        <div className="ouc-grid ouc-grid-3">
          <div className="ouc-field">
            <label className="ouc-label">{t("charts.system")}</label>
            <select
              className="ouc-select"
              value={system}
              onChange={(e) =>
                setSystem(e.target.value as "western" | "vedic" | "combined")
              }
            >
              <option value="western">{t("charts.western")}</option>
              <option value="vedic">{t("charts.vedic")}</option>
              <option value="combined">{t("charts.combined")}</option>
            </select>
          </div>
          <div className="ouc-field">
            <label className="ouc-label">{t("charts.natal")}</label>
            <select
              className="ouc-select"
              value={kind}
              onChange={(e) =>
                setKind(
                  e.target.value as
                    | "natal"
                    | "transit"
                    | "synastry"
                    | "composite",
                )
              }
            >
              <option value="natal">{t("charts.natal")}</option>
              <option value="transit">{t("charts.transit")}</option>
              <option value="synastry">{t("charts.synastry")}</option>
              <option value="composite">{t("charts.composite")}</option>
            </select>
          </div>
          <div className="ouc-field">
            <label className="ouc-label">{t("charts.houseSystem")}</label>
            <select
              className="ouc-select"
              value={houseSystem}
              onChange={(e) => setHouseSystem(e.target.value)}
            >
              <option value="P">Placidus</option>
              <option value="W">Whole Sign</option>
              <option value="K">Koch</option>
              <option value="E">Equal</option>
            </select>
          </div>
        </div>
        {kind === "synastry" ? (
          <div className="ouc-field">
            <label className="ouc-label">{t("charts.synastry")}</label>
            <select
              className="ouc-select"
              value={compareId}
              onChange={(e) => setCompareId(e.target.value)}
            >
              <option value="">—</option>
              {people
                .filter((p) => p.id !== person.id)
                .map((p) => (
                  <option key={p.id} value={p.id}>
                    {p.displayName}
                  </option>
                ))}
            </select>
          </div>
        ) : null}
        <p className="ouc-notice">{t("charts.combinedExplain")}</p>
        <button
          type="button"
          className="ouc-btn"
          onClick={() => setShowAdvanced((v) => !v)}
        >
          {showAdvanced ? t("charts.common") : t("charts.advanced")}
        </button>
        {showAdvanced ? (
          <p className="ouc-muted">
            Zodiac tropical · ayanamsha UI reserved · fixed stars via Swiss
            Ephemeris sefstars.txt
          </p>
        ) : null}
      </section>

      {result?.capability === "unavailable" || result?.message ? (
        <div className="ouc-panel">
          <span className="ouc-badge">{t("common.unavailable")}</span>
          <p>{result.message || result.explanation}</p>
          {result.combined ? <p className="ouc-notice">{result.combined.explanation}</p> : null}
        </div>
      ) : null}

      {result?.chart ? (
        <div className="ouc-grid ouc-grid-2">
          <section className="ouc-panel">
            <h3 style={{ marginTop: 0 }}>{t("charts.metaVisible")}</h3>
            <p className="ouc-muted">
              {result.info?.productName} ·{" "}
              {result.demo ? t("common.demo") : "live"} · house {houseSystem} ·
              tropical
            </p>
            <ChartWheel chart={result.chart} demo={result.demo} />
          </section>
          <section className="ouc-panel">
            <h3 style={{ marginTop: 0 }}>{t("charts.placements")}</h3>
            <div style={{ overflowX: "auto" }}>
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
                  {result.chart.planets.map((p) => (
                    <tr key={p.id}>
                      <td>{p.name}</td>
                      <td>{p.sign}</td>
                      <td>{p.signDegree.toFixed(2)}</td>
                      <td>{p.house ?? "—"}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <h3>{t("charts.fixedStars")}</h3>
            {result.fixedStars?.demo ? (
              <span className="ouc-badge">{t("common.demo")}</span>
            ) : null}
            <table className="ouc-table">
              <thead>
                <tr>
                  <th>Star</th>
                  <th>Sign</th>
                  <th>°</th>
                </tr>
              </thead>
              <tbody>
                {(result.fixedStars?.stars || []).map((s) => (
                  <tr key={s.name}>
                    <td>{s.name}</td>
                    <td>{s.sign}</td>
                    <td>{s.signDegree.toFixed(2)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
            {result.synastry ? (
              <>
                <h3>
                  {t("charts.synastry")}: {result.synastry.person.displayName}
                </h3>
                <ChartWheel
                  chart={result.synastry.chart}
                  demo={result.synastry.demo}
                />
              </>
            ) : null}
          </section>
        </div>
      ) : null}
    </div>
  );
}
