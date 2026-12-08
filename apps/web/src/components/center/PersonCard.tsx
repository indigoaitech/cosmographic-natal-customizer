"use client";

import Link from "next/link";

import { useLocale } from "@/lib/center/i18n/LocaleProvider";
import type { MessageKey } from "@/lib/center/i18n/dictionaries";
import type { InfluenceLevel, PersonRecord, PersonRoleTag } from "@/lib/center/types";

const ROLE_KEY: Record<PersonRoleTag, MessageKey> = {
  client: "role_client",
  student: "role_student",
  family: "role_family",
  close_contact: "role_close_contact",
  followed: "role_followed",
};

const LEVEL_KEY: Record<InfluenceLevel, MessageKey> = {
  quiet: "influence_quiet",
  notable: "influence_notable",
  strong: "influence_strong",
};

export function PersonCard({
  person,
  influence,
  href,
}: {
  person: PersonRecord;
  influence: { level: InfluenceLevel; detail: string };
  href: string;
}) {
  const { t } = useLocale();
  return (
    <Link
      href={href}
      className="ou-person-card group block focus-visible:outline focus-visible:outline-2 focus-visible:outline-[var(--ou-amber)]"
    >
      <div className="flex items-start justify-between gap-3">
        <div>
          <h3 className="text-lg text-[var(--ou-text)] group-hover:text-[var(--ou-amber-soft)]">
            {person.displayName}
          </h3>
          <p className="ou-muted mt-1 text-sm">
            {[person.birthCity, person.birthCountry].filter(Boolean).join(", ") ||
              "—"}
          </p>
        </div>
        <span
          className={`ou-influence ou-influence-${influence.level}`}
          title={influence.detail}
        >
          <span aria-hidden="true" className="ou-influence-dot" />
          <span>{t(LEVEL_KEY[influence.level])}</span>
        </span>
      </div>
      <div className="mt-3 flex flex-wrap gap-2">
        {person.roles.map((role) => (
          <span key={role} className="ou-tag">
            {t(ROLE_KEY[role])}
          </span>
        ))}
      </div>
      <p className="ou-muted mt-3 text-xs">{influence.detail}</p>
    </Link>
  );
}

export function influenceForPerson(person: PersonRecord): {
  level: InfluenceLevel;
  detail: string;
} {
  // Deterministic demo signal from birth date day — not a live transit claim.
  const day = Number((person.birthDate || "01").slice(-2)) || 1;
  if (day % 5 === 0) {
    return {
      level: "strong",
      detail: "Saturn square natal Sun (örnek tarama)",
    };
  }
  if (day % 3 === 0) {
    return {
      level: "notable",
      detail: "Venus trine natal Moon (örnek tarama)",
    };
  }
  return { level: "quiet", detail: "Belirgin transit yok (örnek tarama)" };
}
