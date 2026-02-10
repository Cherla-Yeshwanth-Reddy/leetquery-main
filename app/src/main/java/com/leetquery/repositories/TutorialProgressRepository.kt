package com.leetquery.repositories

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.tutorialDataStore: DataStore<Preferences> by preferencesDataStore(name = "tutorial_progress")

class TutorialProgressRepository(private val context: Context) {
    
    private val COMPLETED_CHALLENGES_KEY = stringSetPreferencesKey("completed_challenges")
    
    val completedChallenges: Flow<Set<String>> = context.tutorialDataStore.data
        .map { preferences ->
            preferences[COMPLETED_CHALLENGES_KEY] ?: emptySet()
        }
    
    suspend fun markChallengeComplete(challengeKey: String) {
        context.tutorialDataStore.edit { preferences ->
            val current = preferences[COMPLETED_CHALLENGES_KEY] ?: emptySet()
            preferences[COMPLETED_CHALLENGES_KEY] = current + challengeKey
        }
    }
    
    suspend fun resetProgress() {
        context.tutorialDataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
