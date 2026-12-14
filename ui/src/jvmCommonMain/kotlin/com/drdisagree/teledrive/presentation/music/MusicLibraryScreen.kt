package com.drdisagree.teledrive.presentation.music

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.drdisagree.teledrive.core.files.FileNameUtils
import com.drdisagree.teledrive.data.local.dao.FileDao
import com.drdisagree.teledrive.data.mapper.toDomain
import com.drdisagree.teledrive.data.repository.ActiveChannel
import com.drdisagree.teledrive.domain.model.DriveFile
import com.drdisagree.teledrive.domain.model.FileCategory
import com.drdisagree.teledrive.domain.model.FileSortField
import com.drdisagree.teledrive.domain.model.SortDirection
import com.drdisagree.teledrive.presentation.common.Formatters
import com.drdisagree.teledrive.presentation.components.FileThumbnail
import com.drdisagree.teledrive.presentation.preview.PreviewSequence
import com.drdisagree.teledrive.presentation.theme.TeleBakshoPalette
import com.drdisagree.teledrive.resources.Res
import com.drdisagree.teledrive.resources.common_back
import com.drdisagree.teledrive.resources.music_empty
import com.drdisagree.teledrive.resources.music_play_all
import com.drdisagree.teledrive.resources.music_search_hint
import com.drdisagree.teledrive.resources.music_shuffle
import com.drdisagree.teledrive.resources.music_tab_offline
import com.drdisagree.teledrive.resources.music_tab_recent
import com.drdisagree.teledrive.resources.music_tab_songs
import com.drdisagree.teledrive.resources.music_title
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

private enum class MusicTab {
    SONGS,
    RECENT,
    OFFLINE
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalCoroutinesApi::class)
@Composable
fun MusicLibraryScreen(
    onOpenFile: (String, PreviewSequence) -> Unit,
    onBack: () -> Unit
) {
    val fileDao = koinInject<FileDao>()
    val activeChannel = koinInject<ActiveChannel>()

    val allSongs by remember(fileDao, activeChannel) {
        activeChannel.observe().flatMapLatest { chatId ->
            fileDao.observeAudioFiles(chatId).map { rows -> rows.map { it.toDomain() } }
        }
    }.collectAsStateWithLifecycle(emptyList())

    var activeTab by remember { mutableStateOf(MusicTab.SONGS) }
    var query by remember { mutableStateOf("") }
    var sortByName by remember { mutableStateOf(false) }

    val displayed = remember(allSongs, activeTab, query, sortByName) {
        val q = query.trim()
        val base = when (activeTab) {
            MusicTab.SONGS -> allSongs
            MusicTab.RECENT -> allSongs.sortedByDescending { it.addedAt }
            MusicTab.OFFLINE -> allSongs.filter { it.hasLocalCopy }
        }
        val searched = if (q.isEmpty()) base else base.filter { it.name.contains(q, ignoreCase = true) }
        if (sortByName) searched.sortedBy { it.name.lowercase() } else searched
    }

    val sequence = remember(sortByName, activeTab) {
        PreviewSequence(
            categories = listOf(FileCategory.AUDIO),
            availableOfflineOnly = activeTab == MusicTab.OFFLINE,
            sortField = if (sortByName) FileSortField.NAME else FileSortField.DATE_ADDED,
            sortDirection = if (sortByName) SortDirection.ASCENDING else SortDirection.DESCENDING
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = {
                    Column {
                        Text(
                            text = stringResource(Res.string.music_title),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold)
                        )
                        Text(
                            text = "${allSongs.size} songs",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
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
                    IconButton(onClick = { sortByName = !sortByName }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Sort,
                            contentDescription = "Sort",
                            tint = if (sortByName) TeleBakshoPalette.BrandBlue else MaterialTheme.colorScheme.onSurface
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
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                placeholder = { Text(stringResource(Res.string.music_search_hint)) },
                shape = RoundedCornerShape(100),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 6.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = activeTab == MusicTab.SONGS,
                    onClick = { activeTab = MusicTab.SONGS },
                    label = { Text(stringResource(Res.string.music_tab_songs)) }
                )
                FilterChip(
                    selected = activeTab == MusicTab.RECENT,
                    onClick = { activeTab = MusicTab.RECENT },
                    label = { Text(stringResource(Res.string.music_tab_recent)) }
                )
                FilterChip(
                    selected = activeTab == MusicTab.OFFLINE,
                    onClick = { activeTab = MusicTab.OFFLINE },
                    label = { Text(stringResource(Res.string.music_tab_offline)) }
                )
            }

            if (displayed.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { onOpenFile(displayed.first().id, sequence) },
                        shape = RoundedCornerShape(100),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(Res.string.music_play_all), fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { onOpenFile(displayed.random().id, sequence) },
                        shape = RoundedCornerShape(100),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(Res.string.music_shuffle), fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            if (displayed.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(TeleBakshoPalette.BrandBlue.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MusicNote,
                                contentDescription = null,
                                tint = TeleBakshoPalette.BrandBlue,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Text(
                            text = stringResource(Res.string.music_empty),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(displayed, key = { it.id }) { song ->
                        MusicTrackCard(
                            song = song,
                            onClick = { onOpenFile(song.id, sequence) }
                        )
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }
}

@Composable
private fun MusicTrackCard(
    song: DriveFile,
    onClick: () -> Unit
) {
    val ext = FileNameUtils.extensionOf(song.name).uppercase().ifBlank { "AUDIO" }
    val title = FileNameUtils.baseNameOf(song.name)
    val durationLabel = song.durationMs?.takeIf { it > 0L }?.let { ms ->
        val totalSec = ms / 1000L
        "%d:%02d".format(totalSec / 60L, totalSec % 60L)
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FileThumbnail(
                file = song,
                contentDescription = null,
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(13.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = TeleBakshoPalette.BrandBlue.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = ext,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = TeleBakshoPalette.BrandBlue,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = buildString {
                            append(Formatters.bytes(song.sizeBytes))
                            if (durationLabel != null) {
                                append(" · ")
                                append(durationLabel)
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (song.hasLocalCopy) {
                Icon(
                    imageVector = Icons.Filled.CloudDone,
                    contentDescription = null,
                    tint = TeleBakshoPalette.BrandBlue,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
