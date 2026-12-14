package com.drdisagree.teledrive.core.media

import com.drdisagree.teledrive.core.crypto.StreamCrypto
import com.drdisagree.teledrive.core.telegram.TelegramClient
import com.drdisagree.teledrive.core.telegram.TelegramFileInfo
import com.drdisagree.teledrive.testing.unused
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StaleLocalCopyTest {

    private val bytes = ByteArray(4096) { it.toByte() }
    private var requested = false

    private val telegram = object : TelegramClient by unused() {
        private fun info() = TelegramFileInfo(
            fileId = 7,
            sizeBytes = bytes.size.toLong(),
            localPath = if (requested) null else "/gone/uploaded-part.bin",
            isDownloadingCompleted = !requested,
            isDownloadingActive = requested,
            downloadOffset = 0,
            downloadedPrefixSize = bytes.size.toLong()
        )

        override suspend fun resolveFile(remoteFileId: String) = info()

        override suspend fun getFileInfo(fileId: Int) = info()

        override suspend fun requestFileRange(fileId: Int, offset: Long, limit: Long) {
            requested = true
        }

        override suspend fun readFilePart(fileId: Int, offset: Long, count: Long): ByteArray {
            if (!requested) error("File is not inside the cache")
            return bytes.copyOfRange(offset.toInt(), (offset + count).toInt())
        }

        override fun fileUpdates(fileId: Int): Flow<TelegramFileInfo> = emptyFlow()

        override suspend fun cancelFileDownload(fileId: Int) = Unit
    }

    @Test
    fun `a file uploaded from this device whose local copy is gone is downloaded again`() =
        runBlocking {
            val source = TelegramMediaByteSource(telegram, "remote")

            val read = source.read(0, 1024)

            assertTrue(requested)
            assertArrayEquals(bytes.copyOfRange(0, 1024), read)
        }

    @Test
    fun `a split part uploaded from this device whose local copy is gone is downloaded again`() =
        runBlocking {
            val parts = listOf(MediaPart("remote", 0, bytes.size.toLong()))
            val source = PartedMediaByteSource(telegram, StreamCrypto(), parts, false, null)

            val read = source.read(512, 1024)

            assertTrue(requested)
            assertArrayEquals(bytes.copyOfRange(512, 1536), read)
        }

    @Test
    fun `partial interrupted download whose range extends past prefix re-requests download instead of stalling`() =
        runBlocking {
            var active = false
            var prefix = 512L
            var retriedFrom = -1L
            val partialTelegram = object : TelegramClient by unused() {
                private fun info() = TelegramFileInfo(
                    fileId = 9,
                    sizeBytes = bytes.size.toLong(),
                    localPath = "/cache/partial-video.bin",
                    isDownloadingCompleted = false,
                    isDownloadingActive = active,
                    downloadOffset = 0L,
                    downloadedPrefixSize = prefix
                )

                override suspend fun resolveFile(remoteFileId: String) = info()
                override suspend fun getFileInfo(fileId: Int) = info()
                override suspend fun requestFileRange(fileId: Int, offset: Long, limit: Long) {
                    retriedFrom = offset
                    active = true
                    prefix = bytes.size.toLong()
                }
                override suspend fun readFilePart(fileId: Int, offset: Long, count: Long): ByteArray =
                    if (offset + count <= prefix) {
                        bytes.copyOfRange(offset.toInt(), (offset + count).toInt())
                    } else {
                        ByteArray(0)
                    }
                override fun fileUpdates(fileId: Int): Flow<TelegramFileInfo> = emptyFlow()
                override suspend fun cancelFileDownload(fileId: Int) = Unit
            }

            val source = TelegramMediaByteSource(partialTelegram, "remote-vid")
            // First resolve starts active download, then download stalls mid-stream at prefix=512.
            source.size()
            active = false
            prefix = 512L
            retriedFrom = -1L

            val read = source.read(400, 624)

            assertTrue(retriedFrom == 400L)
            assertArrayEquals(bytes.copyOfRange(400, 1024), read)
        }
}
