package com.sabityildizlar.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pure math checks mirroring the v3.3 orta coverage rule:
 * three tropical placements per sign when longitudes are honest.
 */
class OrtaDeckCoverageTest {

    @Test
    fun thirtySixLongitudesCoverAllSigns() {
        // Representative epoch-2000 tropical longitudes for the v3.3 medium set
        // (values rounded; production JSON uses sefstars-derived figures).
        val longitudes = listOf(
            2.58, 9.16, 14.31, // Aries
            33.97, 37.66, 56.17, // Taurus
            69.79, 76.83, 81.86, // Gemini
            104.08, 110.24, 113.22, // Cancer
            135.20, 147.28, 149.83, // Leo
            161.32, 171.62, 177.16, // Virgo
            189.94, 203.84, 204.23, // Libra
            222.30, 225.08, 229.37, // Scorpio
            242.57, 249.76, 256.15, // Sagittarius
            275.08, 282.39, 285.32, // Capricorn
            301.78, 321.79, 323.54, // Aquarius
            331.88, 333.86, 335.33 // Pisces
        )
        assertEquals(36, longitudes.size)
        val bySign = longitudes.groupingBy { ZodiacMath.signFromLongitude(it) }.eachCount()
        ZodiacSign.entries.forEach { sign ->
            assertEquals("expected 3 cards in $sign", 3, bySign[sign])
        }
    }

    @Test
    fun firstAriesIsLowestAriesLongitude() {
        val deck = listOf(14.31, 2.58, 9.16, 33.97).sorted()
        val firstAries = deck.first { ZodiacMath.signFromLongitude(it) == ZodiacSign.Aries }
        assertEquals(2.58, firstAries, 0.001)
        assertTrue(firstAries < 30.0)
    }
}
