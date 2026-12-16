package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class SocialChannelType(
    val labelUk: String,
    val labelDe: String,
    val labelEn: String,
    val labelHe: String,
    val labelFr: String,
    val labelRu: String
) {
    SHARE_SOCIAL(
        "Соцмережа (охоплення)",
        "Social Network (Share)",
        "Social Network (Reach)",
        "רשת חברתית (שיתוף)",
        "Réseau social (Partage)",
        "Соцсеть (охват)"
    ),
    CALL_ONLY_MESSENGER(
        "Месенджер (тільки дзвінки 📞)",
        "Messenger (Nur Anrufe 📞)",
        "Messenger (Calls Only 📞)",
        "מסנג'ר (שיחות בלבד 📞)",
        "Messagerie (Appels uniquement 📞)",
        "Мессенджер (только звонки 📞)"
    ),
    CHAT_MESSENGER(
        "Месенджер зв'язку 💬",
        "Messenger / Chat 💬",
        "Messenger / Community 💬",
        "מסנג'ר ליצירת קשר 💬",
        "Messagerie / Communauté 💬",
        "Мессенджер связи 💬"
    );

    fun label(lang: PortalLanguage): String = when (lang) {
        PortalLanguage.UK -> labelUk
        PortalLanguage.DE -> labelDe
        PortalLanguage.EN -> labelEn
        PortalLanguage.HE -> labelHe
        PortalLanguage.FR -> labelFr
        PortalLanguage.RU -> labelRu
    }

    companion object {
        fun fromName(name: String): SocialChannelType =
            entries.firstOrNull { it.name == name } ?: SHARE_SOCIAL
    }
}

enum class SocialPlatformKey(val displayName: String) {
    TELEGRAM("Telegram"),
    WHATSAPP("WhatsApp"),
    VIBER("Viber"),
    FACEBOOK("Facebook"),
    INSTAGRAM("Instagram"),
    TIKTOK("TikTok"),
    YOUTUBE("YouTube"),
    X_TWITTER("X / Twitter"),
    DHIVE_CALL("D-Hive 📞"),
    FAMILY_RADIO("mFamily-Radio 💬"),
    CUSTOM("Custom 🌐");

    companion object {
        fun fromName(name: String): SocialPlatformKey =
            entries.firstOrNull { it.name == name } ?: CUSTOM
    }
}

@Entity(tableName = "social_channels")
data class SocialChannelEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subtitle: String = "",
    val channelType: String = SocialChannelType.SHARE_SOCIAL.name,
    val platformKey: String = SocialPlatformKey.CUSTOM.name,
    val url: String = "",
    val callsOnly: Boolean = false,
    val customIconUri: String = "",
    val sortOrder: Int = 0,
    val isVisible: Boolean = true
)
