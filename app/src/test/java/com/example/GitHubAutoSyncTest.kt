package com.example

import com.example.data.local.GitHubAutoSyncManager
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GitHubAutoSyncTest {

    @Test
    fun parsePortalFeedJson_extractsAnnouncementDealsAdsAndGiveaways() {
        val sampleJson = """
            {
              "feedVersion": 7,
              "updatedAt": "2026-12-06T14:00:00Z",
              "announcement": {
                "id": "winter_2026",
                "title": "Зимові знижки",
                "message": "Нові промокоди\nвже у стрічці!",
                "targetUrl": "https://yarprint.pp.ua/?lang=uk",
                "isActive": true
              },
              "deals": [
                {
                  "syncKey": "gh_deal_1",
                  "title": "Безкоштовний стікерпак",
                  "summary": "Автоматично з GitHub",
                  "description": "Повний опис пропозиції",
                  "category": "GRATISPROBEN",
                  "badge": "HOT",
                  "brandName": "YaHalyava",
                  "promoCode": "FREE2026",
                  "targetUrl": "https://yarprint.pp.ua",
                  "isFeatured": true,
                  "isPublished": true
                }
              ],
              "ads": [
                {
                  "syncKey": "gh_ad_1",
                  "title": "Банер з GitHub",
                  "adType": "TEXT_AD",
                  "slot": "FEED_INLINE",
                  "textHeadline": "Знижка -25%",
                  "textBody": "Тільки цього тижня",
                  "targetUrl": "https://yarprint.pp.ua",
                  "isActive": true
                }
              ],
              "giveaways": [
                {
                  "syncKey": "gh_gw_1",
                  "title": "Розіграш худі",
                  "prizeDescription": "Фірмове худі YaHalyava",
                  "emoji": "🧥",
                  "drawDateLabel": "31.12.2026",
                  "minPointsRequired": 10,
                  "isActive": true
                }
              ]
            }
        """.trimIndent()

        val payload = GitHubAutoSyncManager.parsePortalFeedJson(sampleJson)
        assertEquals(7, payload.feedVersion)
        val announcement = payload.announcement
        assertNotNull(announcement)
        assertEquals("winter_2026", announcement!!.id)
        assertTrue(announcement.isActive)
        assertEquals("Нові промокоди\nвже у стрічці!", announcement.message)

        assertEquals(1, payload.deals.size)
        assertEquals("gh_deal_1", payload.deals.first().syncKey)
        assertEquals("FREE2026", payload.deals.first().promoCode)

        assertEquals(1, payload.ads.size)
        assertEquals("gh_ad_1", payload.ads.first().syncKey)

        assertEquals(1, payload.giveaways.size)
        assertEquals("gh_gw_1", payload.giveaways.first().syncKey)
    }

    @Test
    fun repositoryPortalFeedFile_parsesCleanly() {
        val candidates = listOf(
            File("portal-feed.json"),
            File("../portal-feed.json")
        )
        val feedFile = candidates.firstOrNull { it.exists() }
        assertNotNull("Expected portal-feed.json in workspace root", feedFile)
        val payload = GitHubAutoSyncManager.parsePortalFeedJson(feedFile!!.readText())
        assertTrue(payload.feedVersion >= 1)
        assertTrue(payload.deals.isNotEmpty())
        assertTrue(payload.deals.all { it.syncKey.isNotBlank() })
    }

    @Test
    fun parseReleaseManifestAndCompareVersions_detectsNewerRelease() {
        val manifestJson = """
            {
              "versionCode": 42,
              "versionName": "1.0.42",
              "commitSha": "abc123",
              "apkUrl": "https://github.com/waveyaro/YaHalyva-App/releases/latest/download/YaHalyava.apk",
              "releaseNotes": "Оновлення контенту і виправлення"
            }
        """.trimIndent()

        val release = GitHubAutoSyncManager.parseReleaseManifestJson(manifestJson)
        assertEquals(42, release.versionCode)
        assertEquals("1.0.42", release.versionName)
        assertTrue(GitHubAutoSyncManager.isUpdateAvailable(release, installedVersionCode = 10, installedVersionName = "1.0.10"))
        assertFalse(GitHubAutoSyncManager.isUpdateAvailable(release, installedVersionCode = 42, installedVersionName = "1.0.42"))
        assertFalse(GitHubAutoSyncManager.isUpdateAvailable(release, installedVersionCode = 50, installedVersionName = "1.0.50"))
    }

    @Test
    fun parseGitHubReleaseApiJson_extractsApkAssetAndBuildNumber() {
        val apiJson = """
            {
              "tag_name": "latest",
              "name": "YaHalyava Latest APK (v1.0.18)",
              "body": "Automated build",
              "assets": [
                {
                  "name": "YaHalyava.apk",
                  "browser_download_url": "https://github.com/waveyaro/YaHalyva-App/releases/latest/download/YaHalyava.apk"
                }
              ]
            }
        """.trimIndent()

        val release = GitHubAutoSyncManager.parseGitHubReleaseApiJson(apiJson)
        assertNotNull(release)
        assertEquals(18, release!!.versionCode)
        assertEquals("1.0.18", release.versionName)
        assertTrue(release.apkUrl.endsWith("YaHalyava.apk"))
    }

    @Test
    fun apkAutoUpdater_validatesZipHeaderAndMinimumSize() {
        val tempDir = kotlin.io.path.createTempDirectory("apk_test").toFile()
        try {
            val htmlFile = File(tempDir, "error.apk")
            htmlFile.writeText("<html>Not Found</html>".repeat(10_000))
            assertFalse(com.example.data.local.ApkAutoUpdater.isValidApkFile(htmlFile))

            val tinyZip = File(tempDir, "tiny.apk")
            tinyZip.writeBytes(byteArrayOf(0x50, 0x4B, 0x03, 0x04))
            assertFalse(com.example.data.local.ApkAutoUpdater.isValidApkFile(tinyZip))

            val validApk = File(tempDir, "valid.apk")
            val bytes = ByteArray(120_000)
            bytes[0] = 0x50
            bytes[1] = 0x4B
            validApk.writeBytes(bytes)
            assertTrue(com.example.data.local.ApkAutoUpdater.isValidApkFile(validApk))
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun pickNewestRelease_selectsHighestVersionAcrossRepos() {
        val legacy = com.example.data.local.GitHubReleaseInfo(
            versionCode = 20,
            versionName = "1.0.20",
            apkUrl = "https://github.com/waveyaro/YaHalyava-/releases/latest/download/YaHalyava.apk",
            sourceRepo = "YaHalyava-"
        )
        val resetBuild = com.example.data.local.GitHubReleaseInfo(
            versionCode = 3,
            versionName = "1.0.3",
            apkUrl = "https://github.com/waveyaro/YaHalyva-App/releases/latest/download/YaHalyava.apk",
            sourceRepo = "YaHalyva-App"
        )
        val offsetBuild = com.example.data.local.GitHubReleaseInfo(
            versionCode = 104,
            versionName = "1.0.104",
            apkUrl = "https://github.com/waveyaro/YaHalyva-App/releases/latest/download/YaHalyava.apk",
            sourceRepo = "YaHalyva-App"
        )

        assertEquals(legacy, GitHubAutoSyncManager.pickNewestRelease(listOf(resetBuild, legacy)))
        assertEquals(offsetBuild, GitHubAutoSyncManager.pickNewestRelease(listOf(legacy, resetBuild, offsetBuild)))
        assertTrue(GitHubAutoSyncManager.isUpdateAvailable(offsetBuild, installedVersionCode = 20, installedVersionName = "1.0.20"))
    }

    @Test
    fun parseReleaseManifestJson_extractsIntegrityAndSigningMetadata() {
        val manifestJson = """
            {
              "versionCode": 105,
              "versionName": "1.0.105",
              "commitSha": "deadbeef1234",
              "apkUrl": "https://github.com/waveyaro/YaHalyva-App/releases/latest/download/YaHalyava.apk",
              "apkSize": 35886547,
              "apkSha256": "AABBCCDD",
              "signingSha256": "615FD4EC"
            }
        """.trimIndent()

        val release = GitHubAutoSyncManager.parseReleaseManifestJson(manifestJson).copy(sourceRepo = "YaHalyva-App")
        assertEquals(35886547L, release.apkSizeBytes)
        assertEquals("aabbccdd", release.apkSha256)
        assertEquals("615fd4ec", release.signingSha256)
        assertEquals("YaHalyva-App_deadbeef", release.cacheKey)
    }

    @Test
    fun pickNewestRelease_prefersCompatibleSigningCertificate() {
        val compatible = com.example.data.local.GitHubReleaseInfo(
            versionCode = 101,
            versionName = "1.0.101",
            apkUrl = "https://example.com/ok.apk",
            signingSha256 = "615fd4ec"
        )
        val incompatibleNewer = com.example.data.local.GitHubReleaseInfo(
            versionCode = 200,
            versionName = "1.0.200",
            apkUrl = "https://example.com/bad.apk",
            signingSha256 = "ffffffff"
        )
        val unknownLegacy = com.example.data.local.GitHubReleaseInfo(
            versionCode = 20,
            versionName = "1.0.20",
            apkUrl = "https://example.com/legacy.apk"
        )

        assertEquals(
            compatible,
            GitHubAutoSyncManager.pickNewestRelease(
                releases = listOf(incompatibleNewer, unknownLegacy, compatible),
                installedSigningSha256 = "615FD4EC",
                installedVersionCode = 1,
                installedVersionName = "1.0"
            )
        )
        assertEquals(
            incompatibleNewer,
            GitHubAutoSyncManager.pickNewestRelease(
                releases = listOf(incompatibleNewer),
                installedSigningSha256 = "615FD4EC",
                installedVersionCode = 101,
                installedVersionName = "1.0.101"
            )
        )
    }
}
