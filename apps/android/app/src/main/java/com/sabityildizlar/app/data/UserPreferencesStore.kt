package com.sabityildizlar.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "sabit_yildizlar_prefs")

enum class CardFilter(val prefValue: String) {
    ALL("all"),
    FAVORITES("favorites"),
    LEARNED("learned");

    companion object {
        fun fromPref(value: String?): CardFilter =
            entries.find { it.prefValue == value } ?: ALL
    }
}

enum class CardBrowseMode(val prefValue: String) {
    BROWSE("browse"),
    RANDOM("random");

    companion object {
        fun fromPref(value: String?): CardBrowseMode =
            entries.find { it.prefValue == value } ?: BROWSE
    }
}

class UserPreferencesStore(private val context: Context) {

    private val favoritesKey = stringSetPreferencesKey("favorites")
    private val learnedKey = stringSetPreferencesKey("learned")
    private val learningListKey = stringPreferencesKey("learning_list_id")
    private val tipsDismissedKey = booleanPreferencesKey("tips_dismissed")
    private val languageKey = stringPreferencesKey("app_language")
    private val gestureCoachDismissedKey = booleanPreferencesKey("gesture_coach_dismissed")
    private val lastCardIdKey = stringPreferencesKey("last_card_id")
    private val lastBrowseModeKey = stringPreferencesKey("last_browse_mode")
    private val cardFilterKey = stringPreferencesKey("card_filter")

    val favorites: Flow<Set<String>> = context.dataStore.data.map { it[favoritesKey] ?: emptySet() }
    val learned: Flow<Set<String>> = context.dataStore.data.map { it[learnedKey] ?: emptySet() }
    val learningListId: Flow<String?> = context.dataStore.data.map { it[learningListKey] }
    val tipsDismissed: Flow<Boolean> = context.dataStore.data.map { it[tipsDismissedKey] ?: false }
    val languagePref: Flow<AppLanguage> = context.dataStore.data.map {
        AppLanguage.fromPref(it[languageKey])
    }
    val gestureCoachDismissed: Flow<Boolean> =
        context.dataStore.data.map { it[gestureCoachDismissedKey] ?: false }
    val lastCardId: Flow<String?> = context.dataStore.data.map { it[lastCardIdKey] }
    val lastBrowseMode: Flow<CardBrowseMode> = context.dataStore.data.map {
        CardBrowseMode.fromPref(it[lastBrowseModeKey])
    }
    val cardFilter: Flow<CardFilter> = context.dataStore.data.map {
        CardFilter.fromPref(it[cardFilterKey])
    }

    suspend fun setLearningListId(id: String) {
        context.dataStore.edit { it[learningListKey] = id }
    }

    suspend fun setTipsDismissed(dismissed: Boolean) {
        context.dataStore.edit { it[tipsDismissedKey] = dismissed }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[languageKey] = language.prefValue }
    }

    suspend fun setGestureCoachDismissed(dismissed: Boolean) {
        context.dataStore.edit { it[gestureCoachDismissedKey] = dismissed }
    }

    suspend fun setLastCardSession(cardId: String, mode: CardBrowseMode) {
        context.dataStore.edit {
            it[lastCardIdKey] = cardId
            it[lastBrowseModeKey] = mode.prefValue
        }
    }

    suspend fun setCardFilter(filter: CardFilter) {
        context.dataStore.edit { it[cardFilterKey] = filter.prefValue }
    }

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
