package com.drdisagree.teledrive.presentation.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LinearWavyProgressIndicator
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.drdisagree.teledrive.core.telegram.TelegramClient
import com.drdisagree.teledrive.core.telegram.TelegramConnectionState
import com.drdisagree.teledrive.domain.model.AppStyle
import com.drdisagree.teledrive.domain.model.BackupHold
import com.drdisagree.teledrive.domain.model.BackupSessionStatus
import com.drdisagree.teledrive.domain.model.DriveFolder
import com.drdisagree.teledrive.domain.model.FileSortField
import com.drdisagree.teledrive.domain.model.SortDirection
import com.drdisagree.teledrive.domain.model.StorageSlice
import com.drdisagree.teledrive.presentation.collection.CollectionType
import com.drdisagree.teledrive.presentation.common.AgeBucket
import com.drdisagree.teledrive.presentation.common.CollectSnackbarMessages
import com.drdisagree.teledrive.presentation.common.Formatters
import com.drdisagree.teledrive.presentation.components.BottomBarSnackbarHost
import com.drdisagree.teledrive.presentation.components.ConfirmDialog
import com.drdisagree.teledrive.presentation.components.ConnectionDot
import com.drdisagree.teledrive.presentation.components.ConnectionIndicator
import com.drdisagree.teledrive.presentation.components.FileThumbnail
import com.drdisagree.teledrive.presentation.components.GroupedList
import com.drdisagree.teledrive.presentation.components.LocalFolderColors
import com.drdisagree.teledrive.presentation.components.PermissionWarningCard
import com.drdisagree.teledrive.presentation.components.ResponsiveScreenContainer
import com.drdisagree.teledrive.presentation.components.TeleBakshoTopBar
import com.drdisagree.teledrive.presentation.components.rememberWindowWidthDp
import com.drdisagree.teledrive.presentation.components.chartColor
import com.drdisagree.teledrive.presentation.components.contentsLabel
import com.drdisagree.teledrive.presentation.components.keyboardCollection
import com.drdisagree.teledrive.presentation.components.keyboardCollectionItem
import com.drdisagree.teledrive.presentation.components.label
import com.drdisagree.teledrive.presentation.components.rememberKeyboardCollection
import com.drdisagree.teledrive.presentation.navigation.LocalBottomBarInset
import com.drdisagree.teledrive.presentation.platform.DeviceStorageSummary
import com.drdisagree.teledrive.presentation.platform.LocalDeviceStorageReader
import com.drdisagree.teledrive.presentation.platform.LocalPermissionRequester
import com.drdisagree.teledrive.presentation.platform.LocalPlatformCapabilities
import com.drdisagree.teledrive.presentation.preview.PreviewSequence
import com.drdisagree.teledrive.presentation.theme.FolderColorPalette
import com.drdisagree.teledrive.presentation.theme.LocalAppStyle
import com.drdisagree.teledrive.presentation.theme.TeleBakshoPalette
import com.drdisagree.teledrive.resources.Res
import com.drdisagree.teledrive.resources.app_backed_up
import com.drdisagree.teledrive.resources.app_search_drive
import com.drdisagree.teledrive.resources.backup_age_days
import com.drdisagree.teledrive.resources.backup_age_hours
import com.drdisagree.teledrive.resources.backup_age_minutes
import com.drdisagree.teledrive.resources.collection_offline_on_device
import com.drdisagree.teledrive.resources.common_cancel
import com.drdisagree.teledrive.resources.common_create
import com.drdisagree.teledrive.resources.common_folder_name
import com.drdisagree.teledrive.resources.common_pause
import com.drdisagree.teledrive.resources.common_resume
import com.drdisagree.teledrive.resources.common_upload
import com.drdisagree.teledrive.resources.dashboard_greeting_afternoon
import com.drdisagree.teledrive.resources.dashboard_greeting_evening
import com.drdisagree.teledrive.resources.dashboard_greeting_morning
import com.drdisagree.teledrive.resources.dashboard_hero_subtitle
import com.drdisagree.teledrive.resources.dashboard_see_all
import com.drdisagree.teledrive.resources.dashboard_telegram_chats_subtitle
import com.drdisagree.teledrive.resources.dashboard_telegram_chats_title
import com.drdisagree.teledrive.resources.dashboard_total_folders
import com.drdisagree.teledrive.resources.file_count
import com.drdisagree.teledrive.resources.files_new_folder
import com.drdisagree.teledrive.resources.home_active_transfers
import com.drdisagree.teledrive.resources.home_back_up_pending
import com.drdisagree.teledrive.resources.home_backing_up
import com.drdisagree.teledrive.resources.home_backup_all_in_telegram
import com.drdisagree.teledrive.resources.home_backup_at
import com.drdisagree.teledrive.resources.home_backup_auto_off
import com.drdisagree.teledrive.resources.home_backup_just_now
import com.drdisagree.teledrive.resources.home_backup_never
import com.drdisagree.teledrive.resources.home_backup_nothing_to_back_up
import com.drdisagree.teledrive.resources.home_backup_paused
import com.drdisagree.teledrive.resources.home_backup_waiting_charger
import com.drdisagree.teledrive.resources.home_backup_waiting_wifi
import com.drdisagree.teledrive.resources.home_cancel_backup_action
import com.drdisagree.teledrive.resources.home_cancel_backup_title
import com.drdisagree.teledrive.resources.home_choose_folders
import com.drdisagree.teledrive.resources.home_deleted_files_kept_removal
import com.drdisagree.teledrive.resources.home_failed_count
import com.drdisagree.teledrive.resources.home_guest_subtitle
import com.drdisagree.teledrive.resources.home_guest_title
import com.drdisagree.teledrive.resources.home_not_backed_up_count
import com.drdisagree.teledrive.resources.home_queued_uploads_discarded_files
import com.drdisagree.teledrive.resources.home_saving_changes
import com.drdisagree.teledrive.resources.home_saving_changes_left
import com.drdisagree.teledrive.resources.home_saving_folder_changes
import com.drdisagree.teledrive.resources.home_scan_now
import com.drdisagree.teledrive.resources.home_scanning
import com.drdisagree.teledrive.resources.home_section_recent
import com.drdisagree.teledrive.resources.home_section_storage
import com.drdisagree.teledrive.resources.home_session_progress
import com.drdisagree.teledrive.resources.home_status_connected
import com.drdisagree.teledrive.resources.home_status_connecting
import com.drdisagree.teledrive.resources.home_status_offline
import com.drdisagree.teledrive.resources.home_status_rebuilding
import com.drdisagree.teledrive.resources.home_status_syncing
import com.drdisagree.teledrive.resources.home_storage_percent
import com.drdisagree.teledrive.resources.home_storage_percent_min
import com.drdisagree.teledrive.resources.home_sync_now
import com.drdisagree.teledrive.resources.home_transfer_history
import com.drdisagree.teledrive.resources.home_transfer_history_subtitle
import com.drdisagree.teledrive.resources.home_waiting_count
import com.drdisagree.teledrive.resources.home_hero_folder
import com.drdisagree.teledrive.resources.home_hero_sync
import com.drdisagree.teledrive.resources.home_library_photos
import com.drdisagree.teledrive.resources.home_library_photos_subtitle
import com.drdisagree.teledrive.resources.home_library_starred_subtitle
import com.drdisagree.teledrive.resources.home_library_title
import com.drdisagree.teledrive.resources.home_on_this_device
import com.drdisagree.teledrive.resources.home_phone_storage
import com.drdisagree.teledrive.resources.music_subtitle
import com.drdisagree.teledrive.resources.music_title
import com.drdisagree.teledrive.resources.nav_starred
import com.drdisagree.teledrive.resources.onboarding_sign_in_telegram
import com.drdisagree.teledrive.resources.people_subtitle
import com.drdisagree.teledrive.resources.people_title
import com.drdisagree.teledrive.resources.share_links_subtitle
import com.drdisagree.teledrive.resources.share_links_title
import com.drdisagree.teledrive.resources.tools_subtitle
import com.drdisagree.teledrive.resources.tools_title
import com.drdisagree.teledrive.resources.trash
import com.drdisagree.teledrive.resources.vault_subtitle
import com.drdisagree.teledrive.resources.vault_title
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koin.compose.koinInject
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HomeScreen(
    onOpenFile: (String, PreviewSequence) -> Unit,
    onOpenFolder: (String) -> Unit,
    onOpenFiles: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenTelegramChats: () -> Unit,
    onOpenTransfers: () -> Unit,
    onOpenTrash: () -> Unit,
    onOpenChannels: () -> Unit,
    onOpenCollection: (CollectionType) -> Unit,
    onOpenVault: () -> Unit = { onOpenCollection(CollectionType.HIDDEN) },
    onOpenTools: () -> Unit = {},
    onOpenMusic: () -> Unit = {},
    onOpenLocalFiles: () -> Unit = {},
    onOpenGallery: () -> Unit = {},
    onOpenStarred: () -> Unit = {},
    onOpenPeople: () -> Unit = {},
    onOpenShareLinks: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onOpenBackupSettings: () -> Unit,
    onOpenSecuritySettings: () -> Unit,
    onOpenSignIn: () -> Unit = {},
    viewModel: HomeViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val sections by viewModel.sections.collectAsStateWithLifecycle()
    var lastConnectionStatus by remember { mutableStateOf<ConnectionStatus?>(null) }
    val scanning by viewModel.scanning.collectAsStateWithLifecycle()
    val pendingSync by viewModel.pendingSync.collectAsStateWithLifecycle()
    var shownSync by remember { mutableStateOf(pendingSync) }
    if (pendingSync.visible) shownSync = pendingSync
    val lifecycleOwner = LocalLifecycleOwner.current
    val permissionRequester = LocalPermissionRequester.current
    val capabilities = LocalPlatformCapabilities.current

    var showNewFolderDialog by remember { mutableStateOf(false) }
    var newFolderName by remember { mutableStateOf("") }

    if (showNewFolderDialog) {
        AlertDialog(
            onDismissRequest = {
                showNewFolderDialog = false
                newFolderName = ""
            },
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
                Button(
                    onClick = {
                        viewModel.createFolder(newFolderName)
                        showNewFolderDialog = false
                        newFolderName = ""
                    },
                    enabled = newFolderName.isNotBlank()
                ) {
                    Text(stringResource(Res.string.common_create))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showNewFolderDialog = false
                        newFolderName = ""
                    }
                ) {
                    Text(stringResource(Res.string.common_cancel))
                }
            }
        )
    }

    val lockedFiles by viewModel.lockedFilesPrompt.collectAsStateWithLifecycle()
    if (lockedFiles > 0) {
        EncryptedFilesDialog(
            count = lockedFiles,
            onOpenSettings = {
                viewModel.dismissLockedFilesPrompt()
                onOpenSecuritySettings()
            },
            onDismiss = viewModel::dismissLockedFilesPrompt
        )
    }

    var confirmCancelBackup by remember { mutableStateOf<String?>(null) }
    confirmCancelBackup?.let { sessionId ->
        ConfirmDialog(
            title = stringResource(Res.string.home_cancel_backup_title),
            message = stringResource(Res.string.home_queued_uploads_discarded_files),
            confirmLabel = stringResource(Res.string.home_cancel_backup_action),
            destructive = true,
            onConfirm = {
                confirmCancelBackup = null
                viewModel.cancelBackup(sessionId)
            },
            onDismiss = { confirmCancelBackup = null }
        )
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.refreshPermissions()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val status = rememberConnectionStatus(
        offline = state.offline,
        connection = state.connection,
        known = !state.loading,
        claimFirstConnect = viewModel::claimFirstConnect
    )
    lastConnectionStatus = status ?: lastConnectionStatus
    CollectSnackbarMessages(viewModel.messages, snackbarHostState)

    val telegramClient = koinInject<TelegramClient>()
    val deviceStorageReader = LocalDeviceStorageReader.current
    var userFirstName by remember { mutableStateOf<String?>(null) }
    var deviceStorage by remember { mutableStateOf<DeviceStorageSummary?>(null) }

    LaunchedEffect(state.isSignedIn) {
        if (state.isSignedIn) {
            userFirstName = runCatching {
                telegramClient.getCurrentUser().firstName.takeIf { it.isNotBlank() }
            }.getOrNull()
        } else {
            userFirstName = null
        }
    }
    LaunchedEffect(Unit) {
        deviceStorage = withContext(Dispatchers.IO) { deviceStorageReader.read() }
    }

    val avatarLetter = userFirstName?.firstOrNull()?.uppercase()
        ?: state.activeChannel?.displayName?.firstOrNull()?.uppercase()
        ?: "T"
    val hour = remember { java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY) }
    val greeting = when {
        hour < 12 -> stringResource(Res.string.dashboard_greeting_morning)
        hour < 18 -> stringResource(Res.string.dashboard_greeting_afternoon)
        else -> stringResource(Res.string.dashboard_greeting_evening)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { BottomBarSnackbarHost(snackbarHostState) }
    ) { _ ->
        val windowWidth = rememberWindowWidthDp()
        val horizontalPad = if (windowWidth >= 840.dp) 28.dp else 18.dp
        ResponsiveScreenContainer(maxWidth = 1100.dp) {
        if (state.loading) {
            HomeSkeleton(
                sections = sections,
                showBackupCard = capabilities.supportsAutoBackup,
                contentPadding = PaddingValues(
                    start = horizontalPad,
                    end = horizontalPad,
                    top = 24.dp,
                    bottom = 24.dp + LocalBottomBarInset.current
                )
            )
            return@ResponsiveScreenContainer
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = horizontalPad,
                end = horizontalPad,
                top = 12.dp,
                bottom = 28.dp + LocalBottomBarInset.current
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Telefy-grade Clean Single-Row Greeting Header + Profile Avatar (opens Settings)
            item(key = "greeting", contentType = "greeting") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            if (!userFirstName.isNullOrBlank()) {
                                Text(
                                    text = greeting,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = userFirstName.orEmpty(),
                                    style = MaterialTheme.typography.displaySmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 31.sp,
                                        letterSpacing = (-0.6).sp
                                    ),
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            } else {
                                Text(
                                    text = "$greeting.",
                                    style = MaterialTheme.typography.displaySmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 31.sp,
                                        letterSpacing = (-0.6).sp
                                    ),
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (state.appLockEnabled) {
                                Surface(
                                    onClick = viewModel::lockNow,
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                    border = BorderStroke(
                                        0.85.dp,
                                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.72f)
                                    ),
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.Lock,
                                            contentDescription = "Lock",
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            // Telefy-style circular Profile Avatar with green online status dot -> Settings
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(TeleBakshoPalette.JetBlack)
                                    .clickable(role = Role.Button, onClick = onOpenSettings),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = avatarLetter,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = Color.White
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (state.offline) Color(0xFF94A3B8) else TeleBakshoPalette.Emerald
                                        )
                                        .border(
                                            2.dp,
                                            MaterialTheme.colorScheme.background,
                                            CircleShape
                                        )
                                )
                            }
                        }
                    }

                    // 2. Full-width warm off-white Search Pill
                    Surface(
                        shape = RoundedCornerShape(100),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(
                            0.85.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.72f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(100))
                            .clickable(role = Role.Button, onClick = onOpenSearch)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = stringResource(Res.string.app_search_drive),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // 2.5 Guest Sign-In Card when exploring without Telegram account
            if (!state.isSignedIn && state.totalFiles == 0) {
                item(key = "guest-sign-in", contentType = "banner") {
                    GuestSignInCard(onSignIn = onOpenSignIn)
                }
            }

            // 3. Signature Jet-Black Telefy Hero Storage Card with 3 Action Buttons (Upload, Folder, Sync)
            item(key = "hero-card", contentType = "hero") {
                TeleBakshoHeroCard(
                    state = state,
                    connectionStatus = status ?: lastConnectionStatus,
                    syncing = scanning || state.rebuilding,
                    onOpenDrives = onOpenChannels,
                    onUpload = onOpenFiles,
                    onNewFolder = { showNewFolderDialog = true },
                    onSync = {
                        viewModel.syncNow()
                        viewModel.scanNow()
                    }
                )
            }

            if (state.missingPermissions.isNotEmpty()) {
                item(key = "permissions", contentType = "warning") {
                    PermissionWarningCard(
                        missing = state.missingPermissions,
                        onGrant = {
                            permissionRequester.request(state.missingPermissions) {
                                viewModel.refreshPermissions()
                            }
                        }
                    )
                }
            }

            // 4. Compact sleek Backup Status Pill Card
            if (capabilities.supportsAutoBackup) {
                item(key = "backup", contentType = "backup") {
                    CompactBackupCard(
                        state = state,
                        scanning = scanning,
                        onChooseFolders = onOpenBackupSettings,
                        onScanNow = viewModel::scanNow,
                        onBackUpPending = viewModel::backUpPending,
                        onPause = viewModel::pauseBackup,
                        onResume = viewModel::resumeBackup,
                        onCancel = { confirmCancelBackup = it }
                    )
                }
            }

            if (pendingSync.visible) {
                item(key = "pending-sync", contentType = "sync") {
                    PendingSyncCard(pending = shownSync, onSyncNow = viewModel::syncNow)
                }
            }

            // 5. Folders Section ("Folders N" + "See all ->") with dashed "+ New folder" card
            item(key = "folders-section", contentType = "folders") {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = stringResource(Res.string.dashboard_total_folders),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.semantics { heading() }
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = state.totalFolders.toString(),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(100))
                                .clickable(role = Role.Button, onClick = onOpenFiles)
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(Res.string.dashboard_see_all),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    val folderColors = LocalFolderColors.current
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        itemsIndexed(
                            items = state.rootFolders.take(12),
                            key = { _, folder -> folder.id }
                        ) { _, folder ->
                            TelefyFolderCard(
                                folder = folder,
                                colorIndex = folderColors[folder.id],
                                onClick = { onOpenFolder(folder.id) }
                            )
                        }
                        item(key = "new-folder-dashed") {
                            DashedNewFolderCard(onClick = { showNewFolderDialog = true })
                        }
                    }
                }
            }

            // 6. Password-Protected Private Vault Card (Telefy-style placement right under Folders)
            item(key = "private-vault-card", contentType = "banner") {
                PrivateVaultBannerCard(onClick = onOpenVault)
            }

            // 6.5 Telefy-style Unified Library Card (Photos, Music, People, Starred, Share Links, Telegram Chats)
            item(key = "telefy-library", contentType = "library") {
                TelefyLibrarySection(
                    onOpenGallery = onOpenGallery,
                    onOpenMusic = onOpenMusic,
                    onOpenPeople = onOpenPeople,
                    onOpenStarred = onOpenStarred,
                    onOpenShareLinks = onOpenShareLinks,
                    onOpenTelegramChats = onOpenTelegramChats
                )
            }

            // 7. Recent Files Strip
            if (state.showRecentSection && state.recentFiles.isNotEmpty()) {
                item(key = "recent", contentType = "recent") {
                    Column {
                        SectionHeader(stringResource(Res.string.home_section_recent))
                        Spacer(Modifier.height(10.dp))
                        val recentState = rememberLazyListState()
                        val recentKeyboard = rememberKeyboardCollection(recentState, horizontal = true)
                        LazyRow(
                            state = recentState,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.keyboardCollection(
                                recentKeyboard,
                                state.recentFiles.size,
                                label = stringResource(Res.string.home_section_recent)
                            )
                        ) {
                            itemsIndexed(
                                items = state.recentFiles,
                                key = { _, it -> it.id },
                                contentType = { _, _ -> "recent-file" }
                            ) { index, file ->
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                    border = BorderStroke(
                                        0.85.dp,
                                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                                    ),
                                    modifier = Modifier
                                        .keyboardCollectionItem(recentKeyboard, index)
                                        .width(116.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .clickable(role = Role.Button) {
                                            onOpenFile(
                                                file.id,
                                                PreviewSequence(
                                                    sortField = FileSortField.DATE_ADDED,
                                                    sortDirection = SortDirection.DESCENDING
                                                )
                                            )
                                        }
                                ) {
                                    Column(modifier = Modifier.padding(6.dp)) {
                                        FileThumbnail(
                                            file = file,
                                            contentDescription = null,
                                            modifier = Modifier
                                                .size(104.dp)
                                                .clip(RoundedCornerShape(13.dp))
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = file.name,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = FontWeight.Medium
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 8. Storage Breakdown Card
            if (state.storage.isNotEmpty()) {
                item(key = "storage", contentType = "storage") {
                    Column {
                        SectionHeader(stringResource(Res.string.home_section_storage))
                        Spacer(Modifier.height(10.dp))
                        StorageCard(
                            slices = state.storage,
                            modifier = Modifier.focusable(
                                enabled = LocalPlatformCapabilities.current.usesRemoteControl
                            )
                        )
                    }
                }
            }

            // 8.5 On This Device Phone Storage Card (opens On-Device Local File Manager)
            item(key = "on-this-device-card", contentType = "shortcuts") {
                deviceStorage?.let { summary ->
                    Column {
                        SectionHeader(stringResource(Res.string.home_on_this_device))
                        Spacer(Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(
                                0.85.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.72f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .clickable(role = Role.Button, onClick = onOpenLocalFiles)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Filled.Smartphone,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = stringResource(Res.string.home_phone_storage),
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                        )
                                    }
                                    Text(
                                        text = "${summary.usedPercent}%",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = TeleBakshoPalette.BrandBlue
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { summary.usedFraction },
                                    color = MaterialTheme.colorScheme.onSurface,
                                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(100))
                                )
                                Text(
                                    text = "${Formatters.bytes(summary.usedBytes)} / ${Formatters.bytes(summary.totalBytes)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (summary.imageCount > 0 || summary.videoCount > 0 || summary.audioCount > 0) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        DeviceCountPill("Images", summary.imageCount, Color(0xFF16A34A))
                                        DeviceCountPill("Videos", summary.videoCount, Color(0xFF7C3AED))
                                        DeviceCountPill("Audio", summary.audioCount, Color(0xFFEA580C))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 9. Library Quick Links
            item(key = "collections", contentType = "library") {
                CollectionLinks(
                    showArchived = state.showArchivedSection,
                    showHidden = state.showHiddenSection,
                    activeTransferCount = state.activeTransferCount,
                    offlineBytes = state.offlineBytes,
                    onOpenCollection = onOpenCollection,
                    onOpenTransfers = onOpenTransfers,
                    onOpenTrash = onOpenTrash
                )
            }
        }
        }
    }
}

@Composable
private fun TeleBakshoHeroCard(
    state: HomeUiState,
    connectionStatus: ConnectionStatus?,
    syncing: Boolean,
    onOpenDrives: () -> Unit,
    onUpload: () -> Unit,
    onNewFolder: () -> Unit,
    onSync: () -> Unit
) {
    val appStyle = LocalAppStyle.current
    val heroBackground = remember(appStyle) {
        if (appStyle == AppStyle.SILVER_GLASS) {
            Brush.linearGradient(
                listOf(Color(0xFF111622), Color(0xFF1B2436))
            )
        } else {
            Brush.linearGradient(
                listOf(TeleBakshoPalette.JetBlack, Color(0xFF16171C))
            )
        }
    }
    val rawDriveName = state.activeChannel?.displayName?.trim().orEmpty()
    val heroDriveName = if (rawDriveName.isBlank() || rawDriveName.equals("TeleDrive", ignoreCase = true)) {
        "TeleBaksho Cloud"
    } else {
        rawDriveName
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(heroBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top row: blue Telegram circle + Drive name (tappable to switch drives) + live status dot
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100))
                        .clickable(role = Role.Button, onClick = onOpenDrives)
                        .padding(end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(TeleBakshoPalette.Cobalt),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = heroDriveName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }

                if (connectionStatus != null) {
                    Surface(
                        shape = RoundedCornerShape(100),
                        color = Color.White.copy(alpha = 0.11f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ConnectionDot(status = connectionStatus.indicator)
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = stringResource(connectionStatus.labelRes),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            // Big count + storage pill
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = state.totalFiles.toString(),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 46.sp,
                        lineHeight = 48.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-1.2).sp
                    ),
                    color = Color.White
                )
                Text(
                    text = "files",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White.copy(alpha = 0.65f),
                    modifier = Modifier.padding(bottom = 7.dp)
                )
                Spacer(Modifier.weight(1f))
                Surface(
                    shape = RoundedCornerShape(100),
                    color = Color.White.copy(alpha = 0.13f),
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    Text(
                        text = Formatters.bytes(state.remoteBytes),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = stringResource(
                    Res.string.dashboard_hero_subtitle,
                    state.totalFolders
                ),
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.68f)
            )

            Spacer(Modifier.height(4.dp))

            // Telefy Cloud 1-to-1: 3 Equal Frosted Dark Square Action Tiles (Upload, Folder, Sync)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HeroActionTile(
                    icon = Icons.Filled.Upload,
                    label = stringResource(Res.string.common_upload),
                    emphasized = true,
                    loading = false,
                    onClick = onUpload,
                    modifier = Modifier.weight(1f)
                )
                HeroActionTile(
                    icon = Icons.Filled.CreateNewFolder,
                    label = stringResource(Res.string.home_hero_folder),
                    emphasized = false,
                    loading = false,
                    onClick = onNewFolder,
                    modifier = Modifier.weight(1f)
                )
                HeroActionTile(
                    icon = Icons.Filled.Sync,
                    label = stringResource(Res.string.home_hero_sync),
                    emphasized = false,
                    loading = syncing,
                    onClick = onSync,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun HeroActionTile(
    icon: ImageVector,
    label: String,
    emphasized: Boolean,
    loading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (emphasized) Color(0xFFFAF8F3) else Color.White.copy(alpha = 0.12f),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(role = Role.Button, onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (loading) {
                CircularProgressIndicator(
                    strokeWidth = 2.dp,
                    color = if (emphasized) TeleBakshoPalette.JetBlack else Color.White,
                    modifier = Modifier.size(18.dp)
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (emphasized) TeleBakshoPalette.JetBlack else Color.White,
                    modifier = Modifier.size(19.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = if (emphasized) TeleBakshoPalette.JetBlack else Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TelefyLibrarySection(
    onOpenGallery: () -> Unit,
    onOpenMusic: () -> Unit,
    onOpenPeople: () -> Unit,
    onOpenStarred: () -> Unit,
    onOpenShareLinks: () -> Unit,
    onOpenTelegramChats: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeader(stringResource(Res.string.home_library_title))
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(
                0.85.dp,
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.72f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                TelefyLibraryRow(
                    icon = Icons.Filled.Photo,
                    iconTint = Color(0xFF10B981),
                    title = stringResource(Res.string.home_library_photos),
                    subtitle = stringResource(Res.string.home_library_photos_subtitle),
                    onClick = onOpenGallery
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )
                TelefyLibraryRow(
                    icon = Icons.Filled.MusicNote,
                    iconTint = Color(0xFF8B5CF6),
                    title = stringResource(Res.string.music_title),
                    subtitle = stringResource(Res.string.music_subtitle),
                    onClick = onOpenMusic
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )
                TelefyLibraryRow(
                    icon = Icons.Filled.Face,
                    iconTint = Color(0xFFEC4899),
                    title = stringResource(Res.string.people_title),
                    subtitle = stringResource(Res.string.people_subtitle),
                    onClick = onOpenPeople
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )
                TelefyLibraryRow(
                    icon = Icons.Filled.Star,
                    iconTint = Color(0xFFF59E0B),
                    title = stringResource(Res.string.nav_starred),
                    subtitle = stringResource(Res.string.home_library_starred_subtitle),
                    onClick = onOpenStarred
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )
                TelefyLibraryRow(
                    icon = Icons.Filled.Link,
                    iconTint = TeleBakshoPalette.Cobalt,
                    title = stringResource(Res.string.share_links_title),
                    subtitle = stringResource(Res.string.share_links_subtitle),
                    onClick = onOpenShareLinks
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )
                TelefyLibraryRow(
                    icon = Icons.Filled.Forum,
                    iconTint = Color(0xFF0284C7),
                    title = stringResource(Res.string.dashboard_telegram_chats_title),
                    subtitle = stringResource(Res.string.dashboard_telegram_chats_subtitle),
                    onClick = onOpenTelegramChats
                )
            }
        }
    }
}

@Composable
private fun TelefyLibraryRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconTint.copy(alpha = 0.13f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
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
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun GuestSignInCard(onSignIn: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(
            1.dp,
            TeleBakshoPalette.BrandBlue.copy(alpha = 0.35f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(Res.string.home_guest_title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(Res.string.home_guest_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Surface(
                shape = RoundedCornerShape(100),
                color = TeleBakshoPalette.BrandBlue,
                modifier = Modifier
                    .clip(RoundedCornerShape(100))
                    .clickable(role = Role.Button, onClick = onSignIn)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(Res.string.onboarding_sign_in_telegram),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun TelefyFolderCard(
    folder: DriveFolder,
    colorIndex: Int?,
    onClick: () -> Unit
) {
    val tint = FolderColorPalette.colorForIndex(colorIndex) ?: TeleBakshoPalette.BrandBlue
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(
            0.85.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
        ),
        modifier = Modifier
            .width(166.dp)
            .height(132.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(role = Role.Button, onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Folder,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = folder.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = folder.contentsLabel(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DashedNewFolderCard(onClick: () -> Unit) {
    val strokeColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
    Box(
        modifier = Modifier
            .width(156.dp)
            .height(132.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(role = Role.Button, onClick = onClick)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRoundRect(
                color = strokeColor,
                cornerRadius = CornerRadius(20.dp.toPx(), 20.dp.toPx()),
                style = Stroke(
                    width = 1.4.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                )
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(
                    0.85.dp,
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                ),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(Res.string.files_new_folder),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "TeleBaksho",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun TelegramChatsBannerCard(onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(
            0.85.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(role = Role.Button, onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(TeleBakshoPalette.BrandBlue.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Forum,
                    contentDescription = null,
                    tint = TeleBakshoPalette.BrandBlue,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(Res.string.dashboard_telegram_chats_title),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(Res.string.dashboard_telegram_chats_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun PrivateVaultBannerCard(onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(
            0.85.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(role = Role.Button, onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(TeleBakshoPalette.DeepNavy.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = TeleBakshoPalette.BrandBlue,
                    modifier = Modifier.size(21.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(Res.string.vault_title),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(Res.string.vault_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CompactBackupCard(
    state: HomeUiState,
    scanning: Boolean,
    onChooseFolders: () -> Unit,
    onScanNow: () -> Unit,
    onBackUpPending: () -> Unit,
    onPause: (String) -> Unit,
    onResume: (String) -> Unit,
    onCancel: (String) -> Unit
) {
    val statusIcon = when {
        state.rebuilding -> Icons.Filled.CloudSync
        state.failedCount > 0 -> Icons.Outlined.ErrorOutline
        state.activeBackup?.status == BackupSessionStatus.PAUSED -> Icons.Filled.CloudSync
        state.pendingCount > 0 -> Icons.Filled.CloudUpload
        state.offline -> Icons.Filled.CloudOff
        else -> Icons.Filled.CloudDone
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(
            0.85.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(TeleBakshoPalette.BrandBlue.copy(alpha = 0.12f))
                ) {
                    Icon(
                        imageVector = statusIcon,
                        contentDescription = null,
                        tint = TeleBakshoPalette.BrandBlue,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when {
                            state.activeBackup?.status == BackupSessionStatus.RUNNING ->
                                stringResource(
                                    when (state.backupHold) {
                                        BackupHold.CHARGER -> Res.string.home_backup_waiting_charger
                                        BackupHold.WIFI -> Res.string.home_backup_waiting_wifi
                                        null -> Res.string.home_backing_up
                                    }
                                )

                            state.activeBackup?.status == BackupSessionStatus.PAUSED ->
                                stringResource(Res.string.home_backup_paused)

                            state.rebuilding -> stringResource(Res.string.home_status_rebuilding)
                            state.totalFiles == 0 ->
                                stringResource(Res.string.home_backup_nothing_to_back_up)

                            state.failedCount > 0 ->
                                stringResource(Res.string.home_failed_count, state.failedCount)

                            state.pendingCount > 0 ->
                                stringResource(Res.string.home_waiting_count, state.pendingCount)

                            state.backedUpCount < state.totalFiles -> stringResource(
                                Res.string.home_not_backed_up_count,
                                state.totalFiles - state.backedUpCount
                            )

                            else -> stringResource(Res.string.app_backed_up)
                        },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = backupFreshnessLabel(
                            autoBackupEnabled = state.autoBackupEnabled,
                            lastBackupAt = state.lastBackupAt,
                            totalFiles = state.totalFiles,
                            backedUpCount = state.backedUpCount
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (state.activeBackup == null) {
                    val foldersSelected = state.backupFoldersSelected
                    val label = when {
                        scanning -> stringResource(Res.string.home_scanning)
                        !foldersSelected -> stringResource(Res.string.home_choose_folders)
                        state.localOnlyCount > 0 -> pluralStringResource(
                            Res.plurals.home_back_up_pending,
                            state.localOnlyCount,
                            state.localOnlyCount
                        )
                        else -> stringResource(Res.string.home_scan_now)
                    }
                    Surface(
                        shape = RoundedCornerShape(100),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(100))
                            .clickable(
                                enabled = !scanning && !state.rebuilding,
                                role = Role.Button
                            ) {
                                when {
                                    !foldersSelected -> onChooseFolders()
                                    state.localOnlyCount > 0 -> onBackUpPending()
                                    else -> onScanNow()
                                }
                            }
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            var lastSession by remember { mutableStateOf(state.activeBackup) }
            state.activeBackup?.let { lastSession = it }
            AnimatedVisibility(
                visible = state.activeBackup != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                lastSession?.let { session ->
                    Column {
                        Spacer(Modifier.height(12.dp))
                        LinearWavyProgressIndicator(
                            progress = { session.progress },
                            amplitude = {
                                if (session.status == BackupSessionStatus.RUNNING) 1f else 0f
                            },
                            color = TeleBakshoPalette.BrandBlue,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(
                                    Res.string.home_session_progress,
                                    session.completedFiles,
                                    session.totalFiles
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (session.status == BackupSessionStatus.PAUSED) {
                                    Button(
                                        onClick = { onResume(session.id) },
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                    ) { Text(stringResource(Res.string.common_resume)) }
                                } else {
                                    Button(
                                        onClick = { onPause(session.id) },
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                    ) { Text(stringResource(Res.string.common_pause)) }
                                }
                                OutlinedButton(
                                    onClick = { onCancel(session.id) },
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                ) { Text(stringResource(Res.string.common_cancel)) }
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = state.rebuilding && state.activeBackup == null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column {
                    Spacer(Modifier.height(10.dp))
                    LinearWavyProgressIndicator(
                        color = TeleBakshoPalette.BrandBlue,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun CollectionLinks(
    showArchived: Boolean,
    showHidden: Boolean,
    activeTransferCount: Int,
    offlineBytes: Long,
    onOpenCollection: (CollectionType) -> Unit,
    onOpenTransfers: () -> Unit,
    onOpenTrash: () -> Unit
) {
    GroupedList(horizontalPadding = 0.dp) {
        CollectionType.entries.forEach { collection ->
            val visible = when (collection) {
                CollectionType.ARCHIVED -> showArchived
                CollectionType.HIDDEN -> showHidden
                else -> true
            }
            add(visible = visible) {
                CollectionRow(
                    icon = collection.icon,
                    title = stringResource(collection.titleRes),
                    subtitle = if (
                        collection == CollectionType.AVAILABLE_OFFLINE && offlineBytes > 0
                    ) {
                        stringResource(
                            Res.string.collection_offline_on_device,
                            Formatters.bytes(offlineBytes)
                        )
                    } else {
                        stringResource(collection.subtitleRes)
                    },
                    onClick = { onOpenCollection(collection) }
                )
            }
        }
        add {
            CollectionRow(
                icon = Icons.Filled.SwapVert,
                title = stringResource(Res.string.home_transfer_history),
                subtitle = if (activeTransferCount > 0) {
                    stringResource(Res.string.home_active_transfers, activeTransferCount)
                } else {
                    stringResource(Res.string.home_transfer_history_subtitle)
                },
                onClick = onOpenTransfers
            )
        }
        add {
            CollectionRow(
                icon = Icons.Filled.Delete,
                title = stringResource(Res.string.trash),
                subtitle = stringResource(Res.string.home_deleted_files_kept_removal),
                onClick = onOpenTrash
            )
        }
    }
}

@Composable
private fun PendingSyncCard(pending: PendingSync, onSyncNow: () -> Unit) {
    GroupedList(horizontalPadding = 0.dp) {
        add {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.CloudSync,
                    contentDescription = null,
                    tint = TeleBakshoPalette.BrandBlue
                )
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        stringResource(Res.string.home_saving_changes),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = if (pending.files > 0) {
                            pluralStringResource(
                                Res.plurals.home_saving_changes_left,
                                pending.files,
                                pending.files
                            )
                        } else {
                            stringResource(Res.string.home_saving_folder_changes)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(onClick = onSyncNow) {
                    Text(stringResource(Res.string.home_sync_now))
                }
            }
        }
    }
}

@Composable
private fun CollectionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.semantics { heading() }
    )
}

@Composable
internal fun rememberConnectionStatus(
    offline: Boolean,
    connection: TelegramConnectionState,
    known: Boolean,
    claimFirstConnect: () -> Boolean
): ConnectionStatus? {
    val active = when {
        !known -> null
        offline || connection == TelegramConnectionState.WAITING_FOR_NETWORK ->
            ConnectionStatus(ConnectionIndicator.OFFLINE, Res.string.home_status_offline)

        connection == TelegramConnectionState.CONNECTING ->
            ConnectionStatus(ConnectionIndicator.WORKING, Res.string.home_status_connecting)

        connection == TelegramConnectionState.UPDATING ->
            ConnectionStatus(ConnectionIndicator.WORKING, Res.string.home_status_syncing)

        connection == TelegramConnectionState.READY -> null
        else -> null
    }
    var seenProblem by remember { mutableStateOf(false) }
    var showConnected by remember { mutableStateOf(false) }

    LaunchedEffect(active, known) {
        if (!known) return@LaunchedEffect
        if (active != null) {
            seenProblem = true
            showConnected = false
        } else if (seenProblem || claimFirstConnect()) {
            showConnected = true
            delay(RECOVERED_VISIBLE_MS.milliseconds)
            showConnected = false
            seenProblem = false
        }
    }

    return active ?: if (showConnected) {
        ConnectionStatus(ConnectionIndicator.CONNECTED, Res.string.home_status_connected)
    } else {
        null
    }
}

@Composable
private fun StorageCard(slices: List<StorageSlice>, modifier: Modifier = Modifier) {
    val totalBytes = slices.sumOf { it.totalBytes }.coerceAtLeast(1L)
    val totalFiles = slices.sumOf { it.fileCount }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(
            0.85.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
        )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = Formatters.bytes(totalBytes),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = pluralStringResource(Res.plurals.file_count, totalFiles, totalFiles),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(BAR_HEIGHT)
                    .clip(CircleShape),
                horizontalArrangement = Arrangement.spacedBy(BAR_GAP)
            ) {
                slices.forEach { slice ->
                    val weight = (slice.totalBytes.toFloat() / totalBytes).coerceAtLeast(MIN_SLICE)
                    Box(
                        modifier = Modifier
                            .weight(weight)
                            .fillMaxHeight()
                            .background(slice.category.chartColor())
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            StorageLegend(slices = slices, totalBytes = totalBytes)
        }
    }
}

@Composable
private fun StorageLegend(slices: List<StorageSlice>, totalBytes: Long) {
    val style: TextStyle = MaterialTheme.typography.bodyMedium
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val percents = slices.map { slice ->
        val raw = slice.totalBytes * 100.0 / totalBytes
        if (raw < 1.0) {
            stringResource(Res.string.home_storage_percent_min)
        } else {
            stringResource(Res.string.home_storage_percent, raw.roundToInt())
        }
    }
    val sizes = slices.map { Formatters.bytes(it.totalBytes) }
    val percentWidth = remember(percents, style, density) {
        with(density) {
            percents.maxOf { measurer.measure(it, style).size.width }.toDp()
        }
    }
    val sizeWidth = remember(sizes, style, density) {
        with(density) {
            sizes.maxOf { measurer.measure(it, style).size.width }.toDp()
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        slices.forEachIndexed { index, slice ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) {}
                    .padding(vertical = LEGEND_ROW_GAP),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(LEGEND_DOT)
                        .clip(CircleShape)
                        .background(slice.category.chartColor())
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = slice.category.label(),
                    style = style,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(16.dp))
                Text(
                    text = percents[index],
                    style = style,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(percentWidth)
                )
                Spacer(Modifier.width(16.dp))
                Text(
                    text = sizes[index],
                    style = style,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(sizeWidth)
                )
            }
        }
    }
}

@Composable
private fun backupFreshnessLabel(
    autoBackupEnabled: Boolean,
    lastBackupAt: Long?,
    totalFiles: Int,
    backedUpCount: Int
): String = when {
    !autoBackupEnabled -> stringResource(Res.string.home_backup_auto_off)
    lastBackupAt == null && totalFiles > 0 && backedUpCount >= totalFiles ->
        stringResource(Res.string.home_backup_all_in_telegram)

    lastBackupAt == null -> stringResource(Res.string.home_backup_never)
    else -> when (val age = Formatters.relativeAge(lastBackupAt)) {
        AgeBucket.JustNow -> stringResource(Res.string.home_backup_just_now)
        is AgeBucket.Minutes -> stringResource(
            Res.string.home_backup_at,
            pluralStringResource(Res.plurals.backup_age_minutes, age.value, age.value)
        )

        is AgeBucket.Hours -> stringResource(
            Res.string.home_backup_at,
            pluralStringResource(Res.plurals.backup_age_hours, age.value, age.value)
        )

        is AgeBucket.Days -> stringResource(
            Res.string.home_backup_at,
            pluralStringResource(Res.plurals.backup_age_days, age.value, age.value)
        )

        is AgeBucket.Longer -> stringResource(
            Res.string.home_backup_at,
            Formatters.date(age.epochMillis)
        )
    }
}

private const val RECOVERED_VISIBLE_MS = 2_000L
private val BAR_HEIGHT = 12.dp
private val BAR_GAP = 3.dp
private val LEGEND_DOT = 10.dp
private const val MIN_SLICE = 0.02f
private val LEGEND_ROW_GAP = 6.dp

@Composable
private fun DeviceCountPill(label: String, count: Int, dotColor: Color) {
    Surface(
        shape = RoundedCornerShape(100),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = "$label $count",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
