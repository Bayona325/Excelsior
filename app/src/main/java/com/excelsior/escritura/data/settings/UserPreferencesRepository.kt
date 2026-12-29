package com.excelsior.escritura.data.settings

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first
import com.excelsior.escritura.domain.model.ProjectType
import org.json.JSONArray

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

    val fontScale: Flow<Float> = store.data.map { preferences ->
        preferences[FONT_SCALE]?.coerceIn(MIN_FONT_SCALE, MAX_FONT_SCALE) ?: 1f
    }

    suspend fun saveBackendUrl(value: String) {
        store.edit { preferences -> preferences[BACKEND_URL] = value.trim() }
    }

    suspend fun saveTheme(value: ThemePreference) {
        store.edit { preferences -> preferences[THEME] = value.name }
    }

    suspend fun saveFontScale(value: Float) {
        store.edit { preferences -> preferences[FONT_SCALE] = value.coerceIn(MIN_FONT_SCALE, MAX_FONT_SCALE) }
    }

    fun projectTemplateFields(type: ProjectType): Flow<List<String>> = store.data.map { preferences ->
        decodeList(preferences[templateFieldsKey(type)].orEmpty())
    }

    suspend fun saveProjectTemplate(type: ProjectType, areaNames: List<String>, fieldNames: List<String> = emptyList()) {
        val cleanNames = areaNames.map { it.trim() }.filter { it.isNotBlank() }.distinct()
        val cleanFields = fieldNames.map { it.trim() }.filter { it.isNotBlank() }.distinct()
        store.edit { preferences ->
            preferences[templateKey(type)] = JSONArray(cleanNames).toString()
            preferences[templateFieldsKey(type)] = JSONArray(cleanFields).toString()
        }
    }

    suspend fun getProjectTemplate(type: ProjectType): List<String> {
        val raw = store.data.first()[templateKey(type)] ?: return emptyList()
        return decodeList(raw)
    }

    private fun decodeList(raw: String): List<String> {
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).map { array.getString(it).trim() }.filter { it.isNotBlank() }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private companion object {
        val BACKEND_URL = stringPreferencesKey("ai_backend_url")
        val THEME = stringPreferencesKey("theme")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        const val MIN_FONT_SCALE = 0.85f
        const val MAX_FONT_SCALE = 1.3f
        fun templateKey(type: ProjectType) = stringPreferencesKey("project_template_${type.name}")
        fun templateFieldsKey(type: ProjectType) = stringPreferencesKey("project_template_fields_${type.name}")
    }
}
