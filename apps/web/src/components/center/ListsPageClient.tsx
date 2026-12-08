"use client";

import Link from "next/link";

import { useLocale } from "@/lib/center/i18n/LocaleProvider";
import type { MessageKey } from "@/lib/center/i18n/dictionaries";
import type { ListKind, PeopleList, PersonRecord } from "@/lib/center/types";

const KIND_KEY: Record<ListKind, MessageKey> = {
  clients: "list_clients",
  students: "list_students",
  family: "list_family",
  close_contacts: "list_close_contacts",
  favorites: "list_favorites",
  custom: "list_custom",
};

export function ListsPageClient({
  lists,
  people,
}: {
  lists: PeopleList[];
  people: PersonRecord[];
}) {
  const { t } = useLocale();
  const byId = Object.fromEntries(people.map((p) => [p.id, p]));

  return (
    <div className="ou-fade space-y-6">
      <h1 className="ou-heading text-3xl">{t("listsHeading")}</h1>
      <div className="grid gap-4 lg:grid-cols-2">
        {lists.map((list) => (
          <section key={list.id} className="ou-panel p-5">
            <h2 className="ou-heading text-xl">{list.name}</h2>
            <p className="ou-muted mt-1 text-xs uppercase tracking-wider">
              {t(KIND_KEY[list.kind])}
            </p>
            <ul className="mt-4 space-y-2 text-sm">
              {list.personIds.map((id) => (
                <li key={id}>
                  <Link
                    href={`/center/admin/people/${id}`}
                    className="text-[var(--ou-amber-soft)] hover:underline"
                  >
                    {byId[id]?.displayName || id}
                  </Link>
                </li>
              ))}
              {list.personIds.length === 0 && (
                <li className="ou-muted">{t("empty")}</li>
              )}
            </ul>
          </section>
        ))}
      </div>
    </div>
  );
}
