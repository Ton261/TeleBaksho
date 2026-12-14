package com.drdisagree.teledrive.core.files

import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Pure-JVM ZIP archive utility with Zip-Slip path-traversal protection and bounded extraction.
 */
object ArchiveTool {

    private const val BUFFER_SIZE = 16 * 1024
    private const val MAX_ENTRIES = 5_000
    private const val MAX_EXTRACTED_BYTES = 512L * 1024 * 1024

    fun compressFiles(sources: List<File>, outputZip: File): Int {
        val valid = sources.filter { it.isFile && it.canRead() }
        if (valid.isEmpty()) return 0
        outputZip.parentFile?.mkdirs()
        val usedNames = mutableSetOf<String>()
        var count = 0
        ZipOutputStream(BufferedOutputStream(FileOutputStream(outputZip))).use { zos ->
            val buf = ByteArray(BUFFER_SIZE)
            for (src in valid) {
                val baseName = FileNameUtils.sanitize(src.name)
                val entryName = FileNameUtils.uniqueName(baseName) { it in usedNames }
                usedNames += entryName
                zos.putNextEntry(ZipEntry(entryName))
                BufferedInputStream(FileInputStream(src)).use { input ->
                    while (true) {
                        val n = input.read(buf)
                        if (n <= 0) break
                        zos.write(buf, 0, n)
                    }
                }
                zos.closeEntry()
                count++
            }
        }
        return count
    }

    fun extractZipSafely(zipFile: File, targetDir: File): Int {
        if (!zipFile.isFile || !zipFile.canRead()) return 0
        targetDir.mkdirs()
        val targetCanonical = targetDir.canonicalPath
        var extractedCount = 0
        var totalBytes = 0L
        val buf = ByteArray(BUFFER_SIZE)

        ZipInputStream(BufferedInputStream(FileInputStream(zipFile))).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                if (extractedCount >= MAX_ENTRIES) break
                val segments = FileNameUtils.sanitizePathSegments(entry.name)
                if (segments.isEmpty()) {
                    zis.closeEntry()
                    entry = zis.nextEntry
                    continue
                }
                val dest = segments.fold(targetDir) { acc, seg -> File(acc, seg) }
                val destCanonical = dest.canonicalPath
                if (destCanonical != targetCanonical &&
                    !destCanonical.startsWith(targetCanonical + File.separator)
                ) {
                    // Zip-Slip attempt blocked
                    zis.closeEntry()
                    entry = zis.nextEntry
                    continue
                }
                if (entry.isDirectory) {
                    dest.mkdirs()
                } else {
                    dest.parentFile?.mkdirs()
                    BufferedOutputStream(FileOutputStream(dest)).use { output ->
                        while (true) {
                            val n = zis.read(buf)
                            if (n <= 0) break
                            totalBytes += n
                            if (totalBytes > MAX_EXTRACTED_BYTES) {
                                error("Archive exceeds safe extraction limit")
                            }
                            output.write(buf, 0, n)
                        }
                    }
                    extractedCount++
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }
        return extractedCount
    }
}
