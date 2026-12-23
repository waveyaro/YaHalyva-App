package com.example.data.local

import com.example.data.model.DealBadge
import com.example.data.model.DealCategory
import com.example.data.model.DealEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class HumanitarianAidFetchResult(
    val deals: List<DealEntity>,
    val sourceUsed: String,
    val error: String? = null
)

/**
 * Fetches humanitarian aid news for Android with brand scrubbing so third-party
 * source names never appear in public UI. All newly imported items ALWAYS start
 * with isLinkApproved = false until an Admin explicitly reviews and approves them.
 */
object HumanitarianAidSync {
    private const val LIVE_DEALS_URL = "https://yahalyva.pp.ua/live-deals.json"
    const val DEFAULT_AID_RSS_URL = "https://to4ka.fun/category/novyny/feed/"
    private const val BRAND_LABEL = "YaHalyava • Допомога"
    private const val MAX_ITEMS = 16
    private const val CONNECT_TIMEOUT_MS = 10_000
    private const val READ_TIMEOUT_MS = 15_000

    private val sourceScrubRegex = Regex(
        pattern = """https?://(?:www\.)?to4ka\.fun[^\s]*|\bto4ka\.fun\b|\bto4ka\b""",
        options = setOf(RegexOption.IGNORE_CASE)
    )

    fun scrubSourceBrand(raw: String): String =
        raw.replace(sourceScrubRegex, "")
            .replace(Regex("""Читати далі\s*»?|The post .*? appeared first on .*?\.?$""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\s{2,}"""), " ")
            .trim()

    suspend fun fetchHumanitarianNews(
        existingSyncKeys: Set<String> = emptySet()
    ): HumanitarianAidFetchResult = withContext(Dispatchers.IO) {
        // 1. Primary source: same live-deals.json feed powering the website
        val liveAttempt = runCatching { fetchFromLiveDealsJson() }
        val liveDeals = liveAttempt.getOrDefault(emptyList())
        if (liveDeals.isNotEmpty()) {
            return@withContext HumanitarianAidFetchResult(
                deals = liveDeals,
                sourceUsed = "PORTAL_LIVE"
            )
        }

        // 2. Fallback source: direct RSS import (always link-locked & brand-scrubbed)
        val rssAttempt = RssFeedImporter.fetchAndBuildDeals(
            feedUrl = DEFAULT_AID_RSS_URL,
            existingSyncKeys = existingSyncKeys,
            publishAsLocked = true
        )
        rssAttempt.fold(
            onSuccess = { imported ->
                val cleaned = imported.deals.map { deal ->
                    deal.copy(
                        syncKey = deal.syncKey.removePrefix("rss_").let { "aid_news_$it" },
                        title = scrubSourceBrand(deal.title).ifBlank { deal.title },
                        summary = scrubSourceBrand(deal.summary).ifBlank { "Новина про гуманітарну допомогу — очікує перевірки." },
                        description = scrubSourceBrand(deal.description).ifBlank { deal.title },
                        category = DealCategory.HUMANITARIAN.name,
                        brandName = BRAND_LABEL,
                        isPublished = true,
                        isLinkApproved = false
                    )
                }
                HumanitarianAidFetchResult(
                    deals = cleaned,
                    sourceUsed = "RSS_FALLBACK"
                )
            },
            onFailure = { err ->
                HumanitarianAidFetchResult(
                    deals = emptyList(),
                    sourceUsed = "NONE",
                    error = err.message ?: liveAttempt.exceptionOrNull()?.message ?: "SYNC_FAILED"
                )
            }
        )
    }

    private fun fetchFromLiveDealsJson(): List<DealEntity> {
        val url = "$LIVE_DEALS_URL?t=${System.currentTimeMillis()}"
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "YaHalyava-Android/2.0")
            setRequestProperty("Accept", "application/json")
        }
        val body = try {
            if (conn.responseCode !in 200..299) {
                throw IllegalStateException("HTTP ${conn.responseCode}")
            }
            conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            conn.disconnect()
        }

        val root = JSONObject(body)
        val arr = root.optJSONArray("deals") ?: return emptyList()
        val now = System.currentTimeMillis()
        val results = mutableListOf<DealEntity>()

        for (i in 0 until arr.length()) {
            if (results.size >= MAX_ITEMS) break
            val obj = arr.optJSONObject(i) ?: continue
            val rawSyncKey = obj.optString("syncKey", "").trim()
            val rawCategory = obj.optString("category", "").trim()
            val isAid = rawCategory.equals(DealCategory.HUMANITARIAN.name, ignoreCase = true) ||
                rawSyncKey.startsWith("aid_news_", ignoreCase = true) ||
                rawSyncKey.startsWith("to4ka_aid_", ignoreCase = true)
            if (!isAid) continue

            val title = scrubSourceBrand(obj.optString("title", ""))
            if (title.isBlank()) continue
            val summary = scrubSourceBrand(obj.optString("summary", ""))
                .ifBlank { "Новина про гуманітарну допомогу — очікує перевірки." }
            val description = scrubSourceBrand(obj.optString("description", ""))
                .ifBlank { summary }
            val rawImage = obj.optString("imageUri", "").trim()
            val resolvedImage = when {
                rawImage.startsWith("http://", ignoreCase = true) ||
                    rawImage.startsWith("https://", ignoreCase = true) ||
                    rawImage.startsWith("drawable:") -> rawImage
                rawImage.startsWith("assets/") -> "https://yahalyva.pp.ua/$rawImage"
                else -> "drawable:img_deal_samples"
            }
            val badgeName = DealBadge.fromName(obj.optString("badge", "NEU")).name
            val createdAt = obj.optLong("createdAt", 0L).takeIf { it > 0L }
                ?: (now - results.size * 1_000L)

            results += DealEntity(
                title = title,
                summary = summary,
                description = description,
                category = DealCategory.HUMANITARIAN.name,
                badge = badgeName,
                brandName = BRAND_LABEL,
                promoCode = "",
                targetUrl = obj.optString("targetUrl", "").trim(),
                imageUri = resolvedImage,
                expiresAtLabel = obj.optString("expiresAtLabel", "На перевірці")
                    .ifBlank { "На перевірці" },
                isFeatured = false,
                isPublished = obj.optBoolean("isPublished", true),
                viewsCount = 0,
                createdAt = createdAt,
                syncKey = rawSyncKey.ifBlank { "aid_news_${title.hashCode()}" },
                previousTargetUrl = obj.optString("previousTargetUrl", "").trim(),
                isLinkApproved = false
            )
        }
        return results
    }
}
