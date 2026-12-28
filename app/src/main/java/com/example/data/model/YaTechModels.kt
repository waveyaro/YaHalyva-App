package com.example.data.model

import kotlin.math.max
import kotlin.math.roundToInt

enum class YaTechAvailability(
    val code: String,
    val labelUk: String,
    val labelRu: String,
    val labelEn: String,
    val funUk: String
) {
    IN_STOCK(
        code = "IN_STOCK",
        labelUk = "В наявності",
        labelRu = "В наличии",
        labelEn = "In stock",
        funUk = "Є на складі — хоч зараз у коробку"
    ),
    ON_ORDER(
        code = "ON_ORDER",
        labelUk = "Під замовлення",
        labelRu = "Под заказ",
        labelEn = "On order",
        funUk = "Привеземо швидше, ніж кава охолоне"
    ),
    ASK(
        code = "ASK",
        labelUk = "Уточнюйте",
        labelRu = "Уточняйте",
        labelEn = "Ask availability",
        funUk = "Наявність і ціна — у чаті за хвилину"
    ),
    OUT_OF_STOCK(
        code = "OUT_OF_STOCK",
        labelUk = "Немає в наявності",
        labelRu = "Нет в наличии",
        labelEn = "Out of stock",
        funUk = "Розібрали, як павербанки взимку"
    );

    fun label(lang: PortalLanguage): String = when (lang) {
        PortalLanguage.RU -> labelRu
        PortalLanguage.EN -> labelEn
        PortalLanguage.DE -> when (this) {
            IN_STOCK -> "Auf Lager"
            ON_ORDER -> "Auf Bestellung"
            ASK -> "Auf Anfrage"
            OUT_OF_STOCK -> "Nicht vorrätig"
        }
        PortalLanguage.HE -> when (this) {
            IN_STOCK -> "במלאי"
            ON_ORDER -> "בהזמנה"
            ASK -> "לבירור"
            OUT_OF_STOCK -> "אזל מהמלאי"
        }
        PortalLanguage.FR -> when (this) {
            IN_STOCK -> "En stock"
            ON_ORDER -> "Sur commande"
            ASK -> "Sur demande"
            OUT_OF_STOCK -> "Rupture de stock"
        }
        PortalLanguage.UK -> labelUk
    }

    fun funText(lang: PortalLanguage): String = when (this) {
        IN_STOCK -> when (lang) {
            PortalLanguage.RU -> "Есть на складе — хоть сейчас в коробку"
            PortalLanguage.EN -> "In warehouse — ready to ship"
            PortalLanguage.DE -> "Auf Lager — sofort versandbereit"
            PortalLanguage.HE -> "זמין במחסן — מוכן למשלוח"
            PortalLanguage.FR -> "En stock — prêt à expédier"
            PortalLanguage.UK -> funUk
        }
        ON_ORDER -> when (lang) {
            PortalLanguage.RU -> "Привезём быстрее, чем остынет кофе"
            PortalLanguage.EN -> "We will bring it before your coffee cools"
            PortalLanguage.DE -> "Lieferung schneller als der Kaffee abkühlt"
            PortalLanguage.HE -> "נביא מהר לפני שהקפה מתקרר"
            PortalLanguage.FR -> "Livré avant que le café ne refroidisse"
            PortalLanguage.UK -> funUk
        }
        ASK -> when (lang) {
            PortalLanguage.RU -> "Наличие и цена — в чате за минуту"
            PortalLanguage.EN -> "Availability and price in chat within a minute"
            PortalLanguage.DE -> "Verfügbarkeit und Preis in einer Minute im Chat"
            PortalLanguage.HE -> "זמינות ומחיר בצ'אט תוך דקה"
            PortalLanguage.FR -> "Stock et prix en chat en une minute"
            PortalLanguage.UK -> funUk
        }
        OUT_OF_STOCK -> when (lang) {
            PortalLanguage.RU -> "Разобрали, как повербанки зимой"
            PortalLanguage.EN -> "Sold out like power banks in winter"
            PortalLanguage.DE -> "Ausverkauft wie Powerbanks im Winter"
            PortalLanguage.HE -> "אזל מהר כמו סוללות גיבוי בחורף"
            PortalLanguage.FR -> "Épuisé comme les batteries externes en hiver"
            PortalLanguage.UK -> funUk
        }
    }

    companion object {
        fun fromCode(raw: String): YaTechAvailability =
            entries.firstOrNull { it.code.equals(raw.trim(), ignoreCase = true) } ?: ASK
    }
}

enum class YaTechCondition(
    val code: String,
    val labelUk: String,
    val labelRu: String,
    val labelEn: String
) {
    NEW(code = "NEW", labelUk = "Новий", labelRu = "Новый", labelEn = "New"),
    USED(code = "USED", labelUk = "Б/У", labelRu = "Б/У", labelEn = "Used"),
    DISCOUNTED(code = "DISCOUNTED", labelUk = "Уцінка", labelRu = "Уценка", labelEn = "Discounted");

    fun label(lang: PortalLanguage): String = when (lang) {
        PortalLanguage.RU -> labelRu
        PortalLanguage.EN -> labelEn
        PortalLanguage.DE -> when (this) {
            NEW -> "Neu"
            USED -> "Gebraucht"
            DISCOUNTED -> "Reduziert"
        }
        PortalLanguage.HE -> when (this) {
            NEW -> "חדש"
            USED -> "יד שנייה"
            DISCOUNTED -> "מוזל"
        }
        PortalLanguage.FR -> when (this) {
            NEW -> "Neuf"
            USED -> "Occasion"
            DISCOUNTED -> "Déstockage"
        }
        PortalLanguage.UK -> labelUk
    }

    companion object {
        fun fromCode(raw: String): YaTechCondition =
            entries.firstOrNull { it.code.equals(raw.trim(), ignoreCase = true) } ?: NEW
    }
}

fun YaTechProduct.matchesCategory(catId: String?): Boolean {
    if (catId.isNullOrBlank()) return true
    if (catId == "special") return condition == YaTechCondition.DISCOUNTED || categoryId == "special" || isSpecial
    return categoryId == catId
}

data class YaTechCategory(
    val id: String,
    val nameUk: String,
    val nameRu: String = "",
    val nameEn: String = "",
    val emoji: String = "⚡",
    val taglineUk: String = "",
    val sortOrder: Int = 99,
    val visible: Boolean = true
) {
    fun displayName(lang: PortalLanguage): String = when (lang) {
        PortalLanguage.RU -> nameRu.ifBlank { nameUk }
        PortalLanguage.EN,
        PortalLanguage.DE,
        PortalLanguage.HE,
        PortalLanguage.FR -> nameEn.ifBlank { nameUk }
        PortalLanguage.UK -> nameUk
    }
}

data class YaTechBrand(
    val id: String,
    val name: String,
    val categories: List<String> = emptyList(),
    val noteUk: String = "",
    val visible: Boolean = true
)

data class YaTechSpec(
    val label: String,
    val value: String
)

data class YaTechProduct(
    val id: String,
    val sku: String = "",
    val title: String,
    val categoryId: String,
    val subCategory: String = "",
    val brandId: String,
    val brandName: String,
    val priceUah: Int? = null,
    val currency: String = "UAH",
    val availability: YaTechAvailability = YaTechAvailability.ASK,
    val condition: YaTechCondition = YaTechCondition.NEW,
    val summary: String = "",
    val description: String = "",
    val specs: List<YaTechSpec> = emptyList(),
    val imageUrl: String = "",
    val videoUrl: String = "",
    val origin: String = "CURATED", // AUTO | MANUAL | CURATED
    val isEditedByAdmin: Boolean = false,
    val isPublished: Boolean = true,
    val isLinkApproved: Boolean = false,
    val isFeatured: Boolean = false,
    val isSpecial: Boolean = false
)

data class YaTechSettings(
    val isEnabled: Boolean = true,
    val showPrices: Boolean = true,
    val markupPercent: Int = 0,
    val orderTelegram: String = "yahalyavaua",
    val orderPhone: String = "",
    val orderNote: String = "Офіційний партнерський підбір YaTech • гарантія та консультація",
    val draftUntilApproved: Boolean = false
) {
    fun computeFinalPrice(basePriceUah: Int?): Int? {
        val base = basePriceUah ?: return null
        if (base <= 0) return null
        val mult = 1.0 + (markupPercent.coerceIn(-50, 300) / 100.0)
        return max(1, (base * mult).roundToInt())
    }

    fun formatPrice(basePriceUah: Int?, lang: PortalLanguage = PortalLanguage.UK): String {
        val askLabel = when (lang) {
            PortalLanguage.RU -> "Цена по запросу"
            PortalLanguage.EN -> "Price on request"
            PortalLanguage.DE -> "Preis auf Anfrage"
            PortalLanguage.HE -> "מחיר לפי בקשה"
            PortalLanguage.FR -> "Prix sur demande"
            PortalLanguage.UK -> "Ціна за запитом"
        }
        if (!showPrices) return askLabel
        val finalPrice = computeFinalPrice(basePriceUah) ?: return askLabel
        val formatted = finalPrice.toString()
            .reversed()
            .chunked(3)
            .joinToString(" ")
            .reversed()
        val unit = if (lang == PortalLanguage.UK || lang == PortalLanguage.RU) "грн" else "UAH"
        return "$formatted $unit"
    }
}

data class YaTechCatalogSnapshot(
    val storeName: String = "YaTech",
    val sellerLabel: String = "YaTech • Партнер YaHalyava",
    val updatedAt: String = "",
    val syncMode: String = "LOCAL",
    val autoCollectedCount: Int = 0,
    val categories: List<YaTechCategory> = emptyList(),
    val brands: List<YaTechBrand> = emptyList(),
    val products: List<YaTechProduct> = emptyList()
)

object YaTechBrandGuard {
    private val supplierRegex = Regex(
        pattern = """https?://(?:www\.)?viatec\.ua[^\s"'<>)]*|\bviatec\.ua\b|\bviatec\b|віатек|виатек""",
        options = setOf(RegexOption.IGNORE_CASE)
    )

    fun scrub(raw: String): String = raw
        .replace(supplierRegex, "YaTech")
        .replace(Regex("""\s{2,}"""), " ")
        .trim()

    fun safeImageUrl(raw: String): String {
        val clean = raw.trim()
        if (clean.isEmpty() || clean.contains("viatec", ignoreCase = true)) return ""
        return when {
            clean.startsWith("http://", ignoreCase = true) ||
                clean.startsWith("https://", ignoreCase = true) ||
                clean.startsWith("file://", ignoreCase = true) ||
                clean.startsWith("assets/", ignoreCase = true) -> clean
            else -> ""
        }
    }

    fun safeVideoUrl(raw: String): String = safeImageUrl(raw)

    fun slugifyBrandId(name: String): String {
        val clean = name.lowercase()
            .replace(Regex("""[^a-z0-9а-яіїєґ]+"""), "-")
            .trim('-')
            .take(28)
        return clean.ifBlank { "br-${System.currentTimeMillis()}" }
    }

    val techJokesUk: List<String> = listOf(
        "Камера все бачить, інвертор не спить, а єнот шукає найкращу ціну!",
        "Коли у сусідів темрява — у власника EcoFlow чайник, світло і мемчики.",
        "Хороший Wi-Fi пробиває три бетонні стіни. Поганий — здається перед фікусом.",
        "Датчик руху чесно скаже: це злодій чи кіт знову перевіряє холодильник.",
        "Резервне живлення — це коли ти спокійніший за графік відключень.",
        "Найкращий пароль від роутера — не «12345678», а той, що знає лише єнот."
    )

    fun techJokes(lang: PortalLanguage): List<String> = when (lang) {
        PortalLanguage.DE -> listOf(
            "Die Kamera sieht alles, der Wechselrichter schläft nie, und der Waschbär jagt den besten Preis!",
            "Wenn bei den Nachbarn das Licht ausgeht, kocht beim EcoFlow-Besitzer der Tee.",
            "Gutes WLAN durchdringt drei Betonwände. Schlechtes gibt schon vor dem Ficus auf.",
            "Der Bewegungsmelder weiß genau: Einbrecher oder wieder nur die Katze am Kühlschrank."
        )
        PortalLanguage.EN -> listOf(
            "The camera sees all, the inverter never sleeps, and our raccoon hunts the best price!",
            "When neighbors lose power, EcoFlow owners still have hot tea and memes.",
            "Good Wi-Fi punches through three concrete walls. Bad Wi-Fi surrenders to a houseplant.",
            "A motion sensor knows the truth: intruder or the cat checking the fridge again."
        )
        PortalLanguage.HE -> listOf(
            "המצלמה רואה הכל, הממיר לא ישן, והרקון מוצא את המחיר הכי טוב!",
            "כשלשכנים אין חשמל — לבעלי EcoFlow יש תה חם, אור וממים.",
            "Wi-Fi טוב עובר שלושה קירות בטון. חלש — נכנע מול עציץ.",
            "חיישן תנועה אומר אמת: פורץ או שוב החתול בודק את המקרר."
        )
        PortalLanguage.FR -> listOf(
            "La caméra voit tout, l'onduleur ne dort jamais et notre raton laveur chasse le meilleur prix !",
            "Quand la rue est dans le noir, le propriétaire d'EcoFlow a du thé chaud et du Wi-Fi.",
            "Un bon Wi-Fi traverse trois murs en béton. Un mauvais abandonne devant un ficus.",
            "Le capteur de mouvement sait la vérité : intrus ou le chat devant le frigo."
        )
        PortalLanguage.RU -> listOf(
            "Камера всё видит, инвертор не спит, а енот ищет лучшую цену!",
            "Когда у соседей темно — у владельца EcoFlow чайник, свет и мемчики.",
            "Хороший Wi-Fi пробивает три бетонные стены. Плохой — сдаётся перед фикусом.",
            "Датчик движения честно скажет: это вор или кот снова проверяет холодильник."
        )
        PortalLanguage.UK -> techJokesUk
    }
}
