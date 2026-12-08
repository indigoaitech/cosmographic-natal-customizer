"use client";

import Link from "next/link";
import { FormEvent, useMemo, useState } from "react";
import { useRouter } from "next/navigation";
import type { PersonLink, PersonList, PersonProfile } from "@/lib/center/types";
import { useI18n } from "./I18nProvider";

export function PeoplePageClient({
  people: initial,
  lists,
  links,
}: {
  people: PersonProfile[];
  lists: PersonList[];
  links: PersonLink[];
}) {
  const { t } = useI18n();
  const router = useRouter();
  const [q, setQ] = useState("");
  const [listId, setListId] = useState("");
  const [people, setPeople] = useState(initial);
  const [showForm, setShowForm] = useState(false);

  const filtered = useMemo(() => {
    return people.filter((p) => {
      if (listId && !p.listIds.includes(listId)) return false;
      if (q && !p.displayName.toLowerCase().includes(q.toLowerCase()))
        return false;
      return true;
    });
  }, [people, q, listId]);

  async function onCreate(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    const fd = new FormData(e.currentTarget);
    const roles = String(fd.get("roles") || "client")
      .split(",")
      .map((r) => r.trim())
      .filter(Boolean);
    const res = await fetch("/api/center/people", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        displayName: fd.get("displayName"),
        birthDate: fd.get("birthDate") || undefined,
        birthTime: fd.get("birthTime") || undefined,
        birthPlace: fd.get("birthPlace") || undefined,
        timezone: fd.get("timezone") || "Europe/Istanbul",
        birthTimeConfidence: fd.get("birthTimeConfidence") || undefined,
        birthTimeSource: fd.get("birthTimeSource") || undefined,
        notes: fd.get("notes") || undefined,
        eyeColor: fd.get("eyeColor") || undefined,
        hairColor: fd.get("hairColor") || undefined,
        roles,
        listIds: fd.get("listId") ? [String(fd.get("listId"))] : [],
      }),
    });
    const data = await res.json();
    if (res.ok) {
      setPeople((prev) => [...prev, data.person]);
      setShowForm(false);
      router.refresh();
    }
  }

  return (
    <div>
      <div className="ouc-topbar">
        <h1 className="ouc-h1">{t("people.title")}</h1>
        <button
          type="button"
          className="ouc-btn ouc-btn-primary"
          onClick={() => setShowForm((v) => !v)}
        >
          {t("people.new")}
        </button>
      </div>

      <div
        className="ouc-grid ouc-grid-2"
        style={{ marginBottom: "1rem", alignItems: "end" }}
      >
        <div className="ouc-field" style={{ marginBottom: 0 }}>
          <label className="ouc-label" htmlFor="search">
            {t("common.search")}
          </label>
          <input
            id="search"
            className="ouc-input"
            value={q}
            onChange={(e) => setQ(e.target.value)}
          />
        </div>
        <div className="ouc-field" style={{ marginBottom: 0 }}>
          <label className="ouc-label" htmlFor="listFilter">
            {t("common.filter")}
          </label>
          <select
            id="listFilter"
            className="ouc-select"
            value={listId}
            onChange={(e) => setListId(e.target.value)}
          >
            <option value="">—</option>
            {lists.map((l) => (
              <option key={l.id} value={l.id}>
                {l.name}
              </option>
            ))}
          </select>
        </div>
      </div>

      {showForm ? (
        <form className="ouc-panel" onSubmit={onCreate} style={{ marginBottom: "1rem" }}>
          <div className="ouc-grid ouc-grid-2">
            <div className="ouc-field">
              <label className="ouc-label">{t("people.name")}</label>
              <input name="displayName" className="ouc-input" required />
            </div>
            <div className="ouc-field">
              <label className="ouc-label">{t("people.roles")}</label>
              <input
                name="roles"
                className="ouc-input"
                defaultValue="client"
                placeholder="client,student"
              />
            </div>
            <div className="ouc-field">
              <label className="ouc-label">{t("people.birthDate")}</label>
              <input name="birthDate" type="date" className="ouc-input" />
            </div>
            <div className="ouc-field">
              <label className="ouc-label">{t("people.birthTime")}</label>
              <input name="birthTime" type="time" className="ouc-input" />
            </div>
            <div className="ouc-field">
              <label className="ouc-label">{t("people.birthPlace")}</label>
              <input name="birthPlace" className="ouc-input" />
            </div>
            <div className="ouc-field">
              <label className="ouc-label">{t("people.timezone")}</label>
              <input
                name="timezone"
                className="ouc-input"
                defaultValue="Europe/Istanbul"
              />
            </div>
            <div className="ouc-field">
              <label className="ouc-label">{t("people.confidence")}</label>
              <select name="birthTimeConfidence" className="ouc-select">
                <option value="exact">exact</option>
                <option value="approximate">approximate</option>
                <option value="unknown">unknown</option>
                <option value="rectified">rectified</option>
              </select>
            </div>
            <div className="ouc-field">
              <label className="ouc-label">{t("people.source")}</label>
              <input name="birthTimeSource" className="ouc-input" />
            </div>
            <div className="ouc-field">
              <label className="ouc-label">{t("people.eyeColor")}</label>
              <input name="eyeColor" className="ouc-input" />
            </div>
            <div className="ouc-field">
              <label className="ouc-label">{t("people.hairColor")}</label>
              <input name="hairColor" className="ouc-input" />
            </div>
            <div className="ouc-field">
              <label className="ouc-label">{t("people.lists")}</label>
              <select name="listId" className="ouc-select">
                <option value="">—</option>
                {lists.map((l) => (
                  <option key={l.id} value={l.id}>
                    {l.name}
                  </option>
                ))}
              </select>
            </div>
            <div className="ouc-field">
              <label className="ouc-label">{t("people.notes")}</label>
              <textarea name="notes" className="ouc-textarea" rows={2} />
            </div>
          </div>
          <button type="submit" className="ouc-btn ouc-btn-primary">
            {t("common.save")}
          </button>
        </form>
      ) : null}

      {filtered.length === 0 ? (
        <p className="ouc-muted">{t("empty.people")}</p>
      ) : (
        <div className="ouc-grid ouc-grid-3">
          {filtered.map((p) => {
            const linked = links.filter(
              (l) => l.fromPersonId === p.id || l.toPersonId === p.id,
            ).length;
            return (
              <Link
                key={p.id}
                href={`/center/admin/people/${p.id}`}
                className="ouc-card"
              >
                <strong>{p.displayName}</strong>
                <div style={{ marginTop: "0.4rem", display: "flex", gap: "0.3rem", flexWrap: "wrap" }}>
                  {p.roles.map((r) => (
                    <span key={r} className="ouc-badge">
                      {t(`role.${r}` as "role.client")}
                    </span>
                  ))}
                  <span
                    className="ouc-badge"
                    data-level="calm"
                    title={t("influence.calm")}
                  >
                    ◐ {t("influence.calm")}
                  </span>
                </div>
                <p className="ouc-muted" style={{ marginBottom: 0 }}>
                  {p.birthPlace || "—"}
                  {linked ? ` · ${linked} ${t("people.links").toLowerCase()}` : ""}
                </p>
              </Link>
            );
          })}
        </div>
      )}
    </div>
  );
}
