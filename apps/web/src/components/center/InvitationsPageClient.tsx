"use client";

import { FormEvent, useState } from "react";

import { useLocale } from "@/lib/center/i18n/LocaleProvider";
import type { Invitation, PersonRecord } from "@/lib/center/types";

export function InvitationsPageClient({
  initial,
  people,
}: {
  initial: Invitation[];
  people: PersonRecord[];
}) {
  const { t, formatDateTime } = useLocale();
  const [items, setItems] = useState(initial);
  const [error, setError] = useState<string | null>(null);

  async function onCreate(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    setError(null);
    const fd = new FormData(e.currentTarget);
    const res = await fetch("/api/center/invitations", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        label: fd.get("label"),
        singleUse: fd.get("singleUse") === "on",
        requiresApproval: fd.get("requiresApproval") === "on",
        expiresAt: fd.get("expiresAt") || null,
        maxUses: fd.get("maxUses") ? Number(fd.get("maxUses")) : null,
        personId: fd.get("personId") || null,
      }),
    });
    if (!res.ok) {
      setError(t("error"));
      return;
    }
    const data = await res.json();
    setItems((prev) => [data.invitation, ...prev]);
    e.currentTarget.reset();
  }

  return (
    <div className="ou-fade space-y-6">
      <h1 className="ou-heading text-3xl">{t("invitationsHeading")}</h1>
      <p className="ou-muted max-w-2xl text-sm">{t("sharingExplain")}</p>

      <form className="ou-panel grid gap-3 p-5 sm:grid-cols-2" onSubmit={onCreate}>
        <label className="block sm:col-span-2">
          <span className="ou-label">Label</span>
          <input className="ou-input" name="label" required defaultValue="Davet" />
        </label>
        <label className="block">
          <span className="ou-label">{t("timeLimited")}</span>
          <input className="ou-input" name="expiresAt" type="datetime-local" />
        </label>
        <label className="block">
          <span className="ou-label">Max uses</span>
          <input className="ou-input" name="maxUses" type="number" min={1} />
        </label>
        <label className="block sm:col-span-2">
          <span className="ou-label">{t("peopleHeading")}</span>
          <select className="ou-input" name="personId" defaultValue="">
            <option value="">—</option>
            {people.map((p) => (
              <option key={p.id} value={p.id}>
                {p.displayName}
              </option>
            ))}
          </select>
        </label>
        <label className="flex items-center gap-2 text-sm">
          <input type="checkbox" name="singleUse" /> {t("singleUse")}
        </label>
        <label className="flex items-center gap-2 text-sm">
          <input type="checkbox" name="requiresApproval" /> {t("requiresApproval")}
        </label>
        {error && <p className="text-sm text-[var(--ou-strong)] sm:col-span-2">{error}</p>}
        <button type="submit" className="ou-btn-primary sm:col-span-2">
          {t("createInvite")}
        </button>
      </form>

      <ul className="space-y-3">
        {items.map((inv) => (
          <li key={inv.id} className="ou-panel p-4 text-sm">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <code className="text-[var(--ou-amber-soft)]">{inv.code}</code>
              <span className="ou-muted">
                {inv.useCount}
                {inv.maxUses != null ? ` / ${inv.maxUses}` : ""} uses
              </span>
            </div>
            <p className="mt-1">{inv.label}</p>
            <p className="ou-muted mt-1 text-xs">
              {formatDateTime(inv.createdAt)}
              {inv.singleUse ? ` · ${t("singleUse")}` : ""}
              {inv.requiresApproval ? ` · ${t("requiresApproval")}` : ""}
              {inv.revoked ? " · revoked" : ""}
            </p>
          </li>
        ))}
      </ul>
    </div>
  );
}
