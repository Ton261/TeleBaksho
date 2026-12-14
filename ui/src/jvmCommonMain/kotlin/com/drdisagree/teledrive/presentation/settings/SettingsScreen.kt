package com.drdisagree.teledrive.presentation.settings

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Update
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import com.drdisagree.teledrive.core.telegram.TelegramConnectionState
import com.drdisagree.teledrive.domain.model.AppLanguage
import com.drdisagree.teledrive.domain.model.AppStyle
import com.drdisagree.teledrive.domain.model.AppTheme
import com.drdisagree.teledrive.presentation.collection.CollectionType
import com.drdisagree.teledrive.presentation.common.CollectSnackbarMessages
import com.drdisagree.teledrive.presentation.components.LocalAvailableUpdate
import com.drdisagree.teledrive.presentation.components.ResponsiveScreenContainer
import com.drdisagree.teledrive.presentation.components.TeleBakshoTopBar
import com.drdisagree.teledrive.presentation.components.UpdateDialog
import com.drdisagree.teledrive.presentation.navigation.LocalBottomBarInset
import com.drdisagree.teledrive.presentation.platform.LocalAppVersion
import com.drdisagree.teledrive.presentation.platform.LocalPlatformCapabilities
import com.drdisagree.teledrive.presentation.platform.LocalUrlOpener
import com.drdisagree.teledrive.presentation.theme.TeleBakshoPalette
import com.drdisagree.teledrive.resources.Res
import com.drdisagree.teledrive.resources.about_check_updates
import com.drdisagree.teledrive.resources.about_check_updates_summary
import com.drdisagree.teledrive.resources.about_checking
import com.drdisagree.teledrive.resources.about_section_updates
import com.drdisagree.teledrive.resources.about_update_now
import com.drdisagree.teledrive.resources.about_update_ready
import com.drdisagree.teledrive.resources.about_version
import com.drdisagree.teledrive.resources.collection_hidden_title
import com.drdisagree.teledrive.resources.collection_offline_title
import com.drdisagree.teledrive.resources.common_back
import com.drdisagree.teledrive.resources.common_storage_channels
import com.drdisagree.teledrive.resources.dashboard_telegram_chats_title
import com.drdisagree.teledrive.resources.home_transfer_history
import com.drdisagree.teledrive.resources.more_appearance_subtitle
import com.drdisagree.teledrive.resources.more_interface_label
import com.drdisagree.teledrive.resources.more_library_title
import com.drdisagree.teledrive.resources.more_paper_desc
import com.drdisagree.teledrive.resources.more_settings_subtitle
import com.drdisagree.teledrive.resources.more_silver_desc
import com.drdisagree.teledrive.resources.music_title
import com.drdisagree.teledrive.resources.onboarding_sign
import com.drdisagree.teledrive.resources.people_title
import com.drdisagree.teledrive.resources.settings
import com.drdisagree.teledrive.resources.share_links_title
import com.drdisagree.teledrive.resources.settings_language
import com.drdisagree.teledrive.resources.settings_section_appearance_title
import com.drdisagree.teledrive.resources.settings_state_connected
import com.drdisagree.teledrive.resources.settings_state_connecting
import com.drdisagree.teledrive.resources.settings_state_syncing
import com.drdisagree.teledrive.resources.settings_state_waiting_network
import com.drdisagree.teledrive.resources.settings_telegram_account
import com.drdisagree.teledrive.resources.style_paper
import com.drdisagree.teledrive.resources.style_silver_glass
import com.drdisagree.teledrive.resources.theme_dark
import com.drdisagree.teledrive.resources.theme_light
import com.drdisagree.teledrive.resources.theme_system
import com.drdisagree.teledrive.resources.tools_title
import com.drdisagree.teledrive.resources.trash
import com.drdisagree.teledrive.resources.vault_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: (() -> Unit)?,
    onOpenSection: (SettingsSectionType) -> Unit,
    onOpenChannels: () -> Unit = {},
    onOpenSignIn: () -> Unit = {},
    onOpenTelegramChats: () -> Unit = {},
    onOpenCollection: (CollectionType) -> Unit = {},
    onOpenTransfers: () -> Unit = {},
    onOpenTrash: () -> Unit = {},
    onOpenTools: () -> Unit = {},
    onOpenMusic: () -> Unit = {},
    onOpenPeople: () -> Unit = {},
    onOpenShareLinks: () -> Unit = {},
    viewModel: SettingsViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val updateState by viewModel.updateState.collectAsStateWithLifecycle()
    val availableUpdate = LocalAvailableUpdate.current
    val urlOpener = LocalUrlOpener.current
    val currentVersion = LocalAppVersion.current
    val snackbarHostState = remember { SnackbarHostState() }
    val prefs = state.preferences
    val capabilities = LocalPlatformCapabilities.current
    val hiddenSections = buildSet {
        if (!capabilities.supportsAutoBackup) add(SettingsSectionType.BACKUP)
        if (!capabilities.requiresPermissions) add(SettingsSectionType.PERMISSIONS)
    }

    CollectSnackbarMessages(viewModel.messages, snackbarHostState)

    val displayName = state.user?.let {
        listOf(it.firstName, it.lastName).filter(String::isNotBlank).joinToString(" ")
    } ?: stringResource(Res.string.settings_telegram_account)
    val avatarLetter = displayName.firstOrNull()?.toString() ?: "T"

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            if (onBack != null) {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    ),
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(Res.string.common_back)
                            )
                        }
                    },
                    title = {
                        Text(
                            text = stringResource(Res.string.settings),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold)
                        )
                    }
                )
            } else {
                TeleBakshoTopBar(
                    avatarLetter = avatarLetter,
                    onAvatarClick = onOpenChannels
                )
            }
        }
    ) { padding ->
        ResponsiveScreenContainer(maxWidth = 920.dp) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = padding.calculateTopPadding() + 4.dp,
                bottom = 28.dp + LocalBottomBarInset.current
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "title") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(Res.string.settings),
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 30.sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(Res.string.more_settings_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 1. Account & Drives Card (matching Telefy's clean top account card)
            item(key = "account-card", contentType = "card") {
                MoreCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(TeleBakshoPalette.DeepNavy),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = avatarLetter.uppercase(),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = displayName,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = buildString {
                                    state.user?.phoneNumber?.let { append("+$it · ") }
                                    append(
                                        when (state.connection) {
                                            TelegramConnectionState.READY ->
                                                stringResource(Res.string.settings_state_connected)
                                            TelegramConnectionState.UPDATING ->
                                                stringResource(Res.string.settings_state_syncing)
                                            TelegramConnectionState.CONNECTING ->
                                                stringResource(Res.string.settings_state_connecting)
                                            TelegramConnectionState.WAITING_FOR_NETWORK ->
                                                stringResource(Res.string.settings_state_waiting_network)
                                        }
                                    )
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(100),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(100))
                            .clickable(
                                role = Role.Button,
                                onClick = if (state.user == null) onOpenSignIn else onOpenChannels
                            )
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(
                                    if (state.user == null) Res.string.onboarding_sign
                                    else Res.string.common_storage_channels
                                ),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }

            // 1.5 Dedicated App Updates Card (always visible with 1-tap Update Now / Check)
            item(key = "updates-card", contentType = "card") {
                val checking = updateState is UpdateState.Checking
                val detectedRelease = (updateState as? UpdateState.Available)?.release
                    ?: availableUpdate.release
                val hasUpdate = detectedRelease != null
                MoreCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (hasUpdate) TeleBakshoPalette.Cobalt
                                    else MaterialTheme.colorScheme.primaryContainer
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Update,
                                contentDescription = null,
                                tint = if (hasUpdate) Color.White
                                else MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = stringResource(Res.string.about_section_updates),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Surface(
                                    shape = RoundedCornerShape(100),
                                    color = if (hasUpdate) TeleBakshoPalette.Cobalt.copy(alpha = 0.14f)
                                    else MaterialTheme.colorScheme.surfaceContainerHigh
                                ) {
                                    Text(
                                        text = if (detectedRelease != null) "v${detectedRelease.version}"
                                        else stringResource(Res.string.about_version, currentVersion),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (hasUpdate) TeleBakshoPalette.Cobalt
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Text(
                                text = when {
                                    checking -> stringResource(Res.string.about_checking)
                                    detectedRelease != null -> stringResource(
                                        Res.string.about_update_ready,
                                        detectedRelease.version
                                    )
                                    else -> stringResource(Res.string.about_check_updates_summary)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (hasUpdate) TeleBakshoPalette.Cobalt
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(100),
                        color = if (hasUpdate) TeleBakshoPalette.Cobalt
                        else MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(100))
                            .clickable(
                                enabled = !checking,
                                role = Role.Button,
                                onClick = {
                                    if (availableUpdate.release != null && updateState !is UpdateState.Available) {
                                        availableUpdate.onOpen()
                                    } else {
                                        viewModel.checkForUpdates()
                                    }
                                }
                            )
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (checking) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = if (hasUpdate) Color.White else MaterialTheme.colorScheme.primary
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Update,
                                    contentDescription = null,
                                    tint = if (hasUpdate) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = when {
                                    checking -> stringResource(Res.string.about_checking)
                                    hasUpdate -> stringResource(Res.string.about_update_now)
                                    else -> stringResource(Res.string.about_check_updates)
                                },
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (hasUpdate) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // 2. Visual Appearance Card (System/Light/Dark + Paper vs Silver Glass + Language)
            item(key = "appearance-card", contentType = "card") {
                MoreCard {
                    Text(
                        text = stringResource(Res.string.settings_section_appearance_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(Res.string.more_appearance_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(14.dp))

                    // 3-way theme mode pills
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemeModePill(
                            icon = Icons.Filled.Computer,
                            label = stringResource(Res.string.theme_system),
                            selected = prefs.theme == AppTheme.SYSTEM,
                            onClick = { viewModel.update { it.copy(theme = AppTheme.SYSTEM) } },
                            modifier = Modifier.weight(1f)
                        )
                        ThemeModePill(
                            icon = Icons.Filled.LightMode,
                            label = stringResource(Res.string.theme_light),
                            selected = prefs.theme == AppTheme.LIGHT,
                            onClick = { viewModel.update { it.copy(theme = AppTheme.LIGHT) } },
                            modifier = Modifier.weight(1f)
                        )
                        ThemeModePill(
                            icon = Icons.Filled.DarkMode,
                            label = stringResource(Res.string.theme_dark),
                            selected = prefs.theme == AppTheme.DARK,
                            onClick = { viewModel.update { it.copy(theme = AppTheme.DARK) } },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = stringResource(Res.string.more_interface_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))

                    // Visual mini-preview cards: Paper vs Silver Glass (both 100% Free!)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        InterfaceStylePreviewCard(
                            title = stringResource(Res.string.style_paper),
                            subtitle = stringResource(Res.string.more_paper_desc),
                            isSilverGlass = false,
                            selected = prefs.appStyle == AppStyle.PAPER,
                            onClick = {
                                viewModel.update {
                                    it.copy(appStyle = AppStyle.PAPER, dynamicColor = false)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        InterfaceStylePreviewCard(
                            title = stringResource(Res.string.style_silver_glass),
                            subtitle = stringResource(Res.string.more_silver_desc),
                            isSilverGlass = true,
                            selected = prefs.appStyle == AppStyle.SILVER_GLASS,
                            onClick = {
                                viewModel.update {
                                    it.copy(appStyle = AppStyle.SILVER_GLASS, dynamicColor = false)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = stringResource(Res.string.settings_language),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LanguageQuickPill(
                            label = "English",
                            selected = prefs.language == AppLanguage.ENGLISH,
                            onClick = { viewModel.update { it.copy(language = AppLanguage.ENGLISH) } },
                            modifier = Modifier.weight(1f)
                        )
                        LanguageQuickPill(
                            label = "বাংলা",
                            selected = prefs.language == AppLanguage.BANGLA,
                            onClick = { viewModel.update { it.copy(language = AppLanguage.BANGLA) } },
                            modifier = Modifier.weight(1f)
                        )
                        LanguageQuickPill(
                            label = "Auto",
                            selected = prefs.language == AppLanguage.SYSTEM,
                            onClick = { viewModel.update { it.copy(language = AppLanguage.SYSTEM) } },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 3. Library Quick-Access Card (matching Telefy's Library Card)
            item(key = "library-card", contentType = "card") {
                MoreCard(padding = 0.dp) {
                    Text(
                        text = stringResource(Res.string.more_library_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 8.dp)
                    )
                    LibraryRow(
                        icon = Icons.Filled.Build,
                        title = stringResource(Res.string.tools_title),
                        onClick = onOpenTools
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )
                    LibraryRow(
                        icon = Icons.Filled.MusicNote,
                        title = stringResource(Res.string.music_title),
                        onClick = onOpenMusic
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )
                    LibraryRow(
                        icon = Icons.Filled.Face,
                        title = stringResource(Res.string.people_title),
                        onClick = onOpenPeople
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )
                    LibraryRow(
                        icon = Icons.Filled.Link,
                        title = stringResource(Res.string.share_links_title),
                        onClick = onOpenShareLinks
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )
                    LibraryRow(
                        icon = Icons.Filled.Forum,
                        title = stringResource(Res.string.dashboard_telegram_chats_title),
                        onClick = onOpenTelegramChats
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )
                    LibraryRow(
                        icon = Icons.Filled.CloudOff,
                        title = stringResource(Res.string.collection_offline_title),
                        onClick = { onOpenCollection(CollectionType.AVAILABLE_OFFLINE) }
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )
                    LibraryRow(
                        icon = Icons.Filled.Lock,
                        title = stringResource(Res.string.vault_title),
                        onClick = { onOpenCollection(CollectionType.HIDDEN) }
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )
                    LibraryRow(
                        icon = Icons.Filled.SwapVert,
                        title = stringResource(Res.string.home_transfer_history),
                        onClick = onOpenTransfers
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )
                    LibraryRow(
                        icon = Icons.Filled.Delete,
                        title = stringResource(Res.string.trash),
                        onClick = onOpenTrash
                    )
                    Spacer(Modifier.height(6.dp))
                }
            }

            // 4. All Full Settings Sections Card
            item(key = "all-settings-card", contentType = "card") {
                MoreCard(padding = 0.dp) {
                    val visibleSections = SettingsSectionType.entries.filterNot { it in hiddenSections }
                    visibleSections.forEachIndexed { idx, section ->
                        SectionRow(section = section, onClick = { onOpenSection(section) })
                        if (idx < visibleSections.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 18.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }
        }
        }
    }

    (updateState as? UpdateState.Available)?.let { available ->
        UpdateDialog(
            currentVersion = currentVersion,
            onOpenUrl = urlOpener::open,
            release = available.release,
            onDismiss = viewModel::dismissUpdate
        )
    }
}

@Composable
private fun MoreCard(
    padding: androidx.compose.ui.unit.Dp = 18.dp,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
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
                .padding(padding),
            content = content
        )
    }
}

@Composable
private fun ThemeModePill(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(role = Role.RadioButton, onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun InterfaceStylePreviewCard(
    title: String,
    subtitle: String,
    isSilverGlass: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.6f))
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Mini UI preview window matching Telefy's visual selector
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    if (isSilverGlass) {
                        Brush.linearGradient(
                            listOf(Color(0xFFE7EEF7), Color(0xFFC9D5E6), Color(0xFFA9B7CB))
                        )
                    } else {
                        Brush.linearGradient(listOf(Color(0xFFF6F5F0), Color(0xFFECEAE3)))
                    }
                )
                .padding(7.dp)
        ) {
            // Left mini card
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(42.dp)
                    .height(38.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(Color.White.copy(alpha = if (isSilverGlass) 0.85f else 1f))
                    .padding(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF0B0B0D))
                )
            }
            if (isSilverGlass) {
                // Right graphite dark-glass mini card
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .width(54.dp)
                        .height(38.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF1A222E))
                )
            } else {
                // Top-right cobalt accent dot
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(TeleBakshoPalette.BrandBlue)
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun LanguageQuickPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(100),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier
            .clip(RoundedCornerShape(100))
            .clickable(role = Role.RadioButton, onClick = onClick)
    ) {
        Box(
            modifier = Modifier.padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun LibraryRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 13.dp),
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
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun SectionRow(section: SettingsSectionType, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = section.icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(section.titleRes),
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)
            )
            Text(
                text = stringResource(section.subtitleRes),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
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
