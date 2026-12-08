import { PeoplePageClient } from "@/components/center/PeoplePageClient";
import { requireUser } from "@/lib/center/require-user";
import { readStore } from "@/lib/center/store";

export default async function AdminPeoplePage() {
  await requireUser("astrologer");
  const store = await readStore();
  return (
    <PeoplePageClient
      people={store.people}
      lists={store.lists}
      links={store.links}
    />
  );
}
