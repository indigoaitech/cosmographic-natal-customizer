"use client";

import type { ChartPayload } from "@/lib/chart/types";
import { useLocale } from "@/lib/center/i18n/LocaleProvider";

export function PlacementTable({
  chart,
  visibleBodies,
  showFixedStars,
}: {
  chart: ChartPayload;
  visibleBodies: string[];
  showFixedStars: boolean;
}) {
  const { t } = useLocale();
  const planets = chart.planets.filter((p) => visibleBodies.includes(p.id));

  return (
    <section className="ou-panel overflow-hidden">
      <div className="border-b border-[var(--ou-border)] px-4 py-3">
        <h3 className="ou-heading text-lg">{t("placements")}</h3>
      </div>
      <div className="overflow-x-auto">
        <table className="w-full min-w-[520px] text-left text-sm">
          <thead>
            <tr className="ou-muted border-b border-[var(--ou-border)] font-mono text-[10px] uppercase tracking-wider">
              <th className="px-4 py-2">Body</th>
              <th className="px-4 py-2">Sign</th>
              <th className="px-4 py-2">°</th>
              <th className="px-4 py-2">House</th>
              <th className="px-4 py-2">Rx</th>
            </tr>
          </thead>
          <tbody>
            {planets.map((p) => (
              <tr
                key={p.id}
                className="border-b border-[var(--ou-border)]/70 last:border-0"
              >
                <td className="px-4 py-2 font-medium text-[var(--ou-text)]">
                  {p.name}
                </td>
                <td className="px-4 py-2">{p.sign}</td>
                <td className="px-4 py-2 font-mono text-[var(--ou-amber-soft)]">
                  {p.signDegree.toFixed(2)}
                </td>
                <td className="px-4 py-2">{p.house ?? "—"}</td>
                <td className="px-4 py-2">{p.retrograde ? "℞" : ""}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      {showFixedStars && (chart.fixedStars?.length ?? 0) > 0 && (
        <div className="border-t border-[var(--ou-border)]">
          <h4 className="ou-label px-4 pt-3">{t("fixedStars")}</h4>
          <table className="w-full min-w-[520px] text-left text-sm">
            <tbody>
              {chart.fixedStars!.map((s) => (
                <tr
                  key={s.id}
                  className="border-b border-[var(--ou-border)]/70 last:border-0"
                >
                  <td className="px-4 py-2">★ {s.name}</td>
                  <td className="px-4 py-2">{s.sign}</td>
                  <td className="px-4 py-2 font-mono">
                    {s.signDegree.toFixed(2)}
                  </td>
                  <td className="px-4 py-2">{s.house ?? "—"}</td>
                  <td className="px-4 py-2" />
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
      {(chart.aspects?.length ?? 0) > 0 && (
        <div className="border-t border-[var(--ou-border)]">
          <h4 className="ou-label px-4 pt-3">{t("aspects")}</h4>
          <ul className="space-y-1 px-4 pb-4 text-sm">
            {chart.aspects.slice(0, 24).map((a) => (
              <li key={`${a.a}-${a.b}-${a.type}`} className="ou-muted">
                <span className="text-[var(--ou-text)]">
                  {a.a} · {a.type} · {a.b}
                </span>{" "}
                ({t("orb")} {a.orb.toFixed(2)}°)
              </li>
            ))}
          </ul>
        </div>
      )}
    </section>
  );
}
