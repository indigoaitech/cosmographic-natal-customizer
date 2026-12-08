import { MessagesPageClient } from "@/components/center/MessagesPageClient";
import { requireUser } from "@/lib/center/auth-guard";
import { listThreadsForActor } from "@/lib/center/store";

export default async function ParticipantMessagesPage() {
  const { user } = await requireUser("participant");
  return (
    <MessagesPageClient
      role="participant"
      initialThreads={listThreadsForActor(user)}
    />
  );
}
