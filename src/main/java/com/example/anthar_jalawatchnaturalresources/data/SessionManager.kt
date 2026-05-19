package com.example.anthar_jalawatchnaturalresources.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_session")

class SessionManager(private val context: Context) {
    companion object {
        private val NAME_KEY = stringPreferencesKey("user_name")
        private val EMAIL_KEY = stringPreferencesKey("user_email")
        private val VILLAGE_KEY = stringPreferencesKey("user_village")
        private val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
    }

    val userFlow: Flow<User?> = context.dataStore.data.map { preferences ->
        val isLoggedIn = preferences[IS_LOGGED_IN] ?: false
        if (isLoggedIn) {
            User(
                name = preferences[NAME_KEY] ?: "",
                emailOrPhone = preferences[EMAIL_KEY] ?: "",
                village = preferences[VILLAGE_KEY] ?: ""
            )
        } else {
            null
        }
    }

    suspend fun saveUser(user: User) {
        context.dataStore.edit { preferences ->
            preferences[NAME_KEY] = user.name
            preferences[EMAIL_KEY] = user.emailOrPhone
            preferences[VILLAGE_KEY] = user.village
            preferences[IS_LOGGED_IN] = true
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
