package com.sabityildizlar.app.ui.components

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.sabityildizlar.app.R
import com.sabityildizlar.app.domain.ZodiacSign
import com.sabityildizlar.app.ui.theme.CosmoGold

enum class ZodiacElement {
    FIRE, EARTH, AIR, WATER;

    @get:StringRes
    val labelRes: Int
        get() = when (this) {
            FIRE -> R.string.element_fire
            EARTH -> R.string.element_earth
            AIR -> R.string.element_air
            WATER -> R.string.element_water
        }
}

/** Outer + inner frame accents — distinct per sign, element-harmonized. */
data class SignFrameColors(
    val primary: Color,
    val secondary: Color,
    val deep: Color
)

object ZodiacStyle {
    fun glyph(sign: ZodiacSign?): String = when (sign) {
        ZodiacSign.Aries -> "♈"
        ZodiacSign.Taurus -> "♉"
        ZodiacSign.Gemini -> "♊"
        ZodiacSign.Cancer -> "♋"
        ZodiacSign.Leo -> "♌"
        ZodiacSign.Virgo -> "♍"
        ZodiacSign.Libra -> "♎"
        ZodiacSign.Scorpio -> "♏"
        ZodiacSign.Sagittarius -> "♐"
        ZodiacSign.Capricorn -> "♑"
        ZodiacSign.Aquarius -> "♒"
        ZodiacSign.Pisces -> "♓"
        null -> "✧"
    }

    fun element(sign: ZodiacSign?): ZodiacElement? = when (sign) {
        ZodiacSign.Aries, ZodiacSign.Leo, ZodiacSign.Sagittarius -> ZodiacElement.FIRE
        ZodiacSign.Taurus, ZodiacSign.Virgo, ZodiacSign.Capricorn -> ZodiacElement.EARTH
        ZodiacSign.Gemini, ZodiacSign.Libra, ZodiacSign.Aquarius -> ZodiacElement.AIR
        ZodiacSign.Cancer, ZodiacSign.Scorpio, ZodiacSign.Pisces -> ZodiacElement.WATER
        null -> null
    }

    /**
     * Zodiac-symbol accent by classical element (shared within the triad):
     * Fire · Earth · Air · Water — used for the glyph “frame”, not the card rim.
     */
    fun elementAccent(sign: ZodiacSign?): Color = when (element(sign)) {
        ZodiacElement.FIRE -> Color(0xFFF97316)   // ember orange
        ZodiacElement.EARTH -> Color(0xFF34D399)  // living green
        ZodiacElement.AIR -> Color(0xFF38BDF8)    // sky cyan
        ZodiacElement.WATER -> Color(0xFF818CF8)  // deep water indigo-lilac
        null -> CosmoGold
    }

    /**
     * Entire card outer-frame identity — unique per sign so vertical sign
     * changes recolor the rim (Aries coral ≠ Sagittarius orange ≠ Capricorn slate).
     */
    fun frameColors(sign: ZodiacSign?): SignFrameColors = when (sign) {
        ZodiacSign.Aries -> SignFrameColors(
            primary = Color(0xFFFB7185), // coral fire
            secondary = Color(0xFFFDBA74),
            deep = Color(0xFF9F1239)
        )
        ZodiacSign.Taurus -> SignFrameColors(
            primary = Color(0xFF34D399), // emerald earth
            secondary = Color(0xFFFBBF24),
            deep = Color(0xFF065F46)
        )
        ZodiacSign.Gemini -> SignFrameColors(
            primary = Color(0xFF38BDF8), // sky air
            secondary = Color(0xFFC4B5FD),
            deep = Color(0xFF0369A1)
        )
        ZodiacSign.Cancer -> SignFrameColors(
            primary = Color(0xFF7DD3FC), // ice water
            secondary = Color(0xFFE0E7FF),
            deep = Color(0xFF1E3A5F)
        )
        ZodiacSign.Leo -> SignFrameColors(
            primary = Color(0xFFFBBF24), // solar amber
            secondary = Color(0xFFF97316),
            deep = Color(0xFF92400E)
        )
        ZodiacSign.Virgo -> SignFrameColors(
            primary = Color(0xFF6EE7B7), // soft mint earth
            secondary = Color(0xFFA7F3D0),
            deep = Color(0xFF14532D)
        )
        ZodiacSign.Libra -> SignFrameColors(
            primary = Color(0xFFC4B5FD), // lilac air
            secondary = Color(0xFFFBBF24),
            deep = Color(0xFF5B21B6)
        )
        ZodiacSign.Scorpio -> SignFrameColors(
            primary = Color(0xFFE879F9), // magenta water
            secondary = Color(0xFFFB7185),
            deep = Color(0xFF701A75)
        )
        ZodiacSign.Sagittarius -> SignFrameColors(
            primary = Color(0xFFFB923C), // arrow orange fire
            secondary = Color(0xFF38BDF8),
            deep = Color(0xFF9A3412)
        )
        ZodiacSign.Capricorn -> SignFrameColors(
            primary = Color(0xFF94A3B8), // slate-mint earth
            secondary = Color(0xFF5EEAD4),
            deep = Color(0xFF334155)
        )
        ZodiacSign.Aquarius -> SignFrameColors(
            primary = Color(0xFF22D3EE), // neon cyan air
            secondary = Color(0xFFA78BFA),
            deep = Color(0xFF0E7490)
        )
        ZodiacSign.Pisces -> SignFrameColors(
            primary = Color(0xFFA78BFA), // sea lilac water
            secondary = Color(0xFF6EE7B7),
            deep = Color(0xFF4C1D95)
        )
        null -> SignFrameColors(
            primary = CosmoGold,
            secondary = Color(0xFF22D3EE),
            deep = Color(0xFFB8860B)
        )
    }

    /** Classical planet/nature symbols when a free-text nature mentions them; otherwise a star mark. */
    fun natureSigil(natureText: String?, symbol: String?): String {
        symbol?.trim()?.takeIf { it.isNotEmpty() }?.let { return it }
        val t = natureText?.lowercase().orEmpty()
        return when {
            "mars" in t || "mars " in t || "mars/" in t -> "♂"
            "venus" in t -> "♀"
            "mercury" in t || "merkür" in t || "merkur" in t -> "☿"
            "jupiter" in t || "jüpiter" in t -> "♃"
            "saturn" in t || "satürn" in t -> "♄"
            "sun" in t || "güneş" in t || "gunes" in t -> "☉"
            "moon" in t || "ay " in t || t.startsWith("ay") -> "☽"
            else -> "✦"
        }
    }
}
