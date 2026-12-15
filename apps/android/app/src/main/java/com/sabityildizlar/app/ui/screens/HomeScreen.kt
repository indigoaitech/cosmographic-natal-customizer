package com.sabityildizlar.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.sabityildizlar.app.domain.ResolvedStar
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
    dailyCards: List<ResolvedStar>,
    transit: TransitSnapshot?,
    coreCount: Int,
    onOpenStar: (String) -> Unit,
    onExploreBySign: () -> Unit,
    onRandom: () -> Unit,
    onCatalog: () -> Unit,
    onFavorites: () -> Unit,
    onSettings: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceBrush),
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
            Text(
                text = "Karma astroloji çekirdek seti · $coreCount yıldız",
                color = NeonCyan,
                modifier = Modifier.padding(top = 6.dp)
            )
            Text(
                text = "Bu liste hibrit bir öğrenme seçkisidir; evrensel veya tek geçerli katalog değildir. Başka ekoller farklı yıldızlar kullanabilir.",
                color = TextMuted,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        item {
            SectionTitle("1 · Günün Sabitleri")
            Text(
                text = "Bugünün öğrenme kartları — yerel tarihe göre tutarlı eğitim seçimi. Astrolojik transit etkinliği iddiası yoktur.",
                color = TextMuted
            )
        }

        item {
            if (transit == null) {
                InfoBanner(
                    "Güncel transit sağlayıcısı yok. Bu alan örnek veriyle doldurulmaz. Aşağıdakiler yalnızca günlük öğrenme kartlarıdır."
                )
            } else {
                TransitBanner(transit)
            }
        }

        if (dailyCards.isEmpty()) {
            item {
                InfoBanner("Bugün için uygun, kaynaklı çekirdek kart bulunamadı.")
            }
        } else {
            items(dailyCards, key = { it.record.id }) { star ->
                StarCard(
                    star = star,
                    badge = "Bugünün öğrenme kartı",
                    onClick = { onOpenStar(star.record.id) }
                )
            }
        }

        item {
            SectionTitle("2 · Burçlara göre keşfet")
            Text(text = "Koç’tan başlayarak burç seçin; çekirdek setteki yıldızları görün.", color = TextMuted)
            Spacer(Modifier.height(8.dp))
            PrimaryAction("Burçlara göre keşfet", onExploreBySign)
        }

        item {
            SectionTitle("3 · Rastgele yıldız")
            Text(text = "Çekirdek katalogdan rastgele kart açın.", color = TextMuted)
            Spacer(Modifier.height(8.dp))
            PrimaryAction("Rastgele yıldız keşfet", onRandom, mint = true)
        }

        item {
            OutlinedButton(
                onClick = onCatalog,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonViolet)
            ) { Text("Katalog (çekirdek set)") }
            OutlinedButton(
                onClick = onFavorites,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan)
            ) { Text("Favoriler / Öğrendiklerim") }
            OutlinedButton(
                onClick = onSettings,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextMuted)
            ) { Text("Ayarlar ve kapsam notu") }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        color = TextPrimary,
        style = androidx.compose.material3.MaterialTheme.typography.headlineMedium,
        modifier = Modifier
            .padding(top = 8.dp)
            .semantics { heading() }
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
            .background(WarningAmber.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
            .padding(12.dp)
    )
}

@Composable
private fun TransitBanner(transit: TransitSnapshot) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(NeonCyan.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Text("Güncel transit (öğrenme kartından ayrı)", color = NeonCyan)
        Text(transit.summary, color = TextPrimary, modifier = Modifier.padding(top = 4.dp))
        Text(
            "Kaynak: ${transit.sourceName} · ${transit.method} · ${transit.timeZoneId} · ${transit.date} · güncelleme ${transit.updatedAt}",
            color = TextMuted,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}
