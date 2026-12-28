package com.excelsior.escritura.data.settings

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.preferencesDataStore by preferencesDataStore(name = "excelsior_settings")

enum class ThemePreference(val label: String) {
    SYSTEM("Seguir el dispositivo"),
    LIGHT("Claro"),
    DARK("Oscuro");

    companion object {
        fun fromStoredValue(value: String?): ThemePreference =
            entries.firstOrNull { it.name == value } ?: SYSTEM
    }
}

class UserPreferencesRepository(context: Context) {
    private val store = context.applicationContext.preferencesDataStore

    val backendUrl: Flow<String> = store.data.map { preferences ->
        preferences[BACKEND_URL].orEmpty()
    }

    val theme: Flow<ThemePreference> = store.data.map { preferences ->
        ThemePreference.fromStoredValue(preferences[THEME])
    }

    suspend fun saveBackendUrl(value: String) {
        store.edit { preferences -> preferences[BACKEND_URL] = value.trim() }
    }

    suspend fun saveTheme(value: ThemePreference) {
        store.edit { preferences -> preferences[THEME] = value.name }
    }

    private companion object {
        val BACKEND_URL = stringPreferencesKey("ai_backend_url")
        val THEME = stringPreferencesKey("theme")
    }
}
