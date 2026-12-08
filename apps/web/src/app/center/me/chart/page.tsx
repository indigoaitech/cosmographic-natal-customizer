import { ParticipantChartClient } from "@/components/center/ParticipantChartClient";
import { requireUser } from "@/lib/center/require-user";
import { readStore } from "@/lib/center/store";
import { t } from "@/lib/center/i18n/messages";

export default async function MyChartPage() {
  const { user, locale } = await requireUser("participant");
  const store = await readStore();
  const person = store.people.find((p) => p.id === user.personId);

  if (!person) {
    return <p className="ouc-muted">{t(locale, "error.notFound")}</p>;
  }

  return <ParticipantChartClient personId={person.id} personName={person.displayName} />;
}
