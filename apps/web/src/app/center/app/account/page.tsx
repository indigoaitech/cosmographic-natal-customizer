import { AccountPageClient } from "@/components/center/AccountPageClient";
import { requireUser } from "@/lib/center/auth-guard";

export default async function AccountPage() {
  const { user } = await requireUser("participant");
  return <AccountPageClient email={user.email} displayName={user.displayName} />;
}
