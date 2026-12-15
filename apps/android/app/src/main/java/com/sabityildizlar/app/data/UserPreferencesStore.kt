package com.sabityildizlar.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "sabit_yildizlar_prefs")

class UserPreferencesStore(private val context: Context) {

    private val favoritesKey = stringSetPreferencesKey("favorites")
    private val learnedKey = stringSetPreferencesKey("learned")

    val favorites: Flow<Set<String>> = context.dataStore.data.map { it[favoritesKey] ?: emptySet() }
    val learned: Flow<Set<String>> = context.dataStore.data.map { it[learnedKey] ?: emptySet() }

    suspend fun toggleFavorite(id: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[favoritesKey]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(id)) current.remove(id)
            prefs[favoritesKey] = current
        }
    }

    suspend fun toggleLearned(id: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[learnedKey]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(id)) current.remove(id)
            prefs[learnedKey] = current
        }
    }
}
