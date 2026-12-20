package com.example.wiring.data

import android.content.Context
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.wiring.model.AppLanguage
import com.example.wiring.model.AppSettings
import com.example.wiring.model.LoadItem
import com.example.wiring.model.WiringRules
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.wireGuideStore by preferencesDataStore(name = "wireguide_prefs")

class WiringRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language_code")
        val SAVED_LOADS = stringPreferencesKey("saved_loads_json")
        val REMOTE_SETTINGS = stringPreferencesKey("cached_settings_json")
        val REMOTE_RULES = stringPreferencesKey("cached_rules_json")
        val LAST_UPDATE_CHECK_MS = longPreferencesKey("last_update_check_ms")
        val OVERRIDE_SANCTIONED_W = intPreferencesKey("override_sanctioned_w")
        val OVERRIDE_DIVERSITY = doublePreferencesKey("override_diversity")
        val OVERRIDE_VOLTAGE = intPreferencesKey("override_voltage")
        val OVERRIDE_MARGIN = doublePreferencesKey("override_margin")
    }

    private fun readAsset(path: String): String =
        context.assets.open(path).bufferedReader().use { it.readText() }

    suspend fun loadInitialSettings(): AppSettings {
        val prefs = context.wireGuideStore.data.first()
        val raw = prefs[Keys.REMOTE_SETTINGS] ?: readAsset("config/settings.json")
        return ConfigParser.parseSettings(raw)
    }

    suspend fun loadInitialRules(): WiringRules {
        val prefs = context.wireGuideStore.data.first()
        val raw = prefs[Keys.REMOTE_RULES] ?: readAsset("config/wiring_rules.json")
        val base = ConfigParser.parseWiringRules(raw)
        return base.copy(
            sanctionedLoadLimitW = prefs[Keys.OVERRIDE_SANCTIONED_W] ?: base.sanctionedLoadLimitW,
            defaultDiversityFactor = prefs[Keys.OVERRIDE_DIVERSITY] ?: base.defaultDiversityFactor,
            supplyVoltageV = prefs[Keys.OVERRIDE_VOLTAGE] ?: base.supplyVoltageV,
            safetyMarginFactor = prefs[Keys.OVERRIDE_MARGIN] ?: base.safetyMarginFactor
        )
    }

    suspend fun loadLanguage(defaultLang: AppLanguage): AppLanguage {
        val code = context.wireGuideStore.data.map { it[Keys.LANGUAGE] }.first()
        return when (code) {
            "en" -> AppLanguage.EN
            "bn" -> AppLanguage.BN
            else -> defaultLang
        }
    }

    suspend fun saveLanguage(language: AppLanguage) {
        context.wireGuideStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun loadSavedLoads(fallback: List<LoadItem>): List<LoadItem> {
        val json = context.wireGuideStore.data.map { it[Keys.SAVED_LOADS] }.first()
        return if (!json.isNullOrBlank()) {
            ConfigParser.decodeLoads(json) ?: fallback
        } else {
            fallback
        }
    }

    suspend fun saveLoads(loads: List<LoadItem>) {
        context.wireGuideStore.edit { it[Keys.SAVED_LOADS] = ConfigParser.encodeLoads(loads) }
    }

    suspend fun saveRuleOverrides(
        voltageV: Int,
        sanctionedW: Int,
        diversityFactor: Double,
        safetyMarginFactor: Double
    ) {
        context.wireGuideStore.edit { prefs ->
            prefs[Keys.OVERRIDE_VOLTAGE] = voltageV
            prefs[Keys.OVERRIDE_SANCTIONED_W] = sanctionedW
            prefs[Keys.OVERRIDE_DIVERSITY] = diversityFactor
            prefs[Keys.OVERRIDE_MARGIN] = safetyMarginFactor
        }
    }

    suspend fun resetRuleOverrides(): WiringRules {
        context.wireGuideStore.edit { prefs ->
            prefs.remove(Keys.OVERRIDE_VOLTAGE)
            prefs.remove(Keys.OVERRIDE_SANCTIONED_W)
            prefs.remove(Keys.OVERRIDE_DIVERSITY)
            prefs.remove(Keys.OVERRIDE_MARGIN)
            prefs.remove(Keys.REMOTE_RULES)
        }
        return ConfigParser.parseWiringRules(readAsset("config/wiring_rules.json"))
    }

    suspend fun cacheRemoteSettings(json: String) {
        context.wireGuideStore.edit { it[Keys.REMOTE_SETTINGS] = json }
    }

    suspend fun cacheRemoteRules(json: String) {
        context.wireGuideStore.edit { it[Keys.REMOTE_RULES] = json }
    }

    suspend fun getLastUpdateCheckMs(): Long =
        context.wireGuideStore.data.map { it[Keys.LAST_UPDATE_CHECK_MS] ?: 0L }.first()

    suspend fun setLastUpdateCheckMs(ms: Long) {
        context.wireGuideStore.edit { it[Keys.LAST_UPDATE_CHECK_MS] = ms }
    }
}
