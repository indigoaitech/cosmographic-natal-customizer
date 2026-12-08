"use client";

import { FormEvent, useEffect, useState } from "react";
import type { PersonList } from "@/lib/center/types";
import { useI18n } from "@/components/center/I18nProvider";

export default function ListsPage() {
  const { t } = useI18n();
  const [lists, setLists] = useState<PersonList[]>([]);
  const [name, setName] = useState("");

  async function load() {
    const res = await fetch("/api/center/lists");
    if (res.ok) {
      const data = await res.json();
      setLists(data.lists || []);
    }
  }

  useEffect(() => {
    void load();
  }, []);

  async function onCreate(e: FormEvent) {
    e.preventDefault();
    await fetch("/api/center/lists", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ name, kind: "custom" }),
    });
    setName("");
    await load();
  }

  return (
    <div>
      <div className="ouc-topbar">
        <h1 className="ouc-h1">{t("lists.title")}</h1>
      </div>
      <form onSubmit={onCreate} className="ouc-panel" style={{ marginBottom: "1rem" }}>
        <div className="ouc-field">
          <label className="ouc-label">{t("lists.new")}</label>
          <input
            className="ouc-input"
            value={name}
            onChange={(e) => setName(e.target.value)}
            required
          />
        </div>
        <button type="submit" className="ouc-btn ouc-btn-primary">
          {t("common.create")}
        </button>
      </form>
      <div className="ouc-grid ouc-grid-3">
        {lists.map((l) => (
          <div key={l.id} className="ouc-card">
            <strong>{l.name}</strong>
            <p className="ouc-muted">{l.kind}</p>
          </div>
        ))}
      </div>
    </div>
  );
}
