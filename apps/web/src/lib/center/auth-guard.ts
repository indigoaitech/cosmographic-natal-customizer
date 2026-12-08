import { redirect } from "next/navigation";

import { readSession } from "./session";
import { getUserById, isDemoStore } from "./store";
import type { CenterUser, Role } from "./types";

export async function requireUser(role?: Role): Promise<{
  user: CenterUser;
  demo: boolean;
}> {
  const session = await readSession();
  if (!session) redirect("/center");
  const user = getUserById(session.userId);
  if (!user) redirect("/center");
  if (role && user.role !== role) {
    redirect(user.role === "astrologer" ? "/center/admin" : "/center/app");
  }
  return { user, demo: isDemoStore() };
}
