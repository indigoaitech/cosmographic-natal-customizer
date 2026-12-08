"use client";

import { useEffect, useState } from "react";
import type { Group, WallPost } from "@/lib/center/types";
import { useI18n } from "@/components/center/I18nProvider";

export default function MyGroupsPage() {
  const { t, formatDateTime } = useI18n();
  const [groups, setGroups] = useState<Group[]>([]);
  const [posts, setPosts] = useState<WallPost[]>([]);
  const [selected, setSelected] = useState<string | null>(null);

  useEffect(() => {
    fetch("/api/center/groups")
      .then((r) => r.json())
      .then((data) => setGroups(data.groups || []))
      .catch(() => undefined);
  }, []);

  async function openGroup(id: string) {
    setSelected(id);
    const res = await fetch(`/api/center/groups?id=${id}`);
    if (res.ok) {
      const data = await res.json();
      setPosts(data.posts || []);
    }
  }

  return (
    <div>
      <div className="ouc-topbar">
        <h1 className="ouc-h1">{t("nav.myGroups")}</h1>
      </div>
      <div className="ouc-grid ouc-grid-2">
        <div>
          {groups.length === 0 ? (
            <p className="ouc-muted">{t("empty.groups")}</p>
          ) : (
            groups.map((g) => (
              <button
                key={g.id}
                type="button"
                className="ouc-card"
                style={{ width: "100%", textAlign: "left", marginBottom: "0.5rem" }}
                onClick={() => openGroup(g.id)}
              >
                <strong>{g.name}</strong>
                <p className="ouc-muted">
                  {g.wallEnabled ? t("groups.wall") : t("groups.wallOff")}
                </p>
              </button>
            ))
          )}
        </div>
        <section className="ouc-panel">
          {!selected ? (
            <p className="ouc-muted">{t("common.empty")}</p>
          ) : (
            posts.map((p) => (
              <div
                key={p.id}
                style={{
                  padding: "0.6rem 0",
                  borderBottom: "1px solid rgba(212,175,106,0.12)",
                }}
              >
                <span className="ouc-badge" data-kind="group">
                  {t("messages.group")}
                </span>
                <strong> {p.title}</strong>
                <div className="ouc-muted">{formatDateTime(p.createdAt)}</div>
                <p>{p.body}</p>
              </div>
            ))
          )}
        </section>
      </div>
    </div>
  );
}
