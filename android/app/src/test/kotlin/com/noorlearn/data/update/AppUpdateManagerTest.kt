package com.noorlearn.data.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateManagerTest {

    @Test
    fun `parseUpdateMetadataJson decodes version manifest from github releases`() {
        val raw = """
            {
              "versionCode": 14,
              "versionName": "1.0.4",
              "apkUrl": "https://github.com/Muzzu077/Noor-Learn/releases/latest/download/NoorLearn-release.apk",
              "releaseNotes": "Added 30 Juz reader and interactive app tour.",
              "publishedAt": "2026-12-03T06:00:00Z"
            }
        """.trimIndent()

        val parsed = parseUpdateMetadataJson(raw)

        assertEquals(14, parsed.versionCode)
        assertEquals("1.0.4", parsed.versionName)
        assertTrue(parsed.apkUrl.endsWith("NoorLearn-release.apk"))
        assertEquals("Added 30 Juz reader and interactive app tour.", parsed.releaseNotes)
    }

    @Test
    fun `parseGitHubReleaseFallback extracts apk asset and version from release json`() {
        val rawApi = """
            {
              "tag_name": "v1.0.15",
              "name": "NoorLearn v1.0.15",
              "body": "Performance & Juz fixes",
              "published_at": "2026-12-03T06:05:00Z",
              "assets": [
                {
                  "name": "NoorLearn-release.apk",
                  "browser_download_url": "https://github.com/Muzzu077/Noor-Learn/releases/download/v1.0.15/NoorLearn-release.apk"
                }
              ]
            }
        """.trimIndent()

        val parsed = parseGitHubReleaseFallback(rawApi)
        assertNotNull(parsed)
        assertEquals(10015, parsed!!.versionCode)
        assertEquals("1.0.15", parsed.versionName)
        assertEquals(
            "https://github.com/Muzzu077/Noor-Learn/releases/download/v1.0.15/NoorLearn-release.apk",
            parsed.apkUrl
        )
    }

    @Test
    fun `parseGitHubReleaseFallback returns null when no apk asset exists`() {
        val noApkJson = """{"tag_name":"v1.0.1","assets":[]}"""
        assertNull(parseGitHubReleaseFallback(noApkJson))
    }

    @Test
    fun `isUpdateAvailable compares versionCode strictly`() {
        assertTrue(isUpdateAvailable(remoteVersionCode = 11, currentVersionCode = 1))
        assertFalse(isUpdateAvailable(remoteVersionCode = 11, currentVersionCode = 11))
        assertFalse(isUpdateAvailable(remoteVersionCode = 10, currentVersionCode = 11))
    }
}
