/**
 * Server-side access rules. UI hiding is never enough — call these for every record.
 */
import type {
  CenterStore,
  CenterUser,
  Group,
  Message,
  MessageThread,
  PersonProfile,
  WallPost,
} from "./types";

export function isAstrologer(user: CenterUser | null | undefined): boolean {
  return Boolean(user && user.role === "astrologer" && user.approved);
}

export function isApprovedParticipant(
  user: CenterUser | null | undefined,
): boolean {
  return Boolean(user && user.role === "participant" && user.approved);
}

export function canManageCenter(user: CenterUser | null | undefined): boolean {
  return isAstrologer(user);
}

export function canViewPerson(
  user: CenterUser,
  person: PersonProfile,
  store: CenterStore,
): boolean {
  if (isAstrologer(user)) return true;
  if (!isApprovedParticipant(user)) return false;
  if (user.personId && user.personId === person.id) return true;
  return store.sharedAccess.some(
    (s) => s.viewerUserId === user.id && s.personId === person.id,
  );
}

export function canEditPerson(user: CenterUser, person: PersonProfile): boolean {
  if (isAstrologer(user)) return true;
  return Boolean(
    isApprovedParticipant(user) &&
      user.personId === person.id,
  );
}

export function canViewGroup(user: CenterUser, group: Group): boolean {
  if (isAstrologer(user)) return true;
  if (!isApprovedParticipant(user) || !user.personId) return false;
  return group.memberPersonIds.includes(user.personId);
}

export function canViewThread(
  user: CenterUser,
  thread: MessageThread,
  store: CenterStore,
): boolean {
  if (isAstrologer(user)) return true;
  if (thread.kind === "direct") {
    return thread.participantUserIds.includes(user.id);
  }
  if (thread.groupId) {
    const group = store.groups.find((g) => g.id === thread.groupId);
    return group ? canViewGroup(user, group) : false;
  }
  return false;
}

export function canViewMessage(
  user: CenterUser,
  message: Message,
  store: CenterStore,
): boolean {
  const thread = store.threads.find((t) => t.id === message.threadId);
  if (!thread) return false;
  return canViewThread(user, thread, store);
}

export function canViewPost(
  user: CenterUser,
  post: WallPost,
  store: CenterStore,
): boolean {
  const group = store.groups.find((g) => g.id === post.groupId);
  if (!group || !group.wallEnabled) return isAstrologer(user);
  return canViewGroup(user, group);
}

export function filterPeopleForUser(
  user: CenterUser,
  store: CenterStore,
): PersonProfile[] {
  return store.people.filter((p) => canViewPerson(user, p, store));
}

export function filterGroupsForUser(user: CenterUser, store: CenterStore): Group[] {
  return store.groups.filter((g) => canViewGroup(user, g));
}

export function filterThreadsForUser(
  user: CenterUser,
  store: CenterStore,
): MessageThread[] {
  return store.threads.filter((t) => canViewThread(user, t, store));
}
