import { GroupsPageClient } from "@/components/center/GroupsPageClient";
import { requireUser } from "@/lib/center/auth-guard";
import { listGroupsForActor } from "@/lib/center/store";

export default async function AdminGroupsPage() {
  const { user } = await requireUser("astrologer");
  return (
    <GroupsPageClient
      role="astrologer"
      initialGroups={listGroupsForActor(user)}
    />
  );
}
