"use client";

import Link from "next/link";
import { usePathname, useRouter } from "next/navigation";
import type { ReactNode } from "react";

import { centerConfig, type Locale } from "@/lib/center/config";
import { LocaleProvider, useLocale } from "@/lib/center/i18n/LocaleProvider";
import type { MessageKey } from "@/lib/center/i18n/dictionaries";
import type { Role } from "@/lib/center/types";

import { DemoBanner } from "./DemoBanner";

const ADMIN_NAV: { href: string; key: MessageKey }[] = [
  { href: "/center/admin", key: "navDashboard" },
  { href: "/center/admin/people", key: "navPeople" },
  { href: "/center/admin/lists", key: "navLists" },
  { href: "/center/admin/invitations", key: "navInvitations" },
  { href: "/center/admin/messages", key: "navMessages" },
  { href: "/center/admin/groups", key: "navGroups" },
  { href: "/center/admin/ephemeris", key: "navEphemeris" },
  { href: "/center/admin/settings", key: "navSettings" },
];

const PARTICIPANT_NAV: { href: string; key: MessageKey }[] = [
  { href: "/center/app", key: "navDashboard" },
  { href: "/center/app/chart", key: "navMyChart" },
  { href: "/center/app/messages", key: "navMessages" },
  { href: "/center/app/groups", key: "navMyGroups" },
  { href: "/center/app/account", key: "navAccount" },
];

export function CenterShell({
  role,
  locale,
  demo,
  displayName,
  children,
}: {
  role: Role;
  locale: Locale;
  demo: boolean;
  displayName: string;
  children: ReactNode;
}) {
  return (
    <LocaleProvider
      initialLocale={locale}
      onLocaleChange={async (next) => {
        await fetch("/api/center/session", {
          method: "PATCH",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ locale: next }),
        });
      }}
    >
      <ShellInner role={role} demo={demo} displayName={displayName}>
        {children}
      </ShellInner>
    </LocaleProvider>
  );
}

function ShellInner({
  role,
  demo,
  displayName,
  children,
}: {
  role: Role;
  demo: boolean;
  displayName: string;
  children: ReactNode;
}) {
  const { t, locale, setLocale } = useLocale();
  const pathname = usePathname();
  const router = useRouter();
  const nav = role === "astrologer" ? ADMIN_NAV : PARTICIPANT_NAV;

  async function signOut() {
    await fetch("/api/center/session", { method: "DELETE" });
    router.push("/center");
    router.refresh();
  }

  return (
    <div className="ou-root min-h-screen">
      <DemoBanner show={demo} />
      <header className="border-b border-[var(--ou-border)] bg-[var(--ou-ink)]/80 backdrop-blur">
        <div className="mx-auto flex max-w-7xl flex-wrap items-end justify-between gap-4 px-4 py-5 sm:px-6">
          <div>
            <p className="font-[family-name:var(--font-display)] text-3xl tracking-tight text-[var(--ou-text)] sm:text-4xl">
              {t("brand")}
            </p>
            <p className="mt-1 text-sm text-[var(--ou-amber-soft)]">
              {t("brandSubtitle")}
            </p>
          </div>
          <div className="flex flex-wrap items-center gap-3 text-sm">
            <span className="ou-muted">{displayName}</span>
            <label className="ou-muted flex items-center gap-2">
              <span className="sr-only">{t("language")}</span>
              <select
                className="ou-input py-1.5"
                value={locale}
                onChange={(e) => setLocale(e.target.value as Locale)}
                aria-label={t("language")}
              >
                <option value="tr">{t("turkish")}</option>
                <option value="en">{t("english")}</option>
              </select>
            </label>
            <button type="button" className="ou-btn-ghost" onClick={signOut}>
              {t("signOut")}
            </button>
          </div>
        </div>
        <nav
          className="mx-auto flex max-w-7xl gap-1 overflow-x-auto px-4 pb-3 sm:px-6"
          aria-label="Primary"
        >
          {nav.map((item) => {
            const active =
              pathname === item.href ||
              (item.href !== "/center/admin" &&
                item.href !== "/center/app" &&
                pathname.startsWith(item.href));
            return (
              <Link
                key={item.href}
                href={item.href}
                className={`whitespace-nowrap rounded-md px-3 py-2 text-sm transition ${
                  active
                    ? "bg-[var(--ou-amber)]/15 text-[var(--ou-amber)]"
                    : "text-[var(--ou-muted)] hover:text-[var(--ou-text)]"
                }`}
              >
                {t(item.key)}
              </Link>
            );
          })}
        </nav>
      </header>
      <main className="ou-main mx-auto max-w-7xl px-4 py-8 sm:px-6">
        {children}
      </main>
      <footer className="mx-auto max-w-7xl px-4 pb-10 text-xs text-[var(--ou-muted)] sm:px-6">
        <p>{t("providerNote")}</p>
        <p className="mt-1">
          {centerConfig.name[locale]} ·{" "}
          <Link href="/" className="underline underline-offset-2">
            {t("cosmographicLink")}
          </Link>
        </p>
      </footer>
    </div>
  );
}
