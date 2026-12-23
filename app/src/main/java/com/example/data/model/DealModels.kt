package com.example.data.model

enum class ThemeMode(val code: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromCode(code: String): ThemeMode =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: SYSTEM
    }
}

enum class PortalLanguage(
    val code: String,
    val shortLabel: String,
    val nativeName: String,
    val flag: String,
    val isRtl: Boolean = false
) {
    UK("uk", "UA", "Українська", "🇺🇦"),
    DE("de", "DE", "Deutsch", "🇩🇪"),
    EN("en", "EN", "English", "🇬🇧"),
    HE("he", "HE", "עברית", "🇮🇱", isRtl = true),
    FR("fr", "FR", "Français", "🇫🇷"),
    RU("ru", "RU", "Русский", "🌐");

    companion object {
        fun fromCode(code: String): PortalLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: UK
    }
}

enum class DealCategory(
    val labelDe: String,
    val labelUk: String,
    val labelEn: String,
    val labelHe: String,
    val labelFr: String,
    val labelRu: String
) {
    ALL("Alle", "Усе на шару", "All Deals", "הכל", "Tout", "Все"),
    GRATISPROBEN("Gratisproben", "Пробники за так", "Free Samples", "דוגמיות חינם", "Échantillons", "Пробники"),
    GEWINNSPIELE("Gewinnspiele", "Розіграші призів", "Giveaways", "הגרלות ופרסים", "Concours", "Розыгрыши"),
    PRODUKTTESTS("Produkttests", "Тест-драйв", "Product Tests", "בדיקות מוצר", "Tests produits", "Тесты"),
    GUTSCHEINE("Gutscheine", "Промокоди", "Coupons", "קופונים", "Codes promo", "Промокоды"),
    HUMANITARIAN("Humanitäre Hilfe", "Гуманітарна допомога", "Humanitarian Aid", "סיוע הומניטרי", "Aide humanitaire", "Гуманитарная помощь");

    fun label(lang: PortalLanguage): String = when (lang) {
        PortalLanguage.DE -> labelDe
        PortalLanguage.UK -> labelUk
        PortalLanguage.EN -> labelEn
        PortalLanguage.HE -> labelHe
        PortalLanguage.FR -> labelFr
        PortalLanguage.RU -> labelRu
    }

    companion object {
        fun fromName(name: String): DealCategory =
            entries.firstOrNull { it.name == name } ?: GRATISPROBEN

        val editableCategories: List<DealCategory> =
            listOf(GRATISPROBEN, GEWINNSPIELE, PRODUKTTESTS, GUTSCHEINE, HUMANITARIAN)
    }
}

enum class DealBadge(
    val labelDe: String,
    val labelUk: String,
    val labelEn: String,
    val labelHe: String,
    val labelFr: String,
    val labelRu: String
) {
    HOT("HOT", "ВОГОНЬ", "HOT", "לוהט", "CHAUD", "ХИТ"),
    GRATIS("GRATIS", "НА ШАРУ", "FREE", "חינם", "GRATUIT", "БЕСПЛАТНО"),
    NEU("NEU", "СВІЖАК", "NEW", "חדש", "NOUVEAU", "НОВОЕ"),
    TOP("TOP", "ТОПЧИК", "TOP", "מוביל", "TOP", "ТОП"),
    NONE("", "", "", "", "", "");

    fun label(lang: PortalLanguage): String = when (lang) {
        PortalLanguage.DE -> labelDe
        PortalLanguage.UK -> labelUk
        PortalLanguage.EN -> labelEn
        PortalLanguage.HE -> labelHe
        PortalLanguage.FR -> labelFr
        PortalLanguage.RU -> labelRu
    }

    companion object {
        fun fromName(name: String): DealBadge =
            entries.firstOrNull { it.name == name } ?: NONE
    }
}

enum class AdType(
    val labelDe: String,
    val labelUk: String,
    val labelEn: String,
    val labelHe: String,
    val labelFr: String,
    val labelRu: String
) {
    IMAGE_BANNER(
        "Bild-Banner",
        "Картинка-банер",
        "Image Banner",
        "באנר תמונה",
        "Bannière image",
        "Картинка-баннер"
    ),
    TEXT_AD(
        "Text-Anzeige",
        "Текстова реклама",
        "Text Ad",
        "מודעת טקסט",
        "Annonce texte",
        "Текстовая реклама"
    ),
    HTML_CODE(
        "HTML-Code (DE/Web)",
        "HTML-код (DE/Web)",
        "HTML Code",
        "קוד HTML",
        "Code HTML",
        "HTML-код рекламы"
    );

    fun label(lang: PortalLanguage): String = when (lang) {
        PortalLanguage.DE -> labelDe
        PortalLanguage.UK -> labelUk
        PortalLanguage.EN -> labelEn
        PortalLanguage.HE -> labelHe
        PortalLanguage.FR -> labelFr
        PortalLanguage.RU -> labelRu
    }

    companion object {
        fun fromName(name: String): AdType =
            entries.firstOrNull { it.name == name } ?: IMAGE_BANNER
    }
}

enum class AdPlacementSlot(
    val labelDe: String,
    val labelUk: String,
    val labelEn: String,
    val labelHe: String,
    val labelFr: String,
    val labelRu: String
) {
    HEADER_BANNER(
        "Top-Banner (Startseite)",
        "Верхній банер (Головна)",
        "Top Banner (Home)",
        "באנר עליון",
        "Bannière haut",
        "Верхний баннер"
    ),
    FEED_INLINE(
        "Im Feed (Zwischen Deals)",
        "У стрічці (Між акціями)",
        "In Feed (Between Deals)",
        "בפיד (בין מבצעים)",
        "Dans le fil",
        "В ленте (Между акциями)"
    ),
    DETAIL_BOTTOM(
        "Detailseite Unten",
        "Внизу сторінки акції",
        "Deal Detail Bottom",
        "תחתית דף מבצע",
        "Bas de page offre",
        "Внизу страницы акции"
    );

    fun label(lang: PortalLanguage): String = when (lang) {
        PortalLanguage.DE -> labelDe
        PortalLanguage.UK -> labelUk
        PortalLanguage.EN -> labelEn
        PortalLanguage.HE -> labelHe
        PortalLanguage.FR -> labelFr
        PortalLanguage.RU -> labelRu
    }

    companion object {
        fun fromName(name: String): AdPlacementSlot =
            entries.firstOrNull { it.name == name } ?: FEED_INLINE
    }
}

enum class SponsoredPartnerRegion(
    val syncPrefix: String,
    val labelUk: String,
    val labelDe: String,
    val labelEn: String,
    val labelHe: String,
    val labelFr: String,
    val labelRu: String,
    val disclosureUk: String,
    val disclosureDe: String,
    val disclosureEn: String,
    val disclosureHe: String,
    val disclosureFr: String,
    val disclosureRu: String
) {
    NONE(
        syncPrefix = "",
        labelUk = "Звичайна акція",
        labelDe = "Standard-Deal",
        labelEn = "Standard Deal",
        labelHe = "מבצע רגיל",
        labelFr = "Offre standard",
        labelRu = "Обычная акция",
        disclosureUk = "",
        disclosureDe = "",
        disclosureEn = "",
        disclosureHe = "",
        disclosureFr = "",
        disclosureRu = ""
    ),
    UKRAINE(
        syncPrefix = "sponsored_ua_",
        labelUk = "🇺🇦 UA Партнер",
        labelDe = "🇺🇦 UA Partner",
        labelEn = "🇺🇦 UA Partner",
        labelHe = "🇺🇦 שותף UA",
        labelFr = "🇺🇦 Partenaire UA",
        labelRu = "🇺🇦 UA Партнёр",
        disclosureUk = "🇺🇦 ПАРТНЕР UA • РЕКЛАМА",
        disclosureDe = "🇺🇦 UA PARTNER • ANZEIGE",
        disclosureEn = "🇺🇦 UA PARTNER • SPONSORED",
        disclosureHe = "🇺🇦 שותף UA • ממומן",
        disclosureFr = "🇺🇦 PARTENAIRE UA • SPONSOR",
        disclosureRu = "🇺🇦 ПАРТНЁР UA • РЕКЛАМА"
    ),
    GERMANY(
        syncPrefix = "sponsored_de_",
        labelUk = "🇩🇪 DE Партнер",
        labelDe = "🇩🇪 DE Partner",
        labelEn = "🇩🇪 DE Partner",
        labelHe = "🇩🇪 שותף DE",
        labelFr = "🇩🇪 Partenaire DE",
        labelRu = "🇩🇪 DE Партнёр",
        disclosureUk = "🇩🇪 ПАРТНЕР DE • РЕКЛАМА",
        disclosureDe = "🇩🇪 DE PARTNER • ANZEIGE",
        disclosureEn = "🇩🇪 DE PARTNER • SPONSORED",
        disclosureHe = "🇩🇪 שותף DE • ממומן",
        disclosureFr = "🇩🇪 PARTENAIRE DE • SPONSOR",
        disclosureRu = "🇩🇪 ПАРТНЁР DE • РЕКЛАМА"
    );

    fun label(lang: PortalLanguage): String = when (lang) {
        PortalLanguage.DE -> labelDe
        PortalLanguage.UK -> labelUk
        PortalLanguage.EN -> labelEn
        PortalLanguage.HE -> labelHe
        PortalLanguage.FR -> labelFr
        PortalLanguage.RU -> labelRu
    }

    fun disclosureLabel(lang: PortalLanguage): String = when (lang) {
        PortalLanguage.DE -> disclosureDe
        PortalLanguage.UK -> disclosureUk
        PortalLanguage.EN -> disclosureEn
        PortalLanguage.HE -> disclosureHe
        PortalLanguage.FR -> disclosureFr
        PortalLanguage.RU -> disclosureRu
    }

    companion object {
        fun fromSyncKey(syncKey: String): SponsoredPartnerRegion {
            val trimmed = syncKey.trim()
            return when {
                trimmed.startsWith(UKRAINE.syncPrefix, ignoreCase = true) -> UKRAINE
                trimmed.startsWith(GERMANY.syncPrefix, ignoreCase = true) -> GERMANY
                else -> NONE
            }
        }

        fun fromDeal(deal: DealEntity?): SponsoredPartnerRegion =
            if (deal == null) NONE else fromSyncKey(deal.syncKey)

        fun applyToSyncKey(
            existingSyncKey: String,
            region: SponsoredPartnerRegion,
            fallbackId: Long = 0L,
            now: Long = System.currentTimeMillis()
        ): String {
            val cleanBase = existingSyncKey.trim()
                .removePrefix(UKRAINE.syncPrefix)
                .removePrefix(GERMANY.syncPrefix)
                .ifBlank {
                    if (fallbackId > 0L) "deal_$fallbackId" else "deal_$now"
                }
            return when (region) {
                NONE -> if (existingSyncKey.startsWith(UKRAINE.syncPrefix) ||
                    existingSyncKey.startsWith(GERMANY.syncPrefix)
                ) {
                    cleanBase
                } else {
                    existingSyncKey.trim()
                }
                UKRAINE, GERMANY -> "${region.syncPrefix}$cleanBase"
            }
        }
    }
}

