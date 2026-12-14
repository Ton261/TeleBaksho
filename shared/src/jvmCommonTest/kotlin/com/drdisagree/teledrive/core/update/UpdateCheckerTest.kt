package com.drdisagree.teledrive.core.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateCheckerTest {

    private val samplePayload = """
        {
          "tag_name": "v1.8.0",
          "html_url": "https://github.com/Ton261/TeleBaksho/releases/tag/v1.8.0",
          "body": "Bug fixes and speed improvements",
          "draft": false,
          "prerelease": false,
          "assets": [
            {
              "name": "TeleBaksho-1.8.0-arm64-v8a-release.apk",
              "browser_download_url": "https://example.com/arm64.apk",
              "size": 15600000
            },
            {
              "name": "TeleBaksho-1.8.0-armeabi-v7a-release.apk",
              "browser_download_url": "https://example.com/armv7.apk",
              "size": 14400000
            },
            {
              "name": "TeleBaksho-1.8.0-universal-release.apk",
              "browser_download_url": "https://example.com/universal.apk",
              "size": 44000000
            },
            {
              "name": "TeleBaksho-1.8.0.msi",
              "browser_download_url": "https://example.com/telebaksho.msi",
              "size": 95000000
            }
          ]
        }
    """.trimIndent()

    @Test
    fun `newer version returns Available with parsed assets`() {
        val checker = UpdateChecker("1.7.0")
        val result = checker.evaluatePayload(samplePayload)
        assertTrue(result is UpdateCheckResult.Available)
        val available = result as UpdateCheckResult.Available
        assertEquals("1.8.0", available.release.version)
        assertEquals("Bug fixes and speed improvements", available.release.notes)
        assertEquals(4, available.release.assets.size)
    }

    @Test
    fun `same or older version returns UpToDate`() {
        val checker = UpdateChecker("1.8.0")
        assertTrue(checker.evaluatePayload(samplePayload) is UpdateCheckResult.UpToDate)

        val newerLocal = UpdateChecker("1.10.0")
        val v19Payload = samplePayload.replace("v1.8.0", "v1.9.0")
        assertTrue(newerLocal.evaluatePayload(v19Payload) is UpdateCheckResult.UpToDate)
    }

    @Test
    fun `multi-digit minor version 1_10 counts as newer than 1_9`() {
        val checker = UpdateChecker("1.9.0")
        val v110Payload = samplePayload.replace("v1.8.0", "v1.10.0")
        val result = checker.evaluatePayload(v110Payload)
        assertTrue(result is UpdateCheckResult.Available)
        assertEquals("1.10.0", (result as UpdateCheckResult.Available).release.version)
    }

    @Test
    fun `draft and prerelease payloads are ignored as UpToDate`() {
        val checker = UpdateChecker("1.7.0")
        val draft = samplePayload.replace("\"draft\": false", "\"draft\": true")
        assertTrue(checker.evaluatePayload(draft) is UpdateCheckResult.UpToDate)

        val prerelease = samplePayload.replace("\"prerelease\": false", "\"prerelease\": true")
        assertTrue(checker.evaluatePayload(prerelease) is UpdateCheckResult.UpToDate)
    }

    @Test
    fun `malformed json returns Failed`() {
        val checker = UpdateChecker("1.7.0")
        assertTrue(checker.evaluatePayload("{not-valid-json") is UpdateCheckResult.Failed)
    }

    @Test
    fun `selectBestAndroidAsset matches ABI priority then falls back to universal`() {
        val available = UpdateChecker("1.7.0").evaluatePayload(samplePayload)
            as UpdateCheckResult.Available
        val arm64 = UpdateChecker.selectBestAndroidAsset(
            available.release,
            listOf("arm64-v8a", "armeabi-v7a")
        )
        assertNotNull(arm64)
        assertEquals("TeleBaksho-1.8.0-arm64-v8a-release.apk", arm64!!.name)

        val armv7 = UpdateChecker.selectBestAndroidAsset(
            available.release,
            listOf("armeabi-v7a")
        )
        assertNotNull(armv7)
        assertEquals("TeleBaksho-1.8.0-armeabi-v7a-release.apk", armv7!!.name)

        val fallback = UpdateChecker.selectBestAndroidAsset(
            available.release,
            listOf("mips64")
        )
        assertNotNull(fallback)
        assertEquals("TeleBaksho-1.8.0-universal-release.apk", fallback!!.name)

        val noApks = available.release.copy(
            assets = available.release.assets.filter { it.name.endsWith(".msi") }
        )
        assertNull(UpdateChecker.selectBestAndroidAsset(noApks, listOf("arm64-v8a")))
    }

    @Test
    fun `selectBestDesktopAsset matches Windows msi`() {
        val available = UpdateChecker("1.7.0").evaluatePayload(samplePayload)
            as UpdateCheckResult.Available
        val msi = UpdateChecker.selectBestDesktopAsset(available.release, "Windows 11")
        assertNotNull(msi)
        assertEquals("TeleBaksho-1.8.0.msi", msi!!.name)
    }

    @Test
    fun `parseExpandedAssetsHtml extracts GitHub release APK and MSI assets with sizes`() {
        val html = """
            <ul>
              <li class="Box-row">
                <a href="/Ton261/TeleBaksho/releases/download/v2.0.1/TeleBaksho-2.0.1-arm64-v8a-release.apk">
                  <span>TeleBaksho-2.0.1-arm64-v8a-release.apk</span>
                </a>
                <span>22.4 MB</span>
              </li>
              <li class="Box-row">
                <a href="/Ton261/TeleBaksho/releases/download/v2.0.1/TeleBaksho-2.0.1.msi">
                  <span>TeleBaksho-2.0.1.msi</span>
                </a>
                <span>185 MB</span>
              </li>
            </ul>
        """.trimIndent()
        val parsed = UpdateChecker("2.0.0").parseExpandedAssetsHtml(html)
        assertEquals(2, parsed.size)
        assertEquals("TeleBaksho-2.0.1-arm64-v8a-release.apk", parsed[0].name)
        assertEquals(
            "https://github.com/Ton261/TeleBaksho/releases/download/v2.0.1/TeleBaksho-2.0.1-arm64-v8a-release.apk",
            parsed[0].downloadUrl
        )
        assertTrue(parsed[0].sizeBytes > 20_000_000L)
        assertEquals("TeleBaksho-2.0.1.msi", parsed[1].name)
        assertTrue(parsed[1].sizeBytes > 180_000_000L)
    }
}
