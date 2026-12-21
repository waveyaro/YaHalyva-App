package com.example.data.local

import com.example.BuildConfig
import com.example.data.local.SimpleJsonParser.optBoolean
import com.example.data.local.SimpleJsonParser.optInt
import com.example.data.local.SimpleJsonParser.optLong
import com.example.data.local.SimpleJsonParser.optLongOrNull
import com.example.data.local.SimpleJsonParser.optObject
import com.example.data.local.SimpleJsonParser.optObjectList
import com.example.data.local.SimpleJsonParser.optString
import com.example.data.model.AdDurationUnit
import com.example.data.model.AdFeedConfig
import com.example.data.model.AdMixMode
import com.example.data.model.AdPlacementEntity
import com.example.data.model.AdPlacementSlot
import com.example.data.model.AdType
import com.example.data.model.DealBadge
import com.example.data.model.DealCategory
import com.example.data.model.DealEntity
import com.example.data.model.GiveawayEntity
import com.example.data.model.MenuActionType
import com.example.data.model.MenuIconKey
import com.example.data.model.MenuItemEntity
import android.util.Base64
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class GitHubAnnouncement(
    val id: String,
    val title: String,
    val message: String,
    val targetUrl: String = "",
    val isActive: Boolean = true
)

data class GitHubFeedPayload(
    val feedVersion: Int,
    val updatedAt: String,
    val announcement: GitHubAnnouncement?,
    val deals: List<DealEntity>,
    val ads: List<AdPlacementEntity>,
    val giveaways: List<GiveawayEntity>,
    val menuItems: List<MenuItemEntity> = emptyList(),
    val adConfig: AdFeedConfig? = null
)

data class GitHubReleaseInfo(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String,
    val releaseNotes: String = "",
    val commitSha: String = "",
    val sourceRepo: String = "",
    val signingSha256: String = "",
    val apkSha256: String = "",
    val apkSizeBytes: Long = -1L
) {
    val cacheKey: String
        get() = listOf(sourceRepo.trim(), commitSha.trim().take(8))
            .filter { it.isNotEmpty() }
            .joinToString("_")
}

data class GitHubSyncFetchResult(
    val feed: GitHubFeedPayload?,
    val latestRelease: GitHubReleaseInfo?,
    val feedError: String? = null,
    val releaseError: String? = null
)

enum class ApkDownloadStatus {
    IDLE,
    DOWNLOADING,
    READY_TO_INSTALL,
    NEEDS_INSTALL_PERMISSION,
    INSTALLING,
    INSTALLER_OPENED,
    SIGNATURE_MISMATCH,
    FAILED
}

data class GitHubPublishResult(
    val ok: Boolean,
    val feedVersion: Int = 0,
    val commitUrl: String = "",
    val error: String? = null
)

data class GitHubSyncUiState(
    val isSyncing: Boolean = false,
    val lastSyncMillis: Long = 0L,
    val lastFeedVersion: Int = 0,
    val syncedDealsCount: Int = 0,
    val syncedAdsCount: Int = 0,
    val syncedGiveawaysCount: Int = 0,
    val syncedMenuItemsCount: Int = 0,
    val cloudSyncedCount: Int = 0,
    val lastCloudSyncMillis: Long = 0L,
    val isPublishingCloudOta: Boolean = false,
    val hasGitHubToken: Boolean = false,
    val gitHubAutoPublishEnabled: Boolean = true,
    val isPublishingGitHub: Boolean = false,
    val gitHubPublishMessage: String? = null,
    val gitHubPublishError: String? = null,
    val liveAnnouncement: GitHubAnnouncement? = null,
    val availableUpdate: GitHubReleaseInfo? = null,
    val latestCheckedVersionName: String? = null,
    val apkDownloadStatus: ApkDownloadStatus = ApkDownloadStatus.IDLE,
    val apkDownloadProgress: Int = 0,
    val downloadedApkPath: String? = null,
    val apkDownloadError: String? = null,
    val apkInstallFailureReason: ApkInstallFailureReason? = null,
    val releaseError: String? = null,
    val lastError: String? = null
)

object GitHubAutoSyncManager {

    private const val CONNECT_TIMEOUT_MS = 6_000
    private const val READ_TIMEOUT_MS = 8_000

    private val candidateRepos: List<String> = listOf(
        BuildConfig.GITHUB_REPO,
        "YaHalyva-App",
        "YaHalyava-"
    ).filter { it.isNotBlank() }.distinct()

    fun feedUrl(repo: String = BuildConfig.GITHUB_REPO): String =
        "https://raw.githubusercontent.com/${BuildConfig.GITHUB_OWNER}/$repo/${BuildConfig.GITHUB_BRANCH}/portal-feed.json"

    fun releaseManifestUrl(repo: String = BuildConfig.GITHUB_REPO): String =
        "https://github.com/${BuildConfig.GITHUB_OWNER}/$repo/releases/latest/download/release-manifest.json"

    fun latestReleaseApiUrl(repo: String = BuildConfig.GITHUB_REPO): String =
        "https://api.github.com/repos/${BuildConfig.GITHUB_OWNER}/$repo/releases/latest"

    fun latestApkDownloadUrl(repo: String = BuildConfig.GITHUB_REPO): String =
        "https://github.com/${BuildConfig.GITHUB_OWNER}/$repo/releases/latest/download/YaHalyava.apk"

    suspend fun fetchUpdates(
        installedSigningSha256: String? = null
    ): GitHubSyncFetchResult = withContext(Dispatchers.IO) {
        var feedPayload: GitHubFeedPayload? = null
        var feedErr: String? = null
        for (repo in candidateRepos) {
            try {
                val rawFeed = httpGet(feedUrl(repo))
                feedPayload = parsePortalFeedJson(rawFeed)
                feedErr = null
                break
            } catch (ce: CancellationException) {
                throw ce
            } catch (t: Throwable) {
                if (feedErr == null) {
                    feedErr = t.message ?: "FEED_SYNC_FAILED"
                }
            }
        }

        val discoveredReleases = mutableListOf<GitHubReleaseInfo>()
        var releaseErr: String? = null
        for (repo in candidateRepos) {
            val fallbackApk = latestApkDownloadUrl(repo)
            try {
                val rawManifest = httpGet(releaseManifestUrl(repo))
                val parsed = parseReleaseManifestJson(rawManifest, fallbackApkUrl = fallbackApk)
                    .copy(sourceRepo = repo)
                if (parsed.versionCode > 0 || parsed.versionName.isNotBlank()) {
                    discoveredReleases += parsed
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (manifestErr: Throwable) {
                try {
                    val rawApi = httpGet(latestReleaseApiUrl(repo))
                    val parsed = parseGitHubReleaseApiJson(rawApi, fallbackApkUrl = fallbackApk)
                        ?.copy(sourceRepo = repo)
                    if (parsed != null) {
                        discoveredReleases += parsed
                    }
                } catch (ce: CancellationException) {
                    throw ce
                } catch (apiErr: Throwable) {
                    if (releaseErr == null) {
                        releaseErr = "$repo: ${apiErr.message ?: manifestErr.message ?: "RELEASE_CHECK_FAILED"}"
                    }
                }
            }
        }

        val bestRelease = pickNewestRelease(
            releases = discoveredReleases,
            installedSigningSha256 = installedSigningSha256,
            installedVersionCode = BuildConfig.VERSION_CODE,
            installedVersionName = BuildConfig.VERSION_NAME
        )

        GitHubSyncFetchResult(
            feed = feedPayload,
            latestRelease = bestRelease,
            feedError = feedErr,
            releaseError = if (bestRelease != null) null else releaseErr
        )
    }

    internal fun pickNewestRelease(
        releases: List<GitHubReleaseInfo>,
        installedSigningSha256: String? = null,
        installedVersionCode: Int? = null,
        installedVersionName: String? = null
    ): GitHubReleaseInfo? {
        fun highest(candidates: List<GitHubReleaseInfo>): GitHubReleaseInfo? {
            var best: GitHubReleaseInfo? = null
            for (candidate in candidates) {
                if (best == null || isUpdateAvailable(candidate, best.versionCode, best.versionName)) {
                    best = candidate
                }
            }
            return best
        }

        val normalizedInstalled = installedSigningSha256?.trim()?.lowercase()?.takeIf { it.isNotEmpty() }
            ?: return highest(releases)

        val bestCompatible = highest(
            releases.filter { it.signingSha256.trim().equals(normalizedInstalled, ignoreCase = true) }
        )
        val bestUnknown = highest(
            releases.filter { it.signingSha256.isBlank() }
        )
        val bestIncompatible = highest(
            releases.filter {
                it.signingSha256.isNotBlank() && !it.signingSha256.trim().equals(normalizedInstalled, ignoreCase = true)
            }
        )

        fun isNewerThanInstalled(candidate: GitHubReleaseInfo?): Boolean {
            if (candidate == null) return false
            val code = installedVersionCode ?: return true
            return isUpdateAvailable(candidate, code, installedVersionName.orEmpty())
        }

        return when {
            isNewerThanInstalled(bestCompatible) -> bestCompatible
            isNewerThanInstalled(bestUnknown) -> bestUnknown
            isNewerThanInstalled(bestIncompatible) -> bestIncompatible
            else -> bestCompatible ?: bestUnknown ?: bestIncompatible
        }
    }

    fun isUpdateAvailable(
        release: GitHubReleaseInfo?,
        installedVersionCode: Int = BuildConfig.VERSION_CODE,
        installedVersionName: String = BuildConfig.VERSION_NAME
    ): Boolean {
        if (release == null) return false
        if (release.versionCode > installedVersionCode) return true
        return compareSemVer(release.versionName, installedVersionName) > 0
    }

    internal fun compareSemVer(remoteName: String, localName: String): Int {
        val remoteParts = remoteName.trim().removePrefix("v").split('.').mapNotNull { it.toIntOrNull() }
        val localParts = localName.trim().removePrefix("v").split('.').mapNotNull { it.toIntOrNull() }
        if (remoteParts.isEmpty() || localParts.isEmpty()) return 0
        val maxLen = maxOf(remoteParts.size, localParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val l = localParts.getOrElse(i) { 0 }
            if (r != l) return r.compareTo(l)
        }
        return 0
    }

    fun parsePortalFeedJson(rawJson: String): GitHubFeedPayload {
        val root = SimpleJsonParser.parseObject(rawJson)
        val feedVersion = root.optInt("feedVersion", 1)
        val updatedAt = root.optString("updatedAt", "")

        val announcement = root.optObject("announcement")?.let { obj ->
            val title = obj.optString("title", "").trim()
            val message = obj.optString("message", "").trim()
            if (title.isBlank() && message.isBlank()) {
                null
            } else {
                GitHubAnnouncement(
                    id = obj.optString("id", "ann_$feedVersion").trim(),
                    title = title,
                    message = message,
                    targetUrl = obj.optString("targetUrl", "").trim(),
                    isActive = obj.optBoolean("isActive", true)
                )
            }
        }

        val dealsList = parseDeals(root.optObjectList("deals"))
        val adsList = parseAds(root.optObjectList("ads"))
        val giveawaysList = parseGiveaways(root.optObjectList("giveaways"))
        val menuItemsList = parseMenuItems(root.optObjectList("menuItems"))
        val adConfig = root.optObject("adConfig")?.let { obj ->
            AdFeedConfig(
                googleAdsEnabled = obj.optBoolean("googleAdsEnabled", true),
                feedInterval = obj.optInt("feedInterval", 3),
                mixMode = AdMixMode.fromCode(obj.optString("mixMode", AdMixMode.ALTERNATE.code)),
                maxGoogleInFeed = obj.optInt("maxGoogleInFeed", 4),
                webInFeedSlotId = obj.optString("webInFeedSlotId", ""),
                webDetailSlotId = obj.optString("webDetailSlotId", ""),
                androidNativeUnitId = obj.optString("androidNativeUnitId", "")
            ).normalized()
        }

        return GitHubFeedPayload(
            feedVersion = feedVersion,
            updatedAt = updatedAt,
            announcement = announcement,
            deals = dealsList,
            ads = adsList,
            giveaways = giveawaysList,
            menuItems = menuItemsList,
            adConfig = adConfig
        )
    }

    private fun parseDeals(items: List<Map<String, Any?>>): List<DealEntity> {
        val result = ArrayList<DealEntity>(items.size)
        for (obj in items) {
            val syncKey = obj.optString("syncKey", "").trim()
            val title = obj.optString("title", "").trim()
            if (syncKey.isBlank() || title.isBlank()) continue

            val categoryName = obj.optString("category", DealCategory.GRATISPROBEN.name).trim()
            val normalizedCategory = DealCategory.fromName(categoryName).name
            val badgeName = obj.optString("badge", DealBadge.NEU.name).trim()
            val normalizedBadge = DealBadge.entries.firstOrNull {
                it.name.equals(badgeName, ignoreCase = true)
            }?.name ?: DealBadge.NEU.name

            val targetUrl = obj.optString("targetUrl", "").trim()
            val previousTargetUrl = obj.optString("previousTargetUrl", "").trim()
            val defaultApproved = !targetUrl.contains("promoter.in.ua", ignoreCase = true)
            val isLinkApproved = if (obj.containsKey("isLinkApproved")) {
                obj.optBoolean("isLinkApproved", defaultApproved)
            } else {
                defaultApproved
            }

            result += DealEntity(
                syncKey = syncKey,
                title = title,
                summary = obj.optString("summary", "").trim(),
                description = obj.optString("description", "").trim(),
                category = normalizedCategory,
                badge = normalizedBadge,
                brandName = obj.optString("brandName", "YaHalyava").trim(),
                promoCode = obj.optString("promoCode", "").trim(),
                targetUrl = targetUrl,
                imageUri = obj.optString("imageUri", "drawable:img_deal_samples").trim()
                    .ifBlank { "drawable:img_deal_samples" },
                expiresAtLabel = obj.optString("expiresAtLabel", "").trim(),
                isFeatured = obj.optBoolean("isFeatured", false),
                isPublished = obj.optBoolean("isPublished", true),
                createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                previousTargetUrl = previousTargetUrl,
                isLinkApproved = isLinkApproved
            )
        }
        return result
    }

    private fun parseAds(items: List<Map<String, Any?>>): List<AdPlacementEntity> {
        val result = ArrayList<AdPlacementEntity>(items.size)
        for (obj in items) {
            val syncKey = obj.optString("syncKey", "").trim()
            val title = obj.optString("title", "").trim()
            if (syncKey.isBlank() || title.isBlank()) continue

            val adType = AdType.fromName(obj.optString("adType", AdType.TEXT_AD.name)).name
            val slot = AdPlacementSlot.fromName(obj.optString("slot", AdPlacementSlot.FEED_INLINE.name)).name
            val durationUnit = AdDurationUnit.fromName(obj.optString("durationUnit", AdDurationUnit.UNLIMITED.name)).name

            result += AdPlacementEntity(
                syncKey = syncKey,
                title = title,
                adType = adType,
                slot = slot,
                imageUri = obj.optString("imageUri", "").trim(),
                targetUrl = obj.optString("targetUrl", "").trim(),
                htmlCode = obj.optString("htmlCode", "").trim(),
                textHeadline = obj.optString("textHeadline", title).trim(),
                textBody = obj.optString("textBody", "").trim(),
                textCtaLabel = obj.optString("textCtaLabel", "Детальніше →").trim(),
                textAccentColor = obj.optString("textAccentColor", "CORAL").trim(),
                heightDp = obj.optInt("heightDp", 120).coerceIn(72, 260),
                isActive = obj.optBoolean("isActive", true),
                durationValue = obj.optInt("durationValue", 0).coerceAtLeast(0),
                durationUnit = durationUnit,
                expiresAtMillis = obj.optLongOrNull("expiresAtMillis"),
                createdAt = obj.optLong("createdAt", System.currentTimeMillis())
            )
        }
        return result
    }

    private fun parseGiveaways(items: List<Map<String, Any?>>): List<GiveawayEntity> {
        val result = ArrayList<GiveawayEntity>(items.size)
        for (obj in items) {
            val syncKey = obj.optString("syncKey", "").trim()
            val title = obj.optString("title", "").trim()
            if (syncKey.isBlank() || title.isBlank()) continue

            result += GiveawayEntity(
                syncKey = syncKey,
                title = title,
                prizeDescription = obj.optString("prizeDescription", "").trim(),
                emoji = obj.optString("emoji", "🎁").ifBlank { "🎁" },
                drawDateLabel = obj.optString("drawDateLabel", "").trim(),
                minPointsRequired = obj.optInt("minPointsRequired", 0).coerceAtLeast(0),
                isActive = obj.optBoolean("isActive", true),
                createdAt = obj.optLong("createdAt", System.currentTimeMillis())
            )
        }
        return result
    }

    private fun parseMenuItems(items: List<Map<String, Any?>>): List<MenuItemEntity> {
        val result = ArrayList<MenuItemEntity>(items.size)
        for (obj in items) {
            val syncKey = obj.optString("syncKey", "").trim()
            val title = obj.optString("title", "").trim()
            if (syncKey.isBlank() || title.isBlank()) continue

            val iconKey = MenuIconKey.fromName(obj.optString("iconKey", MenuIconKey.STAR.name)).name
            val actionType = MenuActionType.fromName(obj.optString("actionType", MenuActionType.INFO_PAGE.name)).name

            result += MenuItemEntity(
                syncKey = syncKey,
                parentId = null,
                title = title,
                subtitle = obj.optString("subtitle", "").trim(),
                iconKey = iconKey,
                customIconUri = obj.optString("customIconUri", "").trim(),
                actionType = actionType,
                actionValue = obj.optString("actionValue", "").trim(),
                imageUri = obj.optString("imageUri", "").trim(),
                bodyText = obj.optString("bodyText", "").trim(),
                ctaLabel = obj.optString("ctaLabel", "").trim(),
                sortOrder = obj.optInt("sortOrder", 100),
                isVisible = obj.optBoolean("isVisible", true),
                isPublished = obj.optBoolean("isPublished", true)
            )
        }
        return result
    }

    fun buildPortalFeedJson(
        feedVersion: Int,
        deals: List<DealEntity>,
        ads: List<AdPlacementEntity>,
        giveaways: List<GiveawayEntity>,
        menuItems: List<MenuItemEntity>,
        announcement: GitHubAnnouncement? = null,
        adConfig: AdFeedConfig? = null
    ): String {
        val isoFormatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val root = JSONObject().apply {
            put("feedVersion", feedVersion.coerceAtLeast(1))
            put("updatedAt", isoFormatter.format(Date()))
            if (adConfig != null) {
                val cfg = adConfig.normalized()
                put(
                    "adConfig",
                    JSONObject().apply {
                        put("googleAdsEnabled", cfg.googleAdsEnabled)
                        put("feedInterval", cfg.feedInterval)
                        put("mixMode", cfg.mixMode.code)
                        put("maxGoogleInFeed", cfg.maxGoogleInFeed)
                        put("webInFeedSlotId", cfg.webInFeedSlotId)
                        put("webDetailSlotId", cfg.webDetailSlotId)
                        put("androidNativeUnitId", cfg.androidNativeUnitId)
                    }
                )
            }
            put(
                "announcement",
                JSONObject().apply {
                    put("id", announcement?.id ?: "ota_live_$feedVersion")
                    put("title", announcement?.title ?: "🚀 YaHalyava — живі оновлення")
                    put(
                        "message",
                        announcement?.message
                            ?: "Нові публікації, акції та матеріали доставляються автоматично без оновлення APK."
                    )
                    put("targetUrl", announcement?.targetUrl ?: "https://yarprint.pp.ua/?lang=uk")
                    put("isActive", announcement?.isActive ?: false)
                }
            )
            put(
                "deals",
                JSONArray().apply {
                    deals.filter { it.isPublished && it.title.isNotBlank() }.forEach { deal ->
                        put(
                            JSONObject().apply {
                                put("syncKey", deal.syncKey.ifBlank { "gh_deal_${deal.id}" })
                                put("title", deal.title)
                                put("summary", deal.summary)
                                put("description", deal.description)
                                put("category", deal.category)
                                put("badge", deal.badge)
                                put("brandName", deal.brandName)
                                put("promoCode", deal.promoCode)
                                put("targetUrl", deal.targetUrl)
                                put("previousTargetUrl", deal.previousTargetUrl)
                                put("isLinkApproved", deal.isLinkApproved)
                                put("imageUri", deal.imageUri)
                                put("expiresAtLabel", deal.expiresAtLabel)
                                put("isFeatured", deal.isFeatured)
                                put("isPublished", deal.isPublished)
                                put("createdAt", deal.createdAt)
                            }
                        )
                    }
                }
            )
            put(
                "ads",
                JSONArray().apply {
                    ads.filter { it.isActive && it.title.isNotBlank() }.forEach { ad ->
                        put(
                            JSONObject().apply {
                                put("syncKey", ad.syncKey.ifBlank { "gh_ad_${ad.id}" })
                                put("title", ad.title)
                                put("adType", ad.adType)
                                put("slot", ad.slot)
                                put("imageUri", ad.imageUri)
                                put("targetUrl", ad.targetUrl)
                                put("textHeadline", ad.textHeadline)
                                put("textBody", ad.textBody)
                                put("textCtaLabel", ad.textCtaLabel)
                                put("textAccentColor", ad.textAccentColor)
                                put("heightDp", ad.heightDp)
                                put("isActive", ad.isActive)
                                put("durationValue", ad.durationValue)
                                put("durationUnit", ad.durationUnit)
                                ad.expiresAtMillis?.let { put("expiresAtMillis", it) }
                                put("createdAt", ad.createdAt)
                            }
                        )
                    }
                }
            )
            put(
                "giveaways",
                JSONArray().apply {
                    giveaways.filter { it.isActive && it.title.isNotBlank() }.forEach { gw ->
                        put(
                            JSONObject().apply {
                                put("syncKey", gw.syncKey.ifBlank { "gh_gw_${gw.id}" })
                                put("title", gw.title)
                                put("prizeDescription", gw.prizeDescription)
                                put("emoji", gw.emoji)
                                put("drawDateLabel", gw.drawDateLabel)
                                put("minPointsRequired", gw.minPointsRequired)
                                put("isActive", gw.isActive)
                                put("createdAt", gw.createdAt)
                            }
                        )
                    }
                }
            )
            put(
                "menuItems",
                JSONArray().apply {
                    menuItems.filter { it.isPublished && it.isVisible && it.title.isNotBlank() }.forEach { menu ->
                        put(
                            JSONObject().apply {
                                put("syncKey", menu.syncKey.ifBlank { "gh_menu_${menu.id}" })
                                put("title", menu.title)
                                put("subtitle", menu.subtitle)
                                put("iconKey", menu.iconKey)
                                put("customIconUri", menu.customIconUri)
                                put("actionType", menu.actionType)
                                put("actionValue", menu.actionValue)
                                put("imageUri", menu.imageUri)
                                put("bodyText", menu.bodyText)
                                put("ctaLabel", menu.ctaLabel)
                                put("sortOrder", menu.sortOrder)
                                put("isVisible", menu.isVisible)
                                put("isPublished", menu.isPublished)
                            }
                        )
                    }
                }
            )
        }
        return root.toString(2)
    }

    fun parseReleaseManifestJson(
        rawJson: String,
        fallbackApkUrl: String = latestApkDownloadUrl()
    ): GitHubReleaseInfo {
        val root = SimpleJsonParser.parseObject(rawJson)
        val versionCode = root.optInt("versionCode", 0)
        val versionName = root.optString("versionName", "").trim()
            .ifBlank { if (versionCode > 0) "1.0.$versionCode" else "" }
        val apkUrl = root.optString("apkUrl", "").trim()
            .ifBlank { fallbackApkUrl }
        val releaseNotes = root.optString("releaseNotes", "").trim()
        val commitSha = root.optString("commitSha", "").trim()
        val signingSha256 = root.optString("signingSha256", "").trim().lowercase()
        val apkSha256 = root.optString("apkSha256", "").trim().lowercase()
        val apkSizeBytes = root.optLong("apkSize", -1L).takeIf { it > 0L } ?: -1L
        return GitHubReleaseInfo(
            versionCode = versionCode,
            versionName = versionName,
            apkUrl = apkUrl,
            releaseNotes = releaseNotes,
            commitSha = commitSha,
            signingSha256 = signingSha256,
            apkSha256 = apkSha256,
            apkSizeBytes = apkSizeBytes
        )
    }

    fun parseGitHubReleaseApiJson(
        rawJson: String,
        fallbackApkUrl: String = latestApkDownloadUrl()
    ): GitHubReleaseInfo? {
        val root = SimpleJsonParser.parseObject(rawJson)
        val releaseName = root.optString("name", "").trim()
        val tagName = root.optString("tag_name", "").trim()
        val body = root.optString("body", "").trim()

        val versionMatch = Regex("""v?(\d+\.\d+\.(\d+))""").find("$releaseName $body $tagName")
        val versionName = versionMatch?.groupValues?.getOrNull(1) ?: ""
        val buildNumber = versionMatch?.groupValues?.getOrNull(2)?.toIntOrNull() ?: 0
        if (buildNumber <= 0 && versionName.isBlank()) return null

        var apkDownloadUrl = fallbackApkUrl
        for (asset in root.optObjectList("assets")) {
            val assetName = asset.optString("name", "")
            val downloadUrl = asset.optString("browser_download_url", "")
            if (assetName.endsWith(".apk", ignoreCase = true) && downloadUrl.isNotBlank()) {
                apkDownloadUrl = downloadUrl
                break
            }
        }

        return GitHubReleaseInfo(
            versionCode = buildNumber,
            versionName = versionName.ifBlank { "1.0.$buildNumber" },
            apkUrl = apkDownloadUrl,
            releaseNotes = releaseName.ifBlank { body.take(180) }
        )
    }

    suspend fun publishPortalFeedToGitHub(
        token: String,
        minLocalVersion: Int,
        repo: String = BuildConfig.GITHUB_REPO,
        buildPayload: suspend (nextVersion: Int) -> String
    ): GitHubPublishResult = withContext(Dispatchers.IO) {
        val cleanToken = token.trim()
        if (cleanToken.isEmpty()) {
            return@withContext GitHubPublishResult(ok = false, error = "TOKEN_MISSING")
        }
        val endpoint = "https://api.github.com/repos/${BuildConfig.GITHUB_OWNER}/$repo/contents/portal-feed.json"
        try {
            for (attempt in 0..1) {
                var existingSha: String? = null
                var remoteVersion = 0
                var remoteRawJson: String? = null
                val getConn = (URL("$endpoint?ref=${BuildConfig.GITHUB_BRANCH}&t=${System.currentTimeMillis()}").openConnection() as HttpURLConnection).apply {
                    connectTimeout = CONNECT_TIMEOUT_MS
                    readTimeout = READ_TIMEOUT_MS
                    requestMethod = "GET"
                    useCaches = false
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("Authorization", "Bearer $cleanToken")
                    setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
                    setRequestProperty("User-Agent", "YaHalyava-Android/${BuildConfig.VERSION_NAME}")
                }
                val getCode = try {
                    getConn.responseCode
                } finally {
                    // stream read below before disconnect
                }
                if (getCode in 200..299) {
                    val bodyText = getConn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                    getConn.disconnect()
                    val meta = SimpleJsonParser.parseObject(bodyText)
                    existingSha = meta.optString("sha", "").takeIf { it.isNotBlank() }
                    val contentB64 = meta.optString("content", "").replace(Regex("\\s+"), "")
                    if (contentB64.isNotBlank()) {
                        runCatching {
                            val decoded = String(Base64.decode(contentB64, Base64.DEFAULT), Charsets.UTF_8)
                            remoteRawJson = decoded
                            remoteVersion = SimpleJsonParser.parseObject(decoded).optInt("feedVersion", 0)
                        }
                    }
                } else {
                    runCatching { getConn.errorStream?.close() }
                    getConn.disconnect()
                    if (getCode == 401 || getCode == 403) {
                        return@withContext GitHubPublishResult(ok = false, error = "AUTH_HTTP_$getCode")
                    }
                    if (getCode != 404) {
                        return@withContext GitHubPublishResult(ok = false, error = "READ_HTTP_$getCode")
                    }
                }

                val nextVersion = maxOf(remoteVersion + 1, minLocalVersion + 1, 2)
                val rawGenerated = buildPayload(nextVersion)
                val jsonPayload = mergePreservedRemoteKeys(rawGenerated, remoteRawJson).trimEnd() + "\n"
                val contentEncoded = Base64.encodeToString(jsonPayload.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
                val putBody = JSONObject().apply {
                    put("message", "chore(feed): update portal-feed.json v$nextVersion from Android admin")
                    put("content", contentEncoded)
                    put("branch", BuildConfig.GITHUB_BRANCH)
                    if (!existingSha.isNullOrBlank()) {
                        put("sha", existingSha)
                    }
                }.toString()

                val putConn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    connectTimeout = CONNECT_TIMEOUT_MS
                    readTimeout = READ_TIMEOUT_MS + 4_000
                    requestMethod = "PUT"
                    doOutput = true
                    useCaches = false
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("Authorization", "Bearer $cleanToken")
                    setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
                    setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    setRequestProperty("User-Agent", "YaHalyava-Android/${BuildConfig.VERSION_NAME}")
                }
                putConn.outputStream.use { it.write(putBody.toByteArray(Charsets.UTF_8)) }
                val putCode = putConn.responseCode
                if (putCode == 409 && attempt == 0) {
                    runCatching { putConn.errorStream?.close() }
                    putConn.disconnect()
                    continue
                }
                if (putCode in 200..299) {
                    val savedText = putConn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                    putConn.disconnect()
                    val commitUrl = runCatching {
                        val savedObj = SimpleJsonParser.parseObject(savedText)
                        savedObj.optObject("commit")?.optString("html_url", "").orEmpty()
                    }.getOrDefault("")
                    return@withContext GitHubPublishResult(
                        ok = true,
                        feedVersion = nextVersion,
                        commitUrl = commitUrl
                    )
                } else {
                    val errText = runCatching {
                        putConn.errorStream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
                    }.getOrDefault("")
                    putConn.disconnect()
                    val detail = runCatching {
                        SimpleJsonParser.parseObject(errText).optString("message", "").take(120)
                    }.getOrDefault("")
                    return@withContext GitHubPublishResult(
                        ok = false,
                        error = if (detail.isNotBlank()) "HTTP_$putCode: $detail" else "HTTP_$putCode"
                    )
                }
            }
            GitHubPublishResult(ok = false, error = "HTTP_409_CONFLICT")
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            GitHubPublishResult(ok = false, error = t.message?.take(120) ?: "NETWORK_ERROR")
        }
    }

    private val PRESERVED_REMOTE_KEYS = listOf(
        "socialChannels",
        "categoryButtons",
        "pricingPlans",
        "holidays",
        "adConfig"
    )

    internal fun mergePreservedRemoteKeys(generatedJson: String, remoteRawJson: String?): String {
        if (remoteRawJson.isNullOrBlank()) return generatedJson
        return runCatching {
            val outObj = JSONObject(generatedJson)
            val remoteObj = JSONObject(remoteRawJson)
            var changed = false
            for (key in PRESERVED_REMOTE_KEYS) {
                if (!outObj.has(key) && remoteObj.has(key)) {
                    outObj.put(key, remoteObj.get(key))
                    changed = true
                }
            }
            if (changed) outObj.toString(2) else generatedJson
        }.getOrDefault(generatedJson)
    }

    private fun httpGet(url: String): String {
        val separator = if (url.contains("?")) "&" else "?"
        val cacheBustedUrl = "$url${separator}t=${System.currentTimeMillis() / 30_000L}"
        val connection = (URL(cacheBustedUrl).openConnection() as HttpURLConnection).apply {
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            requestMethod = "GET"
            instanceFollowRedirects = true
            useCaches = false
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "YaHalyava-Android/${BuildConfig.VERSION_NAME}")
        }
        return try {
            val code = connection.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("HTTP_$code")
            }
            connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }
}
