package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.engine.AngleUnit
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.calculatorDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "apex_calc_preferences"
)

data class HistoryEntry(
    val id: Long,
    val expression: String,
    val result: String,
    val timestampMillis: Long
)

data class StoredPreferences(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val angleUnit: AngleUnit = AngleUnit.DEG,
    val hapticsEnabled: Boolean = true,
    val scientificExpanded: Boolean = false,
    val memoryValue: String = "0",
    val history: List<HistoryEntry> = emptyList()
)

class CalculatorPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ANGLE_UNIT = stringPreferencesKey("angle_unit")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val SCIENTIFIC_EXPANDED = booleanPreferencesKey("scientific_expanded")
        val MEMORY_VALUE = stringPreferencesKey("memory_value")
        val HISTORY_BLOB = stringPreferencesKey("history_blob")
    }

    val preferencesFlow: Flow<StoredPreferences> = context.calculatorDataStore.data.map { prefs ->
        val theme = prefs[Keys.THEME_MODE]?.let { name ->
            ThemeMode.entries.firstOrNull { it.name == name }
        } ?: ThemeMode.DARK

        val angle = prefs[Keys.ANGLE_UNIT]?.let { name ->
            AngleUnit.entries.firstOrNull { it.name == name }
        } ?: AngleUnit.DEG

        val haptics = prefs[Keys.HAPTICS_ENABLED] ?: true
        val sci = prefs[Keys.SCIENTIFIC_EXPANDED] ?: false
        val memory = prefs[Keys.MEMORY_VALUE] ?: "0"
        val history = decodeHistory(prefs[Keys.HISTORY_BLOB].orEmpty())

        StoredPreferences(
            themeMode = theme,
            angleUnit = angle,
            hapticsEnabled = haptics,
            scientificExpanded = sci,
            memoryValue = memory,
            history = history
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.calculatorDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAngleUnit(unit: AngleUnit) {
        context.calculatorDataStore.edit { it[Keys.ANGLE_UNIT] = unit.name }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.calculatorDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setScientificExpanded(expanded: Boolean) {
        context.calculatorDataStore.edit { it[Keys.SCIENTIFIC_EXPANDED] = expanded }
    }

    suspend fun setMemoryValue(value: String) {
        context.calculatorDataStore.edit { it[Keys.MEMORY_VALUE] = value }
    }

    suspend fun saveHistory(entries: List<HistoryEntry>) {
        val capped = entries.take(60)
        context.calculatorDataStore.edit { it[Keys.HISTORY_BLOB] = encodeHistory(capped) }
    }

    private fun encodeHistory(entries: List<HistoryEntry>): String {
        return entries.joinToString(separator = "\n") { item ->
            val safeExpr = item.expression.replace("\n", " ").replace("\t", " ")
            val safeRes = item.result.replace("\n", " ").replace("\t", " ")
            "${item.id}\t$safeExpr\t$safeRes\t${item.timestampMillis}"
        }
    }

    private fun decodeHistory(blob: String): List<HistoryEntry> {
        if (blob.isBlank()) return emptyList()
        return blob.lineSequence()
            .mapNotNull { line ->
                val parts = line.split('\t')
                if (parts.size < 4) return@mapNotNull null
                val id = parts[0].toLongOrNull() ?: return@mapNotNull null
                val ts = parts[3].toLongOrNull() ?: 0L
                HistoryEntry(
                    id = id,
                    expression = parts[1],
                    result = parts[2],
                    timestampMillis = ts
                )
            }
            .toList()
    }
}
