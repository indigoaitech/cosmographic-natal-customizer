"use client";

import { FormEvent, useEffect, useState } from "react";
import type { Message, MessageThread } from "@/lib/center/types";
import { useI18n } from "@/components/center/I18nProvider";

export default function MessagesPage() {
  const { t, formatDateTime } = useI18n();
  const [threads, setThreads] = useState<MessageThread[]>([]);
  const [threadId, setThreadId] = useState<string | null>(null);
  const [messages, setMessages] = useState<Message[]>([]);

  async function loadThreads() {
    const res = await fetch("/api/center/messages");
    if (res.ok) {
      const data = await res.json();
      setThreads(data.threads || []);
    }
  }

  async function openThread(id: string) {
    setThreadId(id);
    const res = await fetch(`/api/center/messages?threadId=${id}`);
    if (res.ok) {
      const data = await res.json();
      setMessages(data.messages || []);
    }
  }

  useEffect(() => {
    void loadThreads();
  }, []);

  async function onSend(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    if (!threadId) return;
    const fd = new FormData(e.currentTarget);
    await fetch("/api/center/messages", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        threadId,
        body: fd.get("body"),
        kind: fd.get("kind") || "message",
      }),
    });
    e.currentTarget.reset();
    await openThread(threadId);
  }

  return (
    <div>
      <div className="ouc-topbar">
        <h1 className="ouc-h1">{t("messages.title")}</h1>
      </div>
      <div className="ouc-grid ouc-grid-2">
        <div className="ouc-panel">
          {threads.length === 0 ? (
            <p className="ouc-muted">{t("empty.messages")}</p>
          ) : (
            threads.map((th) => (
              <button
                key={th.id}
                type="button"
                className="ouc-card"
                style={{
                  width: "100%",
                  textAlign: "left",
                  marginBottom: "0.5rem",
                }}
                onClick={() => openThread(th.id)}
              >
                <span
                  className="ouc-badge"
                  data-kind={th.kind === "direct" ? "direct" : "group"}
                >
                  {th.kind === "direct"
                    ? t("messages.direct")
                    : t("messages.group")}
                </span>
                <div>
                  <strong>{th.title}</strong>
                </div>
                <div className="ouc-muted">{formatDateTime(th.updatedAt)}</div>
              </button>
            ))
          )}
        </div>
        <div className="ouc-panel">
          {!threadId ? (
            <p className="ouc-muted">{t("messages.empty")}</p>
          ) : (
            <>
              <div style={{ maxHeight: 360, overflow: "auto", marginBottom: "1rem" }}>
                {messages.map((m) => (
                  <div
                    key={m.id}
                    style={{
                      padding: "0.55rem 0",
                      borderBottom: "1px solid rgba(212,175,106,0.1)",
                    }}
                  >
                    <span className="ouc-badge">{m.kind}</span>
                    <div className="ouc-muted">{formatDateTime(m.createdAt)}</div>
                    <p style={{ marginBottom: 0 }}>{m.body}</p>
                  </div>
                ))}
              </div>
              <form onSubmit={onSend}>
                <div className="ouc-field">
                  <textarea
                    name="body"
                    className="ouc-textarea"
                    rows={3}
                    placeholder={t("messages.compose")}
                    required
                  />
                </div>
                <select name="kind" className="ouc-select">
                  <option value="message">message</option>
                  <option value="reminder">reminder</option>
                  <option value="interpretation">interpretation</option>
                  <option value="announcement">announcement</option>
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
        </div>
      </div>
    </div>
  );
}
