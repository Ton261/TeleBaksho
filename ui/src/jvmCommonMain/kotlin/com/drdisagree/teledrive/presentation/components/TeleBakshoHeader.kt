package com.drdisagree.teledrive.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.size.Precision
import com.drdisagree.teledrive.core.telegram.TelegramUser
import com.drdisagree.teledrive.domain.model.AppTheme
import com.drdisagree.teledrive.domain.repository.SettingsRepository
import com.drdisagree.teledrive.presentation.theme.TeleBakshoPalette
import com.drdisagree.teledrive.presentation.theme.systemDarkTheme
import com.drdisagree.teledrive.resources.Res
import com.drdisagree.teledrive.resources.app_name
import java.io.File
import kotlin.math.absoluteValue
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

val LocalCurrentUser = staticCompositionLocalOf<TelegramUser?> { null }

/**
 * Custom vector TeleBaksho brand mark: sapphire-to-sky gradient squircle holding a crisp
 * cloud-vault emblem with a soaring dual-tone wing.
 */
@Composable
fun TeleBakshoBrandLogo(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    val shape = RoundedCornerShape(percent = 30)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF1E3A8A),
                        Color(0xFF2563EB),
                        Color(0xFF0EA5E9)
                    )
                )
            )
            .border(
                width = 0.75.dp,
                color = Color.White.copy(alpha = 0.28f),
                shape = shape
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height

            // Soft top-left specular highlight
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.24f), Color.Transparent),
                    center = Offset(w * 0.22f, h * 0.16f),
                    radius = w * 0.62f
                ),
                radius = w * 0.62f,
                center = Offset(w * 0.22f, h * 0.16f)
            )

            // Cloud vault silhouette
            val cloudColor = Color(0xFFF4F8FF)
            drawCircle(
                color = cloudColor,
                radius = w * 0.175f,
                center = Offset(w * 0.34f, h * 0.56f)
            )
            drawCircle(
                color = cloudColor,
                radius = w * 0.21f,
                center = Offset(w * 0.53f, h * 0.46f)
            )
            drawCircle(
                color = cloudColor,
                radius = w * 0.165f,
                center = Offset(w * 0.69f, h * 0.57f)
            )
            drawRoundRect(
                color = cloudColor,
                topLeft = Offset(w * 0.20f, h * 0.53f),
                size = Size(w * 0.61f, h * 0.21f),
                cornerRadius = CornerRadius(w * 0.11f, w * 0.11f)
            )

            // Sleek soaring dual-tone wing inside the cloud
            val mainWing = Path().apply {
                moveTo(w * 0.30f, h * 0.52f)
                lineTo(w * 0.71f, h * 0.36f)
                lineTo(w * 0.57f, h * 0.66f)
                lineTo(w * 0.49f, h * 0.56f)
                close()
            }
            drawPath(mainWing, color = Color(0xFF1D4ED8))

            val wingFold = Path().apply {
                moveTo(w * 0.49f, h * 0.56f)
                lineTo(w * 0.71f, h * 0.36f)
                lineTo(w * 0.54f, h * 0.62f)
                close()
            }
            drawPath(wingFold, color = Color(0xFF38BDF8))

            // Subtle vault base accent bar
            drawLine(
                color = Color(0xFFBFDBFE),
                start = Offset(w * 0.31f, h * 0.685f),
                end = Offset(w * 0.69f, h * 0.685f),
                strokeWidth = w * 0.042f,
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Telegram-authentic circular owner avatar: renders the user's actual Telegram profile photo
 * cleanly via Coil with Telegram's signature gradient + initials fallback underneath and an
 * optional emerald online indicator.
 */
@Composable
fun TelegramOwnerAvatar(
    modifier: Modifier = Modifier,
    user: TelegramUser? = LocalCurrentUser.current,
    fallbackLetter: String = "T",
    size: Dp = 36.dp,
    showOnlineDot: Boolean = false,
    isOnline: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    val photoPath = user?.profilePhotoPath?.takeIf { it.isNotBlank() }
    val initials = remember(user?.firstName, user?.lastName, fallbackLetter) {
        val parts = listOfNotNull(
            user?.firstName?.trim()?.takeIf { it.isNotEmpty() },
            user?.lastName?.trim()?.takeIf { it.isNotEmpty() }
        )
        when {
            parts.size >= 2 -> (parts[0].take(1) + parts[1].take(1)).uppercase()
            parts.size == 1 -> parts[0].take(1).uppercase()
            else -> fallbackLetter.trim().take(1).ifEmpty { "T" }.uppercase()
        }
    }
    val gradient = remember(user?.id, initials) {
        val seed = user?.id?.absoluteValue ?: initials.hashCode().toLong().absoluteValue
        OWNER_TELEGRAM_GRADIENTS[(seed % OWNER_TELEGRAM_GRADIENTS.size).toInt()]
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(Brush.verticalGradient(gradient))
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                    shape = CircleShape
                )
                .then(
                    if (onClick != null) {
                        Modifier.clickable(role = Role.Button, onClick = onClick)
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initials,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.39f).sp,
                style = MaterialTheme.typography.titleMedium.copy(
                    lineHeightStyle = LineHeightStyle(
                        alignment = LineHeightStyle.Alignment.Center,
                        trim = LineHeightStyle.Trim.Both
                    )
                )
            )
            if (photoPath != null) {
                val platformContext = LocalPlatformContext.current
                val request = remember(photoPath, platformContext) {
                    ImageRequest.Builder(platformContext)
                        .data(File(photoPath))
                        .size(192, 192)
                        .precision(Precision.INEXACT)
                        .build()
                }
                AsyncImage(
                    model = request,
                    contentDescription = user.firstName.ifBlank { "Profile" },
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        if (showOnlineDot) {
            val dotSize = (size.value * 0.28f).coerceIn(10f, 14f).dp
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(dotSize)
                    .clip(CircleShape)
                    .background(if (isOnline) TeleBakshoPalette.Emerald else Color(0xFF94A3B8))
                    .border(
                        width = 2.dp,
                        color = MaterialTheme.colorScheme.background,
                        shape = CircleShape
                    )
            )
        }
    }
}

/**
 * Clean minimal brand header shared across TeleBaksho top-level screens:
 * Custom TeleBaksho brand mark + bold wordmark on the left (no version clutter),
 * instant Dark/Light toggle pill + Telegram owner profile photo avatar on the right.
 */
@Composable
fun TeleBakshoTopBar(
    modifier: Modifier = Modifier,
    avatarLetter: String = "T",
    showLock: Boolean = false,
    onLockClick: () -> Unit = {},
    onAvatarClick: () -> Unit = {}
) {
    val settingsRepository = koinInject<SettingsRepository>()
    val themeFlow = remember(settingsRepository) {
        settingsRepository.preferences.map { it.theme }.distinctUntilChanged()
    }
    val theme by themeFlow.collectAsState(initial = AppTheme.SYSTEM)
    val systemDark = systemDarkTheme()
    val isDark = when (theme) {
        AppTheme.LIGHT -> false
        AppTheme.DARK -> true
        AppTheme.SYSTEM -> systemDark
    }
    val scope = rememberCoroutineScope()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TeleBakshoBrandLogo(size = 36.dp)
            Spacer(Modifier.width(10.dp))
            Text(
                text = stringResource(Res.string.app_name),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.2).sp
                ),
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Surface(
            shape = RoundedCornerShape(100),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 5.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showLock) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainer)
                            .clickable(role = Role.Button, onClick = onLockClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .clickable(role = Role.Button) {
                            scope.launch {
                                settingsRepository.update { current ->
                                    current.copy(theme = if (isDark) AppTheme.LIGHT else AppTheme.DARK)
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(17.dp)
                    )
                }

                TelegramOwnerAvatar(
                    fallbackLetter = avatarLetter,
                    size = 34.dp,
                    onClick = onAvatarClick
                )
            }
        }
    }
}

private val OWNER_TELEGRAM_GRADIENTS = listOf(
    listOf(Color(0xFF5CAFFA), Color(0xFF2563EB)),
    listOf(Color(0xFF5BCBE3), Color(0xFF0284C7)),
    listOf(Color(0xFFB694F9), Color(0xFF6C61DF)),
    listOf(Color(0xFF9AD164), Color(0xFF46BA43)),
    listOf(Color(0xFFFF845E), Color(0xFFD45246)),
    listOf(Color(0xFFFEBB5B), Color(0xFFF68136)),
    listOf(Color(0xFFFF8AAC), Color(0xFFD95574))
)
