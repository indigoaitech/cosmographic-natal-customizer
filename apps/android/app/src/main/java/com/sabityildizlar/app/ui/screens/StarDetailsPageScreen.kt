package com.sabityildizlar.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.sabityildizlar.app.R
import com.sabityildizlar.app.data.WikipediaPageSummary
import com.sabityildizlar.app.domain.ContentType
import com.sabityildizlar.app.domain.LearningItem
import com.sabityildizlar.app.ui.components.ConstellationBand
import com.sabityildizlar.app.ui.components.CosmographicStarSeal
import com.sabityildizlar.app.ui.components.ZodiacStyle
import com.sabityildizlar.app.ui.theme.CosmoGold
import com.sabityildizlar.app.ui.theme.NeonCyan
import com.sabityildizlar.app.ui.theme.NeonMint
import com.sabityildizlar.app.ui.theme.NeonViolet
import com.sabityildizlar.app.ui.theme.SpaceBrush
import com.sabityildizlar.app.ui.theme.TextMuted
import com.sabityildizlar.app.ui.theme.TextPrimary
import com.sabityildizlar.app.ui.theme.WarningAmber

/** Full data page opened from the card face (interpretation, sources, audio, links). */
@Composable
fun StarDetailsPageScreen(
    item: LearningItem?,
    isFavorite: Boolean,
    isLearned: Boolean,
    isSpeaking: Boolean,
    ttsMessage: String?,
    wikipedia: WikipediaPageSummary? = null,
    onToggleFavorite: () -> Unit,
    onToggleLearned: () -> Unit,
    onListen: () -> Unit,
    onStop: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    BackHandler {
        onStop()
        onBack()
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceBrush)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp)
    ) {
        TextButton(onClick = { onStop(); onBack() }) {
            Text(stringResource(R.string.back_to_card), color = NeonCyan)
        }
        if (item == null) {
            InfoBanner(stringResource(R.string.item_missing))
            return
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!item.inCurrentList) InfoBanner(stringResource(R.string.not_in_list))

            val sigil = ZodiacStyle.natureSigil(item.natureText, item.symbol)
            val nameColor = ZodiacStyle.nameColor(item.sign)
            if (item.contentType == ContentType.fixed_star) {
                CosmographicStarSeal(
                    item = item,
                    sealSize = 96.dp,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(bottom = 4.dp)
                )
            }
            ConstellationBand(
                sign = item.sign,
                accent = nameColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            )
            Text(
                "$sigil  ${item.nameTr}",
                color = nameColor,
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.semantics { heading() }
            )
            Text(item.nameAlt, color = NeonCyan)
            Text(
                when (item.contentType) {
                    ContentType.fixed_star -> stringResource(R.string.content_fixed_star)
                    ContentType.nakshatra -> stringResource(R.string.content_nakshatra)
                    ContentType.comparative -> stringResource(R.string.content_comparative)
                },
                color = NeonMint
            )
            if (item.alternateNames.isNotEmpty()) {
                Text(stringResource(R.string.alt_names, item.alternateNames.joinToString(", ")), color = TextMuted)
            }
            item.bayerFlamsteed?.let { Text(stringResource(R.string.bayer, it), color = TextMuted) }
            Text(item.positionLabel, color = TextPrimary)
            item.coordinateSystem?.let { Text(it, color = TextMuted) }
            item.secondaryLabel?.let { Text(it, color = TextMuted) }
            ZodiacStyle.element(item.sign)?.let {
                Text(stringResource(it.labelRes), color = CosmoGold)
            }
            item.coreReason?.let { Text(stringResource(R.string.core_reason, it), color = NeonViolet) }
            Text(
                stringResource(R.string.tradition_label, item.tradition ?: stringResource(R.string.unverified)),
                color = NeonMint
            )
            Text(
                item.symbol?.let { "Symbol: $it" }
                    ?: (item.symbolNote ?: stringResource(R.string.symbol_unverified)),
                color = TextMuted
            )

            DetailBlock(
                stringResource(R.string.short_intro),
                item.interpretation
                    ?: (stringResource(R.string.source_pending) + " / " + stringResource(R.string.unverified))
            )
            // v4.6: no "Yorum notu" / interpretation-note disclaimer block on every open.
            wikipedia?.let { wiki ->
                DetailBlock(stringResource(R.string.wikipedia_section), wiki.extract)
                Text(
                    stringResource(R.string.wikipedia_source, wiki.title),
                    color = TextMuted,
                    modifier = Modifier.padding(top = 2.dp)
                )
                TextButton(onClick = {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(wiki.url)))
                }) {
                    Text(wiki.url, color = NeonMint)
                }
            }
            item.interpretationDifferences?.let { DetailBlock(stringResource(R.string.interp_diff), it) }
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
                Text(stringResource(R.string.more_info), color = NeonCyan)
                Text(stringResource(R.string.external_links_offline), color = TextMuted)
                links.forEach { link ->
                    TextButton(onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link.url)))
                    }) { Text(link.label, color = NeonMint) }
                }
            }

            ttsMessage?.let { Text(it, color = WarningAmber, modifier = Modifier.padding(top = 4.dp)) }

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
            Button(
                onClick = { if (isSpeaking) onStop() else onListen() },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonCyan.copy(alpha = 0.25f),
                    contentColor = TextPrimary
                )
            ) {
                Text(if (isSpeaking) stringResource(R.string.stop) else stringResource(R.string.listen))
            }
            Spacer(modifier = Modifier.height(24.dp))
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
