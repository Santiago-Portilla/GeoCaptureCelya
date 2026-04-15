package com.portosdev.geocapturecelya.core.session

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.portosdev.geocapturecelya.domain.model.AuthSession
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "auth_session")

@Singleton
class AppSessionManager @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    suspend fun saveSession(session: AuthSession) {
        context.dataStore.edit { preferences ->
            preferences[TOKEN_KEY] = session.token
            preferences[USER_ID_KEY] = session.user.id
            preferences[USER_NAME_KEY] = session.user.name
            preferences[USER_EMAIL_KEY] = session.user.email
            preferences[USER_PROVIDER_KEY] = session.user.provider
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }

    suspend fun getToken(): String? {
        return context.dataStore.data
            .map { preferences -> preferences[TOKEN_KEY] }
            .first()
    }

    suspend fun getUserId(): String? {
        return context.dataStore.data
            .map { preferences -> preferences[USER_ID_KEY] }
            .first()
    }

    suspend fun hasActiveSession(): Boolean {
        return !getToken().isNullOrBlank()
    }

    companion object {
        private val TOKEN_KEY = stringPreferencesKey("token")
        private val USER_ID_KEY = stringPreferencesKey("user_id")
        private val USER_NAME_KEY = stringPreferencesKey("user_name")
        private val USER_EMAIL_KEY = stringPreferencesKey("user_email")
        private val USER_PROVIDER_KEY = stringPreferencesKey("user_provider")
    }
}
