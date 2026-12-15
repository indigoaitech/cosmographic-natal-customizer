package com.sabityildizlar.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.sabityildizlar.app.domain.ContentType
import com.sabityildizlar.app.domain.LearningItem
import com.sabityildizlar.app.ui.theme.NeonCyan
import com.sabityildizlar.app.ui.theme.NeonMint
import com.sabityildizlar.app.ui.theme.NeonViolet
import com.sabityildizlar.app.ui.theme.TextMuted
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun StarMapCanvas(item: LearningItem, modifier: Modifier = Modifier) {
    val hasCoord = item.contentType == ContentType.fixed_star &&
        item.hasVerifiedPosition && item.longitudeDegrees != null
    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .semantics {
                    contentDescription = when {
                        item.contentType == ContentType.nakshatra ->
                            "${item.nameTr} nakşatra temsili şema"
                        hasCoord -> "${item.nameTr} göksel konum şeması"
                        else -> "Temsili yıldız şeması; koordinat doğrulanmadı"
                    }
                }
        ) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val r = size.minDimension * 0.38f
            drawCircle(color = Color(0x22122A4A), radius = r * 1.35f, center = Offset(cx, cy))
            drawCircle(color = NeonViolet.copy(alpha = 0.35f), radius = r, center = Offset(cx, cy), style = Stroke(2f))
            for (i in 0 until 12) {
                val ang = Math.toRadians(i * 30.0 - 90.0)
                val x1 = cx + (r * 0.92f * cos(ang)).toFloat()
                val y1 = cy + (r * 0.92f * sin(ang)).toFloat()
                val x2 = cx + (r * cos(ang)).toFloat()
                val y2 = cy + (r * sin(ang)).toFloat()
                drawLine(NeonCyan.copy(alpha = 0.35f), Offset(x1, y1), Offset(x2, y2), strokeWidth = 2f)
            }
            val constellation = listOf(
                Offset(cx - r * 0.45f, cy - r * 0.2f),
                Offset(cx - r * 0.15f, cy - r * 0.35f),
                Offset(cx + r * 0.1f, cy - r * 0.15f),
                Offset(cx + r * 0.35f, cy + r * 0.05f),
                Offset(cx + r * 0.05f, cy + r * 0.3f)
            )
            val path = Path().apply {
                moveTo(constellation.first().x, constellation.first().y)
                constellation.drop(1).forEach { lineTo(it.x, it.y) }
            }
            drawPath(path, NeonMint.copy(alpha = 0.45f), style = Stroke(2.5f))
            constellation.forEach { drawCircle(Color.White.copy(alpha = 0.7f), 3.5f, it) }

            val marker = when {
                item.contentType == ContentType.nakshatra && item.nakshatraRecord?.spanStartDegrees != null -> {
                    val mid = (
                        (item.nakshatraRecord.spanStartDegrees ?: 0.0) +
                            (item.nakshatraRecord.spanEndDegrees ?: 0.0)
                        ) / 2.0
                    val ang = Math.toRadians(mid - 90.0)
                    Offset(cx + (r * 0.78f * cos(ang)).toFloat(), cy + (r * 0.78f * sin(ang)).toFloat())
                }
                hasCoord -> {
                    val lon = item.longitudeDegrees!!
                    val ang = Math.toRadians(lon - 90.0)
                    Offset(cx + (r * 0.78f * cos(ang)).toFloat(), cy + (r * 0.78f * sin(ang)).toFloat())
                }
                else -> Offset(cx, cy - r * 0.15f)
            }
            drawCircle(NeonCyan.copy(alpha = 0.25f), 18f, marker)
            drawCircle(NeonCyan, 7f, marker)
            drawCircle(Color.White, 3f, marker)
        }
        Text(
            text = when {
                item.contentType == ContentType.nakshatra ->
                    "Temsili nakşatra dilim şeması (sidereal geleneksel eşit dilim). Özgün çizim."
                hasCoord ->
                    "Şema: tropikal ekliptik boylama göre işaret (${item.epoch ?: "epoch?"}). Özgün çizim."
                else ->
                    "Temsili çizim — koordinat doğrulanmadı / kaynak bekleniyor."
            },
            color = TextMuted,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}
