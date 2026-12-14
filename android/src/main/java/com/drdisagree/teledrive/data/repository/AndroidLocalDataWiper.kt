package com.drdisagree.teledrive.data.repository

import android.content.Context
import com.drdisagree.teledrive.core.common.SafeLog
import com.drdisagree.teledrive.core.crypto.WrappedKeyRepository
import com.drdisagree.teledrive.data.local.database.TeleDriveDatabase
import com.drdisagree.teledrive.domain.repository.CacheRepository
import java.io.File

/**
 * Rows point at messages in a channel the next account cannot read, so logging out leaves no index,
 * wrapped keys, cached previews, or plaintext thumbnails behind; Telegram files stay untouched.
 */
class AndroidLocalDataWiper(
    private val context: Context,
    private val database: TeleDriveDatabase,
    private val cacheRepository: CacheRepository,
    private val wrappedKeyRepository: WrappedKeyRepository
) : LocalDataWiper {

    override suspend fun wipe() {
        runCatching { wrappedKeyRepository.clear() }
            .onFailure { SafeLog.w(TAG, "Key wipe failed during logout", it) }

        runCatching { cacheRepository.clearAll() }
            .onFailure { SafeLog.w(TAG, "Cache clear failed during wipe", it) }

        runCatching { database.clearAllTables() }
            .onFailure { SafeLog.w(TAG, "Database clear failed during wipe", it) }

        for (name in FILES_DIRECTORIES) {
            runCatching { File(context.filesDir, name).deleteRecursively() }
        }
        for (name in CACHE_DIRECTORIES) {
            runCatching { File(context.cacheDir, name).deleteRecursively() }
        }
        SafeLog.d(TAG, "Local drive data cleared")
    }

    private companion object {
        const val TAG = "LocalDataWiper"
        val FILES_DIRECTORIES = listOf("imports", "notes", "logs", "keys", "previews", "people", "shares", "extracted")
        val CACHE_DIRECTORIES = listOf(
            "previews",
            "thumbnails",
            "upload-thumbs",
            "parts",
            "staging",
            "assembly",
            "picked-images",
            "updates",
            "exports"
        )
    }
}
