import type { Metadata } from "next";
import { Cormorant_Garamond, Source_Sans_3 } from "next/font/google";
import { CENTER } from "@/lib/center/config";
import { getLocale } from "@/lib/center/session";
import { I18nProvider } from "@/components/center/I18nProvider";
import "@/components/center/center.css";

const display = Cormorant_Garamond({
  variable: "--font-ouc-display",
  subsets: ["latin", "latin-ext"],
  weight: ["500", "600", "700"],
});

const sans = Source_Sans_3({
  variable: "--font-ouc-sans",
  subsets: ["latin", "latin-ext"],
  weight: ["400", "500", "600", "700"],
});

export const metadata: Metadata = {
  title: {
    default: CENTER.name.tr,
    template: `%s · ${CENTER.shortName.tr}`,
  },
  description: CENTER.name.tr,
  robots: { index: false, follow: false },
};

export default async function CenterLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  const locale = await getLocale();
  return (
    <div className={`${display.variable} ${sans.variable}`}>
      <I18nProvider initialLocale={locale}>{children}</I18nProvider>
    </div>
  );
}
