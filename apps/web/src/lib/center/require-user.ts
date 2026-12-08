import { redirect } from "next/navigation";
import { CENTER } from "./config";
import { getLocale, getSessionUser } from "./session";
import type { CenterUser, UserRole } from "./types";

export async function requireUser(role?: UserRole): Promise<{
  user: CenterUser;
  locale: "tr" | "en";
  brandName: string;
}> {
  const user = await getSessionUser();
  const locale = (user?.locale || (await getLocale())) as "tr" | "en";
  const brandName = locale === "tr" ? CENTER.shortName.tr : CENTER.shortName.en;
  if (!user) redirect("/center");
  if (role && user.role !== role) {
    redirect(user.role === "astrologer" ? "/center/admin" : "/center/me");
  }
  if (!user.approved) redirect("/center");
  return { user, locale, brandName };
}
