package com.drdisagree.teledrive.presentation.people

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DriveFileRenameOutline
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.size.Precision
import com.drdisagree.teledrive.core.common.AppResult
import com.drdisagree.teledrive.core.files.FileNameUtils
import com.drdisagree.teledrive.domain.repository.FileRepository
import com.drdisagree.teledrive.domain.repository.TransferRepository
import com.drdisagree.teledrive.presentation.components.ResponsiveScreenContainer
import com.drdisagree.teledrive.presentation.platform.LocalDeviceFileBrowser
import com.drdisagree.teledrive.presentation.platform.LocalPeopleFaceScanner
import com.drdisagree.teledrive.presentation.platform.PersonCluster
import com.drdisagree.teledrive.presentation.theme.TeleBakshoPalette
import com.drdisagree.teledrive.resources.Res
import com.drdisagree.teledrive.resources.common_back
import com.drdisagree.teledrive.resources.common_cancel
import com.drdisagree.teledrive.resources.common_rename
import com.drdisagree.teledrive.resources.common_save
import com.drdisagree.teledrive.resources.people_backup_person
import com.drdisagree.teledrive.resources.people_backed_up
import com.drdisagree.teledrive.resources.people_empty_subtitle
import com.drdisagree.teledrive.resources.people_empty_title
import com.drdisagree.teledrive.resources.people_name_hint
import com.drdisagree.teledrive.resources.people_offline_badge
import com.drdisagree.teledrive.resources.people_photos_count
import com.drdisagree.teledrive.resources.people_scan_action
import com.drdisagree.teledrive.resources.people_scanning_progress
import com.drdisagree.teledrive.resources.people_search_hint
import com.drdisagree.teledrive.resources.people_subtitle
import com.drdisagree.teledrive.resources.people_title
import com.drdisagree.teledrive.resources.people_unnamed
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeopleScreen(
    onBack: () -> Unit
) {
    val scanner = LocalPeopleFaceScanner.current
    val browser = LocalDeviceFileBrowser.current
    val fileRepository = koinInject<FileRepository>()
    val transferRepository = koinInject<TransferRepository>()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var clusters by remember { mutableStateOf<List<PersonCluster>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var scanning by remember { mutableStateOf(false) }
    var scannedCount by remember { mutableIntStateOf(0) }
    var totalCount by remember { mutableIntStateOf(0) }
    var backingUp by remember { mutableStateOf(false) }

    var searchVisible by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedClusterId by remember { mutableStateOf<String?>(null) }
    var renamingCluster by remember { mutableStateOf<PersonCluster?>(null) }
    var renameText by remember { mutableStateOf("") }

    fun triggerScan() {
        if (scanning || !scanner.isSupported) return
        scope.launch {
            scanning = true
            scannedCount = 0
            totalCount = 0
            clusters = scanner.scan { done, total ->
                scannedCount = done
                totalCount = total
            }
            scanning = false
        }
    }

    LaunchedEffect(Unit) {
        loading = true
        val saved = scanner.loadSaved()
        clusters = saved
        loading = false
        if (saved.isEmpty() && scanner.isSupported) {
            triggerScan()
        }
    }

    val selectedCluster = remember(clusters, selectedClusterId) {
        selectedClusterId?.let { id -> clusters.firstOrNull { it.id == id } }
    }

    val unnamedLabel = stringResource(Res.string.people_unnamed)
    val filteredClusters = remember(clusters, searchQuery, unnamedLabel) {
        if (searchQuery.isBlank()) clusters
        else {
            val q = searchQuery.trim().lowercase()
            clusters.filter { (it.name.ifBlank { unnamedLabel }).lowercase().contains(q) }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (selectedCluster != null) selectedClusterId = null else onBack()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.common_back)
                        )
                    }
                },
                title = {
                    Column {
                        Text(
                            text = selectedCluster?.name?.ifBlank { unnamedLabel }
                                ?: stringResource(Res.string.people_title),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (selectedCluster != null) {
                                stringResource(Res.string.people_photos_count, selectedCluster.photoPaths.size)
                            } else {
                                stringResource(Res.string.people_subtitle)
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    if (selectedCluster != null) {
                        IconButton(
                            onClick = {
                                renamingCluster = selectedCluster
                                renameText = selectedCluster.name
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DriveFileRenameOutline,
                                contentDescription = stringResource(Res.string.common_rename)
                            )
                        }
                    } else {
                        IconButton(onClick = {
                            searchVisible = !searchVisible
                            if (!searchVisible) searchQuery = ""
                        }) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = stringResource(Res.string.people_search_hint)
                            )
                        }
                        if (scanner.isSupported) {
                            IconButton(
                                enabled = !scanning,
                                onClick = { triggerScan() }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = stringResource(Res.string.people_scan_action)
                                )
                            }
                        }
                    }
                }
            )
        }
    ) { padding ->
        ResponsiveScreenContainer(maxWidth = 1080.dp) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = padding.calculateTopPadding())
        ) {
            if (scanning || backingUp) {
                val progress = if (scanning && totalCount > 0) {
                    scannedCount.toFloat() / totalCount.toFloat()
                } else null
                if (progress != null) {
                    LinearProgressIndicator(
                        progress = { progress.coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                if (scanning) {
                    Text(
                        text = stringResource(Res.string.people_scanning_progress, scannedCount, totalCount),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                    )
                }
            }

            if (selectedCluster != null) {
                PersonDetailBody(
                    cluster = selectedCluster,
                    unnamedLabel = unnamedLabel,
                    backingUp = backingUp,
                    onRename = {
                        renamingCluster = selectedCluster
                        renameText = selectedCluster.name
                    },
                    onBackupAll = {
                        scope.launch {
                            backingUp = true
                            val count = withContext(Dispatchers.IO) {
                                val folderName = FileNameUtils.sanitize(
                                    "People - ${selectedCluster.name.ifBlank { "Unnamed" }}"
                                )
                                val folderRes = fileRepository.createFolder(null, folderName)
                                val folderId = (folderRes as? AppResult.Success)?.value?.id
                                var uploaded = 0
                                for (photoPath in selectedCluster.photoPaths) {
                                    val f = File(photoPath)
                                    if (!f.isFile || !f.canRead()) continue
                                    val res = fileRepository.importLocalFile(
                                        localPath = f.absolutePath,
                                        folderId = folderId,
                                        displayName = f.name
                                    )
                                    if (res is AppResult.Success) {
                                        if (!res.value.hasRemoteCopy) {
                                            transferRepository.enqueueUpload(res.value.id)
                                        }
                                        uploaded++
                                    }
                                }
                                uploaded
                            }
                            backingUp = false
                            if (count > 0) {
                                snackbarHostState.showSnackbar(
                                    getString(Res.string.people_backed_up, count)
                                )
                            }
                        }
                    },
                    onOpenPhoto = { path ->
                        browser.openExternally(path, "image/*")
                    }
                )
            } else {
                if (searchVisible) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(stringResource(Res.string.people_search_hint)) },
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

                // 100% On-device privacy pill
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = TeleBakshoPalette.Emerald.copy(alpha = 0.10f),
                    border = BorderStroke(0.8.dp, TeleBakshoPalette.Emerald.copy(alpha = 0.28f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = null,
                            tint = TeleBakshoPalette.Emerald,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(Res.string.people_offline_badge),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                when {
                    loading -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }

                    filteredClusters.isEmpty() && !scanning -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(28.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Face,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                                Spacer(Modifier.height(14.dp))
                                Text(
                                    text = stringResource(Res.string.people_empty_title),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = stringResource(Res.string.people_empty_subtitle),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                if (scanner.isSupported) {
                                    Spacer(Modifier.height(18.dp))
                                    Button(
                                        onClick = { triggerScan() },
                                        shape = RoundedCornerShape(100)
                                    ) {
                                        Text(stringResource(Res.string.people_scan_action))
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 152.dp),
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(18.dp),
                            verticalArrangement = Arrangement.spacedBy(22.dp)
                        ) {
                            items(filteredClusters, key = { it.id }) { cluster ->
                                PersonAvatarTile(
                                    cluster = cluster,
                                    unnamedLabel = unnamedLabel,
                                    onClick = { selectedClusterId = cluster.id }
                                )
                            }
                        }
                    }
                }
            }
        }
        }
    }

    renamingCluster?.let { target ->
        AlertDialog(
            onDismissRequest = { renamingCluster = null },
            title = { Text(stringResource(Res.string.common_rename)) },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    label = { Text(stringResource(Res.string.people_name_hint)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val updatedName = renameText.trim()
                        renamingCluster = null
                        scope.launch {
                            clusters = scanner.renamePerson(target.id, updatedName)
                        }
                    }
                ) {
                    Text(stringResource(Res.string.common_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { renamingCluster = null }) {
                    Text(stringResource(Res.string.common_cancel))
                }
            }
        )
    }
}

@Composable
private fun PersonAvatarTile(
    cluster: PersonCluster,
    unnamedLabel: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(112.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .border(2.dp, MaterialTheme.colorScheme.surfaceContainerLowest, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            val platformContext = LocalPlatformContext.current
            val avatarRequest = remember(cluster.coverFacePath, platformContext) {
                ImageRequest.Builder(platformContext)
                    .data(File(cluster.coverFacePath))
                    .size(224, 224)
                    .precision(Precision.INEXACT)
                    .build()
            }
            AsyncImage(
                model = avatarRequest,
                contentDescription = cluster.name.ifBlank { unnamedLabel },
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = cluster.name.ifBlank { unnamedLabel },
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Text(
            text = stringResource(Res.string.people_photos_count, cluster.photoPaths.size),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PersonDetailBody(
    cluster: PersonCluster,
    unnamedLabel: String,
    backingUp: Boolean,
    onRename: () -> Unit,
    onBackupAll: () -> Unit,
    onOpenPhoto: (String) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }, key = "header") {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = File(cluster.coverFacePath),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = cluster.name.ifBlank { unnamedLabel },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(Res.string.people_photos_count, cluster.photoPaths.size),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                enabled = !backingUp,
                                onClick = onBackupAll,
                                shape = RoundedCornerShape(100),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = stringResource(Res.string.people_backup_person),
                                    fontSize = 12.sp
                                )
                            }
                            OutlinedButton(
                                onClick = onRename,
                                shape = RoundedCornerShape(100),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = stringResource(Res.string.common_rename),
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        items(cluster.photoPaths, key = { it }) { photoPath ->
            val platformContext = LocalPlatformContext.current
            val photoRequest = remember(photoPath, platformContext) {
                val data: Any = if (photoPath.startsWith("content://")) photoPath else File(photoPath)
                ImageRequest.Builder(platformContext)
                    .data(data)
                    .size(256, 256)
                    .precision(Precision.INEXACT)
                    .build()
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .clickable { onOpenPhoto(photoPath) }
            ) {
                AsyncImage(
                    model = photoRequest,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
