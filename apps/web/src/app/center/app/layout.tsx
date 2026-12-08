import { CenterShell } from "@/components/center/CenterShell";
import { requireUser } from "@/lib/center/auth-guard";

export default async function ParticipantLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  const { user, demo } = await requireUser("participant");
  return (
    <CenterShell
      role="participant"
      locale={user.locale}
      demo={demo}
      displayName={user.displayName}
    >
      {children}
    </CenterShell>
  );
}
