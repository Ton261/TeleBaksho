package com.drdisagree.teledrive.desktop.update

import com.drdisagree.teledrive.core.common.SafeLog
import com.drdisagree.teledrive.core.files.AppStoragePaths
import com.drdisagree.teledrive.core.update.AppRelease
import com.drdisagree.teledrive.core.update.ReleaseAsset
import com.drdisagree.teledrive.core.update.UpdateChecker
import com.drdisagree.teledrive.presentation.platform.AppUpdater
import com.drdisagree.teledrive.presentation.platform.UpdateInstallState
import java.awt.Desktop
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.CancellationException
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
 * Downloads the desktop installer (MSI on Windows, DMG/AppImage/DEB elsewhere) into
 * `cacheDir/updates` over HTTPS-only GitHub redirects and launches the OS installer.
 */
class DesktopAppUpdater(
    private val storagePaths: AppStoragePaths,
    private val openExternalUrl: (String) -> Unit
) : AppUpdater {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _state = MutableStateFlow<UpdateInstallState>(UpdateInstallState.Idle)
    override val state: StateFlow<UpdateInstallState> = _state.asStateFlow()
    override val supportsInAppInstall: Boolean = true

    private var downloadJob: Job? = null

    override fun preferredAssetSizeBytes(release: AppRelease): Long? =
        UpdateChecker.selectBestDesktopAsset(release, System.getProperty("os.name").orEmpty())
            ?.sizeBytes
            ?.takeIf { it > 0L }

    override fun startUpdate(release: AppRelease) {
        downloadJob?.cancel()
        val asset = UpdateChecker.selectBestDesktopAsset(
            release = release,
            osName = System.getProperty("os.name").orEmpty()
        )
        if (asset == null) {
            openExternalUrl(release.pageUrl)
            return
        }

        downloadJob = scope.launch {
            runCatching {
                _state.value = UpdateInstallState.Downloading(
                    progress = null,
                    downloadedBytes = 0L,
                    totalBytes = asset.sizeBytes
                )
                val installer = downloadAsset(asset)
                if (!isActive) return@launch
                verifyInstaller(installer)
                launchInstaller(installer)
            }.onFailure { throwable ->
                if (!isActive) return@onFailure
                SafeLog.w(TAG, "Desktop update download failed", throwable)
                _state.value = UpdateInstallState.Error(
                    throwable.message?.takeIf { it.isNotBlank() } ?: "Download failed"
                )
            }
        }
    }

    override fun retryInstall() = Unit

    override fun reset() {
        downloadJob?.cancel()
        downloadJob = null
        _state.value = UpdateInstallState.Idle
    }

    private suspend fun downloadAsset(asset: ReleaseAsset): File {
        val updatesDir = File(storagePaths.cacheDir, UPDATES_DIR).apply { mkdirs() }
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
                        } catch (e: CancellationException) {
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
        updatesDir.listFiles()?.forEach { sibling ->
            if (sibling != finalFile && (sibling.name.endsWith(".msi") || sibling.name.endsWith(".part"))) {
                sibling.delete()
            }
        }
        return finalFile
    }

    private fun verifyInstaller(file: File) {
        if (!file.exists() || file.length() < 1024L) {
            file.delete()
            error("Downloaded installer is empty or corrupt")
        }
        if (file.name.endsWith(".msi", ignoreCase = true)) {
            val header = ByteArray(MSI_MAGIC.size)
            val read = file.inputStream().use { it.read(header) }
            if (read != MSI_MAGIC.size || !header.contentEquals(MSI_MAGIC)) {
                file.delete()
                error("Downloaded file is not a valid Windows MSI package")
            }
        }
    }

    private fun launchInstaller(installer: File) {
        val os = System.getProperty("os.name").orEmpty().lowercase()
        val launched = runCatching {
            if ("win" in os && installer.name.endsWith(".msi", ignoreCase = true)) {
                ProcessBuilder("msiexec.exe", "/i", installer.absolutePath)
                    .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                    .redirectError(ProcessBuilder.Redirect.DISCARD)
                    .start()
            } else {
                Desktop.getDesktop().open(installer)
            }
        }.isSuccess
        if (launched) {
            _state.value = UpdateInstallState.Installing
        } else {
            _state.value = UpdateInstallState.Error("Could not launch installer")
        }
    }

    private fun openFollowingRedirects(startUrl: String): HttpURLConnection {
        var currentUrl = startUrl
        repeat(MAX_REDIRECTS + 1) {
            val parsed = URL(currentUrl)
            require(isAllowedDownloadUrl(parsed)) { "Blocked untrusted update URL" }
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

    private companion object {
        const val TAG = "DesktopAppUpdater"
        const val UPDATES_DIR = "updates"
        const val USER_AGENT = "TeleBaksho"
        const val TIMEOUT_MS = 30_000
        const val PROGRESS_THROTTLE_MS = 120L
        const val MAX_REDIRECTS = 5
        val REDIRECT_CODES = setOf(301, 302, 303, 307, 308)
        // Compound File Binary (OLE2) magic signature for Windows Installer (.msi) packages
        val MSI_MAGIC = byteArrayOf(
            0xD0.toByte(), 0xCF.toByte(), 0x11.toByte(), 0xE0.toByte(),
            0xA1.toByte(), 0xB1.toByte(), 0x1A.toByte(), 0xE1.toByte()
        )
    }
}
