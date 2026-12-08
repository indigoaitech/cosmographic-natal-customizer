"use client";

import { useMemo, useState } from "react";

import type { ChartPayload, PlanetPosition } from "@/lib/chart/types";
import { useLocale } from "@/lib/center/i18n/LocaleProvider";

const BODY_GLYPH: Record<string, string> = {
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

const SIGN_GLYPH = ["♈", "♉", "♊", "♋", "♌", "♍", "♎", "♏", "♐", "♑", "♒", "♓"];

const ASPECT_COLOR: Record<string, string> = {
  conjunction: "#d4a574",
  opposition: "#c47a6a",
  square: "#b86b5a",
  trine: "#6a9e8a",
  sextile: "#7a8fad",
};

type Props = {
  chart: ChartPayload;
  visibleBodies: string[];
  showAspects: boolean;
  showFixedStars: boolean;
};

function polar(cx: number, cy: number, r: number, deg: number) {
  const rad = ((deg - 90) * Math.PI) / 180;
  return { x: cx + r * Math.cos(rad), y: cy + r * Math.sin(rad) };
}

export function CenterChartWheel({
  chart,
  visibleBodies,
  showAspects,
  showFixedStars,
}: Props) {
  const { t } = useLocale();
  const [selected, setSelected] = useState<string | null>(null);
  const [zoom, setZoom] = useState(1);

  const size = 520;
  const cx = size / 2;
  const cy = size / 2;
  const outer = 240;
  const inner = 150;
  const houseR = 210;

  const planets = useMemo(
    () => chart.planets.filter((p) => visibleBodies.includes(p.id)),
    [chart.planets, visibleBodies],
  );

  const detail = useMemo(() => {
    if (!selected) return null;
    const planet = chart.planets.find((p) => p.id === selected);
    if (planet) {
      return `${planet.name}: ${planet.sign} ${planet.signDegree.toFixed(1)}° · H${planet.house ?? "—"}${planet.retrograde ? " ℞" : ""}`;
    }
    const star = chart.fixedStars?.find((s) => s.id === selected);
    if (star) {
      return `${star.name}: ${star.sign} ${star.signDegree.toFixed(1)}° · H${star.house ?? "—"}`;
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
    <div className="ou-chart-panel">
      <div className="mb-3 flex flex-wrap items-center gap-3">
        <label className="ou-label flex items-center gap-2">
          {t("zoom")}
          <input
            type="range"
            min={0.8}
            max={1.6}
            step={0.05}
            value={zoom}
            onChange={(e) => setZoom(Number(e.target.value))}
            aria-label={t("zoom")}
          />
        </label>
        <button
          type="button"
          className="ou-btn-ghost"
          onClick={() => setZoom(1)}
        >
          {t("fitScreen")}
        </button>
      </div>
      <div className="overflow-auto rounded-xl border border-[var(--ou-border)] bg-[var(--ou-panel)] p-2">
        <div
          className="mx-auto origin-center transition-transform motion-reduce:transition-none"
          style={{
            width: size,
            transform: `scale(${zoom})`,
            transformOrigin: "center top",
          }}
        >
          <svg
            viewBox={`0 0 ${size} ${size}`}
            width={size}
            height={size}
            role="img"
            aria-label={t("viewChart")}
          >
            <circle
              cx={cx}
              cy={cy}
              r={outer}
              fill="var(--ou-wheel-fill)"
              stroke="var(--ou-amber)"
              strokeWidth={1.2}
            />
            <circle
              cx={cx}
              cy={cy}
              r={inner}
              fill="transparent"
              stroke="var(--ou-border-strong)"
              strokeWidth={1}
            />
            {SIGN_GLYPH.map((g, i) => {
              const mid = i * 30 + 15;
              const p = polar(cx, cy, outer - 18, mid);
              const edge = polar(cx, cy, outer, i * 30);
              return (
                <g key={g}>
                  <line
                    x1={cx}
                    y1={cy}
                    x2={edge.x}
                    y2={edge.y}
                    stroke="var(--ou-border)"
                    strokeWidth={0.6}
                  />
                  <text
                    x={p.x}
                    y={p.y}
                    textAnchor="middle"
                    dominantBaseline="middle"
                    fill="var(--ou-muted)"
                    fontSize={14}
                  >
                    {g}
                  </text>
                </g>
              );
            })}
            {chart.houses.map((h) => {
              const p = polar(cx, cy, houseR - 12, h.cusp + 8);
              return (
                <text
                  key={h.house}
                  x={p.x}
                  y={p.y}
                  textAnchor="middle"
                  dominantBaseline="middle"
                  fill="var(--ou-amber-soft)"
                  fontSize={11}
                  fontFamily="var(--font-mono)"
                >
                  {h.house}
                </text>
              );
            })}
            {showAspects &&
              chart.aspects.map((a) => {
                const pa = planets.find((p) => p.id === a.a);
                const pb = planets.find((p) => p.id === a.b);
                if (!pa || !pb) return null;
                const a1 = polar(cx, cy, inner - 8, pa.lon);
                const a2 = polar(cx, cy, inner - 8, pb.lon);
                const key = `${a.a}-${a.b}-${a.type}`;
                return (
                  <line
                    key={key}
                    x1={a1.x}
                    y1={a1.y}
                    x2={a2.x}
                    y2={a2.y}
                    stroke={ASPECT_COLOR[a.type] || "#888"}
                    strokeWidth={selected === key ? 2.2 : 1}
                    opacity={0.75}
                    className="cursor-pointer"
                    onClick={() => setSelected(key)}
                  >
                    <title>{`${a.a} ${a.type} ${a.b}`}</title>
                  </line>
                );
              })}
            {planets.map((p) => renderBody(p, cx, cy, inner + 28, selected, setSelected))}
            {showFixedStars &&
              (chart.fixedStars || []).map((s) => {
                const pt = polar(cx, cy, outer - 42, s.lon);
                return (
                  <g
                    key={s.id}
                    className="cursor-pointer"
                    onClick={() => setSelected(s.id)}
                  >
                    <circle
                      cx={pt.x}
                      cy={pt.y}
                      r={selected === s.id ? 4 : 2.5}
                      fill="var(--ou-star)"
                    />
                    <text
                      x={pt.x}
                      y={pt.y - 8}
                      textAnchor="middle"
                      fill="var(--ou-muted)"
                      fontSize={8}
                    >
                      ★
                    </text>
                    <title>{s.name}</title>
                  </g>
                );
              })}
          </svg>
        </div>
      </div>
      <p className="ou-muted mt-3 text-sm" aria-live="polite">
        {detail || t("selectSymbolHint")}
      </p>
    </div>
  );
}

function renderBody(
  p: PlanetPosition,
  cx: number,
  cy: number,
  r: number,
  selected: string | null,
  setSelected: (id: string) => void,
) {
  const pt = polar(cx, cy, r, p.lon);
  return (
    <g
      key={p.id}
      className="cursor-pointer"
      onClick={() => setSelected(p.id)}
    >
      <circle
        cx={pt.x}
        cy={pt.y}
        r={selected === p.id ? 12 : 10}
        fill="var(--ou-ink)"
        stroke="var(--ou-amber)"
        strokeWidth={selected === p.id ? 1.6 : 1}
      />
      <text
        x={pt.x}
        y={pt.y + 1}
        textAnchor="middle"
        dominantBaseline="middle"
        fill="var(--ou-text)"
        fontSize={12}
      >
        {BODY_GLYPH[p.id] || p.name[0]}
      </text>
      <title>{`${p.name} ${p.sign} ${p.signDegree.toFixed(1)}`}</title>
    </g>
  );
}
