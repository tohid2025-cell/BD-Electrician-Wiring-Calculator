package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.FormatListBulleted
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.WireGuideTheme
import com.example.wiring.data.ExportFormat
import com.example.wiring.model.LoadItem
import com.example.wiring.ui.AppStrings
import com.example.wiring.ui.AppTab
import com.example.wiring.ui.WiringViewModel
import com.example.wiring.ui.components.InstallPermissionDialog
import com.example.wiring.ui.components.LanguageTogglePill
import com.example.wiring.ui.components.LoadEditorBottomSheet
import com.example.wiring.ui.components.UpdateAvailableDialog
import com.example.wiring.ui.screens.AboutScreen
import com.example.wiring.ui.screens.GuideScreen
import com.example.wiring.ui.screens.LoadsScreen
import com.example.wiring.ui.screens.MoreScreen
import com.example.wiring.ui.screens.PlanScreen

class MainActivity : ComponentActivity() {
    private val viewModel: WiringViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WireGuideTheme {
                WireGuideApp(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WireGuideApp(viewModel: WiringViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lang = state.language
    val snackbarHostState = remember { SnackbarHostState() }

    var showLoadSheet by remember { mutableStateOf(false) }
    var editingLoad by remember { mutableStateOf<LoadItem?>(null) }

    BackHandler(enabled = !state.showAboutScreen && state.selectedTab != AppTab.LOADS) {
        viewModel.selectTab(AppTab.LOADS)
    }

    LaunchedEffect(state.statusBanner) {
        val msg = state.statusBanner
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ElectricBolt,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(22.dp)
                            )
                            Column {
                                Text(
                                    text = AppStrings.t(lang, "ওয়্যারগাইড বিডি", "WireGuide BD"),
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = AppStrings.t(
                                        lang,
                                        "লোড, ওয়্যারিং ও বিল হিসাব • BD",
                                        "Load, Wiring & Bill • BD"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    actions = {
                        LanguageTogglePill(
                            language = lang,
                            onToggle = { viewModel.toggleLanguage() },
                            modifier = Modifier.padding(end = 10.dp)
                        )
                    }
                )
            },
            bottomBar = {
                if (!useRail && !state.showAboutScreen) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        AppTab.entries.forEach { tab ->
                            val selected = state.selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tabLabel(tab, lang)
                                    )
                                },
                                label = { Text(tabLabel(tab, lang)) },
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                if (!state.showAboutScreen && state.selectedTab == AppTab.LOADS) {
                    ExtendedFloatingActionButton(
                        onClick = {
                            editingLoad = null
                            showLoadSheet = true
                        },
                        icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                        text = { Text("লোড যোগ করুন") },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("add_load_fab")
                    )
                }
            }
        ) { innerPadding ->
            if (state.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail && !state.showAboutScreen) {
                        NavigationRail(modifier = Modifier.fillMaxHeight()) {
                            Spacer(modifier = Modifier.size(12.dp))
                            AppTab.entries.forEach { tab ->
                                val selected = state.selectedTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = tabIcon(tab, selected),
                                            contentDescription = tabLabel(tab, lang)
                                        )
                                    },
                                    label = { Text(tabLabel(tab, lang)) },
                                    modifier = Modifier.testTag("rail_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        val contentModifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 760.dp)

                        if (state.showAboutScreen) {
                            AboutScreen(
                                state = state,
                                onBack = { viewModel.setAboutScreenVisible(false) },
                                modifier = contentModifier
                            )
                        } else {
                            when (state.selectedTab) {
                                AppTab.LOADS -> LoadsScreen(
                                    state = state,
                                    onSelectRoom = viewModel::selectRoom,
                                    onAddRoom = viewModel::addRoom,
                                    onDeleteCustomRoom = viewModel::deleteCustomRoom,
                                    onAddSingleItem = { nameEn, nameBn, cat, watts, qty, roomId, hours ->
                                        viewModel.upsertLoad(null, nameEn, nameBn, cat, watts, qty, roomId, hours)
                                    },
                                    onAdjustQty = viewModel::adjustQuantity,
                                    onEditLoad = { item ->
                                        editingLoad = item
                                        showLoadSheet = true
                                    },
                                    onClearAllLoads = viewModel::clearAllLoads,
                                    onViewPlan = { viewModel.selectTab(AppTab.PLAN) },
                                    onOpenProjects = { viewModel.selectTab(AppTab.MORE) },
                                    modifier = contentModifier
                                )
                                AppTab.PLAN -> PlanScreen(
                                    state = state,
                                    onExportImage = { viewModel.exportProject(ExportFormat.IMAGE_PNG) },
                                    onExportPdf = { viewModel.exportProject(ExportFormat.PDF) },
                                    modifier = contentModifier
                                )
                                AppTab.GUIDE -> GuideScreen(
                                    state = state,
                                    modifier = contentModifier
                                )
                                AppTab.MORE -> MoreScreen(
                                    state = state,
                                    onSaveRules = viewModel::updateRuleSettings,
                                    onResetRules = viewModel::resetRulesToConfigFile,
                                    onSaveAllowedLoadKw = viewModel::saveAllowedLoadKw,
                                    onSaveOptionalExtras = viewModel::saveOptionalBillExtras,
                                    onSaveTariffSlabs = viewModel::saveTariffConfig,
                                    onResetTariff = viewModel::resetTariffToAsset,
                                    onSaveProject = viewModel::saveCurrentAsProject,
                                    onLoadProject = viewModel::loadProject,
                                    onDeleteProject = viewModel::deleteProject,
                                    onExportImage = { viewModel.exportProject(ExportFormat.IMAGE_PNG) },
                                    onExportPdf = { viewModel.exportProject(ExportFormat.PDF) },
                                    onCheckUpdates = { viewModel.checkForUpdates(silent = false) },
                                    onDownloadLatestApk = viewModel::downloadLatestApk,
                                    onOpenInstallPermission = viewModel::openInstallPermissionSettings,
                                    onRetryPendingInstall = viewModel::retryPendingInstall,
                                    onSyncConfig = viewModel::syncRemoteConfig,
                                    onOpenAbout = { viewModel.setAboutScreenVisible(true) },
                                    modifier = contentModifier
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLoadSheet) {
        val defaultRoomId = if (state.selectedRoomId != "all") state.selectedRoomId
        else state.rooms.firstOrNull()?.id ?: "living"

        LoadEditorBottomSheet(
            language = lang,
            rooms = state.rooms,
            defaultRoomId = defaultRoomId,
            existing = editingLoad,
            onDismiss = { showLoadSheet = false },
            onSave = { nameEn, nameBn, category, watts, qty, roomId, hours ->
                viewModel.upsertLoad(editingLoad?.id, nameEn, nameBn, category, watts, qty, roomId, hours)
                showLoadSheet = false
            },
            onDelete = editingLoad?.let { item ->
                {
                    viewModel.deleteLoad(item.id)
                    showLoadSheet = false
                }
            }
        )
    }

    state.availableUpdate?.let { versionInfo ->
        UpdateAvailableDialog(
            language = lang,
            versionInfo = versionInfo,
            installedVersionName = state.installedVersionName,
            installedVersionCode = state.installedVersionCode,
            isDownloading = state.isDownloadingApk,
            downloadProgress = state.downloadProgress,
            downloadedBytes = state.downloadedBytes,
            totalBytes = state.totalDownloadBytes,
            errorMessageBn = state.updateErrorBn,
            onUpdate = { viewModel.startApkUpdate(versionInfo) },
            onDismiss = { viewModel.dismissUpdateDialog() }
        )
    }

    if (state.showInstallPermissionDialog) {
        InstallPermissionDialog(
            onOpenSettings = { viewModel.openInstallPermissionSettings() },
            onRetryInstall = { viewModel.retryPendingInstall() },
            onDismiss = { viewModel.dismissInstallPermissionDialog() }
        )
    }
}

private fun tabLabel(tab: AppTab, lang: com.example.wiring.model.AppLanguage): String = when (tab) {
    AppTab.LOADS -> AppStrings.t(lang, "লোড", "Loads")
    AppTab.PLAN -> AppStrings.t(lang, "সার্কিট ও বিল", "Plan")
    AppTab.GUIDE -> AppStrings.t(lang, "সমস্যা", "Guide")
    AppTab.MORE -> AppStrings.t(lang, "সেটিংস", "Settings")
}

private fun tabIcon(tab: AppTab, selected: Boolean) = when (tab) {
    AppTab.LOADS -> if (selected) Icons.AutoMirrored.Filled.FormatListBulleted else Icons.AutoMirrored.Outlined.FormatListBulleted
    AppTab.PLAN -> if (selected) Icons.Filled.TableChart else Icons.Outlined.TableChart
    AppTab.GUIDE -> if (selected) Icons.AutoMirrored.Filled.MenuBook else Icons.AutoMirrored.Outlined.MenuBook
    AppTab.MORE -> if (selected) Icons.Filled.Settings else Icons.Outlined.Settings
}
