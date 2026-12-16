package com.example.firebase

import androidx.annotation.Keep
import com.example.data.model.PortalLanguage
import com.example.ui.PortalText
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class FeedbackType(val wireValue: String) {
    ISSUE("ISSUE"),
    FEATURE("FEATURE");

    fun label(language: PortalLanguage): String = when (this) {
        ISSUE -> PortalText.tr(
            language,
            uk = "Повідомити про помилку",
            de = "Fehler melden",
            en = "Report an Issue",
            he = "דיווח על תקלה",
            fr = "Signaler un bug",
            ru = "Сообщить об ошибке"
        )
        FEATURE -> PortalText.tr(
            language,
            uk = "Запропонувати ідею",
            de = "Funktion vorschlagen",
            en = "Suggest a Feature",
            he = "הצעת רעיון / פיצ׳ר",
            fr = "Suggérer une idée",
            ru = "Предложить идею"
        )
    }

    fun shortBadge(language: PortalLanguage): String = when (this) {
        ISSUE -> PortalText.tr(language, "Помилка", "Fehler", "Issue", "תקלה", "Bug", "Ошибка")
        FEATURE -> PortalText.tr(language, "Ідея", "Idee", "Feature", "רעיון", "Idée", "Идея")
    }

    companion object {
        fun fromWire(raw: String?): FeedbackType =
            entries.firstOrNull { it.wireValue == raw } ?: ISSUE
    }
}

enum class FeedbackCategory(val wireValue: String) {
    UI_UX("UI_UX"),
    DEALS("DEALS"),
    ALERTS("ALERTS"),
    UPDATES("UPDATES"),
    OTHER("OTHER");

    fun label(language: PortalLanguage): String = when (this) {
        UI_UX -> PortalText.tr(language, "Інтерфейс", "Design / UI", "UI & Design", "עיצוב וממשק", "Interface", "Интерфейс")
        DEALS -> PortalText.tr(language, "Акції та купони", "Deals & Codes", "Deals & Codes", "מבצעים וקופונים", "Offres & Codes", "Акции и коды")
        ALERTS -> PortalText.tr(language, "Сповіщення", "Alerts / FCM", "Alerts & Push", "התראות", "Alertes", "Уведомления")
        UPDATES -> PortalText.tr(language, "Оновлення / Sync", "Updates / Sync", "Sync & Updates", "עדכונים וסנכרון", "Mises à jour", "Обновления")
        OTHER -> PortalText.tr(language, "Інше", "Sonstiges", "Other", "אחר", "Autre", "Другое")
    }

    companion object {
        fun fromWire(raw: String?): FeedbackCategory =
            entries.firstOrNull { it.wireValue == raw } ?: OTHER
    }
}

enum class FeedbackStatus(val wireValue: String) {
    NEW("NEW"),
    IN_REVIEW("IN_REVIEW"),
    PLANNED("PLANNED"),
    RESOLVED("RESOLVED"),
    CLOSED("CLOSED");

    fun label(language: PortalLanguage): String = when (this) {
        NEW -> PortalText.tr(language, "Нове", "Neu", "New", "חדש", "Nouveau", "Новое")
        IN_REVIEW -> PortalText.tr(language, "На розгляді", "In Prüfung", "In Review", "בבדיקה", "En cours", "На рассмотрении")
        PLANNED -> PortalText.tr(language, "Заплановано", "Geplant", "Planned", "מתוכנן", "Planifié", "Запланировано")
        RESOLVED -> PortalText.tr(language, "Вирішено", "Gelöst", "Resolved", "טופל", "Résolu", "Решено")
        CLOSED -> PortalText.tr(language, "Закрито", "Geschlossen", "Closed", "סגור", "Fermé", "Закрыто")
    }

    companion object {
        fun fromWire(raw: String?): FeedbackStatus =
            entries.firstOrNull { it.wireValue == raw } ?: NEW
    }
}

@Keep
@IgnoreExtraProperties
data class FeedbackEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val authorName: String = "",
    val authorEmail: String = "",
    val type: String = FeedbackType.ISSUE.wireValue,
    val category: String = FeedbackCategory.OTHER.wireValue,
    val title: String = "",
    val message: String = "",
    val appVersion: String = "",
    val status: String = FeedbackStatus.NEW.wireValue,
    val adminNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
