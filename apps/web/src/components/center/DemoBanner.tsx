"use client";

import { useLocale } from "@/lib/center/i18n/LocaleProvider";

export function DemoBanner({ show }: { show: boolean }) {
  const { t } = useLocale();
  if (!show) return null;
  return (
    <div
      role="status"
      className="border-b border-[var(--ou-amber)]/30 bg-[var(--ou-amber)]/10 px-4 py-2 text-center text-xs text-[var(--ou-amber-soft)]"
    >
      {t("demoBanner")}
    </div>
  );
}
