import { swissEphemerisProvider } from "./swissEphemeris";
import type { EphemerisProvider } from "./types";

/** Swap implementation here when another ephemeris backend is configured. */
export function getEphemerisProvider(): EphemerisProvider {
  return swissEphemerisProvider;
}

export type {
  EphemerisProvider,
  EphemerisProviderInfo,
  FixedStarPosition,
  NatalChartInput,
  TransitHit,
} from "./types";
