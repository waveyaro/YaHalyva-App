package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.CategoryButtonEntity
import com.example.data.model.DealCategory
import com.example.data.model.MenuActionType
import com.example.data.model.MenuIconKey
import com.example.data.model.MenuItemEntity
import com.example.data.model.PortalLanguage
import com.example.ui.PortalText
import com.example.ui.components.DealMediaImage
import com.example.ui.components.YaHalyavaWatermarkBadge
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary

@Composable
fun AdminMenuItemEditorDialog(
    initialItem: MenuItemEntity?,
    presetParentId: Long?,
    topLevelMenus: List<MenuItemEntity>,
    categoryButtons: List<CategoryButtonEntity>,
    language: PortalLanguage,
    onDismiss: () -> Unit,
    onSave: (MenuItemEntity) -> Unit
) {
    val context = LocalContext.current

    var parentId by remember { mutableStateOf(initialItem?.parentId ?: presetParentId) }
    var title by remember { mutableStateOf(initialItem?.title.orEmpty()) }
    var subtitle by remember { mutableStateOf(initialItem?.subtitle.orEmpty()) }
    var iconKey by remember {
        mutableStateOf(MenuIconKey.fromName(initialItem?.iconKey ?: MenuIconKey.STAR.name))
    }
    var customIconUri by remember { mutableStateOf(initialItem?.customIconUri.orEmpty()) }
    var actionType by remember {
        mutableStateOf(
            MenuActionType.fromName(
                initialItem?.actionType
                    ?: if ((initialItem?.parentId ?: presetParentId) == null) {
                        MenuActionType.SUBMENU_GROUP.name
                    } else {
                        MenuActionType.INFO_PAGE.name
                    }
            )
        )
    }
    var actionValue by remember {
        mutableStateOf(
            initialItem?.actionValue.orEmpty().ifBlank {
                if (actionType == MenuActionType.CATEGORY_FILTER) DealCategory.GRATISPROBEN.name else ""
            }
        )
    }
    var imageUri by remember { mutableStateOf(initialItem?.imageUri.orEmpty()) }
    var bodyText by remember { mutableStateOf(initialItem?.bodyText.orEmpty()) }
    var ctaLabel by remember { mutableStateOf(initialItem?.ctaLabel.orEmpty()) }
    var sortOrderText by remember { mutableStateOf((initialItem?.sortOrder ?: 0).toString()) }
    var isVisible by remember { mutableStateOf(initialItem?.isVisible ?: true) }
    var isPublished by remember { mutableStateOf(initialItem?.isPublished ?: false) }
    var showPrePublishPreview by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val selectableParents = topLevelMenus.filter { it.id != initialItem?.id }

    val customIconPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            customIconUri = uri.toString()
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            imageUri = uri.toString()
        }
    }

    fun buildCandidateItem(publishedOverride: Boolean = isPublished): MenuItemEntity? {
        if (title.trim().isEmpty()) {
            errorMsg = PortalText.tr(
                language,
                uk = "Введіть назву пункту меню.",
                de = "Bitte Menünamen eingeben.",
                en = "Please enter a menu title.",
                he = "הזן שם פריט.",
                fr = "Saisissez un titre.",
                ru = "Введите название пункта меню."
            )
            return null
        }
        return MenuItemEntity(
            id = initialItem?.id ?: 0L,
            parentId = parentId,
            title = title.trim(),
            subtitle = subtitle.trim(),
            iconKey = iconKey.name,
            customIconUri = customIconUri.trim(),
            actionType = actionType.name,
            actionValue = if (actionType == MenuActionType.SUBMENU_GROUP) "" else actionValue.trim(),
            imageUri = imageUri.trim(),
            bodyText = bodyText.trim(),
            ctaLabel = ctaLabel.trim(),
            sortOrder = sortOrderText.toIntOrNull() ?: 0,
            isVisible = isVisible,
            isPublished = publishedOverride
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        if (showPrePublishPreview) {
            val previewItem = buildCandidateItem(isPublished)
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp, vertical = 14.dp),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                MenuItemDetailScreen(
                    menuItem = previewItem,
                    language = language,
                    isPreview = true,
                    onBack = { showPrePublishPreview = false },
                    onShowMessage = {},
                    onEditFromPreview = { showPrePublishPreview = false },
                    onPublishFromPreview = {
                        val ready = buildCandidateItem(publishedOverride = true)
                        if (ready != null) {
                            onSave(ready)
                        }
                    }
                )
            }
            return@Dialog
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 20.dp),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (initialItem == null) {
                            if (parentId != null) {
                                PortalText.tr(language, "Додати підменю", "Untermenü hinzufügen", "Add Submenu", "הוסף תת-תפריט", "Ajouter sous-menu", "Добавить подменю")
                            } else {
                                PortalText.tr(language, "Новий пункт меню", "Neuer Menüpunkt", "Add Menu Item", "הוסף פריט תפריט", "Ajouter menu", "Новый пункт меню")
                            }
                        } else {
                            PortalText.tr(language, "Редагувати меню", "Menü bearbeiten", "Edit Menu Item", "ערוך פריט", "Modifier menu", "Редактировать меню")
                        },
                        style = MaterialTheme.typography.titleLarge
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close))
                    }
                }

                Text(
                    text = PortalText.tr(language, "Рівень меню", "Menüebene", "Menu Level", "רמת תפריט", "Niveau", "Уровень меню"),
                    style = MaterialTheme.typography.labelLarge
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = parentId == null,
                        onClick = { parentId = null },
                        label = {
                            Text(PortalText.tr(language, "Головне меню", "Hauptmenü", "Top-level", "ראשי", "Principal", "Главное меню"))
                        }
                    )
                    selectableParents.forEach { parent ->
                        FilterChip(
                            selected = parentId == parent.id,
                            onClick = {
                                parentId = parent.id
                                if (actionType == MenuActionType.SUBMENU_GROUP) {
                                    actionType = MenuActionType.INFO_PAGE
                                }
                            },
                            label = { Text("↳ ${parent.title}") }
                        )
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        errorMsg = null
                    },
                    label = {
                        Text(PortalText.tr(language, "Назва пункту *", "Titel *", "Title *", "כותרת *", "Titre *", "Название *"))
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("menu_title_input")
                )

                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = {
                        Text(PortalText.tr(language, "Короткий опис", "Untertitel", "Subtitle", "כותרת משנה", "Sous-titre", "Краткое описание"))
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = PortalText.tr(language, "Іконка (емодзі або своя)", "Symbol / Eigenes Icon", "Icon (Emoji or Custom)", "אייקון (אימוג'י או מותאם)", "Icône (Émoji ou perso)", "Иконка (эмодзи или своя)"),
                    style = MaterialTheme.typography.labelLarge
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MenuIconKey.entries.forEach { key ->
                        FilterChip(
                            selected = customIconUri.isBlank() && iconKey == key,
                            onClick = {
                                iconKey = key
                                customIconUri = ""
                            },
                            label = { Text(key.emoji) }
                        )
                    }
                }

                CustomIconPickerSection(
                    customIconUri = customIconUri,
                    language = language,
                    onPickIcon = {
                        customIconPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onClearIcon = { customIconUri = "" }
                )

                Text(
                    text = PortalText.tr(language, "Тип пункту меню", "Menü-Typ", "Menu Item Type", "סוג פריט", "Type", "Тип пункта меню"),
                    style = MaterialTheme.typography.labelLarge
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val availableTypes = if (parentId == null) {
                        MenuActionType.entries
                    } else {
                        MenuActionType.entries.filter { it != MenuActionType.SUBMENU_GROUP }
                    }
                    availableTypes.forEach { type ->
                        FilterChip(
                            selected = actionType == type,
                            onClick = {
                                actionType = type
                                if (type == MenuActionType.CATEGORY_FILTER && actionValue.isBlank()) {
                                    actionValue = DealCategory.ALL.name
                                }
                            },
                            label = { Text(type.label(language)) }
                        )
                    }
                }

                when (actionType) {
                    MenuActionType.CATEGORY_FILTER -> {
                        Text(
                            text = PortalText.tr(language, "Оберіть категорію", "Kategorie wählen", "Select Category", "בחר קטגוריה", "Catégorie", "Выберите категорию"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            categoryButtons.forEach { catBtn ->
                                FilterChip(
                                    selected = actionValue == catBtn.categoryKey,
                                    onClick = { actionValue = catBtn.categoryKey },
                                    label = { Text(catBtn.displayLabel(language)) }
                                )
                            }
                        }
                    }

                    MenuActionType.SEARCH_QUERY -> {
                        OutlinedTextField(
                            value = actionValue,
                            onValueChange = { actionValue = it },
                            label = {
                                Text(PortalText.tr(language, "Ключове слово пошуку", "Suchwort", "Search keyword", "מילת חיפוש", "Mot-clé", "Ключевое слово"))
                            },
                            placeholder = { Text("HALYAVA") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    MenuActionType.EXTERNAL_URL, MenuActionType.INFO_PAGE -> {
                        OutlinedTextField(
                            value = actionValue,
                            onValueChange = { actionValue = it },
                            label = {
                                Text(
                                    PortalText.tr(
                                        language,
                                        uk = "Посилання для переходу на сайт (https://...)",
                                        de = "Website-Link (https://...)",
                                        en = "Website URL (https://...)",
                                        he = "קישור לאתר (https://...)",
                                        fr = "Lien vers le site (https://...)",
                                        ru = "Ссылка для перехода на сайт (https://...)"
                                    )
                                )
                            },
                            placeholder = { Text("https://yarprint.pp.ua") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("menu_url_input")
                        )
                    }

                    MenuActionType.SUBMENU_GROUP -> Unit
                }

                if (actionType != MenuActionType.SUBMENU_GROUP) {
                    Text(
                        text = PortalText.tr(
                            language,
                            uk = "Картинка та текст сторінки (опціонально)",
                            de = "Bild & Info-Text (optional)",
                            en = "Photo & Detailed Info (optional)",
                            he = "תמונה וטקסט מידע (אופציונלי)",
                            fr = "Image & texte détaillé (optionnel)",
                            ru = "Картинка и текст страницы (опционально)"
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldSecondary
                    )

                    if (imageUri.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(136.dp)
                                .clip(RoundedCornerShape(14.dp))
                        ) {
                            DealMediaImage(
                                imageUri = imageUri,
                                contentDescription = title.ifBlank { "Menu preview" },
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            YaHalyavaWatermarkBadge(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(8.dp)
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("menu_pick_image_button")
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            PortalText.tr(
                                language,
                                uk = "Обрати картинку з галереї",
                                de = "Bild aus Galerie wählen",
                                en = "Pick Image from Gallery",
                                he = "בחר תמונה מהגלריה",
                                fr = "Choisir une image",
                                ru = "Выбрать картинку из галереи"
                            )
                        )
                    }

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "" to PortalText.tr(language, "Без фото", "Ohne Bild", "No photo", "ללא תמונה", "Sans image", "Без фото"),
                            "drawable:img_hero_promo" to "Hero",
                            "drawable:img_deal_samples" to "Samples",
                            "drawable:img_deal_prizes" to "Prizes",
                            "drawable:img_ad_banner_de" to "Banner"
                        ).forEach { (presetUri, presetName) ->
                            FilterChip(
                                selected = imageUri == presetUri,
                                onClick = { imageUri = presetUri },
                                label = { Text(presetName) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = bodyText,
                        onValueChange = { bodyText = it },
                        label = {
                            Text(
                                PortalText.tr(
                                    language,
                                    uk = "Повний текст інформації",
                                    de = "Ausführlicher Informationstext",
                                    en = "Full Information Text",
                                    he = "טקסט מידע מלא",
                                    fr = "Texte d'information complet",
                                    ru = "Подробный текст информации"
                                )
                            )
                        },
                        minLines = 3,
                        maxLines = 6,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("menu_body_input")
                    )

                    OutlinedTextField(
                        value = ctaLabel,
                        onValueChange = { ctaLabel = it },
                        label = {
                            Text(
                                PortalText.tr(
                                    language,
                                    uk = "Текст кнопки переходу на сайт",
                                    de = "Button-Text für Website-Link",
                                    en = "Website Button Label",
                                    he = "טקסט כפתור לאתר",
                                    fr = "Libellé bouton site",
                                    ru = "Текст кнопки перехода на сайт"
                                )
                            )
                        },
                        placeholder = { Text("Перейти на сайт →") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = sortOrderText,
                        onValueChange = { sortOrderText = it.filter { ch -> ch.isDigit() } },
                        label = { Text(PortalText.tr(language, "Порядок", "Reihenfolge", "Order", "סדר", "Ordre", "Порядок")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.width(100.dp)
                    )
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(PortalText.tr(language, "Опублікувати", "Veröffentlichen", "Publish", "פרסם", "Publier", "Опубликовать"))
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = isPublished && isVisible,
                            onCheckedChange = {
                                isPublished = it
                                isVisible = true
                            }
                        )
                    }
                }

                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                OutlinedButton(
                    onClick = {
                        if (buildCandidateItem(isPublished) != null) {
                            showPrePublishPreview = true
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("preview_menu_item_button")
                ) {
                    Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        PortalText.tr(
                            language,
                            uk = "Подивитися, що вийшло (Прев'ю)",
                            de = "Vorschau vor dem Veröffentlichen",
                            en = "Preview Before Publishing",
                            he = "תצוגה מקדימה לפני פרסום",
                            fr = "Aperçu avant publication",
                            ru = "Посмотреть что получилось (Предпросмотр)"
                        )
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val draft = buildCandidateItem(publishedOverride = false)
                            if (draft != null) onSave(draft)
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("save_menu_draft_button")
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            PortalText.tr(
                                language,
                                uk = "Чернетка",
                                de = "Entwurf",
                                en = "Draft",
                                he = "טיוטה",
                                fr = "Brouillon",
                                ru = "Черновик"
                            )
                        )
                    }
                    Button(
                        onClick = {
                            val published = buildCandidateItem(publishedOverride = true)
                            if (published != null) onSave(published)
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("save_menu_item_button")
                    ) {
                        Icon(Icons.Rounded.Public, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            PortalText.tr(
                                language,
                                uk = "Опублікувати",
                                de = "Live schalten",
                                en = "Publish",
                                he = "פרסם",
                                fr = "Publier",
                                ru = "Опубликовать"
                            ),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminCategoryButtonEditorDialog(
    initialButton: CategoryButtonEntity?,
    language: PortalLanguage,
    onDismiss: () -> Unit,
    onSave: (CategoryButtonEntity) -> Unit
) {
    val context = LocalContext.current
    val isBuiltIn = initialButton?.isBuiltIn ?: false
    var customLabel by remember { mutableStateOf(initialButton?.customLabel.orEmpty()) }
    var emoji by remember { mutableStateOf(initialButton?.emoji.orEmpty()) }
    var customIconUri by remember { mutableStateOf(initialButton?.customIconUri.orEmpty()) }
    var filterKeyword by remember { mutableStateOf(initialButton?.filterKeyword.orEmpty()) }
    var sortOrderText by remember { mutableStateOf((initialButton?.sortOrder ?: 10).toString()) }
    var isVisible by remember { mutableStateOf(initialButton?.isVisible ?: true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val iconPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            customIconUri = uri.toString()
        }
    }

    val defaultNameHint = initialButton?.let { btn ->
        DealCategory.entries.firstOrNull { it.name == btn.categoryKey }?.label(language)
    } ?: ""

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 20.dp),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (initialButton == null) {
                            PortalText.tr(language, "Нова кнопка категорії", "Neue Kategorie-Taste", "New Category Button", "כפתור קטגוריה חדש", "Nouveau bouton", "Новая кнопка категории")
                        } else {
                            PortalText.tr(language, "Назва кнопки категорії", "Kategorie umbenennen", "Edit Category Button", "עריכת כפתור קטגוריה", "Renommer catégorie", "Редактировать кнопку категории")
                        },
                        style = MaterialTheme.typography.titleLarge
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close))
                    }
                }

                if (defaultNameHint.isNotBlank()) {
                    Text(
                        text = "${PortalText.tr(language, "Стандартна назва:", "Standard:", "Default:", "ברירת מחדל:", "Par défaut :", "По умолчанию:")} $defaultNameHint",
                        style = MaterialTheme.typography.bodySmall,
                        color = EmeraldSecondary
                    )
                }

                OutlinedTextField(
                    value = customLabel,
                    onValueChange = {
                        customLabel = it
                        errorMsg = null
                    },
                    label = {
                        Text(
                            if (isBuiltIn) {
                                PortalText.tr(language, "Нова назва кнопки (порожньо = авто)", "Neuer Name (leer = Standard)", "Custom Button Name (blank = default)", "שם מותאם (ריק = ברירת מחדל)", "Nom personnalisé", "Новое название кнопки (пусто = авто)")
                            } else {
                                PortalText.tr(language, "Назва кнопки *", "Button-Name *", "Button Name *", "שם כפתור *", "Nom *", "Название кнопки *")
                            }
                        )
                    },
                    placeholder = {
                        if (defaultNameHint.isNotBlank()) Text(defaultNameHint)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("category_label_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = emoji,
                        onValueChange = { emoji = it.take(4) },
                        label = { Text("Emoji") },
                        placeholder = { Text("🎁") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.width(110.dp)
                    )
                    OutlinedTextField(
                        value = sortOrderText,
                        onValueChange = { sortOrderText = it.filter { ch -> ch.isDigit() } },
                        label = { Text(PortalText.tr(language, "Порядок", "Reihenfolge", "Order", "סדר", "Ordre", "Порядок")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                CustomIconPickerSection(
                    customIconUri = customIconUri,
                    language = language,
                    onPickIcon = {
                        iconPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onClearIcon = { customIconUri = "" }
                )

                if (!isBuiltIn) {
                    OutlinedTextField(
                        value = filterKeyword,
                        onValueChange = { filterKeyword = it },
                        label = {
                            Text(PortalText.tr(language, "Ключове слово для фільтра", "Filter-Stichwort", "Filter Keyword", "מילת סינון", "Mot-clé filtre", "Ключевое слово фильтра"))
                        },
                        placeholder = { Text("кава / смартфон / HALYAVA") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(PortalText.tr(language, "Показувати кнопку", "Button anzeigen", "Show Button", "הצג כפתור", "Afficher bouton", "Показывать кнопку"))
                    Switch(checked = isVisible, onCheckedChange = { isVisible = it })
                }

                if (isBuiltIn && customLabel.isNotBlank()) {
                    OutlinedButton(
                        onClick = { customLabel = "" },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(PortalText.tr(language, "Скинути на стандартну назву", "Standardname wiederherstellen", "Reset to Default Name", "איפוס לברירת מחדל", "Réinitialiser le nom", "Сбросить на стандартное название"))
                    }
                }

                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(PortalText.tr(language, "Скасувати", "Abbrechen", "Cancel", "ביטול", "Annuler", "Отмена"))
                    }
                    Button(
                        onClick = {
                            if (!isBuiltIn && customLabel.trim().isEmpty()) {
                                errorMsg = PortalText.tr(language, "Введіть назву кнопки.", "Bitte Namen eingeben.", "Enter button name.", "הזן שם כפתור.", "Saisissez un nom.", "Введите название кнопки.")
                                return@Button
                            }
                            onSave(
                                CategoryButtonEntity(
                                    categoryKey = initialButton?.categoryKey ?: "CUSTOM_${System.currentTimeMillis()}",
                                    customLabel = customLabel.trim(),
                                    emoji = emoji.trim(),
                                    customIconUri = customIconUri.trim(),
                                    filterKeyword = filterKeyword.trim(),
                                    sortOrder = sortOrderText.toIntOrNull() ?: 0,
                                    isVisible = isVisible,
                                    isBuiltIn = isBuiltIn
                                )
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("save_category_button")
                    ) {
                        Text(
                            PortalText.tr(language, "Зберегти", "Speichern", "Save", "שמור", "Enregistrer", "Сохранить"),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomIconPickerSection(
    customIconUri: String,
    language: PortalLanguage,
    onPickIcon: () -> Unit,
    onClearIcon: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (customIconUri.isNotBlank()) {
                    DealMediaImage(
                        imageUri = customIconUri,
                        contentDescription = "Custom icon preview",
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = PortalText.tr(
                            language,
                            uk = "Своя іконка (замість емодзі)",
                            de = "Eigenes Icon hochladen",
                            en = "Custom Icon Upload",
                            he = "העלאת אייקון מותאם",
                            fr = "Icône personnalisée",
                            ru = "Своя иконка (вместо эмодзи)"
                        ),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = PortalText.tr(
                            language,
                            uk = "Підказка формату: PNG (прозорий фон) або WebP / JPG, квадрат 1:1 (64×64 – 512×512 px)",
                            de = "Format-Hinweis: PNG (transparent), WebP oder JPG, 1:1 Quadrat (64×64 – 512×512 px)",
                            en = "Format hint: PNG (transparent), WebP or JPG, 1:1 square (64×64 – 512×512 px)",
                            he = "פורמט מומלץ: PNG (שקוף), WebP או JPG, ריבוע 1:1 (64×64 – 512×512 px)",
                            fr = "Format conseillé : PNG (transparent), WebP ou JPG, carré 1:1 (64×64 – 512×512 px)",
                            ru = "Подсказка формата: PNG (прозрачный фон), WebP или JPG, квадрат 1:1 (64×64 – 512×512 px)"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldSecondary
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onPickIcon,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("pick_custom_icon_button")
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        PortalText.tr(
                            language,
                            uk = "Обрати свою іконку",
                            de = "Icon wählen",
                            en = "Upload Icon",
                            he = "בחר אייקון",
                            fr = "Choisir icône",
                            ru = "Выбрать свою иконку"
                        )
                    )
                }
                if (customIconUri.isNotBlank()) {
                    OutlinedButton(
                        onClick = onClearIcon,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(PortalText.tr(language, "Скинути", "Löschen", "Clear", "נקה", "Effacer", "Сбросить"))
                    }
                }
            }
        }
    }
}
