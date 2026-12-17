package com.zeeai.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "zee_settings")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val MODEL_ID = stringPreferencesKey("model_id")
        val MODEL_NAME = stringPreferencesKey("model_name")
        val SPEAKING_STYLE = stringPreferencesKey("speaking_style")
        val APPEARANCE = stringPreferencesKey("appearance")
        val MEMORY_ENABLED = booleanPreferencesKey("memory_enabled")
        val THEME_MODE = intPreferencesKey("theme_mode")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            selectedModelId = prefs[Keys.MODEL_ID] ?: "",
            selectedModelName = prefs[Keys.MODEL_NAME] ?: "Gemini Flash",
            speakingStyle = prefs[Keys.SPEAKING_STYLE] ?: "Ramah",
            appearanceStyle = prefs[Keys.APPEARANCE] ?: "Neumorphism Monokrom",
            memoryEnabled = prefs[Keys.MEMORY_ENABLED] ?: true,
            themeMode = prefs[Keys.THEME_MODE] ?: 1
        )
    }

    suspend fun setModel(id: String, name: String) {
        context.dataStore.edit {
            it[Keys.MODEL_ID] = id
            it[Keys.MODEL_NAME] = name
        }
    }

    suspend fun setSpeakingStyle(style: String) {
        context.dataStore.edit { it[Keys.SPEAKING_STYLE] = style }
    }

    suspend fun setAppearanceStyle(style: String) {
        context.dataStore.edit { it[Keys.APPEARANCE] = style }
    }

    suspend fun setMemoryEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MEMORY_ENABLED] = enabled }
    }

    suspend fun setThemeMode(mode: Int) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.coerceIn(0, 2) }
    }
}
