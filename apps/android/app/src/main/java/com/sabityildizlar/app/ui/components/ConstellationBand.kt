package com.sabityildizlar.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sabityildizlar.app.domain.ZodiacSign
import kotlin.random.Random

/**
 * Cosmographic-original bottom band: frameless white constellation
 * (dots + thin lines) over a soft dark nebula wash, with a simple
 * line glyph + sign name as the footer. Inspired by classic stick
 * figures — not a copy of any copyrighted plate.
 */
@Composable
fun ConstellationBand(
    sign: ZodiacSign?,
    modifier: Modifier = Modifier,
    accent: Color = Color.White
) {
    val pattern = remember(sign) { ConstellationPatterns.forSign(sign) }
    val glyph = ZodiacStyle.glyph(sign)
    val label = sign?.englishName ?: "—"

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Wide constellation field (~70–80% of card when parent is padded).
        Canvas(
            modifier = Modifier
                .fillMaxWidth(0.78f)
                .aspectRatio(1.55f)
        ) {
            drawNebulaWash()
            drawFieldStars(seed = (sign?.order ?: 0) * 97 + 11)
            drawConstellation(pattern)
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Footer: simple symbol + name at the very bottom.
        Text(
            text = "$glyph  $label",
            color = accent.copy(alpha = 0.92f),
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            letterSpacing = 1.2.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 2.dp)
        )
    }
}

private fun DrawScope.drawNebulaWash() {
    val w = size.width
    val h = size.height
    // Soft Cosmographic nebula — dark navy / violet, no hard frame.
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0x553A2A6A),
                Color(0x33142848),
                Color(0x00050812)
            ),
            center = Offset(w * 0.5f, h * 0.42f),
            radius = w * 0.72f
        )
    )
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0x00050812),
                Color(0x22101A38),
                Color(0x00050812)
            )
        )
    )
}

private fun DrawScope.drawFieldStars(seed: Int) {
    val rng = Random(seed)
    val n = 28
    for (i in 0 until n) {
        val x = rng.nextFloat() * size.width
        val y = rng.nextFloat() * size.height
        val r = 0.6f + rng.nextFloat() * 1.4f
        val a = 0.18f + rng.nextFloat() * 0.35f
        drawCircle(Color.White.copy(alpha = a), radius = r, center = Offset(x, y))
    }
}

private fun DrawScope.drawConstellation(pattern: ConstellationPattern) {
    if (pattern.stars.isEmpty()) return
    val w = size.width
    val h = size.height
    // Fit pattern into the upper ~82% of the canvas with margin.
    val padX = w * 0.06f
    val padY = h * 0.04f
    val usableW = w - padX * 2
    val usableH = h * 0.82f - padY

    fun pt(i: Int): Offset {
        val s = pattern.stars[i]
        return Offset(padX + s.x * usableW, padY + s.y * usableH)
    }

    val lineColor = Color.White.copy(alpha = 0.55f)
    for ((a, b) in pattern.edges) {
        if (a !in pattern.stars.indices || b !in pattern.stars.indices) continue
        drawLine(
            color = lineColor,
            start = pt(a),
            end = pt(b),
            strokeWidth = 1.35f,
            cap = StrokeCap.Round,
            pathEffect = PathEffect.cornerPathEffect(2f)
        )
    }

    pattern.stars.forEachIndexed { i, star ->
        val c = pt(i)
        val core = 2.2f + star.mag * 2.8f
        // Soft glow
        drawCircle(Color.White.copy(alpha = 0.18f), radius = core * 2.4f, center = c)
        drawCircle(Color.White.copy(alpha = 0.45f), radius = core * 1.35f, center = c)
        drawCircle(Color.White.copy(alpha = 0.95f), radius = core, center = c)
        if (star.mag > 0.7f) {
            // Tiny diffraction spike for brightest
            val spike = core * 2.8f
            drawLine(
                Color.White.copy(alpha = 0.35f),
                Offset(c.x - spike, c.y),
                Offset(c.x + spike, c.y),
                strokeWidth = 0.8f
            )
            drawLine(
                Color.White.copy(alpha = 0.35f),
                Offset(c.x, c.y - spike),
                Offset(c.x, c.y + spike),
                strokeWidth = 0.8f
            )
        }
    }
}

/** Normalized star (0–1 in pattern space) + relative magnitude 0–1. */
data class StarNode(val x: Float, val y: Float, val mag: Float = 0.5f)

data class ConstellationPattern(
    val stars: List<StarNode>,
    val edges: List<Pair<Int, Int>>
)

/**
 * Original Cosmographic stick figures — simplified astronomy-inspired
 * topologies (not traced from any plate). Coordinates are hand-authored.
 */
object ConstellationPatterns {
    fun forSign(sign: ZodiacSign?): ConstellationPattern = when (sign) {
        ZodiacSign.Aries -> ARIES
        ZodiacSign.Taurus -> TAURUS
        ZodiacSign.Gemini -> GEMINI
        ZodiacSign.Cancer -> CANCER
        ZodiacSign.Leo -> LEO
        ZodiacSign.Virgo -> VIRGO
        ZodiacSign.Libra -> LIBRA
        ZodiacSign.Scorpio -> SCORPIO
        ZodiacSign.Sagittarius -> SAGITTARIUS
        ZodiacSign.Capricorn -> CAPRICORN
        ZodiacSign.Aquarius -> AQUARIUS
        ZodiacSign.Pisces -> PISCES
        null -> EMPTY
    }

    private val EMPTY = ConstellationPattern(emptyList(), emptyList())

    // Shallow bent ram line
    private val ARIES = ConstellationPattern(
        stars = listOf(
            StarNode(0.12f, 0.55f, 0.55f),
            StarNode(0.32f, 0.38f, 0.85f),
            StarNode(0.55f, 0.48f, 0.7f),
            StarNode(0.78f, 0.62f, 0.5f)
        ),
        edges = listOf(0 to 1, 1 to 2, 2 to 3)
    )

    // V-head + horns
    private val TAURUS = ConstellationPattern(
        stars = listOf(
            StarNode(0.18f, 0.22f, 0.55f),
            StarNode(0.32f, 0.42f, 0.65f),
            StarNode(0.48f, 0.58f, 0.9f),
            StarNode(0.62f, 0.42f, 0.65f),
            StarNode(0.78f, 0.20f, 0.55f),
            StarNode(0.48f, 0.78f, 0.45f)
        ),
        edges = listOf(0 to 1, 1 to 2, 2 to 3, 3 to 4, 2 to 5)
    )

    // Twin pillars
    private val GEMINI = ConstellationPattern(
        stars = listOf(
            StarNode(0.28f, 0.12f, 0.8f),
            StarNode(0.28f, 0.38f, 0.55f),
            StarNode(0.28f, 0.62f, 0.55f),
            StarNode(0.28f, 0.88f, 0.5f),
            StarNode(0.72f, 0.12f, 0.8f),
            StarNode(0.72f, 0.38f, 0.55f),
            StarNode(0.72f, 0.62f, 0.55f),
            StarNode(0.72f, 0.88f, 0.5f),
            StarNode(0.50f, 0.28f, 0.4f)
        ),
        edges = listOf(0 to 1, 1 to 2, 2 to 3, 4 to 5, 5 to 6, 6 to 7, 0 to 4, 1 to 5)
    )

    // Soft inverted Y / crab
    private val CANCER = ConstellationPattern(
        stars = listOf(
            StarNode(0.50f, 0.22f, 0.55f),
            StarNode(0.50f, 0.48f, 0.85f),
            StarNode(0.28f, 0.72f, 0.5f),
            StarNode(0.72f, 0.72f, 0.5f),
            StarNode(0.18f, 0.42f, 0.4f),
            StarNode(0.82f, 0.42f, 0.4f)
        ),
        edges = listOf(0 to 1, 1 to 2, 1 to 3, 0 to 4, 0 to 5)
    )

    // Sickle + triangle body
    private val LEO = ConstellationPattern(
        stars = listOf(
            StarNode(0.22f, 0.55f, 0.5f),
            StarNode(0.30f, 0.28f, 0.65f),
            StarNode(0.48f, 0.18f, 0.7f),
            StarNode(0.62f, 0.32f, 0.85f),
            StarNode(0.58f, 0.55f, 0.6f),
            StarNode(0.72f, 0.68f, 0.55f),
            StarNode(0.88f, 0.78f, 0.5f),
            StarNode(0.42f, 0.72f, 0.45f)
        ),
        edges = listOf(0 to 1, 1 to 2, 2 to 3, 3 to 4, 4 to 0, 4 to 5, 5 to 6, 4 to 7)
    )

    // Angular wheat / maiden path
    private val VIRGO = ConstellationPattern(
        stars = listOf(
            StarNode(0.22f, 0.18f, 0.55f),
            StarNode(0.38f, 0.32f, 0.6f),
            StarNode(0.52f, 0.48f, 0.85f),
            StarNode(0.68f, 0.32f, 0.55f),
            StarNode(0.82f, 0.22f, 0.5f),
            StarNode(0.52f, 0.68f, 0.65f),
            StarNode(0.38f, 0.85f, 0.5f),
            StarNode(0.68f, 0.82f, 0.5f)
        ),
        edges = listOf(0 to 1, 1 to 2, 2 to 3, 3 to 4, 2 to 5, 5 to 6, 5 to 7)
    )

    // Scale diamond + hangers
    private val LIBRA = ConstellationPattern(
        stars = listOf(
            StarNode(0.50f, 0.18f, 0.7f),
            StarNode(0.32f, 0.42f, 0.6f),
            StarNode(0.68f, 0.42f, 0.6f),
            StarNode(0.50f, 0.58f, 0.85f),
            StarNode(0.22f, 0.78f, 0.5f),
            StarNode(0.78f, 0.78f, 0.5f)
        ),
        edges = listOf(0 to 1, 0 to 2, 1 to 3, 2 to 3, 1 to 4, 2 to 5)
    )

    // Curved scorpion hook
    private val SCORPIO = ConstellationPattern(
        stars = listOf(
            StarNode(0.12f, 0.28f, 0.55f),
            StarNode(0.28f, 0.22f, 0.6f),
            StarNode(0.42f, 0.30f, 0.7f),
            StarNode(0.52f, 0.45f, 0.85f),
            StarNode(0.58f, 0.62f, 0.65f),
            StarNode(0.68f, 0.75f, 0.55f),
            StarNode(0.82f, 0.82f, 0.5f),
            StarNode(0.90f, 0.68f, 0.75f)
        ),
        edges = listOf(0 to 1, 1 to 2, 2 to 3, 3 to 4, 4 to 5, 5 to 6, 6 to 7)
    )

    // Teapot-ish archer
    private val SAGITTARIUS = ConstellationPattern(
        stars = listOf(
            StarNode(0.22f, 0.55f, 0.5f),
            StarNode(0.38f, 0.42f, 0.65f),
            StarNode(0.55f, 0.38f, 0.8f),
            StarNode(0.70f, 0.48f, 0.7f),
            StarNode(0.62f, 0.68f, 0.6f),
            StarNode(0.42f, 0.68f, 0.55f),
            StarNode(0.78f, 0.28f, 0.55f),
            StarNode(0.88f, 0.42f, 0.5f),
            StarNode(0.30f, 0.28f, 0.45f)
        ),
        edges = listOf(0 to 1, 1 to 2, 2 to 3, 3 to 4, 4 to 5, 5 to 0, 2 to 6, 3 to 7, 1 to 8)
    )

    // Sea-goat triangle / shield
    private val CAPRICORN = ConstellationPattern(
        stars = listOf(
            StarNode(0.18f, 0.35f, 0.55f),
            StarNode(0.38f, 0.22f, 0.65f),
            StarNode(0.62f, 0.28f, 0.7f),
            StarNode(0.82f, 0.48f, 0.85f),
            StarNode(0.62f, 0.72f, 0.55f),
            StarNode(0.35f, 0.78f, 0.5f),
            StarNode(0.22f, 0.58f, 0.5f)
        ),
        edges = listOf(0 to 1, 1 to 2, 2 to 3, 3 to 4, 4 to 5, 5 to 6, 6 to 0)
    )

    // Zigzag water-bearer stream
    private val AQUARIUS = ConstellationPattern(
        stars = listOf(
            StarNode(0.10f, 0.38f, 0.5f),
            StarNode(0.24f, 0.28f, 0.6f),
            StarNode(0.38f, 0.42f, 0.7f),
            StarNode(0.52f, 0.30f, 0.85f),
            StarNode(0.66f, 0.45f, 0.65f),
            StarNode(0.80f, 0.32f, 0.55f),
            StarNode(0.90f, 0.48f, 0.5f),
            StarNode(0.42f, 0.68f, 0.45f),
            StarNode(0.58f, 0.78f, 0.4f)
        ),
        edges = listOf(0 to 1, 1 to 2, 2 to 3, 3 to 4, 4 to 5, 5 to 6, 2 to 7, 7 to 8)
    )

    // Two fish + cord
    private val PISCES = ConstellationPattern(
        stars = listOf(
            StarNode(0.18f, 0.28f, 0.7f),
            StarNode(0.28f, 0.18f, 0.55f),
            StarNode(0.28f, 0.40f, 0.55f),
            StarNode(0.42f, 0.48f, 0.5f),
            StarNode(0.58f, 0.58f, 0.55f),
            StarNode(0.72f, 0.70f, 0.6f),
            StarNode(0.82f, 0.58f, 0.75f),
            StarNode(0.82f, 0.82f, 0.55f),
            StarNode(0.92f, 0.70f, 0.5f)
        ),
        edges = listOf(0 to 1, 0 to 2, 0 to 3, 3 to 4, 4 to 5, 5 to 6, 5 to 7, 5 to 8)
    )
}
