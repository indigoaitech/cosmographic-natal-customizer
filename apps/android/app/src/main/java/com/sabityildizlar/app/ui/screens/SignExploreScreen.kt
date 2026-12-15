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
import com.sabityildizlar.app.domain.ResolvedStar
import com.sabityildizlar.app.domain.ZodiacSign
import com.sabityildizlar.app.ui.components.StarCard
import com.sabityildizlar.app.ui.theme.CardSurface
import com.sabityildizlar.app.ui.theme.NeonCyan
import com.sabityildizlar.app.ui.theme.SpaceBrush
import com.sabityildizlar.app.ui.theme.TextMuted
import com.sabityildizlar.app.ui.theme.TextPrimary

@Composable
fun SignExploreScreen(
    counts: Map<ZodiacSign, Int>,
    starsFor: (ZodiacSign) -> List<ResolvedStar>,
    onOpenStar: (String) -> Unit,
    onBack: () -> Unit
) {
    var selected by remember { mutableStateOf<ZodiacSign?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceBrush)
            .padding(16.dp)
    ) {
        TextButton(onClick = {
            if (selected != null) selected = null else onBack()
        }) {
            Text(if (selected == null) "← Ana ekran" else "← Burçlar", color = NeonCyan)
        }

        if (selected == null) {
            Text("Burçlara göre keşfet", color = TextPrimary)
            Text(
                "Koç’tan Balık’a. Sayılar karma astroloji çekirdek setine göredir.",
                color = TextMuted,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ZodiacSign.entries) { sign ->
                    val count = counts[sign] ?: 0
                    Text(
                        text = "${sign.turkishName} · $count yıldız",
                        color = TextPrimary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CardSurface, RoundedCornerShape(14.dp))
                            .clickable { selected = sign }
                            .padding(16.dp)
                    )
                }
            }
        } else {
            val sign = selected!!
            val stars = starsFor(sign)
            Text("${sign.turkishName} · ${stars.size} yıldız", color = TextPrimary)
            Text(
                "Boylam, varsayılan tropikal sistem ve referans epoch’a göredir; tarihsiz sabit değildir.",
                color = TextMuted,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            if (stars.isEmpty()) {
                InfoBanner("Bu burçta çekirdek sette yıldız yok veya konum doğrulanmamış.")
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(stars, key = { it.record.id }) { star ->
                        StarCard(star = star, onClick = { onOpenStar(star.record.id) })
                    }
                }
            }
        }
    }
}
