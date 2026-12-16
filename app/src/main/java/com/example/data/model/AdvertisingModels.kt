package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class AdCurrency(
    val code: String,
    val symbol: String,
    val labelUk: String,
    val labelDe: String,
    val labelEn: String,
    val labelHe: String,
    val labelFr: String,
    val labelRu: String
) {
    UAH("UAH", "₴", "Гривні (₴)", "UAH (₴)", "UAH (₴)", "גריבנה (₴)", "UAH (₴)", "Гривны (₴)"),
    EUR("EUR", "€", "Євро (€)", "Euro (€)", "Euro (€)", "אירו (€)", "Euro (€)", "Евро (€)"),
    USD("USD", "$", "Долари ($)", "USD ($)", "USD ($)", "דולר ($)", "USD ($)", "Доллары ($)"),
    BTC("BTC", "₿", "Bitcoin (₿)", "Bitcoin (₿)", "Bitcoin (₿)", "ביטקוין (₿)", "Bitcoin (₿)", "Bitcoin (₿)");

    fun label(lang: PortalLanguage): String = when (lang) {
        PortalLanguage.UK -> labelUk
        PortalLanguage.DE -> labelDe
        PortalLanguage.EN -> labelEn
        PortalLanguage.HE -> labelHe
        PortalLanguage.FR -> labelFr
        PortalLanguage.RU -> labelRu
    }

    fun formatAmount(amount: String): String {
        val clean = amount.trim().ifBlank { "0" }
        return when (this) {
            UAH -> "$clean ₴"
            EUR -> "€$clean"
            USD -> "$$clean"
            BTC -> "$clean BTC ₿"
        }
    }

    companion object {
        fun fromCode(code: String): AdCurrency =
            entries.firstOrNull { it.code == code || it.name == code } ?: UAH
    }
}

enum class AdOrderStatus(
    val labelUk: String,
    val labelDe: String,
    val labelEn: String,
    val labelHe: String,
    val labelFr: String,
    val labelRu: String
) {
    PENDING("На модерації", "In Prüfung", "Pending", "ממתין לאישור", "En attente", "На модерации"),
    APPROVED("Схвалено • В ефірі", "Aktiviert", "Approved • Live", "אושר • פעיל", "Approuvé • En ligne", "Одобрено • В эфире"),
    REJECTED("Відхилено", "Abgelehnt", "Rejected", "נדחה", "Rejeté", "Отклонено");

    fun label(lang: PortalLanguage): String = when (lang) {
        PortalLanguage.UK -> labelUk
        PortalLanguage.DE -> labelDe
        PortalLanguage.EN -> labelEn
        PortalLanguage.HE -> labelHe
        PortalLanguage.FR -> labelFr
        PortalLanguage.RU -> labelRu
    }

    companion object {
        fun fromName(name: String): AdOrderStatus =
            entries.firstOrNull { it.name == name } ?: PENDING
    }
}

@Entity(tableName = "ad_pricing_plans")
data class AdPricingPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val slot: String = AdPlacementSlot.HEADER_BANNER.name,
    val durationValue: Int = 24,
    val durationUnit: String = AdDurationUnit.HOURS.name,
    val priceUah: String = "490",
    val priceEur: String = "11",
    val priceUsd: String = "12",
    val priceBtc: String = "0.00013",
    val isActive: Boolean = true,
    val sortOrder: Int = 0
) {
    fun priceFor(currency: AdCurrency): String = when (currency) {
        AdCurrency.UAH -> priceUah
        AdCurrency.EUR -> priceEur
        AdCurrency.USD -> priceUsd
        AdCurrency.BTC -> priceBtc
    }

    fun formattedPrice(currency: AdCurrency): String = currency.formatAmount(priceFor(currency))
}

@Entity(tableName = "advertisers")
data class AdvertiserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val companyName: String,
    val email: String,
    val passwordHash: String,
    val passwordSalt: String,
    val recoveryCodeHash: String = "",
    val recoveryExpiresAt: Long = 0L,
    val createdAt: Long = System.currentTimeMillis(),
    val phone: String = "",
    val isActive: Boolean = true,
    val authProvider: String = AuthProviderType.EMAIL_PHONE.code,
    val providerUserId: String = "",
    val messengerHandle: String = "",
    val banUntilMillis: Long? = null,
    val banReason: String = ""
) {
    fun accessStatus(nowMillis: Long = System.currentTimeMillis()): AccountAccessStatus =
        AccountModerationHelper.resolveStatus(isActive, banUntilMillis, nowMillis)
}

@Entity(tableName = "ad_orders")
data class AdOrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val advertiserId: Long,
    val advertiserEmail: String,
    val companyName: String,
    val planId: Long,
    val planTitle: String,
    val slot: String,
    val adTitle: String,
    val adTextHeadline: String = "",
    val adTextBody: String = "",
    val targetUrl: String = "",
    val imageUri: String = "",
    val currency: String = AdCurrency.UAH.code,
    val quotedPrice: String = "0",
    val durationValue: Int = 24,
    val durationUnit: String = AdDurationUnit.HOURS.name,
    val status: String = AdOrderStatus.PENDING.name,
    val createdAt: Long = System.currentTimeMillis()
)
