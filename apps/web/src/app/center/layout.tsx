import type { Metadata } from "next";

export const metadata: Metadata = {
  title: {
    default: "Özlem Uysal Özel Astroloji Merkezi",
    template: "%s · Özlem Uysal",
  },
  description:
    "Özlem Uysal için özel dijital astroloji merkezi — davetli danışan ve öğrenciler.",
  robots: { index: false, follow: false },
};

export default function CenterLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return children;
}
