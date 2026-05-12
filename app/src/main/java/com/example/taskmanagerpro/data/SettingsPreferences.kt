package com.example.taskmanagerpro.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings_prefs")

enum class ThemeMode { LIGHT, DARK, SYSTEM }

class SettingsPreferences(private val context: Context) {
    companion object {
        private val THEME_MODE_KEY = intPreferencesKey("theme_mode")
        private val RINGTONE_URI_KEY = stringPreferencesKey("ringtone_uri")
        private val ALARMS_ENABLED_KEY = booleanPreferencesKey("alarms_enabled")
        private val SNOOZE_DURATION_KEY = intPreferencesKey("snooze_duration")
    }

    val themeMode: Flow<ThemeMode> = context.dataStore.data.map { preferences ->
        ThemeMode.values()[preferences[THEME_MODE_KEY] ?: ThemeMode.SYSTEM.ordinal]
    }

    val ringtoneUri: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[RINGTONE_URI_KEY]
    }

    val alarmsEnabled: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[ALARMS_ENABLED_KEY] ?: true
    }

    val snoozeDuration: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[SNOOZE_DURATION_KEY] ?: 5
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[THEME_MODE_KEY] = mode.ordinal }
    }

    suspend fun setRingtoneUri(uri: String?) {
        context.dataStore.edit { prefs ->
            if (uri == null) prefs.remove(RINGTONE_URI_KEY)
            else prefs[RINGTONE_URI_KEY] = uri
        }
    }

    suspend fun setAlarmsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[ALARMS_ENABLED_KEY] = enabled }
    }

    suspend fun setSnoozeDuration(minutes: Int) {
        context.dataStore.edit { it[SNOOZE_DURATION_KEY] = minutes }
    }
}
