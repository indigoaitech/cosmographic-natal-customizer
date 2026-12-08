import { CenterShell } from "@/components/center/CenterShell";
import { requireUser } from "@/lib/center/require-user";

export default async function ParticipantLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  const { brandName } = await requireUser("participant");
  return (
    <CenterShell role="participant" brandName={brandName}>
      {children}
    </CenterShell>
  );
}
