package com.example.data.local

import androidx.core.text.HtmlCompat
import com.example.data.model.AdPlacementEntity
import com.example.data.model.AdPlacementSlot
import com.example.data.model.AdType
import com.example.data.model.DealBadge
import com.example.data.model.DealCategory
import com.example.data.model.DealEntity
import com.example.data.model.PortalLanguage
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object YarPrintSiteSync {
    const val BASE_URL = "https://yarprint.pp.ua"

    fun localizedSiteUrl(language: PortalLanguage): String =
        "$BASE_URL/?lang=${language.code}"

    suspend fun fetchSiteHighlights(language: PortalLanguage): Pair<DealEntity, AdPlacementEntity> =
        withContext(Dispatchers.IO) {
            val fetchedSummary = runCatching {
                val conn = (URL(localizedSiteUrl(language)).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 4000
                    readTimeout = 4000
                    requestMethod = "GET"
                    setRequestProperty("User-Agent", "YaHalyava-Android/1.0")
                }
                conn.useAndReadMeta()
            }.getOrNull()

            val cleanDescription = fetchedSummary
                ?.replace(Regex("yarprint", RegexOption.IGNORE_CASE), "YaHalyava Print")
                ?.takeIf { it.length >= 24 }
                ?: "Футболки, худі, світшоти, чашки, кепки та еко-шопери з унікальними принтами. Власний дизайн або патріотичні колекції на будь-який смак."

            val deal = DealEntity(
                title = "YarPrint Style: Кастомні худі, футболки та чашки зі знижкою",
                summary = "Ваш стиль тут: ексклюзивні принти, патріотичні мотиви та індивідуальний друк без зайвих логотипів.",
                description = "$cleanDescription\n\nЩо доступно:\n• Футболки, худі, світшоти, лонгсліви та поло\n• Чашки, кепки, шопери та фартухи\n• Індивідуальні принти на замовлення\n• Перехід на сайт одразу з поточною мовою додатку.",
                category = DealCategory.GUTSCHEINE.name,
                badge = DealBadge.TOP.name,
                brandName = "YaHalyava Partner",
                promoCode = "YARSTYLE",
                targetUrl = localizedSiteUrl(language),
                imageUri = "drawable:img_hero_promo",
                expiresAtLabel = "Постійна пропозиція",
                isFeatured = true,
                isPublished = true,
                viewsCount = 340
            )

            val textAd = AdPlacementEntity(
                title = "Стильний друк на одязі (синхр. з сайту)",
                adType = AdType.TEXT_AD.name,
                slot = AdPlacementSlot.FEED_INLINE.name,
                targetUrl = localizedSiteUrl(language),
                textHeadline = "Створи свій унікальний принт — худі, футболки, чашки!",
                textBody = "Колекції без сторонніх логотипів — обирай стиль і переходь обраною мовою.",
                textCtaLabel = "Обрати стиль →",
                textAccentColor = "UKRAINE",
                heightDp = 120,
                isActive = true,
                clicksCount = 18
            )

            deal to textAd
        }

    private fun HttpURLConnection.useAndReadMeta(): String? {
        return try {
            if (responseCode !in 200..299) return null
            val html = inputStream.bufferedReader().use { it.readText() }.take(32_000)
            val metaRegex = Regex(
                """<meta[^>]*name=["']description["'][^>]*content=["']([^"']+)["']""",
                RegexOption.IGNORE_CASE
            )
            val rawDesc = metaRegex.find(html)?.groupValues?.getOrNull(1)
            rawDesc?.let {
                HtmlCompat.fromHtml(it, HtmlCompat.FROM_HTML_MODE_COMPACT).toString().trim()
            }
        } finally {
            disconnect()
        }
    }
}
