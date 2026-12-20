package com.example.data.local

import androidx.core.text.HtmlCompat
import com.example.data.model.DealBadge
import com.example.data.model.DealCategory
import com.example.data.model.DealEntity
import java.io.StringReader
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import kotlin.math.abs
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory

data class PromoterSyncResult(
    val deals: List<DealEntity>,
    val sourceUsed: String,
    val error: String? = null
)

object PromoterInUaSync {

    private const val BASE_URL = "https://promoter.in.ua"
    private const val RSS_URL = "$BASE_URL/feed/"
    private const val WP_JSON_URL = "$BASE_URL/wp-json/wp/v2/posts?per_page=12&_embed"
    private const val WP_JSON_LITE_URL = "$BASE_URL/wp-json/wp/v2/posts?per_page=12"
    private const val CONNECT_TIMEOUT_MS = 9_000
    private const val READ_TIMEOUT_MS = 15_000
    private const val MAX_ITEMS = 12

    private data class RawPost(
        val title: String,
        val link: String,
        val summary: String,
        val fullText: String,
        val imageUrl: String,
        val categoriesText: String
    )

    suspend fun fetchBrandedDeals(): PromoterSyncResult = withContext(Dispatchers.IO) {
        val errors = mutableListOf<String>()

        // Strategy 1: WordPress REST JSON (/wp-json/wp/v2/posts?_embed) — includes article images
        try {
            val json = httpGetText(WP_JSON_URL)
            val rawPosts = parseWpJsonPosts(json)
            if (rawPosts.isNotEmpty()) {
                return@withContext PromoterSyncResult(
                    deals = rawPosts.take(MAX_ITEMS).mapIndexed { idx, post ->
                        toBrandedHumorousDeal(post, idx)
                    },
                    sourceUsed = "WP_JSON"
                )
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            errors += "JSON: ${t.message ?: t::class.java.simpleName}"
        }

        // Strategy 1b: Lighter WordPress REST JSON without _embed (still contains content.rendered & yoast_head_json)
        try {
            val json = httpGetText(WP_JSON_LITE_URL)
            val rawPosts = parseWpJsonPosts(json)
            if (rawPosts.isNotEmpty()) {
                return@withContext PromoterSyncResult(
                    deals = rawPosts.take(MAX_ITEMS).mapIndexed { idx, post ->
                        toBrandedHumorousDeal(post, idx)
                    },
                    sourceUsed = "WP_JSON_LITE"
                )
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            errors += "JSON_LITE: ${t.message ?: t::class.java.simpleName}"
        }

        // Strategy 2: RSS 2.0 feed (/feed/)
        try {
            val xml = httpGetText(RSS_URL)
            val rawPosts = parseRssPosts(xml)
            if (rawPosts.isNotEmpty()) {
                return@withContext PromoterSyncResult(
                    deals = rawPosts.take(MAX_ITEMS).mapIndexed { idx, post ->
                        toBrandedHumorousDeal(post, idx)
                    },
                    sourceUsed = "RSS"
                )
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            errors += "RSS: ${t.message ?: t::class.java.simpleName}"
        }

        // Strategy 3: HTML homepage fallback
        try {
            val html = httpGetText(BASE_URL)
            val rawPosts = parseHtmlFallbackPosts(html)
            if (rawPosts.isNotEmpty()) {
                return@withContext PromoterSyncResult(
                    deals = rawPosts.take(MAX_ITEMS).mapIndexed { idx, post ->
                        toBrandedHumorousDeal(post, idx)
                    },
                    sourceUsed = "HTML"
                )
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            errors += "HTML: ${t.message ?: t::class.java.simpleName}"
        }

        PromoterSyncResult(
            deals = emptyList(),
            sourceUsed = "NONE",
            error = errors.joinToString(" | ").ifBlank { "NO_POSTS_FOUND" }
        )
    }

    private fun httpGetText(urlString: String, redirectsRemaining: Int = 3): String {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            requestMethod = "GET"
            instanceFollowRedirects = true
            setRequestProperty(
                "User-Agent",
                "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
            )
            setRequestProperty("Accept", "application/json, application/rss+xml, application/xml, text/html;q=0.9")
            setRequestProperty("Accept-Language", "uk-UA,uk;q=0.9,en;q=0.6")
        }
        return try {
            val code = conn.responseCode
            if (code in 300..399 && redirectsRemaining > 0) {
                val location = conn.getHeaderField("Location").orEmpty()
                if (location.isNotBlank()) {
                    val nextUrl = URL(URL(urlString), location).toString()
                    conn.disconnect()
                    return httpGetText(nextUrl, redirectsRemaining - 1)
                }
            }
            if (code !in 200..299) {
                error("HTTP $code")
            }
            conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun parseRssPosts(xml: String): List<RawPost> {
        val factory = XmlPullParserFactory.newInstance().apply {
            isNamespaceAware = false
        }
        val parser = factory.newPullParser().apply {
            setInput(StringReader(xml))
        }

        val posts = mutableListOf<RawPost>()
        var insideItem = false
        var title = ""
        var link = ""
        var descriptionHtml = ""
        var encodedHtml = ""
        var imageUrl = ""
        val categories = mutableListOf<String>()

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    val tag = parser.name.orEmpty().lowercase()
                    if (tag == "item") {
                        insideItem = true
                        title = ""
                        link = ""
                        descriptionHtml = ""
                        encodedHtml = ""
                        imageUrl = ""
                        categories.clear()
                    } else if (insideItem) {
                        when (tag) {
                            "title" -> title = runCatching { parser.nextText() }.getOrDefault("")
                            "link" -> link = runCatching { parser.nextText() }.getOrDefault("")
                            "description" -> descriptionHtml = runCatching { parser.nextText() }.getOrDefault("")
                            "content:encoded", "encoded" -> encodedHtml = runCatching { parser.nextText() }.getOrDefault("")
                            "category" -> {
                                val cat = runCatching { parser.nextText() }.getOrDefault("")
                                if (cat.isNotBlank()) categories += cat
                            }
                            "enclosure", "media:content", "media:thumbnail" -> {
                                val candidate = parser.getAttributeValue(null, "url").orEmpty()
                                val type = parser.getAttributeValue(null, "type").orEmpty()
                                if (imageUrl.isBlank() && candidate.isNotBlank() &&
                                    (type.isBlank() || type.startsWith("image", ignoreCase = true))
                                ) {
                                    imageUrl = candidate
                                }
                            }
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    if (parser.name.orEmpty().equals("item", ignoreCase = true) && insideItem) {
                        insideItem = false
                        val combinedHtml = if (encodedHtml.isNotBlank()) encodedHtml else descriptionHtml
                        val extractedImg = imageUrl.ifBlank { extractFirstImageUrl(combinedHtml).orEmpty() }
                        val cleanTitle = stripHtml(title)
                        val cleanSummary = stripHtml(descriptionHtml)
                        val cleanBody = stripHtml(combinedHtml)
                        if (cleanTitle.isNotBlank() && link.isNotBlank()) {
                            posts += RawPost(
                                title = cleanTitle,
                                link = link.trim(),
                                summary = cleanSummary,
                                fullText = cleanBody.ifBlank { cleanSummary },
                                imageUrl = extractedImg,
                                categoriesText = categories.joinToString(" ")
                            )
                        }
                    }
                }
            }
            eventType = parser.next()
        }
        return posts
    }

    private fun parseWpJsonPosts(rawJson: String): List<RawPost> {
        val trimmed = rawJson.trim()
        if (!trimmed.startsWith("[")) return emptyList()
        val array = JSONArray(trimmed)
        val posts = mutableListOf<RawPost>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val link = obj.optString("link").trim()
            val titleHtml = obj.optJSONObject("title")?.optString("rendered").orEmpty()
            val excerptHtml = obj.optJSONObject("excerpt")?.optString("rendered").orEmpty()
            val contentHtml = obj.optJSONObject("content")?.optString("rendered").orEmpty()

            var featuredImg = ""
            val embedded = obj.optJSONObject("_embedded")
            val mediaArr = embedded?.optJSONArray("wp:featuredmedia")
            if (mediaArr != null && mediaArr.length() > 0) {
                val mediaObj = mediaArr.optJSONObject(0)
                featuredImg = mediaObj?.optString("source_url").orEmpty()
                if (featuredImg.isBlank()) {
                    featuredImg = mediaObj?.optJSONObject("media_details")
                        ?.optJSONObject("sizes")
                        ?.optJSONObject("medium_large")
                        ?.optString("source_url")
                        .orEmpty()
                }
            }
            if (featuredImg.isBlank()) {
                featuredImg = obj.optJSONObject("yoast_head_json")
                    ?.optJSONArray("og_image")
                    ?.optJSONObject(0)
                    ?.optString("url")
                    .orEmpty()
            }
            if (featuredImg.isBlank()) {
                featuredImg = extractFirstImageUrl(contentHtml)
                    ?: extractFirstImageUrl(excerptHtml).orEmpty()
            }

            val cleanTitle = stripHtml(titleHtml)
            val cleanExcerpt = stripHtml(excerptHtml)
            val cleanContent = stripHtml(contentHtml)
            if (cleanTitle.isNotBlank() && link.isNotBlank()) {
                posts += RawPost(
                    title = cleanTitle,
                    link = link,
                    summary = cleanExcerpt,
                    fullText = cleanContent.ifBlank { cleanExcerpt },
                    imageUrl = featuredImg,
                    categoriesText = ""
                )
            }
        }
        return posts
    }

    private fun parseHtmlFallbackPosts(html: String): List<RawPost> {
        val posts = mutableListOf<RawPost>()
        val articleRegex = Regex("""<article\b[^>]*>(.*?)</article>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
        val headingLinkRegex = Regex("""<h[1-4][^>]*>\s*<a[^>]+href=["']([^"']+)["'][^>]*>(.*?)</a>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
        val paragraphRegex = Regex("""<p[^>]*>(.*?)</p>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))

        val matches = articleRegex.findAll(html).toList()
        for (articleMatch in matches.take(MAX_ITEMS)) {
            val block = articleMatch.groupValues[1]
            val linkMatch = headingLinkRegex.find(block) ?: continue
            val href = resolveAbsoluteUrl(linkMatch.groupValues[1])
            val title = stripHtml(linkMatch.groupValues[2])
            if (title.length < 6 || href.isBlank()) continue

            val paragraphs = paragraphRegex.findAll(block)
                .map { stripHtml(it.groupValues[1]) }
                .filter { it.length >= 16 }
                .toList()
            val summary = paragraphs.firstOrNull().orEmpty()
            val fullText = paragraphs.joinToString("\n\n").ifBlank { summary }
            val img = extractFirstImageUrl(block).orEmpty()

            posts += RawPost(
                title = title,
                link = href,
                summary = summary,
                fullText = fullText,
                imageUrl = img,
                categoriesText = ""
            )
        }
        return posts
    }

    private fun toBrandedHumorousDeal(raw: RawPost, index: Int): DealEntity {
        val cleanTitle = scrubThirdPartyBrand(raw.title)
        val cleanSummary = scrubThirdPartyBrand(raw.summary)
        val cleanBody = scrubThirdPartyBrand(raw.fullText)
        val combinedSignal = "$cleanTitle $cleanSummary $cleanBody ${raw.categoriesText}".lowercase()

        val category = detectCategory(combinedSignal)
        val badge = detectBadge(combinedSignal, index)
        val promoCode = extractPromoCode("$cleanTitle\n$cleanBody")
        val merchantBrand = detectMerchantBrand("$cleanTitle $cleanSummary")
        val brandedName = if (merchantBrand != null) {
            "$merchantBrand • YaHalyava"
        } else {
            "YaHalyava • Шара UA"
        }

        val syncKey = "promoter_${sha256Prefix16(normalizeUrlForKey(raw.link).ifBlank { cleanTitle })}"
        val seedHash = abs(syncKey.hashCode())

        val creativeTitle = buildHumorousUkrainianTitle(
            cleanTitle = cleanTitle,
            category = category,
            seed = seedHash
        )
        val creativeSummary = buildHumorousUkrainianSummary(
            cleanSummary = cleanSummary,
            cleanTitle = cleanTitle,
            category = category,
            seed = seedHash
        )
        val creativeDescription = buildHumorousUkrainianDescription(
            cleanTitle = cleanTitle,
            cleanSummary = cleanSummary,
            cleanBody = cleanBody,
            category = category,
            promoCode = promoCode,
            merchantBrand = merchantBrand,
            seed = seedHash
        )

        val resolvedImage = sanitizeImageUrl(raw.imageUrl) ?: fallbackDrawableFor(category, seedHash)
        val cleanUrl = cleanTargetUrl(raw.link)

        return DealEntity(
            title = creativeTitle,
            summary = creativeSummary,
            description = creativeDescription,
            category = category.name,
            badge = badge.name,
            brandName = brandedName,
            promoCode = promoCode,
            targetUrl = cleanUrl,
            imageUri = resolvedImage,
            expiresAtLabel = humorousExpiryLabel(category, seedHash),
            isFeatured = index == 0,
            isPublished = true,
            viewsCount = 45 + (seedHash % 180),
            syncKey = syncKey,
            previousTargetUrl = "",
            isLinkApproved = false
        )
    }

    private fun scrubThirdPartyBrand(input: String): String {
        return input
            .replace(Regex("""https?://(?:www\.)?promoter\.in\.ua[^\s]*""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""promoter\.in\.ua""", RegexOption.IGNORE_CASE), "YaHalyava")
            .replace(Regex("""\bpromoter\b""", RegexOption.IGNORE_CASE), "YaHalyava")
            .replace(Regex("""халява\s+в\s+інтернеті""", RegexOption.IGNORE_CASE), "YaHalyava — світ халяви")
            .replace(Regex("""халява\s+в\s+интернете""", RegexOption.IGNORE_CASE), "YaHalyava — світ халяви")
            .replace(Regex("""\s{2,}"""), " ")
            .trim()
    }

    private fun detectCategory(signal: String): DealCategory {
        return when {
            listOf("розіграш", "вигра", "приз", "конкурс", "дарує", "giveaway", "gewinn").any { it in signal } ->
                DealCategory.GEWINNSPIELE
            listOf("тест", "тестуван", "на тестування", "огляд", "product test").any { it in signal } ->
                DealCategory.PRODUKTTESTS
            listOf("пробник", "зразк", "безкоштовн", "free", "даром", "0 грн", "набір", "бокс").any { it in signal } ->
                DealCategory.GRATISPROBEN
            else -> DealCategory.GUTSCHEINE
        }
    }

    private fun detectBadge(signal: String, index: Int): DealBadge {
        return when {
            index == 0 || listOf("терміново", "гаряч", "тільки сьогодні", "останн").any { it in signal } ->
                DealBadge.HOT
            listOf("безкоштовн", "даром", "0 грн", "пробник", "подарунок").any { it in signal } ->
                DealBadge.GRATIS
            listOf("топ", "хіт", "найкращ", "мега").any { it in signal } ->
                DealBadge.TOP
            else -> DealBadge.NEU
        }
    }

    private fun extractPromoCode(text: String): String {
        val codeRegex = Regex(
            """(?:промокод|промо-код|код|купон|promo\s*code|code)\s*[:—\-]?\s*[«"'`]?([A-Z0-9][A-Z0-9_-]{3,16})[»"'`]?""",
            RegexOption.IGNORE_CASE
        )
        val match = codeRegex.find(text)?.groupValues?.getOrNull(1)?.uppercase() ?: return ""
        val ignored = setOf("HTTP", "HTTPS", "HTML", "PROMOTER", "FREE", "UKRAINE")
        return if (match in ignored || match.all { it.isLetter() } && match.length < 4) "" else match
    }

    private fun detectMerchantBrand(text: String): String? {
        val brands = listOf(
            "АТБ" to "АТБ",
            "Сільпо" to "Сільпо",
            "Rozetka" to "Rozetka",
            "Фокстрот" to "Фокстрот",
            "Comfy" to "Comfy",
            "McDonald" to "McDonald's",
            "KFC" to "KFC",
            "Eva" to "EVA",
            "Watsons" to "Watsons",
            "Uklon" to "Uklon",
            "Bolt" to "Bolt",
            "Glovo" to "Glovo",
            "Нова пошта" to "Нова пошта",
            "Nova Poshta" to "Нова пошта",
            "Monobank" to "Monobank",
            "Приват" to "ПриватБанк",
            "Pandora" to "Pandora",
            "Steam" to "Steam",
            "Epic Games" to "Epic Games",
            "Spotify" to "Spotify",
            "YouTube" to "YouTube",
            "Samsung" to "Samsung",
            "Xiaomi" to "Xiaomi",
            "Nivea" to "Nivea",
            "L'Oreal" to "L'Oréal",
            "Garnier" to "Garnier",
            "Varus" to "VARUS",
            "Аврора" to "Аврора",
            "Maudau" to "MAUDAU"
        )
        return brands.firstOrNull { (key, _) ->
            text.contains(key, ignoreCase = true)
        }?.second
    }

    private fun buildHumorousUkrainianTitle(
        cleanTitle: String,
        category: DealCategory,
        seed: Int
    ): String {
        val base = cleanTitle.take(86).trimEnd('.', ' ')
        val prefixes = when (category) {
            DealCategory.GEWINNSPIELE -> listOf(
                "🎁 YaHalyava ловить удачу за хвіст:",
                "🏆 Козацький розіграш YaHalyava:",
                "🍀 Шанс на халявний трофей:"
            )
            DealCategory.GRATISPROBEN -> listOf(
                "🆓 Беріть, поки не розібрали сусіди:",
                "🦊 Радар YaHalyava засік 0 грн:",
                "☕ Свіжа безкоштовна знахідка:"
            )
            DealCategory.PRODUKTTESTS -> listOf(
                "🧪 Секретна лаба YaHalyava тестує:",
                "🔍 Спробуй на шару й оціни:",
                "📦 Тест-драйв без болю для гаманця:"
            )
            else -> listOf(
                "🔥 Свіжа шара від YaHalyava:",
                "💸 Гаманець видихає з полегшенням:",
                "🏷️ Смачна знижка дня:"
            )
        }
        val prefix = prefixes[seed % prefixes.size]
        val full = "$prefix $base"
        return if (full.length <= 120) full else full.take(117).trimEnd() + "..."
    }

    private fun buildHumorousUkrainianSummary(
        cleanSummary: String,
        cleanTitle: String,
        category: DealCategory,
        seed: Int
    ): String {
        val quips = when (category) {
            DealCategory.GEWINNSPIELE -> listOf(
                "Фортуна любить швидких — клікай, поки інші допивають ранкову каву! ☕",
                "Шанси вищі, ніж знайти 50 грн у зимовій куртці! 🧥",
                "YaHalyava вже схвалив цей трофей — лишилось забрати своє. 🎁"
            )
            DealCategory.GRATISPROBEN -> listOf(
                "Офіційний рецепт гарного настрою за 0 гривень від YaHalyava! ✨",
                "Коли цінник дорівнює нулю, навіть жаба всередині плескає в долоні! 🐸",
                "Улюблена математика нашої студії: платиш нуль — отримуєш максимум. 🦊"
            )
            DealCategory.PRODUKTTESTS -> listOf(
                "Перевіряємо новинки, як справжні інспектори халяви! 🔍",
                "Тестуй першим і хвалися друзям, що дістав усе без витрат. 😎",
                "Твій шанс стати головним дегустатором шари тижня! 📦"
            )
            else -> listOf(
                "Антикризовий удар по високих цінах з українським гумором! 💪",
                "Твій гаманець офіційно дякує команді YaHalyava! 💛💙",
                "Знижка настільки соковита, що аж калькулятор усміхнувся. 🔥"
            )
        }
        val snippet = cleanSummary
            .ifBlank { cleanTitle }
            .replace("\n", " ")
            .take(115)
            .trim()
        val quip = quips[seed % quips.size]
        return if (snippet.isNotBlank()) "$snippet — $quip" else quip
    }

    private fun buildHumorousUkrainianDescription(
        cleanTitle: String,
        cleanSummary: String,
        cleanBody: String,
        category: DealCategory,
        promoCode: String,
        merchantBrand: String?,
        seed: Int
    ): String {
        val intros = listOf(
            "🦊 Розвідка YaHalyava не спить: поки інші шукають знижки вручну, ми вже принесли свіженьку пропозицію прямо до твого екрана!",
            "🚀 Увага, рівень економії зашкалює! Наш фірмовий радар халяви зловив чудову нагоду, повз яку не можна пройти без усмішки.",
            "🇺🇦 Свіжий підгін із українським настроєм від YaHalyava Studio! Все перевірено, промарковано і готово радувати твій гаманець."
        )
        val tips = when (category) {
            DealCategory.GEWINNSPIELE ->
                "💡 Лайфхак від YaHalyava: бери участь одразу й не забудь розказати другу — разом тягнути вдачу вдвічі веселіше!"
            DealCategory.GRATISPROBEN ->
                "💡 Лайфхак від YaHalyava: халява — як гарячі пиріжки, хто перший натиснув кнопку, того і подарунок!"
            DealCategory.PRODUKTTESTS ->
                "💡 Лайфхак від YaHalyava: заповнюй анкету щиро та з іскрою гумору — організатори обожнюють живих тестувальників!"
            else ->
                "💡 Лайфхак від YaHalyava: перевіряй умови на сторінці акції й лови максимальну вигоду до останньої гривні!"
        }

        val cleanedDetails = cleanBody
            .ifBlank { cleanSummary }
            .ifBlank { cleanTitle }
            .take(900)
            .trim()

        return buildString {
            appendLine(intros[seed % intros.size])
            appendLine()
            appendLine("📌 Суть шари:")
            appendLine(cleanedDetails)
            if (promoCode.isNotBlank()) {
                appendLine()
                appendLine("🔑 Секретний промокод: $promoCode (копіюй одним тапом вище!)")
            }
            if (merchantBrand != null) {
                appendLine()
                appendLine("🏪 Партнер добірки: $merchantBrand")
            }
            appendLine()
            appendLine("🏷️ Офіційне маркування: YaHalyava • made Yarovoy studio 🇺🇦")
            append(tips)
        }.trim()
    }

    private fun humorousExpiryLabel(category: DealCategory, seed: Int): String {
        val labels = when (category) {
            DealCategory.GEWINNSPIELE -> listOf("Поки триває розіграш 🎁", "Лови удачу сьогодні 🍀")
            DealCategory.GRATISPROBEN -> listOf("Поки є в наявності 🦊", "Швидше, поки гаряче 🔥")
            DealCategory.PRODUKTTESTS -> listOf("Набір учасників триває 🧪", "Встигни в команду тесту 📦")
            else -> listOf("Актуально зараз ⚡", "Свіжа добірка YaHalyava 🏷️")
        }
        return labels[seed % labels.size]
    }

    private fun fallbackDrawableFor(category: DealCategory, seed: Int): String {
        return when (category) {
            DealCategory.GEWINNSPIELE -> "drawable:img_deal_prizes"
            DealCategory.GRATISPROBEN, DealCategory.PRODUKTTESTS -> "drawable:img_deal_samples"
            else -> if (seed % 2 == 0) "drawable:img_hero_promo" else "drawable:img_deal_prizes"
        }
    }

    private fun extractFirstImageUrl(html: String): String? {
        if (html.isBlank()) return null
        val imgRegex = Regex(
            """<img[^>]+(?:data-lazy-src|data-src|data-original|src)=["']([^"']+)["']""",
            RegexOption.IGNORE_CASE
        )
        val match = imgRegex.find(html)?.groupValues?.getOrNull(1)
            ?.replace("\\/", "/")
            ?: return null
        return resolveAbsoluteUrl(match)
    }

    private fun sanitizeImageUrl(raw: String): String? {
        val url = resolveAbsoluteUrl(raw)
        if (url.isBlank()) return null
        val lower = url.lowercase()
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) return null
        if (lower.endsWith(".svg") || lower.contains("favicon") || (lower.contains("cropped-") && lower.contains("logo"))) {
            return null
        }
        return url
    }

    private fun resolveAbsoluteUrl(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isBlank() || trimmed.startsWith("data:", ignoreCase = true)) return ""
        val resolved = runCatching {
            URL(URL(BASE_URL), trimmed).toString()
        }.getOrDefault("")
        return if (resolved.startsWith("http://promoter.in.ua", ignoreCase = true) ||
            resolved.startsWith("http://www.promoter.in.ua", ignoreCase = true)
        ) {
            "https://" + resolved.removePrefix("http://")
        } else {
            resolved
        }
    }

    private fun cleanTargetUrl(raw: String): String {
        val absolute = resolveAbsoluteUrl(raw)
        if (absolute.isBlank()) return BASE_URL
        return absolute
            .replace(Regex("""([?&])utm_[^=]+=[^&]*""", RegexOption.IGNORE_CASE), "$1")
            .replace("?&", "?")
            .trimEnd('?', '&')
    }

    private fun normalizeUrlForKey(raw: String): String {
        return raw.trim()
            .substringBefore("?")
            .substringBefore("#")
            .trimEnd('/')
            .lowercase()
    }

    private fun stripHtml(html: String): String {
        if (html.isBlank()) return ""
        val decoded = HtmlCompat.fromHtml(html, HtmlCompat.FROM_HTML_MODE_COMPACT).toString()
        return decoded
            .replace('\u00A0', ' ')
            .replace(Regex("""[ \t]+"""), " ")
            .replace(Regex("""\n{3,}"""), "\n\n")
            .trim()
    }

    private fun sha256Prefix16(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return bytes.take(8).joinToString("") { "%02x".format(it) }
    }
}
