package com.drdisagree.teledrive.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FormatColorReset
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.drdisagree.teledrive.domain.model.DriveFolder
import com.drdisagree.teledrive.domain.repository.SettingsRepository
import com.drdisagree.teledrive.presentation.common.Formatters
import com.drdisagree.teledrive.presentation.theme.FolderColorPalette
import com.drdisagree.teledrive.resources.Res
import com.drdisagree.teledrive.resources.info_contents
import com.drdisagree.teledrive.resources.info_created
import com.drdisagree.teledrive.resources.info_favorite
import com.drdisagree.teledrive.resources.info_folder_color
import com.drdisagree.teledrive.resources.info_modified
import com.drdisagree.teledrive.resources.info_no
import com.drdisagree.teledrive.resources.info_yes
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FolderInfoSheet(folder: DriveFolder, onDismiss: () -> Unit) {
    val settingsRepository = koinInject<SettingsRepository>()
    val folderColors = LocalFolderColors.current
    val selectedColorIndex = folderColors[folder.id]
    val scope = rememberCoroutineScope()

    fun pickColor(colorIndex: Int?) {
        scope.launch {
            settingsRepository.update { prefs ->
                val current = runCatching {
                    Json.decodeFromString<Map<String, Int>>(prefs.folderColorsJson)
                }.getOrDefault(emptyMap()).toMutableMap()
                if (colorIndex == null) current.remove(folder.id) else current[folder.id] = colorIndex
                prefs.copy(folderColorsJson = Json.encodeToString(current))
            }
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        FocusRingHost {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp)
            ) {
                Text(text = folder.name, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(16.dp))

                Text(
                    text = stringResource(Res.string.info_folder_color),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Default / Reset swatch
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                            .border(
                                width = if (selectedColorIndex == null) 2.5.dp else 1.dp,
                                color = if (selectedColorIndex == null) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant
                                },
                                shape = CircleShape
                            )
                            .clickable(role = Role.Button) { pickColor(null) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FormatColorReset,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FolderColorPalette.swatches.forEachIndexed { index, color ->
                        val isSelected = selectedColorIndex == index
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (isSelected) 2.5.dp else 0.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.onSurface
                                    else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable(role = Role.Button) { pickColor(index) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(Modifier.padding(vertical = 14.dp))

                FolderInfoRow(
                    label = stringResource(Res.string.info_contents),
                    value = folder.contentsLabel()
                )

                HorizontalDivider(Modifier.padding(vertical = 12.dp))

                FolderInfoRow(
                    label = stringResource(Res.string.info_created),
                    value = Formatters.dateTime(folder.createdAt)
                )
                FolderInfoRow(
                    label = stringResource(Res.string.info_modified),
                    value = Formatters.dateTime(folder.modifiedAt)
                )
                FolderInfoRow(
                    label = stringResource(Res.string.info_favorite),
                    value = stringResource(
                        if (folder.isFavorite) Res.string.info_yes else Res.string.info_no
                    )
                )

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun FolderInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .padding(end = 16.dp)
                .weight(0.35f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(0.65f)
        )
    }
}
