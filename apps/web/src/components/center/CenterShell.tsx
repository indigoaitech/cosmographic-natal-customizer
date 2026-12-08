"use client";

import Link from "next/link";
import { usePathname, useRouter } from "next/navigation";
import type { ReactNode } from "react";
import { CENTER } from "@/lib/center/config";
import type { MessageKey } from "@/lib/center/i18n/messages";
import { useI18n } from "./I18nProvider";

type NavItem = { href: string; key: MessageKey };

export function CenterShell({
  role,
  brandName,
  children,
}: {
  role: "astrologer" | "participant";
  brandName: string;
  children: ReactNode;
}) {
  const { t, locale, setLocale } = useI18n();
  const pathname = usePathname();
  const router = useRouter();

  const adminNav: NavItem[] = [
    { href: "/center/admin", key: "nav.dashboard" },
    { href: "/center/admin/people", key: "nav.people" },
    { href: "/center/admin/lists", key: "nav.lists" },
    { href: "/center/admin/groups", key: "nav.groups" },
    { href: "/center/admin/messages", key: "nav.messages" },
    { href: "/center/admin/invitations", key: "nav.invitations" },
    { href: "/center/admin/ephemeris", key: "nav.ephemeris" },
  ];

  const participantNav: NavItem[] = [
    { href: "/center/me", key: "nav.dashboard" },
    { href: "/center/me/chart", key: "nav.myChart" },
    { href: "/center/me/messages", key: "nav.updates" },
    { href: "/center/me/groups", key: "nav.myGroups" },
    { href: "/center/me/account", key: "nav.account" },
  ];

  const nav = role === "astrologer" ? adminNav : participantNav;

  async function onSignOut() {
    await fetch("/api/center/session", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ action: "signout" }),
    });
    router.push("/center");
    router.refresh();
  }

  return (
    <div className="ouc-root">
      <div className="ouc-shell">
        <aside className="ouc-nav">
          <div className="ouc-brand">{brandName}</div>
          <div className="ouc-brand-sub">{t("app.tagline")}</div>
          <nav className="ouc-nav-links" aria-label="Main">
            {nav.map((item) => (
              <Link
                key={item.href}
                href={item.href}
                data-active={
                  pathname === item.href ||
                  (item.href !== "/center/admin" &&
                    item.href !== "/center/me" &&
                    pathname.startsWith(item.href))
                    ? "true"
                    : "false"
                }
              >
                {t(item.key)}
              </Link>
            ))}
          </nav>
          <div style={{ marginTop: "1.5rem", display: "grid", gap: "0.5rem" }}>
            <label className="ouc-label" htmlFor="ouc-lang">
              {t("lang.switch")}
            </label>
            <select
              id="ouc-lang"
              className="ouc-select"
              value={locale}
              onChange={(e) => setLocale(e.target.value === "en" ? "en" : "tr")}
            >
              <option value="tr">{t("lang.tr")}</option>
              <option value="en">{t("lang.en")}</option>
            </select>
            <button type="button" className="ouc-btn" onClick={onSignOut}>
              {t("nav.signOut")}
            </button>
            <p className="ouc-muted" style={{ fontSize: "0.7rem" }}>
              {CENTER.id}
            </p>
          </div>
        </aside>
        <main className="ouc-main ouc-fade">{children}</main>
      </div>
    </div>
  );
}
