package com.rubinakitchen.network

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "rubina_session")

class SessionStore(private val context: Context) {
    private object Keys {
        val TOKEN = stringPreferencesKey("token")
        val USER_ID = stringPreferencesKey("user_id")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_PHONE = stringPreferencesKey("user_phone")
        val USER_ROLE = stringPreferencesKey("user_role")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val SEEN_ONBOARDING = booleanPreferencesKey("seen_onboarding")
    }

    val tokenFlow: Flow<String?> = context.dataStore.data.map { it[Keys.TOKEN] }
    val darkModeFlow: Flow<Boolean> = context.dataStore.data.map { it[Keys.DARK_MODE] ?: false }
    val seenOnboardingFlow: Flow<Boolean> = context.dataStore.data.map { it[Keys.SEEN_ONBOARDING] ?: false }
    val userFlow: Flow<UserDto?> = context.dataStore.data.map { prefs ->
        val id = prefs[Keys.USER_ID] ?: return@map null
        UserDto(
            id = id,
            name = prefs[Keys.USER_NAME] ?: "",
            phone = prefs[Keys.USER_PHONE] ?: "",
            role = prefs[Keys.USER_ROLE] ?: "customer",
        )
    }

    suspend fun getToken(): String? = tokenFlow.first()

    suspend fun saveAuth(token: String, user: UserDto) {
        context.dataStore.edit { prefs ->
            prefs[Keys.TOKEN] = token
            prefs[Keys.USER_ID] = user.id
            prefs[Keys.USER_NAME] = user.name
            prefs[Keys.USER_PHONE] = user.phone
            prefs[Keys.USER_ROLE] = user.role
        }
    }

    suspend fun updateUserName(name: String) {
        context.dataStore.edit { it[Keys.USER_NAME] = name }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setSeenOnboarding() {
        context.dataStore.edit { it[Keys.SEEN_ONBOARDING] = true }
    }

    suspend fun clearAuth() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.TOKEN)
            prefs.remove(Keys.USER_ID)
            prefs.remove(Keys.USER_NAME)
            prefs.remove(Keys.USER_PHONE)
            prefs.remove(Keys.USER_ROLE)
        }
    }
}
