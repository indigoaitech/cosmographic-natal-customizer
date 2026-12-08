import type { ChartPayload } from "@/lib/chart/types";
import type { ChartCapability, ChartKind, ChartSystem } from "../types";

export interface NatalChartInput {
  dateOfBirth: string;
  timeOfBirth: string;
  city: string;
  country: string;
  houseSystem?: string;
  /** When sidereal is requested but unsupported, provider must not fabricate. */
  zodiac?: "tropical" | "sidereal";
  ayanamsha?: string;
}

export interface FixedStarPosition {
  id: string;
  name: string;
  lon: number;
  lat: number;
  sign: string;
  signDegree: number;
  magnitude?: number;
}

export interface TransitScanInput {
  natalPersonId: string;
  fromIso: string;
  toIso: string;
}

export interface TransitHit {
  id: string;
  at: string;
  transitBody: string;
  natalPoint: string;
  aspect: string;
  orb: number;
  reason: string;
  demo: boolean;
}

export interface EphemerisProviderInfo {
  productName: string;
  packageName: string;
  licenseNote: string;
  connected: boolean;
  supports: {
    natalTropical: ChartCapability;
    natalSidereal: ChartCapability;
    transits: ChartCapability;
    synastry: ChartCapability;
    composite: ChartCapability;
    progression: ChartCapability;
    solarReturn: ChartCapability;
    fixedStars: ChartCapability;
    asteroids: ChartCapability;
  };
}

export interface EphemerisProvider {
  info(): Promise<EphemerisProviderInfo>;
  natal(input: NatalChartInput): Promise<
    | { ok: true; chart: ChartPayload; demo: boolean }
    | { ok: false; reason: string; capability: ChartCapability }
  >;
  fixedStars(input: {
    dateOfBirth: string;
    timeOfBirth: string;
    city: string;
    country: string;
    stars?: string[];
  }): Promise<
    | { ok: true; stars: FixedStarPosition[]; demo: boolean }
    | { ok: false; reason: string }
  >;
  scanTransits(input: TransitScanInput): Promise<TransitHit[]>;
  capabilityFor(kind: ChartKind, system: ChartSystem): ChartCapability;
}
