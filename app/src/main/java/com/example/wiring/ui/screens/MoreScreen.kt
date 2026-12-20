package com.example.wiring.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ui.theme.MonoSpecStyle
import com.example.wiring.ui.AppStrings
import com.example.wiring.ui.WireGuideUiState
import com.example.wiring.ui.components.SafetyNoticeCard

@Composable
fun MoreScreen(
    state: WireGuideUiState,
    onSaveRules: (voltage: Int, sanctionedW: Int, diversity: Double, marginPct: Int) -> Unit,
    onResetRules: () -> Unit,
    onCheckUpdates: () -> Unit,
    onSyncConfig: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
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

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("more_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // PART 2 Placeholder Card
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("part2_placeholder_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ReceiptLong,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(26.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = AppStrings.t(
                                    lang,
                                    "পর্ব ২: বিদ্যুৎ বিল ক্যালকুলেটর",
                                    "PART 2: Electricity Bill Calculator"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = AppStrings.t(lang, "শীঘ্রই আসছে", "COMING SOON"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Text(
                        text = AppStrings.t(
                            lang,
                            "এই মডিউলটি ভবিষ্যতের আপডেটে যুক্ত হবে (modules/bill_calculator/README.md)। এখানে config/settings.json থেকে প্রতি ইউনিট ট্যারিফ, ডিমান্ড চার্জ, ভ্যাট এবং প্রিপেইড টোকেনের খরচ হিসাব করা হবে।",
                            "Placeholder reserved at modules/bill_calculator/README.md. It will use tariffs from config/settings.json for per-unit bill estimates, VAT, and prepaid token costs."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.9f)
                    )
                }
            }
        }

        // Editable Supply & Calculation Settings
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
                            text = AppStrings.t(lang, "সাপ্লাই ও হিসাবের সেটিংস", "Supply & Rule Settings"),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Text(
                        text = AppStrings.t(
                            lang,
                            "মূল ফাইল: config/wiring_rules.json ও config/settings.json",
                            "Source files: config/wiring_rules.json & config/settings.json"
                        ),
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
                            label = { Text(AppStrings.t(lang, "ভোল্টেজ (V)", "Voltage (V)")) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("setting_voltage_input")
                        )
                        OutlinedTextField(
                            value = marginText,
                            onValueChange = { marginText = it.filter(Char::isDigit).take(3) },
                            label = { Text(AppStrings.t(lang, "মার্জিন (%)", "Margin (%)")) },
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
                            label = { Text(AppStrings.t(lang, "অনুমোদিত লোড (W)", "Sanctioned (W)")) },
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
                            label = { Text(AppStrings.t(lang, "ডাইভার্সিটি (0.3–1)", "Diversity (0.3–1)")) },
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
                            modifier = Modifier.testTag("reset_rules_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.RestartAlt,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(AppStrings.t(lang, "ডিফল্ট", "Defaults"))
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
                                .testTag("save_rules_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Save,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(AppStrings.t(lang, "সেটিংস সংরক্ষণ", "Save Settings"))
                        }
                    }
                }
            }
        }

        // Auto-Update & GitHub Config Sync Card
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
                                text = AppStrings.t(lang, "আপডেট ও কনফিগ সিঙ্ক", "App Update & Config Sync"),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Text(
                            text = "v${state.installedVersionName} (${state.installedVersionCode})",
                            style = MonoSpecStyle,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Text(
                        text = AppStrings.t(
                            lang,
                            "অ্যাপটি প্রতিদিন একবার এবং চালু হলে config/version.json যাচাই করে। আপডেট করার সময় অ্যান্ড্রয়েডের নিয়মে ব্যবহারকারীকে একবার 'Install' বাটনে ট্যাপ করতে হয়।",
                            "Checks config/version.json on start and once daily. Android requires one tap on 'Install' by the user — this cannot be skipped without Play Store or device-owner rights."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onCheckUpdates,
                            enabled = !state.isCheckingUpdate,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("check_update_button")
                        ) {
                            if (state.isCheckingUpdate) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.SystemUpdate,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = AppStrings.t(lang, "আপডেট দেখুন", "Check Update"),
                                maxLines = 1
                            )
                        }

                        OutlinedButton(
                            onClick = onSyncConfig,
                            enabled = !state.isSyncingConfig,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sync_config_button")
                        ) {
                            if (state.isSyncingConfig) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.CloudSync,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = AppStrings.t(lang, "কনফিগ সিঙ্ক", "Sync Rules"),
                                maxLines = 1
                            )
                        }
                    }

                    Text(
                        text = state.settings.versionUrl,
                        style = MonoSpecStyle.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }

        item {
            SafetyNoticeCard()
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// TODO: PART 2 — bill calculator (per-unit tariff from settings.json, bill estimate, token cost). Waiting for user input.
