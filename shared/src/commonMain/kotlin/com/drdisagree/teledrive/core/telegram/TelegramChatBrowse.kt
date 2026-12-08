package com.drdisagree.teledrive.core.telegram

enum class TelegramChatKind {
    SAVED_MESSAGES,
    PRIVATE,
    GROUP,
    CHANNEL
}

data class TelegramChatSummary(
    val chatId: Long,
    val title: String,
    val kind: TelegramChatKind
)

data class TelegramChatMediaItem(
    val chatId: Long,
    val messageId: Long,
    val fileName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val dateEpochSeconds: Long,
    val remoteFileId: String
)
