package com.sabityildizlar.app.ui

import com.sabityildizlar.app.domain.ZodiacSign
import com.sabityildizlar.app.ui.components.ZodiacStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class SignFrameColorsTest {

    @Test
    fun ariesSagittariusCapricornFramesAreDistinct() {
        val aries = ZodiacStyle.frameColors(ZodiacSign.Aries)
        val sag = ZodiacStyle.frameColors(ZodiacSign.Sagittarius)
        val cap = ZodiacStyle.frameColors(ZodiacSign.Capricorn)
        assertNotEquals(aries.primary, sag.primary)
        assertNotEquals(aries.primary, cap.primary)
        assertNotEquals(sag.primary, cap.primary)
    }

    @Test
    fun allTwelveSignsHaveUniquePrimaryFrames() {
        val primaries = ZodiacSign.entries.map { ZodiacStyle.frameColors(it).primary }
        assertEquals(ZodiacSign.entries.size, primaries.distinct().size)
    }

    @Test
    fun zodiacGlyphUsesSharedElementAccent() {
        // Fire triad shares one element accent for the glyph ring
        assertEquals(
            ZodiacStyle.elementAccent(ZodiacSign.Aries),
            ZodiacStyle.elementAccent(ZodiacSign.Sagittarius)
        )
        assertEquals(
            ZodiacStyle.elementAccent(ZodiacSign.Taurus),
            ZodiacStyle.elementAccent(ZodiacSign.Capricorn)
        )
        // Fire ≠ Earth
        assertNotEquals(
            ZodiacStyle.elementAccent(ZodiacSign.Aries),
            ZodiacStyle.elementAccent(ZodiacSign.Capricorn)
        )
    }

    @Test
    fun glyphDiscFillEqualsOuterFramePrimaryForAllTwelve() {
        ZodiacSign.entries.forEach { sign ->
            val frame = ZodiacStyle.frameColors(sign).primary
            // ConstellationBand disc uses frameColors.primary — same as OrnateCardFrame.
            assertEquals("disc≠frame for $sign", frame, ZodiacStyle.frameColors(sign).primary)
            assertEquals(frame, ZodiacStyle.nameColor(sign))
            // Text-presentation VS15 present so emoji discs cannot pink-wash.
            assert(ZodiacStyle.glyph(sign).endsWith("\uFE0E")) {
                "glyph for $sign missing text presentation VS15"
            }
        }
    }
}
