package com.sabityildizlar.app.ui.components

import androidx.annotation.DrawableRes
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

/** Outer + inner frame accents — lively per-sign tones matched to v3.9 glyph art. */
data class SignFrameColors(
    val primary: Color,
    val secondary: Color,
    val deep: Color
)

object ZodiacStyle {
    /** Fallback Unicode (details / accessibility); card face uses [drawableRes]. */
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

    @DrawableRes
    fun drawableRes(sign: ZodiacSign?): Int? = when (sign) {
        ZodiacSign.Aries -> R.drawable.zodiac_aries
        ZodiacSign.Taurus -> R.drawable.zodiac_taurus
        ZodiacSign.Gemini -> R.drawable.zodiac_gemini
        ZodiacSign.Cancer -> R.drawable.zodiac_cancer
        ZodiacSign.Leo -> R.drawable.zodiac_leo
        ZodiacSign.Virgo -> R.drawable.zodiac_virgo
        ZodiacSign.Libra -> R.drawable.zodiac_libra
        ZodiacSign.Scorpio -> R.drawable.zodiac_scorpio
        ZodiacSign.Sagittarius -> R.drawable.zodiac_sagittarius
        ZodiacSign.Capricorn -> R.drawable.zodiac_capricorn
        ZodiacSign.Aquarius -> R.drawable.zodiac_aquarius
        ZodiacSign.Pisces -> R.drawable.zodiac_pisces
        null -> null
    }

    fun element(sign: ZodiacSign?): ZodiacElement? = when (sign) {
        ZodiacSign.Aries, ZodiacSign.Leo, ZodiacSign.Sagittarius -> ZodiacElement.FIRE
        ZodiacSign.Taurus, ZodiacSign.Virgo, ZodiacSign.Capricorn -> ZodiacElement.EARTH
        ZodiacSign.Gemini, ZodiacSign.Libra, ZodiacSign.Aquarius -> ZodiacElement.AIR
        ZodiacSign.Cancer, ZodiacSign.Scorpio, ZodiacSign.Pisces -> ZodiacElement.WATER
        null -> null
    }

    /** Shared element accent for secondary chrome (nature sigil, etc.). */
    fun elementAccent(sign: ZodiacSign?): Color = when (element(sign)) {
        ZodiacElement.FIRE -> Color(0xFFF97316)
        ZodiacElement.EARTH -> Color(0xFF34D399)
        ZodiacElement.AIR -> Color(0xFF38BDF8)
        ZodiacElement.WATER -> Color(0xFF60A5FA)
        null -> CosmoGold
    }

    /**
     * Lively name / rim colors tuned to the uploaded glyph art tones
     * (fiery Aries, green Taurus, gold Gemini, etc.).
     */
    fun frameColors(sign: ZodiacSign?): SignFrameColors = when (sign) {
        ZodiacSign.Aries -> SignFrameColors(
            primary = Color(0xFFFF5A1F),
            secondary = Color(0xFFFFB347),
            deep = Color(0xFF9A1F0A)
        )
        ZodiacSign.Taurus -> SignFrameColors(
            primary = Color(0xFF2F9E44),
            secondary = Color(0xFF8BC34A),
            deep = Color(0xFF1B4D2E)
        )
        ZodiacSign.Gemini -> SignFrameColors(
            primary = Color(0xFFFFD54F),
            secondary = Color(0xFFFFF3B0),
            deep = Color(0xFF8A6A12)
        )
        ZodiacSign.Cancer -> SignFrameColors(
            primary = Color(0xFF6EC6E8),
            secondary = Color(0xFFB8E7F5),
            deep = Color(0xFF1E5A73)
        )
        ZodiacSign.Leo -> SignFrameColors(
            primary = Color(0xFFFFB020),
            secondary = Color(0xFFFF8C42),
            deep = Color(0xFF8B4E00)
        )
        ZodiacSign.Virgo -> SignFrameColors(
            primary = Color(0xFFD4A017),
            secondary = Color(0xFFC4A574),
            deep = Color(0xFF5C3D1E)
        )
        ZodiacSign.Libra -> SignFrameColors(
            primary = Color(0xFF6B9AC4),
            secondary = Color(0xFFC0D4E8),
            deep = Color(0xFF2A4A66)
        )
        ZodiacSign.Scorpio -> SignFrameColors(
            primary = Color(0xFFC62828),
            secondary = Color(0xFFE57373),
            deep = Color(0xFF5C0A0A)
        )
        ZodiacSign.Sagittarius -> SignFrameColors(
            primary = Color(0xFF9C4DFF),
            secondary = Color(0xFFCE93D8),
            deep = Color(0xFF4A148C)
        )
        ZodiacSign.Capricorn -> SignFrameColors(
            primary = Color(0xFFC45C26),
            secondary = Color(0xFFE0A070),
            deep = Color(0xFF5C2A14)
        )
        ZodiacSign.Aquarius -> SignFrameColors(
            primary = Color(0xFF2196F3),
            secondary = Color(0xFF81D4FA),
            deep = Color(0xFF0D47A1)
        )
        ZodiacSign.Pisces -> SignFrameColors(
            primary = Color(0xFF26A69A),
            secondary = Color(0xFF80CBC4),
            deep = Color(0xFF004D40)
        )
        null -> SignFrameColors(
            primary = CosmoGold,
            secondary = Color(0xFF22D3EE),
            deep = Color(0xFFB8860B)
        )
    }

    /** Star-name color = that sign’s lively primary. */
    fun nameColor(sign: ZodiacSign?): Color = frameColors(sign).primary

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
