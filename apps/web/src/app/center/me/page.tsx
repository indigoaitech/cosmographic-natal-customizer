import Link from "next/link";
import { requireUser } from "@/lib/center/require-user";
import { filterGroupsForUser, filterThreadsForUser } from "@/lib/center/access";
import { readStore } from "@/lib/center/store";
import { t } from "@/lib/center/i18n/messages";

export default async function ParticipantHomePage() {
  const { user, locale } = await requireUser("participant");
  const store = await readStore();
  const threads = filterThreadsForUser(user, store);
  const groups = filterGroupsForUser(user, store);

  return (
    <div>
      <div className="ouc-topbar">
        <div>
          <h1 className="ouc-h1">{t(locale, "participant.welcome")}</h1>
          <p className="ouc-muted">{t(locale, "participant.sharedOnly")}</p>
        </div>
      </div>
      <div className="ouc-grid ouc-grid-3">
        <Link className="ouc-card" href="/center/me/chart">
          <strong>{t(locale, "nav.myChart")}</strong>
        </Link>
        <Link className="ouc-card" href="/center/me/messages">
          <strong>{t(locale, "nav.updates")}</strong>
          <p className="ouc-muted">{threads.length}</p>
        </Link>
        <Link className="ouc-card" href="/center/me/groups">
          <strong>{t(locale, "nav.myGroups")}</strong>
          <p className="ouc-muted">{groups.length}</p>
        </Link>
      </div>
    </div>
  );
}
