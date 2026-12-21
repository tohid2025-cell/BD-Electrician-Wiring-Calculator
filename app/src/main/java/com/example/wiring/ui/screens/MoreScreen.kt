package com.example.wiring.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MonoSpecStyle
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainerDark
import com.example.ui.theme.WarningAmberContainerLight
import com.example.ui.theme.WarningOnAmberContainerDark
import com.example.ui.theme.WarningOnAmberContainerLight
import com.example.wiring.model.ClientProject
import com.example.wiring.model.TariffSlab
import com.example.wiring.ui.AppStrings
import com.example.wiring.ui.WireGuideUiState
import com.example.wiring.ui.components.OfficialApkNoticeCard
import com.example.wiring.ui.components.SafetyNoticeCard

@Composable
fun MoreScreen(
    state: WireGuideUiState,
    onSaveRules: (voltage: Int, sanctionedW: Int, diversity: Double, marginPct: Int) -> Unit,
    onResetRules: () -> Unit,
    onSaveAllowedLoadKw: (String) -> Unit,
    onSaveOptionalExtras: (vatText: String, demandText: String) -> Unit,
    onSaveTariffSlabs: (List<TariffSlab>) -> Unit,
    onResetTariff: () -> Unit,
    onSaveProject: (String) -> Unit,
    onLoadProject: (ClientProject) -> Unit,
    onDeleteProject: (String) -> Unit,
    onExportImage: () -> Unit,
    onExportPdf: () -> Unit,
    onCheckUpdates: () -> Unit,
    onDownloadLatestApk: () -> Unit,
    onOpenInstallPermission: () -> Unit,
    onRetryPendingInstall: () -> Unit,
    onSyncConfig: () -> Unit,
    onOpenAbout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val dark = isSystemInDarkTheme()
    var showUpdateLogs by remember { mutableStateOf(false) }

    var voltageText by remember(state.rules.supplyVoltageV) {
        mutableStateOf(state.rules.supplyVoltageV.toString())
    }
    var sanctionedText by remember(state.rules.sanctionedLoadLimitW) {
        mutableStateOf(state.rules.sanctionedLoadLimitW.toString())
    }
    var diversityText by remember(state.rules.defaultDiversityFactor) {
        mutableStateOf(state.rules.defaultDiversityFactor.toString())
    }
    var marginText by remember(state.rules.safetyMarginFactor) {
        mutableStateOf(((state.rules.safetyMarginFactor - 1.0) * 100).toInt().toString())
    }

    // Allowed load (kW) — EMPTY by default; no badge shown until set
    var allowedKwText by remember(state.allowedLoadKw) {
        mutableStateOf(state.allowedLoadKw?.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() } ?: "")
    }

    // Optional VAT (%) and Demand charge (Tk) — excluded from base calculation
    var vatText by remember(state.optionalVatPercent) {
        mutableStateOf(state.optionalVatPercent?.toString() ?: "")
    }
    var demandText by remember(state.optionalDemandChargeTk) {
        mutableStateOf(state.optionalDemandChargeTk?.toString() ?: "")
    }

    // Editable tariff slab values
    val slabMinInputs = remember(state.tariff.slabs) {
        mutableStateMapOf<String, String>().apply {
            state.tariff.slabs.forEach { put(it.id, "%.2f".format(java.util.Locale.US, it.effectiveMinRate)) }
        }
    }
    val slabMaxInputs = remember(state.tariff.slabs) {
        mutableStateMapOf<String, String>().apply {
            state.tariff.slabs.forEach { put(it.id, "%.2f".format(java.util.Locale.US, it.effectiveMaxRate)) }
        }
    }

    var showSaveProjectDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("more_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Official GitHub APK Download/Update Warning (REQUIRED in Settings)
        item {
            OfficialApkNoticeCard()
        }

        // 2. Client Projects & Share (Image / PDF)
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("projects_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FolderOpen,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "ক্লায়েন্ট প্রজেক্ট ও শেয়ার",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Button(
                            onClick = { showSaveProjectDialog = true },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("save_new_project_button")
                        ) {
                            Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("সেভ করুন")
                        }
                    }

                    if (state.activeProjectName.isNotBlank()) {
                        Text(
                            text = "সক্রিয় প্রজেক্ট: ${state.activeProjectName}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    // Export PNG / PDF buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onExportImage,
                            enabled = !state.isExporting,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("export_image_button")
                        ) {
                            Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ইমেজ শেয়ার", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onExportPdf,
                            enabled = !state.isExporting,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("export_pdf_button")
                        ) {
                            Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("PDF শেয়ার", maxLines = 1)
                        }
                    }

                    if (state.projects.isEmpty()) {
                        Text(
                            text = "এখনো কোনো প্রজেক্ট সংরক্ষণ করা হয়নি। ক্লায়েন্টের নাম দিয়ে সংরক্ষণ করলে পরে যেকোনো সময় লোড ও শেয়ার করতে পারবেন।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        state.projects.forEach { project ->
                            val isActive = project.id == state.activeProjectId
                            val totalW = project.loads.sumOf { it.totalWatts }
                            val dailyKwh = project.loads.sumOf { it.dailyKwh }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isActive) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("project_item_${project.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = project.name,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${project.loads.size}টি লোড • ${AppStrings.formatWatts(totalW)} • ${AppStrings.formatKwh(dailyKwh)}/দিন",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    TextButton(
                                        onClick = { onLoadProject(project) },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text(if (isActive) "চালু" else "লোড")
                                    }
                                    IconButton(onClick = { onDeleteProject(project.id) }) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = "প্রজেক্ট মুছুন",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Allowed Load (kW) — EMPTY by default (badge hidden until set)
        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Speed,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "অনুমোদিত লোড (kW)",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Text(
                        text = "ডিফল্টভাবে খালি থাকে। এখানে মান না দেওয়া পর্যন্ত মোট কারেন্ট ব্যাজের রঙ (সবুজ/হলুদ/লাল) দেখানো হবে না।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = allowedKwText,
                        onValueChange = { raw ->
                            val clean = raw.filter { it.isDigit() || it == '.' }
                            if (clean.count { it == '.' } <= 1) allowedKwText = clean.take(6)
                        },
                        label = { Text("অনুমোদিত লোড (kW) — ঐচ্ছিক") },
                        placeholder = { Text("খালি থাকলে ব্যাজ দেখাবে না (যেমন: 3, 5)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("setting_allowed_kw_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                allowedKwText = ""
                                onSaveAllowedLoadKw("")
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("clear_allowed_kw_button")
                        ) {
                            Text("খালি করুন")
                        }
                        Button(
                            onClick = { onSaveAllowedLoadKw(allowedKwText) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("save_allowed_kw_button")
                        ) {
                            Text("সংরক্ষণ করুন")
                        }
                    }
                }
            }
        }

        // 4. Optional VAT (%) & Demand Charge (Tk) — excluded from base bill calculation
        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "ঐচ্ছিক ভ্যাট ও ডিমান্ড চার্জ",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "মূল বিদ্যুৎ বিল হিসাব থেকে ভ্যাট ও ডিমান্ড চার্জ বাদ রাখা হয়েছে। চাইলে এখানে আলাদাভাবে লিখতে পারেন (রেফারেন্স: ভ্যাট ${state.tariff.referenceVatPercent}%, ডিমান্ড চার্জ ${state.tariff.referenceDemandChargePerKw} Tk/kW)।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = vatText,
                            onValueChange = { raw ->
                                val clean = raw.filter { it.isDigit() || it == '.' }
                                if (clean.count { it == '.' } <= 1) vatText = clean.take(5)
                            },
                            label = { Text("ভ্যাট (%) — ঐচ্ছিক") },
                            placeholder = { Text("খালি") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("optional_vat_input")
                        )
                        OutlinedTextField(
                            value = demandText,
                            onValueChange = { raw ->
                                val clean = raw.filter { it.isDigit() || it == '.' }
                                if (clean.count { it == '.' } <= 1) demandText = clean.take(7)
                            },
                            label = { Text("ডিমান্ড চার্জ (Tk)") },
                            placeholder = { Text("খালি") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("optional_demand_input")
                        )
                    }
                    Button(
                        onClick = { onSaveOptionalExtras(vatText, demandText) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("save_optional_extras_button")
                    ) {
                        Text("ঐচ্ছিক মান সংরক্ষণ করুন")
                    }
                }
            }
        }

        // 5. Tariff Slabs Editor + Sources (from tariff.json)
        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tariff_settings_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ReceiptLong,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "বিদ্যুৎ বিল ট্যারিফ (tariff.json)",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "দাম হালনাগাদ: ${state.tariff.updatedDate}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    if (state.tariff.effectiveNoteBn.isNotBlank()) {
                        Text(
                            text = state.tariff.effectiveNoteBn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 18.sp
                        )
                    }

                    state.tariff.slabs.forEach { slab ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = slab.labelBn,
                                    style = MaterialTheme.typography.labelLarge
                                )
                                if (slab.uncertain) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (dark) WarningAmberContainerDark else WarningAmberContainerLight
                                    ) {
                                        Text(
                                            text = "অনিশ্চিত",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (dark) WarningOnAmberContainerDark else WarningOnAmberContainerLight,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = slabMinInputs[slab.id] ?: "%.2f".format(java.util.Locale.US, slab.effectiveMinRate),
                                    onValueChange = { raw ->
                                        val clean = raw.filter { it.isDigit() || it == '.' }
                                        if (clean.count { it == '.' } <= 1) {
                                            slabMinInputs[slab.id] = clean.take(6)
                                            if (!slab.uncertain) {
                                                slabMaxInputs[slab.id] = clean.take(6)
                                            }
                                        }
                                    },
                                    label = {
                                        Text(if (slab.uncertain) "সর্বনিম্ন (Tk/kWh)" else "রেট (Tk/kWh)")
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("tariff_min_${slab.id}")
                                )
                                if (slab.uncertain) {
                                    OutlinedTextField(
                                        value = slabMaxInputs[slab.id] ?: "%.2f".format(java.util.Locale.US, slab.effectiveMaxRate),
                                        onValueChange = { raw ->
                                            val clean = raw.filter { it.isDigit() || it == '.' }
                                            if (clean.count { it == '.' } <= 1) {
                                                slabMaxInputs[slab.id] = clean.take(6)
                                            }
                                        },
                                        label = { Text("সর্বোচ্চ (Tk/kWh)") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("tariff_max_${slab.id}")
                                    )
                                }
                            }
                            if (slab.noteBn.isNotBlank()) {
                                Text(
                                    text = slab.noteBn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (slab.uncertain) WarningAmber else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onResetTariff,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("reset_tariff_button")
                        ) {
                            Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("ডিফল্ট")
                        }
                        Button(
                            onClick = {
                                val updated = state.tariff.slabs.map { slab ->
                                    val minR = slabMinInputs[slab.id]?.toDoubleOrNull() ?: slab.effectiveMinRate
                                    val maxR = if (slab.uncertain) {
                                        slabMaxInputs[slab.id]?.toDoubleOrNull() ?: slab.effectiveMaxRate
                                    } else minR
                                    val lo = minOf(minR, maxR)
                                    val hi = maxOf(minR, maxR)
                                    slab.copy(
                                        rate = lo,
                                        minRate = lo,
                                        maxRate = hi,
                                        uncertain = (hi - lo) > 0.0001
                                    )
                                }
                                onSaveTariffSlabs(updated)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("save_tariff_button")
                        ) {
                            Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ট্যারিফ সংরক্ষণ")
                        }
                    }

                    // Source names list
                    if (state.tariff.sources.isNotEmpty()) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Text(
                            text = "তথ্যের সূত্র (Sources)",
                            style = MaterialTheme.typography.labelLarge
                        )
                        state.tariff.sources.forEach { src ->
                            Text(
                                text = "• $src",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // 6. Editable Supply & Calculation Settings
        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "সাপ্লাই ও হিসাবের সেটিংস",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Text(
                        text = "মূল ফাইল: config/wiring_rules.json ও config/settings.json",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = voltageText,
                            onValueChange = { voltageText = it.filter(Char::isDigit).take(3) },
                            label = { Text("ভোল্টেজ (V)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("setting_voltage_input")
                        )
                        OutlinedTextField(
                            value = marginText,
                            onValueChange = { marginText = it.filter(Char::isDigit).take(3) },
                            label = { Text("মার্জিন (%)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("setting_margin_input")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = sanctionedText,
                            onValueChange = { sanctionedText = it.filter(Char::isDigit).take(6) },
                            label = { Text("ডিজাইন সীমা (W)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("setting_sanctioned_input")
                        )
                        OutlinedTextField(
                            value = diversityText,
                            onValueChange = { raw ->
                                diversityText = raw.filter { it.isDigit() || it == '.' }.take(4)
                            },
                            label = { Text("ডাইভার্সিটি (0.3–1)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("setting_diversity_input")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onResetRules,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("reset_rules_button")
                        ) {
                            Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("ডিফল্ট")
                        }
                        Button(
                            onClick = {
                                onSaveRules(
                                    voltageText.toIntOrNull() ?: state.rules.supplyVoltageV,
                                    sanctionedText.toIntOrNull() ?: state.rules.sanctionedLoadLimitW,
                                    diversityText.toDoubleOrNull() ?: state.rules.defaultDiversityFactor,
                                    marginText.toIntOrNull() ?: 25
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("save_rules_button")
                        ) {
                            Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("সেটিংস সংরক্ষণ")
                        }
                    }
                }
            }
        }

        // 7. Auto-Update & Direct APK Download Card (Phase 4)
        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("update_settings_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SystemUpdate,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "আপডেট ও APK ডাউনলোড",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Text(
                            text = "v${state.installedVersionName} (${state.installedVersionCode})",
                            style = MonoSpecStyle,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    // Primary button: আপডেট চেক
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onCheckUpdates,
                            enabled = !state.isCheckingUpdate && !state.isDownloadingApk,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("check_update_button")
                        ) {
                            if (state.isCheckingUpdate) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Icon(Icons.Filled.SystemUpdate, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("আপডেট চেক", maxLines = 1)
                        }

                        OutlinedButton(
                            onClick = onSyncConfig,
                            enabled = !state.isSyncingConfig && !state.isDownloadingApk,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("sync_config_button")
                        ) {
                            if (state.isSyncingConfig) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Filled.CloudSync, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("কনফিগ সিঙ্ক", maxLines = 1)
                        }
                    }

                    // Direct in-app release APK download button (Phase 4 #16)
                    Button(
                        onClick = onDownloadLatestApk,
                        enabled = !state.isDownloadingApk,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("download_latest_apk_button")
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (state.isDownloadingApk) "APK ডাউনলোড হচ্ছে..."
                            else "সর্বশেষ APK ডাউনলোড"
                        )
                    }

                    // Visible progress bar while downloading
                    if (state.isDownloadingApk) {
                        val sizeText = when {
                            state.totalDownloadBytes > 0L -> {
                                val doneMb = state.downloadedBytes / (1024.0 * 1024.0)
                                val totalMb = state.totalDownloadBytes / (1024.0 * 1024.0)
                                String.format(java.util.Locale.US, "%d%% (%.1f / %.1f MB)", state.downloadProgress.coerceIn(0, 100), doneMb, totalMb)
                            }
                            state.downloadedBytes > 0L -> String.format(java.util.Locale.US, "%.1f MB ডাউনলোড হয়েছে...", state.downloadedBytes / (1024.0 * 1024.0))
                            else -> "শুরু হচ্ছে..."
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (state.downloadProgress in 0..100 && state.totalDownloadBytes > 0L) {
                                LinearProgressIndicator(
                                    progress = { (state.downloadProgress / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("settings_update_progress")
                                )
                            } else {
                                LinearProgressIndicator(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("settings_update_progress")
                                )
                            }
                            Text(
                                text = sizeText,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    // Status or clear Bangla error message
                    val bannerText = state.updateErrorBn ?: state.lastUpdateStatusBn
                    if (!bannerText.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (state.updateErrorBn != null) {
                                MaterialTheme.colorScheme.errorContainer
                            } else {
                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = bannerText,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (state.updateErrorBn != null) {
                                    MaterialTheme.colorScheme.onErrorContainer
                                } else {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                },
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    // If APK is downloaded and needs permission or retry
                    if (state.pendingInstallApk != null && !state.isDownloadingApk) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onOpenInstallPermission,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Text("অনুমতি সেটিংস", maxLines = 1)
                            }
                            Button(
                                onClick = onRetryPendingInstall,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Text("এখনই ইনস্টল", maxLines = 1)
                            }
                        }
                    }

                    // Collapsible update step logs (Phase 4 #15)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable { showUpdateLogs = !showUpdateLogs }
                            .testTag("toggle_update_logs")
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "আপডেট লগ দেখুন (${state.updateLogs.size})",
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Icon(
                                    imageVector = if (showUpdateLogs) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                    contentDescription = if (showUpdateLogs) "বন্ধ করুন" else "দেখুন",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            AnimatedVisibility(visible = showUpdateLogs) {
                                Column(
                                    modifier = Modifier.padding(top = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    if (state.updateLogs.isEmpty()) {
                                        Text(
                                            text = "এখনো কোনো আপডেট লগ নেই।",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    } else {
                                        state.updateLogs.forEach { line ->
                                            Text(
                                                text = line,
                                                style = MonoSpecStyle.copy(fontSize = 10.5.sp),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Text(
                        text = state.settings.versionUrl,
                        style = MonoSpecStyle.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 10.5.sp
                        )
                    )
                }
            }
        }

        // 8. Open About Screen
        item {
            OutlinedButton(
                onClick = onOpenAbout,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("open_about_button")
            ) {
                Icon(Icons.Filled.Info, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(AppStrings.t(lang, "অ্যাপ সম্পর্কে (About)", "About App"))
            }
        }

        item {
            SafetyNoticeCard()
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showSaveProjectDialog) {
        SaveProjectDialog(
            initialName = state.activeProjectName,
            onDismiss = { showSaveProjectDialog = false },
            onSave = { name ->
                onSaveProject(name)
                showSaveProjectDialog = false
            }
        )
    }
}

@Composable
private fun SaveProjectDialog(
    initialName: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("প্রজেক্ট সংরক্ষণ করুন") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("ক্লায়েন্ট বা বাসার নাম") },
                placeholder = { Text("উদাহরণ: রহিম সাহেবের ফ্ল্যাট 3B") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("project_name_input")
            )
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onSave(name) },
                enabled = name.isNotBlank(),
                modifier = Modifier.testTag("confirm_save_project_button")
            ) {
                Text("সংরক্ষণ করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল")
            }
        }
    )
}
