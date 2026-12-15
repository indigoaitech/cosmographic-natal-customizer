package com.sabityildizlar.app.ui.screens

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.sabityildizlar.app.domain.ResolvedStar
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
    star: ResolvedStar?,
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
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceBrush)
            .padding(16.dp)
    ) {
        TextButton(onClick = {
            onStop()
            onBack()
        }) { Text("← Geri", color = NeonCyan) }

        if (star == null) {
            InfoBanner("Yıldız bulunamadı veya içerik yüklenemedi.")
            return
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                star.record.nameTr,
                color = TextPrimary,
                style = androidx.compose.material3.MaterialTheme.typography.headlineMedium,
                modifier = Modifier.semantics { heading() }
            )
            Text(star.record.nameLatin, color = NeonCyan)
            if (star.record.alternateNames.isNotEmpty()) {
                Text("Alternatif adlar: ${star.record.alternateNames.joinToString(", ")}", color = TextMuted)
            }
            Text(star.positionLabel, color = TextPrimary)
            Text(
                "Koordinat sistemi: ${star.record.position.coordinateSystem}",
                color = TextMuted
            )
            Text(
                star.record.constellation?.let { "Takımyıldız: $it" } ?: "Takımyıldız: bilgi doğrulanmadı",
                color = TextMuted
            )
            star.record.coreReason?.let {
                Text("Çekirdek gerekçesi: $it", color = NeonViolet)
            }
            Text(
                "Gelenek/ekol: ${star.record.tradition ?: "bilgi doğrulanmadı"}",
                color = NeonMint
            )

            StarMapCanvas(star = star)

            DetailBlock("Kısa tanıtım", star.record.interpretation ?: "Kaynak bekleniyor / bilgi doğrulanmadı.")
            DetailBlock(
                "Astrolojik gelenekteki yorum notu",
                listOfNotNull(
                    star.record.interpretationNote,
                    "Yorumlar geleneksel/semboliktir; bilimsel kanıt iddiası değildir."
                ).joinToString(" ")
            )
            star.record.interpretationDifferences?.let {
                DetailBlock("Yorum farklılıkları", it)
            }
            DetailBlock(
                "Doğa / gezegen benzetmesi",
                star.record.nature.text ?: "Kaynak bekleniyor"
            )
            if (star.record.keywords.isNotEmpty()) {
                DetailBlock("Anahtar kelimeler", star.record.keywords.joinToString(" · "))
            }
            DetailBlock("Mitoloji / ad kökeni", star.record.mythology ?: "Bilgi doğrulanmadı")
            DetailBlock("Kullanım bağlamı", star.record.usageContext ?: "—")
            DetailBlock(
                "Kaynaklar",
                if (star.sources.isEmpty()) "Kaynak bekleniyor"
                else star.sources.joinToString("\n") { src ->
                    buildString {
                        append("• ${src.title}")
                        src.tradition?.let { append(" [${it}]") }
                        src.notes?.let { append(" — $it") }
                        src.page?.let { append(" (s. $it)") }
                    }
                }
            )
            DetailBlock("Veri güveni", star.record.dataConfidence)
            Text(
                "Doğrulama: ${star.record.verificationStatus} · Son güncelleme: ${star.record.lastUpdated ?: "—"}",
                color = TextMuted
            )

            ttsMessage?.let {
                Text(it, color = WarningAmber, modifier = Modifier.padding(top = 4.dp))
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = isLearned,
                    onClick = onToggleLearned,
                    label = { Text(if (isLearned) "Öğrendim ✓" else "Öğrendim") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonMint.copy(alpha = 0.3f),
                        labelColor = TextPrimary
                    )
                )
                FilterChip(
                    selected = isFavorite,
                    onClick = onToggleFavorite,
                    label = { Text(if (isFavorite) "Favori ✓" else "Favori") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonViolet.copy(alpha = 0.3f),
                        labelColor = TextPrimary
                    )
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        if (isSpeaking) onStop() else onListen()
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonCyan.copy(alpha = 0.25f),
                        contentColor = TextPrimary
                    )
                ) {
                    Text(if (isSpeaking) "Durdur" else "Dinle")
                }
                if (onAnotherRandom != null) {
                    Button(
                        onClick = {
                            onStop()
                            onAnotherRandom()
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonMint.copy(alpha = 0.25f),
                            contentColor = TextPrimary
                        )
                    ) { Text("Başka yıldız") }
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
