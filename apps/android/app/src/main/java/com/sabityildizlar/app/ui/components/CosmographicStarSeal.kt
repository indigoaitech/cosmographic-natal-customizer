package com.sabityildizlar.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sabityildizlar.app.domain.LearningItem
import com.sabityildizlar.app.ui.theme.CosmoGold
import com.sabityildizlar.app.ui.theme.NeonCyan
import com.sabityildizlar.app.ui.theme.NeonViolet
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Unique deterministic geometric seal per fixed star (id-seeded).
 * Monogram: traditional [symbol] when present, else Bayer/Flamsteed short form.
 * Canvas-only — no bitmaps — so seals never render as corrupt images.
 */
data class StarSealSpec(
    val starId: String,
    val mark: String,
    val points: Int,
    val twist: Float,
    val rings: Int,
    val accentIndex: Int
)

object StarSeal {
    fun markFor(symbol: String?, bayerFlamsteed: String?, fallbackId: String): String {
        symbol?.trim()?.takeIf { it.isNotEmpty() }?.let { return it.take(4) }
        val bayer = bayerFlamsteed?.trim()?.takeIf { it.isNotEmpty() }
        if (bayer != null) return shortenBayer(bayer)
        return fallbackId.take(3).uppercase()
    }

    fun specFor(starId: String, symbol: String?, bayerFlamsteed: String?): StarSealSpec {
        val h = fnv1a(starId)
        val points = 5 + (h % 5).toInt() // 5..9
        val twist = ((h ushr 8) % 360) * (Math.PI.toFloat() / 180f)
        val rings = 2 + ((h ushr 16) % 3).toInt() // 2..4
        val accent = ((h ushr 24) % 3).toInt()
        return StarSealSpec(
            starId = starId,
            mark = markFor(symbol, bayerFlamsteed, starId),
            points = points,
            twist = twist,
            rings = rings,
            accentIndex = accent
        )
    }

    fun specFor(item: LearningItem): StarSealSpec =
        specFor(item.id, item.symbol, item.bayerFlamsteed)

    private fun shortenBayer(raw: String): String {
        val cleaned = raw.replace(Regex("\\s+"), " ").trim()
        val greek = mapOf(
            "alpha" to "α", "beta" to "β", "gamma" to "γ", "delta" to "δ",
            "epsilon" to "ε", "zeta" to "ζ", "eta" to "η", "theta" to "θ",
            "iota" to "ι", "kappa" to "κ", "lambda" to "λ", "mu" to "μ",
            "nu" to "ν", "xi" to "ξ", "omicron" to "ο", "pi" to "π",
            "rho" to "ρ", "sigma" to "σ", "tau" to "τ", "upsilon" to "υ",
            "phi" to "φ", "chi" to "χ", "psi" to "ψ", "omega" to "ω"
        )
        val parts = cleaned.split(" ", limit = 2)
        if (parts.size == 2) {
            val g = greek[parts[0].lowercase()]
            val constel = parts[1].take(3).replaceFirstChar { it.uppercase() }
            if (g != null) return g + constel
        }
        return cleaned.take(6)
    }

    private fun fnv1a(s: String): Long {
        var hash = 0xcbf29ce484222325uL
        for (c in s) {
            hash = hash xor c.code.toULong()
            hash *= 0x100000001b3uL
        }
        return hash.toLong()
    }
}

@Composable
fun CosmographicStarSeal(
    item: LearningItem,
    modifier: Modifier = Modifier,
    sealSize: Dp = 72.dp,
    contentDescription: String? = null
) {
    val spec = remember(item.id, item.symbol, item.bayerFlamsteed) {
        StarSeal.specFor(item)
    }
    CosmographicStarSeal(
        spec = spec,
        modifier = modifier,
        sealSize = sealSize,
        contentDescription = contentDescription
    )
}

@Composable
fun CosmographicStarSeal(
    spec: StarSealSpec,
    modifier: Modifier = Modifier,
    sealSize: Dp = 72.dp,
    contentDescription: String? = null
) {
    val density = LocalDensity.current
    val labelSizePx = with(density) { (sealSize.value * 0.22f).dp.toPx() }
    val cd = contentDescription ?: "Seal ${spec.starId} ${spec.mark}"
    val accent = when (spec.accentIndex) {
        0 -> NeonCyan
        1 -> CosmoGold
        else -> NeonViolet
    }

    Box(
        modifier = modifier
            .size(sealSize)
            .semantics { this.contentDescription = cd },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(sealSize)) {
            val canvasW = size.width
            val canvasH = size.height
            val cx = canvasW / 2f
            val cy = canvasH / 2f
            val r = min(canvasW, canvasH) / 2f * 0.92f

            drawCircle(
                color = accent.copy(alpha = 0.55f),
                radius = r,
                center = Offset(cx, cy),
                style = Stroke(width = r * 0.04f)
            )
            drawCircle(
                color = CosmoGold.copy(alpha = 0.35f),
                radius = r * 0.88f,
                center = Offset(cx, cy),
                style = Stroke(width = r * 0.02f)
            )

            for (i in 0 until spec.rings) {
                val rr = r * (0.72f - i * 0.12f)
                if (rr <= 0f) continue
                drawCircle(
                    color = accent.copy(alpha = 0.25f + i * 0.08f),
                    radius = rr,
                    center = Offset(cx, cy),
                    style = Stroke(width = r * 0.015f)
                )
            }

            val poly = Path()
            val n = spec.points
            for (i in 0 until n * 2) {
                val ang = spec.twist + (Math.PI * i / n).toFloat() - (Math.PI / 2.0).toFloat()
                val rad = if (i % 2 == 0) r * 0.62f else r * 0.28f
                val x = cx + rad * cos(ang)
                val y = cy + rad * sin(ang)
                if (i == 0) poly.moveTo(x, y) else poly.lineTo(x, y)
            }
            poly.close()
            drawPath(poly, accent.copy(alpha = 0.22f))
            drawPath(
                poly,
                CosmoGold.copy(alpha = 0.85f),
                style = Stroke(width = r * 0.03f, cap = StrokeCap.Round)
            )

            val ticks = 12
            for (i in 0 until ticks) {
                val ang = (Math.PI * 2.0 * i / ticks + spec.twist).toFloat()
                val inner = r * 0.78f
                val outer = r * 0.92f
                drawLine(
                    color = CosmoGold.copy(alpha = 0.45f),
                    start = Offset(cx + inner * cos(ang), cy + inner * sin(ang)),
                    end = Offset(cx + outer * cos(ang), cy + outer * sin(ang)),
                    strokeWidth = r * 0.018f
                )
            }

            drawCircle(Color.White.copy(alpha = 0.9f), r * 0.08f, Offset(cx, cy))
            drawCircle(CosmoGold, r * 0.04f, Offset(cx, cy))

            val paint = android.graphics.Paint().apply {
                isAntiAlias = true
                textAlign = android.graphics.Paint.Align.CENTER
                color = android.graphics.Color.argb(230, 232, 238, 255)
                textSize = labelSizePx
                typeface = android.graphics.Typeface.create(
                    android.graphics.Typeface.SANS_SERIF,
                    android.graphics.Typeface.BOLD
                )
            }
            drawContext.canvas.nativeCanvas.drawText(
                spec.mark,
                cx,
                cy + r * 0.78f,
                paint
            )
        }
    }
}
