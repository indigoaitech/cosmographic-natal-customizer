package com.sabityildizlar.app.ui.screens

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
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
    onDismissTips: () -> Unit,
    onShowTips: () -> Unit,
    onOpenItem: (String) -> Unit,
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
            Text(
                text = "Sabit Yıldızlar",
                color = TextPrimary,
                modifier = Modifier.semantics { heading() },
                style = androidx.compose.material3.MaterialTheme.typography.displayLarge
            )
            Text("Sürüm 2 · çevrimdışı öğrenme", color = NeonCyan, modifier = Modifier.padding(top = 6.dp))
        }

        item {
            Text("Öğrenme listem", color = TextPrimary, style = androidx.compose.material3.MaterialTheme.typography.titleLarge)
            Text("Seçim cihazda saklanır; günlük kart ve katalog buna göre güncellenir.", color = TextMuted, modifier = Modifier.padding(top = 4.dp, bottom = 8.dp))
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
                Text(selected.nameTr + " · $itemCount kayıt", color = NeonMint, modifier = Modifier.padding(top = 8.dp))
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
                    Text("Nasıl kullanılır?", color = NeonCyan)
                    tips.forEach { tip ->
                        Text("• $tip", color = TextPrimary, modifier = Modifier.padding(top = 4.dp))
                    }
                    TextButton(onClick = onDismissTips) { Text("Kapat", color = NeonMint) }
                }
            }
        }

        item {
            SectionTitle("1 · Günün Öğrenme Kartı")
            Text(
                "Bugünün öğrenme kartları — yerel tarih + seçili listeye göre tutarlı eğitim seçimi. Transit etkinliği iddiası yoktur.",
                color = TextMuted
            )
        }

        item {
            if (transit == null) {
                InfoBanner("Güncel transit sağlayıcısı yok. Bu alan örnek veriyle doldurulmaz.")
            } else {
                Text("Güncel transit (öğrenme kartından ayrı): ${transit.summary}", color = NeonCyan)
            }
        }

        if (dailyCards.isEmpty()) {
            item { InfoBanner("Bu listede bugün için uygun öğrenme kartı yok veya kaynak bekleniyor.") }
        } else {
            items(dailyCards, key = { it.id }) { item ->
                StarCard(item = item, badge = "Bugünün öğrenme kartı", onClick = { onOpenItem(item.id) })
            }
        }

        item {
            SectionTitle("2 · Burçlara / Nakşatralara göre keşfet")
            Text(
                "Batı listelerinde Koç→Balık burç akışı; Vedik modda nakşatra sırası kullanılır.",
                color = TextMuted
            )
            Spacer(Modifier.height(8.dp))
            PrimaryAction("Keşfet", onExplore)
        }

        item {
            SectionTitle("3 · Rastgele aç")
            Text("Seçili listeden rastgele kart.", color = TextMuted)
            Spacer(Modifier.height(8.dp))
            PrimaryAction("Rastgele yıldız / nakşatra aç", onRandom, mint = true)
        }

        item {
            OutlinedButton(onClick = onCatalog, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonViolet)) {
                Text("Katalog / arama")
            }
            OutlinedButton(onClick = onFavorites, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan)) {
                Text("Favoriler / Öğrendiklerim")
            }
            OutlinedButton(onClick = onAbout, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonMint)) {
                Text("Sabit Yıldızlar Hakkında")
            }
            OutlinedButton(onClick = onShowTips, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = TextMuted)) {
                Text("Yardım / Nasıl kullanılır?")
            }
            OutlinedButton(onClick = onSettings, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = TextMuted)) {
                Text("Ayarlar")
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
