package com.sabityildizlar.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import com.sabityildizlar.app.ui.theme.NeonCyan
import com.sabityildizlar.app.ui.theme.NeonViolet

@Composable
fun MiniStarGlyph(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension / 2.4f
        drawCircle(NeonViolet.copy(alpha = 0.25f), r * 1.2f, Offset(cx, cy))
        val path = Path()
        for (i in 0 until 8) {
            val ang = Math.toRadians(i * 45.0 - 90.0)
            val rad = if (i % 2 == 0) r else r * 0.42f
            val x = cx + (rad * kotlin.math.cos(ang)).toFloat()
            val y = cy + (rad * kotlin.math.sin(ang)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path, NeonCyan.copy(alpha = 0.9f))
        drawCircle(Color.White, r * 0.18f, Offset(cx, cy))
    }
}
