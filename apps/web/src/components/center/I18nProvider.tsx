"use client";

import {
  createContext,
  useCallback,
  useContext,
  useMemo,
  useState,
  type ReactNode,
} from "react";
import type { CenterLocale } from "@/lib/center/config";
import {
  formatDate,
  formatDateTime,
  t,
  type MessageKey,
} from "@/lib/center/i18n/messages";

type I18nValue = {
  locale: CenterLocale;
  setLocale: (locale: CenterLocale) => Promise<void>;
  t: (key: MessageKey) => string;
  formatDate: (iso: string) => string;
  formatDateTime: (iso: string) => string;
};

const I18nContext = createContext<I18nValue | null>(null);

export function I18nProvider({
  initialLocale,
  children,
}: {
  initialLocale: CenterLocale;
  children: ReactNode;
}) {
  const [locale, setLocaleState] = useState<CenterLocale>(initialLocale);

  const setLocale = useCallback(async (next: CenterLocale) => {
    setLocaleState(next);
    await fetch("/api/center/session", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ action: "set_locale", locale: next }),
    });
  }, []);

  const value = useMemo<I18nValue>(
    () => ({
      locale,
      setLocale,
      t: (key) => t(locale, key),
      formatDate: (iso) => formatDate(locale, iso),
      formatDateTime: (iso) => formatDateTime(locale, iso),
    }),
    [locale, setLocale],
  );

  return <I18nContext.Provider value={value}>{children}</I18nContext.Provider>;
}

export function useI18n() {
  const ctx = useContext(I18nContext);
  if (!ctx) throw new Error("useI18n requires I18nProvider");
  return ctx;
}
