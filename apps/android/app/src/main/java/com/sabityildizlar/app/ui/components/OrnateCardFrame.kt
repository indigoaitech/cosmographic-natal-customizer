package com.sabityildizlar.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.sabityildizlar.app.domain.ZodiacSign
import com.sabityildizlar.app.ui.theme.CosmoGold

/**
 * Ornate double frame keyed to the **current zodiac sign**.
 * Outer rim = solid sign primary (whole-card color shift on ↕).
 * Inner rim/filigree = sign secondary + deep for depth.
 */
@Composable
fun OrnateCardFrame(
    modifier: Modifier = Modifier,
    sign: ZodiacSign? = null,
    gold: Color = CosmoGold,
    goldDeep: Color = Color(0xFFB8860B)
) {
    val frame = ZodiacStyle.frameColors(sign)
    val primary = frame.primary
    val secondary = frame.secondary
    val deep = frame.deep
    Canvas(modifier = modifier.fillMaxSize()) {
        val strokeOuter = 4.dp.toPx()
        val strokeMid = 2.2.dp.toPx()
        val strokeInner = 1.5.dp.toPx()
        val m0 = 8.dp.toPx()
        val m1 = 14.dp.toPx()
        val m2 = 28.dp.toPx()
        val r0 = 22.dp.toPx()
        val r1 = 18.dp.toPx()
        val r2 = 12.dp.toPx()

        // —— ENTIRE outer card frame: current sign primary (felt on every sign change) ——
        drawRoundRect(
            color = primary,
            topLeft = Offset(m0, m0),
            size = Size(this.size.width - 2 * m0, this.size.height - 2 * m0),
            cornerRadius = CornerRadius(r0, r0),
            style = Stroke(width = strokeOuter)
        )
        // Soft under-glow in sign deep
        drawRoundRect(
            color = deep.copy(alpha = 0.55f),
            topLeft = Offset(m0 + 2.dp.toPx(), m0 + 2.dp.toPx()),
            size = Size(this.size.width - 2 * m0 - 4.dp.toPx(), this.size.height - 2 * m0 - 4.dp.toPx()),
            cornerRadius = CornerRadius(r0 - 2.dp.toPx(), r0 - 2.dp.toPx()),
            style = Stroke(width = 1.2.dp.toPx())
        )

        val midBrush = Brush.linearGradient(listOf(deep, primary, secondary, primary, deep))
        drawRoundRect(
            brush = midBrush,
            topLeft = Offset(m1, m1),
            size = Size(this.size.width - 2 * m1, this.size.height - 2 * m1),
            cornerRadius = CornerRadius(r1, r1),
            style = Stroke(width = strokeMid)
        )

        val innerBrush = Brush.linearGradient(listOf(secondary, gold, primary, gold, secondary))
        drawRoundRect(
            brush = innerBrush,
            topLeft = Offset(m2, m2),
            size = Size(this.size.width - 2 * m2, this.size.height - 2 * m2),
            cornerRadius = CornerRadius(r2, r2),
            style = Stroke(width = strokeInner)
        )

        fun cornerFlourish(ox: Float, oy: Float, fx: Float, fy: Float) {
            val path = Path().apply {
                moveTo(ox, oy + fy * 22.dp.toPx())
                cubicTo(
                    ox, oy + fy * 8.dp.toPx(),
                    ox + fx * 8.dp.toPx(), oy,
                    ox + fx * 22.dp.toPx(), oy
                )
                moveTo(ox + fx * 6.dp.toPx(), oy + fy * 6.dp.toPx())
                cubicTo(
                    ox + fx * 6.dp.toPx(), oy + fy * 16.dp.toPx(),
                    ox + fx * 16.dp.toPx(), oy + fy * 6.dp.toPx(),
                    ox + fx * 18.dp.toPx(), oy + fy * 18.dp.toPx()
                )
            }
            drawPath(path, color = primary, style = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round))
        }

        val inset = m2 + 4.dp.toPx()
        cornerFlourish(inset, inset, 1f, 1f)
        cornerFlourish(this.size.width - inset, inset, -1f, 1f)
        cornerFlourish(inset, this.size.height - inset, 1f, -1f)
        cornerFlourish(this.size.width - inset, this.size.height - inset, -1f, -1f)

        val cx = this.size.width / 2f
        val ty = m2 - 2.dp.toPx()
        val topPath = Path().apply {
            moveTo(cx - 36.dp.toPx(), ty)
            cubicTo(cx - 18.dp.toPx(), ty - 10.dp.toPx(), cx - 10.dp.toPx(), ty + 6.dp.toPx(), cx, ty - 2.dp.toPx())
            cubicTo(cx + 10.dp.toPx(), ty + 6.dp.toPx(), cx + 18.dp.toPx(), ty - 10.dp.toPx(), cx + 36.dp.toPx(), ty)
        }
        drawPath(topPath, color = primary, style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round))

        val by = this.size.height - m2 + 2.dp.toPx()
        val botPath = Path().apply {
            moveTo(cx - 36.dp.toPx(), by)
            cubicTo(cx - 18.dp.toPx(), by + 10.dp.toPx(), cx - 10.dp.toPx(), by - 6.dp.toPx(), cx, by + 2.dp.toPx())
            cubicTo(cx + 10.dp.toPx(), by - 6.dp.toPx(), cx + 18.dp.toPx(), by + 10.dp.toPx(), cx + 36.dp.toPx(), by)
        }
        drawPath(botPath, color = primary, style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round))
    }
}
