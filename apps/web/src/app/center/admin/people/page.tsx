import { PeoplePageClient } from "@/components/center/PeoplePageClient";
import { requireUser } from "@/lib/center/auth-guard";
import { listPeopleForAstrologer } from "@/lib/center/store";

export default async function PeoplePage() {
  await requireUser("astrologer");
  return <PeoplePageClient initialPeople={listPeopleForAstrologer()} />;
}
