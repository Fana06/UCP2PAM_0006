package com.fana06.ternakku.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore by preferencesDataStore(name = "ternakku_session")
private val TOKEN_KEY = stringPreferencesKey("jwt_token")
private val USERNAME_KEY = stringPreferencesKey("username")

data class SavedSession(
    val token: String?,
    val username: String?
)

class TokenDataStore(context: Context) {
    private val dataStore = context.applicationContext.sessionDataStore

    val session: Flow<SavedSession> = dataStore.data.map { preferences ->
        SavedSession(
            token = preferences[TOKEN_KEY],
            username = preferences[USERNAME_KEY]
        )
    }

    suspend fun getToken(): String? = session.first().token

    suspend fun saveSession(token: String, username: String) {
        dataStore.edit { preferences ->
            preferences[TOKEN_KEY] = token
            preferences[USERNAME_KEY] = username
        }
    }

    suspend fun clearSession() {
        dataStore.edit { preferences ->
            preferences.remove(TOKEN_KEY)
            preferences.remove(USERNAME_KEY)
        }
    }
}
