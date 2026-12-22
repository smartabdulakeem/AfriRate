package com.afrirate.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.afrirate.app.data.network.ExchangeRateParser
import com.afrirate.app.data.network.RateSnapshot
import com.afrirate.app.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "afrirate_prefs")

@Serializable
data class AgentPreset(
    val id: String,
    val label: String,
    val fromId: String,
    val toId: String,
    val fromCode: String,
    val toCode: String,
    val forwardRate: String, // 1 FROM = forwardRate TO
    val savedAtEpochMillis: Long
)

@Serializable
data class ConversionRecord(
    val id: String,
    val mode: String, // "BANK" or "AGENT"
    val fromId: String,
    val toId: String,
    val fromCode: String,
    val toCode: String,
    val inputAmount: String,
    val outputAmount: String,
    val rateUsed: String,
    val timestampMillis: Long
)

data class StoredSettings(
    val fromId: String = "GH",
    val toId: String = "NG",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val decimals: Int = 2,
    val ratesBaseId: String = "GH"
)

class PreferencesStore(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    companion object {
        private val KEY_CACHED_RATES = stringPreferencesKey("cached_rates_json")
        private val KEY_FROM_ID = stringPreferencesKey("selected_from_id")
        private val KEY_TO_ID = stringPreferencesKey("selected_to_id")
        private val KEY_RATES_BASE_ID = stringPreferencesKey("rates_base_id")
        private val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        private val KEY_DECIMALS = intPreferencesKey("decimal_places")
        private val KEY_LAST_AGENT_RATES = stringPreferencesKey("last_agent_rates_json")
        private val KEY_AGENT_PRESETS = stringPreferencesKey("agent_presets_json")
        private val KEY_HISTORY = stringPreferencesKey("conversion_history_json")
        private const val MAX_HISTORY = 30
    }

    val settingsFlow: Flow<StoredSettings> = context.dataStore.data.map { prefs ->
        StoredSettings(
            fromId = prefs[KEY_FROM_ID] ?: "GH",
            toId = prefs[KEY_TO_ID] ?: "NG",
            themeMode = prefs[KEY_THEME_MODE]?.let { name ->
                ThemeMode.entries.firstOrNull { it.name == name }
            } ?: ThemeMode.SYSTEM,
            decimals = (prefs[KEY_DECIMALS] ?: 2).coerceIn(0, 4),
            ratesBaseId = prefs[KEY_RATES_BASE_ID] ?: "GH"
        )
    }

    val presetsFlow: Flow<List<AgentPreset>> = context.dataStore.data.map { prefs ->
        val raw = prefs[KEY_AGENT_PRESETS] ?: return@map emptyList()
        try {
            json.decodeFromString(ListSerializer(AgentPreset.serializer()), raw)
        } catch (_: Exception) {
            emptyList()
        }
    }

    val historyFlow: Flow<List<ConversionRecord>> = context.dataStore.data.map { prefs ->
        val raw = prefs[KEY_HISTORY] ?: return@map emptyList()
        try {
            json.decodeFromString(ListSerializer(ConversionRecord.serializer()), raw)
        } catch (_: Exception) {
            emptyList()
        }
    }

    val lastAgentRatesFlow: Flow<Map<String, String>> = context.dataStore.data.map { prefs ->
        val raw = prefs[KEY_LAST_AGENT_RATES] ?: return@map emptyMap()
        try {
            json.decodeFromString(MapSerializer(String.serializer(), String.serializer()), raw)
        } catch (_: Exception) {
            emptyMap()
        }
    }

    suspend fun loadCachedRates(): RateSnapshot? {
        val raw = context.dataStore.data.first()[KEY_CACHED_RATES] ?: return null
        return try {
            json.decodeFromString(RateSnapshot.serializer(), raw)
        } catch (_: Exception) {
            null
        }
    }

    fun loadBundledBaselineRates(): RateSnapshot? {
        return try {
            val raw = context.assets.open("baseline_rates.json")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            ExchangeRateParser.parseOpenErApi(raw)?.copy(
                sourceLabel = "Offline baseline (ExchangeRate-API)",
                isOfflineBaseline = true
            )
        } catch (_: Exception) {
            null
        }
    }

    suspend fun saveCachedRates(snapshot: RateSnapshot) {
        val raw = json.encodeToString(RateSnapshot.serializer(), snapshot)
        context.dataStore.edit { it[KEY_CACHED_RATES] = raw }
    }

    suspend fun saveSelectedPair(fromId: String, toId: String) {
        context.dataStore.edit {
            it[KEY_FROM_ID] = fromId
            it[KEY_TO_ID] = toId
        }
    }

    suspend fun saveRatesBaseId(baseId: String) {
        context.dataStore.edit { it[KEY_RATES_BASE_ID] = baseId }
    }

    suspend fun saveThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[KEY_THEME_MODE] = mode.name }
    }

    suspend fun saveDecimals(decimals: Int) {
        context.dataStore.edit { it[KEY_DECIMALS] = decimals.coerceIn(0, 4) }
    }

    suspend fun saveLastAgentRate(pairKey: String, forwardRate: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[KEY_LAST_AGENT_RATES]?.let {
                try {
                    json.decodeFromString(MapSerializer(String.serializer(), String.serializer()), it)
                } catch (_: Exception) {
                    emptyMap()
                }
            } ?: emptyMap()
            val updated = current + (pairKey to forwardRate)
            prefs[KEY_LAST_AGENT_RATES] = json.encodeToString(
                MapSerializer(String.serializer(), String.serializer()),
                updated
            )
        }
    }

    suspend fun addOrUpdatePreset(preset: AgentPreset) {
        context.dataStore.edit { prefs ->
            val current = prefs[KEY_AGENT_PRESETS]?.let {
                try {
                    json.decodeFromString(ListSerializer(AgentPreset.serializer()), it)
                } catch (_: Exception) {
                    emptyList()
                }
            } ?: emptyList()
            val updated = listOf(preset) + current.filterNot { it.id == preset.id }
            prefs[KEY_AGENT_PRESETS] = json.encodeToString(
                ListSerializer(AgentPreset.serializer()),
                updated
            )
        }
    }

    suspend fun deletePreset(id: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[KEY_AGENT_PRESETS]?.let {
                try {
                    json.decodeFromString(ListSerializer(AgentPreset.serializer()), it)
                } catch (_: Exception) {
                    emptyList()
                }
            } ?: emptyList()
            val updated = current.filterNot { it.id == id }
            prefs[KEY_AGENT_PRESETS] = json.encodeToString(
                ListSerializer(AgentPreset.serializer()),
                updated
            )
        }
    }

    suspend fun addHistoryRecord(record: ConversionRecord) {
        context.dataStore.edit { prefs ->
            val current = prefs[KEY_HISTORY]?.let {
                try {
                    json.decodeFromString(ListSerializer(ConversionRecord.serializer()), it)
                } catch (_: Exception) {
                    emptyList()
                }
            } ?: emptyList()
            val deduplicated = current.filterNot {
                it.mode == record.mode &&
                    it.fromCode == record.fromCode &&
                    it.toCode == record.toCode &&
                    it.inputAmount == record.inputAmount &&
                    it.rateUsed == record.rateUsed
            }
            val updated = (listOf(record) + deduplicated).take(MAX_HISTORY)
            prefs[KEY_HISTORY] = json.encodeToString(
                ListSerializer(ConversionRecord.serializer()),
                updated
            )
        }
    }

    suspend fun clearHistory() {
        context.dataStore.edit { it.remove(KEY_HISTORY) }
    }
}
