package com.example.wiring.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.ui.theme.SafetyRed
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.WarningAmber
import com.example.wiring.model.AppLanguage
import com.example.wiring.model.LoadCategory
import com.example.wiring.model.LoadItem
import com.example.wiring.ui.AppStrings
import com.example.wiring.ui.WireGuideUiState
import com.example.wiring.ui.components.CableBadge
import com.example.wiring.ui.components.McbBadge
import com.example.wiring.ui.components.SafetyNoticeCard
import com.example.wiring.ui.components.categoryIcon
import com.example.wiring.ui.components.categoryLabel
import com.example.wiring.ui.components.categoryTint

@Composable
fun LoadsScreen(
    state: WireGuideUiState,
    onAdjustQty: (String, Int) -> Unit,
    onEditLoad: (LoadItem) -> Unit,
    onResetDefaults: () -> Unit,
    onViewPlan: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val main = state.plan.mainLine

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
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
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = AppStrings.t(lang, "মোট সংযুক্ত লোড", "Total Connected Load"),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = AppStrings.formatWatts(main.totalConnectedWatts),
                                    style = MaterialTheme.typography.displaySmall,
                                    color = Color.White
                                )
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
                                label = AppStrings.t(lang, "সার্কিট", "Circuits"),
                                value = "${state.plan.circuits.size}",
                                modifier = Modifier.weight(1f)
                            )
                            SummaryStatTile(
                                label = AppStrings.t(lang, "মেইন MCB", "Main MCB"),
                                value = "${main.mainMcbRatingA}A",
                                modifier = Modifier.weight(1f)
                            )
                            SummaryStatTile(
                                label = AppStrings.t(lang, "মেইন কেবল", "Main Cable"),
                                value = "${main.mainCableSizeMm2} mm²",
                                modifier = Modifier.weight(1.2f)
                            )
                        }

                        if (main.exceedsSanctionedLoad) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = SafetyRed.copy(alpha = 0.9f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.WarningAmber,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = AppStrings.t(
                                            lang,
                                            "অনুমোদিত সীমা (${AppStrings.formatWatts(main.sanctionedLoadLimitW)}) অতিক্রম করেছে!",
                                            "Exceeds sanctioned limit (${AppStrings.formatWatts(main.sanctionedLoadLimitW)})!"
                                        ),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section Header + Reset action
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = AppStrings.t(lang, "বাসার লোড তালিকা", "House Load List"),
                    style = MaterialTheme.typography.titleMedium
                )
                OutlinedButton(
                    onClick = onResetDefaults,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("reset_loads_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.RestartAlt,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = AppStrings.t(lang, "রিসেট", "Reset"),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }

        if (state.loads.isEmpty()) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = AppStrings.t(
                                lang,
                                "কোনো লোড যোগ করা হয়নি। নিচের '+' বাটনে চাপুন।",
                                "No loads added yet. Tap '+' below to add appliances."
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(onClick = onResetDefaults) {
                            Text(AppStrings.t(lang, "উদাহরণ লোড ফিরিয়ে আনুন", "Restore Example Loads"))
                        }
                    }
                }
            }
        } else {
            items(state.loads, key = { it.id }) { item ->
                LoadItemCard(
                    item = item,
                    language = lang,
                    onAdjustQty = { delta -> onAdjustQty(item.id, delta) },
                    onEdit = { onEditLoad(item) }
                )
            }
        }

        // Quick action to jump straight to circuit results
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
                    text = AppStrings.t(
                        lang,
                        "সার্কিট ও কেবল তালিকা দেখুন (${state.plan.circuits.size}টি)",
                        "View Circuit & Cable Plan (${state.plan.circuits.size})"
                    ),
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

        // Mandatory safety notice
        item {
            SafetyNoticeCard()
            Spacer(modifier = Modifier.height(72.dp))
        }
    }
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
                    fontSize = 14.sp,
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
    language: AppLanguage,
    onAdjustQty: (Int) -> Unit,
    onEdit: () -> Unit
) {
    val tint = categoryTint(item.category)
    val ruleTag = when (item.category) {
        LoadCategory.AC -> AppStrings.t(
            language,
            "আলাদা সার্কিট ×${item.quantity}",
            "Dedicated ×${item.quantity}"
        )
        LoadCategory.LIGHT, LoadCategory.FAN -> AppStrings.t(
            language,
            "লাইট-ফ্যান গ্রুপ",
            "L&F Group"
        )
        LoadCategory.FRIDGE -> AppStrings.t(language, "আলাদা সার্কিট", "Dedicated")
        LoadCategory.SOCKET -> AppStrings.t(language, "সকেট সার্কিট", "Socket Circuit")
        LoadCategory.OTHER -> AppStrings.t(language, "আলাদা", "Separate")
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

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.displayName(language),
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${item.wattageW} W",
                            style = MonoSpecStyle.copy(
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 12.5.sp
                            )
                        )
                        Text(
                            text = "•",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = ruleTag,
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
                        contentDescription = AppStrings.t(language, "সম্পাদনা", "Edit load"),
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
                        text = AppStrings.t(
                            language,
                            "মোট: ${AppStrings.formatWatts(item.totalWatts)}",
                            "Total: ${AppStrings.formatWatts(item.totalWatts)}"
                        ),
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
                                contentDescription = AppStrings.t(language, "কমান", "Decrease quantity"),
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
                                contentDescription = AppStrings.t(language, "বাড়ান", "Increase quantity"),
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
