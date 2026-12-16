package com.sabityildizlar.app.ui

import com.sabityildizlar.app.domain.ZodiacSign
import com.sabityildizlar.app.ui.components.ZodiacStyle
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
        assertNotEquals(1, primaries.distinct().size)
        // Every sign should differ from at least its element-neighbors enough that
        // the full set is not a single shared gold.
        require(primaries.distinct().size == ZodiacSign.entries.size) {
            "Expected 12 unique primary frame colors, got ${primaries.distinct().size}"
        }
    }
}
