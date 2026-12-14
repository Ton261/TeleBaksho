package com.drdisagree.teledrive.presentation.channels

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.graphics.SolidColor
import com.drdisagree.teledrive.core.common.AppResult
import com.drdisagree.teledrive.domain.repository.FileRepository
import com.drdisagree.teledrive.domain.repository.TransferRepository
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.drdisagree.teledrive.core.telegram.TelegramChatKind
import com.drdisagree.teledrive.core.telegram.TelegramChatMediaItem
import com.drdisagree.teledrive.core.telegram.TelegramChatSummary
import com.drdisagree.teledrive.core.telegram.TelegramClient
import com.drdisagree.teledrive.core.telegram.TelegramDownloadEvent
import com.drdisagree.teledrive.presentation.common.Formatters
import com.drdisagree.teledrive.presentation.platform.LocalFileSharer
import com.drdisagree.teledrive.presentation.theme.TeleBakshoPalette
import com.drdisagree.teledrive.resources.Res
import com.drdisagree.teledrive.resources.common_back
import com.drdisagree.teledrive.resources.common_download
import com.drdisagree.teledrive.resources.common_refresh
import com.drdisagree.teledrive.resources.dashboard_telegram_chats_title
import com.drdisagree.teledrive.resources.gallery_tab_all
import com.drdisagree.teledrive.resources.tg_chats_empty
import com.drdisagree.teledrive.resources.tg_chats_filter_channels
import com.drdisagree.teledrive.resources.tg_chats_filter_groups
import com.drdisagree.teledrive.resources.tg_chats_filter_private
import com.drdisagree.teledrive.resources.tg_chats_filter_saved
import com.drdisagree.teledrive.resources.tg_chats_no_files
import com.drdisagree.teledrive.resources.tg_chats_save_to_drive
import com.drdisagree.teledrive.resources.tg_chats_saved_to_drive
import com.drdisagree.teledrive.resources.tg_chats_search_hint
import com.drdisagree.teledrive.domain.repository.ChannelRepository
import com.drdisagree.teledrive.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelegramChatsScreen(
    onOpenChat: (Long, String) -> Unit,
    onBack: () -> Unit
) {
    val telegramClient = koinInject<TelegramClient>()
    val channelRepository = koinInject<ChannelRepository>()
    val settingsRepository = koinInject<SettingsRepository>()
    var chats by remember { mutableStateOf<List<TelegramChatSummary>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var filter by remember { mutableStateOf<TelegramChatKind?>(null) }
    var query by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    fun load() {
        scope.launch {
            loading = true
            val storageIds = buildSet {
                settingsRepository.preferences.first().storageChatId?.let(::add)
                runCatching { channelRepository.observeChannels().first() }
                    .getOrDefault(emptyList())
                    .forEach { add(it.chatId) }
            }
            val rawChats = runCatching { telegramClient.listAllTelegramChats(80) }
                .getOrDefault(emptyList())
            chats = rawChats.filterNot { it.chatId in storageIds }
            loading = false
        }
    }

    LaunchedEffect(Unit) { load() }

    val filtered = remember(chats, filter, query) {
        val q = query.trim()
        chats.filter { chat ->
            (filter == null || chat.kind == filter) &&
                (q.isEmpty() || chat.title.contains(q, ignoreCase = true))
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = {
                    Text(
                        text = stringResource(Res.string.dashboard_telegram_chats_title),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.common_back)
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { load() }) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = stringResource(Res.string.common_refresh)
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = padding.calculateTopPadding())
        ) {
            Surface(
                shape = RoundedCornerShape(100),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(
                    0.85.dp,
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (query.isEmpty()) {
                            Text(
                                text = stringResource(Res.string.tg_chats_search_hint),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(TeleBakshoPalette.BrandBlue),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (query.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .clickable(role = Role.Button) { query = "" }
                        )
                    }
                }
            }

            val filters = listOf(
                null to stringResource(Res.string.gallery_tab_all),
                TelegramChatKind.SAVED_MESSAGES to stringResource(Res.string.tg_chats_filter_saved),
                TelegramChatKind.PRIVATE to stringResource(Res.string.tg_chats_filter_private),
                TelegramChatKind.GROUP to stringResource(Res.string.tg_chats_filter_groups),
                TelegramChatKind.CHANNEL to stringResource(Res.string.tg_chats_filter_channels)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filters) { (kind, label) ->
                    val active = filter == kind
                    Surface(
                        shape = RoundedCornerShape(100),
                        color = if (active) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = if (active) null else BorderStroke(
                            0.75.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(100))
                            .clickable(role = Role.RadioButton) { filter = kind }
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (active) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            if (loading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(Res.string.tg_chats_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = 18.dp,
                        end = 18.dp,
                        top = 8.dp,
                        bottom = 28.dp + padding.calculateBottomPadding()
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.chatId }) { chat ->
                        val (icon, tint) = when (chat.kind) {
                            TelegramChatKind.SAVED_MESSAGES -> Icons.Filled.Bookmark to TeleBakshoPalette.BrandBlue
                            TelegramChatKind.PRIVATE -> Icons.Filled.Person to Color(0xFF10B981)
                            TelegramChatKind.GROUP -> Icons.Filled.Groups to Color(0xFF8B5CF6)
                            TelegramChatKind.CHANNEL -> Icons.Filled.Campaign to Color(0xFFF59E0B)
                        }
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(
                                0.85.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.68f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable(role = Role.Button) { onOpenChat(chat.chatId, chat.title) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(13.dp))
                                        .background(tint.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = tint,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = chat.title,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = when (chat.kind) {
                                            TelegramChatKind.SAVED_MESSAGES -> stringResource(Res.string.tg_chats_filter_saved)
                                            TelegramChatKind.PRIVATE -> stringResource(Res.string.tg_chats_filter_private)
                                            TelegramChatKind.GROUP -> stringResource(Res.string.tg_chats_filter_groups)
                                            TelegramChatKind.CHANNEL -> stringResource(Res.string.tg_chats_filter_channels)
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelegramChatFilesScreen(
    chatId: Long,
    title: String,
    onBack: () -> Unit
) {
    val telegramClient = koinInject<TelegramClient>()
    val fileRepository = koinInject<FileRepository>()
    val transferRepository = koinInject<TransferRepository>()
    val fileSharer = LocalFileSharer.current
    val savedMsg = stringResource(Res.string.tg_chats_saved_to_drive)
    var items by remember { mutableStateOf<List<TelegramChatMediaItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var busyId by remember { mutableStateOf<Long?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(chatId) {
        loading = true
        items = runCatching { telegramClient.listChatMedia(chatId, 0L, 80) }.getOrDefault(emptyList())
        loading = false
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
                        text = title,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.common_back)
                        )
                    }
                }
            )
        }
    ) { padding ->
        if (loading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (items.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(Res.string.tg_chats_no_files),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(
                    start = 18.dp,
                    end = 18.dp,
                    top = padding.calculateTopPadding() + 8.dp,
                    bottom = 28.dp + padding.calculateBottomPadding()
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(items, key = { it.messageId }) { item ->
                    val (icon, tint) = when {
                        item.mimeType.startsWith("image/") -> Icons.Filled.Image to TeleBakshoPalette.CatImageDot
                        item.mimeType.startsWith("video/") -> Icons.Filled.VideoFile to TeleBakshoPalette.CatVideoDot
                        item.mimeType.startsWith("audio/") -> Icons.Filled.AudioFile to TeleBakshoPalette.CatAudioDot
                        else -> Icons.Filled.Description to TeleBakshoPalette.CatDocDot
                    }
                    val isBusy = busyId == item.messageId
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(
                            0.85.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.68f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(tint.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = tint,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.fileName,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${Formatters.bytes(item.sizeBytes)} · ${Formatters.date(item.dateEpochSeconds * 1000L)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isBusy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                IconButton(
                                    onClick = {
                                        if (busyId != null) return@IconButton
                                        busyId = item.messageId
                                        scope.launch {
                                            runCatching {
                                                var savedPath: String? = null
                                                telegramClient.downloadDocument(item.remoteFileId)
                                                    .collect { event ->
                                                        if (event is TelegramDownloadEvent.Completed) {
                                                            savedPath = event.localPath
                                                        }
                                                    }
                                                val localPath = savedPath
                                                    ?: error("Download incomplete")
                                                when (val imported = fileRepository.importLocalFile(
                                                    localPath = localPath,
                                                    folderId = null,
                                                    displayName = item.fileName
                                                )) {
                                                    is AppResult.Success -> {
                                                        transferRepository.enqueueUpload(imported.value.id)
                                                        snackbarHostState.showSnackbar(savedMsg)
                                                    }
                                                    is AppResult.Failure -> {
                                                        snackbarHostState.showSnackbar(
                                                            imported.error.toString()
                                                        )
                                                    }
                                                }
                                            }.onFailure {
                                                snackbarHostState.showSnackbar(
                                                    it.message ?: "Save failed"
                                                )
                                            }
                                            busyId = null
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CloudUpload,
                                        contentDescription = stringResource(Res.string.tg_chats_save_to_drive),
                                        tint = TeleBakshoPalette.BrandBlue
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        if (busyId != null) return@IconButton
                                        busyId = item.messageId
                                        scope.launch {
                                            runCatching {
                                                telegramClient.downloadDocument(item.remoteFileId)
                                                    .collect { event ->
                                                        if (event is TelegramDownloadEvent.Completed) {
                                                            fileSharer.share(
                                                                listOf(event.localPath),
                                                                item.mimeType,
                                                                item.fileName
                                                            )
                                                        }
                                                    }
                                            }.onFailure {
                                                snackbarHostState.showSnackbar(
                                                    it.message ?: "Download failed"
                                                )
                                            }
                                            busyId = null
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Download,
                                        contentDescription = stringResource(Res.string.common_download),
                                        tint = MaterialTheme.colorScheme.onSurface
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
