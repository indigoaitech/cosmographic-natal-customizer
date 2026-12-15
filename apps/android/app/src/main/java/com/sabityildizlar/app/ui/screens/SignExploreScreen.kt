package com.sabityildizlar.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.sabityildizlar.app.ui.theme.CardSurface
import com.sabityildizlar.app.ui.theme.NeonCyan
import com.sabityildizlar.app.ui.theme.SpaceBrush
import com.sabityildizlar.app.ui.theme.TextMuted
import com.sabityildizlar.app.ui.theme.TextPrimary


@Composable
private fun localizedSign(sign: ZodiacSign): String {
    val lang = androidx.compose.ui.platform.LocalConfiguration.current.locales[0]?.language ?: "tr"
    return if (lang == "en") sign.englishName else sign.turkishName
}

@Composable
fun SignExploreScreen(
    listDef: LearningListDef?,
    counts: Map<ZodiacSign, Int>,
    starsFor: (ZodiacSign) -> List<LearningItem>,
    nakshatras: List<LearningItem>,
    epochNote: String,
    onOpenItem: (String) -> Unit,
    onBack: () -> Unit
) {
    val isNak = listDef?.contentType == ContentType.nakshatra || listDef?.contentType == ContentType.comparative
    var selected by remember { mutableStateOf<ZodiacSign?>(null) }
    var showNaks by remember { mutableStateOf(listDef?.contentType == ContentType.nakshatra) }

    Column(modifier = Modifier.fillMaxSize().background(SpaceBrush).padding(16.dp)) {
        TextButton(onClick = {
            when {
                selected != null -> selected = null
                showNaks && listDef?.contentType == ContentType.comparative -> showNaks = false
                else -> onBack()
            }
        }) { Text(stringResource(R.string.back), color = NeonCyan) }

        if (listDef?.contentType == ContentType.nakshatra || showNaks) {
            Text(stringResource(R.string.nakshatra_order), color = TextPrimary)
            Text(stringResource(R.string.nakshatra_hint) + " " + epochNote, color = TextMuted, modifier = Modifier.padding(vertical = 8.dp))
            if (nakshatras.isEmpty()) {
                InfoBanner(stringResource(R.string.no_nakshatras))
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                    items(nakshatras, key = { it.id }) { StarCard(item = it, onClick = { onOpenItem(it.id) }) }
                }
            }
        } else if (selected == null) {
            Text(stringResource(R.string.explore_signs), color = TextPrimary)
            Text(stringResource(R.string.explore_signs_hint) + " " + epochNote, color = TextMuted, modifier = Modifier.padding(vertical = 8.dp))
            if (listDef?.contentType == ContentType.comparative) {
                Text(
                    text = stringResource(R.string.show_nakshatras_comparative),
                    color = TextPrimary,
                    modifier = Modifier.fillMaxWidth().background(CardSurface, RoundedCornerShape(14.dp)).clickable { showNaks = true }.padding(16.dp)
                )
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                items(ZodiacSign.entries) { sign ->
                    val count = counts[sign] ?: 0
                    Text(
                        text = stringResource(R.string.sign_star_count, localizedSign(sign), count),
                        color = TextPrimary,
                        modifier = Modifier.fillMaxWidth().background(CardSurface, RoundedCornerShape(14.dp)).clickable { selected = sign }.padding(16.dp)
                    )
                }
            }
        } else {
            val sign = selected!!
            val stars = starsFor(sign)
            Text(stringResource(R.string.sign_star_count, localizedSign(sign), stars.size), color = TextPrimary)
            Text(epochNote, color = TextMuted, modifier = Modifier.padding(vertical = 8.dp))
            if (stars.isEmpty()) {
                InfoBanner(stringResource(R.string.no_stars_in_sign) + " epoch=${listDef?.defaultEpoch ?: "?"}, system=${listDef?.zodiacSystem ?: "?"}.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                    items(stars, key = { it.id }) { StarCard(item = it, onClick = { onOpenItem(it.id) }) }
                }
            }
        }
    }
}
