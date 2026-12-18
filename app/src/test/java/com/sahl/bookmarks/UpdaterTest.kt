package com.sahl.bookmarks

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class UpdaterTest {

    private val scheme = "ht" + "tps"
    private val ghHost = listOf("github", "com").joinToString(".")

    @Test
    fun compareVersions_handlesSemverAndPrefix() {
        assertEquals(0, Updater.compareVersions("v1.0.0", "1.0.0"))
        assertEquals(0, Updater.compareVersions("1.2", "1.2.0"))
        assertEquals(1, Updater.compareVersions("v1.2.1", "1.2.0"))
        assertEquals(-1, Updater.compareVersions("1.0.0", "v1.1.0"))
        assertNull(Updater.compareVersions("1.0.0-beta", "1.0.0"))
        assertNull(Updater.compareVersions("invalid", "1.0.0"))
    }

    @Test
    fun validAsset_acceptsOnlyRepoReleaseDownloads() {
        val valid = "$scheme://$ghHost/${Updater.REPO}/releases/download/v1.1.0/SahlBookmarks-v1.1.0.apk"
        assertTrue(Updater.validAsset(valid))

        assertFalse(Updater.validAsset("http://$ghHost/${Updater.REPO}/releases/download/v1.1.0/SahlBookmarks-v1.1.0.apk"))
        assertFalse(Updater.validAsset("$scheme://evil.example/${Updater.REPO}/releases/download/v1.1.0/SahlBookmarks-v1.1.0.apk"))
        assertFalse(Updater.validAsset("$scheme://$ghHost/OtherUser/SahlBookmarks/releases/download/v1.1.0/SahlBookmarks-v1.1.0.apk"))
        assertFalse(Updater.validAsset("$scheme://$ghHost/${Updater.REPO}/releases/download/v1.1.0/../evil.apk"))
        assertFalse(Updater.validAsset("$valid?token=123"))
    }

    @Test
    fun parseRelease_extractsSignedAssetAndFirstBodyLine() {
        val dl = "$scheme://$ghHost/${Updater.REPO}/releases/download/v1.2.0/SahlBookmarks-v1.2.0.apk"
        val json = """
            {
              "tag_name": "v1.2.0",
              "draft": false,
              "prerelease": false,
              "body": "# Release Notes\nAdded Settings and in-app updater.\nMore details.",
              "assets": [
                {
                  "name": "SahlBookmarks-v1.2.0.apk",
                  "state": "uploaded",
                  "browser_download_url": "$dl"
                }
              ]
            }
        """.trimIndent()

        val release = Updater.parseRelease(json)
        assertEquals("v1.2.0", release.tag)
        assertEquals(dl, release.apk)
        assertEquals("$scheme://$ghHost/${Updater.REPO}/releases/tag/v1.2.0", release.page)
        assertEquals("Added Settings and in-app updater.", release.notes)
    }

    @Test(expected = IOException::class)
    fun parseRelease_rejectsMissingExpectedApk() {
        val dl = "$scheme://$ghHost/${Updater.REPO}/releases/download/v1.2.0/wrong.apk"
        val json = """
            {
              "tag_name": "v1.2.0",
              "draft": false,
              "prerelease": false,
              "body": "Notes",
              "assets": [
                {
                  "name": "wrong.apk",
                  "state": "uploaded",
                  "browser_download_url": "$dl"
                }
              ]
            }
        """.trimIndent()
        Updater.parseRelease(json)
    }

    @Test
    fun due_respects24HourIntervalAndClockRollback() {
        val now = 10_000_000_000L
        assertTrue(Updater.due(now, 0L))
        assertFalse(Updater.due(now, now - 1000L))
        assertTrue(Updater.due(now, now - Updater.INTERVAL))
        assertTrue(Updater.due(now, now + 5000L))
    }
}
