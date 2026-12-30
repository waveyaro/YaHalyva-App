package com.example.data.model

import android.net.Uri

enum class FacebookPostSection {
    DEALS,
    HUMANITARIAN_AID,
    YATECH,
    YAGAME
}

data class FacebookPostDraft(
    val section: FacebookPostSection = FacebookPostSection.DEALS,
    val title: String,
    val summary: String = "",
    val brandName: String = "",
    val priceLabel: String = "",
    val promoCode: String = "",
    val expiresAtLabel: String = "",
    val isLinkApproved: Boolean = false,
    val approvedUrl: String = "",
    val link: String = FACEBOOK_SITE_URL
)

data class FacebookAutopostConfig(
    val enabled: Boolean = false,
    val pageUrl: String = "",
    val groupUrl: String = "",
    val defaultHashtags: String = DEFAULT_FACEBOOK_HASHTAGS,
    val includeDeals: Boolean = true,
    val includeAid: Boolean = true,
    val includeYaTech: Boolean = true,
    val includeYaGame: Boolean = true
) {
    fun normalized(): FacebookAutopostConfig = copy(
        pageUrl = cleanFacebookUrl(pageUrl),
        groupUrl = cleanFacebookUrl(groupUrl),
        defaultHashtags = defaultHashtags.replace(Regex("[\\r\\n]+"), " ").trim().take(180)
    )

    companion object {
        const val RSS_FEED_URL = "https://yahalyva.pp.ua/rss-facebook.xml"
        const val MAKE_URL = "https://www.make.com/en"
        const val ZAPIER_URL = "https://zapier.com/apps/rss/integrations/facebook-pages"
        const val DEFAULT_FACEBOOK_HASHTAGS = "#YaHalyava #ХаляваUA #Промокоди"

        private val ALLOWED_HOSTS = setOf(
            "facebook.com",
            "www.facebook.com",
            "m.facebook.com",
            "web.facebook.com",
            "fb.com",
            "www.fb.com"
        )

        fun isValidFacebookUrl(raw: String): Boolean {
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) return true
            return runCatching {
                val uri = Uri.parse(trimmed)
                val scheme = uri.scheme?.lowercase().orEmpty()
                val host = uri.host?.lowercase().orEmpty()
                scheme == "https" && host in ALLOWED_HOSTS
            }.getOrDefault(false)
        }

        fun cleanFacebookUrl(raw: String): String {
            val trimmed = raw.trim().take(300)
            return if (trimmed.isNotEmpty() && isValidFacebookUrl(trimmed)) trimmed else ""
        }
    }
}

const val FACEBOOK_SITE_URL = "https://yahalyva.pp.ua"
