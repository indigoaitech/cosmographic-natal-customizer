"use client";

import { useLocale } from "@/lib/center/i18n/LocaleProvider";

export function AccountPageClient({
  email,
  displayName,
}: {
  email: string;
  displayName: string;
}) {
  const { t } = useLocale();
  return (
    <div className="ou-fade space-y-6">
      <h1 className="ou-heading text-3xl">{t("accountHeading")}</h1>
      <section className="ou-panel max-w-xl space-y-3 p-5 text-sm">
        <div>
          <p className="ou-label">{t("displayName")}</p>
          <p>{displayName}</p>
        </div>
        <div>
          <p className="ou-label">{t("email")}</p>
          <p>{email}</p>
        </div>
        <p className="ou-muted">{t("sharingExplain")}</p>
        <button type="button" className="ou-btn-ghost">
          {t("endConnection")}
        </button>
        <p className="text-xs text-[var(--ou-muted)]">
          {t("demoBanner")}
        </p>
      </section>
    </div>
  );
}
