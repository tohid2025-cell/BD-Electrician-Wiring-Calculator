package com.example.wiring.data

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.wiring.model.VersionInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit

sealed class UpdateCheckResult {
    data class UpdateAvailable(val versionInfo: VersionInfo) : UpdateCheckResult()
    data class UpToDate(val currentVersionName: String) : UpdateCheckResult()
    data object NotConfigured : UpdateCheckResult()
    data class Error(val message: String) : UpdateCheckResult()
}

sealed class ConfigSyncResult {
    data class Synced(val settingsJson: String?, val rulesJson: String?) : ConfigSyncResult()
    data object NotConfigured : ConfigSyncResult()
    data class Error(val message: String) : ConfigSyncResult()
}

class UpdateManager(private val context: Context) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    fun isUrlConfigured(url: String): Boolean =
        url.startsWith("https://") && !url.contains("<user>") && !url.contains("<repo>")

    suspend fun checkForAppUpdate(versionUrl: String, installedVersionCode: Int, installedVersionName: String): UpdateCheckResult =
        withContext(Dispatchers.IO) {
            if (!isUrlConfigured(versionUrl)) return@withContext UpdateCheckResult.NotConfigured
            try {
                val request = Request.Builder()
                    .url(versionUrl)
                    .header("Cache-Control", "no-cache")
                    .build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        return@withContext UpdateCheckResult.Error("HTTP ${response.code}")
                    }
                    val body = response.body?.string().orEmpty()
                    val info = ConfigParser.parseVersionInfo(body)
                        ?: return@withContext UpdateCheckResult.Error("Invalid version.json")
                    if (info.versionCode > installedVersionCode) {
                        UpdateCheckResult.UpdateAvailable(info)
                    } else {
                        UpdateCheckResult.UpToDate(installedVersionName)
                    }
                }
            } catch (e: Exception) {
                UpdateCheckResult.Error(e.localizedMessage ?: "Network error")
            }
        }

    suspend fun syncRemoteConfigs(settingsUrl: String, rulesUrl: String): ConfigSyncResult =
        withContext(Dispatchers.IO) {
            if (!isUrlConfigured(settingsUrl) && !isUrlConfigured(rulesUrl)) {
                return@withContext ConfigSyncResult.NotConfigured
            }
            try {
                val settingsBody = if (isUrlConfigured(settingsUrl)) fetchText(settingsUrl) else null
                val rulesBody = if (isUrlConfigured(rulesUrl)) fetchText(rulesUrl) else null
                if (settingsBody == null && rulesBody == null) {
                    ConfigSyncResult.Error("Could not fetch config files")
                } else {
                    ConfigSyncResult.Synced(settingsBody, rulesBody)
                }
            } catch (e: Exception) {
                ConfigSyncResult.Error(e.localizedMessage ?: "Network error")
            }
        }

    suspend fun downloadAndLaunchInstaller(
        apkUrl: String,
        assetName: String,
        onProgress: (Int) -> Unit
    ): Result<Unit> = withContext(Dispatchers.IO) {
        if (!isUrlConfigured(apkUrl)) {
            return@withContext Result.failure(IllegalStateException("APK URL not configured"))
        }
        try {
            val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
            val safeFileName = assetName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
                .ifBlank { "app-release.apk" }
            val apkFile = File(updatesDir, safeFileName)

            val request = Request.Builder().url(apkUrl).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(IllegalStateException("HTTP ${response.code}"))
                }
                val body = response.body ?: return@withContext Result.failure(IllegalStateException("Empty APK"))
                val totalBytes = body.contentLength()
                body.byteStream().use { input ->
                    apkFile.outputStream().use { output ->
                        val buffer = ByteArray(16 * 1024)
                        var copied = 0L
                        var read: Int
                        while (input.read(buffer).also { read = it } != -1) {
                            output.write(buffer, 0, read)
                            copied += read
                            if (totalBytes > 0) {
                                onProgress(((copied * 100) / totalBytes).toInt().coerceIn(0, 100))
                            }
                        }
                    }
                }
            }

            withContext(Dispatchers.Main) {
                val contentUri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    apkFile
                )
                val installIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(contentUri, "application/vnd.android.package-archive")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(installIntent)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun fetchText(url: String): String? {
        val request = Request.Builder()
            .url(url)
            .header("Cache-Control", "no-cache")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return null
            return response.body?.string()
        }
    }
}
