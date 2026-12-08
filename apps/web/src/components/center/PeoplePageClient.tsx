"use client";

import { FormEvent, useMemo, useState } from "react";

import { influenceForPerson, PersonCard } from "@/components/center/PersonCard";
import { useLocale } from "@/lib/center/i18n/LocaleProvider";
import type { PersonRecord, PersonRoleTag } from "@/lib/center/types";

export function PeoplePageClient({
  initialPeople,
}: {
  initialPeople: PersonRecord[];
}) {
  const { t } = useLocale();
  const [people, setPeople] = useState(initialPeople);
  const [q, setQ] = useState("");
  const [role, setRole] = useState<string>("all");
  const [open, setOpen] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const filtered = useMemo(() => {
    return people.filter((p) => {
      const matchQ =
        !q ||
        p.displayName.toLowerCase().includes(q.toLowerCase()) ||
        (p.birthCity || "").toLowerCase().includes(q.toLowerCase());
      const matchRole = role === "all" || p.roles.includes(role as PersonRoleTag);
      return matchQ && matchRole;
    });
  }, [people, q, role]);

  async function onCreate(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    setError(null);
    const fd = new FormData(e.currentTarget);
    const res = await fetch("/api/center/people", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        displayName: fd.get("displayName"),
        birthDate: fd.get("birthDate") || null,
        birthTime: fd.get("birthTime") || null,
        birthCity: fd.get("birthCity") || null,
        birthCountry: fd.get("birthCountry") || null,
        timezone: fd.get("timezone") || "Europe/Istanbul",
        birthTimeConfidence: fd.get("birthTimeConfidence") || null,
        notes: fd.get("notes") || null,
        roles: [String(fd.get("role") || "client")],
      }),
    });
    if (!res.ok) {
      setError(t("error"));
      return;
    }
    const data = await res.json();
    setPeople((prev) => [...prev, data.person].sort((a, b) =>
      a.displayName.localeCompare(b.displayName),
    ));
    setOpen(false);
    e.currentTarget.reset();
  }

  return (
    <div className="ou-fade space-y-6">
      <div className="flex flex-wrap items-end justify-between gap-3">
        <div>
          <h1 className="ou-heading text-3xl">{t("peopleHeading")}</h1>
          <p className="ou-muted mt-1 text-sm">{t("linkDoesNotShare")}</p>
        </div>
        <button type="button" className="ou-btn-primary" onClick={() => setOpen((v) => !v)}>
          {t("addPerson")}
        </button>
      </div>

      <div className="flex flex-wrap gap-3">
        <input
          className="ou-input max-w-xs"
          placeholder={t("search")}
          value={q}
          onChange={(e) => setQ(e.target.value)}
          aria-label={t("search")}
        />
        <select
          className="ou-input max-w-[12rem]"
          value={role}
          onChange={(e) => setRole(e.target.value)}
          aria-label={t("filter")}
        >
          <option value="all">{t("filter")}</option>
          <option value="client">{t("role_client")}</option>
          <option value="student">{t("role_student")}</option>
          <option value="family">{t("role_family")}</option>
          <option value="close_contact">{t("role_close_contact")}</option>
          <option value="followed">{t("role_followed")}</option>
        </select>
      </div>

      {open && (
        <form className="ou-panel grid gap-3 p-5 sm:grid-cols-2" onSubmit={onCreate}>
          <label className="block sm:col-span-2">
            <span className="ou-label">{t("displayName")}</span>
            <input className="ou-input" name="displayName" required />
          </label>
          <label className="block">
            <span className="ou-label">{t("birthDate")}</span>
            <input className="ou-input" name="birthDate" type="date" />
          </label>
          <label className="block">
            <span className="ou-label">{t("birthTime")}</span>
            <input className="ou-input" name="birthTime" type="time" />
          </label>
          <label className="block">
            <span className="ou-label">{t("city")}</span>
            <input className="ou-input" name="birthCity" />
          </label>
          <label className="block">
            <span className="ou-label">{t("country")}</span>
            <input className="ou-input" name="birthCountry" defaultValue="Türkiye" />
          </label>
          <label className="block">
            <span className="ou-label">{t("timezone")}</span>
            <input className="ou-input" name="timezone" defaultValue="Europe/Istanbul" />
          </label>
          <label className="block">
            <span className="ou-label">{t("roles")}</span>
            <select className="ou-input" name="role" defaultValue="client">
              <option value="client">{t("role_client")}</option>
              <option value="student">{t("role_student")}</option>
              <option value="family">{t("role_family")}</option>
              <option value="close_contact">{t("role_close_contact")}</option>
              <option value="followed">{t("role_followed")}</option>
            </select>
          </label>
          <label className="block sm:col-span-2">
            <span className="ou-label">{t("timeConfidence")}</span>
            <input className="ou-input" name="birthTimeConfidence" />
          </label>
          <label className="block sm:col-span-2">
            <span className="ou-label">{t("notes")}</span>
            <textarea className="ou-input min-h-[80px]" name="notes" />
          </label>
          {error && <p className="text-sm text-[var(--ou-strong)] sm:col-span-2">{error}</p>}
          <div className="flex gap-2 sm:col-span-2">
            <button type="submit" className="ou-btn-primary">
              {t("save")}
            </button>
            <button type="button" className="ou-btn-ghost" onClick={() => setOpen(false)}>
              {t("cancel")}
            </button>
          </div>
        </form>
      )}

      {filtered.length === 0 ? (
        <p className="ou-muted">{t("noPeople")}</p>
      ) : (
        <div className="ou-grid-cards">
          {filtered.map((p) => (
            <PersonCard
              key={p.id}
              person={p}
              influence={influenceForPerson(p)}
              href={`/center/admin/people/${p.id}`}
            />
          ))}
        </div>
      )}
    </div>
  );
}
