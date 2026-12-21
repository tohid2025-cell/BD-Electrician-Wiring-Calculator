package com.example.wiring.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Cable
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ElectricalServices
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Power
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WindPower
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.McbAmber
import com.example.ui.theme.McbBlue
import com.example.ui.theme.McbGreen
import com.example.ui.theme.McbOrange
import com.example.ui.theme.McbRed
import com.example.ui.theme.McbTeal
import com.example.ui.theme.MonoSpecStyle
import com.example.ui.theme.SafeEmerald
import com.example.ui.theme.SafetyOnRedContainerDark
import com.example.ui.theme.SafetyOnRedContainerLight
import com.example.ui.theme.SafetyRed
import com.example.ui.theme.SafetyRedContainerDark
import com.example.ui.theme.SafetyRedContainerLight
import com.example.ui.theme.WarningAmber
import com.example.wiring.model.AppLanguage
import com.example.wiring.model.LoadBadgeStatus
import com.example.wiring.model.LoadCategory
import com.example.wiring.model.LoadItem
import com.example.wiring.model.Room
import com.example.wiring.model.defaultQuickAddPresets
import com.example.wiring.ui.AppStrings

@Composable
fun LanguageTogglePill(
    language: AppLanguage,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onToggle,
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        modifier = modifier
            .testTag("language_toggle")
            .semantics {
                contentDescription = if (language == AppLanguage.BN) {
                    "ভাষা পরিবর্তন করুন: ইংরেজি"
                } else {
                    "Switch language to Bangla"
                }
            }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Translate,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = if (language == AppLanguage.BN) "বাংলা" else "EN",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = "|",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.45f)
            )
            Text(
                text = if (language == AppLanguage.BN) "EN" else "বাং",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f)
            )
        }
    }
}

/**
 * Compact 1-line collapsed red safety banner by default.
 * Tap once to expand full text; tap again to collapse.
 */
@Composable
fun SafetyNoticeCard(modifier: Modifier = Modifier) {
    val dark = isSystemInDarkTheme()
    val container = if (dark) SafetyRedContainerDark else SafetyRedContainerLight
    val content = if (dark) SafetyOnRedContainerDark else SafetyOnRedContainerLight
    var expanded by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable { expanded = !expanded }
            .testTag("safety_notice_card"),
        shape = MaterialTheme.shapes.medium,
        color = container,
        border = BorderStroke(1.dp, SafetyRed.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.WarningAmber,
                    contentDescription = "নিরাপত্তা সতর্কতা",
                    tint = SafetyRed,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (expanded) {
                        "নিরাপত্তা সতর্কতা / Safety Notice"
                    } else {
                        "নিরাপত্তা সতর্কতা — বিস্তারিত দেখতে ট্যাপ করুন"
                    },
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = content,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "সংকুচিত করুন" else "বিস্তারিত দেখুন",
                    tint = SafetyRed,
                    modifier = Modifier.size(20.dp)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = AppStrings.SAFETY_NOTICE_BN,
                        style = MaterialTheme.typography.bodySmall,
                        color = content,
                        lineHeight = 18.sp
                    )
                    Text(
                        text = AppStrings.SAFETY_NOTICE_EN,
                        style = MaterialTheme.typography.bodySmall,
                        color = content.copy(alpha = 0.9f),
                        lineHeight = 17.sp
                    )
                }
            }
        }
    }
}

@Composable
fun OfficialApkNoticeCard(modifier: Modifier = Modifier) {
    val dark = isSystemInDarkTheme()
    val container = if (dark) SafetyRedContainerDark else SafetyRedContainerLight
    val content = if (dark) SafetyOnRedContainerDark else SafetyOnRedContainerLight

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("official_apk_notice_card"),
        shape = MaterialTheme.shapes.medium,
        color = container,
        border = BorderStroke(1.dp, SafetyRed.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Security,
                contentDescription = "অফিসিয়াল APK সতর্কতা",
                tint = SafetyRed,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = AppStrings.OFFICIAL_APK_NOTICE_BN,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = content,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
fun LoadStatusBadgePill(
    status: LoadBadgeStatus,
    allowedLoadKw: Double,
    modifier: Modifier = Modifier
) {
    val (bg, fg, label) = when (status) {
        LoadBadgeStatus.SAFE -> Triple(
            SafeEmerald.copy(alpha = 0.92f),
            Color.White,
            "নিরাপদ (${allowedLoadKw} kW)"
        )
        LoadBadgeStatus.NEAR_LIMIT -> Triple(
            WarningAmber.copy(alpha = 0.95f),
            Color.White,
            "সীমার কাছাকাছি (${allowedLoadKw} kW)"
        )
        LoadBadgeStatus.OVER_LIMIT -> Triple(
            SafetyRed.copy(alpha = 0.95f),
            Color.White,
            "সীমা অতিক্রম (${allowedLoadKw} kW)"
        )
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = bg,
        modifier = modifier.testTag("load_status_badge")
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

fun mcbAccentColor(ratingA: Int): Color = when {
    ratingA <= 6 -> McbBlue
    ratingA <= 10 -> McbTeal
    ratingA <= 16 -> McbGreen
    ratingA <= 20 -> McbAmber
    ratingA <= 25 -> McbOrange
    else -> McbRed
}

@Composable
fun McbBadge(ratingA: Int, modifier: Modifier = Modifier) {
    val accent = mcbAccentColor(ratingA)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = accent.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Text(
            text = "${ratingA}A",
            style = MonoSpecStyle.copy(fontWeight = FontWeight.Bold, fontSize = 12.sp),
            color = accent,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun CableBadge(mm2: Double, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Cable,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = AppStrings.formatMm2(mm2),
                style = MonoSpecStyle.copy(fontSize = 11.5.sp),
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

fun categoryIcon(category: LoadCategory): ImageVector = when (category) {
    LoadCategory.AC -> Icons.Filled.AcUnit
    LoadCategory.FAN -> Icons.Filled.WindPower
    LoadCategory.LIGHT -> Icons.Filled.Lightbulb
    LoadCategory.FRIDGE -> Icons.Filled.Kitchen
    LoadCategory.SOCKET -> Icons.Filled.Power
    LoadCategory.OTHER -> Icons.Filled.ElectricalServices
}

fun categoryTint(category: LoadCategory): Color = when (category) {
    LoadCategory.AC -> McbBlue
    LoadCategory.FAN -> McbTeal
    LoadCategory.LIGHT -> McbAmber
    LoadCategory.FRIDGE -> McbGreen
    LoadCategory.SOCKET -> McbOrange
    LoadCategory.OTHER -> Color(0xFF64748B)
}

fun categoryLabel(category: LoadCategory, lang: AppLanguage): String = when (category) {
    LoadCategory.AC -> AppStrings.t(lang, "এসি", "AC")
    LoadCategory.FAN -> AppStrings.t(lang, "ফ্যান", "Fan")
    LoadCategory.LIGHT -> AppStrings.t(lang, "লাইট", "Light")
    LoadCategory.FRIDGE -> AppStrings.t(lang, "ফ্রিজ", "Fridge")
    LoadCategory.SOCKET -> AppStrings.t(lang, "সকেট", "Socket")
    LoadCategory.OTHER -> AppStrings.t(lang, "অন্যান্য", "Other")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LoadEditorBottomSheet(
    language: AppLanguage,
    rooms: List<Room>,
    defaultRoomId: String,
    existing: LoadItem?,
    onDismiss: () -> Unit,
    onSave: (
        nameEn: String,
        nameBn: String,
        category: LoadCategory,
        watts: Int,
        qty: Int,
        roomId: String,
        hoursPerDay: Double
    ) -> Unit,
    onDelete: (() -> Unit)?
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val presets = remember { defaultQuickAddPresets() }

    var selectedPresetId by remember(existing) { mutableStateOf<String?>(null) }
    var nameEn by remember(existing) { mutableStateOf(existing?.nameEn ?: "") }
    var nameBn by remember(existing) { mutableStateOf(existing?.nameBn ?: "") }
    var category by remember(existing) { mutableStateOf(existing?.category ?: LoadCategory.AC) }
    var roomId by remember(existing, defaultRoomId) {
        mutableStateOf(
            existing?.roomId?.takeIf { id -> rooms.any { it.id == id } }
                ?: defaultRoomId.takeIf { id -> rooms.any { it.id == id } }
                ?: rooms.firstOrNull()?.id
                ?: "living"
        )
    }
    var wattsText by remember(existing) { mutableStateOf((existing?.wattageW ?: 75).toString()) }
    var qtyText by remember(existing) { mutableStateOf((existing?.quantity ?: 1).toString()) }
    var hoursText by remember(existing) {
        mutableStateOf(
            if (existing != null) AppStrings.formatHours(existing.hoursPerDay) else ""
        )
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val quickHourOptions = remember { listOf(1.0, 2.0, 4.0, 6.0, 8.0, 10.0, 12.0) }
    val previewWatts = (wattsText.toIntOrNull() ?: 0) * (qtyText.toIntOrNull() ?: 0)
    val previewHours = hoursText.toDoubleOrNull()?.coerceIn(0.0, 24.0) ?: 0.0
    val previewDailyKwh = (previewWatts * previewHours) / 1000.0

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (existing == null) {
                    "নতুন আইটেম যোগ করুন"
                } else {
                    "আইটেম পরিবর্তন করুন"
                },
                style = MaterialTheme.typography.headlineSmall
            )

            // Quick add appliance list (one item at a time)
            if (existing == null) {
                Text(
                    text = "আপনার বাসায় কি চলে? (একটি নির্বাচন করুন)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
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
                                if (preset.isCustom) {
                                    nameBn = ""
                                    nameEn = ""
                                    hoursText = ""
                                } else {
                                    nameBn = preset.labelBn
                                    nameEn = preset.nameEn
                                    wattsText = preset.defaultWatts.toString()
                                    hoursText = preset.defaultHoursPerDay?.let { AppStrings.formatHours(it) } ?: ""
                                }
                            },
                            label = {
                                Text(
                                    if (preset.isCustom) preset.labelBn
                                    else "${preset.labelBn} (${preset.defaultWatts}W)"
                                )
                            },
                            modifier = Modifier.testTag("preset_${preset.id}")
                        )
                    }
                }
            }

            // Room selector (optional)
            Text(
                text = "ঘর নির্বাচন করুন (ঐচ্ছিক)",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                rooms.forEach { room ->
                    FilterChip(
                        selected = roomId == room.id,
                        onClick = { roomId = room.id },
                        label = { Text(room.displayName(language)) },
                        modifier = Modifier.testTag("editor_room_${room.id}")
                    )
                }
            }

            // Category selector
            Text(
                text = AppStrings.t(language, "সার্কিট ক্যাটাগরি", "Circuit Category"),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                LoadCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(categoryLabel(cat, language)) },
                        leadingIcon = {
                            Icon(
                                imageVector = categoryIcon(cat),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }
            }

            OutlinedTextField(
                value = nameBn,
                onValueChange = { nameBn = it },
                label = { Text("যন্ত্রের নাম (যেমন: ছোট ফ্যান, রাউটার)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("load_name_bn_input")
            )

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
                    modifier = Modifier
                        .weight(1f)
                        .testTag("load_watt_input")
                )
                OutlinedTextField(
                    value = qtyText,
                    onValueChange = { qtyText = it.filter(Char::isDigit).take(2) },
                    label = { Text("সংখ্যা (Qty)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("load_qty_input")
                )
            }

            Text(
                text = "দিনে কতক্ষণ চলে? (ঘণ্টা)",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                quickHourOptions.forEach { h ->
                    val label = AppStrings.formatHours(h)
                    FilterChip(
                        selected = hoursText.toDoubleOrNull() == h,
                        onClick = { hoursText = label },
                        label = { Text("$label ঘঃ") }
                    )
                }
            }

            OutlinedTextField(
                value = hoursText,
                onValueChange = { raw ->
                    val filtered = raw.filter { it.isDigit() || it == '.' }
                    if (filtered.count { it == '.' } <= 1) {
                        hoursText = filtered.take(5)
                    }
                },
                label = { Text("দিনে কতক্ষণ চলে (ঘণ্টা)") },
                placeholder = { Text("যেমন: 8, 5, 6, 1") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                supportingText = {
                    Text(
                        "দৈনিক খরচ: ${AppStrings.formatKwh(previewDailyKwh)}  (${previewWatts}W × ${AppStrings.formatHours(previewHours)} ÷ 1000)"
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("load_hours_input")
            )

            if (errorMsg != null) {
                Text(
                    text = errorMsg!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (existing != null && onDelete != null) {
                    OutlinedButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("delete_load_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("মুছুন")
                    }
                }
                Button(
                    onClick = {
                        val watts = wattsText.toIntOrNull() ?: 0
                        val qty = qtyText.toIntOrNull() ?: 0
                        val hours = hoursText.toDoubleOrNull() ?: -1.0
                        when {
                            watts <= 0 || qty <= 0 -> {
                                errorMsg = "ওয়াট এবং সংখ্যা অবশ্যই 0 এর চেয়ে বেশি হতে হবে।"
                            }
                            hours < 0.0 || hours > 24.0 -> {
                                errorMsg = "দিনে কতক্ষণ চলে (ঘণ্টা) 0 থেকে 24 এর মধ্যে দিন।"
                            }
                            else -> {
                                val resolvedEn = nameEn.ifBlank { nameBn.ifBlank { category.name } }
                                val resolvedBn = nameBn.ifBlank { resolvedEn }
                                onSave(resolvedEn, resolvedBn, category, watts, qty, roomId, hours)
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("save_load_button")
                ) {
                    Text(AppStrings.t(language, "সংরক্ষণ করুন", "Save Load"))
                }
            }
        }
    }
}
