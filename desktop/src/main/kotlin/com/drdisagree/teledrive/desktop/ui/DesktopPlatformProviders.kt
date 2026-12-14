package com.drdisagree.teledrive.desktop.ui

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.drdisagree.teledrive.core.files.FileNameUtils
import com.drdisagree.teledrive.core.update.AppRelease
import com.drdisagree.teledrive.core.update.UpdateChecker
import com.drdisagree.teledrive.desktop.BuildInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import com.drdisagree.teledrive.desktop.files.DesktopFileRevealer
import com.drdisagree.teledrive.desktop.files.DesktopStandardFolderPaths
import com.drdisagree.teledrive.presentation.platform.AppUpdater
import com.drdisagree.teledrive.presentation.platform.DeleteConsentLauncher
import com.drdisagree.teledrive.presentation.platform.DeviceFileBrowser
import com.drdisagree.teledrive.presentation.platform.DeviceOwnerGate
import com.drdisagree.teledrive.presentation.platform.DeviceStorageReader
import com.drdisagree.teledrive.presentation.platform.DeviceStorageSummary
import com.drdisagree.teledrive.presentation.platform.FilePicker
import com.drdisagree.teledrive.presentation.platform.FileSharer
import com.drdisagree.teledrive.presentation.platform.FolderPicker
import com.drdisagree.teledrive.presentation.platform.ImagePicker
import com.drdisagree.teledrive.presentation.platform.InstalledAppsReader
import com.drdisagree.teledrive.presentation.platform.LocalAppIcon
import com.drdisagree.teledrive.presentation.platform.LocalAppUpdater
import com.drdisagree.teledrive.presentation.platform.LocalAppVersion
import com.drdisagree.teledrive.presentation.platform.LocalDeleteConsentLauncher
import com.drdisagree.teledrive.presentation.platform.LocalDeviceFileBrowser
import com.drdisagree.teledrive.presentation.platform.LocalDeviceOwnerGate
import com.drdisagree.teledrive.presentation.platform.LocalDeviceStorageReader
import com.drdisagree.teledrive.presentation.platform.LocalDownloadLocationConfigurable
import com.drdisagree.teledrive.presentation.platform.LocalFilePicker
import com.drdisagree.teledrive.presentation.platform.LocalFileRevealer
import com.drdisagree.teledrive.presentation.platform.LocalFileSharer
import com.drdisagree.teledrive.presentation.platform.LocalFolderPicker
import com.drdisagree.teledrive.presentation.platform.LocalFsEntry
import com.drdisagree.teledrive.presentation.platform.LocalImagePicker
import com.drdisagree.teledrive.presentation.platform.LocalInstalledAppsReader
import com.drdisagree.teledrive.presentation.platform.LocalMultiFilePicker
import com.drdisagree.teledrive.presentation.platform.LocalPeopleFaceScanner
import com.drdisagree.teledrive.presentation.platform.LocalPermissionRequester
import com.drdisagree.teledrive.presentation.platform.LocalPlatformCapabilities
import com.drdisagree.teledrive.presentation.platform.LocalPlatformScreens
import com.drdisagree.teledrive.presentation.platform.LocalStandardFolders
import com.drdisagree.teledrive.presentation.platform.LocalSystemScreens
import com.drdisagree.teledrive.presentation.platform.LocalTelegramLinkOpener
import com.drdisagree.teledrive.presentation.platform.LocalUrlOpener
import com.drdisagree.teledrive.presentation.platform.MultiFilePicker
import com.drdisagree.teledrive.presentation.platform.PeopleFaceScanner
import com.drdisagree.teledrive.presentation.platform.PermissionRequester
import com.drdisagree.teledrive.presentation.platform.PersonCluster
import com.drdisagree.teledrive.presentation.platform.PickResult
import com.drdisagree.teledrive.presentation.platform.PlatformCapabilities
import com.drdisagree.teledrive.presentation.platform.StandardFolderOption
import com.drdisagree.teledrive.presentation.platform.SystemScreens
import com.drdisagree.teledrive.presentation.platform.UpdateInstallState
import com.drdisagree.teledrive.presentation.platform.UrlOpener
import com.drdisagree.teledrive.resources.Res
import com.drdisagree.teledrive.resources.backup_folder_documents
import com.drdisagree.teledrive.resources.backup_folder_downloads
import com.drdisagree.teledrive.resources.backup_folder_pictures
import com.drdisagree.teledrive.resources.common_category_videos
import com.drdisagree.teledrive.resources.ic_launcher
import java.awt.Desktop
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import java.net.URI
import javax.swing.JFileChooser
import kotlin.concurrent.thread
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject

@Composable
fun ProvideDesktopPlatformActions(content: @Composable () -> Unit) {
    val capabilities = koinInject<PlatformCapabilities>()
    val folderPaths = koinInject<DesktopStandardFolderPaths>()
    val standardFolders = remember(folderPaths) {
        listOfNotNull(
            folderPaths.pictures?.let { StandardFolderOption(Res.string.backup_folder_pictures, it) },
            folderPaths.movies?.let { StandardFolderOption(Res.string.common_category_videos, it) },
            folderPaths.documents?.let {
                StandardFolderOption(Res.string.backup_folder_documents, it)
            },
            folderPaths.downloads?.let {
                StandardFolderOption(Res.string.backup_folder_downloads, it)
            }
        )
    }
    val urlOpener = remember {
        UrlOpener { url ->
            runCatching {
                val uri = URI(url.trim())
                val scheme = uri.scheme?.lowercase()
                if (scheme == "https" || scheme == "http") {
                    Desktop.getDesktop().browse(uri)
                }
            }
        }
    }
    val appUpdater = remember(urlOpener) {
        object : AppUpdater {
            private val _state = MutableStateFlow<UpdateInstallState>(UpdateInstallState.Idle)
            override val state: StateFlow<UpdateInstallState> = _state
            override val supportsInAppInstall: Boolean = false
            override fun startUpdate(release: AppRelease) {
                val url = UpdateChecker.selectBestDesktopAsset(
                    release,
                    System.getProperty("os.name").orEmpty()
                )?.downloadUrl ?: release.pageUrl
                urlOpener.open(url)
            }
            override fun retryInstall() = Unit
            override fun reset() = Unit
            override fun preferredAssetSizeBytes(release: AppRelease): Long? =
                UpdateChecker.selectBestDesktopAsset(
                    release,
                    System.getProperty("os.name").orEmpty()
                )?.sizeBytes?.takeIf { it > 0L }
        }
    }
    val folderPicker = remember {
        FolderPicker { onPicked ->
            thread {
                val chooser = JFileChooser().apply {
                    fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
                }
                val result = if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                    PickResult.Picked(chooser.selectedFile.absolutePath)
                } else {
                    PickResult.Canceled
                }
                onPicked(result)
            }
        }
    }
    val filePicker = remember {
        FilePicker { onPicked ->
            thread {
                val dialog = FileDialog(null as Frame?, "", FileDialog.LOAD)
                dialog.isVisible = true
                val file = dialog.file
                val result = if (file == null) {
                    PickResult.Canceled
                } else {
                    PickResult.Picked(File(dialog.directory, file).absolutePath)
                }
                onPicked(result)
            }
        }
    }
    val imagePicker = remember {
        ImagePicker { onPicked ->
            thread {
                val dialog = FileDialog(null as Frame?, "", FileDialog.LOAD)
                dialog.file = IMAGE_EXTENSIONS.joinToString(";") { "*.$it" }
                dialog.setFilenameFilter { _, name ->
                    name.substringAfterLast('.', "").lowercase() in IMAGE_EXTENSIONS
                }
                dialog.isVisible = true
                val file = dialog.file
                val result = if (file == null) {
                    PickResult.Canceled
                } else {
                    PickResult.Picked(File(dialog.directory, file).absolutePath)
                }
                onPicked(result)
            }
        }
    }
    val multiFilePicker = remember {
        MultiFilePicker { onPicked ->
            thread {
                val dialog = FileDialog(null as Frame?, "", FileDialog.LOAD)
                dialog.isMultipleMode = true
                dialog.isVisible = true
                onPicked(dialog.files.orEmpty().map { it.absolutePath })
            }
        }
    }
    val fileSharer = remember {
        FileSharer { paths, _, _ ->
            paths.firstOrNull()?.let { path ->
                runCatching {
                    Desktop.getDesktop().open(File(path).parentFile)
                }
            }
        }
    }
    val deleteConsentLauncher = remember {
        DeleteConsentLauncher { _, onResult -> onResult(true) }
    }
    val fileRevealer = remember { DesktopFileRevealer() }
    val telegramLinkOpener = remember { DesktopTelegramLinkOpener() }
    val permissionRequester = remember {
        PermissionRequester { _, onDone -> onDone() }
    }
    val systemScreens = remember {
        object : SystemScreens {
            override fun openAppSettings() = Unit
            override fun openAllFilesAccess() = Unit
            override fun openBatteryOptimization() = Unit
        }
    }
    val deviceOwnerGate = remember {
        DeviceOwnerGate { _, _, _, onConfirmed -> onConfirmed() }
    }

    val appIcon: @Composable (Modifier) -> Unit = { modifier ->
        Image(
            painter = painterResource(Res.drawable.ic_launcher),
            contentDescription = null,
            modifier = modifier
        )
    }

    val deviceStorageReader = remember {
        DeviceStorageReader {
            runCatching {
                val root = File(System.getProperty("user.home"))
                val total = root.totalSpace
                val free = root.usableSpace
                if (total <= 0L) null
                else DeviceStorageSummary(
                    totalBytes = total,
                    usedBytes = (total - free).coerceAtLeast(0L),
                    freeBytes = free
                )
            }.getOrNull()
        }
    }
    val installedAppsReader = remember { InstalledAppsReader { emptyList() } }
    val homeRoot = remember { System.getProperty("user.home").orEmpty() }
    val deviceFileBrowser = remember(homeRoot) {
        object : DeviceFileBrowser {
            override val rootPath: String = homeRoot

            override suspend fun list(dirPath: String, showHidden: Boolean): List<LocalFsEntry>? =
                withContext(Dispatchers.IO) {
                    val dir = File(dirPath.ifBlank { homeRoot })
                    val children = runCatching { dir.listFiles() }.getOrNull() ?: return@withContext null
                    children.mapNotNull { file ->
                        if (!showHidden && file.name.startsWith(".")) return@mapNotNull null
                        val childCount = if (file.isDirectory) {
                            runCatching { file.list()?.size ?: 0 }.getOrDefault(0)
                        } else 0
                        LocalFsEntry(
                            path = file.absolutePath,
                            name = file.name,
                            isDirectory = file.isDirectory,
                            sizeBytes = if (file.isFile) file.length() else 0L,
                            lastModifiedMs = file.lastModified(),
                            childCount = childCount
                        )
                    }
                }

            override suspend fun createFolder(parentPath: String, name: String): Boolean =
                withContext(Dispatchers.IO) {
                    runCatching { File(parentPath, FileNameUtils.sanitize(name)).mkdir() }.getOrDefault(false)
                }

            override suspend fun rename(path: String, newName: String): Boolean =
                withContext(Dispatchers.IO) {
                    val src = File(path)
                    val parent = src.parentFile ?: return@withContext false
                    runCatching { src.renameTo(File(parent, FileNameUtils.sanitize(newName))) }.getOrDefault(false)
                }

            override suspend fun delete(paths: List<String>): Int = withContext(Dispatchers.IO) {
                var removed = 0
                val rootCanon = runCatching { File(homeRoot).canonicalPath }.getOrDefault(homeRoot)
                val systemRoots = File.listRoots().orEmpty().mapNotNull { runCatching { it.canonicalPath }.getOrNull() }.toSet()
                for (p in paths) {
                    val f = File(p)
                    val canon = runCatching { f.canonicalPath }.getOrNull() ?: continue
                    if (canon == rootCanon || canon in systemRoots || f.parentFile == null) continue
                    val ok = if (f.isDirectory) f.deleteRecursively() else f.delete()
                    if (ok) removed++
                }
                removed
            }

            override fun openExternally(path: String, mimeType: String): Boolean = runCatching {
                Desktop.getDesktop().open(File(path))
                true
            }.getOrDefault(false)
        }
    }
    val peopleFaceScanner = remember {
        object : PeopleFaceScanner {
            override val isSupported: Boolean = false
            override suspend fun loadSaved(): List<PersonCluster> = emptyList()
            override suspend fun scan(onProgress: (Int, Int) -> Unit): List<PersonCluster> = emptyList()
            override suspend fun renamePerson(clusterId: String, newName: String): List<PersonCluster> = emptyList()
            override suspend fun clearIndex() = Unit
        }
    }

    CompositionLocalProvider(
        LocalAppIcon provides appIcon,
        LocalStandardFolders provides standardFolders,
        LocalUrlOpener provides urlOpener,
        LocalAppUpdater provides appUpdater,
        LocalTelegramLinkOpener provides telegramLinkOpener,
        LocalFolderPicker provides folderPicker,
        LocalFilePicker provides filePicker,
        LocalImagePicker provides imagePicker,
        LocalMultiFilePicker provides multiFilePicker,
        LocalFileSharer provides fileSharer,
        LocalDeleteConsentLauncher provides deleteConsentLauncher,
        LocalPermissionRequester provides permissionRequester,
        LocalSystemScreens provides systemScreens,
        LocalDeviceOwnerGate provides deviceOwnerGate,
        LocalAppVersion provides BuildInfo.VERSION,
        LocalDownloadLocationConfigurable provides true,
        LocalPlatformScreens provides DesktopPlatformScreens,
        LocalFileRevealer provides fileRevealer,
        LocalDeviceStorageReader provides deviceStorageReader,
        LocalInstalledAppsReader provides installedAppsReader,
        LocalDeviceFileBrowser provides deviceFileBrowser,
        LocalPeopleFaceScanner provides peopleFaceScanner,
        LocalPlatformCapabilities provides capabilities,
        content = content
    )
}

private val IMAGE_EXTENSIONS = listOf("jpg", "jpeg", "png", "gif", "bmp")
