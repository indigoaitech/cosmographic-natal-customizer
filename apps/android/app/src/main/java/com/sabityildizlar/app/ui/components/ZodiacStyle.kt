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

/**
 * Outer + inner frame accents — element-harmonized (v4.0).
 * Soft sign identity within the classical Fire / Earth / Air / Water family;
 * no harsh tints applied to glyph bitmaps.
 */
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

    /**
     * Transparent PNG drawables synced from Mac Codex `assets/zodiac/{sign}.png`
     * (native Codex sizes; aspect-fit in card slot — no harsh ColorFilter).
     */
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
        ZodiacElement.FIRE -> Color(0xFFE89A4A)
        ZodiacElement.EARTH -> Color(0xFF7CB87A)
        ZodiacElement.AIR -> Color(0xFF7EB8D4)
        ZodiacElement.WATER -> Color(0xFF6FA8C8)
        null -> CosmoGold
    }

    /**
     * Name / rim colors: per-sign identity inside its element family
     * (harmonized with transparent glyph art — no ColorFilter on bitmaps).
     */
    fun frameColors(sign: ZodiacSign?): SignFrameColors = when (sign) {
        // —— FIRE ——
        ZodiacSign.Aries -> SignFrameColors(
            primary = Color(0xFFE8723A),
            secondary = Color(0xFFF0B888),
            deep = Color(0xFF7A2E14)
        )
        ZodiacSign.Leo -> SignFrameColors(
            primary = Color(0xFFE8A84A),
            secondary = Color(0xFFF5D09A),
            deep = Color(0xFF7A4E12)
        )
        ZodiacSign.Sagittarius -> SignFrameColors(
            primary = Color(0xFFC47AE0),
            secondary = Color(0xFFE0B8F0),
            deep = Color(0xFF5A2870)
        )
        // —— EARTH ——
        ZodiacSign.Taurus -> SignFrameColors(
            primary = Color(0xFF4FA86A),
            secondary = Color(0xFFA8D4B0),
            deep = Color(0xFF1E4A2E)
        )
        ZodiacSign.Virgo -> SignFrameColors(
            primary = Color(0xFFC4A86A),
            secondary = Color(0xFFE0D0A8),
            deep = Color(0xFF5A4828)
        )
        ZodiacSign.Capricorn -> SignFrameColors(
            primary = Color(0xFFC4845A),
            secondary = Color(0xFFE0C0A0),
            deep = Color(0xFF5A3820)
        )
        // —— AIR ——
        ZodiacSign.Gemini -> SignFrameColors(
            primary = Color(0xFFE8C86A),
            secondary = Color(0xFFF5E8C0),
            deep = Color(0xFF7A6420)
        )
        ZodiacSign.Libra -> SignFrameColors(
            primary = Color(0xFF7AA8C8),
            secondary = Color(0xFFC0D8E8),
            deep = Color(0xFF2E4A60)
        )
        ZodiacSign.Aquarius -> SignFrameColors(
            primary = Color(0xFF5A9CD4),
            secondary = Color(0xFFA8D0F0),
            deep = Color(0xFF1E4A78)
        )
        // —— WATER ——
        ZodiacSign.Cancer -> SignFrameColors(
            primary = Color(0xFF7AB8D4),
            secondary = Color(0xFFC0E0F0),
            deep = Color(0xFF2A5A70)
        )
        ZodiacSign.Scorpio -> SignFrameColors(
            primary = Color(0xFFC46A7A),
            secondary = Color(0xFFE0A8B0),
            deep = Color(0xFF5A2030)
        )
        ZodiacSign.Pisces -> SignFrameColors(
            primary = Color(0xFF4AA89A),
            secondary = Color(0xFFA0D4CC),
            deep = Color(0xFF1E5A50)
        )
        null -> SignFrameColors(
            primary = CosmoGold,
            secondary = Color(0xFF22D3EE),
            deep = Color(0xFFB8860B)
        )
    }

    /** Star-name color = sign primary (element-harmonized). */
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
