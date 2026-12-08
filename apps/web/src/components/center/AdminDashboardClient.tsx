"use client";

import Link from "next/link";

import { influenceForPerson, PersonCard } from "@/components/center/PersonCard";
import { useLocale } from "@/lib/center/i18n/LocaleProvider";
import type { PersonRecord } from "@/lib/center/types";

export function AdminDashboardClient({
  peopleCount,
  listCount,
  inviteCount,
  people,
}: {
  peopleCount: number;
  listCount: number;
  inviteCount: number;
  people: PersonRecord[];
}) {
  const { t } = useLocale();

  return (
    <div className="ou-fade space-y-8">
      <section>
        <h1 className="ou-heading text-3xl">{t("navDashboard")}</h1>
        <p className="ou-muted mt-2 max-w-2xl">{t("firstUseAstrologer")}</p>
      </section>

      <section className="grid gap-4 sm:grid-cols-3">
        <Stat label={t("navPeople")} value={peopleCount} href="/center/admin/people" />
        <Stat label={t("navLists")} value={listCount} href="/center/admin/lists" />
        <Stat
          label={t("navInvitations")}
          value={inviteCount}
          href="/center/admin/invitations"
        />
      </section>

      <section>
        <div className="mb-3 flex items-end justify-between gap-3">
          <h2 className="ou-heading text-xl">{t("todayInfluences")}</h2>
          <Link href="/center/admin/ephemeris" className="text-sm text-[var(--ou-amber-soft)]">
            {t("navEphemeris")}
          </Link>
        </div>
        <p className="ou-muted mb-4 text-sm">{t("interpretationDisclaimer")}</p>
        {people.length === 0 ? (
          <p className="ou-muted">{t("noPeople")}</p>
        ) : (
          <div className="ou-grid-cards">
            {people.map((p) => (
              <PersonCard
                key={p.id}
                person={p}
                influence={influenceForPerson(p)}
                href={`/center/admin/people/${p.id}`}
              />
            ))}
          </div>
        )}
      </section>
    </div>
  );
}

function Stat({
  label,
  value,
  href,
}: {
  label: string;
  value: number;
  href: string;
}) {
  return (
    <Link href={href} className="ou-panel block p-5 transition hover:border-[var(--ou-border-strong)]">
      <p className="ou-label">{label}</p>
      <p className="ou-heading mt-2 text-3xl text-[var(--ou-amber-soft)]">{value}</p>
    </Link>
  );
}
