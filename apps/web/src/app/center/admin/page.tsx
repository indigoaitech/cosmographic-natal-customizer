import { AdminDashboardClient } from "@/components/center/AdminDashboardClient";
import { requireUser } from "@/lib/center/auth-guard";
import { listInvitations, listPeopleForAstrologer, listLists } from "@/lib/center/store";

export default async function AdminDashboardPage() {
  await requireUser("astrologer");
  const people = listPeopleForAstrologer();
  const lists = listLists();
  const invitations = listInvitations();

  return (
    <AdminDashboardClient
      peopleCount={people.length}
      listCount={lists.length}
      inviteCount={invitations.length}
      people={people.slice(0, 6)}
    />
  );
}
