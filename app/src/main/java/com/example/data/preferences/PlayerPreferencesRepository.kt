package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AudioQuality
import com.example.data.model.EqPreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray

private val Context.playerPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "nexatube_player_prefs"
)

class PlayerPreferencesRepository(private val context: Context) {

    private object Keys {
        val AUDIO_QUALITY = stringPreferencesKey("audio_quality")
        val EQ_PRESET = stringPreferencesKey("eq_preset")
        val AUDIO_ONLY_DEFAULT = booleanPreferencesKey("audio_only_default")
        val SUBTITLE_LANG = stringPreferencesKey("subtitle_lang")
        val SEARCH_HISTORY = stringPreferencesKey("search_history_json")
    }

    val audioQualityFlow: Flow<AudioQuality> = context.playerPrefsDataStore.data.map { prefs ->
        val raw = prefs[Keys.AUDIO_QUALITY]
        AudioQuality.entries.find { it.name == raw } ?: AudioQuality.AUTO
    }

    val eqPresetFlow: Flow<EqPreset> = context.playerPrefsDataStore.data.map { prefs ->
        val raw = prefs[Keys.EQ_PRESET]
        EqPreset.entries.find { it.name == raw } ?: EqPreset.FLAT
    }

    val audioOnlyDefaultFlow: Flow<Boolean> = context.playerPrefsDataStore.data.map { prefs ->
        prefs[Keys.AUDIO_ONLY_DEFAULT] ?: false
    }

    val subtitleLangFlow: Flow<String> = context.playerPrefsDataStore.data.map { prefs ->
        prefs[Keys.SUBTITLE_LANG] ?: "Indonesia"
    }

    val searchHistoryFlow: Flow<List<String>> = context.playerPrefsDataStore.data.map { prefs ->
        decodeHistory(prefs[Keys.SEARCH_HISTORY])
    }

    suspend fun setAudioQuality(quality: AudioQuality) {
        context.playerPrefsDataStore.edit { it[Keys.AUDIO_QUALITY] = quality.name }
    }

    suspend fun setEqPreset(preset: EqPreset) {
        context.playerPrefsDataStore.edit { it[Keys.EQ_PRESET] = preset.name }
    }

    suspend fun setAudioOnlyDefault(enabled: Boolean) {
        context.playerPrefsDataStore.edit { it[Keys.AUDIO_ONLY_DEFAULT] = enabled }
    }

    suspend fun setSubtitleLang(language: String) {
        context.playerPrefsDataStore.edit { it[Keys.SUBTITLE_LANG] = language }
    }

    suspend fun addSearchQuery(query: String) {
        val clean = query.trim()
        if (clean.isEmpty()) return
        context.playerPrefsDataStore.edit { prefs ->
            val current = decodeHistory(prefs[Keys.SEARCH_HISTORY]).toMutableList()
            current.removeAll { it.equals(clean, ignoreCase = true) }
            current.add(0, clean)
            val trimmed = current.take(12)
            prefs[Keys.SEARCH_HISTORY] = encodeHistory(trimmed)
        }
    }

    suspend fun removeSearchQuery(query: String) {
        context.playerPrefsDataStore.edit { prefs ->
            val current = decodeHistory(prefs[Keys.SEARCH_HISTORY])
                .filterNot { it.equals(query, ignoreCase = true) }
            prefs[Keys.SEARCH_HISTORY] = encodeHistory(current)
        }
    }

    suspend fun clearSearchHistory() {
        context.playerPrefsDataStore.edit { it.remove(Keys.SEARCH_HISTORY) }
    }

    private fun decodeHistory(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { idx ->
                arr.optString(idx).takeIf { it.isNotBlank() }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun encodeHistory(items: List<String>): String {
        val arr = JSONArray()
        items.forEach { arr.put(it) }
        return arr.toString()
    }
}
