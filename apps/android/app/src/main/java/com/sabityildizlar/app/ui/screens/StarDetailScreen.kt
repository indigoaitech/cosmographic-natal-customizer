package com.sabityildizlar.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sabityildizlar.app.R
import com.sabityildizlar.app.domain.ContentType
import com.sabityildizlar.app.domain.LearningItem
import com.sabityildizlar.app.ui.components.CardBackground
import com.sabityildizlar.app.ui.components.ZodiacStyle
import com.sabityildizlar.app.ui.theme.CosmoGold
import com.sabityildizlar.app.ui.theme.NeonCyan
import com.sabityildizlar.app.ui.theme.NeonMint
import com.sabityildizlar.app.ui.theme.NeonViolet
import com.sabityildizlar.app.ui.theme.TextMuted
import com.sabityildizlar.app.ui.theme.TextPrimary
import com.sabityildizlar.app.ui.theme.WarningAmber
import kotlin.math.abs

@Composable
fun StarDetailScreen(
    item: LearningItem?,
    isFavorite: Boolean,
    isLearned: Boolean,
    isSpeaking: Boolean,
    ttsMessage: String?,
    randomMode: Boolean = false,
    onToggleFavorite: () -> Unit,
    onToggleLearned: () -> Unit,
    onListen: () -> Unit,
    onStop: () -> Unit,
    onNextStar: (() -> Unit)? = null,
    onPrevStar: (() -> Unit)? = null,
    onNextSign: (() -> Unit)? = null,
    onPrevSign: (() -> Unit)? = null,
    onRandomTap: (() -> Unit)? = null,
    onRandomBack: (() -> Unit)? = null,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var showDetails by remember(item?.id) { mutableStateOf(false) }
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
                                // Only left→right returns to previous random card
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
                    Modifier.clickable { onRandomTap() }
                } else Modifier
            )
    ) {
        CardBackground(starId = item?.id?.takeIf { item.contentType == ContentType.fixed_star })

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = { onStop(); onBack() }) {
                    Text(stringResource(R.string.back), color = NeonCyan)
                }
                Text(
                    stringResource(R.string.swipe_hint),
                    color = TextMuted,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.weight(1f).padding(start = 8.dp),
                    textAlign = TextAlign.End
                )
            }

            if (item == null) {
                InfoBanner(stringResource(R.string.item_missing))
                return@Column
            }

            if (!item.inCurrentList) {
                InfoBanner(stringResource(R.string.not_in_list))
            }

            Spacer(modifier = Modifier.weight(0.18f))

            // Hero name block
            val sigil = ZodiacStyle.natureSigil(item.natureText, item.symbol)
            val glyph = ZodiacStyle.glyph(item.sign)
            val element = ZodiacStyle.element(item.sign)

            Text(
                text = sigil,
                color = CosmoGold,
                fontSize = 42.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Text(
                text = item.nameTr,
                color = TextPrimary,
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 40.sp, lineHeight = 46.sp),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { heading() }
            )
            Text(
                text = item.nameAlt,
                color = NeonCyan,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(glyph, color = CosmoGold, fontSize = 34.sp)
                Column(modifier = Modifier.padding(start = 12.dp)) {
                    Text(
                        item.sign?.let { localizedSign(it) } ?: stringResource(R.string.unplaced_sign),
                        color = TextPrimary,
                        style = MaterialTheme.typography.titleMedium
                    )
                    element?.let {
                        Text(stringResource(it.labelRes), color = NeonMint)
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0x66121A33), RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(stringResource(R.string.card_basic_info), color = NeonCyan)
                Text(
                    when (item.contentType) {
                        ContentType.fixed_star -> stringResource(R.string.content_fixed_star)
                        ContentType.nakshatra -> stringResource(R.string.content_nakshatra)
                        ContentType.comparative -> stringResource(R.string.content_comparative)
                    },
                    color = NeonMint
                )
                Text(item.positionLabel, color = TextPrimary)
                item.secondaryLabel?.let { Text(it, color = TextMuted) }
                item.bayerFlamsteed?.let {
                    Text(stringResource(R.string.bayer, it), color = TextMuted)
                }
                Text(
                    stringResource(R.string.sigil_label) + ": " +
                        (item.symbol ?: item.natureText ?: stringResource(R.string.symbol_unverified)),
                    color = TextMuted
                )
                val blurb = item.interpretation
                    ?: item.interpretationNote
                    ?: stringResource(R.string.content_unverified_short)
                Text(
                    blurb.take(220) + if (blurb.length > 220) "…" else "",
                    color = TextPrimary,
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            TextButton(onClick = { showDetails = !showDetails }) {
                Text(
                    if (showDetails) stringResource(R.string.dismiss) else stringResource(R.string.more_info),
                    color = CosmoGold
                )
            }

            AnimatedVisibility(visible = showDetails) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DetailBlock(
                        stringResource(R.string.short_intro),
                        item.interpretation
                            ?: (stringResource(R.string.source_pending) + " / " + stringResource(R.string.unverified))
                    )
                    DetailBlock(
                        stringResource(R.string.interp_note),
                        listOfNotNull(item.interpretationNote, stringResource(R.string.interp_symbolic))
                            .joinToString(" ")
                    )
                    item.interpretationDifferences?.let {
                        DetailBlock(stringResource(R.string.interp_diff), it)
                    }
                    if (item.contentType == ContentType.fixed_star) {
                        DetailBlock(
                            stringResource(R.string.nature_label),
                            item.natureText ?: stringResource(R.string.source_pending)
                        )
                    }
                    if (item.keywords.isNotEmpty()) {
                        DetailBlock(stringResource(R.string.keywords), item.keywords.joinToString(" · "))
                    }
                    DetailBlock(
                        stringResource(R.string.mythology),
                        item.mythology ?: stringResource(R.string.unverified)
                    )
                    DetailBlock(
                        stringResource(R.string.sources),
                        if (item.sources.isEmpty()) stringResource(R.string.source_pending)
                        else item.sources.joinToString("\n") { src ->
                            buildString {
                                append("• ${src.title}")
                                src.tradition?.let { append(" [$it]") }
                                src.notes?.let { append(" — $it") }
                            }
                        }
                    )
                    DetailBlock(stringResource(R.string.data_confidence), item.dataConfidence)
                    Text(
                        stringResource(
                            R.string.verification_line,
                            item.verificationStatus.toString(),
                            item.lastUpdated ?: "—"
                        ),
                        color = TextMuted
                    )
                    val links = buildList {
                        addAll(item.externalLinks)
                        item.sources.mapNotNull { s ->
                            s.url?.let { url -> com.sabityildizlar.app.domain.ExternalLink(s.title, url) }
                        }.forEach { add(it) }
                    }.distinctBy { it.url }
                    if (links.isNotEmpty()) {
                        Text(stringResource(R.string.external_links_offline), color = TextMuted)
                        links.forEach { link ->
                            TextButton(onClick = {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link.url)))
                            }) { Text(link.label, color = NeonMint) }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(0.08f))

            ttsMessage?.let { Text(it, color = WarningAmber, modifier = Modifier.padding(bottom = 4.dp)) }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = isLearned,
                    onClick = onToggleLearned,
                    label = {
                        Text(
                            if (isLearned) stringResource(R.string.mark_learned_done)
                            else stringResource(R.string.mark_learned)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonMint.copy(alpha = 0.3f),
                        labelColor = TextPrimary
                    )
                )
                FilterChip(
                    selected = isFavorite,
                    onClick = onToggleFavorite,
                    label = {
                        Text(
                            if (isFavorite) stringResource(R.string.favorite_done)
                            else stringResource(R.string.favorite)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonViolet.copy(alpha = 0.3f),
                        labelColor = TextPrimary
                    )
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 8.dp)
            ) {
                Button(
                    onClick = { if (isSpeaking) onStop() else onListen() },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonCyan.copy(alpha = 0.25f),
                        contentColor = TextPrimary
                    )
                ) {
                    Text(if (isSpeaking) stringResource(R.string.stop) else stringResource(R.string.listen))
                }
                if (randomMode && onRandomTap != null) {
                    Button(
                        onClick = { onStop(); onRandomTap() },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CosmoGold.copy(alpha = 0.28f),
                            contentColor = TextPrimary
                        )
                    ) {
                        Text(stringResource(R.string.another_star))
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailBlock(title: String, body: String) {
    Column {
        Text(title, color = NeonCyan)
        Text(body, color = TextPrimary, modifier = Modifier.padding(top = 2.dp))
    }
}

@Composable
private fun localizedSign(sign: com.sabityildizlar.app.domain.ZodiacSign): String {
    return stringResource(
        when (sign) {
            com.sabityildizlar.app.domain.ZodiacSign.Aries -> R.string.sign_aries
            com.sabityildizlar.app.domain.ZodiacSign.Taurus -> R.string.sign_taurus
            com.sabityildizlar.app.domain.ZodiacSign.Gemini -> R.string.sign_gemini
            com.sabityildizlar.app.domain.ZodiacSign.Cancer -> R.string.sign_cancer
            com.sabityildizlar.app.domain.ZodiacSign.Leo -> R.string.sign_leo
            com.sabityildizlar.app.domain.ZodiacSign.Virgo -> R.string.sign_virgo
            com.sabityildizlar.app.domain.ZodiacSign.Libra -> R.string.sign_libra
            com.sabityildizlar.app.domain.ZodiacSign.Scorpio -> R.string.sign_scorpio
            com.sabityildizlar.app.domain.ZodiacSign.Sagittarius -> R.string.sign_sagittarius
            com.sabityildizlar.app.domain.ZodiacSign.Capricorn -> R.string.sign_capricorn
            com.sabityildizlar.app.domain.ZodiacSign.Aquarius -> R.string.sign_aquarius
            com.sabityildizlar.app.domain.ZodiacSign.Pisces -> R.string.sign_pisces
        }
    )
}
