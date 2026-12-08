import type { ChartModelInfo } from "./types";

/**
 * Capability matrix vs Swiss Ephemeris (pyswisseph) in this repo.
 * Unsupported methods are marked unavailable — never fabricate results.
 */
export const CHART_MODELS: ChartModelInfo[] = [
  {
    id: "western_natal",
    status: "available",
    notesKey: "westernNatal",
  },
  {
    id: "vedic_natal",
    status: "partial",
    notesKey: "vedicNatal",
  },
  {
    id: "combined_western_vedic",
    status: "partial",
    notesKey: "combinedMode",
  },
  {
    id: "transits",
    status: "available",
    notesKey: "transits",
  },
  {
    id: "synastry",
    status: "partial",
    notesKey: "synastry",
  },
  {
    id: "composite",
    status: "unavailable",
    notesKey: "composite",
  },
  {
    id: "progressions",
    status: "unavailable",
    notesKey: "progressions",
  },
  {
    id: "solar_return",
    status: "unavailable",
    notesKey: "solarReturn",
  },
];

export const DEFAULT_VISIBLE_BODIES = [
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
];

export const HOUSE_SYSTEMS = [
  { id: "P", label: "Placidus" },
  { id: "K", label: "Koch" },
  { id: "R", label: "Regiomontanus" },
  { id: "W", label: "Whole Sign" },
  { id: "C", label: "Campanus" },
  { id: "E", label: "Equal" },
  { id: "B", label: "Alcabitius" },
] as const;

/** Curated fixed-star set commonly used in consulting; computed via SE fixstar. */
export const DEFAULT_FIXED_STARS = [
  "Aldebaran",
  "Regulus",
  "Antares",
  "Fomalhaut",
  "Sirius",
  "Spica",
  "Algol",
  "Alcyone",
  "Vega",
  "Rigel",
];
