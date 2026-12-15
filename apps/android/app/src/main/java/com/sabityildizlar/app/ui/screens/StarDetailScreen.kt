package com.sabityildizlar.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sabityildizlar.app.R
import com.sabityildizlar.app.domain.ContentType
import com.sabityildizlar.app.domain.LearningItem
import com.sabityildizlar.app.domain.ZodiacSign
import com.sabityildizlar.app.ui.components.CardBackground
import com.sabityildizlar.app.ui.components.ZodiacStyle
import com.sabityildizlar.app.ui.theme.CosmoGold
import com.sabityildizlar.app.ui.theme.NeonCyan
import com.sabityildizlar.app.ui.theme.NeonMint
import com.sabityildizlar.app.ui.theme.TextMuted
import com.sabityildizlar.app.ui.theme.TextPrimary
import kotlin.math.abs

/**
 * Full-screen card face: name + sigils dominate.
 * Normal mode: tap opens details. Random mode: tap = next card; use Details button for full page.
 */
@Composable
fun StarDetailScreen(
    item: LearningItem?,
    randomMode: Boolean = false,
    onNextStar: (() -> Unit)? = null,
    onPrevStar: (() -> Unit)? = null,
    onNextSign: (() -> Unit)? = null,
    onPrevSign: (() -> Unit)? = null,
    onRandomTap: (() -> Unit)? = null,
    onRandomBack: (() -> Unit)? = null,
    onOpenDetails: () -> Unit,
    onBack: () -> Unit
) {
    var dragAcc by remember { mutableStateOf(Offset.Zero) }
    val swipeThreshold = 90f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(item?.id, randomMode) {
                detectDragGestures(
                    onDragEnd = {
                        val dx = dragAcc.x
                        val dy = dragAcc.y
                        dragAcc = Offset.Zero
                        if (abs(dx) < swipeThreshold && abs(dy) < swipeThreshold) return@detectDragGestures
                        if (abs(dx) >= abs(dy)) {
                            if (randomMode) {
                                if (dx > 0) onRandomBack?.invoke()
                            } else {
                                if (dx < 0) onNextStar?.invoke() else onPrevStar?.invoke()
                            }
                        } else if (!randomMode) {
                            if (dy < 0) onNextSign?.invoke() else onPrevSign?.invoke()
                        }
                    },
                    onDragCancel = { dragAcc = Offset.Zero },
                    onDrag = { change, amount ->
                        change.consume()
                        dragAcc += amount
                    }
                )
            }
            .then(
                if (randomMode && onRandomTap != null) {
                    Modifier.clickable(role = Role.Button) { onRandomTap() }
                } else {
                    Modifier.clickable(role = Role.Button) { onOpenDetails() }
                }
            )
    ) {
        CardBackground(starId = item?.id?.takeIf { item.contentType == ContentType.fixed_star })

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBack) {
                    Text(stringResource(R.string.back), color = NeonCyan)
                }
                if (randomMode) {
                    // Clear separate path to details while tap advances random cards
                    TextButton(onClick = onOpenDetails) {
                        Text(
                            stringResource(R.string.open_details),
                            color = CosmoGold,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            if (item == null) {
                InfoBanner(stringResource(R.string.item_missing))
                return@Column
            }
            if (!item.inCurrentList) {
                InfoBanner(stringResource(R.string.not_in_list))
            }

            Spacer(modifier = Modifier.weight(0.22f))

            val sigil = ZodiacStyle.natureSigil(item.natureText, item.symbol)
            val glyph = ZodiacStyle.glyph(item.sign)
            val element = ZodiacStyle.element(item.sign)

            // --- Hero hierarchy: sigils + name first ---------------------------------
            Text(
                text = sigil,
                color = CosmoGold,
                fontSize = 56.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = item.nameTr,
                color = TextPrimary,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 48.sp,
                    lineHeight = 52.sp,
                    fontWeight = FontWeight.Bold
                ),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { heading() }
            )
            Text(
                text = item.nameAlt,
                color = NeonCyan.copy(alpha = 0.85f),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = glyph,
                    color = CosmoGold,
                    fontSize = 52.sp,
                    modifier = Modifier.padding(end = 14.dp)
                )
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = item.sign?.let { localizedSign(it) }
                            ?: stringResource(R.string.unplaced_sign),
                        color = TextPrimary,
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 26.sp)
                    )
                    element?.let {
                        Text(
                            text = stringResource(it.labelRes),
                            color = NeonMint,
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(0.28f))

            // --- Subdued teaser (curiosity, not the focus) ---------------------------
            val teaser = item.interpretation
                ?: item.interpretationNote
                ?: item.positionLabel
            Text(
                text = teaser.take(90) + if (teaser.length > 90) "…" else "",
                color = TextMuted.copy(alpha = 0.72f),
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, lineHeight = 18.sp),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
            )

            if (item.positionLabel.isNotBlank() && item.interpretation != null) {
                Text(
                    text = item.positionLabel,
                    color = TextMuted.copy(alpha = 0.55f),
                    style = MaterialTheme.typography.labelSmall,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Subtle tap affordance (glow chip) — not competing with the hero
            if (!randomMode) {
                TapHintGlow(
                    label = stringResource(R.string.tap_for_details),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            } else {
                Text(
                    text = stringResource(R.string.random_tap_hint),
                    color = TextMuted.copy(alpha = 0.65f),
                    style = MaterialTheme.typography.labelSmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.swipe_hint_short),
                color = TextMuted.copy(alpha = 0.45f),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun TapHintGlow(label: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .shadow(10.dp, CircleShape, ambientColor = CosmoGold.copy(alpha = 0.45f), spotColor = NeonCyan.copy(alpha = 0.4f))
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        CosmoGold.copy(alpha = 0.22f),
                        NeonCyan.copy(alpha = 0.10f),
                        Color.Transparent
                    )
                ),
                shape = RoundedCornerShape(24.dp)
            )
            .border(1.dp, CosmoGold.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
            .padding(horizontal = 18.dp, vertical = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .background(CosmoGold.copy(alpha = 0.85f), CircleShape)
            )
            Text(
                text = label,
                color = TextPrimary.copy(alpha = 0.82f),
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

@Composable
private fun localizedSign(sign: ZodiacSign): String = stringResource(
    when (sign) {
        ZodiacSign.Aries -> R.string.sign_aries
        ZodiacSign.Taurus -> R.string.sign_taurus
        ZodiacSign.Gemini -> R.string.sign_gemini
        ZodiacSign.Cancer -> R.string.sign_cancer
        ZodiacSign.Leo -> R.string.sign_leo
        ZodiacSign.Virgo -> R.string.sign_virgo
        ZodiacSign.Libra -> R.string.sign_libra
        ZodiacSign.Scorpio -> R.string.sign_scorpio
        ZodiacSign.Sagittarius -> R.string.sign_sagittarius
        ZodiacSign.Capricorn -> R.string.sign_capricorn
        ZodiacSign.Aquarius -> R.string.sign_aquarius
        ZodiacSign.Pisces -> R.string.sign_pisces
    }
)
