"use client";

import { FormEvent, useEffect, useState } from "react";
import type { Group, WallPost } from "@/lib/center/types";
import { useI18n } from "@/components/center/I18nProvider";

export default function GroupsPage() {
  const { t, formatDateTime } = useI18n();
  const [groups, setGroups] = useState<Group[]>([]);
  const [selected, setSelected] = useState<string | null>(null);
  const [posts, setPosts] = useState<WallPost[]>([]);

  async function load() {
    const res = await fetch("/api/center/groups");
    if (res.ok) {
      const data = await res.json();
      setGroups(data.groups || []);
    }
  }

  useEffect(() => {
    void load();
  }, []);

  async function openGroup(id: string) {
    setSelected(id);
    const res = await fetch(`/api/center/groups?id=${id}`);
    if (res.ok) {
      const data = await res.json();
      setPosts(data.posts || []);
    }
  }

  async function onCreate(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    const fd = new FormData(e.currentTarget);
    await fetch("/api/center/groups", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        name: fd.get("name"),
        kind: fd.get("kind") || "custom",
        wallEnabled: fd.get("wallEnabled") === "on",
        description: fd.get("description") || "",
      }),
    });
    e.currentTarget.reset();
    await load();
  }

  async function onPost(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    if (!selected) return;
    const fd = new FormData(e.currentTarget);
    await fetch("/api/center/groups", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        action: "post",
        post: {
          groupId: selected,
          title: fd.get("title"),
          body: fd.get("body"),
          kind: fd.get("kind") || "announcement",
        },
      }),
    });
    e.currentTarget.reset();
    await openGroup(selected);
  }

  const group = groups.find((g) => g.id === selected);

  return (
    <div>
      <div className="ouc-topbar">
        <h1 className="ouc-h1">{t("groups.title")}</h1>
      </div>

      <form className="ouc-panel" onSubmit={onCreate} style={{ marginBottom: "1rem" }}>
        <div className="ouc-grid ouc-grid-3">
          <div className="ouc-field">
            <label className="ouc-label">{t("groups.new")}</label>
            <input name="name" className="ouc-input" required />
          </div>
          <div className="ouc-field">
            <label className="ouc-label">Kind</label>
            <select name="kind" className="ouc-select">
              <option value="students">students</option>
              <option value="clients">clients</option>
              <option value="family">family</option>
              <option value="custom">custom</option>
            </select>
          </div>
          <div className="ouc-field">
            <label className="ouc-label">
              <input name="wallEnabled" type="checkbox" defaultChecked />{" "}
              {t("groups.wall")}
            </label>
          </div>
        </div>
        <button type="submit" className="ouc-btn ouc-btn-primary">
          {t("common.create")}
        </button>
      </form>

      <div className="ouc-grid ouc-grid-2">
        <div className="ouc-grid">
          {groups.map((g) => (
            <button
              key={g.id}
              type="button"
              className="ouc-card"
              style={{ textAlign: "left" }}
              onClick={() => openGroup(g.id)}
            >
              <strong>{g.name}</strong>
              <p className="ouc-muted">
                {g.wallEnabled ? t("groups.wall") : t("groups.wallOff")} ·{" "}
                {g.memberPersonIds.length} {t("groups.members").toLowerCase()}
              </p>
            </button>
          ))}
        </div>
        <section className="ouc-panel">
          {group ? (
            <>
              <h2 style={{ marginTop: 0 }}>{group.name}</h2>
              <span className="ouc-badge" data-kind="group">
                {t("messages.group")}
              </span>
              {!group.wallEnabled ? (
                <p className="ouc-muted">{t("groups.wallOff")}</p>
              ) : (
                <>
                  <ul style={{ listStyle: "none", padding: 0 }}>
                    {posts.map((p) => (
                      <li
                        key={p.id}
                        style={{
                          borderBottom: "1px solid rgba(212,175,106,0.12)",
                          padding: "0.6rem 0",
                        }}
                      >
                        <strong>{p.title}</strong>
                        <div className="ouc-muted">{formatDateTime(p.createdAt)}</div>
                        <p>{p.body}</p>
                      </li>
                    ))}
                  </ul>
                  <form onSubmit={onPost}>
                    <div className="ouc-field">
                      <input
                        name="title"
                        className="ouc-input"
                        placeholder="Title"
                        required
                      />
                    </div>
                    <div className="ouc-field">
                      <textarea
                        name="body"
                        className="ouc-textarea"
                        rows={3}
                        required
                      />
                    </div>
                    <select name="kind" className="ouc-select">
                      <option value="announcement">announcement</option>
                      <option value="sky">sky</option>
                      <option value="discussion">discussion</option>
                      <option value="assignment">assignment</option>
                    </select>
                    <button
                      type="submit"
                      className="ouc-btn ouc-btn-primary"
                      style={{ marginTop: "0.5rem" }}
                    >
                      {t("messages.send")}
                    </button>
                  </form>
                </>
              )}
            </>
          ) : (
            <p className="ouc-muted">{t("empty.groups")}</p>
          )}
        </section>
      </div>
    </div>
  );
}
