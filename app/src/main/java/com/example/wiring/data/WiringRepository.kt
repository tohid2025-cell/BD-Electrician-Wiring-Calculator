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
import com.example.wiring.model.ClientProject
import com.example.wiring.model.LoadItem
import com.example.wiring.model.Room
import com.example.wiring.model.TariffConfig
import com.example.wiring.model.WiringRules
import com.example.wiring.model.defaultRooms
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.wireGuideStore by preferencesDataStore(name = "wireguide_prefs")

class WiringRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language_code")
        val SAVED_LOADS = stringPreferencesKey("saved_loads_json")
        val SAVED_ROOMS = stringPreferencesKey("saved_rooms_json")
        val SAVED_TARIFF = stringPreferencesKey("saved_tariff_json")
        val SAVED_PROJECTS = stringPreferencesKey("saved_projects_json")
        val ACTIVE_PROJECT_ID = stringPreferencesKey("active_project_id")
        val ALLOWED_LOAD_KW = stringPreferencesKey("allowed_load_kw_text")
        val OPTIONAL_VAT_PCT = stringPreferencesKey("optional_vat_pct_text")
        val OPTIONAL_DEMAND_TK = stringPreferencesKey("optional_demand_tk_text")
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

    suspend fun loadTariff(): TariffConfig {
        val prefs = context.wireGuideStore.data.first()
        val raw = prefs[Keys.SAVED_TARIFF] ?: readAsset("tariff.json")
        return ConfigParser.parseTariff(raw)
    }

    suspend fun saveTariff(tariff: TariffConfig) {
        context.wireGuideStore.edit { it[Keys.SAVED_TARIFF] = ConfigParser.encodeTariff(tariff) }
    }

    suspend fun resetTariffToAsset(): TariffConfig {
        context.wireGuideStore.edit { it.remove(Keys.SAVED_TARIFF) }
        return ConfigParser.parseTariff(readAsset("tariff.json"))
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

    suspend fun loadRooms(): List<Room> {
        val json = context.wireGuideStore.data.map { it[Keys.SAVED_ROOMS] }.first()
        return if (!json.isNullOrBlank()) {
            ConfigParser.decodeRooms(json) ?: defaultRooms()
        } else {
            defaultRooms()
        }
    }

    suspend fun saveRooms(rooms: List<Room>) {
        context.wireGuideStore.edit { it[Keys.SAVED_ROOMS] = ConfigParser.encodeRooms(rooms) }
    }

    suspend fun loadSavedLoads(fallback: List<LoadItem> = emptyList()): List<LoadItem> {
        val json = context.wireGuideStore.data.map { it[Keys.SAVED_LOADS] }.first()
        return if (json != null) {
            ConfigParser.decodeLoadsAllowEmpty(json)
        } else {
            fallback
        }
    }

    suspend fun saveLoads(loads: List<LoadItem>) {
        context.wireGuideStore.edit { it[Keys.SAVED_LOADS] = ConfigParser.encodeLoads(loads) }
    }

    suspend fun loadAllowedLoadKw(): Double? {
        val raw = context.wireGuideStore.data.map { it[Keys.ALLOWED_LOAD_KW] }.first()
        return raw?.toDoubleOrNull()?.takeIf { it > 0.0 }
    }

    suspend fun saveAllowedLoadKw(value: Double?) {
        context.wireGuideStore.edit { prefs ->
            if (value == null || value <= 0.0) {
                prefs.remove(Keys.ALLOWED_LOAD_KW)
            } else {
                prefs[Keys.ALLOWED_LOAD_KW] = value.toString()
            }
        }
    }

    suspend fun loadOptionalBillExtras(): Pair<Double?, Double?> {
        val prefs = context.wireGuideStore.data.first()
        val vat = prefs[Keys.OPTIONAL_VAT_PCT]?.toDoubleOrNull()?.takeIf { it >= 0.0 }
        val demand = prefs[Keys.OPTIONAL_DEMAND_TK]?.toDoubleOrNull()?.takeIf { it >= 0.0 }
        return vat to demand
    }

    suspend fun saveOptionalBillExtras(vatPct: Double?, demandTk: Double?) {
        context.wireGuideStore.edit { prefs ->
            if (vatPct == null) prefs.remove(Keys.OPTIONAL_VAT_PCT)
            else prefs[Keys.OPTIONAL_VAT_PCT] = vatPct.toString()

            if (demandTk == null) prefs.remove(Keys.OPTIONAL_DEMAND_TK)
            else prefs[Keys.OPTIONAL_DEMAND_TK] = demandTk.toString()
        }
    }

    suspend fun loadProjects(): List<ClientProject> {
        val json = context.wireGuideStore.data.map { it[Keys.SAVED_PROJECTS] }.first()
        return if (!json.isNullOrBlank()) ConfigParser.decodeProjects(json) else emptyList()
    }

    suspend fun saveProjects(projects: List<ClientProject>) {
        context.wireGuideStore.edit { it[Keys.SAVED_PROJECTS] = ConfigParser.encodeProjects(projects) }
    }

    suspend fun loadActiveProjectId(): String? =
        context.wireGuideStore.data.map { it[Keys.ACTIVE_PROJECT_ID] }.first()

    suspend fun saveActiveProjectId(id: String?) {
        context.wireGuideStore.edit { prefs ->
            if (id.isNullOrBlank()) prefs.remove(Keys.ACTIVE_PROJECT_ID)
            else prefs[Keys.ACTIVE_PROJECT_ID] = id
        }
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
