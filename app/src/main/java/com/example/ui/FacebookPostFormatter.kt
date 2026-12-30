package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import com.example.data.model.DealCategory
import com.example.data.model.DealEntity
import com.example.data.model.FACEBOOK_SITE_URL
import com.example.data.model.FacebookAutopostConfig
import com.example.data.model.FacebookPostDraft
import com.example.data.model.FacebookPostSection

object FacebookPostFormatter {
    private val HTML_TAG_REGEX = Regex("<[^>]*>")
    private val MULTI_WS_REGEX = Regex("\\s+")

    fun stripHtml(raw: String): String = raw
        .replace(HTML_TAG_REGEX, " ")
        .replace("&nbsp;", " ", ignoreCase = true)
        .replace("&amp;", "&", ignoreCase = true)
        .replace("&quot;", "\"", ignoreCase = true)
        .replace("&#39;", "'", ignoreCase = true)
        .replace("&apos;", "'", ignoreCase = true)
        .replace(MULTI_WS_REGEX, " ")
        .trim()

    fun detectSection(deal: DealEntity): FacebookPostSection {
        val cat = deal.category.uppercase()
        val sk = deal.syncKey
        return if (
            cat == "HUMANITARIAN" ||
            cat == DealCategory.GRATISPROBEN.name && sk.startsWith("aid_news_", ignoreCase = true) ||
            sk.startsWith("aid_news_", ignoreCase = true) ||
            sk.startsWith("to4ka_aid_", ignoreCase = true)
        ) {
            FacebookPostSection.HUMANITARIAN_AID
        } else {
            FacebookPostSection.DEALS
        }
    }

    private fun safeHttpUrl(raw: String): String {
        val trimmed = raw.trim()
        if (!trimmed.startsWith("https://", ignoreCase = true) && !trimmed.startsWith("http://", ignoreCase = true)) {
            return ""
        }
        return runCatching {
            val uri = Uri.parse(trimmed)
            if (uri.scheme.equals("https", true) || uri.scheme.equals("http", true)) trimmed else ""
        }.getOrDefault("")
    }

    fun fromDeal(deal: DealEntity): FacebookPostDraft {
        val section = detectSection(deal)
        val approved = if (deal.isLinkApproved) safeHttpUrl(deal.targetUrl) else ""
        return FacebookPostDraft(
            section = section,
            title = deal.title.trim().ifBlank { "Акція YaHalyava" },
            summary = deal.summary.trim(),
            brandName = deal.brandName.trim(),
            promoCode = deal.promoCode.trim(),
            expiresAtLabel = deal.expiresAtLabel.trim(),
            isLinkApproved = approved.isNotEmpty(),
            approvedUrl = approved,
            link = approved.ifEmpty { "$FACEBOOK_SITE_URL/" }
        )
    }

    fun sampleYaGameDraft(): FacebookPostDraft = FacebookPostDraft(
        section = FacebookPostSection.YAGAME,
        title = "Пригоди на дорогах Києва — YaGame • Передохни!",
        summary = "Власна гра • Pixar Adventure від Yarovoy Game Studio! Грайте безкоштовно прямо на сайті або офлайн у додатку YaHalyava.",
        brandName = "Yarovoy Game Studio",
        expiresAtLabel = "Безкоштовно • 24/7",
        isLinkApproved = true,
        approvedUrl = "$FACEBOOK_SITE_URL/games/kyiv-adventure.html",
        link = "$FACEBOOK_SITE_URL/games/kyiv-adventure.html"
    )

    private fun sectionBadge(section: FacebookPostSection): String = when (section) {
        FacebookPostSection.HUMANITARIAN_AID -> "🤝 ГУМАНІТАРНА ДОПОМОГА"
        FacebookPostSection.YATECH -> "⚡ YaTech"
        FacebookPostSection.YAGAME -> "🎮 YaGame"
        FacebookPostSection.DEALS -> "🔥 АКЦІЯ"
    }

    private fun sectionTags(section: FacebookPostSection): List<String> = when (section) {
        FacebookPostSection.HUMANITARIAN_AID -> listOf("#YaHalyava", "#ДопомогаUA", "#ГуманітарнаДопомога", "#YaDopoboga")
        FacebookPostSection.YATECH -> listOf("#YaHalyava", "#YaTech", "#ТехнікаUA", "#Безпека")
        FacebookPostSection.YAGAME -> listOf("#YaHalyava", "#YaGame", "#YarovoyGameStudio", "#ІгриUA")
        FacebookPostSection.DEALS -> listOf("#YaHalyava", "#ХаляваUA", "#Промокоди", "#Знижки")
    }

    private fun mergeHashtags(baseTags: List<String>, extraRaw: String): String {
        val seen = LinkedHashSet<String>()
        val ordered = mutableListOf<String>()
        fun pushTag(raw: String) {
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) return
            val normalized = if (trimmed.startsWith("#")) trimmed else "#$trimmed"
            val key = normalized.lowercase()
            if (seen.add(key)) ordered.add(normalized)
        }
        baseTags.forEach(::pushTag)
        extraRaw.split(MULTI_WS_REGEX).forEach(::pushTag)
        return ordered.joinToString(" ")
    }

    fun format(draft: FacebookPostDraft, config: FacebookAutopostConfig): String {
        val lines = mutableListOf(sectionBadge(draft.section), draft.title.trim())
        val summary = stripHtml(draft.summary).take(240)
        if (summary.isNotEmpty() && !summary.equals(draft.title.trim(), ignoreCase = true)) {
            lines.add("")
            lines.add(summary)
        }

        val meta = mutableListOf<String>()
        if (draft.brandName.isNotBlank()) meta.add("🏪 Партнер: ${draft.brandName.trim()}")
        if (draft.priceLabel.isNotBlank()) meta.add("💰 Ціна: ${draft.priceLabel.trim()}")
        if (draft.promoCode.isNotBlank()) meta.add("🎟 Промокод: ${draft.promoCode.trim()}")
        if (draft.expiresAtLabel.isNotBlank()) meta.add("⏳ Термін: ${draft.expiresAtLabel.trim()}")
        if (meta.isNotEmpty()) {
            lines.add("")
            lines.add(meta.joinToString("\n"))
        }

        lines.add("")
        when {
            draft.isLinkApproved && draft.approvedUrl.isNotBlank() ->
                lines.add("👉 Перехід: ${draft.approvedUrl}")
            draft.section == FacebookPostSection.YAGAME ->
                lines.add("👉 Грати безкоштовно: ${draft.link.ifBlank { "$FACEBOOK_SITE_URL/games/kyiv-adventure.html" }}")
            else ->
                lines.add("👉 Деталі на YaHalyava: $FACEBOOK_SITE_URL/")
        }

        lines.add("")
        lines.add(mergeHashtags(sectionTags(draft.section), config.defaultHashtags))
        return lines.joinToString("\n")
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        runCatching {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
        }
    }

    fun buildSharerUrl(draft: FacebookPostDraft): String {
        val target = if (draft.isLinkApproved && draft.approvedUrl.isNotBlank()) {
            draft.approvedUrl
        } else {
            "$FACEBOOK_SITE_URL/"
        }
        return "https://www.facebook.com/sharer/sharer.php?u=${Uri.encode(target)}"
    }
}
