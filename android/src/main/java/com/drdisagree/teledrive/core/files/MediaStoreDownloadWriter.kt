package com.drdisagree.teledrive.core.files

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.MediaStore
import androidx.annotation.RequiresApi
import com.drdisagree.teledrive.core.common.SafeLog
import java.io.File
import java.io.OutputStream

/**
 * Downloads/TeleDrive survives uninstall and gets indexed; MediaStore owns the entry from Android
 * 10, older releases write directly.
 */
class MediaStoreDownloadWriter(
    private val context: Context
) : DownloadWriter {

    /**
     * [folderPath] mirrors the drive folder, so downloading a folder recreates its tree; null when
     * the copy could not be written.
     */
    override fun write(
        fileName: String,
        mimeType: String,
        folderPath: String?,
        body: (OutputStream) -> Unit
    ): String? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            writeThroughMediaStore(fileName, mimeType, folderPath, body)
        } else {
            writeDirectly(fileName, folderPath, body)
        }

    override fun openPartial(
        fileName: String,
        mimeType: String,
        folderPath: String?,
        token: String?
    ): PartialDownload? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStorePartialDownload.open(
                context.contentResolver,
                fileName,
                mimeType,
                relativePath(folderPath),
                token
            )
        } else {
            FilePartialDownload.open(directoryFor(folderPath), fileName, token)
        }
    }.onFailure { SafeLog.w(TAG, "Could not open a partial download", it) }.getOrNull()

    override fun freeBytes(folderPath: String?): Long? = runCatching {
        StatFs(Environment.getExternalStorageDirectory().path).availableBytes
    }.getOrNull()

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun writeThroughMediaStore(
        fileName: String,
        mimeType: String,
        folderPath: String?,
        body: (OutputStream) -> Unit
    ): String? {
        val collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
            put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
            put(MediaStore.MediaColumns.RELATIVE_PATH, relativePath(folderPath))
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }

        val resolver = context.contentResolver
        val uri = runCatching { resolver.insert(collection, values) }.getOrNull() ?: return null

        val written = runCatching {
            resolver.openOutputStream(uri)?.use(body) ?: error("No output stream")
        }.isSuccess

        if (!written) {
            runCatching { resolver.delete(uri, null, null) }
            return null
        }

        runCatching {
            resolver.update(
                uri,
                ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) },
                null,
                null
            )
        }

        return resolver.query(
            uri,
            arrayOf(MediaStore.MediaColumns.DATA),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        } ?: uri.toString()
    }

    private fun writeDirectly(
        fileName: String,
        folderPath: String?,
        body: (OutputStream) -> Unit
    ): String? {
        val root = rootDirectory()
        val directory = directoryFor(folderPath)
        if (!directory.exists() && !directory.mkdirs()) return null

        val safeName = FileNameUtils.sanitize(fileName)
        val existingNames = directory.list()?.toSet().orEmpty()
        val target = File(directory, FileNameUtils.uniqueName(safeName) { it in existingNames })
        val rootCanonical = runCatching { root.canonicalPath }.getOrNull() ?: return null
        val targetCanonical = runCatching { target.canonicalPath }.getOrNull() ?: return null
        if (targetCanonical != rootCanonical && !targetCanonical.startsWith(rootCanonical + File.separator)) {
            SafeLog.w(TAG, "Rejected download outside TeleBaksho downloads folder")
            return null
        }
        return runCatching {
            target.outputStream().buffered().use(body)
            target.absolutePath
        }.getOrElse {
            SafeLog.w(TAG, "Download write failed", it)
            target.delete()
            null
        }
    }

    private fun rootDirectory(): File = File(
        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
        FOLDER_NAME
    )

    private fun directoryFor(folderPath: String?): File {
        val root = rootDirectory()
        val segments = FileNameUtils.sanitizePathSegments(folderPath)
        if (segments.isEmpty()) return root
        val resolved = segments.fold(root) { parent, segment -> File(parent, segment) }
        val rootCanonical = runCatching { root.canonicalPath }.getOrNull() ?: return root
        val resolvedCanonical = runCatching { resolved.canonicalPath }.getOrNull() ?: return root
        return if (resolvedCanonical == rootCanonical || resolvedCanonical.startsWith(rootCanonical + File.separator)) {
            resolved
        } else {
            root
        }
    }

    private fun relativePath(folderPath: String?): String {
        val segments = FileNameUtils.sanitizePathSegments(folderPath)
        if (segments.isEmpty()) return RELATIVE_PATH
        return "$RELATIVE_PATH/${segments.joinToString("/")}"
    }

    private companion object {
        const val TAG = "DownloadWriter"
        const val FOLDER_NAME = "TeleBaksho"
        val RELATIVE_PATH = "${Environment.DIRECTORY_DOWNLOADS}/$FOLDER_NAME"
    }
}
