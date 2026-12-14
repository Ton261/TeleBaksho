package com.drdisagree.teledrive.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Update
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import com.drdisagree.teledrive.resources.Res
import com.drdisagree.teledrive.resources.about_update_now
import com.drdisagree.teledrive.resources.about_update_title
import com.drdisagree.teledrive.resources.home_library_photos
import com.drdisagree.teledrive.resources.home_library_title
import com.drdisagree.teledrive.resources.home_transfer_history
import com.drdisagree.teledrive.resources.music_title
import com.drdisagree.teledrive.resources.nav_starred
import com.drdisagree.teledrive.resources.people_title
import com.drdisagree.teledrive.resources.settings
import com.drdisagree.teledrive.resources.share_links_title
import com.drdisagree.teledrive.resources.trash
import com.drdisagree.teledrive.resources.vault_title
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLocaleList
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.drdisagree.teledrive.core.common.NotificationDestinations
import com.drdisagree.teledrive.core.files.PendingShare
import com.drdisagree.teledrive.core.update.AppRelease
import com.drdisagree.teledrive.domain.model.AppLanguage
import com.drdisagree.teledrive.domain.model.AppStyle
import com.drdisagree.teledrive.domain.model.AppTheme
import com.drdisagree.teledrive.presentation.applock.LockScreen
import com.drdisagree.teledrive.presentation.components.AvailableUpdateController
import com.drdisagree.teledrive.presentation.components.LocalAvailableUpdate
import com.drdisagree.teledrive.presentation.components.LocalCompactLayout
import com.drdisagree.teledrive.presentation.components.LocalCurrentUser
import com.drdisagree.teledrive.presentation.components.LocalFolderColors
import com.drdisagree.teledrive.presentation.components.SessionBrokenDialog
import com.drdisagree.teledrive.presentation.components.DamagedUploadsDialog
import com.drdisagree.teledrive.presentation.components.TeleBakshoBrandLogo
import com.drdisagree.teledrive.presentation.components.TelegramOwnerAvatar
import com.drdisagree.teledrive.presentation.components.UpdateDialog
import com.drdisagree.teledrive.presentation.components.enterFromSideOnly
import com.drdisagree.teledrive.presentation.navigation.AppNavHost
import com.drdisagree.teledrive.presentation.navigation.BottomBarHeight
import com.drdisagree.teledrive.presentation.navigation.LocalBottomBarHeight
import com.drdisagree.teledrive.presentation.navigation.Route
import com.drdisagree.teledrive.presentation.navigation.TopLevelDestination
import com.drdisagree.teledrive.presentation.platform.LocalAppVersion
import com.drdisagree.teledrive.presentation.platform.LocalUrlOpener
import com.drdisagree.teledrive.presentation.theme.LocalAppStyle
import com.drdisagree.teledrive.presentation.theme.TeleBakshoPalette
import com.drdisagree.teledrive.presentation.theme.TeleDriveTheme
import com.drdisagree.teledrive.presentation.theme.systemDarkTheme
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withTimeoutOrNull
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import com.drdisagree.teledrive.presentation.common.platformConfiguration
import com.drdisagree.teledrive.presentation.navigation.isReadyForNavigation

@Composable
fun TeleDriveApp(
    pendingShare: PendingShare,
    notificationDestination: String? = null,
    onDestinationHandled: () -> Unit = {},
    viewModel: AppViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> viewModel.onAppStopped()
                Lifecycle.Event.ON_START -> viewModel.onAppStarted()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val darkTheme = when (state.theme) {
        AppTheme.LIGHT -> false
        AppTheme.DARK -> true
        AppTheme.SYSTEM -> systemDarkTheme()
    }

    val pendingUpdate by viewModel.pendingUpdate.collectAsStateWithLifecycle()
    val availableUpdate by viewModel.availableUpdate.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val sessionBroken by viewModel.sessionBroken.collectAsStateWithLifecycle()
    val sessionRevoked by viewModel.sessionRevoked.collectAsStateWithLifecycle()
    val damagedUploadNames by viewModel.damagedUploadNames.collectAsStateWithLifecycle()
    val urlOpener = LocalUrlOpener.current

    val systemLocaleList = LocalLocaleList.current
    val targetLocaleList = remember(state.language, systemLocaleList) {
        when (state.language) {
            AppLanguage.BANGLA -> LocaleList(Locale("bn"))
            AppLanguage.SYSTEM -> systemLocaleList
            AppLanguage.ENGLISH -> LocaleList(Locale("en"))
            AppLanguage.RUSSIAN -> LocaleList(Locale("ru"))
            AppLanguage.PORTUGUESE_BR -> LocaleList(Locale("pt-BR"))
            AppLanguage.CHINESE_SIMPLIFIED -> LocaleList(Locale("zh-CN"))
            AppLanguage.SPANISH -> LocaleList(Locale("es"))
            AppLanguage.INDONESIAN -> LocaleList(Locale("id"))
            AppLanguage.ITALIAN -> LocaleList(Locale("it"))
        }
    }

    val systemDefault = remember { java.util.Locale.getDefault() }
    val configuration = platformConfiguration()
    remember(state.language, configuration) {
        java.util.Locale.setDefault(
            when (state.language) {
                AppLanguage.BANGLA -> java.util.Locale.forLanguageTag("bn")
                AppLanguage.SYSTEM -> systemDefault
                AppLanguage.ENGLISH -> java.util.Locale.forLanguageTag("en")
                AppLanguage.RUSSIAN -> java.util.Locale.forLanguageTag("ru")
                AppLanguage.PORTUGUESE_BR -> java.util.Locale.forLanguageTag("pt-BR")
                AppLanguage.CHINESE_SIMPLIFIED -> java.util.Locale.forLanguageTag("zh-CN")
                AppLanguage.SPANISH -> java.util.Locale.forLanguageTag("es")
                AppLanguage.INDONESIAN -> java.util.Locale.forLanguageTag("id")
                AppLanguage.ITALIAN -> java.util.Locale.forLanguageTag("it")
            }
        )
        true
    }

    TeleDriveTheme(
        darkTheme = darkTheme,
        dynamicColor = state.dynamicColor,
        appStyle = state.appStyle
    ) {
        CompositionLocalProvider(
            (LocalLocaleList as ProvidableCompositionLocal<LocaleList>) provides targetLocaleList,
            LocalCompactLayout provides state.compactLayout,
            LocalFolderColors provides state.folderColors,
            LocalCurrentUser provides currentUser,
            LocalAvailableUpdate provides AvailableUpdateController(
                release = availableUpdate,
                onOpen = viewModel::showAvailableUpdate
            )
        ) {
            when {
                state.loading -> Box(
                    Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                )
                state.locked -> LockScreen(onUnlocked = viewModel::unlock)
                else -> MainScaffold(
                    pendingShare = pendingShare,
                    onboardingComplete = state.onboardingComplete,
                    notificationDestination = notificationDestination,
                    onDestinationHandled = onDestinationHandled,
                    onUpdateRequested = { viewModel.checkForUpdate(force = true) },
                    availableUpdate = availableUpdate,
                    showMobileUpdateBanner = availableUpdate != null && pendingUpdate == null,
                    onOpenUpdate = viewModel::showAvailableUpdate,
                    driveMissing = viewModel.driveMissing
                )
            }
            if (sessionBroken || sessionRevoked) {
                SessionBrokenDialog(
                    revoked = sessionRevoked && !sessionBroken,
                    onSignInAgain = viewModel::resetSession
                )
            }
            if (damagedUploadNames.isNotEmpty() && !state.loading && !state.locked) {
                DamagedUploadsDialog(
                    fileNames = damagedUploadNames,
                    onDismiss = viewModel::dismissDamagedUploads
                )
            }
            pendingUpdate?.takeIf { !state.loading && !state.locked }?.let { release ->
                UpdateDialog(
                    currentVersion = LocalAppVersion.current,
                    onOpenUrl = urlOpener::open,
                    release = release,
                    onDismiss = viewModel::dismissUpdate
                )
            }
        }
    }
}

@Composable
private fun MainScaffold(
    pendingShare: PendingShare,
    onboardingComplete: Boolean,
    notificationDestination: String?,
    onDestinationHandled: () -> Unit,
    onUpdateRequested: () -> Unit,
    availableUpdate: AppRelease?,
    showMobileUpdateBanner: Boolean,
    onOpenUpdate: () -> Unit,
    driveMissing: Flow<Unit>
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val containerWidthDp = with(LocalDensity.current) {
        LocalWindowInfo.current.containerSize.width.toDp()
    }
    val useExpandedSidebar = containerWidthDp >= 920.dp
    val useRail = containerWidthDp >= 600.dp
    val isTopLevel = TopLevelDestination.entries.any { destination ->
        currentDestination.belongsTo(destination, useRail)
    }
    val showDesktopChrome = useRail && onboardingComplete &&
        currentDestination?.hasRoute(Route.Onboarding::class) != true &&
        currentDestination?.hasRoute(Route.Preview::class) != true

    val keyboardShortcutModifier = Modifier.onPreviewKeyEvent { event ->
        if (event.type == KeyEventType.KeyDown && event.isCtrlPressed && onboardingComplete) {
            when (event.key) {
                Key.One -> { navigateTopLevel(navController, TopLevelDestination.HOME); true }
                Key.Two -> { navigateTopLevel(navController, TopLevelDestination.LOCAL_FILES); true }
                Key.Three -> { navigateTopLevel(navController, TopLevelDestination.CLOUD); true }
                Key.Four, Key.K, Key.F -> { navigateTopLevel(navController, TopLevelDestination.SEARCH); true }
                Key.Five -> { navigateTopLevel(navController, TopLevelDestination.TOOLS); true }
                Key.Comma -> { navController.navigate(Route.Settings) { launchSingleTop = true }; true }
                else -> false
            }
        } else {
            false
        }
    }

    val startDestination: Route = if (onboardingComplete) Route.Home else Route.Onboarding

    LaunchedEffect(Unit) {
        driveMissing.collect {
            val graphReady = withTimeoutOrNull(NAV_READY_TIMEOUT_MS.milliseconds) {
                while (navController.currentBackStackEntry == null) delay(NAV_READY_POLL_MS.milliseconds)
                true
            } == true
            if (graphReady) navController.navigate(Route.Channels)
        }
    }

    LaunchedEffect(onboardingComplete) {
        if (onboardingComplete) return@LaunchedEffect
        val graphReady = withTimeoutOrNull(NAV_READY_TIMEOUT_MS.milliseconds) {
            while (navController.currentBackStackEntry == null) delay(NAV_READY_POLL_MS.milliseconds)
            true
        } == true
        if (!graphReady) return@LaunchedEffect
        if (navController.currentDestination?.hasRoute(Route.Onboarding::class) == true) {
            return@LaunchedEffect
        }
        navController.navigate(Route.Onboarding) { popUpTo(0) { inclusive = true } }
    }

    LaunchedEffect(notificationDestination, onboardingComplete) {
        val target = notificationDestination ?: return@LaunchedEffect
        if (!onboardingComplete) return@LaunchedEffect

        val graphReady = withTimeoutOrNull(NAV_READY_TIMEOUT_MS.milliseconds) {
            while (navController.currentBackStackEntry == null) delay(NAV_READY_POLL_MS.milliseconds)
            true
        } == true
        if (!graphReady) return@LaunchedEffect

        when (target) {
            NotificationDestinations.TRANSFERS -> navController.navigate(Route.Transfers)
            NotificationDestinations.FILES -> navController.navigate(Route.Files())
            NotificationDestinations.NOTE -> navController.navigate(
                Route.NoteEditor(sharedText = pendingShare.text.value)
            )

            NotificationDestinations.UPDATE -> onUpdateRequested()

            else -> Unit
        }
        onDestinationHandled()
    }

    if (showDesktopChrome) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .then(keyboardShortcutModifier)
        ) {
            if (useExpandedSidebar) {
                DesktopNavigationSidebar(
                    currentDestination = currentDestination,
                    availableUpdate = availableUpdate,
                    onOpenUpdate = onOpenUpdate,
                    onNavigateTopLevel = { destination ->
                        if (currentDestination?.hasRoute(destination.route::class) != true) {
                            navigateTopLevel(navController, destination)
                        }
                    },
                    onNavigateRoute = { route ->
                        navController.navigate(route) { launchSingleTop = true }
                    }
                )
            } else {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    modifier = Modifier.enterFromSideOnly()
                ) {
                    Spacer(Modifier.height(10.dp))
                    TopLevelDestination.entries.forEach { destination ->
                        val selected = currentDestination.belongsTo(destination, useRail)
                        NavigationRailItem(
                            selected = selected,
                            onClick = {
                                if (currentDestination?.hasRoute(destination.route::class) != true) {
                                    navigateTopLevel(navController, destination)
                                }
                            },
                            icon = {
                                Icon(
                                    if (selected) destination.selectedIcon else destination.icon,
                                    contentDescription = stringResource(destination.labelRes)
                                )
                            },
                            label = { Text(stringResource(destination.labelRes)) }
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    if (availableUpdate != null) {
                        NavigationRailItem(
                            selected = false,
                            onClick = onOpenUpdate,
                            icon = {
                                Icon(
                                    Icons.Filled.Update,
                                    contentDescription = stringResource(Res.string.about_update_now),
                                    tint = TeleBakshoPalette.Cobalt
                                )
                            },
                            label = {
                                Text(
                                    text = stringResource(Res.string.about_update_now),
                                    color = TeleBakshoPalette.Cobalt,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        )
                    }
                    NavigationRailItem(
                        selected = currentDestination?.hasRoute(Route.Settings::class) == true,
                        onClick = { navController.navigate(Route.Settings) { launchSingleTop = true } },
                        icon = {
                            Icon(
                                Icons.Filled.Settings,
                                contentDescription = stringResource(Res.string.settings)
                            )
                        },
                        label = { Text(stringResource(Res.string.settings)) }
                    )
                    Spacer(Modifier.height(10.dp))
                }
            }
            VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
            AppNavHost(
                navController = navController,
                startDestination = startDestination,
                modifier = Modifier
                    .fillMaxSize()
                    .consumeWindowInsets(WindowInsets.systemBars.only(WindowInsetsSides.Start)),
                verticalTabMotion = true
            )
        }
    } else {
        val showBannerNow = showMobileUpdateBanner &&
            availableUpdate != null &&
            onboardingComplete &&
            currentDestination?.hasRoute(Route.Preview::class) != true
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .then(keyboardShortcutModifier)
        ) {
            AnimatedVisibility(visible = showBannerNow) {
                availableUpdate?.let { release ->
                    UpdateAvailableBanner(
                        release = release,
                        onUpdateNow = onOpenUpdate
                    )
                }
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                CompositionLocalProvider(
                    LocalBottomBarHeight provides BottomBarHeight
                ) {
                    AppNavHost(
                        navController = navController,
                        startDestination = startDestination,
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (showBannerNow) {
                                    Modifier.consumeWindowInsets(WindowInsets.statusBars)
                                } else {
                                    Modifier
                                }
                            )
                    )
                }
                var navSlots by remember { mutableStateOf(emptyMap<Int, DpRect>()) }
                val topLevelIndex = TopLevelDestination.entries.indexOfFirst { destination ->
                    currentDestination.belongsTo(destination, useRail)
                }
                var selectedNavIndex by remember { mutableIntStateOf(0) }
                LaunchedEffect(topLevelIndex) {
                    if (topLevelIndex >= 0) selectedNavIndex = topLevelIndex
                }
                androidx.compose.animation.AnimatedVisibility(
                    visible = isTopLevel,
                    enter = slideInVertically(barSlideSpec()) { height -> height } +
                            fadeIn(tween(BAR_SLIDE_MS)),
                    exit = slideOutVertically(barSlideSpec()) { height -> height } +
                            fadeOut(tween(BAR_SLIDE_MS)),
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(96.dp)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.Transparent,
                                            MaterialTheme.colorScheme.background.copy(alpha = 0.88f),
                                            MaterialTheme.colorScheme.background
                                        )
                                    )
                                )
                        )
                        FloatingNavigationBar(
                            selectedIndex = selectedNavIndex,
                            onNavigate = { navigateTopLevel(navController, it) },
                            slots = navSlots,
                            onSlotMeasured = { index, slot ->
                                if (navSlots[index] != slot) navSlots = navSlots + (index to slot)
                            }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Telefy-grade 5-tab floating pill bottom navigation bar:
 * Home · Files (Device Storage) · [Center Telegram Cloud with online dot] · Search · Tools.
 * Active tab expands smoothly into a Jet-Black capsule showing icon + label; inactive tabs stay icon-only.
 */
@Composable
private fun FloatingNavigationBar(
    selectedIndex: Int,
    onNavigate: (TopLevelDestination) -> Unit,
    slots: Map<Int, DpRect>,
    onSlotMeasured: (Int, DpRect) -> Unit
) {
    val entries = TopLevelDestination.entries
    val appStyle = LocalAppStyle.current
    val haptic = LocalHapticFeedback.current
    val navBorder = when (appStyle) {
        AppStyle.SILVER_GLASS -> BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f)
        )
        AppStyle.PAPER -> BorderStroke(
            0.9.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.78f)
        )
        AppStyle.MATERIAL_YOU -> BorderStroke(
            0.85.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
        )
    }
    val navContainerColor = when (appStyle) {
        AppStyle.SILVER_GLASS -> MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.97f)
        AppStyle.PAPER -> MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.98f)
        AppStyle.MATERIAL_YOU -> MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.98f)
    }

    Surface(
        shape = RoundedCornerShape(BAR_CORNER),
        color = navContainerColor,
        border = navBorder,
        tonalElevation = 0.dp,
        shadowElevation = 2.dp,
        modifier = Modifier
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = BAR_MARGIN, vertical = BAR_MARGIN)
    ) {
        Row(
            modifier = Modifier
                .height(BAR_HEIGHT)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            entries.forEachIndexed { index, destination ->
                NavigationPillItem(
                    destination = destination,
                    selected = index == selectedIndex,
                    navSurfaceColor = navContainerColor,
                    onClick = {
                        if (index != selectedIndex) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onNavigate(destination)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun NavigationPillItem(
    destination: TopLevelDestination,
    selected: Boolean,
    navSurfaceColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isLightSurface = MaterialTheme.colorScheme.background.red > 0.5f
    val activeBg = if (isLightSurface) TeleBakshoPalette.JetBlack else Color(0xFFF4F1EA)
    val activeFg = if (isLightSurface) Color.White else TeleBakshoPalette.JetBlack
    val inactiveFg = if (destination.isCenterAction) {
        if (isLightSurface) TeleBakshoPalette.JetBlack else Color.White
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    val containerColor by animateColorAsState(
        targetValue = if (selected) activeBg else Color.Transparent,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "navBgColor"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) activeFg else inactiveFg,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "navItemColor"
    )

    if (destination.isCenterAction) {
        Box(
            modifier = modifier
                .height(44.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(containerColor)
                .selectable(selected = selected, role = Role.Tab, onClick = onClick)
                .padding(horizontal = if (selected) 16.dp else 13.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = destination.selectedIcon,
                        contentDescription = stringResource(destination.labelRes),
                        tint = contentColor,
                        modifier = Modifier.size(21.dp)
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 4.dp, y = (-3).dp)
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(TeleBakshoPalette.Emerald)
                            .border(
                                width = 1.5.dp,
                                color = if (selected) containerColor else navSurfaceColor,
                                shape = CircleShape
                            )
                    )
                }
                AnimatedVisibility(
                    visible = selected,
                    enter = expandHorizontally(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    ) + fadeIn(tween(150)),
                    exit = shrinkHorizontally(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    ) + fadeOut(tween(120))
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = stringResource(destination.labelRes),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = contentColor,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    } else {
        Row(
            modifier = modifier
                .height(44.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(containerColor)
                .selectable(selected = selected, role = Role.Tab, onClick = onClick)
                .padding(horizontal = if (selected) 16.dp else 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (selected) destination.selectedIcon else destination.icon,
                contentDescription = stringResource(destination.labelRes),
                tint = contentColor,
                modifier = Modifier.size(21.dp)
            )
            AnimatedVisibility(
                visible = selected,
                enter = expandHorizontally(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) + fadeIn(tween(150)),
                exit = shrinkHorizontally(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) + fadeOut(tween(120))
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = stringResource(destination.labelRes),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = contentColor,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun DesktopNavigationSidebar(
    currentDestination: NavDestination?,
    availableUpdate: AppRelease?,
    onOpenUpdate: () -> Unit,
    onNavigateTopLevel: (TopLevelDestination) -> Unit,
    onNavigateRoute: (Route) -> Unit
) {
    val isLight = MaterialTheme.colorScheme.background.red > 0.5f
    val activeBg = if (isLight) TeleBakshoPalette.JetBlack else Color(0xFFF4F1EA)
    val activeFg = if (isLight) Color.White else TeleBakshoPalette.JetBlack

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        modifier = Modifier
            .width(236.dp)
            .fillMaxHeight()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 16.dp)
        ) {
            // Brand header (clean logo + wordmark + owner Telegram avatar, no version clutter)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            ) {
                TeleBakshoBrandLogo(size = 36.dp)
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "TeleBaksho",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.2).sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                TelegramOwnerAvatar(
                    size = 34.dp,
                    showOnlineDot = true,
                    onClick = { onNavigateRoute(Route.Settings) }
                )
            }

            Spacer(Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                TopLevelDestination.entries.forEach { destination ->
                    val selected = currentDestination.belongsTo(destination, rail = false)
                    SidebarNavRow(
                        icon = if (selected) destination.selectedIcon else destination.icon,
                        label = stringResource(destination.labelRes),
                        selected = selected,
                        activeBg = activeBg,
                        activeFg = activeFg,
                        showOnlineDot = destination.isCenterAction,
                        onClick = { onNavigateTopLevel(destination) }
                    )
                }

                Spacer(Modifier.height(12.dp))
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                )
                Spacer(Modifier.height(10.dp))

                Text(
                    text = stringResource(Res.string.home_library_title).uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )

                val libraryItems = listOf(
                    Triple(Icons.Filled.Photo, stringResource(Res.string.home_library_photos), Route.Gallery),
                    Triple(Icons.Filled.MusicNote, stringResource(Res.string.music_title), Route.Music),
                    Triple(Icons.Filled.Face, stringResource(Res.string.people_title), Route.People),
                    Triple(Icons.Filled.Star, stringResource(Res.string.nav_starred), Route.Starred),
                    Triple(Icons.Filled.Lock, stringResource(Res.string.vault_title), Route.PrivateVault),
                    Triple(Icons.Filled.Link, stringResource(Res.string.share_links_title), Route.ShareLinks),
                    Triple(Icons.Filled.SwapVert, stringResource(Res.string.home_transfer_history), Route.Transfers),
                    Triple(Icons.Filled.Delete, stringResource(Res.string.trash), Route.Trash)
                )
                libraryItems.forEach { (icon, title, route) ->
                    val selected = currentDestination?.hasRoute(route::class) == true
                    SidebarNavRow(
                        icon = icon,
                        label = title,
                        selected = selected,
                        activeBg = activeBg,
                        activeFg = activeFg,
                        showOnlineDot = false,
                        onClick = { onNavigateRoute(route) }
                    )
                }
            }

            if (availableUpdate != null) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = TeleBakshoPalette.Cobalt,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(role = Role.Button, onClick = onOpenUpdate)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Update,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(Res.string.about_update_title, availableUpdate.version),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = stringResource(Res.string.about_update_now),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 8.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
            )
            Spacer(Modifier.height(8.dp))
            val settingsSelected = currentDestination?.hasRoute(Route.Settings::class) == true ||
                currentDestination?.hasRoute(Route.SettingsSection::class) == true
            SidebarNavRow(
                icon = Icons.Filled.Settings,
                label = stringResource(Res.string.settings),
                selected = settingsSelected,
                activeBg = activeBg,
                activeFg = activeFg,
                showOnlineDot = false,
                onClick = { onNavigateRoute(Route.Settings) }
            )
        }
    }
}

@Composable
private fun SidebarNavRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean,
    activeBg: Color,
    activeFg: Color,
    showOnlineDot: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) activeBg else Color.Transparent)
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) activeFg else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(19.dp)
            )
            if (showOnlineDot) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 3.dp, y = (-2).dp)
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(TeleBakshoPalette.Emerald)
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) activeFg else MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
    }
}

@Composable
private fun UpdateAvailableBanner(
    release: AppRelease,
    onUpdateNow: () -> Unit
) {
    Surface(
        color = TeleBakshoPalette.Cobalt.copy(alpha = 0.12f),
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, TeleBakshoPalette.Cobalt.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onUpdateNow)
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(TeleBakshoPalette.Cobalt),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Update,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(17.dp)
                )
            }
            Text(
                text = stringResource(Res.string.about_update_title, release.version),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Surface(
                shape = RoundedCornerShape(100),
                color = TeleBakshoPalette.Cobalt
            ) {
                Text(
                    text = stringResource(Res.string.about_update_now),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

/** One spec for both directions so the bar leaves exactly the way it arrives. */
private fun barSlideSpec() = tween<IntOffset>(
    durationMillis = BAR_SLIDE_MS,
    easing = FastOutSlowInEasing
)

private val BAR_CORNER = 32.dp
private val BAR_MARGIN = 12.dp
private val BAR_HEIGHT = 64.dp
private val PILL_HEIGHT = 44.dp
private val BAR_PADDING = (BAR_HEIGHT - PILL_HEIGHT) / 2
private val ITEM_PADDING = 12.dp

private fun NavDestination?.belongsTo(destination: TopLevelDestination, rail: Boolean): Boolean {
    if (this == null) return false
    if (hasRoute(destination.route::class)) return true
    return when (destination) {
        TopLevelDestination.TOOLS -> rail && (
                hasRoute(Route.Settings::class) ||
                        hasRoute(Route.SettingsSection::class) ||
                        hasRoute(Route.Channels::class) ||
                        hasRoute(Route.Exclusions::class) ||
                        hasRoute(Route.Proxy::class)
                )

        else -> false
    }
}

private fun navigateTopLevel(
    navController: NavHostController,
    destination: TopLevelDestination
) {
    if (!navController.isReadyForNavigation) return
    while (navController.previousBackStackEntry?.destination?.hasRoute(Route.Home::class) == false) {
        if (!navController.popBackStack()) break
    }
    navController.navigate(destination.route) {
        popUpTo(Route.Home) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

private const val BAR_SLIDE_MS = 450

private const val NAV_READY_TIMEOUT_MS = 5_000L
private const val NAV_READY_POLL_MS = 50L
