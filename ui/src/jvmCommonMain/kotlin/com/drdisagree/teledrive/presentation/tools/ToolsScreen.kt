package com.drdisagree.teledrive.presentation.tools

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.drdisagree.teledrive.core.common.AppResult
import com.drdisagree.teledrive.core.files.AppStoragePaths
import com.drdisagree.teledrive.core.files.ArchiveTool
import com.drdisagree.teledrive.core.files.FileImporter
import com.drdisagree.teledrive.core.files.FileNameUtils
import com.drdisagree.teledrive.data.local.dao.FileDao
import com.drdisagree.teledrive.data.mapper.toDomain
import com.drdisagree.teledrive.data.repository.ActiveChannel
import com.drdisagree.teledrive.domain.model.DriveFile
import com.drdisagree.teledrive.domain.model.FileSortField
import com.drdisagree.teledrive.domain.model.SortDirection
import com.drdisagree.teledrive.domain.repository.CacheRepository
import com.drdisagree.teledrive.domain.repository.CacheStats
import com.drdisagree.teledrive.domain.repository.FileRepository
import com.drdisagree.teledrive.domain.repository.TransferRepository
import com.drdisagree.teledrive.domain.repository.TrashRepository
import com.drdisagree.teledrive.presentation.common.Formatters
import com.drdisagree.teledrive.presentation.components.FileThumbnail
import com.drdisagree.teledrive.presentation.components.ResponsiveScreenContainer
import com.drdisagree.teledrive.presentation.navigation.LocalBottomBarInset
import com.drdisagree.teledrive.presentation.platform.DeviceStorageSummary
import com.drdisagree.teledrive.presentation.platform.InstalledAppInfo
import com.drdisagree.teledrive.presentation.platform.LocalDeviceStorageReader
import com.drdisagree.teledrive.presentation.platform.LocalFilePicker
import com.drdisagree.teledrive.presentation.platform.LocalFileSharer
import com.drdisagree.teledrive.presentation.platform.LocalInstalledAppsReader
import com.drdisagree.teledrive.presentation.platform.LocalMultiFilePicker
import com.drdisagree.teledrive.presentation.platform.PickResult
import com.drdisagree.teledrive.presentation.preview.PreviewSequence
import com.drdisagree.teledrive.presentation.theme.TeleBakshoPalette
import com.drdisagree.teledrive.resources.Res
import com.drdisagree.teledrive.resources.common_back
import com.drdisagree.teledrive.resources.common_move_trash
import com.drdisagree.teledrive.resources.common_share
import com.drdisagree.teledrive.resources.home_transfer_history
import com.drdisagree.teledrive.resources.local_files_title
import com.drdisagree.teledrive.resources.music_title
import com.drdisagree.teledrive.resources.people_subtitle
import com.drdisagree.teledrive.resources.people_title
import com.drdisagree.teledrive.resources.settings
import com.drdisagree.teledrive.resources.share_links_subtitle
import com.drdisagree.teledrive.resources.share_links_title
import com.drdisagree.teledrive.resources.tools_apps_backup_action
import com.drdisagree.teledrive.resources.tools_apps_backed_up
import com.drdisagree.teledrive.resources.tools_apps_empty
import com.drdisagree.teledrive.resources.tools_apps_search_hint
import com.drdisagree.teledrive.resources.tools_apps_subtitle
import com.drdisagree.teledrive.resources.tools_apps_title
import com.drdisagree.teledrive.resources.tools_clear_cache
import com.drdisagree.teledrive.resources.tools_clear_cache_done
import com.drdisagree.teledrive.resources.tools_compress_done
import com.drdisagree.teledrive.resources.tools_compress_subtitle
import com.drdisagree.teledrive.resources.tools_compress_title
import com.drdisagree.teledrive.resources.tools_duplicates_clean_all
import com.drdisagree.teledrive.resources.tools_duplicates_cleaned
import com.drdisagree.teledrive.resources.tools_duplicates_empty
import com.drdisagree.teledrive.resources.tools_duplicates_subtitle
import com.drdisagree.teledrive.resources.tools_duplicates_title
import com.drdisagree.teledrive.resources.tools_extract_done
import com.drdisagree.teledrive.resources.tools_extract_subtitle
import com.drdisagree.teledrive.resources.tools_extract_title
import com.drdisagree.teledrive.resources.tools_large_empty
import com.drdisagree.teledrive.resources.tools_large_subtitle
import com.drdisagree.teledrive.resources.tools_large_title
import com.drdisagree.teledrive.resources.tools_section_cleanup
import com.drdisagree.teledrive.resources.tools_section_files
import com.drdisagree.teledrive.resources.tools_section_shortcuts
import com.drdisagree.teledrive.resources.tools_storage_analyzer
import com.drdisagree.teledrive.resources.tools_storage_subtitle
import com.drdisagree.teledrive.resources.tools_subtitle
import com.drdisagree.teledrive.resources.tools_title
import com.drdisagree.teledrive.resources.trash
import com.drdisagree.teledrive.resources.vault_title
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

private enum class ToolsSubPage {
    HUB,
    LARGE_FILES,
    DUPLICATES,
    INSTALLED_APPS
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalCoroutinesApi::class)
@Composable
fun ToolsScreen(
    onOpenFile: (String, PreviewSequence) -> Unit,
    onOpenTrash: () -> Unit,
    onOpenTransfers: () -> Unit,
    onOpenVault: () -> Unit,
    onOpenMusic: () -> Unit,
    onOpenLocalFiles: () -> Unit = {},
    onOpenPeople: () -> Unit = {},
    onOpenShareLinks: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onBack: (() -> Unit)? = null
) {
    val fileDao = koinInject<FileDao>()
    val activeChannel = koinInject<ActiveChannel>()
    val cacheRepository = koinInject<CacheRepository>()
    val trashRepository = koinInject<TrashRepository>()
    val fileRepository = koinInject<FileRepository>()
    val transferRepository = koinInject<TransferRepository>()
    val fileImporter = koinInject<FileImporter>()
    val storagePaths = koinInject<AppStoragePaths>()

    val deviceStorageReader = LocalDeviceStorageReader.current
    val installedAppsReader = LocalInstalledAppsReader.current
    val multiFilePicker = LocalMultiFilePicker.current
    val singleFilePicker = LocalFilePicker.current
    val fileSharer = LocalFileSharer.current

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var subPage by remember { mutableStateOf(ToolsSubPage.HUB) }
    var working by remember { mutableStateOf(false) }
    var deviceStorage by remember { mutableStateOf<DeviceStorageSummary?>(null) }
    var installedApps by remember { mutableStateOf<List<InstalledAppInfo>>(emptyList()) }
    var appsLoading by remember { mutableStateOf(false) }
    var appQuery by remember { mutableStateOf("") }

    val cacheStats by cacheRepository.observeStats()
        .collectAsStateWithLifecycle(CacheStats(0, 0, 0, 0, 0))

    val largeFiles by remember(fileDao, activeChannel) {
        activeChannel.observe().flatMapLatest { chatId ->
            fileDao.observeLargeFiles(LARGE_FILE_MIN_BYTES, chatId).map { list ->
                list.map { it.toDomain() }
            }
        }
    }.collectAsStateWithLifecycle(emptyList())

    val duplicateFiles by remember(fileDao, activeChannel) {
        activeChannel.observe().flatMapLatest { chatId ->
            fileDao.observeDuplicateFiles(chatId).map { list ->
                list.map { it.toDomain() }
            }
        }
    }.collectAsStateWithLifecycle(emptyList())

    val duplicateGroups = remember(duplicateFiles) {
        duplicateFiles.groupBy { it.contentHash.orEmpty() }
            .filter { it.key.isNotEmpty() && it.value.size > 1 }
    }
    val duplicateWastedBytes = remember(duplicateGroups) {
        duplicateGroups.values.sumOf { group ->
            group.drop(1).sumOf { it.sizeBytes }
        }
    }

    LaunchedEffect(Unit) {
        cacheRepository.refreshStats()
        deviceStorage = withContext(Dispatchers.IO) { deviceStorageReader.read() }
    }

    LaunchedEffect(subPage) {
        if (subPage == ToolsSubPage.INSTALLED_APPS && installedApps.isEmpty()) {
            appsLoading = true
            installedApps = withContext(Dispatchers.IO) { installedAppsReader.listApps() }
            appsLoading = false
        }
    }

    val topTitle = when (subPage) {
        ToolsSubPage.HUB -> stringResource(Res.string.tools_title)
        ToolsSubPage.LARGE_FILES -> stringResource(Res.string.tools_large_title)
        ToolsSubPage.DUPLICATES -> stringResource(Res.string.tools_duplicates_title)
        ToolsSubPage.INSTALLED_APPS -> stringResource(Res.string.tools_apps_title)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = {
                    Text(
                        text = topTitle,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold)
                    )
                },
                navigationIcon = {
                    if (subPage != ToolsSubPage.HUB || onBack != null) {
                        IconButton(onClick = {
                            if (subPage != ToolsSubPage.HUB) subPage = ToolsSubPage.HUB else onBack?.invoke()
                        }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(Res.string.common_back)
                            )
                        }
                    }
                },
                actions = {
                    if (subPage == ToolsSubPage.HUB) {
                        IconButton(onClick = onOpenSettings) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = stringResource(Res.string.settings)
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        ResponsiveScreenContainer(maxWidth = 960.dp) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = padding.calculateTopPadding())
        ) {
            if (working) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            when (subPage) {
                ToolsSubPage.HUB -> ToolsHubBody(
                    deviceStorage = deviceStorage,
                    cacheStats = cacheStats,
                    largeFileCount = largeFiles.size,
                    largeFileBytes = largeFiles.sumOf { it.sizeBytes },
                    duplicateGroupCount = duplicateGroups.size,
                    duplicateWastedBytes = duplicateWastedBytes,
                    onClearCache = {
                        scope.launch {
                            working = true
                            cacheRepository.clearTemp()
                            cacheRepository.refreshStats()
                            deviceStorage = withContext(Dispatchers.IO) { deviceStorageReader.read() }
                            working = false
                            snackbarHostState.showSnackbar(getString(Res.string.tools_clear_cache_done))
                        }
                    },
                    onOpenLargeFiles = { subPage = ToolsSubPage.LARGE_FILES },
                    onOpenDuplicates = { subPage = ToolsSubPage.DUPLICATES },
                    onOpenTrash = onOpenTrash,
                    onCompressZip = {
                        multiFilePicker.pick { refs ->
                            if (refs.isEmpty()) return@pick
                            scope.launch {
                                working = true
                                val result = withContext(Dispatchers.IO) {
                                    val stagedFiles = refs.flatMap { fileImporter.expand(it) }
                                        .mapNotNull { fileImporter.import(it.reference) }
                                    val sources = stagedFiles.map { File(it.path) }
                                    val exportsDir = File(storagePaths.cacheDir, "exports").apply { mkdirs() }
                                    val zipName = "TeleBaksho_${System.currentTimeMillis()}.zip"
                                    val outZip = File(exportsDir, zipName)
                                    val count = ArchiveTool.compressFiles(sources, outZip)
                                    stagedFiles.forEach { fileImporter.discard(it) }
                                    if (count > 0 && outZip.isFile) {
                                        val imported = fileRepository.importLocalFile(
                                            localPath = outZip.absolutePath,
                                            folderId = null,
                                            displayName = zipName
                                        )
                                        if (imported is AppResult.Success && !imported.value.hasRemoteCopy) {
                                            transferRepository.enqueueUpload(imported.value.id)
                                        }
                                        count to zipName
                                    } else {
                                        0 to ""
                                    }
                                }
                                working = false
                                if (result.first > 0) {
                                    snackbarHostState.showSnackbar(
                                        getString(Res.string.tools_compress_done, result.first, result.second)
                                    )
                                }
                            }
                        }
                    },
                    onExtractZip = {
                        singleFilePicker.pick { pick ->
                            val pickedPath = (pick as? PickResult.Picked)?.path ?: return@pick
                            scope.launch {
                                working = true
                                val extracted = withContext(Dispatchers.IO) {
                                    val zipFile = File(pickedPath)
                                    val base = FileNameUtils.sanitize(
                                        FileNameUtils.baseNameOf(zipFile.name)
                                    )
                                    val outDir = File(
                                        File(storagePaths.filesDir, "extracted"),
                                        base
                                    )
                                    runCatching {
                                        val count = ArchiveTool.extractZipSafely(zipFile, outDir)
                                        if (count > 0) {
                                            outDir.walkTopDown().filter { it.isFile }.forEach { extractedFile ->
                                                val res = fileRepository.importLocalFile(
                                                    localPath = extractedFile.absolutePath,
                                                    folderId = null,
                                                    displayName = extractedFile.name
                                                )
                                                if (res is AppResult.Success && !res.value.hasRemoteCopy) {
                                                    transferRepository.enqueueUpload(res.value.id)
                                                }
                                            }
                                        }
                                        count
                                    }.getOrDefault(0)
                                }
                                working = false
                                snackbarHostState.showSnackbar(
                                    getString(Res.string.tools_extract_done, extracted)
                                )
                            }
                        }
                    },
                    onOpenInstalledApps = { subPage = ToolsSubPage.INSTALLED_APPS },
                    onOpenLocalFiles = onOpenLocalFiles,
                    onOpenPeople = onOpenPeople,
                    onOpenShareLinks = onOpenShareLinks,
                    onOpenVault = onOpenVault,
                    onOpenMusic = onOpenMusic,
                    onOpenTransfers = onOpenTransfers
                )

                ToolsSubPage.LARGE_FILES -> LargeFilesSubView(
                    files = largeFiles,
                    onOpenFile = { file ->
                        onOpenFile(
                            file.id,
                            PreviewSequence(
                                sortField = FileSortField.SIZE,
                                sortDirection = SortDirection.DESCENDING
                            )
                        )
                    },
                    onTrashFile = { file ->
                        scope.launch { trashRepository.moveFilesToTrash(listOf(file.id)) }
                    }
                )

                ToolsSubPage.DUPLICATES -> DuplicatesSubView(
                    groups = duplicateGroups,
                    wastedBytes = duplicateWastedBytes,
                    onCleanAll = {
                        val extras = duplicateGroups.values.flatMap { group ->
                            group.drop(1).map { it.id }
                        }
                        if (extras.isNotEmpty()) {
                            scope.launch {
                                working = true
                                trashRepository.moveFilesToTrash(extras)
                                working = false
                                snackbarHostState.showSnackbar(
                                    getString(Res.string.tools_duplicates_cleaned, extras.size)
                                )
                            }
                        }
                    },
                    onTrashSingle = { id ->
                        scope.launch { trashRepository.moveFilesToTrash(listOf(id)) }
                    }
                )

                ToolsSubPage.INSTALLED_APPS -> InstalledAppsSubView(
                    apps = installedApps,
                    loading = appsLoading,
                    query = appQuery,
                    onQueryChange = { appQuery = it },
                    onBackupApp = { app ->
                        scope.launch {
                            working = true
                            val ok = withContext(Dispatchers.IO) {
                                val safeApkName = FileNameUtils.sanitize("${app.name}_${app.versionName}.apk")
                                val res = fileRepository.importLocalFile(
                                    localPath = app.apkPath,
                                    folderId = null,
                                    displayName = safeApkName
                                )
                                if (res is AppResult.Success) {
                                    if (!res.value.hasRemoteCopy) {
                                        transferRepository.enqueueUpload(res.value.id)
                                    }
                                    true
                                } else {
                                    false
                                }
                            }
                            working = false
                            if (ok) {
                                snackbarHostState.showSnackbar(
                                    getString(Res.string.tools_apps_backed_up, app.name)
                                )
                            }
                        }
                    },
                    onShareApp = { app ->
                        fileSharer.share(
                            paths = listOf(app.apkPath),
                            mimeType = "application/vnd.android.package-archive",
                            chooserTitle = app.name
                        )
                    }
                )
            }
        }
        }
    }
}

@Composable
private fun ToolsHubBody(
    deviceStorage: DeviceStorageSummary?,
    cacheStats: CacheStats,
    largeFileCount: Int,
    largeFileBytes: Long,
    duplicateGroupCount: Int,
    duplicateWastedBytes: Long,
    onClearCache: () -> Unit,
    onOpenLargeFiles: () -> Unit,
    onOpenDuplicates: () -> Unit,
    onOpenTrash: () -> Unit,
    onCompressZip: () -> Unit,
    onExtractZip: () -> Unit,
    onOpenInstalledApps: () -> Unit,
    onOpenLocalFiles: () -> Unit,
    onOpenPeople: () -> Unit,
    onOpenShareLinks: () -> Unit,
    onOpenVault: () -> Unit,
    onOpenMusic: () -> Unit,
    onOpenTransfers: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 18.dp,
            end = 18.dp,
            top = 10.dp,
            bottom = 24.dp + LocalBottomBarInset.current
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "subtitle") {
            Text(
                text = stringResource(Res.string.tools_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Storage Analyzer Dark Hero Card
        item(key = "storage-hero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(TeleBakshoPalette.HeroBlack, Color(0xFF1A1E28))
                        )
                    )
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Storage,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(Res.string.tools_storage_analyzer),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = stringResource(Res.string.tools_storage_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.72f)
                            )
                        }
                    }

                    deviceStorage?.let { summary ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = Formatters.bytes(summary.usedBytes),
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 24.sp
                                    ),
                                    color = Color.White
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "/ ${Formatters.bytes(summary.totalBytes)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.7f),
                                    modifier = Modifier.padding(bottom = 3.dp)
                                )
                            }
                            Text(
                                text = "${summary.usedPercent}%",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                        LinearProgressIndicator(
                            progress = { summary.usedFraction },
                            color = Color.White,
                            trackColor = Color.White.copy(alpha = 0.2f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(100))
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "App cache: ${Formatters.bytes(cacheStats.totalBytes)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Surface(
                            shape = RoundedCornerShape(100),
                            color = Color.White.copy(alpha = 0.16f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(100))
                                .clickable(role = Role.Button, onClick = onClearCache)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CleaningServices,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = stringResource(Res.string.tools_clear_cache),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        // Clean Up Group
        item(key = "cleanup") {
            ToolsSectionLabel(stringResource(Res.string.tools_section_cleanup))
            Spacer(Modifier.height(8.dp))
            ToolsCardGroup {
                ToolsActionRow(
                    icon = Icons.Filled.InsertDriveFile,
                    title = stringResource(Res.string.tools_large_title),
                    subtitle = if (largeFileCount > 0) {
                        "$largeFileCount files · ${Formatters.bytes(largeFileBytes)}"
                    } else {
                        stringResource(Res.string.tools_large_subtitle)
                    },
                    onClick = onOpenLargeFiles
                )
                ToolsDivider()
                ToolsActionRow(
                    icon = Icons.Filled.ContentCopy,
                    title = stringResource(Res.string.tools_duplicates_title),
                    subtitle = if (duplicateGroupCount > 0) {
                        "$duplicateGroupCount groups · ${Formatters.bytes(duplicateWastedBytes)} reclaimable"
                    } else {
                        stringResource(Res.string.tools_duplicates_subtitle)
                    },
                    onClick = onOpenDuplicates
                )
                ToolsDivider()
                ToolsActionRow(
                    icon = Icons.Filled.Delete,
                    title = stringResource(Res.string.trash),
                    subtitle = stringResource(Res.string.tools_section_cleanup),
                    onClick = onOpenTrash
                )
            }
        }

        // Archive & Device Files Tools
        item(key = "files-tools") {
            ToolsSectionLabel(stringResource(Res.string.tools_section_files))
            Spacer(Modifier.height(8.dp))
            ToolsCardGroup {
                ToolsActionRow(
                    icon = Icons.Filled.FolderZip,
                    title = stringResource(Res.string.tools_compress_title),
                    subtitle = stringResource(Res.string.tools_compress_subtitle),
                    onClick = onCompressZip
                )
                ToolsDivider()
                ToolsActionRow(
                    icon = Icons.Filled.Unarchive,
                    title = stringResource(Res.string.tools_extract_title),
                    subtitle = stringResource(Res.string.tools_extract_subtitle),
                    onClick = onExtractZip
                )
                ToolsDivider()
                ToolsActionRow(
                    icon = Icons.Filled.Android,
                    title = stringResource(Res.string.tools_apps_title),
                    subtitle = stringResource(Res.string.tools_apps_subtitle),
                    onClick = onOpenInstalledApps
                )
            }
        }

        // Quick Shortcuts
        item(key = "shortcuts") {
            ToolsSectionLabel(stringResource(Res.string.tools_section_shortcuts))
            Spacer(Modifier.height(8.dp))
            ToolsCardGroup {
                ToolsActionRow(
                    icon = Icons.Filled.Folder,
                    title = stringResource(Res.string.local_files_title),
                    subtitle = "Browse, zip, vault & upload device files",
                    onClick = onOpenLocalFiles
                )
                ToolsDivider()
                ToolsActionRow(
                    icon = Icons.Filled.Face,
                    title = stringResource(Res.string.people_title),
                    subtitle = stringResource(Res.string.people_subtitle),
                    onClick = onOpenPeople
                )
                ToolsDivider()
                ToolsActionRow(
                    icon = Icons.Filled.Link,
                    title = stringResource(Res.string.share_links_title),
                    subtitle = stringResource(Res.string.share_links_subtitle),
                    onClick = onOpenShareLinks
                )
                ToolsDivider()
                ToolsActionRow(
                    icon = Icons.Filled.MusicNote,
                    title = stringResource(Res.string.music_title),
                    subtitle = "Pixel-inspired audio library",
                    onClick = onOpenMusic
                )
                ToolsDivider()
                ToolsActionRow(
                    icon = Icons.Filled.Lock,
                    title = stringResource(Res.string.vault_title),
                    subtitle = "End-to-end encrypted secret storage",
                    onClick = onOpenVault
                )
                ToolsDivider()
                ToolsActionRow(
                    icon = Icons.Filled.SwapVert,
                    title = stringResource(Res.string.home_transfer_history),
                    subtitle = "Uploads, downloads & sync queue",
                    onClick = onOpenTransfers
                )
            }
        }

        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
private fun LargeFilesSubView(
    files: List<DriveFile>,
    onOpenFile: (DriveFile) -> Unit,
    onTrashFile: (DriveFile) -> Unit
) {
    if (files.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(Res.string.tools_large_empty),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(files, key = { it.id }) { file ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onOpenFile(file) }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FileThumbnail(
                        file = file,
                        contentDescription = null,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = file.name,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = Formatters.bytes(file.sizeBytes),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { onTrashFile(file) }) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = stringResource(Res.string.common_move_trash),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DuplicatesSubView(
    groups: Map<String, List<DriveFile>>,
    wastedBytes: Long,
    onCleanAll: () -> Unit,
    onTrashSingle: (String) -> Unit
) {
    if (groups.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(Res.string.tools_duplicates_empty),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "clean-all") {
            Button(
                onClick = onCleanAll,
                shape = RoundedCornerShape(100),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.CleaningServices, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(
                        Res.string.tools_duplicates_clean_all,
                        Formatters.bytes(wastedBytes)
                    ),
                    fontWeight = FontWeight.Bold
                )
            }
        }
        groups.entries.forEach { (hash, itemsInGroup) ->
            item(key = "group-$hash") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "${itemsInGroup.size} identical copies · ${Formatters.bytes(itemsInGroup.first().sizeBytes)} each",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = TeleBakshoPalette.BrandBlue
                        )
                        itemsInGroup.forEachIndexed { idx, file ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = file.name,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = if (idx == 0) FontWeight.SemiBold else FontWeight.Normal
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (idx == 0) "Original (keep)" else "Duplicate copy",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (idx > 0) {
                                    IconButton(onClick = { onTrashSingle(file.id) }) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = stringResource(Res.string.common_move_trash),
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InstalledAppsSubView(
    apps: List<InstalledAppInfo>,
    loading: Boolean,
    query: String,
    onQueryChange: (String) -> Unit,
    onBackupApp: (InstalledAppInfo) -> Unit,
    onShareApp: (InstalledAppInfo) -> Unit
) {
    val filtered = remember(apps, query) {
        val q = query.trim()
        if (q.isEmpty()) apps
        else apps.filter {
            it.name.contains(q, ignoreCase = true) || it.packageName.contains(q, ignoreCase = true)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            placeholder = { Text(stringResource(Res.string.tools_apps_search_hint)) },
            shape = RoundedCornerShape(100),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 8.dp)
        )
        when {
            loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            filtered.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(Res.string.tools_apps_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.packageName }) { app ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(TeleBakshoPalette.BrandBlue.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Android,
                                    contentDescription = null,
                                    tint = TeleBakshoPalette.BrandBlue
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = app.name,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "v${app.versionName} · ${Formatters.bytes(app.sizeBytes)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onShareApp(app) }) {
                                Icon(
                                    imageVector = Icons.Filled.Share,
                                    contentDescription = stringResource(Res.string.common_share)
                                )
                            }
                            OutlinedButton(
                                onClick = { onBackupApp(app) },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(100)
                            ) {
                                Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = stringResource(Res.string.tools_apps_backup_action),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolsSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 4.dp)
    )
}

@Composable
private fun ToolsCardGroup(content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) { content() }
    }
}

@Composable
private fun ToolsDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 18.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    )
}

@Composable
private fun ToolsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private const val LARGE_FILE_MIN_BYTES = 50L * 1024 * 1024
