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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sabityildizlar.app.R
import com.sabityildizlar.app.domain.ContentType
import com.sabityildizlar.app.domain.LearningItem
import com.sabityildizlar.app.ui.theme.CardStroke
import com.sabityildizlar.app.ui.theme.CardSurface
import com.sabityildizlar.app.ui.theme.NeonCyan
import com.sabityildizlar.app.ui.theme.NeonMint
import com.sabityildizlar.app.ui.theme.NeonViolet
import com.sabityildizlar.app.ui.theme.TextMuted
import com.sabityildizlar.app.ui.theme.TextPrimary
import com.sabityildizlar.app.ui.theme.WarningAmber

@Composable
fun StarCard(
    item: LearningItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: String? = null,
    shortDescription: Boolean = true,
    showNotInList: Boolean = false
) {
    val shape = RoundedCornerShape(18.dp)
    Surface(
        color = CardSurface,
        shape = shape,
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, CardStroke, shape)
            .clip(shape)
            .clickable(role = Role.Button, onClickLabel = "${item.nameTr} ayrıntısı") { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MiniStarGlyph(modifier = Modifier.size(56.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                val typeLabel = when (item.contentType) {
                    ContentType.fixed_star -> stringResource(R.string.type_fixed_star)
                    ContentType.nakshatra -> stringResource(R.string.type_nakshatra)
                    ContentType.comparative -> stringResource(R.string.type_comparative)
                }
                Text(text = typeLabel, color = NeonMint)
                if (badge != null) Text(text = badge, color = NeonCyan)
                if (showNotInList && !item.inCurrentList) {
                    Text(stringResource(R.string.not_in_list), color = WarningAmber)
                }
                Text(text = item.nameTr, color = TextPrimary)
                Text(text = item.nameAlt, color = NeonCyan)
                Text(text = item.positionLabel, color = TextMuted)
                item.secondaryLabel?.let { Text(text = it, color = TextMuted) }
                item.tradition?.let { Text(text = stringResource(R.string.tradition_short, it), color = TextMuted) }
                if (shortDescription) {
                    val blurb = item.interpretation
                        ?: item.interpretationNote
                        ?: stringResource(R.string.content_unverified_short)
                    Text(text = blurb.take(110) + if (blurb.length > 110) "…" else "", color = TextMuted)
                }
                item.coreReason?.let { Text(text = stringResource(R.string.core_prefix, it), color = NeonViolet) }
            }
        }
    }
}
