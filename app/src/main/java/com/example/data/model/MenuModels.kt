package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class MenuActionType(
    val labelUk: String,
    val labelDe: String,
    val labelEn: String,
    val labelHe: String,
    val labelFr: String,
    val labelRu: String
) {
    SUBMENU_GROUP(
        "Розділ з підменю",
        "Menü-Gruppe (Untermenüs)",
        "Group with Submenus",
        "קבוצה עם תת-תפריט",
        "Groupe avec sous-menus",
        "Раздел с подменю"
    ),
    CATEGORY_FILTER(
        "Фільтр категорії",
        "Kategorie filtern",
        "Filter Category",
        "סינון קטגוריה",
        "Filtrer catégorie",
        "Фильтр категории"
    ),
    SEARCH_QUERY(
        "Пошук за словом",
        "Nach Stichwort suchen",
        "Search Keyword",
        "חיפוש מילת מפתח",
        "Recherche mot-clé",
        "Поиск по слову"
    ),
    EXTERNAL_URL(
        "Зовнішнє посилання",
        "Externer Link",
        "External Link",
        "קישור חיצוני",
        "Lien externe",
        "Внешняя ссылка"
    ),
    INFO_PAGE(
        "Інфо-сторінка (фото + текст + сайт)",
        "Infoseite (Bild + Text + Link)",
        "Info Page (Photo + Text + Site)",
        "דף מידע (תמונה + טקסט + אתר)",
        "Page info (Image + Texte + Site)",
        "Страница с фото, текстом и сайтом"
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
        fun fromName(name: String): MenuActionType =
            entries.firstOrNull { it.name == name } ?: SUBMENU_GROUP
    }
}

enum class MenuIconKey(val emoji: String) {
    LOCAL_OFFER("🎁"),
    AUTO_AWESOME("🔥"),
    STOREFRONT("🛍️"),
    STAR("⭐"),
    CARD_GIFT("🎉"),
    LINK("🔗"),
    SEARCH("🔎"),
    CATEGORY("📂");

    companion object {
        fun fromName(name: String): MenuIconKey =
            entries.firstOrNull { it.name == name } ?: STAR
    }
}

@Entity(tableName = "menu_items")
data class MenuItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val parentId: Long? = null,
    val title: String,
    val subtitle: String = "",
    val iconKey: String = MenuIconKey.STAR.name,
    val customIconUri: String = "",
    val actionType: String = MenuActionType.SUBMENU_GROUP.name,
    val actionValue: String = "",
    val imageUri: String = "",
    val bodyText: String = "",
    val ctaLabel: String = "",
    val sortOrder: Int = 0,
    val isVisible: Boolean = true,
    val isPublished: Boolean = true,
    val syncKey: String = ""
) {
    fun hasRichContent(): Boolean =
        imageUri.isNotBlank() ||
            bodyText.isNotBlank() ||
            actionType == MenuActionType.INFO_PAGE.name
}

@Entity(tableName = "category_buttons")
data class CategoryButtonEntity(
    @PrimaryKey val categoryKey: String,
    val customLabel: String = "",
    val emoji: String = "",
    val customIconUri: String = "",
    val filterKeyword: String = "",
    val sortOrder: Int = 0,
    val isVisible: Boolean = true,
    val isBuiltIn: Boolean = true
) {
    fun displayLabel(language: PortalLanguage, includeEmoji: Boolean = true): String {
        val base = if (customLabel.isNotBlank()) {
            customLabel.trim()
        } else {
            DealCategory.entries.firstOrNull { it.name == categoryKey }?.label(language)
                ?: categoryKey
        }
        return if (includeEmoji && customIconUri.isBlank() && emoji.isNotBlank()) {
            "${emoji.trim()} $base"
        } else {
            base
        }
    }
}
