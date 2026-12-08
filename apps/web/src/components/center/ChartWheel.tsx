"use client";

import { useMemo, useState } from "react";
import type { ChartPayload } from "@/lib/chart/types";
import { useI18n } from "./I18nProvider";

const GLYPH: Record<string, string> = {
  sun: "☉",
  moon: "☽",
  mercury: "☿",
  venus: "♀",
  mars: "♂",
  jupiter: "♃",
  saturn: "♄",
  uranus: "♅",
  neptune: "♆",
  pluto: "♇",
  true_node: "☊",
  chiron: "⚷",
};

function polar(cx: number, cy: number, r: number, deg: number) {
  const rad = ((deg - 90) * Math.PI) / 180;
  return { x: cx + r * Math.cos(rad), y: cy + r * Math.sin(rad) };
}

export function ChartWheel({
  chart,
  demo,
}: {
  chart: ChartPayload;
  demo?: boolean;
}) {
  const { t } = useI18n();
  const [zoom, setZoom] = useState(1);
  const [selected, setSelected] = useState<string | null>(null);

  const size = 520;
  const cx = size / 2;
  const cy = size / 2;

  const detail = useMemo(() => {
    if (!selected) return null;
    const planet = chart.planets.find((p) => p.id === selected);
    if (planet) {
      return `${planet.name} · ${planet.sign} ${planet.signDegree.toFixed(1)}° · H${planet.house ?? "—"}${planet.retrograde ? " ℞" : ""}`;
    }
    const aspect = chart.aspects.find(
      (a) => `${a.a}-${a.b}-${a.type}` === selected,
    );
    if (aspect) {
      return `${aspect.a} ${aspect.type} ${aspect.b} · orb ${aspect.orb.toFixed(2)}°`;
    }
    return null;
  }, [selected, chart]);

  return (
    <div>
      <div style={{ display: "flex", gap: "0.5rem", marginBottom: "0.75rem" }}>
        <button
          type="button"
          className="ouc-btn"
          onClick={() => setZoom((z) => Math.min(1.6, z + 0.15))}
        >
          {t("charts.zoom")} +
        </button>
        <button
          type="button"
          className="ouc-btn"
          onClick={() => setZoom(1)}
        >
          {t("charts.fit")}
        </button>
        {demo ? <span className="ouc-badge">{t("common.demo")}</span> : null}
      </div>
      <div className="ouc-chart-wrap">
        <svg
          className="ouc-chart-svg"
          viewBox={`0 0 ${size} ${size}`}
          style={{ transform: `scale(${zoom})`, transformOrigin: "center top" }}
          role="img"
          aria-label={t("charts.title")}
        >
          <circle
            cx={cx}
            cy={cy}
            r={230}
            fill="#0c0e14"
            stroke="rgba(212,175,106,0.35)"
            strokeWidth="2"
          />
          <circle
            cx={cx}
            cy={cy}
            r={170}
            fill="none"
            stroke="rgba(212,175,106,0.2)"
          />
          <circle
            cx={cx}
            cy={cy}
            r={110}
            fill="none"
            stroke="rgba(212,175,106,0.15)"
          />
          {chart.houses.map((h) => {
            const p1 = polar(cx, cy, 110, h.cusp);
            const p2 = polar(cx, cy, 230, h.cusp);
            const label = polar(cx, cy, 195, h.cusp + 15);
            return (
              <g key={h.house}>
                <line
                  x1={p1.x}
                  y1={p1.y}
                  x2={p2.x}
                  y2={p2.y}
                  stroke="rgba(243,239,230,0.18)"
                />
                <text
                  x={label.x}
                  y={label.y}
                  fill="#9a9386"
                  fontSize="12"
                  textAnchor="middle"
                  dominantBaseline="middle"
                >
                  {h.house}
                </text>
              </g>
            );
          })}
          {chart.aspects.map((a) => {
            const pa = chart.planets.find((p) => p.id === a.a);
            const pb = chart.planets.find((p) => p.id === a.b);
            if (!pa || !pb) return null;
            const p1 = polar(cx, cy, 105, pa.lon);
            const p2 = polar(cx, cy, 105, pb.lon);
            const id = `${a.a}-${a.b}-${a.type}`;
            return (
              <line
                key={id}
                x1={p1.x}
                y1={p1.y}
                x2={p2.x}
                y2={p2.y}
                stroke={
                  a.type === "square" || a.type === "opposition"
                    ? "rgba(196,120,92,0.55)"
                    : "rgba(111,143,122,0.5)"
                }
                strokeWidth={selected === id ? 2.5 : 1.2}
                style={{ cursor: "pointer" }}
                onClick={() => setSelected(id)}
              >
                <title>{`${a.a} ${a.type} ${a.b}`}</title>
              </line>
            );
          })}
          {chart.planets.map((p) => {
            const pos = polar(cx, cy, 145, p.lon);
            return (
              <g
                key={p.id}
                style={{ cursor: "pointer" }}
                onClick={() => setSelected(p.id)}
              >
                <circle
                  cx={pos.x}
                  cy={pos.y}
                  r={selected === p.id ? 14 : 12}
                  fill="#12151c"
                  stroke={selected === p.id ? "#d4af6a" : "rgba(212,175,106,0.5)"}
                />
                <text
                  x={pos.x}
                  y={pos.y}
                  fill="#f3efe6"
                  fontSize="14"
                  textAnchor="middle"
                  dominantBaseline="middle"
                >
                  {GLYPH[p.id] || p.name[0]}
                </text>
                <title>{`${p.name} ${p.sign} ${p.signDegree.toFixed(1)}`}</title>
              </g>
            );
          })}
        </svg>
      </div>
      <p className="ouc-muted" style={{ marginTop: "0.75rem" }}>
        {detail || t("charts.selectDetail")}
      </p>
    </div>
  );
}
