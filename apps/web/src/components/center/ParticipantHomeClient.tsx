"use client";

import Link from "next/link";

import { useLocale } from "@/lib/center/i18n/LocaleProvider";
import type { PersonRecord } from "@/lib/center/types";

export function ParticipantHomeClient({
  person,
  groupCount,
  messageCount,
}: {
  person: PersonRecord | null;
  groupCount: number;
  messageCount: number;
}) {
  const { t } = useLocale();
  return (
    <div className="ou-fade space-y-8">
      <section>
        <h1 className="ou-heading text-3xl">
          {person?.displayName || t("navDashboard")}
        </h1>
        <p className="ou-muted mt-2 max-w-2xl">{t("firstUseParticipant")}</p>
      </section>
      <section className="grid gap-4 sm:grid-cols-3">
        <Link href="/center/app/chart" className="ou-panel block p-5">
          <p className="ou-label">{t("navMyChart")}</p>
          <p className="mt-2 text-[var(--ou-amber-soft)]">{t("viewChart")}</p>
        </Link>
        <Link href="/center/app/messages" className="ou-panel block p-5">
          <p className="ou-label">{t("navMessages")}</p>
          <p className="ou-heading mt-2 text-3xl text-[var(--ou-amber-soft)]">
            {messageCount}
          </p>
        </Link>
        <Link href="/center/app/groups" className="ou-panel block p-5">
          <p className="ou-label">{t("navMyGroups")}</p>
          <p className="ou-heading mt-2 text-3xl text-[var(--ou-amber-soft)]">
            {groupCount}
          </p>
        </Link>
      </section>
      <p className="text-sm text-[var(--ou-muted)]">{t("sharingExplain")}</p>
    </div>
  );
}
