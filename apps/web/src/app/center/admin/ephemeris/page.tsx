import { EphemerisPageClient } from "@/components/center/EphemerisPageClient";
import { requireUser } from "@/lib/center/auth-guard";
import { listPeopleForAstrologer } from "@/lib/center/store";

export default async function EphemerisPage() {
  await requireUser("astrologer");
  return <EphemerisPageClient people={listPeopleForAstrologer()} />;
}
