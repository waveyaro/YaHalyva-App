package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class AdDurationUnit(
    val labelUk: String,
    val labelDe: String,
    val labelEn: String,
    val labelHe: String,
    val labelFr: String,
    val labelRu: String
) {
    UNLIMITED("Без ліміту (∞)", "Unbegrenzt (∞)", "Unlimited (∞)", "ללא הגבלה (∞)", "Illimité (∞)", "Без лимита (∞)"),
    MINUTES("Хвилини", "Minuten", "Minutes", "דקות", "Minutes", "Минуты"),
    HOURS("Години", "Stunden", "Hours", "שעות", "Heures", "Часы"),
    MONTHS("Місяці", "Monate", "Months", "חודשים", "Mois", "Месяцы"),
    YEARS("Роки", "Jahre", "Years", "שנים", "Années", "Годы");

    fun label(lang: PortalLanguage): String = when (lang) {
        PortalLanguage.UK -> labelUk
        PortalLanguage.DE -> labelDe
        PortalLanguage.EN -> labelEn
        PortalLanguage.HE -> labelHe
        PortalLanguage.FR -> labelFr
        PortalLanguage.RU -> labelRu
    }

    fun toMillis(value: Int): Long? {
        if (this == UNLIMITED || value <= 0) return null
        return when (this) {
            UNLIMITED -> null
            MINUTES -> value * 60_000L
            HOURS -> value * 3_600_000L
            MONTHS -> value.toLong() * 30L * 86_400_000L
            YEARS -> value.toLong() * 365L * 86_400_000L
        }
    }

    fun computeExpiresAt(fromMillis: Long, value: Int): Long? {
        val delta = toMillis(value) ?: return null
        return fromMillis + delta
    }

    companion object {
        fun fromName(name: String): AdDurationUnit =
            entries.firstOrNull { it.name == name } ?: UNLIMITED
    }
}

@Entity(tableName = "ad_placements")
data class AdPlacementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val adType: String,
    val slot: String,
    val imageUri: String = "",
    val targetUrl: String = "",
    val htmlCode: String = "",
    val textHeadline: String = "",
    val textBody: String = "",
    val textCtaLabel: String = "",
    val textAccentColor: String = "CORAL",
    val heightDp: Int = 120,
    val isActive: Boolean = true,
    val durationValue: Int = 0,
    val durationUnit: String = AdDurationUnit.UNLIMITED.name,
    val expiresAtMillis: Long? = null,
    val clicksCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val syncKey: String = ""
) {
    fun isExpiredAt(nowMillis: Long): Boolean {
        val exp = expiresAtMillis ?: return false
        return exp <= nowMillis
    }

    fun isCurrentlyLive(nowMillis: Long): Boolean = isActive && !isExpiredAt(nowMillis)
}
