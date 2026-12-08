import { notFound } from "next/navigation";
import { PersonDetailClient } from "@/components/center/PersonDetailClient";
import { requireUser } from "@/lib/center/require-user";
import { readStore } from "@/lib/center/store";

export default async function PersonDetailPage({
  params,
}: {
  params: Promise<{ id: string }>;
}) {
  await requireUser("astrologer");
  const { id } = await params;
  const store = await readStore();
  const person = store.people.find((p) => p.id === id);
  if (!person) notFound();
  const links = store.links.filter(
    (l) => l.fromPersonId === id || l.toPersonId === id,
  );
  return (
    <PersonDetailClient
      person={person}
      people={store.people}
      lists={store.lists}
      links={links}
    />
  );
}
