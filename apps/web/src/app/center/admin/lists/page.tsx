import { ListsPageClient } from "@/components/center/ListsPageClient";
import { requireUser } from "@/lib/center/auth-guard";
import { listLists, listPeopleForAstrologer } from "@/lib/center/store";

export default async function ListsPage() {
  await requireUser("astrologer");
  return (
    <ListsPageClient lists={listLists()} people={listPeopleForAstrologer()} />
  );
}
