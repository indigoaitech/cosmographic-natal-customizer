"use client";

import { useMemo, useState } from "react";

import { influenceForPerson } from "@/components/center/PersonCard";
import { useLocale } from "@/lib/center/i18n/LocaleProvider";
import type { PersonRecord } from "@/lib/center/types";

export function EphemerisPageClient({ people }: { people: PersonRecord[] }) {
  const { t } = useLocale();
  const [range, setRange] = useState<"today" | "next" | "week">("today");

  const rows = useMemo(() => {
    return people
      .map((p) => {
        const inf = influenceForPerson(p);
        return {
          person: p,
          ...inf,
          transitBody:
            inf.level === "strong"
              ? "Saturn"
              : inf.level === "notable"
                ? "Venus"
                : "Moon",
          natalPoint:
            inf.level === "strong" ? "Sun" : inf.level === "notable" ? "Moon" : "ASC",
          orb: inf.level === "strong" ? 0.8 : inf.level === "notable" ? 1.6 : 3.2,
        };
      })
      .filter((r) => (range === "today" ? r.level !== "quiet" : true))
      .filter((r) => (range === "week" ? true : r.level !== "quiet" || range === "next"));
  }, [people, range]);

  return (
    <div className="ou-fade space-y-6">
      <div>
        <h1 className="ou-heading text-3xl">{t("ephemerisHeading")}</h1>
        <p className="ou-muted mt-2 max-w-2xl text-sm">{t("providerNote")}</p>
        <p className="ou-muted mt-1 max-w-2xl text-sm">
          {t("interpretationDisclaimer")}
        </p>
      </div>

      <div className="flex flex-wrap gap-2">
        {(
          [
            ["today", "today"],
            ["next", "nextDays"],
            ["week", "week"],
          ] as const
        ).map(([id, key]) => (
          <button
            key={id}
            type="button"
            className={`rounded-md px-3 py-2 text-sm ${
              range === id
                ? "bg-[var(--ou-amber)]/15 text-[var(--ou-amber)]"
                : "text-[var(--ou-muted)]"
            }`}
            onClick={() => setRange(id)}
          >
            {t(key)}
          </button>
        ))}
      </div>

      <div className="ou-panel overflow-x-auto">
        <table className="w-full min-w-[720px] text-left text-sm">
          <thead>
            <tr className="ou-muted border-b border-[var(--ou-border)] font-mono text-[10px] uppercase tracking-wider">
              <th className="px-4 py-3">{t("peopleHeading")}</th>
              <th className="px-4 py-3">{t("transitBody")}</th>
              <th className="px-4 py-3">{t("natalPoint")}</th>
              <th className="px-4 py-3">{t("orb")}</th>
              <th className="px-4 py-3">{t("reason")}</th>
            </tr>
          </thead>
          <tbody>
            {rows.map((r) => (
              <tr key={r.person.id} className="border-b border-[var(--ou-border)]/70">
                <td className="px-4 py-3">{r.person.displayName}</td>
                <td className="px-4 py-3">{r.transitBody}</td>
                <td className="px-4 py-3">{r.natalPoint}</td>
                <td className="px-4 py-3 font-mono">{r.orb.toFixed(1)}°</td>
                <td className="px-4 py-3">
                  <span className={`ou-influence ou-influence-${r.level} mr-2`}>
                    <span className="ou-influence-dot" aria-hidden />
                    {t(
                      r.level === "strong"
                        ? "influence_strong"
                        : r.level === "notable"
                          ? "influence_notable"
                          : "influence_quiet",
                    )}
                  </span>
                  {r.detail}
                </td>
              </tr>
            ))}
            {rows.length === 0 && (
              <tr>
                <td className="ou-muted px-4 py-6" colSpan={5}>
                  {t("empty")}
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
      <p className="text-xs text-[var(--ou-muted)]">{t("demoDataLabel")}</p>
    </div>
  );
}
