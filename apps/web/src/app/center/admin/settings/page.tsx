import { SettingsPageClient } from "@/components/center/SettingsPageClient";
import { requireUser } from "@/lib/center/auth-guard";
import { getDefaultChartPrefs } from "@/lib/center/store";

export default async function SettingsPage() {
  await requireUser("astrologer");
  return <SettingsPageClient initial={getDefaultChartPrefs(null)} />;
}
