package com.example.data.local

import com.example.data.model.DealBadge
import com.example.data.model.DealCategory
import com.example.data.model.DealEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.security.MessageDigest

data class RssImportResult(
    val deals: List<DealEntity>,
    val skippedDuplicates: Int,
    val totalParsed: Int
)

/**
 * Fetches and parses external RSS 2.0 or Atom feeds into locked DealEntity drafts.
 * Every imported item ALWAYS starts with isLinkApproved = false so users cannot
 * follow any external link until an Admin explicitly edits and approves it.
 */
object RssFeedImporter {
    private const val MAX_BYTES = 2 * 1024 * 1024
    private const val MAX_ITEMS = 20
    private const val CONNECT_TIMEOUT_MS = 10_000
    private const val READ_TIMEOUT_MS = 15_000

    private data class RawRssEntry(
        val title: String,
        val link: String,
        val description: String,
        val imageUrl: String,
        val sourceBrand: String
    )

    suspend fun fetchAndBuildDeals(
        feedUrl: String,
        existingSyncKeys: Set<String>,
        publishAsLocked: Boolean
    ): Result<RssImportResult> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanFeedUrl = sanitizeHttpUrl(feedUrl)
                ?: throw IllegalArgumentException("Вкажіть коректне посилання https:// на RSS-стрічку")

            val xml = downloadFeedXml(cleanFeedUrl)
            val channelHost = runCatching {
                URI(cleanFeedUrl).host?.removePrefix("www.").orEmpty()
            }.getOrDefault("")
            val rawEntries = parseXmlEntries(xml, channelHost)
            if (rawEntries.isEmpty()) {
                throw IllegalStateException("У стрічці не знайдено жодного запису RSS або Atom")
            }

            val newDeals = mutableListOf<DealEntity>()
            var skipped = 0
            val seenLocal = HashSet(existingSyncKeys)

            for ((index, entry) in rawEntries.take(MAX_ITEMS).withIndex()) {
                val safeLink = sanitizeHttpUrl(entry.link).orEmpty()
                val syncKey = buildSyncKey(safeLink, entry.title)
                if (!seenLocal.add(syncKey)) {
                    skipped += 1
                    continue
                }

                val cleanTitle = stripHtmlAndTrim(entry.title, 140)
                if (cleanTitle.isBlank()) continue
                val cleanBody = stripHtmlAndTrim(entry.description, 1200)
                val summary = if (cleanBody.length > 180) {
                    cleanBody.take(177).trimEnd() + "..."
                } else {
                    cleanBody.ifBlank { "Імпортовано з RSS — очікує редагування адміном." }
                }
                val category = detectCategory("$channelHost $safeLink $cleanTitle $cleanBody".lowercase())
                val badge = if (index == 0) DealBadge.NEU else DealBadge.TOP
                val safeImage = sanitizeHttpUrl(entry.imageUrl) ?: "drawable:img_deal_samples"
                val brand = entry.sourceBrand.ifBlank { channelHost.ifBlank { "RSS Source" } }.take(40)

                newDeals += DealEntity(
                    title = cleanTitle,
                    summary = summary,
                    description = cleanBody.ifBlank { cleanTitle },
                    category = category.name,
                    badge = badge.name,
                    brandName = brand,
                    promoCode = "",
                    targetUrl = safeLink,
                    imageUri = safeImage,
                    expiresAtLabel = "На перевірці",
                    isFeatured = false,
                    isPublished = publishAsLocked,
                    viewsCount = 0,
                    createdAt = System.currentTimeMillis() - (index * 1000L),
                    syncKey = syncKey,
                    previousTargetUrl = "",
                    isLinkApproved = false
                )
            }

            RssImportResult(
                deals = newDeals,
                skippedDuplicates = skipped,
                totalParsed = rawEntries.size
            )
        }
    }

    private fun downloadFeedXml(feedUrl: String): String {
        val conn = (URL(feedUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "YaHalyava-RSS-Importer/1.0")
            setRequestProperty("Accept", "application/rss+xml, application/atom+xml, application/xml, text/xml;q=0.9, */*;q=0.5")
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("Сервер повернув код HTTP $code")
            }
            val bytes = conn.inputStream.use { stream ->
                val buffer = ByteArray(8192)
                val out = java.io.ByteArrayOutputStream()
                var total = 0
                while (true) {
                    val read = stream.read(buffer)
                    if (read <= 0) break
                    total += read
                    if (total > MAX_BYTES) {
                        throw IllegalStateException("RSS-файл занадто великий (понад 2 МБ)")
                    }
                    out.write(buffer, 0, read)
                }
                out.toByteArray()
            }
            return String(bytes, Charsets.UTF_8)
        } finally {
            conn.disconnect()
        }
    }

    private fun parseXmlEntries(xml: String, defaultBrand: String): List<RawRssEntry> {
        val sanitizedXml = xml
            .replace(Regex("<!DOCTYPE[^>]*>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), "")
            .replace(Regex("<!ENTITY[^>]*>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), "")
        val factory = XmlPullParserFactory.newInstance().apply {
            isNamespaceAware = false
            runCatching { setFeature(XmlPullParser.FEATURE_PROCESS_DOCDECL, false) }
        }
        val parser = factory.newPullParser()
        parser.setInput(StringReader(sanitizedXml))

        val entries = mutableListOf<RawRssEntry>()
        var inItem = false
        var currentTag = ""
        var title = ""
        var link = ""
        var description = ""
        var imageUrl = ""
        var feedTitle = defaultBrand

        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT && entries.size < MAX_ITEMS) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    val name = parser.name.orEmpty().lowercase()
                    if (name == "item" || name == "entry") {
                        inItem = true
                        title = ""
                        link = ""
                        description = ""
                        imageUrl = ""
                    } else if (inItem) {
                        currentTag = name
                        if (name == "link") {
                            val href = parser.getAttributeValue(null, "href").orEmpty()
                            if (href.isNotBlank() && link.isBlank()) {
                                link = href.trim()
                            }
                        } else if (name == "enclosure" || name == "media:content" || name == "media:thumbnail") {
                            val urlAttr = parser.getAttributeValue(null, "url").orEmpty()
                            val typeAttr = parser.getAttributeValue(null, "type").orEmpty().lowercase()
                            if (urlAttr.isNotBlank() && imageUrl.isBlank() &&
                                (typeAttr.isBlank() || typeAttr.startsWith("image/"))
                            ) {
                                imageUrl = urlAttr.trim()
                            }
                        }
                    } else if (name == "title" && feedTitle == defaultBrand) {
                        currentTag = "channel_title"
                    }
                }
                XmlPullParser.TEXT -> {
                    val text = parser.text.orEmpty()
                    if (inItem && text.isNotBlank()) {
                        when (currentTag) {
                            "title" -> title += text
                            "link" -> if (link.isBlank()) link += text.trim()
                            "description", "summary", "content", "content:encoded" -> {
                                if (description.length < 2000) description += text
                                if (imageUrl.isBlank()) {
                                    imageUrl = extractFirstImgSrc(text).orEmpty()
                                }
                            }
                        }
                    } else if (currentTag == "channel_title" && text.isNotBlank()) {
                        feedTitle = stripHtmlAndTrim(text, 40).ifBlank { defaultBrand }
                    }
                }
                XmlPullParser.END_TAG -> {
                    val name = parser.name.orEmpty().lowercase()
                    if (inItem && (name == "item" || name == "entry")) {
                        if (title.isNotBlank()) {
                            entries += RawRssEntry(
                                title = title.trim(),
                                link = link.trim(),
                                description = description.trim(),
                                imageUrl = imageUrl.trim(),
                                sourceBrand = feedTitle
                            )
                        }
                        inItem = false
                    }
                    currentTag = ""
                }
            }
            event = parser.next()
        }
        return entries
    }

    private fun extractFirstImgSrc(html: String): String? {
        val match = Regex("""<img[^>]+src\s*=\s*["']([^"']+)["']""", RegexOption.IGNORE_CASE).find(html)
        return match?.groupValues?.getOrNull(1)?.trim()
    }

    private fun stripHtmlAndTrim(input: String, maxLen: Int): String {
        val cleaned = input
            .replace(Regex("<script[^>]*>[\\s\\S]*?</script>", RegexOption.IGNORE_CASE), " ")
            .replace(Regex("<style[^>]*>[\\s\\S]*?</style>", RegexOption.IGNORE_CASE), " ")
            .replace(Regex("<[^>]+>"), " ")
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace(Regex("\\s+"), " ")
            .trim()
        return if (cleaned.length > maxLen) cleaned.take(maxLen).trimEnd() else cleaned
    }

    private fun sanitizeHttpUrl(raw: String?): String? {
        val trimmed = raw.orEmpty().trim()
        if (trimmed.isBlank()) return null
        return runCatching {
            val uri = URI(trimmed)
            val scheme = uri.scheme?.lowercase()
            if (scheme == "http" || scheme == "https") {
                if (!uri.host.isNullOrBlank()) uri.toString() else null
            } else {
                null
            }
        }.getOrNull()
    }

    private fun detectCategory(signal: String): DealCategory = when {
        listOf(
            "to4ka.fun", "гуманітар", "гуманитар", "допомог", "помощ", "виплат", "выплат",
            "впо", "переселен", "субсид", "продуктовий набір", "червоний хрест", "unhcr", "unicef"
        ).any { it in signal } ->
            DealCategory.HUMANITARIAN
        listOf("розіграш", "вигра", "приз", "конкурс", "giveaway", "gewinn").any { it in signal } ->
            DealCategory.GEWINNSPIELE
        listOf("тест", "огляд", "product test").any { it in signal } ->
            DealCategory.PRODUKTTESTS
        listOf("пробник", "зразк", "безкоштовн", "free", "даром", "0 грн").any { it in signal } ->
            DealCategory.GRATISPROBEN
        else -> DealCategory.GUTSCHEINE
    }

    private fun buildSyncKey(link: String, title: String): String {
        val seed = (link.lowercase() + "|" + title.lowercase()).toByteArray(Charsets.UTF_8)
        val digest = MessageDigest.getInstance("SHA-256").digest(seed)
        val hex = digest.joinToString("") { "%02x".format(it) }.take(16)
        return "rss_$hex"
    }
}
