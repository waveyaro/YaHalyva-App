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
        else -> labelUk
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
        else -> labelUk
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
        PortalLanguage.EN -> nameEn.ifBlank { nameUk }
        else -> nameUk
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
            else -> "Ціна за запитом"
        }
        if (!showPrices) return askLabel
        val finalPrice = computeFinalPrice(basePriceUah) ?: return askLabel
        val formatted = finalPrice.toString()
            .reversed()
            .chunked(3)
            .joinToString(" ")
            .reversed()
        val unit = if (lang == PortalLanguage.EN) "UAH" else "грн"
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
}
