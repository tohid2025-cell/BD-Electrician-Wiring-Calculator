package com.example.wiring.data

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.core.content.FileProvider
import com.example.wiring.model.VersionInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileNotFoundException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

sealed class UpdateCheckResult {
    data class UpdateAvailable(val versionInfo: VersionInfo) : UpdateCheckResult()
    data class UpToDate(val currentVersionName: String, val remoteVersionName: String) : UpdateCheckResult()
    data object NotConfigured : UpdateCheckResult()
    data class Error(val messageBn: String, val detail: String = "") : UpdateCheckResult()
}

sealed class ApkDownloadInstallResult {
    data class InstallerLaunched(val apkFile: File) : ApkDownloadInstallResult()
    data class PermissionRequired(val apkFile: File) : ApkDownloadInstallResult()
    data class Failed(val messageBn: String, val detail: String = "") : ApkDownloadInstallResult()
}

sealed class ConfigSyncResult {
    data class Synced(val settingsJson: String?, val rulesJson: String?) : ConfigSyncResult()
    data object NotConfigured : ConfigSyncResult()
    data class Error(val message: String) : ConfigSyncResult()
}

class UpdateManager(private val context: Context) {

    companion object {
        const val TAG = "WireGuideUpdater"
        const val DEFAULT_VERSION_URL =
            "https://raw.githubusercontent.com/tohid2025-cell/BD-Electrician-Wiring-Calculator/main/config/version.json"
        const val DEFAULT_RELEASE_APK_URL =
            "https://github.com/tohid2025-cell/BD-Electrician-Wiring-Calculator/releases/latest/download/app-release.apk"
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    fun isUrlConfigured(url: String): Boolean =
        url.startsWith("https://") && !url.contains("<user>") && !url.contains("<repo>")

    fun hasInternetConnection(): Boolean {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return true
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (_: Exception) {
            true
        }
    }

    fun canRequestPackageInstalls(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                context.packageManager.canRequestPackageInstalls()
            } catch (e: Exception) {
                Log.w(TAG, "canRequestPackageInstalls check failed: ${e.message}")
                false
            }
        } else {
            true
        }
    }

    fun buildUnknownSourcesSettingsIntent(): Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        } else {
            Intent(Settings.ACTION_SECURITY_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
    }

    private fun logStep(message: String, onLog: ((String) -> Unit)?, isError: Boolean = false) {
        val ts = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        val line = "[$ts] $message"
        if (isError) Log.e(TAG, line) else Log.i(TAG, line)
        onLog?.invoke(line)
    }

    suspend fun checkForAppUpdate(
        versionUrl: String,
        installedVersionCode: Int,
        installedVersionName: String,
        onLog: ((String) -> Unit)? = null
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        val effectiveUrl = if (isUrlConfigured(versionUrl)) versionUrl else DEFAULT_VERSION_URL
        logStep("CHECK START → $effectiveUrl (installed=$installedVersionName/$installedVersionCode)", onLog)

        if (!hasInternetConnection()) {
            val msg = "ইন্টারনেট সংযোগ নেই। ইন্টারনেট চালু করে আবার চেষ্টা করুন।"
            logStep("CHECK FAILED → No internet connection", onLog, isError = true)
            return@withContext UpdateCheckResult.Error(msg, "NO_INTERNET")
        }

        try {
            val request = Request.Builder()
                .url(effectiveUrl)
                .header("Cache-Control", "no-cache")
                .header("Pragma", "no-cache")
                .header("User-Agent", "WireGuideBD/$installedVersionName")
                .build()

            client.newCall(request).execute().use { response ->
                logStep("CHECK HTTP → ${response.code} ${response.message}", onLog)
                if (!response.isSuccessful) {
                    val msg = when (response.code) {
                        404 -> "সার্ভারে config/version.json ফাইল পাওয়া যায়নি (HTTP 404)।"
                        in 500..599 -> "GitHub সার্ভারে সমস্যা হচ্ছে (HTTP ${response.code})। পরে আবার চেষ্টা করুন।"
                        else -> "আপডেট যাচাই ব্যর্থ হয়েছে (HTTP ${response.code})।"
                    }
                    logStep("CHECK FAILED → HTTP ${response.code}", onLog, isError = true)
                    return@withContext UpdateCheckResult.Error(msg, "HTTP_${response.code}")
                }

                val body = response.body?.string().orEmpty()
                if (body.isBlank()) {
                    val msg = "version.json ফাইলটি খালি পাওয়া গেছে।"
                    logStep("CHECK FAILED → Empty response body", onLog, isError = true)
                    return@withContext UpdateCheckResult.Error(msg, "EMPTY_BODY")
                }

                val info = ConfigParser.parseVersionInfo(body)
                if (info == null) {
                    val msg = "version.json ফাইলের তথ্য সঠিক নয়।"
                    logStep("CHECK FAILED → Failed to parse version.json", onLog, isError = true)
                    return@withContext UpdateCheckResult.Error(msg, "INVALID_JSON")
                }

                logStep(
                    "CHECK COMPARE → remote=${info.versionName} (${info.versionCode}) vs installed=$installedVersionName ($installedVersionCode)",
                    onLog
                )
                if (info.versionCode > installedVersionCode) {
                    logStep("CHECK RESULT → Update available: v${info.versionName}", onLog)
                    UpdateCheckResult.UpdateAvailable(info)
                } else {
                    logStep("CHECK RESULT → Already up to date", onLog)
                    UpdateCheckResult.UpToDate(installedVersionName, info.versionName)
                }
            }
        } catch (e: UnknownHostException) {
            val msg = "ইন্টারনেট সংযোগ নেই বা GitHub খুঁজে পাওয়া যায়নি।"
            logStep("CHECK FAILED → UnknownHostException: ${e.message}", onLog, isError = true)
            UpdateCheckResult.Error(msg, e.javaClass.simpleName)
        } catch (e: ConnectException) {
            val msg = "সার্ভারের সাথে সংযোগ করা যায়নি। ইন্টারনেট যাচাই করুন।"
            logStep("CHECK FAILED → ConnectException: ${e.message}", onLog, isError = true)
            UpdateCheckResult.Error(msg, e.javaClass.simpleName)
        } catch (e: SocketTimeoutException) {
            val msg = "সময় শেষ হয়েছে (Timeout)। আবার চেষ্টা করুন।"
            logStep("CHECK FAILED → SocketTimeoutException: ${e.message}", onLog, isError = true)
            UpdateCheckResult.Error(msg, e.javaClass.simpleName)
        } catch (e: Exception) {
            val msg = "আপডেট যাচাই ব্যর্থ: ${e.localizedMessage ?: "অজানা ত্রুটি"}"
            logStep("CHECK FAILED → ${e.javaClass.simpleName}: ${e.message}", onLog, isError = true)
            UpdateCheckResult.Error(msg, e.message.orEmpty())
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
                    ConfigSyncResult.Error("কনফিগ ফাইল ডাউনলোড করা যায়নি")
                } else {
                    ConfigSyncResult.Synced(settingsBody, rulesBody)
                }
            } catch (e: Exception) {
                ConfigSyncResult.Error(e.localizedMessage ?: "Network error")
            }
        }

    suspend fun downloadApkAndPrepareInstall(
        apkUrl: String,
        assetName: String,
        onProgress: (percent: Int, downloadedBytes: Long, totalBytes: Long) -> Unit,
        onLog: ((String) -> Unit)? = null
    ): ApkDownloadInstallResult = withContext(Dispatchers.IO) {
        val effectiveUrl = if (isUrlConfigured(apkUrl)) apkUrl else DEFAULT_RELEASE_APK_URL
        logStep("DOWNLOAD START → $effectiveUrl", onLog)

        if (!hasInternetConnection()) {
            val msg = "ইন্টারনেট সংযোগ নেই। ডাউনলোড করার আগে ইন্টারনেট চালু করুন।"
            logStep("DOWNLOAD FAILED → No internet connection", onLog, isError = true)
            return@withContext ApkDownloadInstallResult.Failed(msg, "NO_INTERNET")
        }

        val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
        val safeFileName = assetName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            .ifBlank { "app-release.apk" }
        val tempFile = File(updatesDir, "$safeFileName.part")
        val apkFile = File(updatesDir, safeFileName)

        try {
            val request = Request.Builder()
                .url(effectiveUrl)
                .header("User-Agent", "WireGuideBD-Updater")
                .build()

            client.newCall(request).execute().use { response ->
                logStep(
                    "DOWNLOAD HTTP → ${response.code} ${response.message} (final=${response.request.url})",
                    onLog
                )
                if (!response.isSuccessful) {
                    val msg = when (response.code) {
                        404 -> "রিলিজ APK ফাইল পাওয়া যায়নি (HTTP 404)। GitHub Release চেক করুন।"
                        in 500..599 -> "সার্ভার সমস্যার কারণে ডাউনলোড ব্যর্থ (HTTP ${response.code})।"
                        else -> "APK ডাউনলোড ব্যর্থ হয়েছে (HTTP ${response.code})।"
                    }
                    logStep("DOWNLOAD FAILED → HTTP ${response.code}", onLog, isError = true)
                    return@withContext ApkDownloadInstallResult.Failed(msg, "HTTP_${response.code}")
                }

                val body = response.body
                if (body == null) {
                    val msg = "সার্ভার থেকে খালি ফাইল এসেছে।"
                    logStep("DOWNLOAD FAILED → Response body is null", onLog, isError = true)
                    return@withContext ApkDownloadInstallResult.Failed(msg, "EMPTY_BODY")
                }

                val totalBytes = body.contentLength()
                var lastLoggedBucket = -1
                body.byteStream().use { input ->
                    tempFile.outputStream().use { output ->
                        val buffer = ByteArray(16 * 1024)
                        var copied = 0L
                        var read: Int
                        while (input.read(buffer).also { read = it } != -1) {
                            output.write(buffer, 0, read)
                            copied += read
                            val pct = if (totalBytes > 0) {
                                ((copied * 100) / totalBytes).toInt().coerceIn(0, 100)
                            } else {
                                -1
                            }
                            onProgress(pct, copied, totalBytes)
                            if (pct >= 0 && pct / 25 > lastLoggedBucket) {
                                lastLoggedBucket = pct / 25
                                logStep("DOWNLOAD PROGRESS → $pct% ($copied / $totalBytes bytes)", onLog)
                            }
                        }
                    }
                }

                if (!tempFile.exists() || tempFile.length() == 0L) {
                    tempFile.delete()
                    val msg = "ডাউনলোড করা APK ফাইলটি খালি বা নষ্ট।"
                    logStep("DOWNLOAD FAILED → Temp file missing or 0 bytes", onLog, isError = true)
                    return@withContext ApkDownloadInstallResult.Failed(msg, "ZERO_BYTES")
                }

                if (apkFile.exists()) apkFile.delete()
                if (!tempFile.renameTo(apkFile)) {
                    tempFile.copyTo(apkFile, overwrite = true)
                    tempFile.delete()
                }
                logStep("DOWNLOAD COMPLETE → ${apkFile.absolutePath} (${apkFile.length()} bytes)", onLog)
            }

            if (!canRequestPackageInstalls()) {
                logStep("INSTALL PERMISSION NEEDED → REQUEST_INSTALL_PACKAGES not granted", onLog, isError = true)
                return@withContext ApkDownloadInstallResult.PermissionRequired(apkFile)
            }

            launchInstaller(apkFile, onLog)
        } catch (e: UnknownHostException) {
            tempFile.delete()
            val msg = "ইন্টারনেট সংযোগ নেই। ডাউনলোড করা যায়নি।"
            logStep("DOWNLOAD FAILED → UnknownHostException: ${e.message}", onLog, isError = true)
            ApkDownloadInstallResult.Failed(msg, e.javaClass.simpleName)
        } catch (e: SocketTimeoutException) {
            tempFile.delete()
            val msg = "ডাউনলোডের সময় শেষ হয়েছে (Timeout)। আবার চেষ্টা করুন।"
            logStep("DOWNLOAD FAILED → SocketTimeoutException: ${e.message}", onLog, isError = true)
            ApkDownloadInstallResult.Failed(msg, e.javaClass.simpleName)
        } catch (e: FileNotFoundException) {
            tempFile.delete()
            val msg = "ফাইল সংরক্ষণ বা খুঁজে পাওয়া যায়নি।"
            logStep("DOWNLOAD FAILED → FileNotFoundException: ${e.message}", onLog, isError = true)
            ApkDownloadInstallResult.Failed(msg, e.javaClass.simpleName)
        } catch (e: Exception) {
            tempFile.delete()
            val msg = "ডাউনলোড ব্যর্থ হয়েছে: ${e.localizedMessage ?: "অজানা ত্রুটি"}"
            logStep("DOWNLOAD FAILED → ${e.javaClass.simpleName}: ${e.message}", onLog, isError = true)
            ApkDownloadInstallResult.Failed(msg, e.message.orEmpty())
        }
    }

    suspend fun launchInstaller(
        apkFile: File,
        onLog: ((String) -> Unit)? = null
    ): ApkDownloadInstallResult = withContext(Dispatchers.Main) {
        if (!apkFile.exists() || apkFile.length() == 0L) {
            val msg = "ইনস্টল করার জন্য APK ফাইল পাওয়া যায়নি। আবার ডাউনলোড করুন।"
            logStep("INSTALL FAILED → APK file missing: ${apkFile.absolutePath}", onLog, isError = true)
            return@withContext ApkDownloadInstallResult.Failed(msg, "FILE_MISSING")
        }

        if (!canRequestPackageInstalls()) {
            logStep("INSTALL PERMISSION NEEDED → waiting for user to allow unknown sources", onLog, isError = true)
            return@withContext ApkDownloadInstallResult.PermissionRequired(apkFile)
        }

        try {
            val authority = "${context.packageName}.fileprovider"
            val contentUri = FileProvider.getUriForFile(context, authority, apkFile)
            logStep("INSTALL INTENT → authority=$authority uri=$contentUri", onLog)

            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(installIntent)
            logStep("INSTALL INTENT → Launched Android package installer", onLog)
            ApkDownloadInstallResult.InstallerLaunched(apkFile)
        } catch (e: SecurityException) {
            logStep("INSTALL FAILED → SecurityException: ${e.message}", onLog, isError = true)
            ApkDownloadInstallResult.PermissionRequired(apkFile)
        } catch (e: Exception) {
            val msg = "ইনস্টলার খোলা যায়নি: ${e.localizedMessage ?: "অজানা ত্রুটি"}"
            logStep("INSTALL FAILED → ${e.javaClass.simpleName}: ${e.message}", onLog, isError = true)
            ApkDownloadInstallResult.Failed(msg, e.message.orEmpty())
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
