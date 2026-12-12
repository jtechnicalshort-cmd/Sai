package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.saksharDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "sakshar_user_prefs"
)

enum class AppLanguage(val code: String, val label: String) {
    EN("en", "English"),
    HI("hi", "हिंदी")
}

class UserPreferencesRepository(context: Context) {
    private val dataStore = context.applicationContext.saksharDataStore

    private object Keys {
        val DARK_MODE_OVERRIDE = stringPreferencesKey("dark_mode_override") // "system", "dark", "light"
        val LANGUAGE = stringPreferencesKey("app_language")
        val SELECTED_CLASS = stringPreferencesKey("selected_class_level")
        val COMPACT_BANNER_DISMISSED = booleanPreferencesKey("ai_banner_dismissed")
    }

    val darkModeOverride: Flow<Boolean?> = dataStore.data.map { prefs ->
        when (prefs[Keys.DARK_MODE_OVERRIDE]) {
            "dark" -> true
            "light" -> false
            else -> null
        }
    }

    val language: Flow<AppLanguage> = dataStore.data.map { prefs ->
        if (prefs[Keys.LANGUAGE] == AppLanguage.HI.code) AppLanguage.HI else AppLanguage.EN
    }

    val selectedClassLevel: Flow<String> = dataStore.data.map { prefs ->
        prefs[Keys.SELECTED_CLASS] ?: "Class 10"
    }

    suspend fun setDarkMode(isDark: Boolean?) {
        dataStore.edit { prefs ->
            prefs[Keys.DARK_MODE_OVERRIDE] = when (isDark) {
                true -> "dark"
                false -> "light"
                null -> "system"
            }
        }
    }

    suspend fun setLanguage(lang: AppLanguage) {
        dataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = lang.code
        }
    }

    suspend fun setSelectedClassLevel(classLevel: String) {
        dataStore.edit { prefs ->
            prefs[Keys.SELECTED_CLASS] = classLevel
        }
    }
}
