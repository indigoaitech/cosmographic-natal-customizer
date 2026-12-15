package com.sabityildizlar.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sabityildizlar.app.domain.ResolvedStar
import com.sabityildizlar.app.ui.components.StarCard
import com.sabityildizlar.app.ui.theme.NeonCyan
import com.sabityildizlar.app.ui.theme.SpaceBrush
import com.sabityildizlar.app.ui.theme.TextMuted
import com.sabityildizlar.app.ui.theme.TextPrimary

@Composable
fun FavoritesScreen(
    favorites: List<ResolvedStar>,
    learned: List<ResolvedStar>,
    onOpenStar: (String) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceBrush)
            .padding(16.dp)
    ) {
        TextButton(onClick = onBack) { Text("← Ana ekran", color = NeonCyan) }
        Text("Favoriler", color = TextPrimary)
        if (favorites.isEmpty()) {
            Text("Henüz favori yok.", color = TextMuted, modifier = Modifier.padding(vertical = 8.dp))
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f, false)) {
                items(favorites, key = { it.record.id }) { star ->
                    StarCard(star = star, onClick = { onOpenStar(star.record.id) })
                }
            }
        }
        Text("Öğrendiklerim", color = TextPrimary, modifier = Modifier.padding(top = 16.dp))
        if (learned.isEmpty()) {
            Text("Henüz işaretlenmiş kart yok.", color = TextMuted, modifier = Modifier.padding(vertical = 8.dp))
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(learned, key = { "l-" + it.record.id }) { star ->
                    StarCard(star = star, onClick = { onOpenStar(star.record.id) })
                }
            }
        }
    }
}
