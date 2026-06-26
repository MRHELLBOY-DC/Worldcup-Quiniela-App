package com.example.quinielaworldcup2026.data.datastore

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "user_prefs")

@Singleton
class UserPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private val KEY_TOKEN          = stringPreferencesKey("token")
        private val KEY_NAME           = stringPreferencesKey("name")
        private val KEY_EMAIL          = stringPreferencesKey("email")
        private val KEY_LAST_MATCH_SYNC = longPreferencesKey("last_match_sync")
    }

    val token: Flow<String?> = context.dataStore.data.map { it[KEY_TOKEN] }
    val name: Flow<String?>  = context.dataStore.data.map { it[KEY_NAME] }
    val email: Flow<String?> = context.dataStore.data.map { it[KEY_EMAIL] }
    val lastMatchSync: Flow<Long?> = context.dataStore.data.map { it[KEY_LAST_MATCH_SYNC] }

    suspend fun saveSession(token: String, name: String, email: String) {
        context.dataStore.edit {
            it[KEY_TOKEN] = token
            it[KEY_NAME]  = name
            it[KEY_EMAIL] = email
        }
    }

    suspend fun saveLastMatchSync(timestamp: Long) {
        context.dataStore.edit { it[KEY_LAST_MATCH_SYNC] = timestamp }
    }

    suspend fun clearSession() {
        context.dataStore.edit { it.clear() }
    }
}
