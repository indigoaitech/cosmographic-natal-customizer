package com.sabityildizlar.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sabityildizlar.app.R
import com.sabityildizlar.app.domain.ContentType
import com.sabityildizlar.app.domain.LearningItem
import com.sabityildizlar.app.domain.LearningListDef
import com.sabityildizlar.app.domain.ZodiacSign
import com.sabityildizlar.app.ui.components.StarCard
import com.sabityildizlar.app.ui.theme.NeonCyan
import com.sabityildizlar.app.ui.theme.NeonViolet
import com.sabityildizlar.app.ui.theme.SpaceBrush
import com.sabityildizlar.app.ui.theme.TextMuted
import com.sabityildizlar.app.ui.theme.TextPrimary


@Composable
private fun localizedSign(sign: ZodiacSign): String {
    val lang = androidx.compose.ui.platform.LocalConfiguration.current.locales[0]?.language ?: "tr"
    return if (lang == "en") sign.englishName else sign.turkishName
}

@Composable
fun CatalogScreen(
    listDef: LearningListDef?,
    counts: Map<ZodiacSign, Int>,
    queryProvider: (String, ZodiacSign?, Boolean) -> List<LearningItem>,
    onOpenItem: (String) -> Unit,
    onBack: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var signFilter by remember { mutableStateOf<ZodiacSign?>(null) }
    var sortByName by remember { mutableStateOf(false) }
    val items = queryProvider(query, signFilter, sortByName)
    val isNak = listDef?.contentType == ContentType.nakshatra
    val isComp = listDef?.contentType == ContentType.comparative

    Column(modifier = Modifier.fillMaxSize().background(SpaceBrush).padding(16.dp)) {
        TextButton(onClick = onBack) { Text(stringResource(R.string.back_home), color = NeonCyan) }
        Text("Katalog — ${listDef?.nameTr ?: "liste"}", color = TextPrimary)
        Text(listDef?.claimNote ?: "", color = TextMuted, modifier = Modifier.padding(top = 4.dp, bottom = 8.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.search_label)) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NeonViolet,
                unfocusedBorderColor = NeonViolet.copy(alpha = 0.4f),
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                cursorColor = NeonCyan
            )
        )
        Row(modifier = Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = sortByName,
                onClick = { sortByName = !sortByName },
                label = { Text(stringResource(R.string.sort_by_name)) },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NeonViolet.copy(alpha = 0.3f), labelColor = TextPrimary)
            )
        }
        if (!isNak) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), contentPadding = PaddingValues(bottom = 8.dp)) {
                item {
                    FilterChip(
                        selected = signFilter == null,
                        onClick = { signFilter = null },
                        label = { Text(stringResource(R.string.all)) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NeonCyan.copy(alpha = 0.25f), labelColor = TextPrimary)
                    )
                }
                items(ZodiacSign.entries) { sign ->
                    FilterChip(
                        selected = signFilter == sign,
                        onClick = { signFilter = if (signFilter == sign) null else sign },
                        label = { Text("${localizedSign(sign)} (${counts[sign] ?: 0})") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NeonViolet.copy(alpha = 0.35f), labelColor = TextPrimary)
                    )
                }
            }
        }

        if (items.isEmpty()) {
            InfoBanner(stringResource(R.string.empty_list) + " " + (listDef?.description ?: ""))
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (isNak || isComp) {
                    val naks = items.filter { it.contentType == ContentType.nakshatra }
                    val stars = items.filter { it.contentType == ContentType.fixed_star }
                    if (stars.isNotEmpty()) {
                        item { Text(stringResource(R.string.fixed_stars), color = NeonCyan) }
                        items(stars, key = { it.id }) { StarCard(item = it, onClick = { onOpenItem(it.id) }) }
                    }
                    if (naks.isNotEmpty()) {
                        item { Text(stringResource(R.string.nakshatras_label), color = NeonCyan) }
                        items(naks, key = { it.id }) { StarCard(item = it, onClick = { onOpenItem(it.id) }) }
                    }
                } else if (signFilter == null && query.isBlank() && !sortByName) {
                    ZodiacSign.entries.forEach { sign ->
                        val group = items.filter { it.sign == sign }
                        if (group.isNotEmpty()) {
                            item { Text(stringResource(R.string.sign_star_count, localizedSign(sign), group.size), color = NeonCyan, modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)) }
                            items(group, key = { it.id }) { StarCard(item = it, onClick = { onOpenItem(it.id) }) }
                        } else {
                            item { Text(stringResource(R.string.sign_zero, localizedSign(sign)), color = TextMuted, modifier = Modifier.padding(vertical = 4.dp)) }
                        }
                    }
                } else {
                    items(items, key = { it.id }) { StarCard(item = it, onClick = { onOpenItem(it.id) }) }
                }
            }
        }
    }
}
