package com.drdisagree.teledrive.presentation.localfiles

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DriveFileRenameOutline
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.size.Precision
import com.drdisagree.teledrive.core.common.AppResult
import com.drdisagree.teledrive.core.files.AppStoragePaths
import com.drdisagree.teledrive.core.files.ArchiveTool
import com.drdisagree.teledrive.core.files.FileNameUtils
import com.drdisagree.teledrive.domain.repository.FileRepository
import com.drdisagree.teledrive.domain.repository.TransferRepository
import com.drdisagree.teledrive.presentation.common.Formatters
import com.drdisagree.teledrive.presentation.components.BottomBarSnackbarHost
import com.drdisagree.teledrive.presentation.components.ResponsiveScreenContainer
import com.drdisagree.teledrive.presentation.components.rememberSmoothFlingBehavior
import com.drdisagree.teledrive.presentation.navigation.LocalBottomBarInset
import com.drdisagree.teledrive.presentation.platform.LocalDeviceFileBrowser
import com.drdisagree.teledrive.presentation.platform.LocalFileSharer
import com.drdisagree.teledrive.presentation.platform.LocalFsEntry
import com.drdisagree.teledrive.presentation.platform.LocalSystemScreens
import com.drdisagree.teledrive.presentation.theme.TeleBakshoPalette
import com.drdisagree.teledrive.resources.Res
import com.drdisagree.teledrive.resources.common_back
import com.drdisagree.teledrive.resources.common_cancel
import com.drdisagree.teledrive.resources.common_create
import com.drdisagree.teledrive.resources.common_delete
import com.drdisagree.teledrive.resources.common_folder_name
import com.drdisagree.teledrive.resources.common_rename
import com.drdisagree.teledrive.resources.common_share
import com.drdisagree.teledrive.resources.files_new_folder
import com.drdisagree.teledrive.resources.local_files_compress_zip
import com.drdisagree.teledrive.resources.local_files_delete_confirm
import com.drdisagree.teledrive.resources.local_files_deleted
import com.drdisagree.teledrive.resources.local_files_empty
import com.drdisagree.teledrive.resources.local_files_grant_access
import com.drdisagree.teledrive.resources.local_files_move_vault
import com.drdisagree.teledrive.resources.local_files_moved_vault
import com.drdisagree.teledrive.resources.local_files_open
import com.drdisagree.teledrive.resources.local_files_permission_subtitle
import com.drdisagree.teledrive.resources.local_files_permission_title
import com.drdisagree.teledrive.resources.local_files_search_hint
import com.drdisagree.teledrive.resources.local_files_title
import com.drdisagree.teledrive.resources.local_files_upload_cloud
import com.drdisagree.teledrive.resources.local_files_uploaded
import com.drdisagree.teledrive.resources.tools_compress_done
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

private enum class LocalSortMode {
    NAME,
    DATE_DESC,
    SIZE_DESC
}

@Composable
fun LocalFilesScreen(
    onOpenVault: () -> Unit = {}
) {
    val browser = LocalDeviceFileBrowser.current
    val fileSharer = LocalFileSharer.current
    val systemScreens = LocalSystemScreens.current
    val fileRepository = koinInject<FileRepository>()
    val transferRepository = koinInject<TransferRepository>()
    val storagePaths = koinInject<AppStoragePaths>()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    val rootPath = remember(browser.rootPath) { browser.rootPath.trimEnd('/', '\\') }
    var currentPath by remember(rootPath) { mutableStateOf(rootPath) }
    var entries by remember { mutableStateOf<List<LocalFsEntry>?>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var working by remember { mutableStateOf(false) }
    var refreshTick by remember { mutableIntStateOf(0) }

    var searchVisible by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var sortMode by remember { mutableStateOf(LocalSortMode.NAME) }
    var gridView by remember { mutableStateOf(false) }
    var showHidden by remember { mutableStateOf(false) }
    var selectedPaths by remember { mutableStateOf<Set<String>>(emptySet()) }

    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var newFolderName by remember { mutableStateOf("") }
    var renameTarget by remember { mutableStateOf<LocalFsEntry?>(null) }
    var renameValue by remember { mutableStateOf("") }
    var deleteTargets by remember { mutableStateOf<List<LocalFsEntry>>(emptyList()) }

    // Reload when returning from All Files Access settings screen
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshTick++
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(currentPath, showHidden, refreshTick) {
        loading = true
        entries = withContext(Dispatchers.IO) {
            browser.list(currentPath, showHidden)
        }
        loading = false
    }

    val displayedEntries = remember(entries, searchQuery, sortMode) {
        val list = entries.orEmpty()
        val filtered = if (searchQuery.isBlank()) {
            list
        } else {
            val q = searchQuery.trim().lowercase()
            list.filter { it.name.lowercase().contains(q) }
        }
        val (dirs, files) = filtered.partition { it.isDirectory }
        val sortedDirs = when (sortMode) {
            LocalSortMode.NAME -> dirs.sortedBy { it.name.lowercase() }
            LocalSortMode.DATE_DESC -> dirs.sortedByDescending { it.lastModifiedMs }
            LocalSortMode.SIZE_DESC -> dirs.sortedByDescending { it.childCount }
        }
        val sortedFiles = when (sortMode) {
            LocalSortMode.NAME -> files.sortedBy { it.name.lowercase() }
            LocalSortMode.DATE_DESC -> files.sortedByDescending { it.lastModifiedMs }
            LocalSortMode.SIZE_DESC -> files.sortedByDescending { it.sizeBytes }
        }
        sortedDirs + sortedFiles
    }

    val isAtRoot = remember(currentPath, rootPath) {
        val trimmed = currentPath.trimEnd('/', '\\')
        trimmed == rootPath || trimmed.isBlank() || File(currentPath).parentFile == null
    }

    val breadcrumbs = remember(currentPath, rootPath) {
        val normalized = currentPath.trimEnd('/', '\\')
        if (rootPath.isNotBlank() && (normalized == rootPath || normalized.startsWith("$rootPath${File.separator}"))) {
            val relative = normalized.removePrefix(rootPath).trimStart('/', '\\')
            val segments = relative.split('/', '\\').filter { it.isNotBlank() }
            buildList {
                add(rootPath to "")
                var acc = rootPath
                for (seg in segments) {
                    acc = "$acc${File.separator}$seg"
                    add(acc to seg)
                }
            }
        } else {
            val file = File(currentPath)
            val chain = mutableListOf<Pair<String, String>>()
            var cursor: File? = file
            while (cursor != null) {
                val label = cursor.name.ifBlank { cursor.path.trimEnd('\\', '/') }
                chain.add(0, cursor.absolutePath to label)
                cursor = cursor.parentFile
            }
            chain.ifEmpty { listOf(rootPath to "") }
        }
    }

    fun uploadEntriesToCloud(targets: List<LocalFsEntry>, moveToVault: Boolean) {
        if (targets.isEmpty()) return
        scope.launch {
            working = true
            val count = withContext(Dispatchers.IO) {
                var uploaded = 0
                for (entry in targets) {
                    val file = File(entry.path)
                    if (file.isDirectory) {
                        val folderRes = fileRepository.createFolder(null, FileNameUtils.sanitize(file.name))
                        val folderId = (folderRes as? AppResult.Success)?.value?.id
                        file.walkTopDown().filter { it.isFile && it.canRead() }.take(200).forEach { child ->
                            val imported = fileRepository.importLocalFile(
                                localPath = child.absolutePath,
                                folderId = folderId,
                                displayName = child.name
                            )
                            if (imported is AppResult.Success) {
                                if (moveToVault) {
                                    fileRepository.setFilesHidden(listOf(imported.value.id), true)
                                }
                                if (!imported.value.hasRemoteCopy) {
                                    transferRepository.enqueueUpload(imported.value.id)
                                }
                                uploaded++
                            }
                        }
                    } else if (file.isFile && file.canRead()) {
                        val imported = fileRepository.importLocalFile(
                            localPath = file.absolutePath,
                            folderId = null,
                            displayName = file.name
                        )
                        if (imported is AppResult.Success) {
                            if (moveToVault) {
                                fileRepository.setFilesHidden(listOf(imported.value.id), true)
                            }
                            if (!imported.value.hasRemoteCopy) {
                                transferRepository.enqueueUpload(imported.value.id)
                            }
                            uploaded++
                        }
                    }
                }
                uploaded
            }
            working = false
            selectedPaths = emptySet()
            if (count > 0) {
                val msg = if (moveToVault) {
                    getString(Res.string.local_files_moved_vault, count)
                } else {
                    getString(Res.string.local_files_uploaded, count)
                }
                snackbarHostState.showSnackbar(msg)
                if (moveToVault) onOpenVault()
            }
        }
    }

    fun compressEntriesToZip(targets: List<LocalFsEntry>) {
        if (targets.isEmpty()) return
        scope.launch {
            working = true
            val (count, zipName) = withContext(Dispatchers.IO) {
                val sources = targets.flatMap { entry ->
                    val f = File(entry.path)
                    if (f.isDirectory) f.walkTopDown().filter { it.isFile && it.canRead() }.take(300).toList()
                    else listOfNotNull(f.takeIf { it.isFile && it.canRead() })
                }
                if (sources.isEmpty()) return@withContext 0 to ""
                val name = "TeleBaksho_${System.currentTimeMillis()}.zip"
                val destDir = File(currentPath).takeIf { it.isDirectory && it.canWrite() }
                    ?: File(storagePaths.cacheDir, "exports").apply { mkdirs() }
                val outZip = File(destDir, name)
                val written = ArchiveTool.compressFiles(sources, outZip)
                written to name
            }
            working = false
            selectedPaths = emptySet()
            refreshTick++
            if (count > 0) {
                snackbarHostState.showSnackbar(getString(Res.string.tools_compress_done, count, zipName))
            }
        }
    }

    val rootLabel = stringResource(Res.string.local_files_title)
    val currentTitle = if (isAtRoot) rootLabel else File(currentPath).name.ifBlank { rootLabel }

    val quickPlaces = remember(rootPath) {
        val osName = System.getProperty("os.name").orEmpty().lowercase()
        val isDesktop = osName.contains("win") || osName.contains("mac") || osName.contains("nux")
        if (!isDesktop) {
            emptyList()
        } else {
            val userHome = File(System.getProperty("user.home").orEmpty())
            val standard = listOf(
                "Home" to userHome,
                "Desktop" to File(userHome, "Desktop"),
                "Downloads" to File(userHome, "Downloads"),
                "Documents" to File(userHome, "Documents"),
                "Pictures" to File(userHome, "Pictures")
            ).filter { it.second.isDirectory }.map { it.first to it.second.absolutePath }
            val drives = File.listRoots().orEmpty()
                .filter { it.exists() && it.canRead() }
                .map { it.path.trimEnd('\\') to it.absolutePath }
            (standard + drives).distinctBy { it.second }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { BottomBarSnackbarHost(snackbarHostState) }
    ) { _ ->
        ResponsiveScreenContainer(maxWidth = 1120.dp) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Telefy-style sleek header
            if (selectedPaths.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { selectedPaths = emptySet() }) {
                        Icon(Icons.Filled.Close, contentDescription = stringResource(Res.string.common_cancel))
                    }
                    Text(
                        text = "${selectedPaths.size} selected",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.weight(1f)
                    )
                    val chosen = displayedEntries.filter { it.path in selectedPaths }
                    IconButton(onClick = { uploadEntriesToCloud(chosen, moveToVault = false) }) {
                        Icon(
                            Icons.Filled.CloudUpload,
                            contentDescription = stringResource(Res.string.local_files_upload_cloud),
                            tint = TeleBakshoPalette.Cobalt
                        )
                    }
                    IconButton(onClick = { compressEntriesToZip(chosen) }) {
                        Icon(
                            Icons.Filled.FolderZip,
                            contentDescription = stringResource(Res.string.local_files_compress_zip)
                        )
                    }
                    IconButton(onClick = { deleteTargets = chosen }) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = stringResource(Res.string.common_delete),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 12.dp, top = 12.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!isAtRoot) {
                        IconButton(
                            onClick = {
                                val parent = File(currentPath).parentFile?.absolutePath
                                currentPath = when {
                                    parent == null -> rootPath
                                    currentPath.startsWith(rootPath) && parent.length < rootPath.length -> rootPath
                                    else -> parent
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(Res.string.common_back)
                            )
                        }
                    }
                    Text(
                        text = currentTitle,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.5).sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    LocalHeaderCircleAction(
                        icon = Icons.Filled.Search,
                        contentDescription = stringResource(Res.string.local_files_search_hint),
                        active = searchVisible,
                        onClick = {
                            searchVisible = !searchVisible
                            if (!searchVisible) searchQuery = ""
                        }
                    )
                    Spacer(Modifier.width(6.dp))
                    LocalHeaderCircleAction(
                        icon = Icons.Filled.SwapVert,
                        contentDescription = "Sort",
                        active = sortMode != LocalSortMode.NAME,
                        onClick = {
                            sortMode = when (sortMode) {
                                LocalSortMode.NAME -> LocalSortMode.DATE_DESC
                                LocalSortMode.DATE_DESC -> LocalSortMode.SIZE_DESC
                                LocalSortMode.SIZE_DESC -> LocalSortMode.NAME
                            }
                        }
                    )
                    Spacer(Modifier.width(6.dp))
                    LocalHeaderCircleAction(
                        icon = if (gridView) Icons.AutoMirrored.Filled.ViewList else Icons.Filled.GridView,
                        contentDescription = "Toggle layout",
                        active = gridView,
                        onClick = { gridView = !gridView }
                    )
                    Spacer(Modifier.width(6.dp))
                    LocalHeaderCircleAction(
                        icon = if (showHidden) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                        contentDescription = "Toggle hidden files",
                        active = showHidden,
                        onClick = { showHidden = !showHidden }
                    )
                    Spacer(Modifier.width(6.dp))
                    LocalHeaderCircleAction(
                        icon = Icons.Filled.CreateNewFolder,
                        contentDescription = stringResource(Res.string.files_new_folder),
                        active = false,
                        onClick = {
                            newFolderName = ""
                            showCreateFolderDialog = true
                        }
                    )
                }
            }

            // Desktop Quick Places & Drives bar (Home, Downloads, Documents, C:, D:, E:, ...)
            if (quickPlaces.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    quickPlaces.forEach { (label, targetPath) ->
                        val active = currentPath.equals(targetPath, ignoreCase = true)
                        Surface(
                            onClick = { currentPath = targetPath },
                            shape = RoundedCornerShape(100),
                            color = if (active) TeleBakshoPalette.JetBlack else MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(
                                0.85.dp,
                                if (active) TeleBakshoPalette.JetBlack else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                            )
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Breadcrumb bar
            if (breadcrumbs.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    breadcrumbs.forEachIndexed { idx, (crumbPath, label) ->
                        val text = label.ifBlank { rootLabel }
                        val isLast = idx == breadcrumbs.lastIndex
                        Text(
                            text = text,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isLast) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isLast) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { currentPath = crumbPath }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        )
                        if (!isLast) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            if (searchVisible) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(stringResource(Res.string.local_files_search_hint)) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = if (searchQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = null)
                            }
                        }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 6.dp)
                )
            }

            if (working) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            val bottomPad = LocalBottomBarInset.current + 20.dp

            when {
                loading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                entries == null -> {
                    // Missing All Files Access
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Folder,
                                    contentDescription = null,
                                    tint = TeleBakshoPalette.Cobalt,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(Modifier.height(14.dp))
                                Text(
                                    text = stringResource(Res.string.local_files_permission_title),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = stringResource(Res.string.local_files_permission_subtitle),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(16.dp))
                                Button(
                                    onClick = { systemScreens.openAllFilesAccess() },
                                    shape = RoundedCornerShape(100)
                                ) {
                                    Text(stringResource(Res.string.local_files_grant_access))
                                }
                            }
                        }
                    }
                }

                displayedEntries.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = stringResource(Res.string.local_files_empty),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                gridView -> {
                    val smoothFling = rememberSmoothFlingBehavior()
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 112.dp),
                        flingBehavior = smoothFling,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 8.dp,
                            bottom = bottomPad
                        ),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            items = displayedEntries,
                            key = { it.path },
                            contentType = { if (it.isDirectory) "dir" else "file" }
                        ) { entry ->
                            LocalEntryGridCard(
                                entry = entry,
                                selected = entry.path in selectedPaths,
                                onClick = {
                                    if (selectedPaths.isNotEmpty()) {
                                        selectedPaths = if (entry.path in selectedPaths) {
                                            selectedPaths - entry.path
                                        } else {
                                            selectedPaths + entry.path
                                        }
                                    } else if (entry.isDirectory) {
                                        currentPath = entry.path
                                    } else {
                                        browser.openExternally(entry.path, guessMime(entry.name))
                                    }
                                },
                                onLongClick = {
                                    selectedPaths = selectedPaths + entry.path
                                }
                            )
                        }
                    }
                }

                else -> {
                    val smoothFling = rememberSmoothFlingBehavior()
                    LazyColumn(
                        flingBehavior = smoothFling,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 6.dp,
                            bottom = bottomPad
                        ),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = displayedEntries,
                            key = { it.path },
                            contentType = { if (it.isDirectory) "dir" else "file" }
                        ) { entry ->
                            LocalEntryListRow(
                                entry = entry,
                                selected = entry.path in selectedPaths,
                                onClick = {
                                    if (selectedPaths.isNotEmpty()) {
                                        selectedPaths = if (entry.path in selectedPaths) {
                                            selectedPaths - entry.path
                                        } else {
                                            selectedPaths + entry.path
                                        }
                                    } else if (entry.isDirectory) {
                                        currentPath = entry.path
                                    } else {
                                        browser.openExternally(entry.path, guessMime(entry.name))
                                    }
                                },
                                onLongClick = {
                                    selectedPaths = selectedPaths + entry.path
                                },
                                onOpen = {
                                    if (entry.isDirectory) currentPath = entry.path
                                    else browser.openExternally(entry.path, guessMime(entry.name))
                                },
                                onUploadCloud = { uploadEntriesToCloud(listOf(entry), moveToVault = false) },
                                onMoveToVault = { uploadEntriesToCloud(listOf(entry), moveToVault = true) },
                                onCompress = { compressEntriesToZip(listOf(entry)) },
                                onShare = {
                                    if (!entry.isDirectory) {
                                        fileSharer.share(listOf(entry.path), guessMime(entry.name), entry.name)
                                    }
                                },
                                onRename = {
                                    renameTarget = entry
                                    renameValue = entry.name
                                },
                                onDelete = {
                                    deleteTargets = listOf(entry)
                                }
                            )
                        }
                    }
                }
            }
        }
        }
    }

    if (showCreateFolderDialog) {
        AlertDialog(
            onDismissRequest = { showCreateFolderDialog = false },
            title = { Text(stringResource(Res.string.files_new_folder)) },
            text = {
                OutlinedTextField(
                    value = newFolderName,
                    onValueChange = { newFolderName = it },
                    label = { Text(stringResource(Res.string.common_folder_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val trimmed = newFolderName.trim()
                        if (trimmed.isNotEmpty()) {
                            scope.launch {
                                val ok = withContext(Dispatchers.IO) {
                                    browser.createFolder(currentPath, trimmed)
                                }
                                showCreateFolderDialog = false
                                if (ok) refreshTick++
                            }
                        }
                    }
                ) {
                    Text(stringResource(Res.string.common_create))
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateFolderDialog = false }) {
                    Text(stringResource(Res.string.common_cancel))
                }
            }
        )
    }

    renameTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text(stringResource(Res.string.common_rename)) },
            text = {
                OutlinedTextField(
                    value = renameValue,
                    onValueChange = { renameValue = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val trimmed = renameValue.trim()
                        if (trimmed.isNotEmpty() && trimmed != target.name) {
                            scope.launch {
                                val ok = withContext(Dispatchers.IO) {
                                    browser.rename(target.path, trimmed)
                                }
                                renameTarget = null
                                if (ok) refreshTick++
                            }
                        } else {
                            renameTarget = null
                        }
                    }
                ) {
                    Text(stringResource(Res.string.common_rename))
                }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) {
                    Text(stringResource(Res.string.common_cancel))
                }
            }
        )
    }

    if (deleteTargets.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { deleteTargets = emptyList() },
            title = { Text(stringResource(Res.string.common_delete)) },
            text = { Text(stringResource(Res.string.local_files_delete_confirm, deleteTargets.size)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val paths = deleteTargets.map { it.path }
                        deleteTargets = emptyList()
                        scope.launch {
                            val removed = withContext(Dispatchers.IO) { browser.delete(paths) }
                            selectedPaths = emptySet()
                            refreshTick++
                            if (removed > 0) {
                                snackbarHostState.showSnackbar(getString(Res.string.local_files_deleted, removed))
                            }
                        }
                    }
                ) {
                    Text(
                        text = stringResource(Res.string.common_delete),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTargets = emptyList() }) {
                    Text(stringResource(Res.string.common_cancel))
                }
            }
        )
    }
}

@Composable
private fun LocalHeaderCircleAction(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
        modifier = Modifier.size(38.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (active) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LocalEntryListRow(
    entry: LocalFsEntry,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onOpen: () -> Unit,
    onUploadCloud: () -> Unit,
    onMoveToVault: () -> Unit,
    onCompress: () -> Unit,
    onShare: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (selected) {
            TeleBakshoPalette.Cobalt.copy(alpha = 0.12f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest
        },
        border = BorderStroke(
            width = if (selected) 1.4.dp else 0.85.dp,
            color = if (selected) TeleBakshoPalette.Cobalt else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LocalEntryBadge(entry = entry, size = 46.dp, selected = selected)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.name,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                val subtitle = remember(entry.isDirectory, entry.childCount, entry.sizeBytes, entry.lastModifiedMs) {
                    entrySubtitle(entry)
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(
                        imageVector = Icons.Filled.MoreVert,
                        contentDescription = "Options",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (menuOpen) {
                DropdownMenu(expanded = true, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(Res.string.local_files_open)) },
                        leadingIcon = { Icon(Icons.Filled.OpenInNew, contentDescription = null) },
                        onClick = {
                            menuOpen = false
                            onOpen()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(Res.string.local_files_upload_cloud)) },
                        leadingIcon = { Icon(Icons.Filled.CloudUpload, contentDescription = null) },
                        onClick = {
                            menuOpen = false
                            onUploadCloud()
                        }
                    )
                    if (!entry.isDirectory) {
                        DropdownMenuItem(
                            text = { Text(stringResource(Res.string.local_files_move_vault)) },
                            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                            onClick = {
                                menuOpen = false
                                onMoveToVault()
                            }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text(stringResource(Res.string.local_files_compress_zip)) },
                        leadingIcon = { Icon(Icons.Filled.FolderZip, contentDescription = null) },
                        onClick = {
                            menuOpen = false
                            onCompress()
                        }
                    )
                    if (!entry.isDirectory) {
                        DropdownMenuItem(
                            text = { Text(stringResource(Res.string.common_share)) },
                            leadingIcon = { Icon(Icons.Filled.Share, contentDescription = null) },
                            onClick = {
                                menuOpen = false
                                onShare()
                            }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text(stringResource(Res.string.common_rename)) },
                        leadingIcon = { Icon(Icons.Filled.DriveFileRenameOutline, contentDescription = null) },
                        onClick = {
                            menuOpen = false
                            onRename()
                        }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(Res.string.common_delete),
                                color = MaterialTheme.colorScheme.error
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        },
                        onClick = {
                            menuOpen = false
                            onDelete()
                        }
                    )
                }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LocalEntryGridCard(
    entry: LocalFsEntry,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (selected) {
            TeleBakshoPalette.Cobalt.copy(alpha = 0.12f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest
        },
        border = BorderStroke(
            width = if (selected) 1.5.dp else 0.85.dp,
            color = if (selected) TeleBakshoPalette.Cobalt else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.25f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center
            ) {
                if (!entry.isDirectory && isImageFile(entry.name)) {
                    val platformContext = LocalPlatformContext.current
                    val thumbRequest = remember(entry.path, platformContext) {
                        ImageRequest.Builder(platformContext)
                            .data(File(entry.path))
                            .size(224, 224)
                            .precision(Precision.INEXACT)
                            .build()
                    }
                    AsyncImage(
                        model = thumbRequest,
                        contentDescription = entry.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    val (icon, tint) = iconForEntry(entry)
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(34.dp)
                    )
                }
                if (selected) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = TeleBakshoPalette.Cobalt,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(20.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = entry.name,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (entry.isDirectory) "${entry.childCount} items" else Formatters.bytes(entry.sizeBytes),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun LocalEntryBadge(
    entry: LocalFsEntry,
    size: androidx.compose.ui.unit.Dp,
    selected: Boolean
) {
    val (icon, tint) = iconForEntry(entry)
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(13.dp))
            .background(tint.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        if (!entry.isDirectory && isImageFile(entry.name)) {
            val platformContext = LocalPlatformContext.current
            val thumbRequest = remember(entry.path, platformContext) {
                ImageRequest.Builder(platformContext)
                    .data(File(entry.path))
                    .size(144, 144)
                    .precision(Precision.INEXACT)
                    .build()
            }
            AsyncImage(
                model = thumbRequest,
                contentDescription = entry.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(24.dp)
            )
        }
        if (selected) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(TeleBakshoPalette.Cobalt.copy(alpha = 0.65f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

private fun entrySubtitle(entry: LocalFsEntry): String {
    val date = Formatters.shortDate(entry.lastModifiedMs)
    return if (entry.isDirectory) {
        "${entry.childCount} items · $date"
    } else {
        "${Formatters.bytes(entry.sizeBytes)} · $date"
    }
}

private fun isImageFile(name: String): Boolean {
    val ext = name.substringAfterLast('.', "").lowercase()
    return ext in setOf("jpg", "jpeg", "png", "webp", "gif", "bmp", "heic")
}

private fun iconForEntry(entry: LocalFsEntry): Pair<ImageVector, Color> {
    if (entry.isDirectory) return Icons.Filled.Folder to Color(0xFF4F7DF3)
    val ext = entry.name.substringAfterLast('.', "").lowercase()
    return when (ext) {
        "jpg", "jpeg", "png", "webp", "gif", "bmp", "heic" -> Icons.Filled.Image to Color(0xFF10B981)
        "mp4", "mkv", "mov", "webm", "avi", "3gp" -> Icons.Filled.VideoFile to Color(0xFFF59E0B)
        "mp3", "m4a", "wav", "flac", "ogg", "aac", "opus" -> Icons.Filled.AudioFile to Color(0xFF8B5CF6)
        "zip", "rar", "7z", "tar", "gz" -> Icons.Filled.FolderZip to Color(0xFFEA580C)
        "apk" -> Icons.Filled.Android to Color(0xFF16A34A)
        "pdf", "doc", "docx", "txt", "md", "xls", "xlsx", "ppt", "pptx" -> Icons.Filled.Description to Color(0xFFEF4444)
        else -> Icons.AutoMirrored.Filled.InsertDriveFile to Color(0xFF64748B)
    }
}

private fun guessMime(name: String): String {
    val ext = name.substringAfterLast('.', "").lowercase()
    return when (ext) {
        "jpg", "jpeg" -> "image/jpeg"
        "png" -> "image/png"
        "webp" -> "image/webp"
        "gif" -> "image/gif"
        "mp4" -> "video/mp4"
        "mkv" -> "video/x-matroska"
        "webm" -> "video/webm"
        "mp3" -> "audio/mpeg"
        "m4a" -> "audio/mp4"
        "wav" -> "audio/wav"
        "flac" -> "audio/flac"
        "ogg" -> "audio/ogg"
        "pdf" -> "application/pdf"
        "zip" -> "application/zip"
        "apk" -> "application/vnd.android.package-archive"
        "txt", "md" -> "text/plain"
        "html", "htm" -> "text/html"
        else -> "*/*"
    }
}
