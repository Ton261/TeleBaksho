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
                code == HttpURLConnection.HTTP_OK -> FetchOutcome.Success(
                    connection.inputStream.bufferedReader().use { it.readText() }
                )
                releasesUrl == DEFAULT_RELEASES_URL -> fetchViaWebFallback()
                    ?: if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                        FetchOutcome.NotFound
                    } else {
                        SafeLog.w(TAG, "Update check HTTP $code")
                        FetchOutcome.Error
                    }
                code == HttpURLConnection.HTTP_NOT_FOUND -> FetchOutcome.NotFound
                else -> {
                    SafeLog.w(TAG, "Update check HTTP $code")
                    FetchOutcome.Error
                }
            }
        } catch (t: Throwable) {
            if (releasesUrl == DEFAULT_RELEASES_URL) {
                fetchViaWebFallback()?.let { return it }
            }
            SafeLog.w(TAG, "Update check failed", t)
            FetchOutcome.Error
        } finally {
            connection.disconnect()
        }
    }

    /**
     * Unauthenticated api.github.com calls hit HTTP 403 rate limits on shared networks; GitHub's
     * web release redirect + expanded_assets page has no API quota and exposes identical links.
     */
    private fun fetchViaWebFallback(): FetchOutcome? {
        val conn = (URL(WEB_LATEST_URL).openConnection() as HttpURLConnection).apply {
            instanceFollowRedirects = false
            requestMethod = "GET"
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            setRequestProperty("User-Agent", USER_AGENT)
        }
        val tagUrl = try {
            val code = conn.responseCode
            if (code !in 300..399) return null
            conn.getHeaderField("Location") ?: return null
        } catch (_: Throwable) {
            return null
        } finally {
            conn.disconnect()
        }

        val tag = tagUrl.trimEnd('/').substringAfterLast('/').takeIf { it.isNotEmpty() } ?: return null
        val expandedHtml = fetchText("$WEB_EXPANDED_ASSETS_URL/$tag") ?: return null
        val assets = parseExpandedAssetsHtml(expandedHtml)
        if (assets.isEmpty()) return null
        val releaseHtml = fetchText("$WEB_TAG_URL/$tag").orEmpty()
        val notes = parseReleaseNotesHtml(releaseHtml)
        val payload = buildFallbackJson(tag = tag, pageUrl = tagUrl, notes = notes, assets = assets)
        return FetchOutcome.Success(payload)
    }

    private fun fetchText(url: String): String? {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            setRequestProperty("User-Agent", USER_AGENT)
        }
        return try {
            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                connection.inputStream.bufferedReader().use { it.readText() }
            } else {
                null
            }
        } catch (_: Throwable) {
            null
        } finally {
            connection.disconnect()
        }
    }

    internal fun parseExpandedAssetsHtml(html: String): List<ReleaseAsset> {
        val results = mutableListOf<ReleaseAsset>()
        val seenUrls = mutableSetOf<String>()
        val liChunks = html.split("<li ")
        for (chunk in liChunks) {
            val match = ASSET_HREF_REGEX.find(chunk) ?: continue
            val relPath = match.groupValues[1]
            val downloadUrl = if (relPath.startsWith("https://")) relPath else "$GITHUB_ORIGIN$relPath"
            if (!seenUrls.add(downloadUrl)) continue
            val name = relPath.substringAfterLast('/')
            val sizeBytes = ASSET_SIZE_REGEX.find(chunk)?.let { m ->
                parseHumanSize(m.groupValues[1].toDoubleOrNull() ?: 0.0, m.groupValues[2])
            } ?: 0L
            results += ReleaseAsset(name = name, downloadUrl = downloadUrl, sizeBytes = sizeBytes)
        }
        return results
    }

    private fun parseHumanSize(value: Double, unit: String): Long = when (unit.uppercase()) {
        "GB" -> (value * 1024 * 1024 * 1024).toLong()
        "MB" -> (value * 1024 * 1024).toLong()
        "KB" -> (value * 1024).toLong()
        else -> value.toLong()
    }

    private fun parseReleaseNotesHtml(html: String): String {
        val match = MARKDOWN_BODY_REGEX.find(html) ?: return ""
        return match.groupValues[1]
            .replace(Regex("<br\\s*/?>", RegexOption.IGNORE_CASE), "\n")
            .replace(Regex("</(p|li|h[1-6]|div)>", RegexOption.IGNORE_CASE), "\n")
            .replace(Regex("<li[^>]*>", RegexOption.IGNORE_CASE), "- ")
            .replace(Regex("<[^>]+>"), "")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace(Regex("\n{3,}"), "\n\n")
            .trim()
    }

    private fun buildFallbackJson(
        tag: String,
        pageUrl: String,
        notes: String,
        assets: List<ReleaseAsset>
    ): String = json.encodeToString(
        GitHubRelease.serializer(),
        GitHubRelease(
            tag = tag,
            pageUrl = pageUrl,
            body = notes,
            assets = assets.map { GitHubAsset(name = it.name, downloadUrl = it.downloadUrl, size = it.sizeBytes) }
        )
    )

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
        private const val GITHUB_ORIGIN = "https://github.com"
        private const val WEB_LATEST_URL = "$GITHUB_ORIGIN/Ton261/TeleBaksho/releases/latest"
        private const val WEB_TAG_URL = "$GITHUB_ORIGIN/Ton261/TeleBaksho/releases/tag"
        private const val WEB_EXPANDED_ASSETS_URL =
            "$GITHUB_ORIGIN/Ton261/TeleBaksho/releases/expanded_assets"
        private const val USER_AGENT = "TeleBaksho"
        private const val TIMEOUT_MS = 15_000
        private val ASSET_HREF_REGEX = Regex("""href="([^"]+/releases/download/[^"]+)"""")
        private val ASSET_SIZE_REGEX = Regex("""(\d+(?:\.\d+)?)\s*(Bytes|KB|MB|GB)\b""")
        private val MARKDOWN_BODY_REGEX = Regex(
            """<div[^>]*class="[^"]*markdown-body[^"]*"[^>]*>(.*?)</div>""",
            setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)
        )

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
