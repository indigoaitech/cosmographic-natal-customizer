import { MessagesPageClient } from "@/components/center/MessagesPageClient";
import { requireUser } from "@/lib/center/auth-guard";
import { listThreadsForActor } from "@/lib/center/store";

export default async function AdminMessagesPage() {
  const { user } = await requireUser("astrologer");
  return (
    <MessagesPageClient
      role="astrologer"
      initialThreads={listThreadsForActor(user)}
    />
  );
}
