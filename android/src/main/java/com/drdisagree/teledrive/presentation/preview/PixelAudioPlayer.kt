package com.drdisagree.teledrive.presentation.preview

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import com.drdisagree.teledrive.presentation.common.Formatters
import com.drdisagree.teledrive.presentation.theme.TeleBakshoPalette
import com.drdisagree.teledrive.resources.Res
import com.drdisagree.teledrive.resources.common_download
import com.drdisagree.teledrive.resources.common_retry
import com.drdisagree.teledrive.resources.music_next
import com.drdisagree.teledrive.resources.music_previous
import com.drdisagree.teledrive.resources.music_queue
import com.drdisagree.teledrive.resources.music_repeat_all
import com.drdisagree.teledrive.resources.music_repeat_off
import com.drdisagree.teledrive.resources.music_repeat_one
import com.drdisagree.teledrive.resources.music_shuffle
import com.drdisagree.teledrive.resources.music_sleep_minutes
import com.drdisagree.teledrive.resources.music_sleep_off
import com.drdisagree.teledrive.resources.music_sleep_timer
import com.drdisagree.teledrive.resources.music_speed
import com.drdisagree.teledrive.resources.player_codec_unsupported
import com.drdisagree.teledrive.resources.player_mute
import com.drdisagree.teledrive.resources.player_pause
import com.drdisagree.teledrive.resources.player_play
import com.drdisagree.teledrive.resources.player_playback_failed
import com.drdisagree.teledrive.resources.player_replay
import com.drdisagree.teledrive.resources.player_unmute
import com.drdisagree.teledrive.resources.preview_add_favorites
import com.drdisagree.teledrive.resources.preview_remove_favorites
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

/**
 * PixelPlayer-inspired Material 3 Expressive music player for local & Telegram-streamed audio.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PixelAudioPlayer(
    player: Player?,
    fallbackTitle: String,
    mimeType: String,
    isActivePage: Boolean,
    decoderFailed: Boolean,
    playbackFailed: Boolean,
    onRetryPlayback: () -> Unit,
    isFavorite: Boolean = false,
    onToggleFavorite: (() -> Unit)? = null,
    onDownload: (() -> Unit)? = null,
    hasPrevious: Boolean = false,
    hasNext: Boolean = false,
    onPreviousTrack: (() -> Unit)? = null,
    onNextTrack: (() -> Unit)? = null,
    queueTitles: List<Pair<String, String>> = emptyList(),
    currentQueueIndex: Int = 0,
    onSelectQueueIndex: ((Int) -> Unit)? = null,
    session: PlayerSession = remember { PlayerSession() },
    modifier: Modifier = Modifier
) {
    var metadata by remember(player) { mutableStateOf(player?.mediaMetadata ?: MediaMetadata.EMPTY) }
    var playing by remember(player) { mutableStateOf(player?.isPlaying == true) }
    var ended by remember(player) { mutableStateOf(player?.playbackState == Player.STATE_ENDED) }
    var playbackState by remember(player) { mutableIntStateOf(player?.playbackState ?: Player.STATE_IDLE) }
    var playWhenReady by remember(player) { mutableStateOf(player?.playWhenReady == true) }
    var duration by remember(player) { mutableLongStateOf(player?.duration?.coerceAtLeast(0L) ?: 0L) }
    var position by remember(player) { mutableLongStateOf(player?.currentPosition?.coerceAtLeast(0L) ?: 0L) }
    var repeatMode by remember(player) { mutableIntStateOf(player?.repeatMode ?: Player.REPEAT_MODE_OFF) }
    var shuffleEnabled by remember { mutableStateOf(false) }
    var muted by remember(player) { mutableStateOf(player?.volume == 0f) }
    var speed by session::speed
    var scrubFraction by remember(player) { mutableStateOf<Float?>(null) }

    var showQueueSheet by remember { mutableStateOf(false) }
    var showSpeedMenu by remember { mutableStateOf(false) }
    var showSleepMenu by remember { mutableStateOf(false) }
    var sleepRemainingSec by remember { mutableIntStateOf(0) }

    DisposableEffect(player) {
        if (player == null) return@DisposableEffect onDispose { }
        val listener = object : Player.Listener {
            override fun onMediaMetadataChanged(mediaMetadata: MediaMetadata) {
                metadata = mediaMetadata
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                playing = isPlaying
            }

            override fun onPlaybackStateChanged(state: Int) {
                playbackState = state
                ended = state == Player.STATE_ENDED
                duration = player.duration.coerceAtLeast(0L)
            }

            override fun onPlayWhenReadyChanged(pwr: Boolean, reason: Int) {
                playWhenReady = pwr
            }

            override fun onRepeatModeChanged(mode: Int) {
                repeatMode = mode
            }
        }
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }

    // Auto-advance when current track finishes if queue has more songs and repeat-one isn't active.
    LaunchedEffect(ended, isActivePage, repeatMode, shuffleEnabled, queueTitles.size, currentQueueIndex) {
        if (!ended || !isActivePage || repeatMode == Player.REPEAT_MODE_ONE) return@LaunchedEffect
        delay(220.milliseconds)
        when {
            shuffleEnabled && queueTitles.size > 1 && onSelectQueueIndex != null -> {
                val choices = queueTitles.indices.filter { it != currentQueueIndex }
                if (choices.isNotEmpty()) onSelectQueueIndex(choices.random())
            }
            hasNext -> onNextTrack?.invoke()
            repeatMode == Player.REPEAT_MODE_ALL && queueTitles.size > 1 -> onSelectQueueIndex?.invoke(0)
        }
    }

    LaunchedEffect(player, playing, isActivePage) {
        while (player != null && isActivePage) {
            position = player.currentPosition.coerceAtLeast(0L)
            duration = player.duration.coerceAtLeast(0L)
            delay(if (playing) 180.milliseconds else 450.milliseconds)
        }
    }

    LaunchedEffect(sleepRemainingSec, player) {
        if (sleepRemainingSec <= 0) return@LaunchedEffect
        delay(1000.milliseconds)
        if (sleepRemainingSec <= 1) {
            sleepRemainingSec = 0
            player?.pause()
        } else {
            sleepRemainingSec -= 1
        }
    }

    val artworkBitmap = remember(metadata.artworkData) {
        metadata.artworkData?.let { bytes ->
            runCatching { BitmapFactory.decodeByteArray(bytes, 0, bytes.size) }.getOrNull()
        }
    }
    val artworkImage = remember(artworkBitmap) { artworkBitmap?.asImageBitmap() }
    val artworkAccent = remember(artworkBitmap) {
        artworkBitmap?.extractAccentColor() ?: TeleBakshoPalette.BrandBlue
    }
    val animatedAccent by animateColorAsState(
        targetValue = artworkAccent,
        animationSpec = tween(550),
        label = "pixelAudioAccent"
    )

    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val topGlowAlpha = if (isDark) 0.34f else 0.16f
    val midGlowAlpha = if (isDark) 0.14f else 0.06f

    val cleanFallback = remember(fallbackTitle) {
        val lastDot = fallbackTitle.lastIndexOf('.')
        if (lastDot > 0 && fallbackTitle.length - lastDot <= 6) {
            fallbackTitle.substring(0, lastDot)
        } else {
            fallbackTitle
        }
    }
    val displayTitle = metadata.title?.toString()?.takeIf { it.isNotBlank() } ?: cleanFallback
    val displayArtist = metadata.artist?.toString()?.takeIf { it.isNotBlank() }
    val displayAlbum = metadata.albumTitle?.toString()?.takeIf { it.isNotBlank() }
    val formatLabel = remember(fallbackTitle, mimeType) {
        val ext = fallbackTitle.substringAfterLast('.', "").uppercase()
        when {
            ext.isNotBlank() && ext.length <= 5 -> ext
            mimeType.contains('/') -> mimeType.substringAfter('/').uppercase().take(6)
            else -> "AUDIO"
        }
    }

    val waiting = player == null ||
        playbackState == Player.STATE_BUFFERING ||
        (playWhenReady && !playing && !ended && playbackState != Player.STATE_IDLE)

    val artScale by animateFloatAsState(
        targetValue = if (playing) 1f else 0.93f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "artScale"
    )
    val playCorner by animateDpAsState(
        targetValue = if (playing) 22.dp else 36.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "playCorner"
    )

    val displayFraction = scrubFraction ?: if (duration > 0L) {
        (position.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val displayedPositionMs = if (scrubFraction != null && duration > 0L) {
        (scrubFraction!! * duration).roundToInt().toLong()
    } else {
        position
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        animatedAccent.copy(alpha = topGlowAlpha),
                        animatedAccent.copy(alpha = midGlowAlpha),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 64.dp, bottom = 18.dp, start = 24.dp, end = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Album Artwork Stage
            Box(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    tonalElevation = 4.dp,
                    shadowElevation = 10.dp,
                    border = BorderStroke(
                        1.dp,
                        animatedAccent.copy(alpha = 0.25f)
                    ),
                    modifier = Modifier
                        .size(252.dp)
                        .scale(artScale)
                ) {
                    if (artworkImage != null) {
                        Image(
                            bitmap = artworkImage,
                            contentDescription = displayTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            animatedAccent.copy(alpha = 0.22f),
                                            TeleBakshoPalette.DeepNavy.copy(alpha = if (isDark) 0.55f else 0.14f)
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (playing) Icons.Filled.GraphicEq else Icons.Filled.MusicNote,
                                contentDescription = null,
                                tint = animatedAccent,
                                modifier = Modifier.size(92.dp)
                            )
                        }
                    }
                }
            }

            // Track Info + Format Badge + Favorite
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = displayTitle,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.3).sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (onToggleFavorite != null) {
                        Spacer(Modifier.width(6.dp))
                        IconButton(onClick = onToggleFavorite) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Filled.Star else Icons.Filled.StarOutline,
                                contentDescription = stringResource(
                                    if (isFavorite) Res.string.preview_remove_favorites
                                    else Res.string.preview_add_favorites
                                ),
                                tint = if (isFavorite) Color(0xFFF59E0B)
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                if (displayArtist != null || displayAlbum != null) {
                    Text(
                        text = listOfNotNull(displayArtist, displayAlbum).joinToString(" • "),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(100),
                    color = animatedAccent.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = if (queueTitles.size > 1) {
                            "$formatLabel • ${currentQueueIndex + 1}/${queueTitles.size}"
                        } else {
                            formatLabel
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = animatedAccent,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }

            if (decoderFailed || playbackFailed) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = stringResource(
                                if (decoderFailed) Res.string.player_codec_unsupported
                                else Res.string.player_playback_failed
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        if (playbackFailed) {
                            Button(
                                onClick = onRetryPlayback,
                                shapes = ButtonDefaults.shapes(),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(stringResource(Res.string.common_retry))
                            }
                        }
                    }
                }
            }

            // Expressive Wavy Seekbar + Timestamps
            Column(modifier = Modifier.fillMaxWidth()) {
                WavyAudioSeekBar(
                    fraction = displayFraction,
                    playing = playing && !decoderFailed && !playbackFailed,
                    activeColor = animatedAccent,
                    trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                    enabled = duration > 0L && player != null,
                    onScrub = { frac -> scrubFraction = frac },
                    onSeekCommit = { frac ->
                        if (player != null && duration > 0L) {
                            val targetMs = (frac * duration).toLong().coerceIn(0L, duration)
                            player.seekTo(targetMs)
                            position = targetMs
                        }
                        scrubFraction = null
                    }
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = Formatters.duration(displayedPositionMs),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = Formatters.duration(duration),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Main Transport Controls Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    enabled = queueTitles.size > 1,
                    onClick = { shuffleEnabled = !shuffleEnabled }
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shuffle,
                        contentDescription = stringResource(Res.string.music_shuffle),
                        tint = if (shuffleEnabled) animatedAccent
                        else MaterialTheme.colorScheme.onSurfaceVariant.copy(
                            alpha = if (queueTitles.size > 1) 1f else 0.35f
                        )
                    )
                }

                IconButton(
                    enabled = player != null && (hasPrevious || position > 3_000L),
                    onClick = {
                        if (player != null && player.currentPosition > 3_000L) {
                            player.seekTo(0L)
                        } else {
                            onPreviousTrack?.invoke()
                        }
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.SkipPrevious,
                        contentDescription = stringResource(Res.string.music_previous),
                        modifier = Modifier.size(32.dp)
                    )
                }

                // Morphing Expressive Play/Pause Pill
                Surface(
                    shape = RoundedCornerShape(playCorner),
                    color = animatedAccent,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .width(88.dp)
                        .height(68.dp)
                        .clip(RoundedCornerShape(playCorner))
                        .clickable(enabled = player != null) {
                            player ?: return@clickable
                            when {
                                ended -> {
                                    player.seekTo(0L)
                                    player.play()
                                }
                                playing -> player.pause()
                                else -> player.play()
                            }
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (waiting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(26.dp),
                                color = Color.White,
                                strokeWidth = 2.5.dp
                            )
                        } else {
                            AnimatedContent(targetState = Triple(playing, ended, Unit), label = "playIcon") { (isPlayingNow, isEndedNow, _) ->
                                Icon(
                                    imageVector = when {
                                        isEndedNow -> Icons.Filled.Replay
                                        isPlayingNow -> Icons.Filled.Pause
                                        else -> Icons.Filled.PlayArrow
                                    },
                                    contentDescription = stringResource(
                                        when {
                                            isEndedNow -> Res.string.player_replay
                                            isPlayingNow -> Res.string.player_pause
                                            else -> Res.string.player_play
                                        }
                                    ),
                                    tint = Color.White,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }
                    }
                }

                IconButton(
                    enabled = hasNext || (shuffleEnabled && queueTitles.size > 1),
                    onClick = {
                        if (shuffleEnabled && queueTitles.size > 1 && onSelectQueueIndex != null) {
                            val choices = queueTitles.indices.filter { it != currentQueueIndex }
                            if (choices.isNotEmpty()) onSelectQueueIndex(choices.random())
                        } else {
                            onNextTrack?.invoke()
                        }
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.SkipNext,
                        contentDescription = stringResource(Res.string.music_next),
                        modifier = Modifier.size(32.dp)
                    )
                }

                IconButton(
                    enabled = player != null,
                    onClick = {
                        player ?: return@IconButton
                        val next = when (repeatMode) {
                            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                            else -> Player.REPEAT_MODE_OFF
                        }
                        player.repeatMode = next
                        repeatMode = next
                    }
                ) {
                    Icon(
                        imageVector = if (repeatMode == Player.REPEAT_MODE_ONE) {
                            Icons.Filled.RepeatOne
                        } else {
                            Icons.Filled.Repeat
                        },
                        contentDescription = stringResource(
                            when (repeatMode) {
                                Player.REPEAT_MODE_ONE -> Res.string.music_repeat_one
                                Player.REPEAT_MODE_ALL -> Res.string.music_repeat_all
                                else -> Res.string.music_repeat_off
                            }
                        ),
                        tint = if (repeatMode != Player.REPEAT_MODE_OFF) animatedAccent
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Secondary Pixel-Style Action Pills (Speed, Sleep Timer, Queue, Mute, Save)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    AudioActionPill(
                        icon = Icons.Filled.Speed,
                        label = "${speed}x",
                        active = speed != 1f,
                        accent = animatedAccent,
                        onClick = { showSpeedMenu = true }
                    )
                    DropdownMenu(
                        expanded = showSpeedMenu,
                        onDismissRequest = { showSpeedMenu = false }
                    ) {
                        SPEED_OPTIONS.forEach { candidate ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "${candidate}x",
                                        fontWeight = if (candidate == speed) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    speed = candidate
                                    player?.setPlaybackSpeed(candidate)
                                    showSpeedMenu = false
                                }
                            )
                        }
                    }
                }

                Box {
                    val sleepLabel = if (sleepRemainingSec > 0) {
                        val mins = (sleepRemainingSec + 59) / 60
                        stringResource(Res.string.music_sleep_minutes, mins)
                    } else {
                        stringResource(Res.string.music_sleep_timer)
                    }
                    AudioActionPill(
                        icon = Icons.Filled.Bedtime,
                        label = sleepLabel,
                        active = sleepRemainingSec > 0,
                        accent = animatedAccent,
                        onClick = { showSleepMenu = true }
                    )
                    DropdownMenu(
                        expanded = showSleepMenu,
                        onDismissRequest = { showSleepMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(Res.string.music_sleep_off)) },
                            onClick = {
                                sleepRemainingSec = 0
                                showSleepMenu = false
                            }
                        )
                        listOf(15, 30, 60).forEach { mins ->
                            DropdownMenuItem(
                                text = { Text(stringResource(Res.string.music_sleep_minutes, mins)) },
                                onClick = {
                                    sleepRemainingSec = mins * 60
                                    showSleepMenu = false
                                }
                            )
                        }
                    }
                }

                if (queueTitles.size > 1 && onSelectQueueIndex != null) {
                    AudioActionPill(
                        icon = Icons.AutoMirrored.Filled.QueueMusic,
                        label = stringResource(Res.string.music_queue),
                        active = false,
                        accent = animatedAccent,
                        onClick = { showQueueSheet = true }
                    )
                }

                AudioActionPill(
                    icon = if (muted) Icons.AutoMirrored.Filled.VolumeOff
                    else Icons.AutoMirrored.Filled.VolumeUp,
                    label = stringResource(if (muted) Res.string.player_unmute else Res.string.player_mute),
                    active = muted,
                    accent = animatedAccent,
                    onClick = {
                        player ?: return@AudioActionPill
                        muted = !muted
                        player.volume = if (muted) 0f else 1f
                    }
                )

                if (onDownload != null) {
                    AudioActionPill(
                        icon = Icons.Filled.Download,
                        label = stringResource(Res.string.common_download),
                        active = false,
                        accent = animatedAccent,
                        onClick = onDownload
                    )
                }
            }
        }
    }

    if (showQueueSheet && onSelectQueueIndex != null) {
        ModalBottomSheet(onDismissRequest = { showQueueSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = 16.dp)
            ) {
                Text(
                    text = stringResource(Res.string.music_queue),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    itemsIndexed(
                        items = queueTitles,
                        key = { idx, item -> "${idx}_${item.first}" }
                    ) { index, (_, trackName) ->
                        val active = index == currentQueueIndex
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) animatedAccent.copy(alpha = 0.14f)
                            else Color.Transparent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    showQueueSheet = false
                                    onSelectQueueIndex(index)
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = if (active) Icons.Filled.GraphicEq else Icons.Filled.MusicNote,
                                    contentDescription = null,
                                    tint = if (active) animatedAccent
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = trackName,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                                    ),
                                    color = if (active) animatedAccent
                                    else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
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
private fun WavyAudioSeekBar(
    fraction: Float,
    playing: Boolean,
    activeColor: Color,
    trackColor: Color,
    enabled: Boolean,
    onScrub: (Float) -> Unit,
    onSeekCommit: (Float) -> Unit
) {
    val phaseTransition = rememberInfiniteTransition(label = "wavePhase")
    val phase by phaseTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "waveShift"
    )
    val amplitudeScale by animateFloatAsState(
        targetValue = if (playing) 1f else 0f,
        animationSpec = tween(300),
        label = "waveAmp"
    )
    var latestDragFraction by remember { mutableFloatStateOf(fraction) }

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp)
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectTapGestures { offset ->
                    val frac = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    onSeekCommit(frac)
                }
            }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        val frac = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                        latestDragFraction = frac
                        onScrub(frac)
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        val frac = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                        latestDragFraction = frac
                        onScrub(frac)
                    },
                    onDragEnd = { onSeekCommit(latestDragFraction) },
                    onDragCancel = { onSeekCommit(latestDragFraction) }
                )
            }
    ) {
        val centerY = size.height / 2f
        val pad = 10.dp.toPx()
        val usableWidth = (size.width - pad * 2f).coerceAtLeast(1f)
        val thumbX = pad + usableWidth * fraction.coerceIn(0f, 1f)
        val strokePx = 4.dp.toPx()
        val maxAmp = 3.8.dp.toPx() * amplitudeScale

        // Unplayed straight track
        drawLine(
            color = trackColor,
            start = Offset(thumbX, centerY),
            end = Offset(size.width - pad, centerY),
            strokeWidth = strokePx,
            cap = StrokeCap.Round
        )

        // Played wavy track
        val playedWidth = (thumbX - pad).coerceAtLeast(0f)
        if (playedWidth > 1f) {
            if (maxAmp <= 0.1f) {
                drawLine(
                    color = activeColor,
                    start = Offset(pad, centerY),
                    end = Offset(thumbX, centerY),
                    strokeWidth = strokePx,
                    cap = StrokeCap.Round
                )
            } else {
                val path = Path()
                val step = 4f
                val wavelengthPx = 28.dp.toPx()
                var x = pad
                path.moveTo(x, centerY)
                while (x <= thumbX) {
                    val wave = sin(((x - pad) / wavelengthPx) * (2f * PI.toFloat()) - phase)
                    path.lineTo(x, centerY + wave * maxAmp)
                    x += step
                }
                path.lineTo(thumbX, centerY)
                drawPath(
                    path = path,
                    color = activeColor,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }

        // Expressive vertical pill thumb
        drawLine(
            color = activeColor,
            start = Offset(thumbX, centerY - 9.dp.toPx()),
            end = Offset(thumbX, centerY + 9.dp.toPx()),
            strokeWidth = 4.5.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun AudioActionPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(100),
        color = if (active) accent.copy(alpha = 0.16f)
        else MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(
            0.85.dp,
            if (active) accent.copy(alpha = 0.55f)
            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
        ),
        modifier = Modifier
            .clip(RoundedCornerShape(100))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (active) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (active) accent else MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

private fun Bitmap.extractAccentColor(): Color? {
    return runCatching {
        val scaled = Bitmap.createScaledBitmap(this, 12, 12, true)
        var rSum = 0L
        var gSum = 0L
        var bSum = 0L
        var count = 0
        for (y in 0 until scaled.height) {
            for (x in 0 until scaled.width) {
                val pixel = scaled.getPixel(x, y)
                val r = (pixel shr 16) and 0xFF
                val g = (pixel shr 8) and 0xFF
                val b = pixel and 0xFF
                val max = maxOf(r, g, b)
                val min = minOf(r, g, b)
                if (max - min >= 28) {
                    rSum += r
                    gSum += g
                    bSum += b
                    count++
                }
            }
        }
        if (scaled != this) scaled.recycle()
        if (count == 0) return null
        val argb = (0xFF shl 24) or
            (((rSum / count).toInt() and 0xFF) shl 16) or
            (((gSum / count).toInt() and 0xFF) shl 8) or
            ((bSum / count).toInt() and 0xFF)
        Color(argb)
    }.getOrNull()
}

private val SPEED_OPTIONS = listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
