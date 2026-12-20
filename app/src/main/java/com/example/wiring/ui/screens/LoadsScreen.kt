package com.example.wiring.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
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
    onAdjustQty: (String, Int) -> Unit,
    onEditLoad: (LoadItem) -> Unit,
    onResetDefaults: () -> Unit,
    onViewPlan: () -> Unit,
    onOpenProjects: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val main = state.plan.mainLine
    val bill = state.bill
    var showAddRoomDialog by remember { mutableStateOf(false) }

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
        // Generous bottom padding so the floating "Add Load" button NEVER covers the bottom card's +/- buttons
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

        // Hero quick summary strip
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
                                listOf(
                                    Color(0xFF075470),
                                    Color(0xFF0B6E8A)
                                )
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
                                    text = "মোট সংযুক্ত লোড",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = AppStrings.formatWatts(main.totalConnectedWatts),
                                    style = MaterialTheme.typography.displaySmall,
                                    color = Color.White
                                )
                                // Show current badge ONLY when allowed load (kW) is set in Settings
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

                        // Compact bill preview line with tariff date
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White.copy(alpha = 0.12f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onViewPlan() }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "আনুমানিক বিল (ভ্যাট/ডিমান্ড ছাড়া)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.8f)
                                    )
                                    Text(
                                        text = "দাম হালনাগাদ: ${state.tariff.updatedDate}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFFDE68A)
                                    )
                                }
                                Text(
                                    text = AppStrings.formatTkRange(bill.minMonthlyTk, bill.maxMonthlyTk),
                                    style = MonoSpecStyle.copy(
                                        color = Color.White,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        // Collapsible 1-line red safety warning banner
        item {
            SafetyNoticeCard()
        }

        // Room Tabs: সব, বসার ঘর, শোবার ঘর, রান্নাঘর, custom rooms, + নতুন ঘর
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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

                // Per-room separate totals strip
                RoomTotalsStrip(
                    summaries = state.roomSummaries,
                    selectedRoomId = state.selectedRoomId,
                    language = lang,
                    onSelectRoom = onSelectRoom
                )
            }
        }

        // Section Header + Reset action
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
                            "${selectedRoomSummary.room.displayName(lang)}-এর লোড"
                        } else {
                            "বাসার সব লোড তালিকা"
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
                    onClick = onResetDefaults,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("reset_loads_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.RestartAlt,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "রিসেট",
                        style = MaterialTheme.typography.labelMedium
                    )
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
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = if (state.selectedRoomId == "all") {
                                "কোনো লোড যোগ করা হয়নি। নিচের '+' বাটনে চাপুন।"
                            } else {
                                "এই ঘরে এখনো কোনো লোড নেই। নিচের 'লোড যোগ করুন' বাটনে চাপুন।"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (state.loads.isEmpty()) {
                            Button(onClick = onResetDefaults) {
                                Text("উদাহরণ লোড ফিরিয়ে আনুন")
                            }
                        }
                    }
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

        // Quick action to jump straight to circuit & bill results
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
                    text = "সার্কিট, কেবল ও বিল হিসাব দেখুন (${state.plan.circuits.size}টি)",
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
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

            // Bottom row: total watts + accessible qty stepper (>=48dp touch targets)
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
