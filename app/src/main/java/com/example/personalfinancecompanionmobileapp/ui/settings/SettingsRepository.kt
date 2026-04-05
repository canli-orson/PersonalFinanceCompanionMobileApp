package com.example.personalfinancecompanionmobileapp.ui.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.example.personalfinancecompanionmobileapp.ui.theme.ThemeMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dataStore: DataStore<Preferences> = context.dataStore

    companion object {
        private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")
        
        // Preference keys
        val THEME_MODE_KEY = stringPreferencesKey("theme_mode")
        val CURRENCY_KEY = stringPreferencesKey("currency")
        val NOTIFICATIONS_ENABLED_KEY = booleanPreferencesKey("notifications_enabled")
        val BUDGET_ALERTS_ENABLED_KEY = booleanPreferencesKey("budget_alerts_enabled")
        val CHALLENGE_REMINDERS_ENABLED_KEY = booleanPreferencesKey("challenge_reminders_enabled")
        val BIOMETRIC_ENABLED_KEY = booleanPreferencesKey("biometric_enabled")
        val USER_NAME_KEY = stringPreferencesKey("user_name")
        val USER_EMAIL_KEY = stringPreferencesKey("user_email")
        val LAST_SYNC_TIME_KEY = longPreferencesKey("last_sync_time")
    }

    // Theme settings
    fun getThemeMode(): Flow<ThemeMode> {
        return dataStore.data.map { preferences ->
            when (preferences[THEME_MODE_KEY]) {
                "light" -> ThemeMode.LIGHT
                "dark" -> ThemeMode.DARK
                else -> ThemeMode.SYSTEM
            }
        }
    }

    suspend fun setThemeMode(themeMode: ThemeMode) {
        dataStore.edit { preferences ->
            preferences[THEME_MODE_KEY] = themeMode.name.lowercase()
        }
    }

    // Currency settings
    fun getCurrency(): Flow<String> {
        return dataStore.data.map { preferences ->
            preferences[CURRENCY_KEY] ?: "USD"
        }
    }

    suspend fun setCurrency(currency: String) {
        dataStore.edit { preferences ->
            preferences[CURRENCY_KEY] = currency
        }
    }

    // Notification settings
    fun getNotificationsEnabled(): Flow<Boolean> {
        return dataStore.data.map { preferences ->
            preferences[NOTIFICATIONS_ENABLED_KEY] ?: true
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[NOTIFICATIONS_ENABLED_KEY] = enabled
        }
    }

    fun getBudgetAlertsEnabled(): Flow<Boolean> {
        return dataStore.data.map { preferences ->
            preferences[BUDGET_ALERTS_ENABLED_KEY] ?: true
        }
    }
    
    suspend fun setBudgetAlertsEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[BUDGET_ALERTS_ENABLED_KEY] = enabled
        }
    }
    
    fun getChallengeRemindersEnabled(): Flow<Boolean> {
        return dataStore.data.map { preferences ->
            preferences[CHALLENGE_REMINDERS_ENABLED_KEY] ?: true
        }
    }
    
    suspend fun setChallengeRemindersEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[CHALLENGE_REMINDERS_ENABLED_KEY] = enabled
        }
    }
    
    fun getBiometricEnabled(): Flow<Boolean> {
        return dataStore.data.map { preferences ->
            preferences[BIOMETRIC_ENABLED_KEY] ?: false
        }
    }
    
    suspend fun setBiometricEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[BIOMETRIC_ENABLED_KEY] = enabled
        }
    }

    // User profile settings
    fun getUserName(): Flow<String> {
        return dataStore.data.map { preferences ->
            preferences[USER_NAME_KEY] ?: "John Doe"
        }
    }

    suspend fun setUserName(name: String) {
        dataStore.edit { preferences ->
            preferences[USER_NAME_KEY] = name
        }
    }

    fun getUserEmail(): Flow<String> {
        return dataStore.data.map { preferences ->
            preferences[USER_EMAIL_KEY] ?: "john.doe@example.com"
        }
    }

    suspend fun setUserEmail(email: String) {
        dataStore.edit { preferences ->
            preferences[USER_EMAIL_KEY] = email
        }
    }

    // Sync settings
    fun getLastSyncTime(): Flow<Long> {
        return dataStore.data.map { preferences ->
            preferences[LAST_SYNC_TIME_KEY] ?: 0L
        }
    }

    suspend fun setLastSyncTime(timestamp: Long) {
        dataStore.edit { preferences ->
            preferences[LAST_SYNC_TIME_KEY] = timestamp
        }
    }

    // Cache management
    suspend fun clearCache() {
        dataStore.edit { preferences ->
            preferences.clear()
        }
    }

    // Get all settings as a flow
    fun getSettings(): Flow<SettingsState> {
        return dataStore.data.map { preferences ->
            SettingsState(
                themeMode = when (preferences[THEME_MODE_KEY]) {
                    "light" -> ThemeMode.LIGHT
                    "dark" -> ThemeMode.DARK
                    else -> ThemeMode.SYSTEM
                },
                currency = preferences[CURRENCY_KEY] ?: "USD",
                notificationsEnabled = preferences[NOTIFICATIONS_ENABLED_KEY] ?: true,
                budgetAlertsEnabled = preferences[BUDGET_ALERTS_ENABLED_KEY] ?: true,
                challengeRemindersEnabled = preferences[CHALLENGE_REMINDERS_ENABLED_KEY] ?: true,
                biometricEnabled = preferences[BIOMETRIC_ENABLED_KEY] ?: false,
                userName = preferences[USER_NAME_KEY] ?: "John Doe",
                userEmail = preferences[USER_EMAIL_KEY] ?: "john.doe@example.com",
                lastSyncTime = preferences[LAST_SYNC_TIME_KEY] ?: 0L
            )
        }
    }
}
