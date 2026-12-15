package com.sabityildizlar.app.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class ZodiacMathTest {
    @Test
    fun signFromLongitude_wrapsAndMaps() {
        assertEquals(ZodiacSign.Aries, ZodiacMath.signFromLongitude(0.0))
        assertEquals(ZodiacSign.Taurus, ZodiacMath.signFromLongitude(30.0))
        assertEquals(ZodiacSign.Pisces, ZodiacMath.signFromLongitude(359.9))
        assertEquals(ZodiacSign.Gemini, ZodiacMath.signFromLongitude(69.8))
        assertEquals(ZodiacSign.Pisces, ZodiacMath.signFromLongitude(-1.0))
    }

    @Test
    fun degreeInSign_formats() {
        assertEquals(9.8, ZodiacMath.degreeInSign(69.8), 0.001)
        assertEquals("9°48′", ZodiacMath.formatDms(9.8))
    }

    @Test
    fun fromOrder_mod12() {
        assertEquals(ZodiacSign.Aries, ZodiacSign.fromOrder(12))
        assertEquals(ZodiacSign.Pisces, ZodiacSign.fromOrder(-1))
    }
}
