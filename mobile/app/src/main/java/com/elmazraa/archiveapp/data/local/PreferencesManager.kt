package com.elmazraa.archiveapp.data.local

import android.content.Context
import android.util.Base64
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.elmazraa.archiveapp.utils.Constants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = Constants.PREFS_NAME)

class PreferencesManager(private val context: Context) {

    private val tokenKey = stringPreferencesKey(Constants.KEY_TOKEN)
    private val userIdKey = longPreferencesKey(Constants.KEY_USER_ID)
    private val userNameKey = stringPreferencesKey(Constants.KEY_USER_NAME)
    private val userEmailKey = stringPreferencesKey(Constants.KEY_USER_EMAIL)
    private val userRoleKey = stringPreferencesKey(Constants.KEY_USER_ROLE)
    private val darkModeKey = booleanPreferencesKey("dark_mode")
    private val biometricEnabledKey = booleanPreferencesKey("biometric_enabled")
    private val savedEmailKey = stringPreferencesKey("saved_email")
    private val savedPasswordKey = stringPreferencesKey("saved_password")

    suspend fun saveToken(token: String) {
        context.dataStore.edit { prefs ->
            prefs[tokenKey] = token
        }
    }

    suspend fun saveUserInfo(id: Long, nom: String, email: String, role: String) {
        context.dataStore.edit { prefs ->
            prefs[userIdKey] = id
            prefs[userNameKey] = nom
            prefs[userEmailKey] = email
            prefs[userRoleKey] = role
        }
    }

    suspend fun saveDarkMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[darkModeKey] = enabled
        }
    }

    suspend fun saveBiometricEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[biometricEnabledKey] = enabled
        }
    }

    suspend fun saveCredentials(email: String, password: String) {
        val encryptedEmail = Base64.encodeToString(email.toByteArray(), Base64.DEFAULT)
        val encryptedPassword = Base64.encodeToString(password.toByteArray(), Base64.DEFAULT)
        context.dataStore.edit { prefs ->
            prefs[savedEmailKey] = encryptedEmail
            prefs[savedPasswordKey] = encryptedPassword
        }
    }

    suspend fun clearCredentials() {
        context.dataStore.edit { prefs ->
            prefs.remove(savedEmailKey)
            prefs.remove(savedPasswordKey)
            prefs.remove(biometricEnabledKey)
        }
    }

    // ✅ NOUVEAU : Efface uniquement le token et infos user (pas les credentials bio)
    suspend fun clearToken() {
        context.dataStore.edit { prefs ->
            prefs.remove(tokenKey)
            prefs.remove(userIdKey)
            prefs.remove(userNameKey)
            prefs.remove(userEmailKey)
            prefs.remove(userRoleKey)
        }
    }

    val tokenFlow: Flow<String?> = context.dataStore.data.map { it[tokenKey] }
    val userNameFlow: Flow<String?> = context.dataStore.data.map { it[userNameKey] }
    val userRoleFlow: Flow<String?> = context.dataStore.data.map { it[userRoleKey] }
    val userIdFlow: Flow<Long?> = context.dataStore.data.map { it[userIdKey] }
    val darkModeFlow: Flow<Boolean> = context.dataStore.data.map { it[darkModeKey] ?: false }
    val biometricEnabledFlow: Flow<Boolean> = context.dataStore.data.map { it[biometricEnabledKey] ?: false }

    suspend fun getToken(): String? = tokenFlow.first()
    suspend fun getUserName(): String? = userNameFlow.first()
    suspend fun getUserRole(): String? = userRoleFlow.first()
    suspend fun getUserId(): Long? = userIdFlow.first()
    suspend fun isLoggedIn(): Boolean = getToken() != null
    suspend fun getDarkMode(): Boolean = darkModeFlow.first()
    suspend fun getBiometricEnabled(): Boolean = biometricEnabledFlow.first()

    suspend fun getSavedEmail(): String? {
        val encrypted = context.dataStore.data.map { it[savedEmailKey] }.first()
        return encrypted?.let {
            try { String(Base64.decode(it, Base64.DEFAULT)) } catch (e: Exception) { null }
        }
    }

    suspend fun getSavedPassword(): String? {
        val encrypted = context.dataStore.data.map { it[savedPasswordKey] }.first()
        return encrypted?.let {
            try { String(Base64.decode(it, Base64.DEFAULT)) } catch (e: Exception) { null }
        }
    }

    suspend fun clearAll() {
        context.dataStore.edit { prefs ->
            val darkMode = prefs[darkModeKey] ?: false
            val biometricEnabled = prefs[biometricEnabledKey] ?: false
            val savedEmail = prefs[savedEmailKey]
            val savedPassword = prefs[savedPasswordKey]
            prefs.clear()
            prefs[darkModeKey] = darkMode
            prefs[biometricEnabledKey] = biometricEnabled
            if (savedEmail != null) prefs[savedEmailKey] = savedEmail
            if (savedPassword != null) prefs[savedPasswordKey] = savedPassword
        }
    }
}