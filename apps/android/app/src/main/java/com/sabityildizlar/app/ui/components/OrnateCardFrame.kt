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
import com.sabityildizlar.app.ui.theme.CosmoGold

/**
 * Reference-model ornate double gold frame: outer + inner rounded rects,
 * corner filigree flourishes, top/bottom center scroll accents.
 */
@Composable
fun OrnateCardFrame(
    modifier: Modifier = Modifier,
    gold: Color = CosmoGold,
    goldDeep: Color = Color(0xFFB8860B)
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val strokeOuter = 2.5.dp.toPx()
        val strokeInner = 1.6.dp.toPx()
        val m1 = 14.dp.toPx()
        val m2 = 28.dp.toPx()
        val r1 = 18.dp.toPx()
        val r2 = 12.dp.toPx()
        val brush = Brush.linearGradient(listOf(goldDeep, gold, goldDeep, gold))

        // Outer frame
        drawRoundRect(
            brush = brush,
            topLeft = Offset(m1, m1),
            size = Size(size.width - 2 * m1, size.height - 2 * m1),
            cornerRadius = CornerRadius(r1, r1),
            style = Stroke(width = strokeOuter)
        )
        // Inner frame
        drawRoundRect(
            brush = brush,
            topLeft = Offset(m2, m2),
            size = Size(size.width - 2 * m2, size.height - 2 * m2),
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
            drawPath(path, brush = brush, style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round))
        }

        val inset = m2 + 4.dp.toPx()
        cornerFlourish(inset, inset, 1f, 1f)
        cornerFlourish(size.width - inset, inset, -1f, 1f)
        cornerFlourish(inset, size.height - inset, 1f, -1f)
        cornerFlourish(size.width - inset, size.height - inset, -1f, -1f)

        // Top center scroll
        val cx = size.width / 2f
        val ty = m2 - 2.dp.toPx()
        val topPath = Path().apply {
            moveTo(cx - 36.dp.toPx(), ty)
            cubicTo(cx - 18.dp.toPx(), ty - 10.dp.toPx(), cx - 10.dp.toPx(), ty + 6.dp.toPx(), cx, ty - 2.dp.toPx())
            cubicTo(cx + 10.dp.toPx(), ty + 6.dp.toPx(), cx + 18.dp.toPx(), ty - 10.dp.toPx(), cx + 36.dp.toPx(), ty)
        }
        drawPath(topPath, brush = brush, style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round))

        // Bottom center scroll
        val by = size.height - m2 + 2.dp.toPx()
        val botPath = Path().apply {
            moveTo(cx - 36.dp.toPx(), by)
            cubicTo(cx - 18.dp.toPx(), by + 10.dp.toPx(), cx - 10.dp.toPx(), by - 6.dp.toPx(), cx, by + 2.dp.toPx())
            cubicTo(cx + 10.dp.toPx(), by - 6.dp.toPx(), cx + 18.dp.toPx(), by + 10.dp.toPx(), cx + 36.dp.toPx(), by)
        }
        drawPath(botPath, brush = brush, style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round))
    }
}
