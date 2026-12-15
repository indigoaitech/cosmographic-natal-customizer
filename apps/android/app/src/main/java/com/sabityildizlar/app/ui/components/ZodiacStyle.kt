package com.sabityildizlar.app.ui.components

import androidx.annotation.StringRes
import com.sabityildizlar.app.R
import com.sabityildizlar.app.domain.ZodiacSign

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
