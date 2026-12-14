package com.drdisagree.teledrive.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.drdisagree.teledrive.core.update.AppRelease
import com.drdisagree.teledrive.presentation.common.Formatters
import com.drdisagree.teledrive.presentation.common.MarkdownText
import com.drdisagree.teledrive.presentation.platform.LocalAppUpdater
import com.drdisagree.teledrive.presentation.platform.UpdateInstallState
import com.drdisagree.teledrive.resources.Res
import com.drdisagree.teledrive.resources.about_update_download
import com.drdisagree.teledrive.resources.about_update_downloading
import com.drdisagree.teledrive.resources.about_update_failed
import com.drdisagree.teledrive.resources.about_update_from
import com.drdisagree.teledrive.resources.about_update_install_now
import com.drdisagree.teledrive.resources.about_update_installing
import com.drdisagree.teledrive.resources.about_update_later
import com.drdisagree.teledrive.resources.about_update_now
import com.drdisagree.teledrive.resources.about_update_open_browser
import com.drdisagree.teledrive.resources.about_update_permission_hint
import com.drdisagree.teledrive.resources.about_update_retry
import com.drdisagree.teledrive.resources.about_update_title
import org.jetbrains.compose.resources.stringResource

@Immutable
data class AvailableUpdateController(
    val release: AppRelease? = null,
    val onOpen: () -> Unit = {}
)

val LocalAvailableUpdate = staticCompositionLocalOf { AvailableUpdateController() }

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun UpdateDialog(
    release: AppRelease,
    currentVersion: String,
    onOpenUrl: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val appUpdater = LocalAppUpdater.current
    val installState by appUpdater.state.collectAsStateWithLifecycle()
    val assetSizeBytes = remember(release, appUpdater) {
        appUpdater.preferredAssetSizeBytes(release)
    }
    val downloading = installState is UpdateInstallState.Downloading

    AlertDialog(
        onDismissRequest = {
            if (!downloading) {
                appUpdater.reset()
                onDismiss()
            }
        },
        title = { Text(stringResource(Res.string.about_update_title, release.version)) },
        text = {
            FocusRingHost {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val versionSummary = stringResource(
                        Res.string.about_update_from,
                        currentVersion,
                        release.version
                    )
                    Text(
                        text = if (assetSizeBytes != null && assetSizeBytes > 0L) {
                            "$versionSummary (${Formatters.bytes(assetSizeBytes)})"
                        } else {
                            versionSummary
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (release.notes.isNotBlank()) {
                        Column(
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .verticalScroll(rememberScrollState())
                        ) {
                            MarkdownText(
                                text = release.notes,
                                onOpenUrl = onOpenUrl
                            )
                        }
                    }

                    when (val state = installState) {
                        UpdateInstallState.Idle -> Unit
                        is UpdateInstallState.Downloading -> {
                            val totalLabel = if (state.totalBytes > 0L) {
                                Formatters.bytes(state.totalBytes)
                            } else {
                                "…"
                            }
                            Text(
                                text = stringResource(
                                    Res.string.about_update_downloading,
                                    Formatters.bytes(state.downloadedBytes),
                                    totalLabel
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (state.progress != null) {
                                LinearProgressIndicator(
                                    progress = { state.progress },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else {
                                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            }
                        }
                        UpdateInstallState.Installing -> {
                            Text(
                                text = stringResource(Res.string.about_update_installing),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        is UpdateInstallState.PermissionRequired -> {
                            Text(
                                text = stringResource(Res.string.about_update_permission_hint),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        is UpdateInstallState.Error -> {
                            Text(
                                text = stringResource(Res.string.about_update_failed, state.message),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                            TextButton(onClick = { onOpenUrl(release.pageUrl) }) {
                                Text(stringResource(Res.string.about_update_open_browser))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            FocusRingHost {
                when (installState) {
                    UpdateInstallState.Idle -> {
                        Button(
                            onClick = {
                                appUpdater.startUpdate(release)
                                if (!appUpdater.supportsInAppInstall) {
                                    onDismiss()
                                }
                            },
                            shapes = ButtonDefaults.shapes()
                        ) {
                            Text(
                                stringResource(
                                    if (appUpdater.supportsInAppInstall) {
                                        Res.string.about_update_now
                                    } else {
                                        Res.string.about_update_download
                                    }
                                )
                            )
                        }
                    }
                    is UpdateInstallState.Downloading -> {
                        Button(
                            onClick = {},
                            enabled = false,
                            shapes = ButtonDefaults.shapes()
                        ) {
                            Text(stringResource(Res.string.about_update_now))
                        }
                    }
                    is UpdateInstallState.PermissionRequired -> {
                        Button(
                            onClick = appUpdater::retryInstall,
                            shapes = ButtonDefaults.shapes()
                        ) {
                            Text(stringResource(Res.string.about_update_install_now))
                        }
                    }
                    UpdateInstallState.Installing -> {
                        Button(
                            onClick = { appUpdater.startUpdate(release) },
                            shapes = ButtonDefaults.shapes()
                        ) {
                            Text(stringResource(Res.string.about_update_install_now))
                        }
                    }
                    is UpdateInstallState.Error -> {
                        Button(
                            onClick = { appUpdater.startUpdate(release) },
                            shapes = ButtonDefaults.shapes()
                        ) {
                            Text(stringResource(Res.string.about_update_retry))
                        }
                    }
                }
            }
        },
        dismissButton = {
            FocusRingHost {
                OutlinedButton(
                    onClick = {
                        appUpdater.reset()
                        onDismiss()
                    },
                    shapes = ButtonDefaults.shapes()
                ) {
                    Text(stringResource(Res.string.about_update_later))
                }
            }
        }
    )
}
