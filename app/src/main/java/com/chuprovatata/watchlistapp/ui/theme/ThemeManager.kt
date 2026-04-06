package com.chuprovatata.watchlistapp.ui.theme

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import kotlinx.coroutines.flow.first

enum class ThemeMode(val value: Int) {
    LIGHT(0),
    DARK(1),
    SYSTEM(2)
}

class ThemePreferences(private val dataStore: DataStore<Preferences>) {
    companion object {
        private val THEME_KEY = intPreferencesKey("theme_mode")
    }

    suspend fun getThemeMode(): ThemeMode {
        val preferences = dataStore.data.first()
        val value = preferences[THEME_KEY] ?: 2
        return ThemeMode.values().find { it.value == value } ?: ThemeMode.SYSTEM
    }

    suspend fun saveThemeMode(mode: ThemeMode) {
        dataStore.edit { preferences ->
            preferences[THEME_KEY] = mode.value
        }
    }
}