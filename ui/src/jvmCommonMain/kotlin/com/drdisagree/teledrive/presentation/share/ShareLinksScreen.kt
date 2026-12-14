package com.drdisagree.teledrive.presentation.share

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.AddLink
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drdisagree.teledrive.core.crypto.EncryptedShareEngine
import com.drdisagree.teledrive.core.crypto.ShareLinkRecord
import com.drdisagree.teledrive.presentation.common.Formatters
import com.drdisagree.teledrive.presentation.components.ResponsiveScreenContainer
import com.drdisagree.teledrive.presentation.platform.LocalFilePicker
import com.drdisagree.teledrive.presentation.platform.LocalFileSharer
import com.drdisagree.teledrive.presentation.platform.PickResult
import com.drdisagree.teledrive.presentation.theme.TeleBakshoPalette
import com.drdisagree.teledrive.resources.Res
import com.drdisagree.teledrive.resources.common_back
import com.drdisagree.teledrive.resources.common_cancel
import com.drdisagree.teledrive.resources.common_create
import com.drdisagree.teledrive.resources.common_delete
import com.drdisagree.teledrive.resources.common_share
import com.drdisagree.teledrive.resources.share_links_active
import com.drdisagree.teledrive.resources.share_links_copy_key
import com.drdisagree.teledrive.resources.share_links_create_button
import com.drdisagree.teledrive.resources.share_links_create_title
import com.drdisagree.teledrive.resources.share_links_created
import com.drdisagree.teledrive.resources.share_links_empty_subtitle
import com.drdisagree.teledrive.resources.share_links_empty_title
import com.drdisagree.teledrive.resources.share_links_expired
import com.drdisagree.teledrive.resources.share_links_expiry_label
import com.drdisagree.teledrive.resources.share_links_key_copied
import com.drdisagree.teledrive.resources.share_links_passphrase_hint
import com.drdisagree.teledrive.resources.share_links_revoke
import com.drdisagree.teledrive.resources.share_links_revoked
import com.drdisagree.teledrive.resources.share_links_revoked_toast
import com.drdisagree.teledrive.resources.share_links_subtitle
import com.drdisagree.teledrive.resources.share_links_title
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareLinksScreen(
    onBack: () -> Unit
) {
    val engine = koinInject<EncryptedShareEngine>()
    val filePicker = LocalFilePicker.current
    val fileSharer = LocalFileSharer.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var shares by remember { mutableStateOf<List<ShareLinkRecord>>(emptyList()) }
    var working by remember { mutableStateOf(false) }

    var pendingFile by remember { mutableStateOf<File?>(null) }
    var expiryHours by remember { mutableStateOf<Int?>(24) }
    var passphrase by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        shares = engine.listShares()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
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
                    Column {
                        Text(
                            text = stringResource(Res.string.share_links_title),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold)
                        )
                        Text(
                            text = stringResource(Res.string.share_links_subtitle),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        }
    ) { padding ->
        ResponsiveScreenContainer(maxWidth = 900.dp) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = padding.calculateTopPadding())
        ) {
            if (working) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "create-card") {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = TeleBakshoPalette.JetBlack,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(TeleBakshoPalette.Cobalt.copy(alpha = 0.25f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Shield,
                                        contentDescription = null,
                                        tint = Color(0xFF7CB7FF),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "AES-256-GCM · Offline WebCrypto",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "Create self-destructing encrypted share bundles that recipients unlock directly in their browser — zero cloud server sees your file.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.72f)
                            )
                            Spacer(Modifier.height(14.dp))
                            Button(
                                enabled = !working,
                                onClick = {
                                    filePicker.pick { pick ->
                                        val pickedPath = (pick as? PickResult.Picked)?.path ?: return@pick
                                        pendingFile = File(pickedPath)
                                        expiryHours = 24
                                        passphrase = ""
                                    }
                                },
                                shape = RoundedCornerShape(100),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.AddLink, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(stringResource(Res.string.share_links_create_button))
                            }
                        }
                    }
                }

                if (shares.isEmpty()) {
                    item(key = "empty") {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Link,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    text = stringResource(Res.string.share_links_empty_title),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = stringResource(Res.string.share_links_empty_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(shares, key = { it.id }) { share ->
                        ShareRecordCard(
                            record = share,
                            onCopyKey = {
                                clipboard.setText(AnnotatedString(share.unlockKey))
                                scope.launch {
                                    snackbarHostState.showSnackbar(getString(Res.string.share_links_key_copied))
                                }
                            },
                            onShareBundle = {
                                if (File(share.bundlePath).isFile) {
                                    fileSharer.share(
                                        paths = listOf(share.bundlePath),
                                        mimeType = "text/html",
                                        chooserTitle = share.fileName
                                    )
                                }
                            },
                            onRevoke = {
                                scope.launch {
                                    shares = engine.revokeShare(share.id)
                                    snackbarHostState.showSnackbar(getString(Res.string.share_links_revoked_toast))
                                }
                            },
                            onDelete = {
                                scope.launch {
                                    shares = engine.deleteShare(share.id)
                                }
                            }
                        )
                    }
                }
            }
        }
        }
    }

    pendingFile?.let { file ->
        AlertDialog(
            onDismissRequest = { pendingFile = null },
            title = { Text(stringResource(Res.string.share_links_create_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "${file.name} (${Formatters.bytes(file.length())})",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(Res.string.share_links_expiry_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(1 to "1h", 24 to "24h", 168 to "7d", null to "Never").forEach { (hrs, label) ->
                            FilterChip(
                                selected = expiryHours == hrs,
                                onClick = { expiryHours = hrs },
                                label = { Text(label, fontSize = 12.sp) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = passphrase,
                        onValueChange = { passphrase = it },
                        label = { Text(stringResource(Res.string.share_links_passphrase_hint)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val target = file
                        val hours = expiryHours
                        val pass = passphrase
                        pendingFile = null
                        scope.launch {
                            working = true
                            val result = engine.createEncryptedShare(
                                sourceFile = target,
                                displayName = target.name,
                                mimeType = "application/octet-stream",
                                expiryHours = hours,
                                customPassphrase = pass.takeIf { it.isNotBlank() }
                            )
                            working = false
                            result.onSuccess { created ->
                                shares = engine.listShares()
                                clipboard.setText(AnnotatedString(created.unlockKey))
                                snackbarHostState.showSnackbar(getString(Res.string.share_links_created))
                                fileSharer.share(
                                    paths = listOf(created.bundlePath),
                                    mimeType = "text/html",
                                    chooserTitle = created.fileName
                                )
                            }.onFailure { err ->
                                snackbarHostState.showSnackbar(err.message ?: "Failed to create share")
                            }
                        }
                    }
                ) {
                    Text(stringResource(Res.string.common_create))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingFile = null }) {
                    Text(stringResource(Res.string.common_cancel))
                }
            }
        )
    }
}

@Composable
private fun ShareRecordCard(
    record: ShareLinkRecord,
    onCopyKey: () -> Unit,
    onShareBundle: () -> Unit,
    onRevoke: () -> Unit,
    onDelete: () -> Unit
) {
    val expired = record.isExpired()
    val bundleReady = record.active && !expired && File(record.bundlePath).isFile
    val (statusLabel, statusColor) = when {
        !record.active -> stringResource(Res.string.share_links_revoked) to MaterialTheme.colorScheme.error
        expired -> stringResource(Res.string.share_links_expired) to Color(0xFFD97706)
        else -> stringResource(Res.string.share_links_active) to TeleBakshoPalette.Emerald
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(statusColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (record.passwordProtected) Icons.Filled.Lock else Icons.Filled.Link,
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = record.fileName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val expiryText = record.expiresAtMs?.let { ts ->
                        "Expires " + SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(ts))
                    } ?: "No expiry"
                    Text(
                        text = "${Formatters.bytes(record.fileSizeBytes)} · $expiryText",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(100),
                    color = statusColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            if (bundleReady) {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onCopyKey,
                        shape = RoundedCornerShape(100),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(stringResource(Res.string.share_links_copy_key), fontSize = 12.sp)
                    }
                    Button(
                        onClick = onShareBundle,
                        shape = RoundedCornerShape(100),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(stringResource(Res.string.common_share), fontSize = 12.sp)
                    }
                    IconButton(onClick = onRevoke) {
                        Icon(
                            imageVector = Icons.Filled.Block,
                            contentDescription = stringResource(Res.string.share_links_revoke),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            } else {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDelete) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(Res.string.common_delete))
                    }
                }
            }
        }
    }
}
