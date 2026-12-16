package com.sabityildizlar.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sabityildizlar.app.domain.ZodiacSign

/**
 * Cosmographic-original bottom footer: transparent Canvas constellation
 * (dots + lines tinted to the sign frame color), then glyph disc + sign name.
 * Disc fill always matches the outer frame primary for that sign.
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
    // Disc MUST use the same primary as OrnateCardFrame (frameColors.primary).
    val discFill = remember(sign) { ZodiacStyle.frameColors(sign).primary }
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current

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
            drawConstellation(pattern, accent)
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Footer: frame-colored glyph disc + name — auto-sized to inner width.
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
                .padding(bottom = 2.dp),
            contentAlignment = Alignment.Center
        ) {
            val maxPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
            val fontSize = remember(label, maxPx, density) {
                var lo = 14f
                var hi = 36f
                var best = 18f
                repeat(14) {
                    val mid = (lo + hi) / 2f
                    val discPx = with(density) { (mid * 1.55f).dp.toPx() }
                    val gapPx = with(density) { 8.dp.toPx() }
                    val measured = textMeasurer.measure(
                        text = AnnotatedString(label),
                        style = TextStyle(
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Medium,
                            fontSize = mid.sp,
                            letterSpacing = (mid * 0.04f).sp
                        )
                    )
                    val total = discPx + gapPx + measured.size.width
                    if (total <= maxPx) {
                        best = mid
                        lo = mid
                    } else {
                        hi = mid
                    }
                }
                best.sp
            }
            val discDp = (fontSize.value * 1.55f).dp
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(discDp)
                        .background(discFill, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = glyph,
                        color = Color.White.copy(alpha = 0.96f),
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = (fontSize.value * 0.72f).sp,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                Text(
                    text = label,
                    color = accent.copy(alpha = 0.95f),
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Medium,
                    fontSize = fontSize,
                    letterSpacing = (fontSize.value * 0.04f).sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
    }
}

private fun DrawScope.drawConstellation(pattern: ConstellationPattern, accent: Color) {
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

    val lineColor = accent.copy(alpha = 0.55f)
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
        drawCircle(accent.copy(alpha = 0.18f), radius = core * 2.4f, center = c)
        drawCircle(accent.copy(alpha = 0.45f), radius = core * 1.35f, center = c)
        drawCircle(accent.copy(alpha = 0.95f), radius = core, center = c)
        if (star.mag > 0.7f) {
            val spike = core * 2.8f
            drawLine(
                accent.copy(alpha = 0.35f),
                Offset(c.x - spike, c.y),
                Offset(c.x + spike, c.y),
                strokeWidth = 0.8f
            )
            drawLine(
                accent.copy(alpha = 0.35f),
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
