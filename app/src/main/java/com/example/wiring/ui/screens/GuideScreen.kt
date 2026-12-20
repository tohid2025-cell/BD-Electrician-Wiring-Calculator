package com.example.wiring.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MonoSpecStyle
import com.example.ui.theme.SafetyRed
import com.example.ui.theme.WarningAmber
import com.example.wiring.data.ProblemSeverity
import com.example.wiring.data.TroubleshootingData
import com.example.wiring.data.WiringProblem
import com.example.wiring.model.AppLanguage
import com.example.wiring.ui.AppStrings
import com.example.wiring.ui.WireGuideUiState
import com.example.wiring.ui.components.CableBadge
import com.example.wiring.ui.components.McbBadge
import com.example.wiring.ui.components.SafetyNoticeCard

@Composable
fun GuideScreen(
    state: WireGuideUiState,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    var expandedId by remember { mutableStateOf<String?>(TroubleshootingData.problems.first().id) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("guide_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = AppStrings.t(lang, "সম্ভাব্য সমস্যা ও সমাধান", "Possible Problems & Fixes"),
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = AppStrings.t(
                        lang,
                        "বাংলাদেশে বাসাবাড়ির ওয়্যারিংয়ে যে ৭টি সমস্যা বেশি দেখা যায় এবং করণীয়:",
                        "7 common house wiring faults in Bangladesh and what to do about each:"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(TroubleshootingData.problems, key = { it.id }) { problem ->
            ProblemCard(
                problem = problem,
                language = lang,
                expanded = expandedId == problem.id,
                onToggle = {
                    expandedId = if (expandedId == problem.id) null else problem.id
                }
            )
        }

        // Dynamic cable reference table pulled from wiring_rules.json
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = AppStrings.t(
                            lang,
                            "কেবল ও MCB রেফারেন্স টেবিল (কপার, PVC)",
                            "Cable & MCB Reference Chart (Copper, PVC)"
                        ),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = AppStrings.t(
                            lang,
                            "config/wiring_rules.json থেকে লোডকৃত (শুধু রেফারেন্সের জন্য):",
                            "Loaded from config/wiring_rules.json (for reference only):"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    val entries = state.rules.cableSizeMappingMm2.entries.sortedBy { it.key }
                    entries.forEachIndexed { idx, (mcb, mm2) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            McbBadge(mcb)
                            Text(
                                text = "→",
                                style = MonoSpecStyle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            CableBadge(mm2)
                            Text(
                                text = state.rules.conductorsPerCircuit,
                                style = MonoSpecStyle.copy(
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                        if (idx < entries.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            }
        }

        // Mandatory safety notice
        item {
            SafetyNoticeCard()
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ProblemCard(
    problem: WiringProblem,
    language: AppLanguage,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    val accent = when (problem.severity) {
        ProblemSeverity.CRITICAL -> SafetyRed
        ProblemSeverity.HIGH -> WarningAmber
        ProblemSeverity.MEDIUM -> MaterialTheme.colorScheme.primary
    }
    val severityLabel = when (problem.severity) {
        ProblemSeverity.CRITICAL -> AppStrings.t(language, "গুরুতর", "CRITICAL")
        ProblemSeverity.HIGH -> AppStrings.t(language, "উচ্চ ঝুঁকি", "HIGH")
        ProblemSeverity.MEDIUM -> AppStrings.t(language, "মাঝারি", "MEDIUM")
    }

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (expanded) 1.5.dp else 1.dp,
            color = if (expanded) accent.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .testTag("problem_card_${problem.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (problem.severity == ProblemSeverity.CRITICAL) {
                            Icons.Filled.WarningAmber
                        } else {
                            Icons.Filled.Build
                        },
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = problem.title(language),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = accent.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = severityLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = accent,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = problem.summary(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = AppStrings.t(language, "কেন হয়:", "Common Cause:"),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = problem.cause(language),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 18.sp
                        )
                    }
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = AppStrings.t(language, "করণীয় (সমাধান):", "What To Do:"),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = problem.action(language),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
