"use client";

import { FormEvent, useState } from "react";

import { useLocale } from "@/lib/center/i18n/LocaleProvider";
import type { GroupRecord, Role, WallPost } from "@/lib/center/types";

export function GroupsPageClient({
  role,
  initialGroups,
}: {
  role: Role;
  initialGroups: GroupRecord[];
}) {
  const { t, formatDateTime } = useLocale();
  const [groups] = useState(initialGroups);
  const [active, setActive] = useState(initialGroups[0]?.id ?? null);
  const [posts, setPosts] = useState<WallPost[]>([]);

  async function openGroup(id: string) {
    setActive(id);
    const res = await fetch(`/api/center/groups?groupId=${id}`);
    if (!res.ok) return;
    const data = await res.json();
    setPosts(data.posts || []);
  }

  async function onPost(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    if (!active || role !== "astrologer") return;
    const fd = new FormData(e.currentTarget);
    const res = await fetch("/api/center/groups", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        groupId: active,
        title: fd.get("title"),
        body: fd.get("body"),
        kind: fd.get("kind") || "announcement",
      }),
    });
    if (!res.ok) return;
    const data = await res.json();
    setPosts((prev) => [data.post, ...prev]);
    e.currentTarget.reset();
  }

  const current = groups.find((g) => g.id === active);

  return (
    <div className="ou-fade space-y-6">
      <h1 className="ou-heading text-3xl">{t("groupsHeading")}</h1>
      {groups.length === 0 ? (
        <p className="ou-muted">{t("noGroups")}</p>
      ) : (
        <div className="grid gap-4 lg:grid-cols-[260px_1fr]">
          <aside className="space-y-2">
            {groups.map((g) => (
              <button
                key={g.id}
                type="button"
                className={`ou-panel block w-full px-4 py-3 text-left text-sm ${
                  active === g.id ? "border-[var(--ou-amber)]" : ""
                }`}
                onClick={() => openGroup(g.id)}
              >
                <span className="font-medium">{g.name}</span>
                <span className="ou-muted mt-1 block text-xs">
                  {g.wallEnabled ? t("wallEnabled") : t("wallDisabled")} ·{" "}
                  {t("groupWall")}
                </span>
              </button>
            ))}
          </aside>
          <section className="ou-panel space-y-4 p-5">
            {!current ? (
              <p className="ou-muted">{t("empty")}</p>
            ) : (
              <>
                <div>
                  <h2 className="ou-heading text-xl">{current.name}</h2>
                  <p className="ou-muted mt-1 text-sm">{current.description}</p>
                </div>
                {role === "astrologer" && current.wallEnabled && (
                  <form className="space-y-2 border-b border-[var(--ou-border)] pb-4" onSubmit={onPost}>
                    <input className="ou-input" name="title" required placeholder="Title" />
                    <textarea className="ou-input min-h-[80px]" name="body" required />
                    <select className="ou-input" name="kind" defaultValue="announcement">
                      <option value="announcement">announcement</option>
                      <option value="assignment">assignment</option>
                      <option value="sky">sky</option>
                      <option value="discussion">discussion</option>
                    </select>
                    <button type="submit" className="ou-btn-primary">
                      {t("postAnnouncement")}
                    </button>
                  </form>
                )}
                <ul className="space-y-3">
                  {posts.map((p) => (
                    <li
                      key={p.id}
                      className="rounded-md border border-[var(--ou-border)] px-3 py-3 text-sm"
                    >
                      <p className="font-medium text-[var(--ou-amber-soft)]">
                        {p.title}
                      </p>
                      <p className="mt-1">{p.body}</p>
                      <p className="ou-muted mt-2 text-xs">
                        {p.kind} · {formatDateTime(p.createdAt)} · {t("groupWall")}
                      </p>
                    </li>
                  ))}
                  {posts.length === 0 && (
                    <li className="ou-muted text-sm">{t("empty")}</li>
                  )}
                </ul>
              </>
            )}
          </section>
        </div>
      )}
    </div>
  );
}
