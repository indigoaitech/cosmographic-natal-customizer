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
import androidx.compose.ui.unit.dp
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
        }) { Text("← Geri", color = NeonCyan) }

        if (listDef?.contentType == ContentType.nakshatra || showNaks) {
            Text("Nakşatra sırası", color = TextPrimary)
            Text("Bunlar ay konaklarıdır; 27 tekil sabit yıldız değildir. " + epochNote, color = TextMuted, modifier = Modifier.padding(vertical = 8.dp))
            if (nakshatras.isEmpty()) {
                InfoBanner("Bu listede nakşatra yok.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                    items(nakshatras, key = { it.id }) { StarCard(item = it, onClick = { onOpenItem(it.id) }) }
                }
            }
        } else if (selected == null) {
            Text("Burçlara göre keşfet", color = TextPrimary)
            Text("Koç’tan Balık’a. " + epochNote, color = TextMuted, modifier = Modifier.padding(vertical = 8.dp))
            if (listDef?.contentType == ContentType.comparative) {
                Text(
                    text = "Nakşatraları göster (karşılaştırmalı)",
                    color = TextPrimary,
                    modifier = Modifier.fillMaxWidth().background(CardSurface, RoundedCornerShape(14.dp)).clickable { showNaks = true }.padding(16.dp)
                )
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                items(ZodiacSign.entries) { sign ->
                    val count = counts[sign] ?: 0
                    Text(
                        text = "${sign.turkishName} · $count yıldız",
                        color = TextPrimary,
                        modifier = Modifier.fillMaxWidth().background(CardSurface, RoundedCornerShape(14.dp)).clickable { selected = sign }.padding(16.dp)
                    )
                }
            }
        } else {
            val sign = selected!!
            val stars = starsFor(sign)
            Text("${sign.turkishName} · ${stars.size} yıldız", color = TextPrimary)
            Text(epochNote, color = TextMuted, modifier = Modifier.padding(vertical = 8.dp))
            if (stars.isEmpty()) {
                InfoBanner("Bu listede bu burç için eşleşen yıldız yok. Yanlış burca taşınmaz; kaynak/epoch: ${listDef?.defaultEpoch ?: "?"}, sistem: ${listDef?.zodiacSystem ?: "?"}.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                    items(stars, key = { it.id }) { StarCard(item = it, onClick = { onOpenItem(it.id) }) }
                }
            }
        }
    }
}
