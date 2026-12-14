package com.drdisagree.teledrive.presentation.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLocaleList
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.drdisagree.teledrive.core.permissions.AppPermission
import com.drdisagree.teledrive.core.permissions.PermissionChecker
import com.drdisagree.teledrive.core.telegram.CodeDeliveryChannel
import com.drdisagree.teledrive.domain.model.AppLanguage
import com.drdisagree.teledrive.domain.model.Country
import com.drdisagree.teledrive.domain.model.DriveChannel
import com.drdisagree.teledrive.presentation.common.UiText
import com.drdisagree.teledrive.presentation.common.resolve
import com.drdisagree.teledrive.presentation.components.ChannelAvatar
import com.drdisagree.teledrive.presentation.components.FocusRingHost
import com.drdisagree.teledrive.presentation.components.QrCode
import com.drdisagree.teledrive.presentation.components.dpadExit
import com.drdisagree.teledrive.presentation.platform.LocalPermissionRequester
import com.drdisagree.teledrive.presentation.platform.LocalPlatformCapabilities
import com.drdisagree.teledrive.presentation.platform.LocalSystemScreens
import com.drdisagree.teledrive.presentation.platform.LocalTelegramLinkOpener
import com.drdisagree.teledrive.presentation.theme.TeleBakshoPalette
import com.drdisagree.teledrive.resources.Res
import com.drdisagree.teledrive.resources.app_name
import com.drdisagree.teledrive.resources.backup
import com.drdisagree.teledrive.resources.common_try_again
import com.drdisagree.teledrive.resources.ic_launcher_monochrome
import com.drdisagree.teledrive.resources.onboarding_action_continue
import com.drdisagree.teledrive.resources.onboarding_allow_all_files
import com.drdisagree.teledrive.resources.onboarding_allow_media
import com.drdisagree.teledrive.resources.onboarding_api_access
import com.drdisagree.teledrive.resources.onboarding_api_hash
import com.drdisagree.teledrive.resources.onboarding_api_id
import com.drdisagree.teledrive.resources.onboarding_channel_files_in_channel
import com.drdisagree.teledrive.resources.onboarding_choose_api_dev_tools
import com.drdisagree.teledrive.resources.onboarding_choose_country
import com.drdisagree.teledrive.resources.onboarding_choose_drive
import com.drdisagree.teledrive.resources.onboarding_choose_what_back_change
import com.drdisagree.teledrive.resources.onboarding_code
import com.drdisagree.teledrive.resources.onboarding_code_sent
import com.drdisagree.teledrive.resources.onboarding_code_via_call
import com.drdisagree.teledrive.resources.onboarding_code_via_email
import com.drdisagree.teledrive.resources.onboarding_code_via_flash_call
import com.drdisagree.teledrive.resources.onboarding_code_via_fragment
import com.drdisagree.teledrive.resources.onboarding_code_via_missed_call
import com.drdisagree.teledrive.resources.onboarding_code_via_sms
import com.drdisagree.teledrive.resources.onboarding_code_via_sms_phrase
import com.drdisagree.teledrive.resources.onboarding_code_via_sms_word
import com.drdisagree.teledrive.resources.onboarding_code_via_telegram
import com.drdisagree.teledrive.resources.onboarding_continue
import com.drdisagree.teledrive.resources.onboarding_continue_guest
import com.drdisagree.teledrive.resources.onboarding_continue_without
import com.drdisagree.teledrive.resources.onboarding_copy_api_keys
import com.drdisagree.teledrive.resources.onboarding_country
import com.drdisagree.teledrive.resources.onboarding_drive_created_desc
import com.drdisagree.teledrive.resources.onboarding_drive_ready
import com.drdisagree.teledrive.resources.onboarding_email_code_title
import com.drdisagree.teledrive.resources.onboarding_email_continue
import com.drdisagree.teledrive.resources.onboarding_email_description
import com.drdisagree.teledrive.resources.onboarding_email_label
import com.drdisagree.teledrive.resources.onboarding_email_title
import com.drdisagree.teledrive.resources.onboarding_enter_code
import com.drdisagree.teledrive.resources.onboarding_enter_password
import com.drdisagree.teledrive.resources.onboarding_files_access_covers_documents
import com.drdisagree.teledrive.resources.onboarding_files_live_own_private
import com.drdisagree.teledrive.resources.onboarding_finish_setup
import com.drdisagree.teledrive.resources.onboarding_get_api_keys
import com.drdisagree.teledrive.resources.onboarding_get_started
import com.drdisagree.teledrive.resources.onboarding_got
import com.drdisagree.teledrive.resources.onboarding_include_country_code_like
import com.drdisagree.teledrive.resources.onboarding_looking_for_drives
import com.drdisagree.teledrive.resources.onboarding_my_telegram_org
import com.drdisagree.teledrive.resources.onboarding_no_country_match
import com.drdisagree.teledrive.resources.onboarding_no_drive_yet
import com.drdisagree.teledrive.resources.onboarding_number
import com.drdisagree.teledrive.resources.onboarding_one_time_setup_keys
import com.drdisagree.teledrive.resources.onboarding_open_dev_page
import com.drdisagree.teledrive.resources.onboarding_opening
import com.drdisagree.teledrive.resources.onboarding_password
import com.drdisagree.teledrive.resources.onboarding_password_hint_format
import com.drdisagree.teledrive.resources.onboarding_paste_code
import com.drdisagree.teledrive.resources.onboarding_phone_number
import com.drdisagree.teledrive.resources.onboarding_phone_number_telegram_account
import com.drdisagree.teledrive.resources.onboarding_pick_drive_desc
import com.drdisagree.teledrive.resources.onboarding_qr_code_description
import com.drdisagree.teledrive.resources.onboarding_qr_confirm_instead
import com.drdisagree.teledrive.resources.onboarding_qr_description
import com.drdisagree.teledrive.resources.onboarding_qr_open_failed
import com.drdisagree.teledrive.resources.onboarding_qr_open_telegram
import com.drdisagree.teledrive.resources.onboarding_qr_same_device_description
import com.drdisagree.teledrive.resources.onboarding_qr_scan_instead
import com.drdisagree.teledrive.resources.onboarding_qr_sign_in
import com.drdisagree.teledrive.resources.onboarding_qr_step_1
import com.drdisagree.teledrive.resources.onboarding_qr_step_2
import com.drdisagree.teledrive.resources.onboarding_qr_step_3
import com.drdisagree.teledrive.resources.onboarding_qr_title
import com.drdisagree.teledrive.resources.onboarding_qr_use_phone
import com.drdisagree.teledrive.resources.onboarding_qr_waiting
import com.drdisagree.teledrive.resources.onboarding_resend_code
import com.drdisagree.teledrive.resources.onboarding_search_country
import com.drdisagree.teledrive.resources.onboarding_section_behavior
import com.drdisagree.teledrive.resources.onboarding_section_folders
import com.drdisagree.teledrive.resources.onboarding_send_code
import com.drdisagree.teledrive.resources.onboarding_set_up_proxy
import com.drdisagree.teledrive.resources.onboarding_sign
import com.drdisagree.teledrive.resources.onboarding_sign_in_telegram
import com.drdisagree.teledrive.resources.onboarding_single_drive_desc
import com.drdisagree.teledrive.resources.onboarding_step
import com.drdisagree.teledrive.resources.onboarding_step_counter
import com.drdisagree.teledrive.resources.onboarding_storage_access
import com.drdisagree.teledrive.resources.onboarding_syncing_drive
import com.drdisagree.teledrive.resources.onboarding_teledrive_needs_media_files
import com.drdisagree.teledrive.resources.onboarding_telegram_blocked
import com.drdisagree.teledrive.resources.onboarding_toggle_auto_backup
import com.drdisagree.teledrive.resources.onboarding_toggle_camera
import com.drdisagree.teledrive.resources.onboarding_toggle_movies
import com.drdisagree.teledrive.resources.onboarding_toggle_pictures
import com.drdisagree.teledrive.resources.onboarding_toggle_wifi_only
import com.drdisagree.teledrive.resources.onboarding_trust_free
import com.drdisagree.teledrive.resources.onboarding_trust_private
import com.drdisagree.teledrive.resources.onboarding_trust_unlimited
import com.drdisagree.teledrive.resources.onboarding_two_step_verification
import com.drdisagree.teledrive.resources.onboarding_verify
import com.drdisagree.teledrive.resources.onboarding_where_i_get_these
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun OnboardingScreen(
    onOpenProxy: () -> Unit,
    onFinished: () -> Unit,
    viewModel: OnboardingViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    if (state.step == OnboardingStep.DONE) {
        onFinished()
        return
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = padding.calculateTopPadding())
                .imePadding()
        ) {
            Spacer(Modifier.height(20.dp))
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                StepHeader(
                    step = state.step,
                    includeApiCredentials = !state.skipApiCredentials,
                    onSelectLanguage = viewModel::setLanguage,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp)
                        .padding(horizontal = PAGE_PADDING)
                )
            }
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                val availableHeight = maxHeight
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .heightIn(min = availableHeight),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    AnimatedContent(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 520.dp),
                        contentAlignment = Alignment.Center,
                        targetState = state.step,
                        transitionSpec = {
                            val forward = targetState.ordinal >= initialState.ordinal
                            val spec = tween<IntOffset>(
                                durationMillis = STEP_SLIDE_MS,
                                easing = EmphasizedEasing
                            )
                            slideInHorizontally(spec) { width ->
                                if (forward) width else -width
                            }.togetherWith(
                                slideOutHorizontally(spec) { width ->
                                    if (forward) -width else width
                                }
                            ).using(SizeTransform(clip = true) { _, _ -> snap() })
                        },
                        label = stringResource(Res.string.onboarding_step)
                    ) { step ->
                        when (step) {
                            OnboardingStep.WELCOME -> WelcomeStep(
                                working = state.working,
                                error = state.error,
                                onContinue = viewModel::start,
                                onExploreGuest = viewModel::continueWithoutAccount
                            )
                            OnboardingStep.API_CREDENTIALS -> CredentialsStep(
                                working = state.working,
                                error = state.error,
                                onSubmit = viewModel::submitCredentials
                            )

                            OnboardingStep.EMAIL_ADDRESS -> EmailAddressStep(
                                working = state.working,
                                error = state.error,
                                onSubmit = viewModel::submitEmailAddress
                            )

                            OnboardingStep.EMAIL_CODE -> EmailCodeStep(
                                working = state.working,
                                error = state.error,
                                emailPattern = state.codePhoneNumber,
                                codeLength = state.codeLength,
                                onSubmit = viewModel::submitEmailCode
                            )

                            OnboardingStep.PHONE -> if (state.qrMode) {
                                QrStep(
                                    working = state.working,
                                    error = state.error,
                                    link = state.qrLink,
                                    onCancel = viewModel::cancelQrLogin
                                )
                            } else PhoneStep(
                                countries = state.countries,
                                selectedCountry = state.selectedCountry,
                                countryLoadState = state.countryLoadState,
                                rateLimitSeconds = state.rateLimitSeconds,
                                onLoadCountries = viewModel::loadCountries,
                                onSelectCountry = viewModel::selectCountry,
                                onUseQrCode = viewModel::startQrLogin,
                                onOpenProxy = onOpenProxy,
                                working = state.working,
                                error = state.error,
                                registrationRequired = state.registrationRequired,
                                onSubmit = viewModel::submitPhone
                            )

                            OnboardingStep.CODE -> CodeStep(
                                working = state.working,
                                error = state.error,
                                phoneNumber = state.codePhoneNumber,
                                channel = state.codeChannel,
                                codeLength = state.codeLength,
                                resendTimeoutSeconds = state.resendTimeoutSeconds,
                                onSubmit = viewModel::submitCode,
                                onResend = viewModel::resendCode,
                                onChangeNumber = viewModel::changePhoneNumber,
                                onUseQrCode = viewModel::switchToQrFromCode
                            )

                            OnboardingStep.PASSWORD -> PasswordStep(
                                working = state.working,
                                error = state.error,
                                hint = state.passwordHint,
                                onSubmit = viewModel::submitPassword
                            )

                            OnboardingStep.PERMISSIONS -> PermissionsStep(
                                working = state.working,
                                onResolved = viewModel::onPermissionsResolved
                            )

                            OnboardingStep.CHANNEL_SELECT -> ChannelSelectStep(
                                channels = state.channels,
                                selectedChatId = state.selectedChatId,
                                justCreated = state.channelCreated,
                                working = state.working,
                                error = state.error,
                                onSelect = viewModel::selectChannel,
                                onRetry = viewModel::retryDriveSetup,
                                onContinue = viewModel::confirmChannel
                            )

                            OnboardingStep.BACKUP_SETUP -> BackupSetupStep(
                                state = state,
                                onDcim = viewModel::setBackupDcim,
                                onPictures = viewModel::setBackupPictures,
                                onMovies = viewModel::setBackupMovies,
                                onAutoBackup = viewModel::setAutoBackup,
                                onWifiOnly = viewModel::setWifiOnly,
                                onFinish = viewModel::finishSetup,
                                finishing = state.finishing
                            )

                            OnboardingStep.DONE -> Unit
                        }
                    }
                    Spacer(Modifier.height(32.dp + padding.calculateBottomPadding()))
                }
            }
        }
    }
}

/** Shown only when the account holds more than one drive, before anything is indexed. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ChannelSelectStep(
    channels: List<DriveChannel>,
    selectedChatId: Long?,
    justCreated: Boolean,
    working: Boolean,
    error: UiText?,
    onSelect: (Long) -> Unit,
    onRetry: () -> Unit,
    onContinue: () -> Unit
) {
    OnboardingPage(
        icon = Icons.Filled.CloudQueue,
        title = when {
            channels.isEmpty() && error != null ->
                stringResource(Res.string.onboarding_no_drive_yet)

            justCreated -> stringResource(Res.string.onboarding_drive_ready)
            else -> stringResource(Res.string.onboarding_choose_drive)
        },
        description = when {
            channels.isEmpty() && error != null -> error.resolve()

            justCreated -> stringResource(Res.string.onboarding_drive_created_desc)

            channels.size > 1 -> stringResource(Res.string.onboarding_pick_drive_desc)

            else -> stringResource(Res.string.onboarding_single_drive_desc)
        }
    ) {
        channels.forEach { channel ->
            val selected = channel.chatId == selectedChatId
            val single = channels.size == 1
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .clip(MaterialTheme.shapes.extraLarge)
                    .background(
                        if (selected) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        }
                    )
                    .selectable(
                        selected = selected,
                        enabled = !single,
                        role = Role.RadioButton,
                        onClick = { onSelect(channel.chatId) }
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                if (single) {
                    ChannelAvatar(channel = channel, size = 40.dp)
                } else {
                    RadioButton(selected = selected, onClick = null)
                }
                Column(modifier = Modifier.padding(start = 12.dp)) {
                    Text(
                        text = channel.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(
                            Res.string.onboarding_channel_files_in_channel,
                            channel.remoteFileCount
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        if (channels.isEmpty()) {
            BigButton(
                label = stringResource(
                    if (working) Res.string.onboarding_looking_for_drives
                    else Res.string.common_try_again
                ),
                onClick = onRetry,
                enabled = !working
            )
            return@OnboardingPage
        }
        BigButton(
            label = stringResource(
                if (working) Res.string.onboarding_opening else Res.string.onboarding_continue
            ),
            onClick = onContinue,
            enabled = selectedChatId != null && !working,
            loading = working
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun StepHeader(
    step: OnboardingStep,
    includeApiCredentials: Boolean,
    onSelectLanguage: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    val capabilities = LocalPlatformCapabilities.current
    val counted = OnboardingStep.counted(
        includeApiCredentials = includeApiCredentials,
        includePermissions = capabilities.requiresPermissions,
        includeBackup = capabilities.supportsAutoBackup
    )
    val stepNumber = step.displayNumber(counted)
    val totalSteps = counted.size.coerceAtLeast(1)
    val isBangla = LocalLocaleList.current.firstOrNull()?.language == "bn"
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(TeleBakshoPalette.BrandBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = stringResource(Res.string.app_name),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Surface(
                shape = RoundedCornerShape(100),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(
                    0.75.dp,
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(
                        AppLanguage.ENGLISH to "EN",
                        AppLanguage.BANGLA to "বাংলা"
                    ).forEach { (lang, label) ->
                        val active = (lang == AppLanguage.BANGLA) == isBangla
                        Surface(
                            shape = RoundedCornerShape(100),
                            color = if (active) MaterialTheme.colorScheme.primary else Color.Transparent,
                            modifier = Modifier
                                .clip(RoundedCornerShape(100))
                                .clickable(role = Role.RadioButton) { onSelectLanguage(lang) }
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (active) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }
        if (step != OnboardingStep.WELCOME) {
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(Res.string.onboarding_step_counter, stepNumber, totalSteps),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.width(4.dp))
                for (i in 1..totalSteps) {
                    val active = i <= stepNumber
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(RoundedCornerShape(100))
                            .background(
                                if (active) TeleBakshoPalette.BrandBlue
                                else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingPage(
    icon: ImageVector? = null,
    iconPainter: Painter? = null,
    title: String,
    description: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = PAGE_PADDING, vertical = PAGE_VERTICAL_PADDING)
    ) {
        HeroShape(icon = icon, iconPainter = iconPainter)
        Spacer(Modifier.height(24.dp))
        StepTitle(title = title, description = description)
        Spacer(Modifier.height(28.dp))
        content()
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun HeroShape(icon: ImageVector?, iconPainter: Painter?) {
    Box(
        modifier = Modifier
            .size(96.dp)
            .clip(MaterialShapes.Cookie9Sided.toShape())
            .background(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = MaterialShapes.Cookie9Sided.toShape()
            ),
        contentAlignment = Alignment.Center
    ) {
        when {
            iconPainter != null -> Icon(
                painter = iconPainter,
                contentDescription = null,
                modifier = Modifier.size(128.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )

            icon != null -> Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(44.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun StepTitle(title: String, description: String) {
    Column(
        modifier = Modifier
            .semantics(mergeDescendants = true) { heading() }
            .focusable(enabled = !LocalPlatformCapabilities.current.usesRemoteControl)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.displaySmallEmphasized,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WelcomeStep(
    working: Boolean,
    error: UiText?,
    onContinue: () -> Unit,
    onExploreGuest: () -> Unit
) {
    val heroBackground = Brush.linearGradient(
        listOf(TeleBakshoPalette.HeroBlack, TeleBakshoPalette.DeepNavy)
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = PAGE_PADDING, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(heroBackground)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 28.dp, y = (-28).dp)
                    .size(144.dp)
                    .clip(CircleShape)
                    .background(TeleBakshoPalette.BrandBlue),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .offset(x = (-10).dp, y = 10.dp)
                        .size(30.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.14f),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.CloudDone,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Text(
                    text = stringResource(Res.string.app_name),
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = 32.sp
                    ),
                    color = Color.White
                )
                Text(
                    text = stringResource(Res.string.onboarding_files_live_own_private),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.8f)
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        Res.string.onboarding_trust_free,
                        Res.string.onboarding_trust_private,
                        Res.string.onboarding_trust_unlimited
                    ).forEach { pillRes ->
                        Surface(
                            shape = RoundedCornerShape(100),
                            color = Color.White.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = stringResource(pillRes),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        error?.let {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = it.resolve(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            BigButton(
                label = stringResource(Res.string.onboarding_sign_in_telegram),
                onClick = onContinue,
                enabled = !working,
                loading = working
            )
            OutlinedButton(
                onClick = onExploreGuest,
                enabled = !working,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(100),
                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)
                )
            ) {
                Text(
                    text = stringResource(Res.string.onboarding_continue_guest),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CredentialsStep(
    working: Boolean,
    error: UiText?,
    onSubmit: (String, String) -> Unit
) {
    var apiId by rememberSaveable { mutableStateOf("") }
    var apiHash by rememberSaveable { mutableStateOf("") }
    var showGuide by rememberSaveable { mutableStateOf(false) }

    OnboardingPage(
        icon = Icons.Filled.Key,
        title = stringResource(Res.string.onboarding_api_access),
        description = stringResource(Res.string.onboarding_one_time_setup_keys)
    ) {
        FilledTonalButton(
            onClick = { showGuide = true },
            shapes = ButtonDefaults.shapes()
        ) {
            Icon(
                Icons.AutoMirrored.Filled.HelpOutline,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.size(8.dp))
            Text(stringResource(Res.string.onboarding_where_i_get_these))
        }
        Spacer(Modifier.height(20.dp))
        OnboardingField(
            value = apiId,
            onChange = { apiId = it },
            label = stringResource(Res.string.onboarding_api_id),
            keyboardType = KeyboardType.Number,
            enabled = !working
        )
        Spacer(Modifier.height(12.dp))
        OnboardingField(
            value = apiHash,
            onChange = { apiHash = it },
            label = stringResource(Res.string.onboarding_api_hash),
            enabled = !working
        )
        ErrorAndAction(
            working = working,
            error = error,
            actionLabel = stringResource(Res.string.onboarding_action_continue),
            enabled = apiId.isNotBlank() && apiHash.isNotBlank(),
            onAction = { onSubmit(apiId, apiHash) }
        )
    }

    if (showGuide) {
        ApiGuideDialog(onDismiss = { showGuide = false })
    }
}

/**
 * Offered where users with a blocked network first stall, not in a screen they cannot reach yet.
 */
@Composable
private fun BlockedNetworkCard(onOpenProxy: () -> Unit) {
    val shape = MaterialTheme.shapes.extraLarge
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(role = Role.Button, onClick = onOpenProxy)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.VpnKey,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(Res.string.onboarding_telegram_blocked),
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(Res.string.onboarding_set_up_proxy),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ApiGuideDialog(onDismiss: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.onboarding_get_api_keys)) },
        text = {
            FocusRingHost {
                Column {
                    InstructionCard(number = 1) {
                        Column {
                            Text(
                                stringResource(Res.string.onboarding_open_dev_page),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(Modifier.height(10.dp))
                            FilledTonalButton(
                                onClick = { uriHandler.openUri("https://my.telegram.org") },
                                shapes = ButtonDefaults.shapes()
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.size(8.dp))
                                Text(stringResource(Res.string.onboarding_my_telegram_org))
                            }
                        }
                    }
                    InstructionCard(number = 2) {
                        Text(
                            stringResource(Res.string.onboarding_choose_api_dev_tools),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    InstructionCard(number = 3) {
                        Text(
                            stringResource(Res.string.onboarding_copy_api_keys),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        },
        confirmButton = {
            FocusRingHost {
                Button(
                    onClick = onDismiss,
                    shapes = ButtonDefaults.shapes()
                ) { Text(stringResource(Res.string.onboarding_got)) }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun InstructionCard(number: Int, content: @Composable () -> Unit) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .semantics(mergeDescendants = true) {}
            .focusable(enabled = !LocalPlatformCapabilities.current.usesRemoteControl)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primary,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = number.toString(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
            Spacer(Modifier.size(14.dp))
            Box(modifier = Modifier.weight(1f)) { content() }
        }
    }
}

@Composable
private fun QrStep(
    working: Boolean,
    error: UiText?,
    link: String?,
    onCancel: () -> Unit
) {
    var openFailed by remember { mutableStateOf(false) }

    // The QR payload is a tg: link, so Telegram on this device can confirm directly.
    val telegramLinkOpener = LocalTelegramLinkOpener.current
    val canConfirmHere = telegramLinkOpener.canOpenTelegram
    // One route at a time: both at once reads like two required steps.
    var scanning by rememberSaveable(canConfirmHere) { mutableStateOf(!canConfirmHere) }

    OnboardingPage(
        icon = Icons.Filled.QrCode2,
        title = stringResource(Res.string.onboarding_qr_title),
        description = if (scanning) {
            stringResource(Res.string.onboarding_qr_description)
        } else {
            stringResource(Res.string.onboarding_qr_same_device_description)
        }
    ) {
        if (scanning) {
            Surface(
                color = QR_SURFACE,
                shape = MaterialTheme.shapes.extraLarge,
                modifier = Modifier
                    .widthIn(max = 260.dp)
                    .fillMaxWidth(QR_WIDTH_FRACTION)
                    .align(Alignment.CenterHorizontally)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(QR_PADDING)) {
                    if (link == null) {
                        CircularProgressIndicator(modifier = Modifier.padding(QR_PADDING))
                    } else {
                        QrCode(
                            content = link,
                            contentDescription = stringResource(
                                Res.string.onboarding_qr_code_description
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            QrInstruction(1, stringResource(Res.string.onboarding_qr_step_1))
            QrInstruction(2, stringResource(Res.string.onboarding_qr_step_2))
            QrInstruction(3, stringResource(Res.string.onboarding_qr_step_3))
        } else {
            BigButton(
                label = stringResource(Res.string.onboarding_qr_open_telegram),
                enabled = !working && link != null,
                onClick = {
                    openFailed = link == null || !telegramLinkOpener.open(link)
                }
            )
            if (openFailed) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = stringResource(Res.string.onboarding_qr_open_failed),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        if (error != null) {
            Text(
                text = error.resolve(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
            Spacer(Modifier.height(8.dp))
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(SPINNER_SIZE),
                    strokeWidth = SPINNER_STROKE
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = stringResource(Res.string.onboarding_qr_waiting),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(8.dp))
        }

        if (canConfirmHere) {
            TextButton(
                onClick = { scanning = !scanning },
                enabled = !working,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(
                    stringResource(
                        if (scanning) {
                            Res.string.onboarding_qr_confirm_instead
                        } else {
                            Res.string.onboarding_qr_scan_instead
                        }
                    )
                )
            }
        }
        TextButton(
            onClick = onCancel,
            enabled = !working,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) { Text(stringResource(Res.string.onboarding_qr_use_phone)) }
    }
}

@Composable
private fun QrInstruction(number: Int, text: String) {
    Row(
        modifier = Modifier.padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = CircleShape,
            modifier = Modifier.size(QR_STEP_BADGE)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "$number",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
        Spacer(Modifier.width(14.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PhoneStep(
    working: Boolean,
    error: UiText?,
    registrationRequired: Boolean,
    countries: List<Country>,
    selectedCountry: Country?,
    countryLoadState: CountryLoadState,
    rateLimitSeconds: Int,
    onLoadCountries: () -> Unit,
    onSelectCountry: (Country) -> Unit,
    onUseQrCode: () -> Unit,
    onOpenProxy: () -> Unit,
    onSubmit: (String) -> Unit
) {
    var national by rememberSaveable { mutableStateOf("") }
    var picking by rememberSaveable { mutableStateOf(false) }
    var typedBeforeCountries by rememberSaveable { mutableStateOf(false) }
    var remainingWait by remember(rateLimitSeconds) { mutableIntStateOf(rateLimitSeconds) }
    val manual = countryLoadState == CountryLoadState.FAILED || typedBeforeCountries
    val callingCode = if (manual) "" else selectedCountry?.callingCode.orEmpty()

    LaunchedEffect(Unit) { onLoadCountries() }
    LaunchedEffect(rateLimitSeconds) {
        remainingWait = rateLimitSeconds
        while (remainingWait > 0) {
            delay(1_000L)
            remainingWait--
        }
    }

    OnboardingPage(
        icon = Icons.Filled.PhoneAndroid,
        title = stringResource(Res.string.onboarding_number),
        description = stringResource(Res.string.onboarding_phone_number_telegram_account)
    ) {
        if (manual) {
            OnboardingField(
                value = national,
                onChange = { entry ->
                    national = entry.filter { it.isDigit() }
                },
                label = stringResource(Res.string.onboarding_phone_number),
                supportingText = stringResource(Res.string.onboarding_include_country_code_like),
                keyboardType = KeyboardType.Phone,
                enabled = !working,
                prefix = "+"
            )
        } else {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                shadowElevation = 2.dp,
                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val countryLabel = when {
                        selectedCountry != null -> "${selectedCountry.flag} +${selectedCountry.callingCode}"
                        countryLoadState == CountryLoadState.LOADING -> "…"
                        else -> "+"
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(
                                enabled = !working && countries.isNotEmpty(),
                                role = Role.DropdownList
                            ) { picking = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = countryLabel,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Filled.ArrowDropDown,
                                contentDescription = stringResource(Res.string.onboarding_country),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (national.isEmpty()) {
                            Text(
                                text = stringResource(Res.string.onboarding_phone_number),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = national,
                            onValueChange = { entry ->
                                if (countryLoadState == CountryLoadState.LOADING) typedBeforeCountries = true
                                national = entry.filter { it.isDigit() }
                            },
                            enabled = !working,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            cursorBrush = SolidColor(TeleBakshoPalette.BrandBlue),
                            modifier = Modifier.fillMaxWidth().dpadExit()
                        )
                    }
                }
            }
        }
        val submitLabel = if (remainingWait > 0) {
            "${stringResource(Res.string.onboarding_send_code)} (${remainingWait}s)"
        } else {
            stringResource(Res.string.onboarding_send_code)
        }
        ErrorAndAction(
            working = working,
            error = error,
            actionLabel = submitLabel,
            enabled = national.isNotBlank() && !registrationRequired && remainingWait <= 0,
            onAction = {
                val normalized = OnboardingViewModel.normalizePhoneNumber(callingCode, national)
                onSubmit(normalized)
            }
        )
        if (remainingWait > 0) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Tip: Sign in instantly with QR code below — no SMS wait needed.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = onUseQrCode,
            enabled = !working,
            shape = RoundedCornerShape(100),
            border = BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.QrCode2,
                contentDescription = null,
                modifier = Modifier.size(QR_BUTTON_ICON)
            )
            Spacer(Modifier.width(8.dp))
            Text(stringResource(Res.string.onboarding_qr_sign_in))
        }
        Spacer(Modifier.height(12.dp))
        BlockedNetworkCard(onOpenProxy = onOpenProxy)
    }

    if (picking) {
        CountryPickerSheet(
            countries = countries,
            onDismiss = { picking = false },
            onSelect = { country ->
                onSelectCountry(country)
                picking = false
            }
        )
    }
}

@Composable
private fun CountryField(
    country: Country?,
    loading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val fieldLabel = stringResource(Res.string.onboarding_country)
    val fieldDescription = country?.name?.let { "$fieldLabel, $it" } ?: fieldLabel
    Box {
        OutlinedTextField(
            value = country?.name.orEmpty(),
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(stringResource(Res.string.onboarding_country)) },
            trailingIcon = {
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(SPINNER_SIZE),
                        strokeWidth = SPINNER_STROKE
                    )
                } else {
                    Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .focusProperties { canFocus = false }
                .clearAndSetSemantics {}.dpadExit()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(OutlinedTextFieldDefaults.shape)
                .clickable(enabled = enabled, role = Role.DropdownList, onClick = onClick)
                .semantics { contentDescription = fieldDescription }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CountryPickerSheet(
    countries: List<Country>,
    onDismiss: () -> Unit,
    onSelect: (Country) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    val matches = remember(countries, query) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            countries
        } else {
            countries.filter { country ->
                country.name.contains(trimmed, ignoreCase = true) ||
                        country.callingCode.contains(trimmed) ||
                        country.isoCode.equals(trimmed, ignoreCase = true)
            }
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        FocusRingHost {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = stringResource(Res.string.onboarding_choose_country),
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(Modifier.height(12.dp))
                OnboardingField(
                    value = query,
                    onChange = { query = it },
                    label = stringResource(Res.string.onboarding_search_country)
                )
                Spacer(Modifier.height(12.dp))
                if (matches.isEmpty()) {
                    Text(
                        text = stringResource(Res.string.onboarding_no_country_match),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                }
                LazyColumn(modifier = Modifier.fillMaxWidth()) {
                    items(matches, key = { "${it.isoCode}_${it.callingCode}" }) { country ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.large)
                                .clickable(role = Role.Button) { onSelect(country) }
                                .padding(horizontal = 8.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = country.flag, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.width(14.dp))
                            Text(
                                text = country.name,
                                style = MaterialTheme.typography.bodyLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = "+${country.callingCode}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}


@Composable
private fun codeDeliveryText(channel: CodeDeliveryChannel, target: String): String =
    when (channel) {
        CodeDeliveryChannel.TELEGRAM_APP -> stringResource(Res.string.onboarding_code_via_telegram)
        CodeDeliveryChannel.SMS -> stringResource(Res.string.onboarding_code_via_sms, target)
        CodeDeliveryChannel.SMS_WORD -> stringResource(
            Res.string.onboarding_code_via_sms_word,
            target
        )

        CodeDeliveryChannel.SMS_PHRASE ->
            stringResource(Res.string.onboarding_code_via_sms_phrase, target)

        CodeDeliveryChannel.CALL -> stringResource(Res.string.onboarding_code_via_call, target)
        CodeDeliveryChannel.FLASH_CALL ->
            stringResource(Res.string.onboarding_code_via_flash_call, target)

        CodeDeliveryChannel.MISSED_CALL ->
            stringResource(Res.string.onboarding_code_via_missed_call, target)

        CodeDeliveryChannel.FRAGMENT -> stringResource(
            Res.string.onboarding_code_via_fragment,
            target
        )

        CodeDeliveryChannel.FIREBASE -> stringResource(Res.string.onboarding_code_via_sms, target)
        CodeDeliveryChannel.EMAIL -> stringResource(Res.string.onboarding_code_via_email, target)
        CodeDeliveryChannel.OTHER -> stringResource(Res.string.onboarding_code_sent)
    }

@Composable
private fun EmailAddressStep(
    working: Boolean,
    error: UiText?,
    onSubmit: (String) -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }
    OnboardingPage(
        icon = Icons.Filled.Email,
        title = stringResource(Res.string.onboarding_email_title),
        description = stringResource(Res.string.onboarding_email_description)
    ) {
        OnboardingField(
            value = email,
            onChange = { email = it },
            label = stringResource(Res.string.onboarding_email_label),
            keyboardType = KeyboardType.Email,
            enabled = !working
        )
        ErrorAndAction(
            working = working,
            error = error,
            actionLabel = stringResource(Res.string.onboarding_email_continue),
            enabled = email.isNotBlank(),
            onAction = { onSubmit(email) }
        )
    }
}

@Suppress("DEPRECATION")
@Composable
private fun OtpPinInput(
    code: String,
    length: Int,
    enabled: Boolean,
    onCodeChange: (String) -> Unit,
    onAutoSubmit: (String) -> Unit
) {
    var lastAutoSubmitted by remember(length) { mutableStateOf("") }
    val clipboardManager = LocalClipboardManager.current

    fun handleInput(raw: String) {
        val cleaned = raw.filter(Char::isDigit).take(length)
        onCodeChange(cleaned)
        if (cleaned.length < length) {
            lastAutoSubmitted = ""
        } else if (cleaned.length == length && cleaned != lastAutoSubmitted && enabled) {
            lastAutoSubmitted = cleaned
            onAutoSubmit(cleaned)
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        BasicTextField(
            value = code,
            onValueChange = ::handleInput,
            enabled = enabled,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            cursorBrush = SolidColor(Color.Transparent),
            modifier = Modifier.fillMaxWidth().dpadExit(),
            decorationBox = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (index in 0 until length) {
                        val char = code.getOrNull(index)
                        val isActive = enabled && index == code.length.coerceAtMost(length - 1)
                        val borderColor = when {
                            isActive -> TeleBakshoPalette.BrandBlue
                            char != null -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            shadowElevation = if (isActive) 3.dp else 1.dp,
                            modifier = Modifier
                                .weight(1f)
                                .height(60.dp)
                                .border(
                                    width = if (isActive) 2.dp else 1.dp,
                                    color = borderColor,
                                    shape = RoundedCornerShape(16.dp)
                                )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = char?.toString() ?: "",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(
                enabled = enabled,
                onClick = {
                    val clip = clipboardManager.getText()?.text.orEmpty()
                    val digits = clip.filter(Char::isDigit)
                    if (digits.isNotEmpty()) handleInput(digits)
                }
            ) {
                Icon(
                    imageVector = Icons.Filled.ContentPaste,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(stringResource(Res.string.onboarding_paste_code))
            }
        }
    }
}

@Composable
private fun EmailCodeStep(
    working: Boolean,
    error: UiText?,
    emailPattern: String,
    codeLength: Int?,
    onSubmit: (String) -> Unit
) {
    var code by rememberSaveable { mutableStateOf("") }
    val boxCount = (codeLength ?: 6).coerceIn(4, 6)
    OnboardingPage(
        icon = Icons.Filled.Email,
        title = stringResource(Res.string.onboarding_email_code_title),
        description = codeDeliveryText(CodeDeliveryChannel.EMAIL, emailPattern)
    ) {
        OtpPinInput(
            code = code,
            length = boxCount,
            enabled = !working,
            onCodeChange = { code = it },
            onAutoSubmit = onSubmit
        )
        ErrorAndAction(
            working = working,
            error = error,
            actionLabel = stringResource(Res.string.onboarding_verify),
            enabled = code.isNotBlank(),
            onAction = { onSubmit(code) }
        )
    }
}

@Composable
private fun CodeStep(
    working: Boolean,
    error: UiText?,
    phoneNumber: String,
    channel: CodeDeliveryChannel,
    codeLength: Int?,
    resendTimeoutSeconds: Int,
    onSubmit: (String) -> Unit,
    onResend: () -> Unit,
    onChangeNumber: () -> Unit,
    onUseQrCode: () -> Unit
) {
    var code by rememberSaveable { mutableStateOf("") }
    var resendRemaining by remember(resendTimeoutSeconds, phoneNumber) {
        mutableIntStateOf(resendTimeoutSeconds.coerceAtLeast(0))
    }
    LaunchedEffect(resendTimeoutSeconds, phoneNumber) {
        resendRemaining = resendTimeoutSeconds.coerceAtLeast(0)
        while (resendRemaining > 0) {
            delay(1_000L)
            resendRemaining--
        }
    }
    val boxCount = (codeLength ?: 5).coerceIn(4, 6)
    OnboardingPage(
        icon = Icons.Filled.Sms,
        title = stringResource(Res.string.onboarding_enter_code),
        description = codeDeliveryText(channel, phoneNumber)
    ) {
        if (channel == CodeDeliveryChannel.TELEGRAM_APP) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Open your Telegram app on your phone and check the official \"Telegram\" chat for the login code (it is usually sent inside Telegram, not SMS).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
        }
        OtpPinInput(
            code = code,
            length = boxCount,
            enabled = !working,
            onCodeChange = { code = it },
            onAutoSubmit = onSubmit
        )
        ErrorAndAction(
            working = working,
            error = error,
            actionLabel = stringResource(Res.string.onboarding_verify),
            enabled = code.isNotBlank(),
            onAction = { onSubmit(code) }
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = onResend,
                enabled = !working && resendRemaining <= 0
            ) {
                Text(
                    if (resendRemaining > 0) {
                        "${stringResource(Res.string.onboarding_resend_code)} (${resendRemaining}s)"
                    } else {
                        stringResource(Res.string.onboarding_resend_code)
                    }
                )
            }
            TextButton(
                onClick = onChangeNumber,
                enabled = !working
            ) {
                Text("Change number")
            }
        }
        OutlinedButton(
            onClick = onUseQrCode,
            enabled = !working,
            shape = RoundedCornerShape(100),
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.QrCode2,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(stringResource(Res.string.onboarding_qr_sign_in))
        }
    }
}

@Composable
private fun PasswordStep(
    working: Boolean,
    error: UiText?,
    hint: String?,
    onSubmit: (String) -> Unit
) {
    var password by rememberSaveable { mutableStateOf("") }
    var visible by rememberSaveable { mutableStateOf(false) }
    OnboardingPage(
        icon = Icons.Filled.Lock,
        title = stringResource(Res.string.onboarding_two_step_verification),
        description = hint?.let { stringResource(Res.string.onboarding_password_hint_format, it) }
            ?: stringResource(Res.string.onboarding_enter_password)
    ) {
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            enabled = !working,
            label = { Text(stringResource(Res.string.onboarding_password)) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            visualTransformation = if (visible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            trailingIcon = {
                androidx.compose.material3.IconButton(onClick = { visible = !visible }) {
                    Icon(
                        imageVector = if (visible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = null
                    )
                }
            },
            modifier = Modifier.fillMaxWidth().dpadExit()
        )
        ErrorAndAction(
            working = working,
            error = error,
            actionLabel = stringResource(Res.string.onboarding_sign),
            enabled = password.isNotEmpty(),
            onAction = { onSubmit(password) }
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PermissionsStep(working: Boolean, onResolved: () -> Unit) {
    var mediaRequested by rememberSaveable { mutableStateOf(false) }
    val mediaPermissions = listOf(
        AppPermission.MEDIA_IMAGES,
        AppPermission.MEDIA_VIDEO,
        AppPermission.NOTIFICATIONS
    )
    val permissionChecker = koinInject<PermissionChecker>()
    val permissionRequester = LocalPermissionRequester.current
    val systemScreens = LocalSystemScreens.current

    fun mediaAccess(): Boolean = mediaPermissions.all { permissionChecker.isGranted(it) }

    var mediaGranted by remember { mutableStateOf(mediaAccess()) }

    var allFilesGranted by remember { mutableStateOf(permissionChecker.hasAllFilesAccess()) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                mediaGranted = mediaAccess()
                allFilesGranted = permissionChecker.hasAllFilesAccess()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    OnboardingPage(
        icon = Icons.Filled.Photo,
        title = stringResource(Res.string.onboarding_storage_access),
        description = stringResource(Res.string.onboarding_teledrive_needs_media_files)
    ) {
        val askForMedia = !mediaGranted && !mediaRequested
        BigButton(
            label = when {
                working -> stringResource(Res.string.onboarding_looking_for_drives)
                askForMedia -> stringResource(Res.string.onboarding_allow_media)
                !allFilesGranted -> stringResource(Res.string.onboarding_allow_all_files)
                else -> stringResource(Res.string.onboarding_continue)
            },
            enabled = !working,
            loading = working,
            onClick = {
                when {
                    askForMedia -> permissionRequester.request(mediaPermissions) { mediaRequested = true }
                    !allFilesGranted -> systemScreens.openAllFilesAccess()
                    else -> onResolved()
                }
            }
        )
        if ((mediaRequested || mediaGranted) && !allFilesGranted) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(Res.string.onboarding_files_access_covers_documents),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            OutlinedButton(
                onClick = onResolved,
                shapes = ButtonDefaults.shapes(),
                enabled = !working,
                modifier = Modifier.fillMaxWidth()
            ) { Text(stringResource(Res.string.onboarding_continue_without)) }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun BackupSetupStep(
    state: OnboardingUiState,
    onDcim: (Boolean) -> Unit,
    onPictures: (Boolean) -> Unit,
    onMovies: (Boolean) -> Unit,
    onAutoBackup: (Boolean) -> Unit,
    onWifiOnly: (Boolean) -> Unit,
    onFinish: () -> Unit,
    finishing: Boolean
) {
    OnboardingPage(
        icon = Icons.Filled.CloudDone,
        title = stringResource(Res.string.backup),
        description = stringResource(Res.string.onboarding_choose_what_back_change)
    ) {
        SectionLabel(stringResource(Res.string.onboarding_section_folders))
        if (state.cameraFolderAvailable) {
            ToggleCard(stringResource(Res.string.onboarding_toggle_camera), state.backupDcim, onDcim)
        }
        ToggleCard(
            stringResource(Res.string.onboarding_toggle_pictures),
            state.backupPictures,
            onPictures
        )
        ToggleCard(stringResource(Res.string.onboarding_toggle_movies), state.backupMovies, onMovies)
        Spacer(Modifier.height(16.dp))
        SectionLabel(stringResource(Res.string.onboarding_section_behavior))
        ToggleCard(
            stringResource(Res.string.onboarding_toggle_auto_backup),
            state.autoBackupEnabled,
            onAutoBackup
        )
        if (state.backupConditionsAvailable) {
            ToggleCard(
                stringResource(Res.string.onboarding_toggle_wifi_only),
                state.wifiOnly,
                onWifiOnly
            )
        }
        Spacer(Modifier.height(32.dp))
        BigButton(
            label = if (finishing) {
                stringResource(Res.string.onboarding_syncing_drive)
            } else {
                stringResource(Res.string.onboarding_finish_setup)
            },
            onClick = onFinish,
            enabled = !finishing,
            loading = finishing
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .padding(start = 4.dp, bottom = 6.dp)
            .semantics { heading() }
    )
}

@Composable
private fun ToggleCard(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = if (checked) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier
                    .weight(1f)
                    .clearAndSetSemantics {}
            )
            Spacer(Modifier.width(16.dp))
            Switch(
                checked = checked,
                onCheckedChange = onChange,
                modifier = Modifier.semantics { contentDescription = label }
            )
        }
    }
}

@Composable
private fun OnboardingField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    supportingText: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    password: Boolean = false,
    enabled: Boolean = true,
    prefix: String? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        enabled = enabled,
        label = { Text(label) },
        shape = RoundedCornerShape(16.dp),
        prefix = prefix?.let {
            {
                Text(text = it, modifier = Modifier.padding(end = PREFIX_GAP))
            }
        },
        supportingText = supportingText?.let { { Text(it) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = if (password) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
        },
        modifier = Modifier.fillMaxWidth().dpadExit()
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun BigButton(
    label: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    loading: Boolean = false
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(100),
        enabled = enabled,
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 15.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        if (loading) {
            LoadingIndicator(
                color = LocalContentColor.current,
                modifier = Modifier.size(26.dp)
            )
            Spacer(Modifier.size(10.dp))
        }
        Text(label, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun ErrorAndAction(
    working: Boolean,
    error: UiText?,
    actionLabel: String,
    enabled: Boolean,
    onAction: () -> Unit
) {
    Column {
        error?.let {
            Spacer(Modifier.height(14.dp))
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = it.resolve(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
        }
        Spacer(Modifier.height(28.dp))
        BigButton(
            label = actionLabel,
            onClick = onAction,
            enabled = enabled && !working,
            loading = working
        )
    }
}

private val EmphasizedEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
private const val STEP_SLIDE_MS = 420

private val PAGE_PADDING = 28.dp
private val PAGE_VERTICAL_PADDING = 24.dp

private val PREFIX_GAP = 4.dp
private val SPINNER_SIZE = 20.dp
private val SPINNER_STROKE = 2.dp

// Scanners expect dark modules on light.
private val QR_SURFACE = Color.White
private const val QR_WIDTH_FRACTION = 0.8f
private val QR_PADDING = 16.dp
private val QR_STEP_BADGE = 28.dp
private val QR_BUTTON_ICON = 18.dp
private const val TELEGRAM_PROBE_URI = "tg://login"
