package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.ui.PortalText

enum class SubmissionStatus {
    PENDING,
    APPROVED,
    REJECTED;

    fun label(language: PortalLanguage): String = when (this) {
        PENDING -> PortalText.tr(language, "На розгляді", "In Prüfung", "Pending Review", "בבדיקה", "En attente", "На рассмотрении")
        APPROVED -> PortalText.tr(language, "Опубліковано", "Veröffentlicht", "Published", "פורסם", "Publié", "Опубликовано")
        REJECTED -> PortalText.tr(language, "Відхилено", "Abgelehnt", "Rejected", "נדחה", "Refusé", "Отклонено")
    }

    companion object {
        fun fromName(name: String): SubmissionStatus =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: PENDING
    }
}

enum class AuthProviderType(
    val code: String,
    val displayLabel: String,
    val badgeEmoji: String
) {
    EMAIL_PHONE("EMAIL_PHONE", "Email / Tel", "✉️"),
    GOOGLE("GOOGLE", "Google", "G"),
    FACEBOOK("FACEBOOK", "Facebook", "f"),
    TELEGRAM("TELEGRAM", "Telegram", "✈️"),
    WHATSAPP("WHATSAPP", "WhatsApp", "💬"),
    VIBER("VIBER", "Viber", "📞");

    companion object {
        fun fromCode(code: String?): AuthProviderType =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: EMAIL_PHONE
    }
}

enum class AccountAccessStatus {
    ACTIVE,
    TEMP_BANNED,
    PERMANENTLY_BLOCKED
}

object AccountModerationHelper {
    const val ERROR_ACCOUNT_DISABLED = "ACCOUNT_DISABLED"
    const val ERROR_TEMP_BANNED_PREFIX = "ACCOUNT_TEMP_BANNED"

    fun resolveStatus(
        isActive: Boolean,
        banUntilMillis: Long?,
        nowMillis: Long = System.currentTimeMillis()
    ): AccountAccessStatus {
        if (!isActive) return AccountAccessStatus.PERMANENTLY_BLOCKED
        if (banUntilMillis != null && banUntilMillis > nowMillis) {
            return AccountAccessStatus.TEMP_BANNED
        }
        return AccountAccessStatus.ACTIVE
    }

    fun isTemporaryBanExpired(
        isActive: Boolean,
        banUntilMillis: Long?,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean = isActive && banUntilMillis != null && banUntilMillis <= nowMillis

    fun encodeTempBanError(banUntilMillis: Long, reason: String): String {
        val cleanReason = reason.replace("|", "/").trim()
        return "$ERROR_TEMP_BANNED_PREFIX|$banUntilMillis|$cleanReason"
    }

    fun encodePermanentBlockError(reason: String): String {
        val cleanReason = reason.replace("|", "/").trim()
        return if (cleanReason.isBlank()) ERROR_ACCOUNT_DISABLED else "$ERROR_ACCOUNT_DISABLED|$cleanReason"
    }

    fun parseTempBanError(errorKey: String?): Pair<Long, String>? {
        if (errorKey == null || !errorKey.startsWith(ERROR_TEMP_BANNED_PREFIX)) return null
        val parts = errorKey.split("|", limit = 3)
        val until = parts.getOrNull(1)?.toLongOrNull() ?: return null
        val reason = parts.getOrNull(2).orEmpty()
        return until to reason
    }

    fun parsePermanentBlockReason(errorKey: String?): String? {
        if (errorKey == null || !errorKey.startsWith(ERROR_ACCOUNT_DISABLED)) return null
        val parts = errorKey.split("|", limit = 2)
        return parts.getOrNull(1).orEmpty()
    }

    fun formatRemainingDuration(
        banUntilMillis: Long,
        language: PortalLanguage,
        nowMillis: Long = System.currentTimeMillis()
    ): String {
        val remaining = (banUntilMillis - nowMillis).coerceAtLeast(0L)
        if (remaining <= 0L) return "0m"
        val totalMinutes = ((remaining + 59_999L) / 60_000L).coerceAtLeast(1L)
        val days = totalMinutes / (24L * 60L)
        val hours = (totalMinutes % (24L * 60L)) / 60L
        val mins = totalMinutes % 60L
        return buildString {
            if (days > 0) {
                append(days)
                append(PortalText.tr(language, "д ", "T ", "d ", "י ", "j ", "д "))
            }
            if (hours > 0) {
                append(hours)
                append(PortalText.tr(language, "г ", "Std ", "h ", "ש ", "h ", "ч "))
            }
            if (days == 0L && (mins > 0 || hours == 0L)) {
                append(mins)
                append(PortalText.tr(language, "хв", "Min", "m", "ד", "m", "мин"))
            }
        }.trim()
    }
}

@Entity(tableName = "user_accounts")
data class UserAccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val email: String = "",
    val phone: String = "",
    val birthdayDayMonth: String = "", // e.g., "19.12" (optional)
    val birthYear: String = "", // e.g., "1995" (optional)
    val postalAddress: String = "", // Shipping address for postal gifts / giveaways
    val giftPreferences: String = "", // Optional note/wishes for giveaways
    val wantsNewDealAlerts: Boolean = true,
    val isActive: Boolean = true,
    val bonusPoints: Int = 25,
    val checkInStreak: Int = 0,
    val lastCheckInDayEpoch: Long = 0L,
    val inviteCode: String = "",
    val invitedFriendsCount: Int = 0,
    val passwordHash: String,
    val passwordSalt: String,
    val recoveryCodeHash: String = "",
    val recoveryExpiresAt: Long = 0L,
    val createdAt: Long = System.currentTimeMillis(),
    val authProvider: String = AuthProviderType.EMAIL_PHONE.code,
    val providerUserId: String = "",
    val messengerHandle: String = "",
    val banUntilMillis: Long? = null,
    val banReason: String = ""
) {
    fun accessStatus(nowMillis: Long = System.currentTimeMillis()): AccountAccessStatus =
        AccountModerationHelper.resolveStatus(isActive, banUntilMillis, nowMillis)
}

@Entity(tableName = "user_submissions")
data class UserSubmissionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val authorName: String,
    val authorContact: String,
    val title: String,
    val category: String = DealCategory.GRATISPROBEN.name,
    val brandName: String = "",
    val summary: String,
    val description: String = "",
    val promoCode: String = "",
    val targetUrl: String = "",
    val imageUri: String = "",
    val status: String = SubmissionStatus.PENDING.name,
    val isEnabled: Boolean = true,
    val adminNote: String = "",
    val publishedDealId: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "giveaways")
data class GiveawayEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val prizeDescription: String,
    val emoji: String = "🎁",
    val drawDateLabel: String = "",
    val minPointsRequired: Int = 0,
    val isActive: Boolean = true,
    val winnerUserId: Long? = null,
    val winnerName: String = "",
    val winnerContactSummary: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val syncKey: String = ""
)

@Entity(tableName = "giveaway_entries")
data class GiveawayEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val giveawayId: Long,
    val userId: Long,
    val userName: String,
    val contactInfo: String,
    val postalAddress: String,
    val createdAt: Long = System.currentTimeMillis()
)

const val LOCAL_FEEDBACK_ID_PREFIX = "local_"

@Entity(tableName = "local_feedback")
data class LocalFeedbackEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val authorName: String,
    val authorContact: String,
    val authChannel: String = "EMAIL_PHONE",
    val type: String = "ISSUE",
    val category: String = "OTHER",
    val title: String,
    val message: String,
    val appVersion: String = "",
    val status: String = "NEW",
    val adminNote: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
