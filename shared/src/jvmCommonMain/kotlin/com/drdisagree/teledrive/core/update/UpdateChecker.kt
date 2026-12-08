package com.drdisagree.teledrive.core.update

import com.drdisagree.teledrive.core.common.SafeLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL

/**
 * Checks public GitHub Releases on Ton261/TeleBaksho for a newer release and matches
 * platform-specific downloadable assets (ABI-split Android APKs or desktop installers).
 */
class UpdateChecker(
    private val currentVersion: String,
    private val releasesUrl: String = DEFAULT_RELEASES_URL
) {

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun check(): UpdateCheckResult = withContext(Dispatchers.IO) {
        val payload = when (val fetch = fetchLatest()) {
            is FetchOutcome.Success -> fetch.body
            FetchOutcome.NotFound -> return@withContext UpdateCheckResult.UpToDate
            FetchOutcome.Error -> return@withContext UpdateCheckResult.Failed
        }
        evaluatePayload(payload)
    }

    suspend fun newerRelease(): AppRelease? =
        (check() as? UpdateCheckResult.Available)?.release

    internal fun evaluatePayload(payload: String): UpdateCheckResult {
        val release = runCatching {
            json.decodeFromString(GitHubRelease.serializer(), payload)
        }.onFailure {
            SafeLog.w(TAG, "Update payload parse failed", it)
        }.getOrNull() ?: return UpdateCheckResult.Failed

        if (release.draft || release.preRelease) return UpdateCheckResult.UpToDate
        val latest = release.tag.removePrefix("v").trim()
        if (!isNewer(latest, currentVersion)) return UpdateCheckResult.UpToDate

        return UpdateCheckResult.Available(
            AppRelease(
                version = latest,
                notes = release.body.orEmpty().trim(),
                pageUrl = release.pageUrl,
                assets = release.assets.map { asset ->
                    ReleaseAsset(
                        name = asset.name,
                        downloadUrl = asset.downloadUrl,
                        sizeBytes = asset.size
                    )
                }
            )
        )
    }

    private sealed interface FetchOutcome {
        data class Success(val body: String) : FetchOutcome
        data object NotFound : FetchOutcome
        data object Error : FetchOutcome
    }

    private fun fetchLatest(): FetchOutcome {
        val connection = (URL(releasesUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", USER_AGENT)
        }
        return try {
            val code = connection.responseCode
            when {
                code == HttpURLConnection.HTTP_NOT_FOUND -> FetchOutcome.NotFound
                code != HttpURLConnection.HTTP_OK -> {
                    SafeLog.w(TAG, "Update check HTTP $code")
                    FetchOutcome.Error
                }
                else -> FetchOutcome.Success(
                    connection.inputStream.bufferedReader().use { it.readText() }
                )
            }
        } catch (t: Throwable) {
            SafeLog.w(TAG, "Update check failed", t)
            FetchOutcome.Error
        } finally {
            connection.disconnect()
        }
    }

    /** Compares dotted numbers so 1.10 counts as newer than 1.9. */
    private fun isNewer(candidate: String, current: String): Boolean {
        val left = candidate.numbers()
        val right = current.removePrefix("v").numbers()
        if (left.isEmpty()) return false
        for (index in 0 until maxOf(left.size, right.size)) {
            val a = left.getOrElse(index) { 0 }
            val b = right.getOrElse(index) { 0 }
            if (a != b) return a > b
        }
        return false
    }

    private fun String.numbers(): List<Int> = split('.', '-', '_')
        .mapNotNull { part -> part.takeWhile(Char::isDigit).toIntOrNull() }

    companion object {
        private const val TAG = "UpdateChecker"
        const val DEFAULT_RELEASES_URL =
            "https://api.github.com/repos/Ton261/TeleBaksho/releases/latest"
        private const val USER_AGENT = "TeleBaksho"
        private const val TIMEOUT_MS = 15_000

        /**
         * Selects the best APK asset matching [supportedAbis] in preference order, falling back to
         * a universal APK and then the first available `.apk`.
         */
        fun selectBestAndroidAsset(
            release: AppRelease,
            supportedAbis: List<String>
        ): ReleaseAsset? {
            val apks = release.assets.filter { it.name.endsWith(".apk", ignoreCase = true) }
            if (apks.isEmpty()) return null
            for (abi in supportedAbis) {
                apks.firstOrNull { it.name.contains(abi, ignoreCase = true) }?.let { return it }
            }
            apks.firstOrNull { it.name.contains("universal", ignoreCase = true) }?.let { return it }
            return apks.firstOrNull()
        }

        /** Selects the best desktop installer asset for [osName]. */
        fun selectBestDesktopAsset(
            release: AppRelease,
            osName: String
        ): ReleaseAsset? {
            val lower = osName.lowercase()
            val extensions = when {
                "win" in lower -> listOf(".msi", ".exe", ".zip")
                "mac" in lower -> listOf(".dmg", ".pkg", ".zip")
                else -> listOf(".deb", ".appimage", ".rpm", ".tar.gz")
            }
            for (ext in extensions) {
                release.assets.firstOrNull { it.name.endsWith(ext, ignoreCase = true) }
                    ?.let { return it }
            }
            return null
        }
    }
}
