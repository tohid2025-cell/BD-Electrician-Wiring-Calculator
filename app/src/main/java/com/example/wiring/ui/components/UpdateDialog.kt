package com.example.wiring.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.wiring.model.AppLanguage
import com.example.wiring.model.VersionInfo
import com.example.wiring.ui.AppStrings

@Composable
fun UpdateAvailableDialog(
    language: AppLanguage,
    versionInfo: VersionInfo,
    installedVersionName: String,
    isDownloading: Boolean,
    downloadProgress: Int,
    onUpdate: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!isDownloading) onDismiss() },
        icon = {
            Icon(
                imageVector = Icons.Filled.SystemUpdate,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
        },
        title = {
            Text(
                text = AppStrings.t(
                    language,
                    "নতুন আপডেট পাওয়া গেছে (v${versionInfo.versionName})",
                    "Update Available (v${versionInfo.versionName})"
                ),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = AppStrings.t(
                        language,
                        "বর্তমান সংস্করণ: v$installedVersionName → নতুন: v${versionInfo.versionName}",
                        "Installed: v$installedVersionName → New: v${versionInfo.versionName}"
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                if (versionInfo.changelogBn.isNotBlank()) {
                    Text(
                        text = versionInfo.changelogBn,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                if (versionInfo.changelogEn.isNotBlank()) {
                    Text(
                        text = versionInfo.changelogEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                ) {
                    Text(
                        text = "অ্যান্ড্রয়েড নিরাপত্তার কারণে APK ডাউনলোড শেষে একবার 'Install' বাটনে ট্যাপ করতে হবে।\nAndroid requires one tap on 'Install' to complete updating.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (isDownloading) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        LinearProgressIndicator(
                            progress = { (downloadProgress / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "$downloadProgress%",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onUpdate,
                enabled = !isDownloading,
                modifier = Modifier.testTag("confirm_update_button")
            ) {
                Text(
                    if (isDownloading) {
                        AppStrings.t(language, "ডাউনলোড হচ্ছে...", "Downloading...")
                    } else {
                        AppStrings.t(language, "আপডেট", "Update")
                    }
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isDownloading,
                modifier = Modifier.testTag("dismiss_update_button")
            ) {
                Text(AppStrings.t(language, "পরে", "Later"))
            }
        }
    )
}
