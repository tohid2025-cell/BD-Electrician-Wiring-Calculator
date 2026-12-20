package com.example.wiring.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cable
import androidx.compose.material.icons.filled.ElectricMeter
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MonoSpecStyle
import com.example.ui.theme.SafeEmerald
import com.example.ui.theme.SafeEmeraldContainerDark
import com.example.ui.theme.SafeEmeraldContainerLight
import com.example.ui.theme.SafeOnEmeraldContainerDark
import com.example.ui.theme.SafeOnEmeraldContainerLight
import com.example.ui.theme.SafetyOnRedContainerDark
import com.example.ui.theme.SafetyOnRedContainerLight
import com.example.ui.theme.SafetyRed
import com.example.ui.theme.SafetyRedContainerDark
import com.example.ui.theme.SafetyRedContainerLight
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainerDark
import com.example.ui.theme.WarningAmberContainerLight
import com.example.ui.theme.WarningOnAmberContainerDark
import com.example.ui.theme.WarningOnAmberContainerLight
import com.example.wiring.model.AppLanguage
import com.example.wiring.model.CircuitResult
import com.example.wiring.model.MainLineResult
import com.example.wiring.ui.AppStrings
import com.example.wiring.ui.WireGuideUiState
import com.example.wiring.ui.components.CableBadge
import com.example.wiring.ui.components.McbBadge
import com.example.wiring.ui.components.SafetyNoticeCard
import com.example.wiring.ui.components.mcbAccentColor

@Composable
fun PlanScreen(
    state: WireGuideUiState,
    onExportImage: () -> Unit,
    onExportPdf: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val plan = state.plan
    val main = plan.mainLine
    val rules = plan.rulesUsed

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("plan_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Main Line Hero Card (meter / cut-out side -> DB)
        item {
            MainLineHeroCard(
                main = main,
                language = lang,
                sourceNote = AppStrings.t(lang, rules.mainSourceNoteBn, rules.mainSourceNoteEn),
                supplyVoltageV = rules.supplyVoltageV,
                marginPercent = ((rules.safetyMarginFactor - 1.0) * 100).toInt()
            )
        }

        // 2. Electricity Bill & Slab Breakdown Card
        item {
            BillBreakdownCard(
                state = state,
                onExportImage = onExportImage,
                onExportPdf = onExportPdf
            )
        }

        // 3. Sanctioned Load Warning / Bill Check Reminder
        item {
            SanctionedLoadCard(main = main, language = lang)
        }

        // 4. Visual DB Breaker Panel Strip
        item {
            DbPanelVisualStrip(
                main = main,
                circuits = plan.circuits,
                language = lang
            )
        }

        // 5. Circuit Schedule Table
        item {
            CircuitScheduleTable(
                circuits = plan.circuits,
                language = lang
            )
        }

        // 5. Calculation rules footnote
        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = AppStrings.t(lang, "হিসাবের নিয়ম", "Calculation Rules"),
                            style = MaterialTheme.typography.labelLarge
                        )
                        val marginPct = ((rules.safetyMarginFactor - 1.0) * 100).toInt()
                        Text(
                            text = AppStrings.t(
                                lang,
                                "• ভোল্টেজ: ${rules.supplyVoltageV} V (সিঙ্গেল ফেজ), সেফটি মার্জিন: +${marginPct}%\n• প্রতিটি এসি আলাদা সার্কিট; ফ্রিজ ও সকেট আলাদা সার্কিট\n• লাইট ও ফ্যান গ্রুপ: সর্বোচ্চ ${rules.lightFanMaxWatts} W অথবা ${rules.lightFanMaxPoints} পয়েন্ট (যেটি আগে আসে)\n• প্রতিটি সার্কিটে কন্ডাক্টর: ${rules.conductorsDescriptionBn}",
                                "• Supply: ${rules.supplyVoltageV} V (Single Phase), Safety Margin: +${marginPct}%\n• Each AC gets its own circuit; Fridge & Socket are separate\n• Light & Fan group: max ${rules.lightFanMaxWatts} W or ${rules.lightFanMaxPoints} points (whichever comes first)\n• Conductors per circuit: ${rules.conductorsDescriptionEn}"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }

        // 6. Mandatory Dual-Language Safety Notice
        item {
            SafetyNoticeCard()
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun MainLineHeroCard(
    main: MainLineResult,
    language: AppLanguage,
    sourceNote: String,
    supplyVoltageV: Int,
    marginPercent: Int
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = Color(0xFF075470),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("main_line_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF063C52), Color(0xFF0B6280))
                    )
                )
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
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
                            imageVector = Icons.Filled.ElectricMeter,
                            contentDescription = null,
                            tint = Color(0xFFFBBF24),
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = AppStrings.t(
                                language,
                                "মেইন লাইন (মিটার → DB)",
                                "MAIN LINE (Meter → DB)"
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color.White.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = main.conductors,
                            style = MonoSpecStyle.copy(color = Color.White, fontSize = 11.sp),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                // Big Main MCB & Main Cable pair
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = Color.White.copy(alpha = 0.12f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = AppStrings.t(language, "মেইন MCB", "MAIN MCB"),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                            Text(
                                text = "${main.mainMcbRatingA} A",
                                style = MaterialTheme.typography.displaySmall.copy(
                                    color = Color(0xFFFDE68A),
                                    fontSize = 30.sp
                                )
                            )
                        }
                    }

                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = Color.White.copy(alpha = 0.12f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = AppStrings.t(language, "মেইন কেবল (কপার)", "MAIN CABLE"),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                            Text(
                                text = "${main.mainCableSizeMm2} mm²",
                                style = MaterialTheme.typography.displaySmall.copy(
                                    color = Color.White,
                                    fontSize = 26.sp
                                )
                            )
                        }
                    }
                }

                // Breakdown strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MainMetricItem(
                        label = AppStrings.t(language, "মোট লোড", "Connected"),
                        value = AppStrings.formatWatts(main.totalConnectedWatts)
                    )
                    MainMetricItem(
                        label = AppStrings.t(
                            language,
                            "ডাইভার্সিটি (${(main.diversityFactor * 100).toInt()}%)",
                            "Diversified (${main.diversityFactor})"
                        ),
                        value = AppStrings.formatWatts(main.diversifiedWatts.toInt())
                    )
                    MainMetricItem(
                        label = AppStrings.t(language, "হিসাব কারেন্ট (+$marginPercent%)", "Design I"),
                        value = AppStrings.formatAmps(main.designCurrentA)
                    )
                }

                Text(
                    text = sourceNote + " (${supplyVoltageV}V • Raw: ${AppStrings.formatAmps(main.rawConnectedCurrentA)})",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f),
                    lineHeight = 17.sp
                )
            }
        }
    }
}

@Composable
private fun MainMetricItem(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.72f)
        )
        Text(
            text = value,
            style = MonoSpecStyle.copy(color = Color.White, fontSize = 13.sp)
        )
    }
}

@Composable
private fun SanctionedLoadCard(main: MainLineResult, language: AppLanguage) {
    val dark = isSystemInDarkTheme()
    val isWarning = main.exceedsSanctionedLoad || main.diversifiedExceedsSanctionedLoad
    val bg = when {
        main.diversifiedExceedsSanctionedLoad -> if (dark) SafetyRedContainerDark else SafetyRedContainerLight
        main.exceedsSanctionedLoad -> if (dark) WarningAmberContainerDark else WarningAmberContainerLight
        else -> if (dark) SafeEmeraldContainerDark else SafeEmeraldContainerLight
    }
    val fg = when {
        main.diversifiedExceedsSanctionedLoad -> if (dark) SafetyOnRedContainerDark else SafetyOnRedContainerLight
        main.exceedsSanctionedLoad -> if (dark) WarningOnAmberContainerDark else WarningOnAmberContainerLight
        else -> if (dark) SafeOnEmeraldContainerDark else SafeOnEmeraldContainerLight
    }
    val accent = when {
        main.diversifiedExceedsSanctionedLoad -> SafetyRed
        main.exceedsSanctionedLoad -> WarningAmber
        else -> SafeEmerald
    }

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = bg,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sanctioned_load_card")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = if (isWarning) Icons.Filled.WarningAmber else Icons.Filled.Security,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = when {
                        main.diversifiedExceedsSanctionedLoad -> AppStrings.t(
                            language,
                            "সতর্কতা: অনুমোদিত লোডের চেয়ে বেশি!",
                            "Warning: Exceeds Sanctioned Load!"
                        )
                        main.exceedsSanctionedLoad -> AppStrings.t(
                            language,
                            "মনোযোগ দিন: মোট সংযুক্ত লোড সীমা ছাড়িয়েছে",
                            "Caution: Connected Load Exceeds Limit"
                        )
                        else -> AppStrings.t(
                            language,
                            "অনুমোদিত লোড সীমার মধ্যে রয়েছে",
                            "Within Configured Sanctioned Load"
                        )
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = fg
                )
                Text(
                    text = AppStrings.t(
                        language,
                        "মোট লোড: ${AppStrings.formatWatts(main.totalConnectedWatts)} | সীমা: ${AppStrings.formatWatts(main.sanctionedLoadLimitW)}। দয়া করে আপনার বিদ্যুৎ বিলে লেখা অনুমোদিত লোড (Sanctioned Load) অবশ্যই যাচাই করুন।",
                        "Connected: ${AppStrings.formatWatts(main.totalConnectedWatts)} | Limit: ${AppStrings.formatWatts(main.sanctionedLoadLimitW)}. Please check the sanctioned load printed on your electricity bill."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = fg,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

@Composable
private fun DbPanelVisualStrip(
    main: MainLineResult,
    circuits: List<CircuitResult>,
    language: AppLanguage
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = AppStrings.t(
                    language,
                    "DB বোর্ড লেআউট (${circuits.size + 1}টি ব্রেকার)",
                    "Distribution Board Layout (${circuits.size + 1} Breakers)"
                ),
                style = MaterialTheme.typography.titleSmall
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BreakerModule(
                    title = "MAIN",
                    ratingA = main.mainMcbRatingA,
                    cableMm2 = main.mainCableSizeMm2,
                    isMain = true
                )
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(64.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )
                circuits.forEachIndexed { idx, c ->
                    BreakerModule(
                        title = "C${idx + 1}",
                        ratingA = c.mcbRatingA,
                        cableMm2 = c.cableSizeMm2,
                        isMain = false
                    )
                }
            }
        }
    }
}

@Composable
private fun BreakerModule(
    title: String,
    ratingA: Int,
    cableMm2: Double,
    isMain: Boolean
) {
    val accent = if (isMain) Color(0xFF075470) else mcbAccentColor(ratingA)
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (isMain) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        border = BorderStroke(if (isMain) 1.5.dp else 1.dp, accent.copy(alpha = 0.55f)),
        modifier = Modifier.width(if (isMain) 72.dp else 58.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.Bold
            )
            // Simulated MCB rocker switch bar
            Box(
                modifier = Modifier
                    .width(28.dp)
                    .height(10.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(accent)
            )
            Text(
                text = "${ratingA}A",
                style = MonoSpecStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold)
            )
            Text(
                text = "${cableMm2}mm²",
                style = MonoSpecStyle.copy(
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
private fun CircuitScheduleTable(
    circuits: List<CircuitResult>,
    language: AppLanguage
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("circuit_schedule_table")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = AppStrings.t(language, "সার্কিট ও কেবল তালিকা", "Circuit Schedule Table"),
                    style = MaterialTheme.typography.titleMedium
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Cable,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = AppStrings.t(language, "${circuits.size}টি সার্কিট", "${circuits.size} circuits"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (circuits.isEmpty()) {
                Text(
                    text = AppStrings.t(
                        language,
                        "কোনো সার্কিট নেই। লোড ট্যাবে গিয়ে লোড যোগ করুন।",
                        "No circuits yet. Add loads in the Loads tab."
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                val hScroll = rememberScrollState()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(hScroll)
                ) {
                    // Header row
                    Row(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TableCell(AppStrings.t(language, "সার্কিট নাম", "Circuit Name"), 172.dp, isHeader = true)
                        TableCell(AppStrings.t(language, "লোড (W)", "Load (W)"), 78.dp, isHeader = true, alignEnd = true)
                        TableCell(AppStrings.t(language, "কারেন্ট (A)", "Current (A)"), 84.dp, isHeader = true, alignEnd = true)
                        TableCell("MCB (A)", 72.dp, isHeader = true, alignCenter = true)
                        TableCell(AppStrings.t(language, "কেবল", "Cable"), 90.dp, isHeader = true, alignCenter = true)
                        TableCell(AppStrings.t(language, "কন্ডাক্টর", "Cond."), 64.dp, isHeader = true, alignCenter = true)
                    }

                    circuits.forEachIndexed { index, c ->
                        val rowBg = if (index % 2 == 1) {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                        } else {
                            Color.Transparent
                        }
                        Row(
                            modifier = Modifier
                                .background(rowBg)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.width(172.dp)) {
                                Text(
                                    text = c.displayName(language),
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = AppStrings.t(
                                        language,
                                        "পয়েন্ট: ${c.points} • রাও: ${AppStrings.formatAmps(c.rawCurrentA)}",
                                        "Pts: ${c.points} • Raw: ${AppStrings.formatAmps(c.rawCurrentA)}"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "${c.loadWatts}",
                                style = MonoSpecStyle.copy(fontSize = 12.5.sp),
                                textAlign = TextAlign.End,
                                modifier = Modifier
                                    .width(78.dp)
                                    .padding(end = 6.dp)
                            )
                            Text(
                                text = "%.2f".format(c.designCurrentA),
                                style = MonoSpecStyle.copy(fontSize = 12.5.sp),
                                textAlign = TextAlign.End,
                                modifier = Modifier
                                    .width(84.dp)
                                    .padding(end = 6.dp)
                            )
                            Box(
                                modifier = Modifier.width(72.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                McbBadge(c.mcbRatingA)
                            }
                            Box(
                                modifier = Modifier.width(90.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CableBadge(c.cableSizeMm2)
                            }
                            Text(
                                text = c.conductors,
                                style = MonoSpecStyle.copy(fontSize = 12.sp),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.width(64.dp)
                            )
                        }
                        if (index < circuits.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
                Text(
                    text = AppStrings.t(
                        language,
                        "← ডানে স্ক্রল করে সব কলাম দেখুন • কারেন্ট কলামে +২৫% সেফটি মার্জিন যুক্ত আছে।",
                        "← Scroll horizontally to view all columns • Current includes +25% margin."
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun TableCell(
    text: String,
    width: androidx.compose.ui.unit.Dp,
    isHeader: Boolean = false,
    alignEnd: Boolean = false,
    alignCenter: Boolean = false
) {
    Text(
        text = text,
        style = if (isHeader) {
            MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
        } else {
            MaterialTheme.typography.bodySmall
        },
        color = if (isHeader) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = when {
            alignEnd -> TextAlign.End
            alignCenter -> TextAlign.Center
            else -> TextAlign.Start
        },
        modifier = Modifier
            .width(width)
            .padding(end = if (alignEnd) 6.dp else 0.dp)
    )
}

@Composable
private fun BillBreakdownCard(
    state: WireGuideUiState,
    onExportImage: () -> Unit,
    onExportPdf: () -> Unit
) {
    val bill = state.bill
    val dark = isSystemInDarkTheme()
    val uncertainBg = if (dark) WarningAmberContainerDark else WarningAmberContainerLight
    val uncertainFg = if (dark) WarningOnAmberContainerDark else WarningOnAmberContainerLight

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bill_breakdown_card")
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ReceiptLong,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column {
                        Text(
                            text = "বিদ্যুৎ বিল হিসাব (স্ল্যাব অনুযায়ী)",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "দাম হালনাগাদ: ${state.tariff.updatedDate}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                if (bill.hasUncertainty) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = uncertainBg
                    ) {
                        Text(
                            text = "অনিশ্চিত",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = uncertainFg,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            // Daily kWh & Monthly Units
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("দৈনিক ব্যবহার", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(AppStrings.formatKwh(bill.dailyKwh), style = MonoSpecStyle.copy(fontSize = 13.5.sp, fontWeight = FontWeight.Bold))
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("মাসিক ইউনিট (×30)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${AppStrings.formatUnits(bill.monthlyUnits)} kWh", style = MonoSpecStyle.copy(fontSize = 13.5.sp, fontWeight = FontWeight.Bold))
                    }
                }
            }

            // Slab by slab table
            if (bill.slabCharges.isEmpty()) {
                Text(
                    text = "কোনো দৈনিক ঘণ্টা সেট করা হয়নি। প্রতিটি লোডে 'দিনে কতক্ষণ চলে' লিখলে বিল হিসাব হবে।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                bill.slabCharges.forEach { sc ->
                    val rateLabel = AppStrings.formatRateRange(sc.slab.effectiveMinRate, sc.slab.effectiveMaxRate)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = sc.slab.labelBn,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
                                )
                                if (sc.slab.uncertain && sc.slab.hasRange) {
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = uncertainBg
                                    ) {
                                        Text(
                                            text = "অনিশ্চিত",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                                            color = uncertainFg,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "${AppStrings.formatUnits(sc.units)} ইউনিট × $rateLabel",
                                style = MonoSpecStyle.copy(fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                        }
                        Text(
                            text = AppStrings.formatTkRange(sc.minCostTk, sc.maxCostTk),
                            style = MonoSpecStyle.copy(fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            // Daily & Monthly total cost (excluding VAT & demand charge)
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (bill.hasUncertainty) uncertainBg else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "দৈনিক খরচ (ভ্যাট/ডিমান্ড ছাড়া)",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (bill.hasUncertainty) uncertainFg else MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = AppStrings.formatTkRange(bill.minDailyTk, bill.maxDailyTk),
                            style = MonoSpecStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                            color = if (bill.hasUncertainty) uncertainFg else MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "মাসিক বিল (30 দিন)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (bill.hasUncertainty) uncertainFg else MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = AppStrings.formatTkRange(bill.minMonthlyTk, bill.maxMonthlyTk),
                            style = MonoSpecStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
                            color = if (bill.hasUncertainty) uncertainFg else MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            // Optional VAT / Demand Charge lines ONLY if entered by user
            if (bill.optionalMinTotalWithExtrasTk != null && bill.optionalMaxTotalWithExtrasTk != null) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        bill.optionalVatPercent?.takeIf { it > 0 }?.let { vat ->
                            Text(
                                text = "ঐচ্ছিক ভ্যাট ($vat%): ${AppStrings.formatTkRange(bill.optionalMinVatTk ?: 0.0, bill.optionalMaxVatTk ?: 0.0)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        bill.optionalDemandChargeTk?.takeIf { it > 0 }?.let { demand ->
                            Text(
                                text = "ঐচ্ছিক ডিমান্ড চার্জ: ${AppStrings.formatTk(demand)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "ঐচ্ছিক চার্জসহ আনুমানিক মোট: ${
                                AppStrings.formatTkRange(
                                    bill.optionalMinTotalWithExtrasTk!!,
                                    bill.optionalMaxTotalWithExtrasTk!!
                                )
                            }",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            Text(
                text = "ভ্যাট ও ডিমান্ড চার্জ মূল হিসাবের বাইরে রাখা হয়েছে। সেটিংস থেকে রেট পরিবর্তন ও ঐচ্ছিক ভ্যাট/ডিমান্ড যোগ করা যাবে।",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Share report actions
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
                        .testTag("plan_export_image_button")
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
                        .testTag("plan_export_pdf_button")
                ) {
                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("PDF শেয়ার", maxLines = 1)
                }
            }
        }
    }
}
