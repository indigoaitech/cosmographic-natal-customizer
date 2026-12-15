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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sabityildizlar.app.R
import com.sabityildizlar.app.domain.LearningItem
import com.sabityildizlar.app.ui.components.StarCard
import com.sabityildizlar.app.ui.theme.NeonCyan
import com.sabityildizlar.app.ui.theme.SpaceBrush
import com.sabityildizlar.app.ui.theme.TextMuted
import com.sabityildizlar.app.ui.theme.TextPrimary

@Composable
fun FavoritesScreen(
    favorites: List<LearningItem>,
    learned: List<LearningItem>,
    onOpenItem: (String) -> Unit,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(SpaceBrush).padding(16.dp)) {
        TextButton(onClick = onBack) { Text(stringResource(R.string.back_home), color = NeonCyan) }
        Text(stringResource(R.string.favorites), color = TextPrimary)
        if (favorites.isEmpty()) {
            Text(stringResource(R.string.no_favorites), color = TextMuted, modifier = Modifier.padding(vertical = 8.dp))
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f, false)) {
                items(favorites, key = { it.id }) { StarCard(item = it, showNotInList = true, onClick = { onOpenItem(it.id) }) }
            }
        }
        Text(stringResource(R.string.learned), color = TextPrimary, modifier = Modifier.padding(top = 16.dp))
        if (learned.isEmpty()) {
            Text(stringResource(R.string.no_learned), color = TextMuted, modifier = Modifier.padding(vertical = 8.dp))
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(learned, key = { "l-" + it.id }) { StarCard(item = it, showNotInList = true, onClick = { onOpenItem(it.id) }) }
            }
        }
    }
}
