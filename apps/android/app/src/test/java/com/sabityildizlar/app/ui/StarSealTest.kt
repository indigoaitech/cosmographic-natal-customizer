package com.sabityildizlar.app.ui

import com.sabityildizlar.app.ui.components.StarSeal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StarSealTest {

    @Test
    fun sealIsDeterministicPerStarId() {
        val a = StarSeal.specFor("diphda", null, "beCet")
        val b = StarSeal.specFor("diphda", null, "beCet")
        assertEquals(a, b)
        assertEquals("beCet", a.mark)
    }

    @Test
    fun differentStarsGetDifferentGeometry() {
        val a = StarSeal.specFor("diphda", null, "beCet")
        val b = StarSeal.specFor("algenib", null, "gaPeg")
        assertNotEquals(a.points to a.twist, b.points to b.twist)
    }

    @Test
    fun symbolWinsOverBayer() {
        val spec = StarSeal.specFor("regulus", "☉", "Alpha Leonis")
        assertEquals("☉", spec.mark)
    }

    @Test
    fun bayerShortensGreekNames() {
        val mark = StarSeal.markFor(null, "Alpha Tauri", "aldebaran")
        assertTrue(mark.startsWith("α"))
        assertTrue(mark.contains("Tau"))
    }
}
