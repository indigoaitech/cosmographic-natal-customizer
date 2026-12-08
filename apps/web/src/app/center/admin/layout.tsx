import { CenterShell } from "@/components/center/CenterShell";
import { requireUser } from "@/lib/center/auth-guard";

export default async function AdminLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  const { user, demo } = await requireUser("astrologer");
  return (
    <CenterShell
      role="astrologer"
      locale={user.locale}
      demo={demo}
      displayName={user.displayName}
    >
      {children}
    </CenterShell>
  );
}
