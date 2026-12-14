package com.drdisagree.teledrive.presentation.common

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.drdisagree.teledrive.core.files.FileNameUtils
import java.io.File

/**
 * Files only in Telegram cannot be shared, so callers filter first and tell the user what is
 * missing. Files outside our least-privilege FileProvider roots are staged under cache/exports/.
 */
fun shareLocalFiles(
    context: Context,
    paths: List<String>,
    mimeType: String,
    chooserTitle: String
) {
    if (paths.isEmpty()) return
    val authority = "${context.packageName}.fileprovider"
    val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
    val uris = ArrayList(
        paths.mapNotNull { path ->
            val source = File(path)
            if (!source.isFile) return@mapNotNull null
            runCatching {
                FileProvider.getUriForFile(context, authority, source)
            }.getOrElse {
                val safeName = FileNameUtils.sanitize(source.name)
                val staged = File(exportsDir, safeName)
                runCatching {
                    source.copyTo(staged, overwrite = true)
                    FileProvider.getUriForFile(context, authority, staged)
                }.getOrNull()
            }
        }
    )
    if (uris.isEmpty()) return
    val intent = if (uris.size == 1) {
        Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uris.first())
        }
    } else {
        Intent(Intent.ACTION_SEND_MULTIPLE).apply {
            type = mimeType
            putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
        }
    }
    intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    context.startActivity(
        Intent.createChooser(intent, chooserTitle)
    )
}
