"use client";

import {
  createContext,
  useCallback,
  useContext,
  useMemo,
  useState,
  type ReactNode,
} from "react";

import type { Locale } from "../config";
import { dictionaries, type MessageKey } from "./dictionaries";

type LocaleContextValue = {
  locale: Locale;
  setLocale: (locale: Locale) => void;
  t: (key: MessageKey) => string;
  formatDate: (iso: string | null | undefined) => string;
  formatDateTime: (iso: string | null | undefined) => string;
};

const LocaleContext = createContext<LocaleContextValue | null>(null);

export function LocaleProvider({
  initialLocale,
  children,
  onLocaleChange,
}: {
  initialLocale: Locale;
  children: ReactNode;
  onLocaleChange?: (locale: Locale) => void;
}) {
  const [locale, setLocaleState] = useState<Locale>(initialLocale);

  const setLocale = useCallback(
    (next: Locale) => {
      setLocaleState(next);
      onLocaleChange?.(next);
      try {
        document.documentElement.lang = next === "tr" ? "tr" : "en";
      } catch {
        /* ignore */
      }
    },
    [onLocaleChange],
  );

  const value = useMemo<LocaleContextValue>(() => {
    const dict = dictionaries[locale];
    return {
      locale,
      setLocale,
      t: (key) => dict[key] ?? dictionaries.tr[key] ?? key,
      formatDate: (iso) => {
        if (!iso) return "—";
        try {
          return new Intl.DateTimeFormat(locale === "tr" ? "tr-TR" : "en-GB", {
            dateStyle: "medium",
          }).format(new Date(iso));
        } catch {
          return iso;
        }
      },
      formatDateTime: (iso) => {
        if (!iso) return "—";
        try {
          return new Intl.DateTimeFormat(locale === "tr" ? "tr-TR" : "en-GB", {
            dateStyle: "medium",
            timeStyle: "short",
          }).format(new Date(iso));
        } catch {
          return iso;
        }
      },
    };
  }, [locale, setLocale]);

  return (
    <LocaleContext.Provider value={value}>{children}</LocaleContext.Provider>
  );
}

export function useLocale() {
  const ctx = useContext(LocaleContext);
  if (!ctx) throw new Error("useLocale requires LocaleProvider");
  return ctx;
}
