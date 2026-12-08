/**
 * Fictional seed only — no real personal data.
 */
import { CENTER } from "./config";
import type { CenterStore } from "./types";

const NOW = "2026-03-08T10:00:00.000Z";

export function createSeedStore(): CenterStore {
  const astrologerId = "user_astrologer_demo";
  const participantId = "user_participant_demo";
  const personA = "person_demo_client_a";
  const personB = "person_demo_student_b";
  const personSpouse = "person_demo_spouse_a";
  const listClients = "list_clients";
  const listStudents = "list_students";
  const listFamily = "list_family";
  const groupClass = "group_class_intro";
  const groupFamily = "group_family_circle";
  const threadDirect = "thread_direct_a";
  const threadGroup = "thread_group_class";

  return {
    version: 1,
    users: [
      {
        id: astrologerId,
        email: CENTER.astrologerEmail,
        displayName: CENTER.astrologerDisplayName,
        role: "astrologer",
        locale: "tr",
        approved: true,
        createdAt: NOW,
      },
      {
        id: participantId,
        email: "participant.demo@example.invalid",
        displayName: "Demo Katılımcı",
        role: "participant",
        personId: personA,
        locale: "tr",
        approved: true,
        createdAt: NOW,
      },
    ],
    people: [
      {
        id: personA,
        displayName: "Ayşe Demir (Demo)",
        birthDate: "1990-04-12",
        birthTime: "14:30",
        birthPlace: "İstanbul, Türkiye",
        timezone: "Europe/Istanbul",
        birthTimeConfidence: "approximate",
        birthTimeSource: "Aile notu (kurgusal)",
        notes: "Kurgusal danışan kaydı.",
        eyeColor: "kahverengi",
        hairColor: "siyah",
        roles: ["client"],
        listIds: [listClients],
        groupIds: [groupClass],
        linkedUserId: participantId,
        createdAt: NOW,
        updatedAt: NOW,
      },
      {
        id: personB,
        displayName: "Can Yılmaz (Demo)",
        birthDate: "1988-09-03",
        birthTime: "09:15",
        birthPlace: "Ankara, Türkiye",
        timezone: "Europe/Istanbul",
        birthTimeConfidence: "exact",
        birthTimeSource: "Hastane belgesi (kurgusal)",
        roles: ["student"],
        listIds: [listStudents],
        groupIds: [groupClass],
        createdAt: NOW,
        updatedAt: NOW,
      },
      {
        id: personSpouse,
        displayName: "Eş Kaydı (Demo)",
        birthDate: "1989-11-21",
        birthTime: "18:00",
        birthPlace: "İzmir, Türkiye",
        timezone: "Europe/Istanbul",
        birthTimeConfidence: "unknown",
        roles: ["family", "close_contact"],
        listIds: [listFamily],
        groupIds: [groupFamily],
        createdAt: NOW,
        updatedAt: NOW,
      },
    ],
    links: [
      {
        id: "link_demo_spouse",
        fromPersonId: personA,
        toPersonId: personSpouse,
        relationship: "spouse",
        note: "Bağlantı erişim vermez — yalnızca ilişki kaydı.",
      },
    ],
    lists: [
      {
        id: listClients,
        name: "Danışanlar",
        kind: "clients",
      },
      {
        id: listStudents,
        name: "Öğrenciler",
        kind: "students",
      },
      {
        id: listFamily,
        name: "Aile / yakın",
        kind: "family",
      },
      {
        id: "list_favorites",
        name: "Favoriler",
        kind: "favorites",
      },
    ],
    groups: [
      {
        id: groupClass,
        name: "Giriş Sınıfı (Demo)",
        kind: "students",
        description: "Kurgusal sınıf grubu",
        wallEnabled: true,
        memberPersonIds: [personA, personB],
      },
      {
        id: groupFamily,
        name: "Aile Çemberi (Demo)",
        kind: "family",
        wallEnabled: false,
        memberPersonIds: [personA, personSpouse],
      },
    ],
    invitations: [
      {
        id: "invite_demo_active",
        code: "DEMOJOIN1",
        createdAt: NOW,
        singleUse: false,
        requiresApproval: false,
        status: "active",
        sharingDisclosure: {
          shareBirthDataWithAstrologer: true,
          shareWithGroups: true,
        },
        note: "Demo davet kodu",
      },
    ],
    threads: [
      {
        id: threadDirect,
        kind: "direct",
        participantUserIds: [astrologerId, participantId],
        title: "Özel: Demo Katılımcı",
        updatedAt: NOW,
      },
      {
        id: threadGroup,
        kind: "group",
        participantUserIds: [astrologerId, participantId],
        groupId: groupClass,
        title: "Giriş Sınıfı",
        updatedAt: NOW,
      },
    ],
    messages: [
      {
        id: "msg_1",
        threadId: threadDirect,
        senderUserId: astrologerId,
        body: "Merhaba — bu kurgusal bir özel mesajdır. Yorumlar kesinlik iddiası taşımaz.",
        createdAt: NOW,
        kind: "interpretation",
      },
      {
        id: "msg_2",
        threadId: threadGroup,
        senderUserId: astrologerId,
        body: "Sınıf duyurusu (demo): bu hafta natal yerleşimlere bakacağız.",
        createdAt: NOW,
        kind: "announcement",
      },
    ],
    posts: [
      {
        id: "post_1",
        groupId: groupClass,
        authorUserId: astrologerId,
        title: "Gökyüzü notu (demo)",
        body: "Seçili tarih için transit özeti burada yer alır. Demo içerik.",
        kind: "sky",
        createdAt: NOW,
      },
    ],
    chartPreferences: [
      {
        id: "pref_default",
        scope: "default",
        system: "western",
        houseSystem: "P",
        zodiac: "tropical",
        bodies: [
          "sun",
          "moon",
          "mercury",
          "venus",
          "mars",
          "jupiter",
          "saturn",
          "uranus",
          "neptune",
          "pluto",
          "true_node",
          "chiron",
        ],
        showAspects: true,
        showFixedStars: true,
      },
    ],
    sharedAccess: [
      {
        id: "share_own_chart",
        personId: personA,
        viewerUserId: participantId,
        chartKinds: ["natal"],
        note: "Katılımcı kendi natal haritasını görür.",
      },
    ],
    sessions: [],
  };
}
