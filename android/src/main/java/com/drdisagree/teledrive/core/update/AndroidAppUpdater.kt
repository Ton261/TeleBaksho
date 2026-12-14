package com.drdisagree.teledrive.core.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.drdisagree.teledrive.core.common.SafeLog
import com.drdisagree.teledrive.presentation.common.openLink
import com.drdisagree.teledrive.presentation.platform.AppUpdater
import com.drdisagree.teledrive.presentation.platform.UpdateInstallState
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Downloads the device-matching release APK into `cacheDir/updates` and launches Android's
 * package installer (or the unknown-app-sources permission screen on first install).
 */
class AndroidAppUpdater(
    private val context: Context
) : AppUpdater {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _state = MutableStateFlow<UpdateInstallState>(UpdateInstallState.Idle)
    override val state: StateFlow<UpdateInstallState> = _state.asStateFlow()
    override val supportsInAppInstall: Boolean = true

    private var downloadJob: Job? = null

    override fun preferredAssetSizeBytes(release: AppRelease): Long? =
        UpdateChecker.selectBestAndroidAsset(release, Build.SUPPORTED_ABIS.toList())
            ?.sizeBytes
            ?.takeIf { it > 0L }

    override fun startUpdate(release: AppRelease) {
        downloadJob?.cancel()
        val asset = UpdateChecker.selectBestAndroidAsset(release, Build.SUPPORTED_ABIS.toList())
        if (asset == null) {
            openLink(context, release.pageUrl)
            return
        }

        downloadJob = scope.launch {
            runCatching {
                _state.value = UpdateInstallState.Downloading(
                    progress = null,
                    downloadedBytes = 0L,
                    totalBytes = asset.sizeBytes
                )
                val apkFile = downloadApk(asset)
                if (!isActive) return@launch
                launchInstaller(apkFile)
            }.onFailure { throwable ->
                if (!isActive) return@onFailure
                SafeLog.w(TAG, "APK update download failed", throwable)
                _state.value = UpdateInstallState.Error(
                    throwable.message?.takeIf { it.isNotBlank() } ?: "Download failed"
                )
            }
        }
    }

    override fun retryInstall() {
        val current = _state.value as? UpdateInstallState.PermissionRequired ?: return
        val apkFile = File(current.apkPath)
        if (!apkFile.exists()) {
            _state.value = UpdateInstallState.Error("Installer file missing, please retry")
            return
        }
        launchInstaller(apkFile)
    }

    override fun reset() {
        downloadJob?.cancel()
        downloadJob = null
        _state.value = UpdateInstallState.Idle
    }

    private suspend fun downloadApk(asset: ReleaseAsset): File {
        val updatesDir = File(context.cacheDir, UPDATES_DIR).apply { mkdirs() }
        val safeName = asset.name.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val partFile = File(updatesDir, "$safeName.part")
        val finalFile = File(updatesDir, safeName)
        if (partFile.exists()) partFile.delete()

        val connection = openFollowingRedirects(asset.downloadUrl)
        try {
            val code = connection.responseCode
            if (code !in 200..299) error("HTTP $code")
            val total = connection.contentLengthLong.takeIf { it > 0L } ?: asset.sizeBytes
            var downloaded = 0L
            var lastEmitMs = 0L

            connection.inputStream.use { input ->
                partFile.outputStream().use { output ->
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    while (true) {
                        try {
                            currentCoroutineContext().ensureActive()
                        } catch (e: kotlinx.coroutines.CancellationException) {
                            partFile.delete()
                            throw e
                        }
                        val read = input.read(buffer)
                        if (read <= 0) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        val now = System.currentTimeMillis()
                        if (now - lastEmitMs >= PROGRESS_THROTTLE_MS || (total > 0L && downloaded >= total)) {
                            lastEmitMs = now
                            val progress = if (total > 0L) {
                                (downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                            } else {
                                null
                            }
                            _state.value = UpdateInstallState.Downloading(
                                progress = progress,
                                downloadedBytes = downloaded,
                                totalBytes = total
                            )
                        }
                    }
                }
            }
        } finally {
            connection.disconnect()
        }

        if (finalFile.exists()) finalFile.delete()
        if (!partFile.renameTo(finalFile)) {
            partFile.copyTo(finalFile, overwrite = true)
            partFile.delete()
        }
        val isOfficialRelease = verifyOfficialReleaseApk(finalFile)
        if (!verifyApkIdentity(finalFile)) {
            if (isOfficialRelease) {
                val exported = saveApkToDownloads(finalFile)
                finalFile.delete()
                val where = if (exported != null) "Downloads/$exported" else "GitHub Releases"
                error("This build uses an older signing key. Uninstall this app once, then install the saved $where APK (your Telegram Cloud files stay safe).")
            } else {
                finalFile.delete()
                error("Update verification failed: package signature mismatch")
            }
        }
        updatesDir.listFiles()?.forEach { sibling ->
            if (sibling != finalFile && (sibling.name.endsWith(".apk") || sibling.name.endsWith(".part"))) {
                sibling.delete()
            }
        }
        return finalFile
    }

    private fun openFollowingRedirects(startUrl: String): HttpURLConnection {
        var currentUrl = startUrl
        repeat(MAX_REDIRECTS + 1) {
            val parsed = URL(currentUrl)
            require(isAllowedDownloadUrl(parsed)) {
                "Blocked untrusted update URL"
            }
            val connection = (parsed.openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                requestMethod = "GET"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                setRequestProperty("User-Agent", USER_AGENT)
                setRequestProperty("Accept", "application/octet-stream")
            }
            val code = connection.responseCode
            if (code in REDIRECT_CODES) {
                val location = connection.getHeaderField("Location")
                connection.disconnect()
                if (location.isNullOrBlank()) error("Redirect without Location")
                currentUrl = URL(parsed, location).toString()
            } else {
                return connection
            }
        }
        error("Too many redirects")
    }

    private fun isAllowedDownloadUrl(url: URL): Boolean {
        if (!url.protocol.equals("https", ignoreCase = true)) return false
        val host = url.host?.lowercase() ?: return false
        return host == "github.com" ||
            host == "api.github.com" ||
            host == "githubusercontent.com" ||
            host.endsWith(".githubusercontent.com")
    }

    @Suppress("DEPRECATION")
    private fun verifyApkIdentity(apkFile: File): Boolean = runCatching {
        val pm = context.packageManager
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            PackageManager.GET_SIGNING_CERTIFICATES
        } else {
            PackageManager.GET_SIGNATURES
        }
        val archiveInfo = pm.getPackageArchiveInfo(apkFile.absolutePath, flags) ?: return false
        if (archiveInfo.packageName != context.packageName) return false

        val installedInfo = pm.getPackageInfo(context.packageName, flags)
        val archiveDigests = certDigests(archiveInfo)
        val installedDigests = certDigests(installedInfo)
        archiveDigests.isNotEmpty() && archiveDigests == installedDigests
    }.getOrDefault(false)

    @Suppress("DEPRECATION")
    private fun verifyOfficialReleaseApk(apkFile: File): Boolean = runCatching {
        val pm = context.packageManager
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            PackageManager.GET_SIGNING_CERTIFICATES
        } else {
            PackageManager.GET_SIGNATURES
        }
        val archiveInfo = pm.getPackageArchiveInfo(apkFile.absolutePath, flags) ?: return false
        if (archiveInfo.packageName != context.packageName) return false
        OFFICIAL_RELEASE_CERT_SHA256 in certDigests(archiveInfo)
    }.getOrDefault(false)

    private fun saveApkToDownloads(apkFile: File): String? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = android.content.ContentValues().apply {
                put(android.provider.MediaStore.Downloads.DISPLAY_NAME, apkFile.name)
                put(android.provider.MediaStore.Downloads.MIME_TYPE, "application/vnd.android.package-archive")
                put(
                    android.provider.MediaStore.Downloads.RELATIVE_PATH,
                    "${android.os.Environment.DIRECTORY_DOWNLOADS}/TeleBaksho"
                )
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: return@runCatching null
            resolver.openOutputStream(uri)?.use { out ->
                apkFile.inputStream().use { input -> input.copyTo(out) }
            } ?: return@runCatching null
            "TeleBaksho/${apkFile.name}"
        } else {
            val downloads = android.os.Environment.getExternalStoragePublicDirectory(
                android.os.Environment.DIRECTORY_DOWNLOADS
            )
            val dir = File(downloads, "TeleBaksho").apply { mkdirs() }
            val dst = File(dir, apkFile.name)
            apkFile.copyTo(dst, overwrite = true)
            "TeleBaksho/${apkFile.name}"
        }
    }.getOrNull()

    @Suppress("DEPRECATION")
    private fun certDigests(info: android.content.pm.PackageInfo): Set<String> {
        val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val signing = info.signingInfo ?: return emptySet()
            if (signing.hasMultipleSigners()) signing.apkContentsSigners
            else signing.signingCertificateHistory
        } else {
            info.signatures
        } ?: return emptySet()
        val digest = MessageDigest.getInstance("SHA-256")
        return signatures.map { sig ->
            digest.digest(sig.toByteArray()).joinToString("") { "%02x".format(it) }
        }.toSet()
    }

    private fun launchInstaller(apkFile: File) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            _state.value = UpdateInstallState.PermissionRequired(apkFile.absolutePath)
            val settingsIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(settingsIntent) }
                .onFailure { SafeLog.w(TAG, "Failed to open install permission settings", it) }
            return
        }

        val uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
        } else {
            val externalUpdatesDir = context.externalCacheDir?.let { File(it, UPDATES_DIR).apply { mkdirs() } }
            val readableFile = if (externalUpdatesDir != null) {
                File(externalUpdatesDir, apkFile.name).also { dst ->
                    runCatching { apkFile.copyTo(dst, overwrite = true) }
                }.takeIf { it.exists() && it.length() > 0L } ?: apkFile
            } else {
                apkFile
            }
            Uri.fromFile(readableFile)
        }
        @Suppress("DEPRECATION")
        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            context.startActivity(installIntent)
            _state.value = UpdateInstallState.Installing
        }.onFailure { throwable ->
            SafeLog.w(TAG, "Failed to launch APK installer", throwable)
            _state.value = UpdateInstallState.Error("Could not start installer")
        }
    }

    private companion object {
        const val TAG = "AndroidAppUpdater"
        const val OFFICIAL_RELEASE_CERT_SHA256 =
            "d05b843cd110f9237911d3bd9221305a8a24d306605adcb4fa88c10ac47388af"
        const val UPDATES_DIR = "updates"
        const val USER_AGENT = "TeleBaksho"
        const val TIMEOUT_MS = 30_000
        const val PROGRESS_THROTTLE_MS = 120L
        const val MAX_REDIRECTS = 5
        val REDIRECT_CODES = setOf(301, 302, 303, 307, 308)
    }
}
