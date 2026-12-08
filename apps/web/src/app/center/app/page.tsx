import { ParticipantHomeClient } from "@/components/center/ParticipantHomeClient";
import { requireUser } from "@/lib/center/auth-guard";
import {
  getPersonForActor,
  listGroupsForActor,
  listThreadsForActor,
} from "@/lib/center/store";

export default async function ParticipantHomePage() {
  const { user } = await requireUser("participant");
  const person = user.personId
    ? getPersonForActor(user.personId, user)
    : null;
  const groups = listGroupsForActor(user);
  const threads = listThreadsForActor(user);

  return (
    <ParticipantHomeClient
      person={person}
      groupCount={groups.length}
      messageCount={threads.length}
    />
  );
}
