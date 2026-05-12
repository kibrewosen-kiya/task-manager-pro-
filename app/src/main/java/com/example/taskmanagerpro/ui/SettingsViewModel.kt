package com.example.taskmanagerpro.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.taskmanagerpro.data.SettingsPreferences
import com.example.taskmanagerpro.data.ThemeMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(private val settingsPreferences: SettingsPreferences) : ViewModel() {

    val themeMode: StateFlow<ThemeMode> = settingsPreferences.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThemeMode.SYSTEM)

    val ringtoneUri: StateFlow<String?> = settingsPreferences.ringtoneUri
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val alarmsEnabled: StateFlow<Boolean> = settingsPreferences.alarmsEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val snoozeDuration: StateFlow<Int> = settingsPreferences.snoozeDuration
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 5)

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsPreferences.setThemeMode(mode) }
    }

    fun setRingtoneUri(uri: String?) {
        viewModelScope.launch { settingsPreferences.setRingtoneUri(uri) }
    }

    fun setAlarmsEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsPreferences.setAlarmsEnabled(enabled) }
    }

    fun setSnoozeDuration(minutes: Int) {
        viewModelScope.launch { settingsPreferences.setSnoozeDuration(minutes) }
    }
}

class SettingsViewModelFactory(private val settingsPreferences: SettingsPreferences) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SettingsViewModel(settingsPreferences) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
