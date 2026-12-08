import Link from "next/link";
import { AdminDashboardClient } from "@/components/center/AdminDashboardClient";
import { requireUser } from "@/lib/center/require-user";
import { readStore } from "@/lib/center/store";
import { getEphemerisProvider } from "@/lib/center/providers";
import { t } from "@/lib/center/i18n/messages";

export default async function AdminDashboardPage() {
  const { user, locale } = await requireUser("astrologer");
  const store = await readStore();
  const provider = getEphemerisProvider();
  const info = await provider.info();
  const influences = await provider.scanTransits({
    natalPersonId: store.people[0]?.id || "none",
    fromIso: new Date().toISOString(),
    toIso: new Date(Date.now() + 86400000 * 7).toISOString(),
  });

  return (
    <div>
      <div className="ouc-topbar">
        <div>
          <h1 className="ouc-h1">{t(locale, "dashboard.welcome")}</h1>
          <p className="ouc-muted">
            {user.displayName} · {store.people.length}{" "}
            {t(locale, "nav.people").toLowerCase()}
          </p>
        </div>
      </div>

      <div className="ouc-grid ouc-grid-3" style={{ marginBottom: "1rem" }}>
        <Link className="ouc-card" href="/center/admin/people">
          <strong>{t(locale, "dashboard.quickPeople")}</strong>
          <p className="ouc-muted">{store.people.length}</p>
        </Link>
        <Link className="ouc-card" href="/center/admin/messages">
          <strong>{t(locale, "dashboard.quickMessages")}</strong>
          <p className="ouc-muted">{store.threads.length}</p>
        </Link>
        <Link className="ouc-card" href="/center/admin/invitations">
          <strong>{t(locale, "dashboard.quickInvites")}</strong>
          <p className="ouc-muted">
            {store.invitations.filter((i) => i.status === "active").length}
          </p>
        </Link>
      </div>

      <AdminDashboardClient
        influences={influences.map((h) => ({
          ...h,
          personName: store.people[0]?.displayName || "—",
        }))}
        providerName={info.productName}
        connected={info.connected}
        licenseNote={info.licenseNote}
      />
    </div>
  );
}
