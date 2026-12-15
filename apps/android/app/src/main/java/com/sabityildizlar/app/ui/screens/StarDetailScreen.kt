package com.sabityildizlar.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.sabityildizlar.app.domain.ContentType
import com.sabityildizlar.app.domain.LearningItem
import com.sabityildizlar.app.ui.components.StarMapCanvas
import com.sabityildizlar.app.ui.theme.NeonCyan
import com.sabityildizlar.app.ui.theme.NeonMint
import com.sabityildizlar.app.ui.theme.NeonViolet
import com.sabityildizlar.app.ui.theme.SpaceBrush
import com.sabityildizlar.app.ui.theme.TextMuted
import com.sabityildizlar.app.ui.theme.TextPrimary
import com.sabityildizlar.app.ui.theme.WarningAmber

@Composable
fun StarDetailScreen(
    item: LearningItem?,
    isFavorite: Boolean,
    isLearned: Boolean,
    isSpeaking: Boolean,
    ttsMessage: String?,
    onToggleFavorite: () -> Unit,
    onToggleLearned: () -> Unit,
    onListen: () -> Unit,
    onStop: () -> Unit,
    onAnotherRandom: (() -> Unit)? = null,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    Column(modifier = Modifier.fillMaxSize().background(SpaceBrush).padding(16.dp)) {
        TextButton(onClick = { onStop(); onBack() }) { Text("← Geri", color = NeonCyan) }
        if (item == null) {
            InfoBanner("Kayıt bulunamadı veya içerik yüklenemedi.")
            return
        }
        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (!item.inCurrentList) {
                InfoBanner("Bu yıldız mevcut öğrenme listende yer almıyor")
            }
            Text(item.nameTr, color = TextPrimary, style = androidx.compose.material3.MaterialTheme.typography.headlineMedium, modifier = Modifier.semantics { heading() })
            Text(item.nameAlt, color = NeonCyan)
            Text(
                when (item.contentType) {
                    ContentType.fixed_star -> "İçerik türü: sabit yıldız"
                    ContentType.nakshatra -> "İçerik türü: nakşatra (ay konağı — sabit yıldız değil)"
                    ContentType.comparative -> "İçerik türü: karşılaştırmalı"
                },
                color = NeonMint
            )
            if (item.alternateNames.isNotEmpty()) Text("Alternatif adlar: ${item.alternateNames.joinToString(", ")}", color = TextMuted)
            item.bayerFlamsteed?.let { Text("Bayer/Flamsteed: $it", color = TextMuted) }
            Text(item.positionLabel, color = TextPrimary)
            item.coordinateSystem?.let { Text("Koordinat sistemi: $it", color = TextMuted) }
            item.secondaryLabel?.let { Text(it, color = TextMuted) }
            item.coreReason?.let { Text("Çekirdek gerekçesi: $it", color = NeonViolet) }
            Text("Gelenek/ekol: ${item.tradition ?: "bilgi doğrulanmadı"}", color = NeonMint)
            Text(
                item.symbol?.let { "Sembol: $it" } ?: (item.symbolNote ?: "Sembol: doğrulanmadı (uydurulmadı)"),
                color = TextMuted
            )

            StarMapCanvas(item = item)

            DetailBlock("Kısa tanıtım", item.interpretation ?: "Kaynak bekleniyor / bilgi doğrulanmadı.")
            DetailBlock(
                "Yorum notu",
                listOfNotNull(item.interpretationNote, "Yorumlar geleneksel/semboliktir; bilimsel kanıt iddiası değildir.").joinToString(" ")
            )
            item.interpretationDifferences?.let { DetailBlock("Yorum farklılıkları", it) }
            if (item.contentType == ContentType.fixed_star) {
                DetailBlock("Doğa / gezegen benzetmesi", item.natureText ?: "Kaynak bekleniyor")
            }
            if (item.keywords.isNotEmpty()) DetailBlock("Anahtar kelimeler", item.keywords.joinToString(" · "))
            DetailBlock("Mitoloji / ad kökeni", item.mythology ?: "Bilgi doğrulanmadı")
            DetailBlock(
                "Kaynaklar",
                if (item.sources.isEmpty()) "Kaynak bekleniyor"
                else item.sources.joinToString("\n") { src ->
                    buildString {
                        append("• ${src.title}")
                        src.tradition?.let { append(" [$it]") }
                        src.notes?.let { append(" — $it") }
                        src.url?.let { append(" (dış bağlantı mevcut)") }
                    }
                }
            )
            DetailBlock("Veri güveni", item.dataConfidence)
            Text("Doğrulama: ${item.verificationStatus} · Son güncelleme: ${item.lastUpdated ?: "—"}", color = TextMuted)

            val links = buildList {
                addAll(item.externalLinks)
                item.sources.mapNotNull { s ->
                    s.url?.let { url -> com.sabityildizlar.app.domain.ExternalLink(s.title, url) }
                }.forEach { add(it) }
            }.distinctBy { it.url }
            if (links.isNotEmpty()) {
                Text("Daha fazla bilgi (internet gerekir)", color = NeonCyan)
                Text("Dış bağlantılar çevrimdışı çalışmayabilir.", color = TextMuted)
                links.forEach { link ->
                    TextButton(onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link.url)))
                    }) { Text(link.label, color = NeonMint) }
                }
            }

            ttsMessage?.let { Text(it, color = WarningAmber, modifier = Modifier.padding(top = 4.dp)) }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = isLearned, onClick = onToggleLearned, label = { Text(if (isLearned) "Öğrendim ✓" else "Öğrendim") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NeonMint.copy(alpha = 0.3f), labelColor = TextPrimary))
                FilterChip(selected = isFavorite, onClick = onToggleFavorite, label = { Text(if (isFavorite) "Favori ✓" else "Favori") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NeonViolet.copy(alpha = 0.3f), labelColor = TextPrimary))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = { if (isSpeaking) onStop() else onListen() }, modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan.copy(alpha = 0.25f), contentColor = TextPrimary)) {
                    Text(if (isSpeaking) "Durdur" else "Dinle")
                }
                if (onAnotherRandom != null) {
                    Button(onClick = { onStop(); onAnotherRandom() }, modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonMint.copy(alpha = 0.25f), contentColor = TextPrimary)) {
                        Text("Başka yıldız")
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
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
