package com.unifinanzas.mobile.data.auth

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "unifinanzas_session")

/**
 * Holds the Cognito access_token AND the locally-chosen display name, in the
 * SAME on-device store — DataStore only allows one active instance per file,
 * so this must not be duplicated in another class. Nothing here ever touches
 * a password.
 */
class TokenStore(private val context: Context) {

    private val accessTokenKey = stringPreferencesKey("access_token")
    private val displayNameKey = stringPreferencesKey("display_name")

    val accessTokenFlow: Flow<String?> = context.dataStore.data.map { it[accessTokenKey] }

    suspend fun saveAccessToken(token: String) {
        context.dataStore.edit { it[accessTokenKey] = token }
    }

    suspend fun getAccessTokenOnce(): String? = accessTokenFlow.first()

    /**
     * The access_token doesn't reliably carry a real name (see the
     * architecture repo's README on access_token vs id_token) — so the app
     * asks once, right after first login, and remembers it here instead of
     * showing the raw Cognito "sub".
     */
    val displayNameFlow: Flow<String?> = context.dataStore.data.map { it[displayNameKey] }

    suspend fun saveDisplayName(name: String) {
        context.dataStore.edit { it[displayNameKey] = name }
    }

    suspend fun getDisplayNameOnce(): String? = displayNameFlow.first()

    /** Wipes everything, including the display name — a different person could log in next on this device. */
    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }
}
