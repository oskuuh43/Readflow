
package com.oskuuh43.readflow.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.readingPreferencesDataStore by preferencesDataStore(
    name = "reading_preferences"
)

data class ReadingPreferences(
    val fontSize: Double = 1.0,
    val fontFamily: String = "Default",
    val lineHeight: Double = 1.2,
    val paragraphSpacing: Double = 1.0,
    val theme: String = "System"
)

// Provides storage for the users reading preferences
class ReadingPreferencesRepository(context: Context) {

    private val dataStore =
        context.applicationContext.readingPreferencesDataStore

    companion object {
        // keys for identifying individual reading preferences in DataStore
        private val FONT_SIZE = floatPreferencesKey("font_size")
        private val FONT_FAMILY = stringPreferencesKey("font_family")
        private val LINE_HEIGHT = floatPreferencesKey("line_height")
        private val THEME = stringPreferencesKey("theme")
        private val PARAGRAPH_SPACING = floatPreferencesKey("paragraph_spacing")
    }

    val preferences: Flow<ReadingPreferences> = dataStore.data.map { values ->
        ReadingPreferences(
            fontSize = values[FONT_SIZE]?.toDouble() ?: 1.0,
            fontFamily = values[FONT_FAMILY] ?: "Default",
            lineHeight = values[LINE_HEIGHT]?.toDouble() ?: 1.2,
            paragraphSpacing = values[PARAGRAPH_SPACING]?.toDouble() ?: 1.0,
            theme = values[THEME] ?: "System"
        )
    }

    suspend fun updateFontSize(value: Double) {
        dataStore.edit { preferences ->
            preferences[FONT_SIZE] = value.toFloat()
        }
    }

    suspend fun updateFontFamily(value: String) {
        dataStore.edit { preferences ->
            preferences[FONT_FAMILY] = value
        }
    }

    suspend fun updateLineHeight(value: Double) {
        dataStore.edit { preferences ->
            preferences[LINE_HEIGHT] = value.toFloat()
        }
    }

    suspend fun updateParagraphSpacing(value: Double) {
        dataStore.edit { preferences ->
            preferences[PARAGRAPH_SPACING] = value.toFloat()
        }
    }

    suspend fun updateTheme(value: String) {
        dataStore.edit { preferences ->
            preferences[THEME] = value
        }
    }
}
