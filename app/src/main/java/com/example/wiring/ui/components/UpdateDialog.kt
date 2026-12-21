package com.example.wiring.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Security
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.wiring.model.AppLanguage
import com.example.wiring.model.VersionInfo
import java.util.Locale

@Composable
fun UpdateAvailableDialog(
    language: AppLanguage,
    versionInfo: VersionInfo,
    installedVersionName: String,
    installedVersionCode: Int,
    isDownloading: Boolean,
    downloadProgress: Int,
    downloadedBytes: Long,
    totalBytes: Long,
    errorMessageBn: String?,
    onUpdate: () -> Unit,
    onDismiss: () -> Unit
) {
    val sizeLine = when {
        totalBytes > 0L -> {
            val doneMb = downloadedBytes / (1024.0 * 1024.0)
            val totalMb = totalBytes / (1024.0 * 1024.0)
            String.format(Locale.US, "%d%% (%.1f / %.1f MB)", downloadProgress.coerceIn(0, 100), doneMb, totalMb)
        }
        downloadedBytes > 0L -> {
            val doneMb = downloadedBytes / (1024.0 * 1024.0)
            String.format(Locale.US, "%.1f MB ডাউনলোড হয়েছে...", doneMb)
        }
        else -> "শুরু হচ্ছে..."
    }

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
                text = "নতুন আপডেট পাওয়া গেছে (v${versionInfo.versionName})",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "বর্তমান: v$installedVersionName ($installedVersionCode) → নতুন: v${versionInfo.versionName} (${versionInfo.versionCode})",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                if (versionInfo.changelogBn.isNotBlank()) {
                    Text(
                        text = versionInfo.changelogBn,
                        style = MaterialTheme.typography.bodySmall
                    )
                } else if (versionInfo.changelogEn.isNotBlank()) {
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
                        text = "APK ডাউনলোড শেষে অ্যান্ড্রয়েডের ইনস্টলার খুলে যাবে। আপডেট সম্পন্ন করতে একবার 'Install' চাপুন।",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp)
                    )
                }

                if (isDownloading) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (downloadProgress in 0..100 && totalBytes > 0L) {
                            LinearProgressIndicator(
                                progress = { (downloadProgress / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("update_progress_bar")
                            )
                        } else {
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("update_progress_bar")
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = sizeLine,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }

                if (!errorMessageBn.isNullOrBlank()) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Text(
                            text = errorMessageBn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onUpdate,
                enabled = !isDownloading,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_update_button")
            ) {
                Text(
                    if (isDownloading) "ডাউনলোড হচ্ছে..." else "আপডেট করুন"
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isDownloading,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("dismiss_update_button")
            ) {
                Text("পরে")
            }
        }
    )
}

@Composable
fun InstallPermissionDialog(
    onOpenSettings: () -> Unit,
    onRetryInstall: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Filled.Security,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
        },
        title = {
            Text(
                text = "ইনস্টল অনুমতি প্রয়োজন",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "APK ডাউনলোড সম্পন্ন হয়েছে। ইনস্টল করার জন্য নিচের ধাপটি অনুসরণ করুন:",
                    style = MaterialTheme.typography.bodyMedium
                )
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                ) {
                    Text(
                        text = "1. নিচের 'অনুমতি চালু করুন' বাটনে চাপুন।\n2. 'অজানা উৎস থেকে ইনস্টল' (Install unknown apps) অপশনটি চালু করুন।\n3. এই অ্যাপে ফিরে এসে 'এখনই ইনস্টল করুন' চাপুন।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onOpenSettings,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("open_install_permission_button")
            ) {
                Text("অনুমতি চালু করুন")
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TextButton(
                    onClick = onRetryInstall,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("retry_install_button")
                ) {
                    Text("এখনই ইনস্টল")
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("বন্ধ করুন")
                }
            }
        }
    )
}
