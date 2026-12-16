package com.sabityildizlar.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sabityildizlar.app.R
import com.sabityildizlar.app.domain.LearningItem
import com.sabityildizlar.app.domain.LearningListDef
import com.sabityildizlar.app.transit.TransitSnapshot
import com.sabityildizlar.app.ui.components.StarCard
import com.sabityildizlar.app.ui.theme.NeonCyan
import com.sabityildizlar.app.ui.theme.NeonMint
import com.sabityildizlar.app.ui.theme.NeonViolet
import com.sabityildizlar.app.ui.theme.SpaceBrush
import com.sabityildizlar.app.ui.theme.TextMuted
import com.sabityildizlar.app.ui.theme.TextPrimary
import com.sabityildizlar.app.ui.theme.WarningAmber

@Composable
fun HomeScreen(
    lists: List<LearningListDef>,
    selectedListId: String,
    onSelectList: (String) -> Unit,
    listBanner: String?,
    dailyCards: List<LearningItem>,
    transit: TransitSnapshot?,
    itemCount: Int,
    showTips: Boolean,
    tips: List<String>,
    lastCardId: String? = null,
    onResumeLast: (() -> Unit)? = null,
    onDismissTips: () -> Unit,
    onShowTips: () -> Unit,
    onOpenItem: (String) -> Unit,
    onBrowseCards: () -> Unit,
    onExplore: () -> Unit,
    onRandom: () -> Unit,
    onCatalog: () -> Unit,
    onFavorites: () -> Unit,
    onAbout: () -> Unit,
    onSettings: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(SpaceBrush),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(R.drawable.ic_app_logo),
                    contentDescription = null,
                    modifier = Modifier.size(48.dp).padding(end = 12.dp)
                )
                Column {
                    Text(
                        text = stringResource(R.string.app_name),
                        color = TextPrimary,
                        modifier = Modifier.semantics { heading() },
                        style = androidx.compose.material3.MaterialTheme.typography.displayLarge.copy(
                            fontSize = 28.sp,
                            lineHeight = 32.sp
                        )
                    )
                    Text(stringResource(R.string.version_offline), color = NeonCyan, modifier = Modifier.padding(top = 6.dp))
                }
            }
        }

        item {
            PrimaryAction(stringResource(R.string.browse_cards), onBrowseCards)
            Text(
                stringResource(R.string.browse_cards_hint),
                color = TextMuted,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        if (lastCardId != null && onResumeLast != null) {
            item {
                OutlinedButton(
                    onClick = onResumeLast,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan)
                ) {
                    Text(stringResource(R.string.resume_last_card))
                }
            }
        }

        item {
            Text(stringResource(R.string.learning_list), color = TextPrimary, style = androidx.compose.material3.MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.learning_list_hint), color = TextMuted, modifier = Modifier.padding(top = 4.dp, bottom = 8.dp))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                lists.forEach { list ->
                    FilterChip(
                        selected = selectedListId == list.id,
                        onClick = { onSelectList(list.id) },
                        label = { Text(list.shortLabel) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonViolet.copy(alpha = 0.35f),
                            labelColor = TextPrimary
                        )
                    )
                }
            }
            val selected = lists.find { it.id == selectedListId }
            if (selected != null) {
                Text(stringResource(R.string.records_count_named, selected.nameTr, itemCount), color = NeonMint, modifier = Modifier.padding(top = 8.dp))
                Text(selected.description, color = TextMuted, modifier = Modifier.padding(top = 4.dp))
            }
            listBanner?.let { InfoBanner(it) }
        }

        if (showTips) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NeonCyan.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Text(stringResource(R.string.howto_title), color = NeonCyan)
                    tips.forEach { tip ->
                        Text("• $tip", color = TextPrimary, modifier = Modifier.padding(top = 4.dp))
                    }
                    TextButton(onClick = onDismissTips) { Text(stringResource(R.string.dismiss), color = NeonMint) }
                }
            }
        }

        item {
            SectionTitle(stringResource(R.string.daily_section))
            Text(
                stringResource(R.string.daily_hint),
                color = TextMuted
            )
        }

        item {
            if (transit == null) {
                InfoBanner(stringResource(R.string.no_transit))
            } else {
                Text("Güncel transit (öğrenme kartından ayrı): ${transit.summary}", color = NeonCyan)
            }
        }

        if (dailyCards.isEmpty()) {
            item { InfoBanner(stringResource(R.string.no_daily_cards)) }
        } else {
            items(dailyCards, key = { it.id }) { item ->
                StarCard(item = item, badge = stringResource(R.string.daily_badge), onClick = { onOpenItem(item.id) })
            }
        }

        item {
            SectionTitle(stringResource(R.string.explore_section))
            Text(
                stringResource(R.string.explore_hint),
                color = TextMuted
            )
            Spacer(Modifier.height(8.dp))
            PrimaryAction(stringResource(R.string.explore_action), onExplore)
        }

        item {
            SectionTitle(stringResource(R.string.random_section))
            Text(stringResource(R.string.random_hint), color = TextMuted)
            Spacer(Modifier.height(8.dp))
            PrimaryAction(stringResource(R.string.random_action), onRandom, mint = true)
        }

        item {
            OutlinedButton(onClick = onCatalog, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonViolet)) {
                Text(stringResource(R.string.catalog_search))
            }
            OutlinedButton(onClick = onFavorites, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan)) {
                Text(stringResource(R.string.favorites_learned))
            }
            OutlinedButton(onClick = onAbout, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonMint)) {
                Text(stringResource(R.string.about))
            }
            OutlinedButton(onClick = onShowTips, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = TextMuted)) {
                Text(stringResource(R.string.help_howto))
            }
            OutlinedButton(onClick = onSettings, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = TextMuted)) {
                Text(stringResource(R.string.settings))
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        color = TextPrimary,
        style = androidx.compose.material3.MaterialTheme.typography.headlineMedium,
        modifier = Modifier.padding(top = 8.dp).semantics { heading() }
    )
}

@Composable
private fun PrimaryAction(label: String, onClick: () -> Unit, mint: Boolean = false) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (mint) NeonMint.copy(alpha = 0.25f) else NeonViolet.copy(alpha = 0.35f),
            contentColor = TextPrimary
        )
    ) { Text(label) }
}

@Composable
fun InfoBanner(text: String) {
    Text(
        text = text,
        color = WarningAmber,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .background(WarningAmber.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
            .padding(12.dp)
    )
}
