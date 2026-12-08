"use client";

import { FormEvent, useState } from "react";

import { useLocale } from "@/lib/center/i18n/LocaleProvider";
import type { Message, MessageThread, Role } from "@/lib/center/types";

export function MessagesPageClient({
  role,
  initialThreads,
}: {
  role: Role;
  initialThreads: MessageThread[];
}) {
  const { t, formatDateTime } = useLocale();
  const [threads, setThreads] = useState(initialThreads);
  const [active, setActive] = useState<string | null>(
    initialThreads[0]?.id ?? null,
  );
  const [messages, setMessages] = useState<Message[]>([]);
  const [loading, setLoading] = useState(false);

  async function openThread(id: string) {
    setActive(id);
    setLoading(true);
    const res = await fetch(`/api/center/messages?threadId=${id}`);
    setLoading(false);
    if (!res.ok) return;
    const data = await res.json();
    setMessages(data.messages || []);
  }

  async function onSend(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    if (!active) return;
    const fd = new FormData(e.currentTarget);
    const body = String(fd.get("body") || "");
    if (!body.trim()) return;
    const res = await fetch("/api/center/messages", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ threadId: active, body }),
    });
    if (!res.ok) return;
    const data = await res.json();
    setMessages((prev) => [...prev, data.message]);
    setThreads((prev) =>
      prev
        .map((th) =>
          th.id === data.thread.id ? data.thread : th,
        )
        .sort((a, b) => b.updatedAt.localeCompare(a.updatedAt)),
    );
    e.currentTarget.reset();
  }

  return (
    <div className="ou-fade space-y-6">
      <div>
        <h1 className="ou-heading text-3xl">{t("messagesHeading")}</h1>
        <p className="ou-muted mt-1 text-sm">
          {t("privateMessage")} · {role}
        </p>
      </div>
      <div className="grid gap-4 lg:grid-cols-[280px_1fr]">
        <aside className="ou-panel divide-y divide-[var(--ou-border)] overflow-hidden">
          {threads.length === 0 && (
            <p className="ou-muted p-4 text-sm">{t("noMessages")}</p>
          )}
          {threads.map((th) => (
            <button
              key={th.id}
              type="button"
              className={`block w-full px-4 py-3 text-left text-sm ${
                active === th.id
                  ? "bg-[var(--ou-amber)]/10 text-[var(--ou-amber-soft)]"
                  : "text-[var(--ou-text)]"
              }`}
              onClick={() => openThread(th.id)}
            >
              <span className="font-medium">{th.subject}</span>
              <span className="ou-muted mt-1 block text-xs">
                {formatDateTime(th.updatedAt)}
              </span>
            </button>
          ))}
        </aside>
        <section className="ou-panel flex min-h-[360px] flex-col p-4">
          {!active ? (
            <p className="ou-muted text-sm">{t("noMessages")}</p>
          ) : (
            <>
              <div className="flex-1 space-y-3 overflow-y-auto">
                {loading && <p className="ou-muted text-sm">{t("loading")}</p>}
                {messages.map((m) => (
                  <div
                    key={m.id}
                    className="rounded-md border border-[var(--ou-border)] bg-[var(--ou-ink)]/40 px-3 py-2 text-sm"
                  >
                    <p>{m.body}</p>
                    <p className="ou-muted mt-1 text-xs">
                      {formatDateTime(m.createdAt)}
                    </p>
                  </div>
                ))}
              </div>
              <form className="mt-4 flex gap-2" onSubmit={onSend}>
                <input
                  className="ou-input"
                  name="body"
                  required
                  placeholder={t("sendMessage")}
                />
                <button type="submit" className="ou-btn-primary shrink-0">
                  {t("sendMessage")}
                </button>
              </form>
            </>
          )}
        </section>
      </div>
    </div>
  );
}
