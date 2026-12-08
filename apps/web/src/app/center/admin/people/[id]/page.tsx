import { PersonDetailClient } from "@/components/center/PersonDetailClient";
import { CHART_MODELS } from "@/lib/center/chart-models";
import { requireUser } from "@/lib/center/auth-guard";
import {
  getPersonForActor,
  listLinks,
  listPeopleForAstrologer,
} from "@/lib/center/store";
import { notFound } from "next/navigation";

type Props = { params: Promise<{ id: string }> };

export default async function PersonDetailPage({ params }: Props) {
  const { id } = await params;
  const { user } = await requireUser("astrologer");
  const person = getPersonForActor(id, user);
  if (!person) notFound();
  const links = listLinks(id);
  const allPeople = listPeopleForAstrologer().filter((p) => p.id !== id);

  return (
    <PersonDetailClient
      person={person}
      links={links}
      otherPeople={allPeople}
      chartModels={CHART_MODELS}
    />
  );
}
