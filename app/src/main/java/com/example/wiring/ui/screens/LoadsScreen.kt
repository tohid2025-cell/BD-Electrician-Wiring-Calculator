package com.example.wiring.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MonoSpecStyle
import com.example.ui.theme.TealPrimary
import com.example.wiring.model.AppLanguage
import com.example.wiring.model.LoadCategory
import com.example.wiring.model.LoadItem
import com.example.wiring.model.Room
import com.example.wiring.model.RoomSummary
import com.example.wiring.model.defaultQuickAddPresets
import com.example.wiring.ui.AppStrings
import com.example.wiring.ui.WireGuideUiState
import com.example.wiring.ui.components.LoadStatusBadgePill
import com.example.wiring.ui.components.SafetyNoticeCard
import com.example.wiring.ui.components.categoryIcon
import com.example.wiring.ui.components.categoryLabel
import com.example.wiring.ui.components.categoryTint

@Composable
fun LoadsScreen(
    state: WireGuideUiState,
    onSelectRoom: (String) -> Unit,
    onAddRoom: (String) -> Unit,
    onDeleteCustomRoom: (String) -> Unit,
    onAddSingleItem: (
        nameEn: String,
        nameBn: String,
        category: LoadCategory,
        watts: Int,
        qty: Int,
        roomId: String,
        hoursPerDay: Double
    ) -> Unit,
    onAdjustQty: (String, Int) -> Unit,
    onEditLoad: (LoadItem) -> Unit,
    onClearAllLoads: () -> Unit,
    onViewPlan: () -> Unit,
    onOpenProjects: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val main = state.plan.mainLine
    val bill = state.bill
    var showAddRoomDialog by remember { mutableStateOf(false) }
    var showClearConfirmDialog by remember { mutableStateOf(false) }

    val roomMap = remember(state.rooms) { state.rooms.associateBy { it.id } }
    val filteredLoads = remember(state.loads, state.selectedRoomId) {
        if (state.selectedRoomId == "all") state.loads
        else state.loads.filter { it.roomId == state.selectedRoomId }
    }
    val selectedRoomSummary = remember(state.roomSummaries, state.selectedRoomId) {
        state.roomSummaries.firstOrNull { it.room.id == state.selectedRoomId }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        // Generous bottom padding so floating button NEVER covers the bottom card's +/- buttons
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Active client project indicator chip
        if (state.activeProjectName.isNotBlank()) {
            item {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable { onOpenProjects() }
                        .testTag("active_project_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FolderOpen,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "প্রজেক্ট: ${state.activeProjectName}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "পরিবর্তন",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Collapsible 1-line red safety warning banner
        item {
            SafetyNoticeCard()
        }

        // Guided one-item-at-a-time prompt ("আপনার বাসায় কি কি চলে?")
        item {
            GuidedSingleItemCard(
                rooms = state.rooms,
                defaultRoomId = if (state.selectedRoomId != "all") state.selectedRoomId
                else state.rooms.firstOrNull()?.id ?: "living",
                language = lang,
                onRequestNewRoom = { showAddRoomDialog = true },
                onAddItem = onAddSingleItem
            )
        }

        // Auto summary & bill estimate card (shown automatically once at least 1 item exists)
        if (state.loads.isNotEmpty()) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = TealPrimary,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF075470), Color(0xFF0B6E8A))
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "মোট সংযুক্ত লোড (${state.loads.size}টি আইটেম)",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White.copy(alpha = 0.8f)
                                    )
                                    Text(
                                        text = AppStrings.formatWatts(main.totalConnectedWatts),
                                        style = MaterialTheme.typography.displaySmall,
                                        color = Color.White
                                    )
                                    val allowedKw = state.allowedLoadKw
                                    val status = state.loadBadgeStatus
                                    if (allowedKw != null && allowedKw > 0.0 && status != null) {
                                        LoadStatusBadgePill(status = status, allowedLoadKw = allowedKw)
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color.White.copy(alpha = 0.16f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Bolt,
                                            contentDescription = null,
                                            tint = Color(0xFFFBBF24),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "${state.rules.supplyVoltageV}V • 1Φ",
                                            style = MonoSpecStyle.copy(color = Color.White, fontSize = 12.sp)
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SummaryStatTile(
                                    label = "মোট কারেন্ট (A)",
                                    value = AppStrings.formatAmps(state.totalCurrentA),
                                    modifier = Modifier.weight(1f)
                                )
                                SummaryStatTile(
                                    label = "দৈনিক kWh",
                                    value = "%.2f".format(java.util.Locale.US, bill.dailyKwh),
                                    modifier = Modifier.weight(0.95f)
                                )
                                SummaryStatTile(
                                    label = "মাসিক ইউনিট",
                                    value = "%.1f".format(java.util.Locale.US, bill.monthlyUnits),
                                    modifier = Modifier.weight(0.95f)
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color.White.copy(alpha = 0.12f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onViewPlan() }
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "দৈনিক খরচ (ভ্যাট/ডিমান্ড ছাড়া)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.85f)
                                        )
                                        Text(
                                            text = AppStrings.formatTkRange(bill.minDailyTk, bill.maxDailyTk),
                                            style = MonoSpecStyle.copy(color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = "মাসিক আনুমানিক বিল (30 দিন)",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = Color.White
                                            )
                                            Text(
                                                text = "দাম হালনাগাদ: ${state.tariff.updatedDate}" +
                                                    if (bill.hasUncertainty) " • অনিশ্চিত" else "",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFFFDE68A)
                                            )
                                        }
                                        Text(
                                            text = AppStrings.formatTkRange(bill.minMonthlyTk, bill.maxMonthlyTk),
                                            style = MonoSpecStyle.copy(
                                                color = Color.White,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Optional Room Tabs: সব ঘর, বসার ঘর, শোবার ঘর, রান্নাঘর, custom rooms, নতুন ঘর
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "ঘর অনুযায়ী ফিল্টার (ঐচ্ছিক)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = state.selectedRoomId == "all",
                        onClick = { onSelectRoom("all") },
                        label = { Text("সব ঘর (${state.loads.size})") },
                        modifier = Modifier.testTag("room_tab_all")
                    )
                    state.rooms.forEach { room ->
                        val summary = state.roomSummaries.firstOrNull { it.room.id == room.id }
                        val count = summary?.itemCount ?: 0
                        FilterChip(
                            selected = state.selectedRoomId == room.id,
                            onClick = { onSelectRoom(room.id) },
                            label = { Text("${room.displayName(lang)} ($count)") },
                            trailingIcon = if (!room.isDefault) {
                                {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "ঘর মুছুন",
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable { onDeleteCustomRoom(room.id) }
                                    )
                                }
                            } else null,
                            modifier = Modifier.testTag("room_tab_${room.id}")
                        )
                    }
                    FilterChip(
                        selected = false,
                        onClick = { showAddRoomDialog = true },
                        label = { Text("+ নতুন ঘর") },
                        modifier = Modifier.testTag("add_room_chip")
                    )
                }

                if (state.loads.isNotEmpty()) {
                    RoomTotalsStrip(
                        summaries = state.roomSummaries,
                        selectedRoomId = state.selectedRoomId,
                        language = lang,
                        onSelectRoom = onSelectRoom
                    )
                }
            }
        }

        // Entered items list
        if (state.loads.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (selectedRoomSummary != null) {
                                "${selectedRoomSummary.room.displayName(lang)}-এর আইটেম"
                            } else {
                                "আপনার যোগ করা আইটেম"
                            },
                            style = MaterialTheme.typography.titleMedium
                        )
                        if (selectedRoomSummary != null) {
                            Text(
                                text = "মোট: ${AppStrings.formatWatts(selectedRoomSummary.totalWatts)} • ${AppStrings.formatKwh(selectedRoomSummary.dailyKwh)} / দিন",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = { showClearConfirmDialog = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("clear_loads_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("সব মুছুন", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            if (filteredLoads.isEmpty()) {
                item {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "এই ঘরে এখনো কোনো আইটেম যোগ করা হয়নি। উপরের ফর্ম থেকে একটি করে যোগ করুন।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(filteredLoads, key = { it.id }) { item ->
                    LoadItemCard(
                        item = item,
                        roomName = roomMap[item.roomId]?.displayName(lang) ?: "অন্যান্য",
                        language = lang,
                        onAdjustQty = { delta -> onAdjustQty(item.id, delta) },
                        onEdit = { onEditLoad(item) }
                    )
                }
            }

            // Quick action to jump straight to detailed slab & circuit results
            item {
                Button(
                    onClick = onViewPlan,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("view_plan_button"),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(
                        text = "বিস্তারিত বিল ও সার্কিট তালিকা দেখুন (${state.plan.circuits.size}টি)",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Extra spacer at bottom to guarantee clean clearance above Extended FAB
        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showAddRoomDialog) {
        AddRoomDialog(
            onDismiss = { showAddRoomDialog = false },
            onAdd = { name ->
                onAddRoom(name)
                showAddRoomDialog = false
            }
        )
    }

    if (showClearConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showClearConfirmDialog = false },
            title = { Text("সব আইটেম মুছবেন?") },
            text = { Text("তালিকার সব যোগ করা আইটেম মুছে যাবে।") },
            confirmButton = {
                Button(
                    onClick = {
                        onClearAllLoads()
                        showClearConfirmDialog = false
                    }
                ) { Text("হ্যাঁ, মুছুন") }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirmDialog = false }) { Text("না") }
            }
        )
    }
}

/**
 * Guided one-item-at-a-time entry wizard:
 * Step 1: "আপনার বাসায় কি কি চলে?" — choose preset or type any custom item (e.g. ছোট ফ্যান), watts, qty, room.
 * Step 2: "দিনে কতক্ষণ চলে?" — quick hour chips + typed field. Never defaults to 24 hours.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GuidedSingleItemCard(
    rooms: List<Room>,
    defaultRoomId: String,
    language: AppLanguage,
    onRequestNewRoom: () -> Unit,
    onAddItem: (
        nameEn: String,
        nameBn: String,
        category: LoadCategory,
        watts: Int,
        qty: Int,
        roomId: String,
        hoursPerDay: Double
    ) -> Unit
) {
    val presets = remember { defaultQuickAddPresets() }
    val quickHourOptions = remember { listOf(1.0, 2.0, 4.0, 6.0, 8.0, 10.0, 12.0) }

    var step by remember { mutableIntStateOf(1) }
    var selectedPresetId by remember { mutableStateOf<String?>(null) }
    var nameBn by remember { mutableStateOf("") }
    var nameEn by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(LoadCategory.OTHER) }
    var wattsText by remember { mutableStateOf("") }
    var qtyText by remember { mutableStateOf("1") }
    var roomId by remember(defaultRoomId) { mutableStateOf(defaultRoomId) }
    var hoursText by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("guided_entry_card")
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (step == 1) "আপনার বাসায় কি কি চলে?" else "দিনে কতক্ষণ চলে?",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (step == 1) {
                            "ধাপ 1/2: একটি করে আইটেম নির্বাচন করুন বা নাম লিখুন"
                        } else {
                            "ধাপ 2/2: ${nameBn.ifBlank { "আইটেম" }} প্রতিদিন কত ঘণ্টা চলে?"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (step == 2) {
                    IconButton(
                        onClick = {
                            step = 1
                            errorMsg = null
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "পিছনে")
                    }
                }
            }

            if (step == 1) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    presets.forEach { preset ->
                        FilterChip(
                            selected = selectedPresetId == preset.id,
                            onClick = {
                                selectedPresetId = preset.id
                                category = preset.category
                                errorMsg = null
                                if (preset.isCustom) {
                                    nameBn = ""
                                    nameEn = ""
                                    wattsText = ""
                                    hoursText = ""
                                } else {
                                    nameBn = preset.labelBn
                                    nameEn = preset.nameEn
                                    wattsText = preset.defaultWatts.toString()
                                    qtyText = "1"
                                    hoursText = preset.defaultHoursPerDay?.let { AppStrings.formatHours(it) } ?: ""
                                    step = 2 // Jump straight to Step 2 asking hours per day!
                                }
                            },
                            label = { Text(preset.labelBn) },
                            modifier = Modifier.testTag("guided_preset_${preset.id}")
                        )
                    }
                }

                OutlinedTextField(
                    value = nameBn,
                    onValueChange = {
                        nameBn = it
                        nameEn = it
                        errorMsg = null
                    },
                    label = { Text("অথবা যেকোনো আইটেমের নাম লিখুন") },
                    placeholder = { Text("যেমন: ছোট ফ্যান, রাউটার, আয়রন") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("guided_name_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = wattsText,
                        onValueChange = { wattsText = it.filter(Char::isDigit).take(5); errorMsg = null },
                        label = { Text("ওয়াট (W)") },
                        placeholder = { Text("যেমন: 35, 75, 1500") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("guided_watt_input")
                    )
                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = { qtyText = it.filter(Char::isDigit).take(2) },
                        label = { Text("সংখ্যা") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(0.75f)
                            .testTag("guided_qty_input")
                    )
                }

                Button(
                    onClick = {
                        val w = wattsText.toIntOrNull() ?: 0
                        when {
                            nameBn.isBlank() -> errorMsg = "দয়া করে আইটেমের নাম লিখুন বা উপরের তালিকা থেকে বেছে নিন।"
                            w <= 0 -> errorMsg = "ওয়াট (W) 0 এর বেশি হতে হবে।"
                            else -> {
                                errorMsg = null
                                step = 2
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("guided_next_button")
                ) {
                    Text("পরবর্তী: দিনে কতক্ষণ চলে?")
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            } else {
                // Step 2: hours per day + quick options + editable watts/qty + optional room
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    quickHourOptions.forEach { h ->
                        val label = AppStrings.formatHours(h)
                        FilterChip(
                            selected = hoursText.toDoubleOrNull() == h,
                            onClick = {
                                hoursText = label
                                errorMsg = null
                            },
                            label = { Text("$label ঘণ্টা") },
                            modifier = Modifier.testTag("guided_hour_${label}")
                        )
                    }
                }

                OutlinedTextField(
                    value = hoursText,
                    onValueChange = { raw ->
                        val clean = raw.filter { it.isDigit() || it == '.' }
                        if (clean.count { it == '.' } <= 1) {
                            hoursText = clean.take(5)
                            errorMsg = null
                        }
                    },
                    label = { Text("দিনে কতক্ষণ চলে (ঘণ্টা)") },
                    placeholder = { Text("যেমন: 8, 5, 6, 1") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    supportingText = {
                        val w = (wattsText.toIntOrNull() ?: 0) * (qtyText.toIntOrNull() ?: 1)
                        val h = hoursText.toDoubleOrNull()?.coerceIn(0.0, 24.0) ?: 0.0
                        Text("দৈনিক খরচ: ${AppStrings.formatKwh(w * h / 1000.0)}")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("guided_hours_input")
                )

                // Editable watts & quantity confirmation row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = wattsText,
                        onValueChange = { wattsText = it.filter(Char::isDigit).take(5) },
                        label = { Text("ওয়াট (W)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = { qtyText = it.filter(Char::isDigit).take(2) },
                        label = { Text("সংখ্যা") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(0.75f)
                    )
                }

                // Optional room chip selector
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "কোন ঘরে? (ঐচ্ছিক)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        rooms.forEach { room ->
                            FilterChip(
                                selected = roomId == room.id,
                                onClick = { roomId = room.id },
                                label = { Text(room.displayName(language)) }
                            )
                        }
                        FilterChip(
                            selected = false,
                            onClick = onRequestNewRoom,
                            label = { Text("+ নতুন ঘর") }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            step = 1
                            errorMsg = null
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text("পিছনে") }
                    Button(
                        onClick = {
                            val w = wattsText.toIntOrNull() ?: 0
                            val q = (qtyText.toIntOrNull() ?: 1).coerceAtLeast(1)
                            val h = hoursText.toDoubleOrNull()
                            when {
                                w <= 0 -> errorMsg = "ওয়াট (W) 0 এর বেশি হতে হবে।"
                                h == null || h < 0.0 || h > 24.0 -> errorMsg = "দিনে কতক্ষণ চলে (0–24 ঘণ্টা) লিখুন বা বেছে নিন।"
                                else -> {
                                    onAddItem(
                                        nameEn.ifBlank { nameBn },
                                        nameBn.ifBlank { nameEn },
                                        category,
                                        w,
                                        q,
                                        roomId,
                                        h
                                    )
                                    // Reset back to Step 1 for the next single item
                                    step = 1
                                    selectedPresetId = null
                                    nameBn = ""
                                    nameEn = ""
                                    wattsText = ""
                                    qtyText = "1"
                                    hoursText = ""
                                    errorMsg = null
                                }
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("guided_add_item_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("যোগ করুন")
                    }
                }
            }

            AnimatedVisibility(visible = errorMsg != null) {
                Text(
                    text = errorMsg.orEmpty(),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun RoomTotalsStrip(
    summaries: List<RoomSummary>,
    selectedRoomId: String,
    language: AppLanguage,
    onSelectRoom: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        summaries.forEach { summary ->
            val active = selectedRoomId == summary.room.id
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (active) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surface
                },
                border = BorderStroke(
                    width = if (active) 1.5.dp else 1.dp,
                    color = if (active) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outlineVariant
                    }
                ),
                modifier = Modifier
                    .clickable { onSelectRoom(summary.room.id) }
                    .testTag("room_summary_${summary.room.id}")
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = summary.room.displayName(language),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (active) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                    Text(
                        text = "${AppStrings.formatWatts(summary.totalWatts)} • ${AppStrings.formatKwh(summary.dailyKwh)}",
                        style = MonoSpecStyle.copy(fontSize = 11.sp),
                        color = if (active) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AddRoomDialog(
    onDismiss: () -> Unit,
    onAdd: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("নতুন ঘর যোগ করুন") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("ঘরের নাম") },
                placeholder = { Text("উদাহরণ: বাথরুম, বারান্দা, অফিস") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("new_room_name_input")
            )
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onAdd(name) },
                enabled = name.isNotBlank(),
                modifier = Modifier.testTag("confirm_add_room_button")
            ) {
                Text("যোগ করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল")
            }
        }
    )
}

@Composable
private fun SummaryStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = Color.White.copy(alpha = 0.13f)
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.78f),
                maxLines = 1
            )
            Text(
                text = value,
                style = MonoSpecStyle.copy(
                    color = Color.White,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun LoadItemCard(
    item: LoadItem,
    roomName: String,
    language: AppLanguage,
    onAdjustQty: (Int) -> Unit,
    onEdit: () -> Unit
) {
    val tint = categoryTint(item.category)
    val ruleTag = when (item.category) {
        LoadCategory.AC -> "আলাদা সার্কিট ×${item.quantity}"
        LoadCategory.LIGHT, LoadCategory.FAN -> "লাইট-ফ্যান গ্রুপ"
        LoadCategory.FRIDGE -> "আলাদা সার্কিট"
        LoadCategory.SOCKET -> "সকেট সার্কিট"
        LoadCategory.OTHER -> "আলাদা"
    }

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit)
            .testTag("load_card_${item.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(tint.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = categoryIcon(item.category),
                        contentDescription = categoryLabel(item.category, language),
                        tint = tint,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = item.displayName(language),
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${item.wattageW} W",
                            style = MonoSpecStyle.copy(
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 12.sp
                            )
                        )
                        Text(text = "•", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = roomName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(text = "•", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = ruleTag,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "দিনে ${AppStrings.formatHours(item.hoursPerDay)} ঘণ্টা • দৈনিক ${AppStrings.formatKwh(item.dailyKwh)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.testTag("edit_load_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "সম্পাদনা",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "মোট: ${AppStrings.formatWatts(item.totalWatts)}",
                        style = MonoSpecStyle.copy(fontSize = 12.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = { onAdjustQty(-1) },
                        modifier = Modifier.testTag("qty_minus_${item.id}")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Remove,
                                contentDescription = "সংখ্যা কমান",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Text(
                        text = "×${item.quantity}",
                        style = MonoSpecStyle.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )

                    IconButton(
                        onClick = { onAdjustQty(1) },
                        modifier = Modifier.testTag("qty_plus_${item.id}")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "সংখ্যা বাড়ান",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
