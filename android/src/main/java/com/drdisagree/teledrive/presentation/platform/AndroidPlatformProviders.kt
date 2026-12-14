package com.drdisagree.teledrive.presentation.platform

import android.app.Activity
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.net.Uri
import android.os.Environment
import android.os.StatFs
import android.provider.MediaStore
import androidx.core.content.FileProvider
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.drdisagree.teledrive.BuildConfig
import com.drdisagree.teledrive.R
import com.drdisagree.teledrive.core.files.DocumentTreePaths
import com.drdisagree.teledrive.core.files.FileNameUtils
import com.drdisagree.teledrive.core.files.StandardBackupFolder
import com.drdisagree.teledrive.core.media.AndroidPeopleFaceScanner
import com.drdisagree.teledrive.core.permissions.AppPermission
import com.drdisagree.teledrive.core.permissions.manifestPermission
import com.drdisagree.teledrive.core.permissions.openAllFilesAccess
import com.drdisagree.teledrive.core.permissions.openAppSettings
import com.drdisagree.teledrive.core.permissions.openBatteryOptimization
import com.drdisagree.teledrive.core.update.AndroidAppUpdater
import com.drdisagree.teledrive.domain.model.AppTheme
import com.drdisagree.teledrive.domain.model.UserPreferences
import com.drdisagree.teledrive.domain.repository.SettingsRepository
import com.drdisagree.teledrive.presentation.applock.requireDeviceOwner
import com.drdisagree.teledrive.presentation.common.openLink
import com.drdisagree.teledrive.presentation.common.shareLocalFiles
import com.drdisagree.teledrive.presentation.components.FileSystemFolderPickerDialog
import com.drdisagree.teledrive.presentation.components.FolderListResult
import com.drdisagree.teledrive.presentation.components.LocalFolderItem
import com.drdisagree.teledrive.presentation.theme.TeleDriveTheme
import java.io.File
import kotlin.concurrent.thread
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koin.compose.koinInject

@Composable
fun ProvidePlatformActions(content: @Composable () -> Unit) {
    val capabilities = koinInject<PlatformCapabilities>()
    val settingsRepository = koinInject<SettingsRepository>()
    val context = LocalContext.current
    val activity = LocalActivity.current

    val prefs by settingsRepository.preferences.collectAsStateWithLifecycle(UserPreferences())
    val darkTheme = when (prefs.theme) {
        AppTheme.LIGHT -> false
        AppTheme.DARK -> true
        AppTheme.SYSTEM -> isSystemInDarkTheme()
    }

    val urlOpener = remember(context) { UrlOpener { url -> openLink(context, url) } }
    val appUpdater = remember(context) { AndroidAppUpdater(context.applicationContext) }
    val telegramLinkOpener = remember(context) { AndroidTelegramLinkOpener(context) }

    var activeFolderPickerCallback by remember { mutableStateOf<((PickResult) -> Unit)?>(null) }

    val folderCallback = remember { CallbackHolder<PickResult>() }
    val folderLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        val path = uri?.let { DocumentTreePaths.treeToFilePath(context, it) }
        folderCallback.fire(
            when {
                uri == null -> PickResult.Canceled
                path == null -> PickResult.Unreadable
                else -> PickResult.Picked(path)
            }
        )
    }
    val folderPicker = remember {
        FolderPicker { onPicked ->
            activeFolderPickerCallback = onPicked
        }
    }

    val fileCallback = remember { CallbackHolder<PickResult>() }
    val fileLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        val path = uri?.let { DocumentTreePaths.documentToFilePath(context, it) }
        fileCallback.fire(
            when {
                uri == null -> PickResult.Canceled
                path == null -> PickResult.Unreadable
                else -> PickResult.Picked(path)
            }
        )
    }
    val filePicker = remember {
        FilePicker { onPicked ->
            fileCallback.arm(onPicked)
            fileLauncher.launch(arrayOf("*/*"))
        }
    }

    val imageCallback = remember { CallbackHolder<PickResult>() }
    val imageLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) {
            imageCallback.fire(PickResult.Canceled)
        } else {
            thread {
                val copy = File(context.cacheDir, "$PICKED_IMAGES_DIR/${System.currentTimeMillis()}")
                val copied = runCatching {
                    copy.parentFile?.mkdirs()
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        copy.outputStream().use { output -> input.copyTo(output) }
                    } != null
                }.getOrDefault(false)
                imageCallback.fire(
                    if (copied) PickResult.Picked(copy.absolutePath) else PickResult.Unreadable
                )
            }
        }
    }
    val imagePicker = remember {
        ImagePicker { onPicked ->
            imageCallback.arm(onPicked)
            imageLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }
    }

    val multiCallback = remember { CallbackHolder<List<String>>() }
    val multiLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris -> multiCallback.fire(uris.map { it.toString() }) }
    val multiFilePicker = remember {
        MultiFilePicker { onPicked ->
            multiCallback.arm(onPicked)
            multiLauncher.launch(arrayOf("*/*"))
        }
    }

    val fileSharer = remember(context) {
        FileSharer { paths, mimeType, chooserTitle ->
            shareLocalFiles(context, paths, mimeType, chooserTitle)
        }
    }

    val consentCallback = remember { CallbackHolder<Boolean>() }
    val consentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        consentCallback.fire(result.resultCode == Activity.RESULT_OK)
    }
    val deleteConsentLauncher = remember {
        DeleteConsentLauncher { request, onResult ->
            consentCallback.arm(onResult)
            consentLauncher.launch(IntentSenderRequest.Builder(request).build())
        }
    }

    val permissionCallback = remember { CallbackHolder<Unit>() }
    var pendingSpecialPermissions by remember { mutableStateOf<List<AppPermission>>(emptyList()) }
    var permissionLaunchedAtMs by remember { mutableLongStateOf(0L) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val elapsed = System.currentTimeMillis() - permissionLaunchedAtMs
        val anyDenied = grants.values.any { !it }
        val special = pendingSpecialPermissions
        pendingSpecialPermissions = emptyList()
        when {
            anyDenied && elapsed < 450L -> openAppSettings(context)
            !anyDenied && AppPermission.ALL_FILES in special -> openAllFilesAccess(context)
            !anyDenied && AppPermission.UNRESTRICTED_BATTERY in special -> openBatteryOptimization(context)
        }
        permissionCallback.fire(Unit)
    }
    val permissionRequester = remember {
        PermissionRequester { permissions, onDone ->
            val manifest = permissions.mapNotNull { it.manifestPermission }.distinct()
            val special = permissions.filter { it.manifestPermission == null }
            if (manifest.isEmpty()) {
                when {
                    AppPermission.ALL_FILES in special -> openAllFilesAccess(context)
                    AppPermission.UNRESTRICTED_BATTERY in special -> openBatteryOptimization(context)
                    else -> openAppSettings(context)
                }
                onDone()
            } else {
                pendingSpecialPermissions = special
                permissionLaunchedAtMs = System.currentTimeMillis()
                permissionCallback.arm { onDone() }
                permissionLauncher.launch(manifest.toTypedArray())
            }
        }
    }

    val systemScreens = remember(context) {
        object : SystemScreens {
            override fun openAppSettings() = openAppSettings(context)
            override fun openAllFilesAccess() = openAllFilesAccess(context)
            override fun openBatteryOptimization() = openBatteryOptimization(context)
        }
    }

    val deviceOwnerGate = remember(activity) {
        DeviceOwnerGate { title, subtitle, onDenied, onConfirmed ->
            requireDeviceOwner(
                activity = activity as? FragmentActivity,
                title = title,
                subtitle = subtitle,
                onDenied = onDenied,
                onConfirmed = onConfirmed
            )
        }
    }

    val standardFolders = remember {
        StandardBackupFolder.entries.map { StandardFolderOption(it.labelRes, it.path) }
    }
    val appIcon: @Composable (Modifier) -> Unit = { modifier ->
        AsyncImage(
            model = R.mipmap.ic_launcher,
            contentDescription = null,
            modifier = modifier
        )
    }

    val externalStorageRoot = remember {
        Environment.getExternalStorageDirectory().absolutePath
    }
    val deviceStorageReader = remember(context) {
        DeviceStorageReader {
            runCatching {
                val stat = StatFs(Environment.getDataDirectory().path)
                val total = stat.totalBytes
                val free = stat.availableBytes
                val used = (total - free).coerceAtLeast(0L)
                fun countMedia(uri: android.net.Uri): Int = runCatching {
                    context.contentResolver.query(
                        uri,
                        arrayOf(MediaStore.MediaColumns._ID),
                        null,
                        null,
                        null
                    )?.use { it.count } ?: 0
                }.getOrDefault(0)
                DeviceStorageSummary(
                    totalBytes = total,
                    usedBytes = used,
                    freeBytes = free,
                    imageCount = countMedia(MediaStore.Images.Media.EXTERNAL_CONTENT_URI),
                    videoCount = countMedia(MediaStore.Video.Media.EXTERNAL_CONTENT_URI),
                    audioCount = countMedia(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI)
                )
            }.getOrNull()
        }
    }
    val installedAppsReader = remember(context) {
        InstalledAppsReader {
            runCatching {
                val pm = context.packageManager
                pm.getInstalledApplications(0)
                    .filter { info ->
                        val isSystem = (info.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                        val isUpdatedSystem = (info.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
                        (!isSystem || isUpdatedSystem) && !info.publicSourceDir.isNullOrBlank()
                    }
                    .mapNotNull { info ->
                        val apk = File(info.publicSourceDir)
                        if (!apk.isFile || !apk.canRead()) return@mapNotNull null
                        val label = runCatching { pm.getApplicationLabel(info).toString() }
                            .getOrDefault(info.packageName)
                        val version = runCatching { pm.getPackageInfo(info.packageName, 0).versionName }
                            .getOrNull()
                            .orEmpty()
                            .ifBlank { "1.0" }
                        InstalledAppInfo(
                            packageName = info.packageName,
                            name = label,
                            versionName = version,
                            apkPath = apk.absolutePath,
                            sizeBytes = apk.length()
                        )
                    }
                    .sortedBy { it.name.lowercase() }
            }.getOrDefault(emptyList())
        }
    }
    val deviceFileBrowser = remember(context, externalStorageRoot) {
        object : DeviceFileBrowser {
            override val rootPath: String = externalStorageRoot

            override suspend fun list(dirPath: String, showHidden: Boolean): List<LocalFsEntry>? =
                withContext(Dispatchers.IO) {
                    val dir = File(dirPath.ifBlank { externalStorageRoot })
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
                    val safe = FileNameUtils.sanitize(name)
                    runCatching { File(parentPath, safe).mkdir() }.getOrDefault(false)
                }

            override suspend fun rename(path: String, newName: String): Boolean =
                withContext(Dispatchers.IO) {
                    val src = File(path)
                    val safe = FileNameUtils.sanitize(newName)
                    val parent = src.parentFile ?: return@withContext false
                    runCatching { src.renameTo(File(parent, safe)) }.getOrDefault(false)
                }

            override suspend fun delete(paths: List<String>): Int = withContext(Dispatchers.IO) {
                var removed = 0
                val rootCanon = runCatching { File(externalStorageRoot).canonicalPath }.getOrDefault(externalStorageRoot)
                for (path in paths) {
                    val file = File(path)
                    val canon = runCatching { file.canonicalPath }.getOrNull() ?: continue
                    if (canon == rootCanon || !canon.startsWith(rootCanon + File.separator)) continue
                    val ok = if (file.isDirectory) file.deleteRecursively() else file.delete()
                    if (ok) removed++
                }
                removed
            }

            override fun openExternally(path: String, mimeType: String): Boolean = runCatching {
                val uri = if (path.startsWith("content://")) {
                    Uri.parse(path)
                } else {
                    val source = File(path)
                    if (!source.isFile) return false
                    val authority = "${context.packageName}.fileprovider"
                    runCatching {
                        FileProvider.getUriForFile(context, authority, source)
                    }.getOrElse {
                        val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
                        val staged = File(exportsDir, FileNameUtils.sanitize(source.name))
                        source.copyTo(staged, overwrite = true)
                        FileProvider.getUriForFile(context, authority, staged)
                    }
                }
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, mimeType)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(Intent.createChooser(intent, null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                true
            }.getOrDefault(false)
        }
    }
    val peopleFaceScanner = remember(context) {
        AndroidPeopleFaceScanner(context.applicationContext)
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
        LocalAppVersion provides BuildConfig.VERSION_NAME,
        LocalPlatformScreens provides AndroidPlatformScreens,
        LocalPlatformCapabilities provides capabilities,
        LocalDeviceStorageReader provides deviceStorageReader,
        LocalInstalledAppsReader provides installedAppsReader,
        LocalDeviceFileBrowser provides deviceFileBrowser,
        LocalPeopleFaceScanner provides peopleFaceScanner
    ) {
        content()

        activeFolderPickerCallback?.let { callback ->
            TeleDriveTheme(
                darkTheme = darkTheme,
                dynamicColor = prefs.dynamicColor,
                appStyle = prefs.appStyle
            ) {
                FileSystemFolderPickerDialog(
                    rootPath = externalStorageRoot,
                    listSubfolders = { path ->
                        withContext(Dispatchers.IO) {
                            val dir = File(path)
                            val javaFiles = runCatching { dir.listFiles() }.getOrNull()
                            if (javaFiles == null) {
                                FolderListResult.Unreadable
                            } else {
                                val items = javaFiles.filter { it.isDirectory }
                                    .sortedBy { it.name.lowercase() }
                                    .map { LocalFolderItem(it.name, it.absolutePath) }
                                FolderListResult.Success(items)
                            }
                        }
                    },
                    createSubfolder = { parentPath, name ->
                        withContext(Dispatchers.IO) {
                            runCatching { File(parentPath, name).mkdir() }.getOrDefault(false)
                        }
                    },
                    onUseSaf = {
                        val cb = callback
                        activeFolderPickerCallback = null
                        folderCallback.arm(cb)
                        folderLauncher.launch(null)
                    },
                    onConfirm = { path ->
                        activeFolderPickerCallback = null
                        callback(PickResult.Picked(path))
                    },
                    onDismiss = {
                        activeFolderPickerCallback = null
                        callback(PickResult.Canceled)
                    }
                )
            }
        }
    }
}

private const val PICKED_IMAGES_DIR = "picked-images"
