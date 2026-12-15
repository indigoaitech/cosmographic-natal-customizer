package com.sabityildizlar.app.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.sabityildizlar.app.domain.ResolvedStar
import com.sabityildizlar.app.ui.theme.CardStroke
import com.sabityildizlar.app.ui.theme.CardSurface
import com.sabityildizlar.app.ui.theme.NeonCyan
import com.sabityildizlar.app.ui.theme.NeonMint
import com.sabityildizlar.app.ui.theme.NeonViolet
import com.sabityildizlar.app.ui.theme.TextMuted
import com.sabityildizlar.app.ui.theme.TextPrimary

@Composable
fun StarCard(
    star: ResolvedStar,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: String? = null,
    shortDescription: Boolean = true
) {
    val shape = RoundedCornerShape(18.dp)
    Surface(
        color = CardSurface,
        shape = shape,
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, CardStroke, shape)
            .clip(shape)
            .clickable(role = Role.Button, onClickLabel = "${star.record.nameTr} ayrıntısı") { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MiniStarGlyph(modifier = Modifier.size(56.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (badge != null) {
                    Text(text = badge, color = NeonMint)
                }
                Text(text = star.record.nameTr, color = TextPrimary)
                Text(text = star.record.nameLatin, color = NeonCyan)
                Text(text = star.positionLabel, color = TextMuted)
                Text(
                    text = star.record.constellation?.let { "Takımyıldız: $it" } ?: "Takımyıldız: bilgi doğrulanmadı",
                    color = TextMuted
                )
                if (shortDescription) {
                    val blurb = star.record.interpretation
                        ?: star.record.interpretationNote
                        ?: "İçerik doğrulanmadı / kaynak bekleniyor."
                    Text(text = blurb.take(110) + if (blurb.length > 110) "…" else "", color = TextMuted)
                }
                star.record.coreReason?.let {
                    Text(text = "Çekirdek: $it", color = NeonViolet)
                }
            }
        }
    }
}
