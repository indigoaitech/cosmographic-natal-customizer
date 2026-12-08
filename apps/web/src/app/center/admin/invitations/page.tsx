import { InvitationsPageClient } from "@/components/center/InvitationsPageClient";
import { requireUser } from "@/lib/center/auth-guard";
import { listInvitations, listPeopleForAstrologer } from "@/lib/center/store";

export default async function InvitationsPage() {
  await requireUser("astrologer");
  return (
    <InvitationsPageClient
      initial={listInvitations()}
      people={listPeopleForAstrologer()}
    />
  );
}
