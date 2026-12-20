package com.example.wiring.ui.components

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Cable
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ElectricalServices
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Power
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.McbAmber
import com.example.ui.theme.McbBlue
import com.example.ui.theme.McbGreen
import com.example.ui.theme.McbOrange
import com.example.ui.theme.McbRed
import com.example.ui.theme.McbTeal
import com.example.ui.theme.MonoSpecStyle
import com.example.ui.theme.SafetyOnRedContainerDark
import com.example.ui.theme.SafetyOnRedContainerLight
import com.example.ui.theme.SafetyRed
import com.example.ui.theme.SafetyRedContainerDark
import com.example.ui.theme.SafetyRedContainerLight
import com.example.wiring.model.AppLanguage
import com.example.wiring.model.LoadCategory
import com.example.wiring.model.LoadItem
import com.example.wiring.ui.AppStrings

@Composable
fun LanguageTogglePill(
    language: AppLanguage,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val label = if (language == AppLanguage.BN) "বাংলা • EN" else "EN • বাংলা"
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

@Composable
fun SafetyNoticeCard(modifier: Modifier = Modifier) {
    val dark = isSystemInDarkTheme()
    val container = if (dark) SafetyRedContainerDark else SafetyRedContainerLight
    val content = if (dark) SafetyOnRedContainerDark else SafetyOnRedContainerLight

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("safety_notice_card"),
        shape = MaterialTheme.shapes.medium,
        color = container,
        border = BorderStroke(1.dp, SafetyRed.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(SafetyRed.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.WarningAmber,
                    contentDescription = "Safety warning",
                    tint = SafetyRed,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "নিরাপত্তা সতর্কতা / Safety Notice",
                    style = MaterialTheme.typography.labelLarge,
                    color = content
                )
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
    existing: LoadItem?,
    onDismiss: () -> Unit,
    onSave: (nameEn: String, nameBn: String, category: LoadCategory, watts: Int, qty: Int) -> Unit,
    onDelete: (() -> Unit)?
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var nameEn by remember(existing) { mutableStateOf(existing?.nameEn ?: "") }
    var nameBn by remember(existing) { mutableStateOf(existing?.nameBn ?: "") }
    var category by remember(existing) { mutableStateOf(existing?.category ?: LoadCategory.AC) }
    var wattsText by remember(existing) { mutableStateOf((existing?.wattageW ?: 1500).toString()) }
    var qtyText by remember(existing) { mutableStateOf((existing?.quantity ?: 1).toString()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (existing == null) {
                    AppStrings.t(language, "নতুন লোড যোগ করুন", "Add New Load")
                } else {
                    AppStrings.t(language, "লোড পরিবর্তন করুন", "Edit Load")
                },
                style = MaterialTheme.typography.headlineSmall
            )

            Text(
                text = AppStrings.t(language, "ক্যাটাগরি নির্বাচন করুন", "Select Category"),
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
                        onClick = {
                            category = cat
                            if (existing == null) {
                                wattsText = when (cat) {
                                    LoadCategory.AC -> "1500"
                                    LoadCategory.FAN -> "75"
                                    LoadCategory.LIGHT -> "12"
                                    LoadCategory.FRIDGE -> "150"
                                    LoadCategory.SOCKET -> "1000"
                                    LoadCategory.OTHER -> "500"
                                }
                            }
                        },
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
                label = { Text(AppStrings.t(language, "নাম (বাংলা)", "Name (Bangla)")) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("load_name_bn_input")
            )

            OutlinedTextField(
                value = nameEn,
                onValueChange = { nameEn = it },
                label = { Text(AppStrings.t(language, "নাম (ইংরেজি)", "Name (English)")) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("load_name_en_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = wattsText,
                    onValueChange = { wattsText = it.filter(Char::isDigit).take(5) },
                    label = { Text(AppStrings.t(language, "ওয়াট (W)", "Wattage (W)")) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("load_watt_input")
                )
                OutlinedTextField(
                    value = qtyText,
                    onValueChange = { qtyText = it.filter(Char::isDigit).take(2) },
                    label = { Text(AppStrings.t(language, "সংখ্যা (Qty)", "Quantity")) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("load_qty_input")
                )
            }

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
                        modifier = Modifier.testTag("delete_load_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(AppStrings.t(language, "মুছুন", "Delete"))
                    }
                }
                Button(
                    onClick = {
                        val watts = wattsText.toIntOrNull() ?: 0
                        val qty = qtyText.toIntOrNull() ?: 0
                        if (watts <= 0 || qty <= 0) {
                            errorMsg = AppStrings.t(
                                language,
                                "ওয়াট এবং সংখ্যা অবশ্যই ০ এর চেয়ে বেশি হতে হবে।",
                                "Wattage and quantity must be greater than 0."
                            )
                        } else {
                            onSave(nameEn, nameBn, category, watts, qty)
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
