import { GroupsPageClient } from "@/components/center/GroupsPageClient";
import { requireUser } from "@/lib/center/auth-guard";
import { listGroupsForActor } from "@/lib/center/store";

export default async function ParticipantGroupsPage() {
  const { user } = await requireUser("participant");
  return (
    <GroupsPageClient
      role="participant"
      initialGroups={listGroupsForActor(user)}
    />
  );
}
