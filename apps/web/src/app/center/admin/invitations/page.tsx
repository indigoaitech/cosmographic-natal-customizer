"use client";

import { FormEvent, useEffect, useState } from "react";
import type { Invitation } from "@/lib/center/types";
import { useI18n } from "@/components/center/I18nProvider";

export default function InvitationsPage() {
  const { t, formatDateTime } = useI18n();
  const [invitations, setInvitations] = useState<Invitation[]>([]);

  async function load() {
    const res = await fetch("/api/center/invitations");
    if (res.ok) {
      const data = await res.json();
      setInvitations(data.invitations || []);
    }
  }

  useEffect(() => {
    void load();
  }, []);

  async function onCreate(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    const fd = new FormData(e.currentTarget);
    await fetch("/api/center/invitations", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        singleUse: fd.get("singleUse") === "on",
        requiresApproval: fd.get("requiresApproval") === "on",
        expiresAt: fd.get("expiresAt") || undefined,
        note: fd.get("note") || undefined,
      }),
    });
    e.currentTarget.reset();
    await load();
  }

  return (
    <div>
      <div className="ouc-topbar">
        <h1 className="ouc-h1">{t("invites.title")}</h1>
      </div>
      <form className="ouc-panel" onSubmit={onCreate} style={{ marginBottom: "1rem" }}>
        <div className="ouc-grid ouc-grid-3">
          <label className="ouc-label">
            <input name="singleUse" type="checkbox" defaultChecked />{" "}
            {t("invites.singleUse")}
          </label>
          <label className="ouc-label">
            <input name="requiresApproval" type="checkbox" />{" "}
            {t("invites.approval")}
          </label>
          <div className="ouc-field">
            <label className="ouc-label">{t("invites.expires")}</label>
            <input name="expiresAt" type="datetime-local" className="ouc-input" />
          </div>
        </div>
        <div className="ouc-field">
          <input name="note" className="ouc-input" placeholder="Note" />
        </div>
        <button type="submit" className="ouc-btn ouc-btn-primary">
          {t("invites.new")}
        </button>
      </form>

      {invitations.length === 0 ? (
        <p className="ouc-muted">{t("empty.invites")}</p>
      ) : (
        <table className="ouc-table ouc-panel">
          <thead>
            <tr>
              <th>{t("invites.code")}</th>
              <th>{t("invites.status")}</th>
              <th>{t("invites.singleUse")}</th>
              <th>{t("invites.approval")}</th>
              <th>Created</th>
            </tr>
          </thead>
          <tbody>
            {invitations.map((inv) => (
              <tr key={inv.id}>
                <td>
                  <code>{inv.code}</code>
                </td>
                <td>{inv.status}</td>
                <td>{inv.singleUse ? "yes" : "no"}</td>
                <td>{inv.requiresApproval ? "yes" : "no"}</td>
                <td>{formatDateTime(inv.createdAt)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
      <p className="ouc-notice">{t("auth.sharingBody")}</p>
    </div>
  );
}
