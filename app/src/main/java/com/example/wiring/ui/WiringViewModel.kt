package com.example.wiring.ui

import android.app.Application
import android.content.pm.PackageManager
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.wiring.data.ApkDownloadInstallResult
import com.example.wiring.data.ConfigParser
import com.example.wiring.data.ConfigSyncResult
import com.example.wiring.data.ExportFormat
import com.example.wiring.data.ProjectExporter
import com.example.wiring.data.UpdateCheckResult
import com.example.wiring.data.UpdateManager
import com.example.wiring.data.WiringRepository
import com.example.wiring.logic.BillCalculator
import com.example.wiring.logic.WiringCalculator
import com.example.wiring.model.AppLanguage
import com.example.wiring.model.AppSettings
import com.example.wiring.model.BillEstimate
import com.example.wiring.model.ClientProject
import com.example.wiring.model.LoadBadgeStatus
import com.example.wiring.model.LoadCategory
import com.example.wiring.model.LoadItem
import com.example.wiring.model.Room
import com.example.wiring.model.RoomSummary
import com.example.wiring.model.TariffConfig
import com.example.wiring.model.TariffSlab
import com.example.wiring.model.VersionInfo
import com.example.wiring.model.WiringPlan
import com.example.wiring.model.WiringRules
import com.example.wiring.model.defaultRooms
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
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
    val tariff: TariffConfig = TariffConfig(),
    val rooms: List<Room> = defaultRooms(),
    val selectedRoomId: String = "all",
    // Start EMPTY — ask user one item at a time ("আপনার বাসায় কি কি চলে?")
    val loads: List<LoadItem> = emptyList(),
    val roomSummaries: List<RoomSummary> = BillCalculator.calculateRoomSummaries(defaultRooms(), emptyList()),
    val plan: WiringPlan = WiringCalculator.calculate(emptyList(), WiringRules()),
    val bill: BillEstimate = BillCalculator.calculateBill(emptyList(), TariffConfig()),
    val allowedLoadKw: Double? = null,
    val totalCurrentA: Double = 0.0,
    val loadBadgeStatus: LoadBadgeStatus? = null,
    val optionalVatPercent: Double? = null,
    val optionalDemandChargeTk: Double? = null,
    val projects: List<ClientProject> = emptyList(),
    val activeProjectId: String? = null,
    val activeProjectName: String = "",
    val isExporting: Boolean = false,
    val showAboutScreen: Boolean = false,
    val installedVersionCode: Int = 1,
    val installedVersionName: String = "1.0.0",
    val isCheckingUpdate: Boolean = false,
    val isDownloadingApk: Boolean = false,
    val downloadProgress: Int = 0,
    val downloadedBytes: Long = 0L,
    val totalDownloadBytes: Long = 0L,
    val availableUpdate: VersionInfo? = null,
    val updateErrorBn: String? = null,
    val lastUpdateStatusBn: String? = null,
    val pendingInstallApk: File? = null,
    val showInstallPermissionDialog: Boolean = false,
    val updateLogs: List<String> = emptyList(),
    val isSyncingConfig: Boolean = false,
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
            val tariff = repository.loadTariff()
            val lang = repository.loadLanguage(settings.defaultLanguage)
            val rooms = repository.loadRooms()
            // Never assume bulk loads like "4 AC, 5 LED" — start empty until user enters items
            val savedLoads = repository.loadSavedLoads(emptyList())
            val allowedLoadKw = repository.loadAllowedLoadKw()
            val (vatPct, demandTk) = repository.loadOptionalBillExtras()
            val projects = repository.loadProjects()
            val activeProjectId = repository.loadActiveProjectId()
            val activeName = projects.firstOrNull { it.id == activeProjectId }?.name ?: ""

            val normalizedLoads = ensureLoadsHaveValidRoom(savedLoads, rooms)
            val plan = WiringCalculator.calculate(normalizedLoads, rules)
            val bill = BillCalculator.calculateBill(normalizedLoads, tariff, vatPct, demandTk)
            val roomSummaries = BillCalculator.calculateRoomSummaries(rooms, normalizedLoads)
            val currentA = BillCalculator.calculateTotalCurrentA(plan.mainLine.totalConnectedWatts, rules.supplyVoltageV)
            val badge = BillCalculator.evaluateLoadBadge(plan.mainLine.totalConnectedWatts, allowedLoadKw)

            _uiState.update {
                it.copy(
                    language = lang,
                    settings = settings,
                    rules = rules,
                    tariff = tariff,
                    rooms = rooms,
                    loads = normalizedLoads,
                    roomSummaries = roomSummaries,
                    plan = plan,
                    bill = bill,
                    allowedLoadKw = allowedLoadKw,
                    totalCurrentA = currentA,
                    loadBadgeStatus = badge,
                    optionalVatPercent = vatPct,
                    optionalDemandChargeTk = demandTk,
                    projects = projects,
                    activeProjectId = activeProjectId?.takeIf { id -> projects.any { it.id == id } },
                    activeProjectName = activeName,
                    installedVersionCode = vCode,
                    installedVersionName = vName,
                    isLoading = false
                )
            }

            // Always check config/version.json on app start (Phase 4 #12)
            checkForUpdates(silent = true)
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

    private fun appendUpdateLog(line: String) {
        _uiState.update { state ->
            val updated = (listOf(line) + state.updateLogs).take(30)
            state.copy(updateLogs = updated)
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun setAboutScreenVisible(visible: Boolean) {
        _uiState.update { it.copy(showAboutScreen = visible) }
    }

    fun toggleLanguage() {
        val next = if (_uiState.value.language == AppLanguage.BN) AppLanguage.EN else AppLanguage.BN
        _uiState.update { it.copy(language = next) }
        viewModelScope.launch { repository.saveLanguage(next) }
    }

    // --- Rooms ---
    fun selectRoom(roomId: String) {
        _uiState.update { it.copy(selectedRoomId = roomId) }
    }

    fun addRoom(nameBn: String) {
        val clean = nameBn.trim()
        if (clean.isEmpty()) return
        val newRoom = Room(
            id = "room_${UUID.randomUUID().toString().take(8)}",
            nameBn = clean,
            nameEn = clean,
            isDefault = false
        )
        val updatedRooms = _uiState.value.rooms + newRoom
        _uiState.update { state ->
            recomputeState(state.copy(rooms = updatedRooms, selectedRoomId = newRoom.id))
        }
        viewModelScope.launch { repository.saveRooms(updatedRooms) }
        showStatus("নতুন ঘর যোগ হয়েছে: $clean")
    }

    fun deleteCustomRoom(roomId: String) {
        val state = _uiState.value
        val room = state.rooms.firstOrNull { it.id == roomId } ?: return
        if (room.isDefault) return
        val updatedRooms = state.rooms.filterNot { it.id == roomId }
        val fallbackId = updatedRooms.firstOrNull()?.id ?: "living"
        val updatedLoads = state.loads.map { load ->
            if (load.roomId == roomId) load.copy(roomId = fallbackId) else load
        }
        val nextSelected = if (state.selectedRoomId == roomId) "all" else state.selectedRoomId
        _uiState.update { s ->
            recomputeState(
                s.copy(
                    rooms = updatedRooms,
                    loads = updatedLoads,
                    selectedRoomId = nextSelected
                )
            )
        }
        viewModelScope.launch {
            repository.saveRooms(updatedRooms)
            repository.saveLoads(updatedLoads)
        }
        showStatus("ঘর মুছে ফেলা হয়েছে: ${room.nameBn}")
    }

    // --- Loads ---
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
        quantity: Int,
        roomId: String,
        hoursPerDay: Double
    ) {
        val cleanW = wattageW.coerceIn(1, 20000)
        val cleanQ = quantity.coerceIn(1, 99)
        val cleanH = hoursPerDay.coerceIn(0.0, 24.0)
        val finalEn = nameEn.trim().ifBlank { nameBn.trim().ifBlank { category.name } }
        val finalBn = nameBn.trim().ifBlank { finalEn }
        val validRoomId = roomId.takeIf { id -> _uiState.value.rooms.any { it.id == id } }
            ?: _uiState.value.rooms.firstOrNull()?.id
            ?: "living"

        val updated = if (existingId == null) {
            _uiState.value.loads + LoadItem(
                id = "item_${UUID.randomUUID().toString().take(8)}",
                nameEn = finalEn,
                nameBn = finalBn,
                category = category,
                wattageW = cleanW,
                quantity = cleanQ,
                roomId = validRoomId,
                hoursPerDay = cleanH
            )
        } else {
            _uiState.value.loads.map {
                if (it.id == existingId) {
                    it.copy(
                        nameEn = finalEn,
                        nameBn = finalBn,
                        category = category,
                        wattageW = cleanW,
                        quantity = cleanQ,
                        roomId = validRoomId,
                        hoursPerDay = cleanH
                    )
                } else it
            }
        }
        applyLoads(updated)
        if (existingId == null) {
            showStatus("$finalBn যোগ হয়েছে! আপনার বাসায় আর কি কি চলে?")
        }
    }

    fun deleteLoad(itemId: String) {
        applyLoads(_uiState.value.loads.filterNot { it.id == itemId })
    }

    fun clearAllLoads() {
        applyLoads(emptyList())
        _uiState.update { it.copy(selectedRoomId = "all") }
        showStatus("সব আইটেম মুছে ফেলা হয়েছে।")
    }

    // --- Allowed load (empty by default, controls badge visibility) & optional bill extras ---
    fun saveAllowedLoadKw(rawText: String) {
        val clean = rawText.trim()
        val value = if (clean.isEmpty()) null else clean.toDoubleOrNull()?.takeIf { it > 0.0 }
        _uiState.update { state ->
            recomputeState(state.copy(allowedLoadKw = value))
        }
        viewModelScope.launch { repository.saveAllowedLoadKw(value) }
        showStatus(
            if (value == null) "অনুমোদিত লোড (kW) খালি রাখা হয়েছে — ব্যাজ লুকানো থাকবে।"
            else "অনুমোদিত লোড সংরক্ষিত হয়েছে: $value kW"
        )
    }

    fun saveOptionalBillExtras(vatText: String, demandText: String) {
        val vat = vatText.trim().takeIf { it.isNotEmpty() }?.toDoubleOrNull()?.coerceIn(0.0, 100.0)
        val demand = demandText.trim().takeIf { it.isNotEmpty() }?.toDoubleOrNull()?.coerceIn(0.0, 100000.0)
        _uiState.update { state ->
            recomputeState(
                state.copy(
                    optionalVatPercent = vat,
                    optionalDemandChargeTk = demand
                )
            )
        }
        viewModelScope.launch { repository.saveOptionalBillExtras(vat, demand) }
        showStatus("ঐচ্ছিক ভ্যাট ও ডিমান্ড চার্জ সংরক্ষিত হয়েছে (মূল হিসাবের বাইরে রাখা হয়)।")
    }

    // --- Tariff Slabs ---
    fun saveTariffConfig(slabs: List<TariffSlab>) {
        val updatedTariff = _uiState.value.tariff.copy(slabs = slabs)
        _uiState.update { state -> recomputeState(state.copy(tariff = updatedTariff)) }
        viewModelScope.launch { repository.saveTariff(updatedTariff) }
        showStatus("ট্যারিফ স্ল্যাব সংরক্ষিত হয়েছে।")
    }

    fun resetTariffToAsset() {
        viewModelScope.launch {
            val base = repository.resetTariffToAsset()
            _uiState.update { state -> recomputeState(state.copy(tariff = base)) }
            showStatus("tariff.json-এর মূল রেট ফিরিয়ে আনা হয়েছে।")
        }
    }

    // --- Client Projects ---
    fun saveCurrentAsProject(name: String) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        val s = _uiState.value
        val existingIdx = s.projects.indexOfFirst { it.name.equals(cleanName, ignoreCase = true) }
        val projectId = if (existingIdx >= 0) s.projects[existingIdx].id else "proj_${UUID.randomUUID().toString().take(8)}"
        val project = ClientProject(
            id = projectId,
            name = cleanName,
            updatedAtMs = System.currentTimeMillis(),
            rooms = s.rooms,
            loads = s.loads,
            allowedLoadKw = s.allowedLoadKw,
            optionalVatPercent = s.optionalVatPercent,
            optionalDemandChargeTk = s.optionalDemandChargeTk
        )
        val updatedList = if (existingIdx >= 0) {
            s.projects.toMutableList().apply { set(existingIdx, project) }
        } else {
            listOf(project) + s.projects
        }
        _uiState.update {
            it.copy(
                projects = updatedList,
                activeProjectId = projectId,
                activeProjectName = cleanName
            )
        }
        viewModelScope.launch {
            repository.saveProjects(updatedList)
            repository.saveActiveProjectId(projectId)
        }
        showStatus("প্রজেক্ট সংরক্ষিত হয়েছে: $cleanName")
    }

    fun loadProject(project: ClientProject) {
        val validRooms = project.rooms.ifEmpty { defaultRooms() }
        val validLoads = ensureLoadsHaveValidRoom(project.loads, validRooms)
        _uiState.update { state ->
            recomputeState(
                state.copy(
                    rooms = validRooms,
                    loads = validLoads,
                    selectedRoomId = "all",
                    allowedLoadKw = project.allowedLoadKw,
                    optionalVatPercent = project.optionalVatPercent,
                    optionalDemandChargeTk = project.optionalDemandChargeTk,
                    activeProjectId = project.id,
                    activeProjectName = project.name
                )
            )
        }
        viewModelScope.launch {
            repository.saveRooms(validRooms)
            repository.saveLoads(validLoads)
            repository.saveAllowedLoadKw(project.allowedLoadKw)
            repository.saveOptionalBillExtras(project.optionalVatPercent, project.optionalDemandChargeTk)
            repository.saveActiveProjectId(project.id)
        }
        showStatus("প্রজেক্ট লোড করা হয়েছে: ${project.name}")
    }

    fun deleteProject(projectId: String) {
        val s = _uiState.value
        val target = s.projects.firstOrNull { it.id == projectId } ?: return
        val updated = s.projects.filterNot { it.id == projectId }
        val nextActiveId = if (s.activeProjectId == projectId) null else s.activeProjectId
        val nextActiveName = if (s.activeProjectId == projectId) "" else s.activeProjectName
        _uiState.update {
            it.copy(
                projects = updated,
                activeProjectId = nextActiveId,
                activeProjectName = nextActiveName
            )
        }
        viewModelScope.launch {
            repository.saveProjects(updated)
            repository.saveActiveProjectId(nextActiveId)
        }
        showStatus("প্রজেক্ট মুছে ফেলা হয়েছে: ${target.name}")
    }

    fun exportProject(format: ExportFormat, projectNameOverride: String? = null) {
        val s = _uiState.value
        if (s.isExporting) return
        val name = projectNameOverride?.trim().takeUnless { it.isNullOrBlank() }
            ?: s.activeProjectName.ifBlank { "বাসার লোড ও বিল হিসাব" }
        _uiState.update { it.copy(isExporting = true) }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                ProjectExporter.exportAndShare(
                    context = getApplication(),
                    projectName = name,
                    rooms = s.rooms,
                    loads = s.loads,
                    rules = s.rules,
                    tariff = s.tariff,
                    allowedLoadKw = s.allowedLoadKw,
                    optionalVatPercent = s.optionalVatPercent,
                    optionalDemandChargeTk = s.optionalDemandChargeTk,
                    format = format
                )
            }
            _uiState.update { state ->
                state.copy(
                    isExporting = false,
                    statusBanner = if (result.isSuccess) {
                        if (format == ExportFormat.PDF) "PDF তৈরি হয়েছে — শেয়ার করুন।"
                        else "ইমেজ তৈরি হয়েছে — শেয়ার করুন।"
                    } else {
                        "এক্সপোর্ট ব্যর্থ: ${result.exceptionOrNull()?.localizedMessage ?: "Error"}"
                    }
                )
            }
        }
    }

    // --- Wiring rules ---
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
        _uiState.update { state -> recomputeState(state.copy(rules = newRules)) }

        viewModelScope.launch {
            repository.saveRuleOverrides(cleanV, cleanS, cleanD, cleanM)
        }
        showStatus("সাপ্লাই সেটিংস সংরক্ষিত হয়েছে।")
    }

    fun resetRulesToConfigFile() {
        viewModelScope.launch {
            val rules = repository.resetRuleOverrides()
            _uiState.update { state -> recomputeState(state.copy(rules = rules)) }
            showStatus("config/wiring_rules.json এর মূল নিয়ম ফিরিয়ে আনা হয়েছে।")
        }
    }

    // --- Phase 4: Auto-update & direct APK download ---
    fun checkForUpdates(silent: Boolean = false) {
        val current = _uiState.value
        if (current.isCheckingUpdate) return
        _uiState.update {
            it.copy(
                isCheckingUpdate = true,
                updateErrorBn = null,
                lastUpdateStatusBn = "আপডেট যাচাই করা হচ্ছে..."
            )
        }

        viewModelScope.launch {
            val result = updateManager.checkForAppUpdate(
                versionUrl = current.settings.versionUrl,
                installedVersionCode = current.installedVersionCode,
                installedVersionName = current.installedVersionName,
                onLog = ::appendUpdateLog
            )
            repository.setLastUpdateCheckMs(System.currentTimeMillis())

            _uiState.update { state ->
                when (result) {
                    is UpdateCheckResult.UpdateAvailable -> state.copy(
                        isCheckingUpdate = false,
                        availableUpdate = result.versionInfo,
                        updateErrorBn = null,
                        lastUpdateStatusBn = "নতুন আপডেট পাওয়া গেছে: v${result.versionInfo.versionName} (${result.versionInfo.versionCode})"
                    )
                    is UpdateCheckResult.UpToDate -> {
                        val msg = "আপনি সর্বশেষ সংস্করণ (v${result.currentVersionName}) ব্যবহার করছেন।"
                        state.copy(
                            isCheckingUpdate = false,
                            updateErrorBn = null,
                            lastUpdateStatusBn = msg,
                            statusBanner = if (silent) state.statusBanner else msg
                        )
                    }
                    UpdateCheckResult.NotConfigured -> {
                        val msg = "আপডেট URL সেট করা হয়নি।"
                        state.copy(
                            isCheckingUpdate = false,
                            updateErrorBn = msg,
                            lastUpdateStatusBn = msg,
                            statusBanner = if (silent) state.statusBanner else msg
                        )
                    }
                    is UpdateCheckResult.Error -> state.copy(
                        isCheckingUpdate = false,
                        updateErrorBn = result.messageBn,
                        lastUpdateStatusBn = result.messageBn,
                        statusBanner = if (silent) state.statusBanner else result.messageBn
                    )
                }
            }
        }
    }

    fun startApkUpdate(versionInfo: VersionInfo) {
        downloadAndInstallApk(versionInfo.apkUrl)
    }

    fun downloadLatestApk() {
        val s = _uiState.value
        val targetUrl = s.availableUpdate?.apkUrl?.takeIf { updateManager.isUrlConfigured(it) }
            ?: s.settings.releaseApkUrl.takeIf { updateManager.isUrlConfigured(it) }
            ?: UpdateManager.DEFAULT_RELEASE_APK_URL
        downloadAndInstallApk(targetUrl)
    }

    private fun downloadAndInstallApk(apkUrl: String) {
        if (_uiState.value.isDownloadingApk) return
        _uiState.update {
            it.copy(
                isDownloadingApk = true,
                downloadProgress = 0,
                downloadedBytes = 0L,
                totalDownloadBytes = 0L,
                updateErrorBn = null,
                lastUpdateStatusBn = "APK ডাউনলোড শুরু হয়েছে..."
            )
        }

        viewModelScope.launch {
            val result = updateManager.downloadApkAndPrepareInstall(
                apkUrl = apkUrl,
                assetName = _uiState.value.settings.releaseApkAssetName,
                onProgress = { pct, done, total ->
                    _uiState.update {
                        it.copy(
                            downloadProgress = pct,
                            downloadedBytes = done,
                            totalDownloadBytes = total
                        )
                    }
                },
                onLog = ::appendUpdateLog
            )

            _uiState.update { state ->
                when (result) {
                    is ApkDownloadInstallResult.InstallerLaunched -> state.copy(
                        isDownloadingApk = false,
                        downloadProgress = 100,
                        availableUpdate = null,
                        pendingInstallApk = result.apkFile,
                        showInstallPermissionDialog = false,
                        updateErrorBn = null,
                        lastUpdateStatusBn = "ইনস্টলার খোলা হয়েছে। সম্পন্ন করতে 'Install' চাপুন।",
                        statusBanner = "ইনস্টলার খোলা হয়েছে। সম্পন্ন করতে একবার 'Install' চাপুন।"
                    )
                    is ApkDownloadInstallResult.PermissionRequired -> state.copy(
                        isDownloadingApk = false,
                        pendingInstallApk = result.apkFile,
                        showInstallPermissionDialog = true,
                        updateErrorBn = "অ্যাপ ইনস্টল করার অনুমতি প্রয়োজন ('অজানা উৎস থেকে ইনস্টল' চালু করুন)।",
                        lastUpdateStatusBn = "APK ডাউনলোড হয়েছে — ইনস্টলের অনুমতি দিন।",
                        statusBanner = "ইনস্টল করতে 'অজানা উৎস থেকে ইনস্টল' অনুমতি চালু করুন।"
                    )
                    is ApkDownloadInstallResult.Failed -> state.copy(
                        isDownloadingApk = false,
                        updateErrorBn = result.messageBn,
                        lastUpdateStatusBn = result.messageBn,
                        statusBanner = result.messageBn
                    )
                }
            }
        }
    }

    fun openInstallPermissionSettings() {
        val intent = updateManager.buildUnknownSourcesSettingsIntent()
        try {
            appendUpdateLog("PERMISSION → Opening unknown app sources settings")
            getApplication<Application>().startActivity(intent)
        } catch (e: Exception) {
            appendUpdateLog("PERMISSION FAILED → ${e.message}")
            showStatus("সেটিংস খোলা যায়নি। ফোনের Settings থেকে 'অজানা উৎস থেকে ইনস্টল' চালু করুন।")
        }
    }

    fun retryPendingInstall() {
        val file = _uiState.value.pendingInstallApk
        if (file == null) {
            _uiState.update { it.copy(showInstallPermissionDialog = false) }
            showStatus("আগে 'সর্বশেষ APK ডাউনলোড' চাপুন।")
            return
        }
        viewModelScope.launch {
            val res = updateManager.launchInstaller(file, ::appendUpdateLog)
            _uiState.update { state ->
                when (res) {
                    is ApkDownloadInstallResult.InstallerLaunched -> state.copy(
                        showInstallPermissionDialog = false,
                        availableUpdate = null,
                        lastUpdateStatusBn = "ইনস্টলার খোলা হয়েছে।",
                        statusBanner = "ইনস্টলার খোলা হয়েছে। সম্পন্ন করতে 'Install' চাপুন।"
                    )
                    is ApkDownloadInstallResult.PermissionRequired -> state.copy(
                        showInstallPermissionDialog = true,
                        lastUpdateStatusBn = "এখনো 'অজানা উৎস থেকে ইনস্টল' অনুমতি চালু হয়নি।",
                        statusBanner = "অনুমতি এখনো চালু হয়নি। দয়া করে চালু করে আবার চেষ্টা করুন।"
                    )
                    is ApkDownloadInstallResult.Failed -> state.copy(
                        showInstallPermissionDialog = false,
                        updateErrorBn = res.messageBn,
                        lastUpdateStatusBn = res.messageBn,
                        statusBanner = res.messageBn
                    )
                }
            }
        }
    }

    fun dismissInstallPermissionDialog() {
        _uiState.update { it.copy(showInstallPermissionDialog = false) }
    }

    fun dismissUpdateDialog() {
        _uiState.update {
            it.copy(
                availableUpdate = null,
                isDownloadingApk = false,
                downloadProgress = 0,
                updateErrorBn = null
            )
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
                        updatedSettings = ConfigParser.parseSettings(json)
                    }
                    result.rulesJson?.let { json ->
                        repository.cacheRemoteRules(json)
                        updatedRules = ConfigParser.parseWiringRules(json)
                    }
                    _uiState.update { state ->
                        recomputeState(
                            state.copy(
                                isSyncingConfig = false,
                                settings = updatedSettings,
                                rules = updatedRules,
                                statusBanner = "GitHub থেকে নতুন কনফিগারেশন সিঙ্ক হয়েছে।"
                            )
                        )
                    }
                }
                ConfigSyncResult.NotConfigured -> {
                    _uiState.update {
                        it.copy(
                            isSyncingConfig = false,
                            statusBanner = "রিমোট কনফিগ URL সেট করা হয়নি।"
                        )
                    }
                }
                is ConfigSyncResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSyncingConfig = false,
                            statusBanner = "সিঙ্ক ব্যর্থ: ${result.message}"
                        )
                    }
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

    private fun ensureLoadsHaveValidRoom(loads: List<LoadItem>, rooms: List<Room>): List<LoadItem> {
        val validIds = rooms.map { it.id }.toSet()
        val fallbackId = rooms.firstOrNull()?.id ?: "living"
        return loads.map { item ->
            if (item.roomId in validIds) item else item.copy(roomId = fallbackId)
        }
    }

    private fun recomputeState(state: WireGuideUiState): WireGuideUiState {
        val plan = WiringCalculator.calculate(state.loads, state.rules)
        val bill = BillCalculator.calculateBill(
            loads = state.loads,
            tariff = state.tariff,
            optionalVatPercent = state.optionalVatPercent,
            optionalDemandChargeTk = state.optionalDemandChargeTk
        )
        val roomSummaries = BillCalculator.calculateRoomSummaries(state.rooms, state.loads)
        val currentA = BillCalculator.calculateTotalCurrentA(
            plan.mainLine.totalConnectedWatts,
            state.rules.supplyVoltageV
        )
        val badge = BillCalculator.evaluateLoadBadge(
            plan.mainLine.totalConnectedWatts,
            state.allowedLoadKw
        )
        return state.copy(
            plan = plan,
            bill = bill,
            roomSummaries = roomSummaries,
            totalCurrentA = currentA,
            loadBadgeStatus = badge
        )
    }

    private fun applyLoads(newLoads: List<LoadItem>) {
        _uiState.update { state -> recomputeState(state.copy(loads = newLoads)) }
        viewModelScope.launch { repository.saveLoads(newLoads) }
    }
}
