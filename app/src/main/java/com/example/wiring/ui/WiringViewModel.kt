package com.example.wiring.ui

import android.app.Application
import android.content.pm.PackageManager
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.wiring.data.ConfigSyncResult
import com.example.wiring.data.UpdateCheckResult
import com.example.wiring.data.UpdateManager
import com.example.wiring.data.WiringRepository
import com.example.wiring.logic.WiringCalculator
import com.example.wiring.model.AppLanguage
import com.example.wiring.model.AppSettings
import com.example.wiring.model.LoadCategory
import com.example.wiring.model.LoadItem
import com.example.wiring.model.VersionInfo
import com.example.wiring.model.WiringPlan
import com.example.wiring.model.WiringRules
import com.example.wiring.model.defaultSampleLoads
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

enum class AppTab {
    LOADS,
    PLAN,
    GUIDE,
    MORE
}

data class WireGuideUiState(
    val language: AppLanguage = AppLanguage.BN,
    val selectedTab: AppTab = AppTab.LOADS,
    val settings: AppSettings = AppSettings(),
    val rules: WiringRules = WiringRules(),
    val loads: List<LoadItem> = defaultSampleLoads(),
    val plan: WiringPlan = WiringCalculator.calculate(defaultSampleLoads(), WiringRules()),
    val installedVersionCode: Int = 1,
    val installedVersionName: String = "1.0.0",
    val isCheckingUpdate: Boolean = false,
    val isSyncingConfig: Boolean = false,
    val isDownloadingApk: Boolean = false,
    val downloadProgress: Int = 0,
    val availableUpdate: VersionInfo? = null,
    val statusBanner: String? = null,
    val isLoading: Boolean = true
)

class WiringViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WiringRepository(application)
    private val updateManager = UpdateManager(application)

    private val _uiState = MutableStateFlow(WireGuideUiState())
    val uiState: StateFlow<WireGuideUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val (vCode, vName) = readInstalledVersion()
            val settings = repository.loadInitialSettings()
            val rules = repository.loadInitialRules()
            val lang = repository.loadLanguage(settings.defaultLanguage)
            val savedLoads = repository.loadSavedLoads(rules.defaultLoads)
            val plan = WiringCalculator.calculate(savedLoads, rules)

            _uiState.update {
                it.copy(
                    language = lang,
                    settings = settings,
                    rules = rules,
                    loads = savedLoads,
                    plan = plan,
                    installedVersionCode = vCode,
                    installedVersionName = vName,
                    isLoading = false
                )
            }

            // Daily background update check on app start
            val now = System.currentTimeMillis()
            val lastCheck = repository.getLastUpdateCheckMs()
            val oneDayMs = 24L * 60L * 60L * 1000L
            if (now - lastCheck >= oneDayMs && updateManager.isUrlConfigured(settings.versionUrl)) {
                checkForUpdates(silent = true)
            }
        }
    }

    private fun readInstalledVersion(): Pair<Int, String> {
        return try {
            val app = getApplication<Application>()
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                app.packageManager.getPackageInfo(
                    app.packageName,
                    PackageManager.PackageInfoFlags.of(0)
                )
            } else {
                @Suppress("DEPRECATION")
                app.packageManager.getPackageInfo(app.packageName, 0)
            }
            val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                info.longVersionCode.toInt()
            } else {
                @Suppress("DEPRECATION")
                info.versionCode
            }
            code to (info.versionName ?: "1.0.0")
        } catch (_: Exception) {
            1 to "1.0.0"
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun toggleLanguage() {
        val next = if (_uiState.value.language == AppLanguage.BN) AppLanguage.EN else AppLanguage.BN
        _uiState.update { it.copy(language = next) }
        viewModelScope.launch { repository.saveLanguage(next) }
    }

    fun adjustQuantity(itemId: String, delta: Int) {
        val updated = _uiState.value.loads.mapNotNull { item ->
            if (item.id != itemId) item
            else {
                val newQty = item.quantity + delta
                if (newQty <= 0) null else item.copy(quantity = newQty.coerceAtMost(99))
            }
        }
        applyLoads(updated)
    }

    fun upsertLoad(
        existingId: String?,
        nameEn: String,
        nameBn: String,
        category: LoadCategory,
        wattageW: Int,
        quantity: Int
    ) {
        val cleanW = wattageW.coerceIn(1, 20000)
        val cleanQ = quantity.coerceIn(1, 99)
        val finalEn = nameEn.trim().ifBlank { nameBn.trim().ifBlank { category.name } }
        val finalBn = nameBn.trim().ifBlank { finalEn }

        val updated = if (existingId == null) {
            _uiState.value.loads + LoadItem(
                id = "custom_${UUID.randomUUID().toString().take(8)}",
                nameEn = finalEn,
                nameBn = finalBn,
                category = category,
                wattageW = cleanW,
                quantity = cleanQ
            )
        } else {
            _uiState.value.loads.map {
                if (it.id == existingId) {
                    it.copy(
                        nameEn = finalEn,
                        nameBn = finalBn,
                        category = category,
                        wattageW = cleanW,
                        quantity = cleanQ
                    )
                } else it
            }
        }
        applyLoads(updated)
    }

    fun deleteLoad(itemId: String) {
        applyLoads(_uiState.value.loads.filterNot { it.id == itemId })
    }

    fun resetToDefaultLoads() {
        applyLoads(_uiState.value.rules.defaultLoads)
        showStatus(
            AppStrings.t(
                _uiState.value.language,
                "উদাহরণের লোড তালিকা পুনরুদ্ধার করা হয়েছে।",
                "Default example loads restored."
            )
        )
    }

    fun updateRuleSettings(
        voltageV: Int,
        sanctionedLoadW: Int,
        diversityFactor: Double,
        safetyMarginPercent: Int
    ) {
        val cleanV = voltageV.coerceIn(100, 440)
        val cleanS = sanctionedLoadW.coerceIn(500, 100000)
        val cleanD = diversityFactor.coerceIn(0.3, 1.0)
        val cleanM = (1.0 + safetyMarginPercent.coerceIn(0, 100) / 100.0)

        val newRules = _uiState.value.rules.copy(
            supplyVoltageV = cleanV,
            sanctionedLoadLimitW = cleanS,
            defaultDiversityFactor = cleanD,
            safetyMarginFactor = cleanM
        )
        val newPlan = WiringCalculator.calculate(_uiState.value.loads, newRules)
        _uiState.update { it.copy(rules = newRules, plan = newPlan) }

        viewModelScope.launch {
            repository.saveRuleOverrides(cleanV, cleanS, cleanD, cleanM)
        }
        showStatus(
            AppStrings.t(
                _uiState.value.language,
                "সাপ্লাই সেটিংস সংরক্ষিত হয়েছে।",
                "Supply settings saved."
            )
        )
    }

    fun resetRulesToConfigFile() {
        viewModelScope.launch {
            val rules = repository.resetRuleOverrides()
            val plan = WiringCalculator.calculate(_uiState.value.loads, rules)
            _uiState.update { it.copy(rules = rules, plan = plan) }
            showStatus(
                AppStrings.t(
                    _uiState.value.language,
                    "config/wiring_rules.json এর মূল নিয়ম ফিরিয়ে আনা হয়েছে।",
                    "Reset to bundled config/wiring_rules.json rules."
                )
            )
        }
    }

    fun checkForUpdates(silent: Boolean = false) {
        val current = _uiState.value
        if (current.isCheckingUpdate) return
        _uiState.update { it.copy(isCheckingUpdate = true) }

        viewModelScope.launch {
            val result = updateManager.checkForAppUpdate(
                versionUrl = current.settings.versionUrl,
                installedVersionCode = current.installedVersionCode,
                installedVersionName = current.installedVersionName
            )
            repository.setLastUpdateCheckMs(System.currentTimeMillis())

            _uiState.update { state ->
                val msg = when (result) {
                    is UpdateCheckResult.UpdateAvailable -> null
                    is UpdateCheckResult.UpToDate ->
                        if (silent) null else AppStrings.t(
                            state.language,
                            "আপনি সর্বশেষ সংস্করণ (${result.currentVersionName}) ব্যবহার করছেন।",
                            "You are on the latest version (${result.currentVersionName})."
                        )
                    UpdateCheckResult.NotConfigured ->
                        if (silent) null else AppStrings.t(
                            state.language,
                            "আপডেট URL এখনো সেট করা হয়নি (config/settings.json এ <user>/<repo> পরিবর্তন করুন)।",
                            "Update URL is still a placeholder. Set <user>/<repo> in config/settings.json."
                        )
                    is UpdateCheckResult.Error ->
                        if (silent) null else AppStrings.t(
                            state.language,
                            "আপডেট যাচাই ব্যর্থ: ${result.message}",
                            "Update check failed: ${result.message}"
                        )
                }
                state.copy(
                    isCheckingUpdate = false,
                    availableUpdate = (result as? UpdateCheckResult.UpdateAvailable)?.versionInfo,
                    statusBanner = msg ?: state.statusBanner
                )
            }
        }
    }

    fun syncRemoteConfig() {
        val current = _uiState.value
        if (current.isSyncingConfig) return
        _uiState.update { it.copy(isSyncingConfig = true) }

        viewModelScope.launch {
            val result = updateManager.syncRemoteConfigs(
                current.settings.settingsUrl,
                current.settings.wiringRulesUrl
            )
            when (result) {
                is ConfigSyncResult.Synced -> {
                    var updatedSettings = current.settings
                    var updatedRules = current.rules
                    result.settingsJson?.let { json ->
                        repository.cacheRemoteSettings(json)
                        updatedSettings = com.example.wiring.data.ConfigParser.parseSettings(json)
                    }
                    result.rulesJson?.let { json ->
                        repository.cacheRemoteRules(json)
                        updatedRules = com.example.wiring.data.ConfigParser.parseWiringRules(json)
                    }
                    val plan = WiringCalculator.calculate(current.loads, updatedRules)
                    _uiState.update {
                        it.copy(
                            isSyncingConfig = false,
                            settings = updatedSettings,
                            rules = updatedRules,
                            plan = plan,
                            statusBanner = AppStrings.t(
                                it.language,
                                "GitHub থেকে নতুন কনফিগারেশন সিঙ্ক হয়েছে।",
                                "Synced latest config from GitHub main branch."
                            )
                        )
                    }
                }
                ConfigSyncResult.NotConfigured -> {
                    _uiState.update {
                        it.copy(
                            isSyncingConfig = false,
                            statusBanner = AppStrings.t(
                                it.language,
                                "রিমোট কনফিগ URL এখনো প্লেসহোল্ডার (<user>/<repo>) অবস্থায় আছে।",
                                "Remote config URL is still a placeholder (<user>/<repo>)."
                            )
                        )
                    }
                }
                is ConfigSyncResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSyncingConfig = false,
                            statusBanner = AppStrings.t(
                                it.language,
                                "সিঙ্ক ব্যর্থ: ${result.message}",
                                "Sync failed: ${result.message}"
                            )
                        )
                    }
                }
            }
        }
    }

    fun dismissUpdateDialog() {
        _uiState.update { it.copy(availableUpdate = null, isDownloadingApk = false, downloadProgress = 0) }
    }

    fun startApkUpdate(versionInfo: VersionInfo) {
        if (_uiState.value.isDownloadingApk) return
        _uiState.update { it.copy(isDownloadingApk = true, downloadProgress = 0) }
        viewModelScope.launch {
            val res = updateManager.downloadAndLaunchInstaller(
                apkUrl = versionInfo.apkUrl,
                assetName = _uiState.value.settings.releaseApkAssetName
            ) { pct ->
                _uiState.update { it.copy(downloadProgress = pct) }
            }
            _uiState.update { state ->
                if (res.isSuccess) {
                    state.copy(
                        isDownloadingApk = false,
                        availableUpdate = null,
                        statusBanner = AppStrings.t(
                            state.language,
                            "ইনস্টলার খোলা হয়েছে। সম্পন্ন করতে একবার 'Install' চাপুন।",
                            "Installer opened. Tap 'Install' once to finish updating."
                        )
                    )
                } else {
                    state.copy(
                        isDownloadingApk = false,
                        statusBanner = AppStrings.t(
                            state.language,
                            "ডাউনলোড ব্যর্থ: ${res.exceptionOrNull()?.localizedMessage ?: "Error"}",
                            "Download failed: ${res.exceptionOrNull()?.localizedMessage ?: "Error"}"
                        )
                    )
                }
            }
        }
    }

    fun clearStatusBanner() {
        _uiState.update { it.copy(statusBanner = null) }
    }

    private fun showStatus(msg: String) {
        _uiState.update { it.copy(statusBanner = msg) }
    }

    private fun applyLoads(newLoads: List<LoadItem>) {
        val newPlan = WiringCalculator.calculate(newLoads, _uiState.value.rules)
        _uiState.update { it.copy(loads = newLoads, plan = newPlan) }
        viewModelScope.launch { repository.saveLoads(newLoads) }
    }
}

// TODO: PART 2 — bill calculator (per-unit tariff from settings.json, bill estimate, token cost). Waiting for user input.
