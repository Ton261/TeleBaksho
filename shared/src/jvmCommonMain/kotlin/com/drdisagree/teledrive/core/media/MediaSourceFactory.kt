package com.drdisagree.teledrive.core.media

import com.drdisagree.teledrive.core.crypto.CryptoKeys
import com.drdisagree.teledrive.core.crypto.StreamCrypto
import com.drdisagree.teledrive.core.crypto.WrappedKeyRepository
import com.drdisagree.teledrive.core.telegram.TelegramClient
import com.drdisagree.teledrive.data.local.dao.FilePartDao
import com.drdisagree.teledrive.domain.model.DriveFile

class MediaSourceFactory(
    private val telegramClient: TelegramClient,
    private val streamCrypto: StreamCrypto,
    private val wrappedKeyRepository: WrappedKeyRepository,
    private val filePartDao: FilePartDao
) {

    suspend fun sourceFor(file: DriveFile): MediaByteSource? {
        val remoteFileId = file.remoteFileId ?: return null
        val stored = filePartDao.partsOf(file.id)
        val parts = stored.mapNotNull { part ->
            part.remoteFileId?.let { MediaPart(it, part.plainOffset, part.plainSize) }
        }
        if (parts.size != stored.size) return null
        return when {
            parts.isNotEmpty() -> sourceFor(remoteFileId, parts, file.isEncrypted, file.chatId, file.messageId)
            file.isEncrypted -> sourceFor(
                remoteFileId,
                listOf(MediaPart(remoteFileId, 0, file.sizeBytes)),
                encrypted = true,
                chatId = file.chatId,
                messageId = file.messageId
            )

            else -> sourceFor(remoteFileId, emptyList(), encrypted = false, chatId = file.chatId, messageId = file.messageId)
        }
    }

    fun sourceFor(
        remoteFileId: String,
        parts: List<MediaPart>,
        encrypted: Boolean,
        chatId: Long? = null,
        messageId: Long? = null
    ): MediaByteSource? {
        if (parts.isEmpty()) return TelegramMediaByteSource(telegramClient, remoteFileId, chatId, messageId)
        val key = if (encrypted) wrappedKeyRepository.get(CryptoKeys.CONTENT) ?: return null else null
        return PartedMediaByteSource(
            telegramClient = telegramClient,
            streamCrypto = streamCrypto,
            parts = parts,
            encrypted = encrypted,
            contentKey = key
        )
    }
}
