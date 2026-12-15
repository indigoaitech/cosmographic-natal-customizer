package com.sabityildizlar.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

class CardFilterTest {
    @Test
    fun fromPref_defaultsToAll() {
        assertEquals(CardFilter.ALL, CardFilter.fromPref(null))
        assertEquals(CardFilter.ALL, CardFilter.fromPref("nope"))
        assertEquals(CardFilter.FAVORITES, CardFilter.fromPref("favorites"))
        assertEquals(CardFilter.LEARNED, CardFilter.fromPref("learned"))
    }

    @Test
    fun browseMode_defaults() {
        assertEquals(CardBrowseMode.BROWSE, CardBrowseMode.fromPref(null))
        assertEquals(CardBrowseMode.RANDOM, CardBrowseMode.fromPref("random"))
    }
}
