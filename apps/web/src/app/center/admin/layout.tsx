import { CenterShell } from "@/components/center/CenterShell";
import { requireUser } from "@/lib/center/require-user";

export default async function AdminLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  const { brandName } = await requireUser("astrologer");
  return (
    <CenterShell role="astrologer" brandName={brandName}>
      {children}
    </CenterShell>
  );
}
