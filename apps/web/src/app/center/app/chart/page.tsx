import { ParticipantChartClient } from "@/components/center/ParticipantChartClient";
import { requireUser } from "@/lib/center/auth-guard";
import { getPersonForActor } from "@/lib/center/store";
import { notFound } from "next/navigation";

export default async function ParticipantChartPage() {
  const { user } = await requireUser("participant");
  if (!user.personId) notFound();
  const person = getPersonForActor(user.personId, user);
  if (!person) notFound();
  return <ParticipantChartClient person={person} />;
}
