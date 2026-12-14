package com.drdisagree.teledrive.core.security

import com.drdisagree.teledrive.core.crypto.CredentialCipher
import com.drdisagree.teledrive.core.crypto.EncryptedShareEngine
import com.drdisagree.teledrive.core.crypto.KeyBackupCodec
import com.drdisagree.teledrive.core.crypto.PassphraseKdf
import com.drdisagree.teledrive.core.crypto.SecureFileDeleter
import com.drdisagree.teledrive.core.crypto.StreamCrypto
import com.drdisagree.teledrive.core.files.AppStoragePaths
import com.drdisagree.teledrive.core.files.ArchiveTool
import com.drdisagree.teledrive.core.files.FileNameUtils
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import com.drdisagree.teledrive.core.media.LocalStreamServer
import com.drdisagree.teledrive.core.telegram.TelegramCredentials
import com.drdisagree.teledrive.domain.model.UserPreferences
import com.drdisagree.teledrive.domain.repository.SettingsRepository
import java.io.File
import java.nio.ByteBuffer
import java.security.SecureRandom
import kotlin.io.path.createTempDirectory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SecurityHardeningTest {

    @Test
    fun fileNameUtilsRejectsTraversalSegments() {
        assertEquals("unnamed", FileNameUtils.sanitize(".."))
        assertEquals("unnamed", FileNameUtils.sanitize("."))
        assertEquals("unnamed", FileNameUtils.sanitize("..."))
        assertEquals("foo", FileNameUtils.sanitize("foo. "))
        assertEquals(
            listOf("safe", "folder"),
            FileNameUtils.sanitizePathSegments("../safe/./../folder")
        )
    }

    @Test
    fun secureFileDeleterDeletesPopulatedFile() {
        val dir = createTempDirectory("sec-del").toFile()
        try {
            val file = File(dir, "secret.bin")
            file.writeBytes(ByteArray(4096) { 0x42 })
            assertTrue(file.exists())
            assertTrue(SecureFileDeleter().delete(file))
            assertFalse(file.exists())
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun streamCryptoRoundTripsEmptyPlaintext() {
        val crypto = StreamCrypto()
        val key = ByteArray(32).also { SecureRandom().nextBytes(it) }
        val sealed = crypto.encryptBytes(key, ByteArray(0))
        val opened = crypto.decryptBytes(key, sealed)
        assertArrayEquals(ByteArray(0), opened)
    }

    @Test
    fun keyBackupCodecRejectsMalformedHintLength() {
        val codec = KeyBackupCodec(PassphraseKdf(), StreamCrypto())
        val malformed = ByteBuffer.allocate(4 + 1 + 4 + 16 + 2)
            .put(byteArrayOf(0x54, 0x44, 0x4B, 0x42))
            .put(1)
            .putInt(310_000)
            .put(ByteArray(16))
            .putShort((-1).toShort())
            .array()
        assertNull(codec.readInfo(malformed))

        val huge = ByteBuffer.allocate(4 + 1 + 4 + 16 + 2)
            .put(byteArrayOf(0x54, 0x44, 0x4B, 0x42))
            .put(1)
            .putInt(310_000)
            .put(ByteArray(16))
            .putShort(2000.toShort())
            .array()
        assertNull(codec.readInfo(huge))
    }

    @Test
    fun appLockManagerLocksOnColdStartAndRespectsBootClockTimeout() = runBlocking {
        var fakeClockMs = 1_000L
        val prefs = MutableStateFlow(UserPreferences(appLockEnabled = true, autoLockTimeoutMinutes = 5))
        val repo = object : SettingsRepository {
            override val preferences: Flow<UserPreferences> = prefs
            override suspend fun update(transform: (UserPreferences) -> UserPreferences) {
                prefs.value = transform(prefs.value)
            }
            override suspend fun hasStoredTelegramCredentials(): Boolean = false
            override suspend fun getTelegramCredentials(): TelegramCredentials? = null
            override suspend fun setTelegramCredentials(credentials: TelegramCredentials) = Unit
            override suspend fun clearTelegramCredentials() = Unit
        }

        val manager = AppLockManager(repo, elapsedRealtimeMs = { fakeClockMs })
        assertFalse(manager.unlockedThisSession.value)

        manager.onAppStarted()
        assertTrue(manager.locked.value)

        manager.unlock()
        assertFalse(manager.locked.value)
        assertTrue(manager.unlockedThisSession.value)

        manager.onAppStopped()
        // Advance 6 minutes across deep sleep
        fakeClockMs += 6 * 60_000L
        manager.onAppStarted()
        assertTrue(manager.locked.value)
        assertFalse(manager.unlockedThisSession.value)
    }

    @Test
    fun localStreamServerRejectsZeroAndNegativeSuffixRange() {
        val server = LocalStreamServer()
        assertNull(server.parseRange("bytes=-0", 1024))
        assertNull(server.parseRange("bytes=-", 1024))
        assertEquals(1014L..1023L, server.parseRange("bytes=-10", 1024))
        assertEquals(0L..99L, server.parseRange("bytes=0-99", 1024))
    }

    @Test
    fun archiveToolCompressesAndBlocksZipSlip() {
        val dir = createTempDirectory("zip-test").toFile()
        try {
            val sample = File(dir, "note.txt").apply { writeText("TeleBaksho secure archive") }
            val zip = File(dir, "bundle.zip")
            assertEquals(1, ArchiveTool.compressFiles(listOf(sample), zip))
            assertTrue(zip.isFile && zip.length() > 0L)

            val evilZip = File(dir, "evil.zip")
            ZipOutputStream(evilZip.outputStream()).use { zos ->
                zos.putNextEntry(ZipEntry("../../outside.txt"))
                zos.write("escape".toByteArray())
                zos.closeEntry()
                zos.putNextEntry(ZipEntry("inside/ok.txt"))
                zos.write("safe".toByteArray())
                zos.closeEntry()
            }
            val outDir = File(dir, "out")
            val count = ArchiveTool.extractZipSafely(evilZip, outDir)
            assertTrue(count >= 1)
            assertFalse(File(dir.parentFile, "outside.txt").exists())
            assertTrue(File(outDir, "inside/ok.txt").isFile)
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun encryptedShareEngineCreatesPersistsAndRevokesBundle() = runBlocking {
        val dir = createTempDirectory("share-test").toFile()
        try {
            val paths = object : AppStoragePaths {
                override val filesDir: File = File(dir, "files").apply { mkdirs() }
                override val cacheDir: File = File(dir, "cache").apply { mkdirs() }
                override val externalCacheDir: File? = null
                override val externalStorageRoot: File? = null
            }
            val fakeCipher = object : CredentialCipher {
                override fun encrypt(plaintext: ByteArray): ByteArray = plaintext.reversedArray()
                override fun decrypt(ciphertext: ByteArray): ByteArray = ciphertext.reversedArray()
            }
            val engine = EncryptedShareEngine(paths, fakeCipher, SecureFileDeleter())
            val source = File(dir, "secret.txt").apply { writeText("TeleBaksho Zero-Knowledge Share") }

            val created = engine.createEncryptedShare(
                sourceFile = source,
                displayName = "secret.txt",
                mimeType = "text/plain",
                expiryHours = 24,
                customPassphrase = null
            ).getOrThrow()

            val bundle = File(created.bundlePath)
            assertTrue(created.active)
            assertTrue(created.unlockKey.length >= 32)
            assertTrue(bundle.isFile && bundle.readText().contains("crypto.subtle.decrypt"))
            assertEquals(1, engine.listShares().size)

            val afterRevoke = engine.revokeShare(created.id)
            assertFalse(afterRevoke.first().active)
            assertFalse(bundle.exists())
        } finally {
            dir.deleteRecursively()
        }
    }
}
