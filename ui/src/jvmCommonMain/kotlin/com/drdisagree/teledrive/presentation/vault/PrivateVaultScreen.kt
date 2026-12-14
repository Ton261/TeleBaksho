package com.drdisagree.teledrive.presentation.vault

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.drdisagree.teledrive.core.common.AppResult
import com.drdisagree.teledrive.core.security.VaultSession
import com.drdisagree.teledrive.core.files.FileImporter
import com.drdisagree.teledrive.core.telegram.TelegramClient
import com.drdisagree.teledrive.domain.model.FileQuerySpec
import com.drdisagree.teledrive.domain.model.FileSortField
import com.drdisagree.teledrive.domain.model.SortDirection
import com.drdisagree.teledrive.domain.model.UserPreferences
import com.drdisagree.teledrive.domain.repository.FileRepository
import com.drdisagree.teledrive.domain.repository.SettingsRepository
import com.drdisagree.teledrive.domain.repository.TransferRepository
import com.drdisagree.teledrive.domain.repository.TrashRepository
import com.drdisagree.teledrive.presentation.common.isInitialLoad
import com.drdisagree.teledrive.presentation.components.ConfirmDialog
import com.drdisagree.teledrive.presentation.components.FileListItem
import com.drdisagree.teledrive.presentation.components.FolderRow
import com.drdisagree.teledrive.presentation.components.skeleton.CollectionSkeleton
import com.drdisagree.teledrive.presentation.platform.LocalDeviceOwnerGate
import com.drdisagree.teledrive.presentation.platform.LocalMultiFilePicker
import com.drdisagree.teledrive.presentation.platform.LocalPlatformCapabilities
import com.drdisagree.teledrive.presentation.preview.PreviewSequence
import com.drdisagree.teledrive.presentation.theme.TeleBakshoPalette
import com.drdisagree.teledrive.resources.Res
import com.drdisagree.teledrive.resources.common_back
import com.drdisagree.teledrive.resources.common_clear_selection
import com.drdisagree.teledrive.resources.common_confirm_trash_count_title
import com.drdisagree.teledrive.resources.common_move_trash
import com.drdisagree.teledrive.resources.common_restore_trash_emptied
import com.drdisagree.teledrive.resources.common_select_items
import com.drdisagree.teledrive.resources.common_selection_count
import com.drdisagree.teledrive.resources.onboarding_resend_code
import com.drdisagree.teledrive.resources.onboarding_verify
import com.drdisagree.teledrive.resources.vault_add_secret_files
import com.drdisagree.teledrive.resources.vault_biometric_toggle
import com.drdisagree.teledrive.resources.vault_change_password
import com.drdisagree.teledrive.resources.vault_confirm_password_label
import com.drdisagree.teledrive.resources.vault_create_action
import com.drdisagree.teledrive.resources.vault_empty_desc
import com.drdisagree.teledrive.resources.vault_empty_title
import com.drdisagree.teledrive.resources.vault_files_added
import com.drdisagree.teledrive.resources.vault_forgot_password
import com.drdisagree.teledrive.resources.vault_import_failed
import com.drdisagree.teledrive.resources.vault_importing
import com.drdisagree.teledrive.resources.vault_lock_now
import com.drdisagree.teledrive.resources.vault_locked_desc
import com.drdisagree.teledrive.resources.vault_locked_title
import com.drdisagree.teledrive.resources.vault_new_password_title
import com.drdisagree.teledrive.resources.vault_otp_attempts_exceeded
import com.drdisagree.teledrive.resources.vault_otp_desc
import com.drdisagree.teledrive.resources.vault_otp_expired
import com.drdisagree.teledrive.resources.vault_otp_invalid
import com.drdisagree.teledrive.resources.vault_otp_send_action
import com.drdisagree.teledrive.resources.vault_otp_send_failed
import com.drdisagree.teledrive.resources.vault_otp_sent_desc
import com.drdisagree.teledrive.resources.vault_otp_telegram_message
import com.drdisagree.teledrive.resources.vault_otp_title
import com.drdisagree.teledrive.resources.vault_password_label
import com.drdisagree.teledrive.resources.vault_password_mismatch
import com.drdisagree.teledrive.resources.vault_password_too_short
import com.drdisagree.teledrive.resources.vault_save_new_password
import com.drdisagree.teledrive.resources.vault_setup_desc
import com.drdisagree.teledrive.resources.vault_setup_title
import com.drdisagree.teledrive.resources.vault_subtitle
import com.drdisagree.teledrive.resources.vault_title
import com.drdisagree.teledrive.resources.vault_unhide
import com.drdisagree.teledrive.resources.vault_unlock_action
import com.drdisagree.teledrive.resources.vault_unlock_biometric
import com.drdisagree.teledrive.resources.vault_wrong_password
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

private enum class VaultRecoveryStage {
    NONE,
    SEND_OTP,
    VERIFY_OTP,
    SET_NEW_PASSWORD
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivateVaultScreen(
    onOpenFile: (String, PreviewSequence) -> Unit,
    onOpenFolder: (String) -> Unit,
    onBack: () -> Unit
) {
    val settingsRepository = koinInject<SettingsRepository>()
    val telegramClient = koinInject<TelegramClient>()
    val fileRepository = koinInject<FileRepository>()
    val transferRepository = koinInject<TransferRepository>()
    val trashRepository = koinInject<TrashRepository>()
    val fileImporter = koinInject<FileImporter>()
    val vaultSession = koinInject<VaultSession>()

    val prefsState by settingsRepository.preferences.collectAsStateWithLifecycle(initialValue = null)
    val prefs = prefsState
    val hasVaultPassword = prefs != null &&
        prefs.vaultPasswordHash.isNotEmpty() &&
        prefs.vaultPasswordSalt.isNotEmpty()

    val unlocked by vaultSession.unlocked.collectAsStateWithLifecycle()
    var importing by remember { mutableStateOf(false) }
    var selectedFileIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var selectionMode by remember { mutableStateOf(false) }
    var confirmBatchTrash by remember { mutableStateOf(false) }
    var recoveryStage by remember { mutableStateOf(VaultRecoveryStage.NONE) }
    var expectedOtp by remember { mutableStateOf<String?>(null) }
    var otpExpiresAtMs by remember { mutableLongStateOf(0L) }
    var otpAttempts by remember { mutableIntStateOf(0) }
    var lastOtpSentAtMs by remember { mutableLongStateOf(0L) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(vaultSession) {
        vaultSession.enterSecureScreen()
        onDispose { vaultSession.exitSecureScreen() }
    }
    DisposableEffect(lifecycleOwner, vaultSession) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                vaultSession.lock()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val hiddenFolders by fileRepository.observeHiddenFolders().collectAsStateWithLifecycle(emptyList())
    val vaultSpec = remember {
        FileQuerySpec(
            hiddenOnly = true,
            showHidden = true,
            sortField = FileSortField.DATE_ADDED,
            sortDirection = SortDirection.DESCENDING
        )
    }
    val vaultPreviewSequence = remember {
        PreviewSequence(
            hiddenOnly = true,
            sortField = FileSortField.DATE_ADDED,
            sortDirection = SortDirection.DESCENDING
        )
    }
    val hiddenFiles = remember(fileRepository, vaultSpec) {
        fileRepository.pagedFiles(vaultSpec)
    }.collectAsLazyPagingItems()

    val picker = LocalMultiFilePicker.current
    val deviceOwnerGate = LocalDeviceOwnerGate.current
    val supportsBiometric = LocalPlatformCapabilities.current.supportsAppLock

    val otpTitle = stringResource(Res.string.vault_otp_title)
    val biometricSubtitle = stringResource(Res.string.vault_locked_desc)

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
                        text = stringResource(Res.string.vault_title),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (recoveryStage != VaultRecoveryStage.NONE) {
                            recoveryStage = VaultRecoveryStage.NONE
                        } else {
                            onBack()
                        }
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.common_back)
                        )
                    }
                },
                actions = {
                    if (unlocked && recoveryStage == VaultRecoveryStage.NONE) {
                        IconButton(onClick = {
                            recoveryStage = VaultRecoveryStage.SEND_OTP
                        }) {
                            Icon(
                                imageVector = Icons.Filled.Key,
                                contentDescription = stringResource(Res.string.vault_change_password)
                            )
                        }
                        IconButton(onClick = {
                            vaultSession.lock()
                            recoveryStage = VaultRecoveryStage.NONE
                        }) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = stringResource(Res.string.vault_lock_now)
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        when {
            prefs == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = padding.calculateTopPadding()),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            recoveryStage != VaultRecoveryStage.NONE -> {
                VaultRecoveryContent(
                    stage = recoveryStage,
                    expectedOtp = expectedOtp,
                    otpExpiresAtMs = otpExpiresAtMs,
                    otpAttempts = otpAttempts,
                    lastOtpSentAtMs = lastOtpSentAtMs,
                    onSendOtp = { onDone, onError ->
                        scope.launch {
                            val now = System.currentTimeMillis()
                            if (now - lastOtpSentAtMs < OTP_RESEND_COOLDOWN_MS) {
                                val waitSec = ((OTP_RESEND_COOLDOWN_MS - (now - lastOtpSentAtMs)) / 1000L).coerceAtLeast(1L)
                                onDone()
                                snackbarHostState.showSnackbar("Please wait ${waitSec}s before requesting another code")
                                return@launch
                            }
                            val code = VaultCrypto.generateOtp()
                            val msg = getString(Res.string.vault_otp_telegram_message, code)
                            val sent = telegramClient.sendSavedMessageText(msg)
                            if (sent) {
                                expectedOtp = code
                                otpExpiresAtMs = now + OTP_TTL_MS
                                lastOtpSentAtMs = now
                                if (recoveryStage == VaultRecoveryStage.SEND_OTP) {
                                    otpAttempts = 0
                                }
                                recoveryStage = VaultRecoveryStage.VERIFY_OTP
                                onDone()
                            } else {
                                onError()
                            }
                        }
                    },
                    onAttemptOtp = { entered ->
                        val now = System.currentTimeMillis()
                        when {
                            expectedOtp == null || now > otpExpiresAtMs -> RecoveryOtpResult.EXPIRED
                            otpAttempts >= MAX_OTP_ATTEMPTS -> RecoveryOtpResult.TOO_MANY_ATTEMPTS
                            entered == expectedOtp -> {
                                expectedOtp = null
                                recoveryStage = VaultRecoveryStage.SET_NEW_PASSWORD
                                RecoveryOtpResult.OK
                            }
                            else -> {
                                otpAttempts++
                                if (otpAttempts >= MAX_OTP_ATTEMPTS) RecoveryOtpResult.TOO_MANY_ATTEMPTS
                                else RecoveryOtpResult.INVALID
                            }
                        }
                    },
                    onSaveNewPassword = { newPassword ->
                        scope.launch {
                            val (salt, hash) = withContext(Dispatchers.Default) {
                                val generatedSalt = VaultCrypto.generateSalt()
                                generatedSalt to VaultCrypto.hashPassword(newPassword, generatedSalt)
                            }
                            settingsRepository.update {
                                it.copy(
                                    vaultPasswordHash = hash,
                                    vaultPasswordSalt = salt,
                                    vaultFailedAttempts = 0,
                                    vaultLockoutUntilMs = 0L
                                )
                            }
                            recoveryStage = VaultRecoveryStage.NONE
                            vaultSession.unlock()
                        }
                    },
                    onBackToLock = { recoveryStage = VaultRecoveryStage.NONE },
                    modifier = Modifier.padding(top = padding.calculateTopPadding())
                )
            }

            !hasVaultPassword -> {
                VaultSetupContent(
                    supportsBiometric = supportsBiometric,
                    onCreate = { password, allowBiometric ->
                        scope.launch {
                            val (salt, hash) = withContext(Dispatchers.Default) {
                                val generatedSalt = VaultCrypto.generateSalt()
                                generatedSalt to VaultCrypto.hashPassword(password, generatedSalt)
                            }
                            settingsRepository.update {
                                it.copy(
                                    vaultPasswordHash = hash,
                                    vaultPasswordSalt = salt,
                                    vaultBiometricEnabled = allowBiometric,
                                    vaultFailedAttempts = 0,
                                    vaultLockoutUntilMs = 0L
                                )
                            }
                            vaultSession.unlock()
                        }
                    },
                    modifier = Modifier.padding(top = padding.calculateTopPadding())
                )
            }

            !unlocked -> {
                VaultUnlockContent(
                    canUseBiometric = supportsBiometric && prefs.vaultBiometricEnabled,
                    lockoutUntilMs = prefs.vaultLockoutUntilMs,
                    onVerifyPassword = { entered ->
                        val now = System.currentTimeMillis()
                        if (now < prefs.vaultLockoutUntilMs) {
                            false
                        } else {
                            val ok = withContext(Dispatchers.Default) {
                                VaultCrypto.verifyPassword(
                                    password = entered,
                                    salt = prefs.vaultPasswordSalt,
                                    expectedHash = prefs.vaultPasswordHash
                                )
                            }
                            if (ok) {
                                val upgradedHash = if (VaultCrypto.needsUpgrade(prefs.vaultPasswordHash)) {
                                    withContext(Dispatchers.Default) {
                                        VaultCrypto.hashPassword(entered, prefs.vaultPasswordSalt)
                                    }
                                } else {
                                    prefs.vaultPasswordHash
                                }
                                settingsRepository.update {
                                    it.copy(
                                        vaultPasswordHash = upgradedHash,
                                        vaultFailedAttempts = 0,
                                        vaultLockoutUntilMs = 0L
                                    )
                                }
                                vaultSession.unlock()
                            } else {
                                val nextAttempts = prefs.vaultFailedAttempts + 1
                                val lockoutMs = vaultLockoutDurationMs(nextAttempts)
                                settingsRepository.update {
                                    it.copy(
                                        vaultFailedAttempts = nextAttempts,
                                        vaultLockoutUntilMs = if (lockoutMs > 0L) now + lockoutMs else 0L
                                    )
                                }
                            }
                            ok
                        }
                    },
                    onRequestBiometric = {
                        deviceOwnerGate.require(
                            title = otpTitle,
                            subtitle = biometricSubtitle,
                            onDenied = { msg ->
                                if (!msg.isNullOrBlank()) {
                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                }
                            },
                            onConfirmed = { vaultSession.unlock() }
                        )
                    },
                    onForgotPassword = {
                        recoveryStage = VaultRecoveryStage.SEND_OTP
                    },
                    modifier = Modifier.padding(top = padding.calculateTopPadding())
                )
            }

            else -> {
                if (confirmBatchTrash && selectedFileIds.isNotEmpty()) {
                    ConfirmDialog(
                        title = stringResource(
                            Res.string.common_confirm_trash_count_title,
                            selectedFileIds.size
                        ),
                        message = stringResource(Res.string.common_restore_trash_emptied),
                        confirmLabel = stringResource(Res.string.common_move_trash),
                        destructive = true,
                        onConfirm = {
                            val ids = selectedFileIds.toList()
                            confirmBatchTrash = false
                            selectedFileIds = emptySet()
                            selectionMode = false
                            scope.launch { trashRepository.moveFilesToTrash(ids) }
                        },
                        onDismiss = { confirmBatchTrash = false }
                    )
                }
                VaultUnlockedContent(
                    hiddenFolders = hiddenFolders,
                    hiddenFiles = hiddenFiles,
                    importing = importing,
                    selectionMode = selectionMode || selectedFileIds.isNotEmpty(),
                    selectedFileIds = selectedFileIds,
                    onEnterSelection = { selectionMode = true },
                    onClearSelection = {
                        selectedFileIds = emptySet()
                        selectionMode = false
                    },
                    onToggleSelectFile = { id ->
                        selectedFileIds = if (id in selectedFileIds) {
                            selectedFileIds - id
                        } else {
                            selectedFileIds + id
                        }
                    },
                    onUnhideSelected = {
                        val ids = selectedFileIds.toList()
                        selectedFileIds = emptySet()
                        selectionMode = false
                        if (ids.isNotEmpty()) {
                            scope.launch { fileRepository.setFilesHidden(ids, false) }
                        }
                    },
                    onTrashSelected = { confirmBatchTrash = true },
                    onAddSecretFiles = {
                        picker.pick { refs ->
                            if (refs.isEmpty()) return@pick
                            scope.launch {
                                importing = true
                                val (added, failed) = withContext(Dispatchers.IO) {
                                    var addedCount = 0
                                    var failedCount = 0
                                    val sources = refs.flatMap { ref -> fileImporter.expand(ref) }
                                    for (source in sources) {
                                        val staged = fileImporter.import(source.reference)
                                        if (staged == null) {
                                            failedCount++
                                            continue
                                        }
                                        val existing = fileRepository.findDuplicate(staged.path)
                                        if (existing != null) {
                                            fileRepository.setFilesHidden(listOf(existing.id), true)
                                            if (!existing.isEncrypted && existing.localPath != null) {
                                                transferRepository.enqueueUpload(existing.id)
                                            }
                                            fileImporter.discard(staged)
                                            addedCount++
                                            continue
                                        }
                                        val revived = fileRepository.reviveTrashedCopy(staged.path) { null }
                                        if (revived != null) {
                                            fileRepository.setFilesHidden(listOf(revived.id), true)
                                            if (!revived.isEncrypted && revived.localPath != null) {
                                                transferRepository.enqueueUpload(revived.id)
                                            }
                                            fileImporter.discard(staged)
                                            addedCount++
                                            continue
                                        }
                                        when (
                                            val res = fileRepository.importLocalFile(
                                                localPath = staged.path,
                                                folderId = null,
                                                displayName = staged.name
                                            )
                                        ) {
                                            is AppResult.Success -> {
                                                fileRepository.setFilesHidden(
                                                    listOf(res.value.id),
                                                    true
                                                )
                                                if (!res.value.hasRemoteCopy) {
                                                    transferRepository.enqueueUpload(res.value.id)
                                                }
                                                addedCount++
                                            }
                                            is AppResult.Failure -> {
                                                fileImporter.discard(staged)
                                                failedCount++
                                            }
                                        }
                                    }
                                    addedCount to failedCount
                                }
                                importing = false
                                when {
                                    added > 0 -> snackbarHostState.showSnackbar(
                                        getString(Res.string.vault_files_added, added)
                                    )
                                    failed > 0 -> snackbarHostState.showSnackbar(
                                        getString(Res.string.vault_import_failed)
                                    )
                                }
                            }
                        }
                    },
                    onOpenFolder = onOpenFolder,
                    onOpenFile = { id -> onOpenFile(id, vaultPreviewSequence) },
                    onUnhideFile = { id ->
                        scope.launch { fileRepository.setFilesHidden(listOf(id), false) }
                    },
                    onUnhideFolder = { id ->
                        scope.launch { fileRepository.setFolderHidden(id, false) }
                    },
                    onTrashFile = { id ->
                        scope.launch { trashRepository.moveFilesToTrash(listOf(id)) }
                    },
                    onTrashFolder = { id ->
                        scope.launch { trashRepository.moveFolderToTrash(id) }
                    },
                    bottomPadding = padding.calculateBottomPadding(),
                    modifier = Modifier.padding(top = padding.calculateTopPadding())
                )
            }
        }
    }
}

@Composable
private fun VaultHeroBanner(
    title: String,
    subtitle: String
) {
    val brush = Brush.linearGradient(listOf(TeleBakshoPalette.HeroBlack, TeleBakshoPalette.DeepNavy))
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(brush)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 22.dp, y = (-22).dp)
                .size(116.dp)
                .clip(CircleShape)
                .background(TeleBakshoPalette.BrandBlue),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Shield,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier
                    .offset(x = (-8).dp, y = 8.dp)
                    .size(28.dp)
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.14f),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp
                ),
                color = Color.White
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun VaultPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    enabled: Boolean = true
) {
    var visible by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(onClick = { visible = !visible }) {
                Icon(
                    imageVector = if (visible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    contentDescription = null
                )
            }
        },
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun VaultSetupContent(
    supportsBiometric: Boolean,
    onCreate: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var allowBiometric by remember { mutableStateOf(supportsBiometric) }
    var errorRes by remember { mutableStateOf<org.jetbrains.compose.resources.StringResource?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        VaultHeroBanner(
            title = stringResource(Res.string.vault_setup_title),
            subtitle = stringResource(Res.string.vault_setup_desc)
        )

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                VaultPasswordField(
                    value = password,
                    onValueChange = {
                        password = it
                        errorRes = null
                    },
                    label = stringResource(Res.string.vault_password_label)
                )
                VaultPasswordField(
                    value = confirm,
                    onValueChange = {
                        confirm = it
                        errorRes = null
                    },
                    label = stringResource(Res.string.vault_confirm_password_label)
                )
                if (supportsBiometric) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(Res.string.vault_biometric_toggle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(12.dp))
                        Switch(checked = allowBiometric, onCheckedChange = { allowBiometric = it })
                    }
                }
                errorRes?.let { res ->
                    Text(
                        text = stringResource(res),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = {
                        when {
                            password.length < MIN_PASSWORD_LEN -> errorRes = Res.string.vault_password_too_short
                            password != confirm -> errorRes = Res.string.vault_password_mismatch
                            else -> onCreate(password, allowBiometric)
                        }
                    },
                    shape = RoundedCornerShape(100),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(Res.string.vault_create_action),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
private fun VaultUnlockContent(
    canUseBiometric: Boolean,
    lockoutUntilMs: Long,
    onVerifyPassword: suspend (String) -> Boolean,
    onRequestBiometric: () -> Unit,
    onForgotPassword: () -> Unit,
    modifier: Modifier = Modifier
) {
    var password by remember { mutableStateOf("") }
    var wrong by remember { mutableStateOf(false) }
    var verifying by remember { mutableStateOf(false) }
    val unlockScope = rememberCoroutineScope()
    val nowMs = System.currentTimeMillis()
    val remainingLockSec = ((lockoutUntilMs - nowMs) / 1000L).coerceAtLeast(0L)
    val lockedOut = remainingLockSec > 0L

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        VaultHeroBanner(
            title = stringResource(Res.string.vault_locked_title),
            subtitle = stringResource(Res.string.vault_locked_desc)
        )

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                VaultPasswordField(
                    value = password,
                    onValueChange = {
                        password = it
                        wrong = false
                    },
                    label = stringResource(Res.string.vault_password_label)
                )
                if (lockedOut) {
                    Text(
                        text = "Too many failed attempts. Try again in ${remainingLockSec}s.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                } else if (wrong) {
                    Text(
                        text = stringResource(Res.string.vault_wrong_password),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Button(
                    onClick = {
                        if (verifying || lockedOut) return@Button
                        verifying = true
                        wrong = false
                        unlockScope.launch {
                            val ok = onVerifyPassword(password)
                            verifying = false
                            if (!ok) wrong = true
                        }
                    },
                    enabled = password.isNotEmpty() && !verifying && !lockedOut,
                    shape = RoundedCornerShape(100),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (verifying) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(
                        text = stringResource(Res.string.vault_unlock_action),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
                if (canUseBiometric) {
                    OutlinedButton(
                        onClick = onRequestBiometric,
                        shape = RoundedCornerShape(100),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Fingerprint,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(Res.string.vault_unlock_biometric))
                    }
                }
                TextButton(
                    onClick = onForgotPassword,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(
                        text = stringResource(Res.string.vault_forgot_password),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

private enum class RecoveryOtpResult {
    OK,
    INVALID,
    EXPIRED,
    TOO_MANY_ATTEMPTS
}

@Composable
private fun VaultRecoveryContent(
    stage: VaultRecoveryStage,
    expectedOtp: String?,
    otpExpiresAtMs: Long,
    otpAttempts: Int,
    lastOtpSentAtMs: Long,
    onSendOtp: (onDone: () -> Unit, onError: () -> Unit) -> Unit,
    onAttemptOtp: (String) -> RecoveryOtpResult,
    onSaveNewPassword: (String) -> Unit,
    onBackToLock: () -> Unit,
    modifier: Modifier = Modifier
) {
    var sending by remember { mutableStateOf(false) }
    var sendFailed by remember { mutableStateOf(false) }
    var otpInput by remember { mutableStateOf("") }
    var otpErrorRes by remember { mutableStateOf<org.jetbrains.compose.resources.StringResource?>(null) }
    var lastAutoSubmitted by remember { mutableStateOf("") }

    LaunchedEffect(stage) {
        sending = false
    }

    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordErrorRes by remember { mutableStateOf<org.jetbrains.compose.resources.StringResource?>(null) }

    fun submitOtp(code: String) {
        when (onAttemptOtp(code)) {
            RecoveryOtpResult.OK -> otpErrorRes = null
            RecoveryOtpResult.INVALID -> otpErrorRes = Res.string.vault_otp_invalid
            RecoveryOtpResult.EXPIRED -> otpErrorRes = Res.string.vault_otp_expired
            RecoveryOtpResult.TOO_MANY_ATTEMPTS -> otpErrorRes = Res.string.vault_otp_attempts_exceeded
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        VaultHeroBanner(
            title = stringResource(
                if (stage == VaultRecoveryStage.SET_NEW_PASSWORD) {
                    Res.string.vault_new_password_title
                } else {
                    Res.string.vault_otp_title
                }
            ),
            subtitle = stringResource(
                when (stage) {
                    VaultRecoveryStage.SEND_OTP -> Res.string.vault_otp_desc
                    VaultRecoveryStage.VERIFY_OTP -> Res.string.vault_otp_sent_desc
                    VaultRecoveryStage.SET_NEW_PASSWORD -> Res.string.vault_subtitle
                    VaultRecoveryStage.NONE -> Res.string.vault_otp_desc
                }
            )
        )

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (stage) {
                    VaultRecoveryStage.SEND_OTP -> {
                        if (sendFailed) {
                            Text(
                                text = stringResource(Res.string.vault_otp_send_failed),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        Button(
                            onClick = {
                                if (sending) return@Button
                                sending = true
                                sendFailed = false
                                otpInput = ""
                                otpErrorRes = null
                                lastAutoSubmitted = ""
                                onSendOtp(
                                    { sending = false },
                                    {
                                        sending = false
                                        sendFailed = true
                                    }
                                )
                            },
                            enabled = !sending,
                            shape = RoundedCornerShape(100),
                            contentPadding = PaddingValues(vertical = 14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (sending) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Spacer(Modifier.width(8.dp))
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Sms,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                            }
                            Text(
                                text = stringResource(Res.string.vault_otp_send_action),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        TextButton(
                            onClick = onBackToLock,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) { Text(stringResource(Res.string.common_back)) }
                    }

                    VaultRecoveryStage.VERIFY_OTP -> {
                        val length = 6
                        BasicTextField(
                            value = otpInput,
                            onValueChange = { raw ->
                                val cleaned = raw.filter(Char::isDigit).take(length)
                                otpInput = cleaned
                                otpErrorRes = null
                                if (cleaned.length < length) {
                                    lastAutoSubmitted = ""
                                } else if (cleaned.length == length && cleaned != lastAutoSubmitted) {
                                    lastAutoSubmitted = cleaned
                                    submitOtp(cleaned)
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            cursorBrush = SolidColor(Color.Transparent),
                            modifier = Modifier.fillMaxWidth(),
                            decorationBox = {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    for (i in 0 until length) {
                                        val ch = otpInput.getOrNull(i)
                                        val active = i == otpInput.length.coerceAtMost(length - 1)
                                        val borderColor = if (active) {
                                            TeleBakshoPalette.BrandBlue
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(54.dp)
                                                .border(
                                                    width = if (active) 2.dp else 1.dp,
                                                    color = borderColor,
                                                    shape = RoundedCornerShape(14.dp)
                                                )
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = ch?.toString() ?: "",
                                                    style = MaterialTheme.typography.titleLarge.copy(
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        )
                        otpErrorRes?.let { res ->
                            Text(
                                text = stringResource(res),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        Button(
                            onClick = { submitOtp(otpInput) },
                            enabled = otpInput.length == length && expectedOtp != null &&
                                System.currentTimeMillis() <= otpExpiresAtMs &&
                                otpAttempts < MAX_OTP_ATTEMPTS,
                            shape = RoundedCornerShape(100),
                            contentPadding = PaddingValues(vertical = 14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(Res.string.onboarding_verify),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        TextButton(
                            onClick = {
                                if (sending) return@TextButton
                                sending = true
                                sendFailed = false
                                otpInput = ""
                                otpErrorRes = null
                                lastAutoSubmitted = ""
                                onSendOtp(
                                    { sending = false },
                                    {
                                        sending = false
                                        sendFailed = true
                                    }
                                )
                            },
                            enabled = !sending && otpAttempts < MAX_OTP_ATTEMPTS &&
                                (System.currentTimeMillis() - lastOtpSentAtMs >= OTP_RESEND_COOLDOWN_MS),
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) { Text(stringResource(Res.string.onboarding_resend_code)) }
                    }

                    VaultRecoveryStage.SET_NEW_PASSWORD -> {
                        VaultPasswordField(
                            value = newPassword,
                            onValueChange = {
                                newPassword = it
                                passwordErrorRes = null
                            },
                            label = stringResource(Res.string.vault_password_label)
                        )
                        VaultPasswordField(
                            value = confirmPassword,
                            onValueChange = {
                                confirmPassword = it
                                passwordErrorRes = null
                            },
                            label = stringResource(Res.string.vault_confirm_password_label)
                        )
                        passwordErrorRes?.let { res ->
                            Text(
                                text = stringResource(res),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        Button(
                            onClick = {
                                when {
                                    newPassword.length < MIN_PASSWORD_LEN ->
                                        passwordErrorRes = Res.string.vault_password_too_short
                                    newPassword != confirmPassword ->
                                        passwordErrorRes = Res.string.vault_password_mismatch
                                    else -> onSaveNewPassword(newPassword)
                                }
                            },
                            shape = RoundedCornerShape(100),
                            contentPadding = PaddingValues(vertical = 14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(Res.string.vault_save_new_password),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }

                    VaultRecoveryStage.NONE -> Unit
                }
            }
        }
    }
}

@Composable
private fun VaultUnlockedContent(
    hiddenFolders: List<com.drdisagree.teledrive.domain.model.DriveFolder>,
    hiddenFiles: androidx.paging.compose.LazyPagingItems<com.drdisagree.teledrive.domain.model.DriveFile>,
    importing: Boolean,
    selectionMode: Boolean,
    selectedFileIds: Set<String>,
    onEnterSelection: () -> Unit,
    onClearSelection: () -> Unit,
    onToggleSelectFile: (String) -> Unit,
    onUnhideSelected: () -> Unit,
    onTrashSelected: () -> Unit,
    onAddSecretFiles: () -> Unit,
    onOpenFolder: (String) -> Unit,
    onOpenFile: (String) -> Unit,
    onUnhideFile: (String) -> Unit,
    onUnhideFolder: (String) -> Unit,
    onTrashFile: (String) -> Unit,
    onTrashFolder: (String) -> Unit,
    bottomPadding: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        if (selectionMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onClearSelection) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(Res.string.common_clear_selection)
                        )
                    }
                    Text(
                        text = stringResource(
                            Res.string.common_selection_count,
                            selectedFileIds.size
                        ),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        enabled = selectedFileIds.isNotEmpty(),
                        onClick = onUnhideSelected
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Visibility,
                            contentDescription = stringResource(Res.string.vault_unhide),
                            tint = if (selectedFileIds.isNotEmpty()) TeleBakshoPalette.BrandBlue
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        )
                    }
                    IconButton(
                        enabled = selectedFileIds.isNotEmpty(),
                        onClick = onTrashSelected
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = stringResource(Res.string.common_move_trash),
                            tint = if (selectedFileIds.isNotEmpty()) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        )
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(Res.string.vault_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                if (hiddenFiles.itemCount > 0) {
                    IconButton(onClick = onEnterSelection) {
                        Icon(
                            imageVector = Icons.Filled.Checklist,
                            contentDescription = stringResource(Res.string.common_select_items)
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(100),
                    color = TeleBakshoPalette.BrandBlue,
                    modifier = Modifier
                        .clip(RoundedCornerShape(100))
                        .clickable(enabled = !importing, role = Role.Button, onClick = onAddSecretFiles)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(Res.string.vault_add_secret_files),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }
        }

        if (importing) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = stringResource(Res.string.vault_importing),
                    style = MaterialTheme.typography.labelMedium,
                    color = TeleBakshoPalette.BrandBlue
                )
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
        }

        if (hiddenFiles.isInitialLoad && hiddenFolders.isEmpty()) {
            CollectionSkeleton(
                columns = 1,
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp)
            )
            return@Column
        }

        val total = hiddenFolders.size + hiddenFiles.itemCount
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = 6.dp,
                bottom = 28.dp + bottomPadding
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (total == 0) {
                item(key = "vault-empty") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 56.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(
                                0.85.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                            ),
                            modifier = Modifier.size(72.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Shield,
                                    contentDescription = null,
                                    tint = TeleBakshoPalette.BrandBlue,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                        Text(
                            text = stringResource(Res.string.vault_empty_title),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = stringResource(Res.string.vault_empty_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(
                    items = hiddenFolders,
                    key = { "vfolder:${it.id}" },
                    contentType = { "folder" }
                ) { folder ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(
                            0.85.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                FolderRow(
                                    folder = folder,
                                    showFavorite = false,
                                    onClick = { onOpenFolder(folder.id) }
                                )
                            }
                            IconButton(onClick = { onUnhideFolder(folder.id) }) {
                                Icon(
                                    imageVector = Icons.Filled.Visibility,
                                    contentDescription = stringResource(Res.string.vault_unhide),
                                    tint = TeleBakshoPalette.BrandBlue,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            IconButton(onClick = { onTrashFolder(folder.id) }) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = stringResource(Res.string.common_move_trash),
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }
                items(
                    count = hiddenFiles.itemCount,
                    key = hiddenFiles.itemKey { "vfile:${it.id}" },
                    contentType = { "file" }
                ) { index ->
                    val file = hiddenFiles[index] ?: return@items
                    val isSelected = file.id in selectedFileIds
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(
                            if (isSelected) 1.5.dp else 0.85.dp,
                            if (isSelected) TeleBakshoPalette.BrandBlue
                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                        )
                    ) {
                        FileListItem(
                            file = file,
                            selected = isSelected,
                            selectionMode = selectionMode,
                            onClick = {
                                if (selectionMode) onToggleSelectFile(file.id)
                                else onOpenFile(file.id)
                            },
                            onLongClick = { onToggleSelectFile(file.id) },
                            showFavorite = false,
                            status = if (!selectionMode) {
                                {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = { onUnhideFile(file.id) }) {
                                            Icon(
                                                imageVector = Icons.Filled.Visibility,
                                                contentDescription = stringResource(Res.string.vault_unhide),
                                                tint = TeleBakshoPalette.BrandBlue,
                                                modifier = Modifier.size(19.dp)
                                            )
                                        }
                                        IconButton(onClick = { onTrashFile(file.id) }) {
                                            Icon(
                                                imageVector = Icons.Filled.DeleteOutline,
                                                contentDescription = stringResource(Res.string.common_move_trash),
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(19.dp)
                                            )
                                        }
                                    }
                                }
                            } else null
                        )
                    }
                }
            }
        }
    }
}

private const val MIN_PASSWORD_LEN = 6
private const val OTP_TTL_MS = 5 * 60_000L
private const val OTP_RESEND_COOLDOWN_MS = 60_000L
private const val MAX_OTP_ATTEMPTS = 5

private fun vaultLockoutDurationMs(failedAttempts: Int): Long = when {
    failedAttempts < 5 -> 0L
    failedAttempts == 5 -> 30_000L
    failedAttempts == 6 -> 2 * 60_000L
    failedAttempts == 7 -> 5 * 60_000L
    else -> 15 * 60_000L
}
