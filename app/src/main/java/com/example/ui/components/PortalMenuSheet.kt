package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Feedback
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.data.local.ApkAutoUpdater
import com.example.data.local.ApkDownloadStatus
import com.example.data.local.GitHubSyncUiState
import com.example.data.local.YarPrintSiteSync
import com.example.data.model.CategoryButtonEntity
import com.example.data.model.MenuActionType
import com.example.data.model.MenuIconKey
import com.example.data.model.MenuItemEntity
import com.example.data.model.PortalLanguage
import com.example.data.model.SocialChannelEntity
import com.example.data.model.UserAccountEntity
import com.example.firebase.HunterBadgeProfile
import com.example.ui.PortalText
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PortalMenuSheet(
    language: PortalLanguage,
    menuItems: List<MenuItemEntity>,
    categoryButtons: List<CategoryButtonEntity>,
    selectedCategoryKey: String,
    onSelectCategoryKey: (String) -> Unit,
    onSearchKeyword: (String) -> Unit,
    onOpenMenuItemDetail: (Long) -> Unit,
    onOpenAdmin: () -> Unit,
    onOpenAdPricing: () -> Unit,
    onDismiss: () -> Unit,
    socialChannels: List<SocialChannelEntity> = emptyList(),
    onShowMessage: (String) -> Unit = {},
    currentUser: UserAccountEntity? = null,
    onOpenUserCabinet: () -> Unit = {},
    onOpenFeedback: () -> Unit = {},
    equippedHunterBadge: HunterBadgeProfile? = null,
    onOpenHunterQuiz: () -> Unit = {},
    onOpenYaGame: () -> Unit = {},
    onOpenAiAssistant: () -> Unit = {},
    isAutoUpdateEnabled: Boolean = true,
    onToggleAutoUpdate: (Boolean) -> Unit = {},
    gitHubSyncState: GitHubSyncUiState = GitHubSyncUiState(),
    onCheckUpdatesNow: () -> Unit = {},
    onInstallAppUpdate: () -> Unit = {}
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val expandedMap = remember { mutableStateMapOf<Long, Boolean>() }

    val topLevelMenus = remember(menuItems) {
        menuItems.filter { it.parentId == null }
    }
    val childrenByParent = remember(menuItems) {
        menuItems.filter { it.parentId != null }.groupBy { it.parentId!! }
    }

    fun executeAction(item: MenuItemEntity) {
        if (item.hasRichContent() && MenuActionType.fromName(item.actionType) != MenuActionType.SUBMENU_GROUP) {
            onOpenMenuItemDetail(item.id)
            onDismiss()
            return
        }
        when (MenuActionType.fromName(item.actionType)) {
            MenuActionType.CATEGORY_FILTER -> {
                if (item.actionValue.isNotBlank()) {
                    onSelectCategoryKey(item.actionValue)
                }
                onDismiss()
            }
            MenuActionType.SEARCH_QUERY -> {
                onSearchKeyword(item.actionValue)
                onDismiss()
            }
            MenuActionType.EXTERNAL_URL -> {
                val url = if (item.actionValue.contains("yarprint.pp.ua", ignoreCase = true)) {
                    YarPrintSiteSync.localizedSiteUrl(language)
                } else {
                    item.actionValue
                }
                openExternalUrlSafely(context, url)
                onDismiss()
            }
            MenuActionType.INFO_PAGE -> {
                onOpenMenuItemDetail(item.id)
                onDismiss()
            }
            MenuActionType.SUBMENU_GROUP -> {
                val current = expandedMap[item.id] ?: true
                expandedMap[item.id] = !current
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .heightIn(max = 620.dp)
                .padding(horizontal = 16.dp)
                .testTag("portal_menu_sheet")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    YaHalyavaLogo(
                        language = language,
                        compact = true,
                        showTagline = false
                    )
                    Text(
                        text = PortalText.tr(
                            language,
                            uk = "Меню та категорії",
                            de = "Menü & Kategorien",
                            en = "Menu & Categories",
                            he = "תפריט וקטגוריות",
                            fr = "Menu et catégories",
                            ru = "Меню и категории"
                        ),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = PortalText.tr(
                            language,
                            uk = "Розділи, підменю та швидкий перехід",
                            de = "Bereiche, Untermenüs & Schnellzugriff",
                            en = "Sections, submenus & quick filters",
                            he = "מדורים ותתי-תפריטים",
                            fr = "Sections et sous-menus",
                            ru = "Разделы, подменю и быстрые фильтры"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            onDismiss()
                            onOpenAdmin()
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("menu_sheet_open_admin")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AdminPanelSettings,
                            contentDescription = stringResource(R.string.cd_admin_panel),
                            tint = CoralPrimary
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("menu_sheet_close")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close)
                        )
                    }
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (categoryButtons.isNotEmpty()) {
                    item(key = "menu_category_buttons") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "Кнопки категорій",
                                        de = "Kategorie-Buttons",
                                        en = "Category Buttons",
                                        he = "כפתורי קטגוריות",
                                        fr = "Boutons de catégories",
                                        ru = "Кнопки категорий"
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = EmeraldSecondary,
                                    fontWeight = FontWeight.Bold
                                )

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    categoryButtons.forEach { catButton ->
                                        val isSelected = selectedCategoryKey == catButton.categoryKey
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = {
                                                onSelectCategoryKey(catButton.categoryKey)
                                                onDismiss()
                                            },
                                            leadingIcon = if (catButton.customIconUri.isNotBlank()) {
                                                {
                                                    CustomIconOrEmoji(
                                                        customIconUri = catButton.customIconUri,
                                                        fallbackEmoji = "",
                                                        contentDescription = catButton.displayLabel(language),
                                                        sizeDp = 18
                                                    )
                                                }
                                            } else {
                                                null
                                            },
                                            label = {
                                                Text(
                                                    text = catButton.displayLabel(language),
                                                    style = MaterialTheme.typography.labelLarge
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = CoralPrimary,
                                                selectedLabelColor = Color.White
                                            ),
                                            modifier = Modifier.testTag("sheet_cat_${catButton.categoryKey}")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (topLevelMenus.isEmpty()) {
                    item(key = "menu_empty") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Text(
                                text = PortalText.tr(
                                    language,
                                    uk = "Пункти меню можна додати в Адмін-панелі.",
                                    de = "Menüpunkte können im Admin-Bereich hinzugefügt werden.",
                                    en = "Add custom menu items in the Admin Panel.",
                                    he = "ניתן להוסיף פריטי תפריט בפאנל הניהול.",
                                    fr = "Ajoutez des éléments de menu dans l'admin.",
                                    ru = "Пункты меню и подменю можно добавить в Админ-кабинете."
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(topLevelMenus, key = { "menu_${it.id}" }) { parent ->
                        val children = childrenByParent[parent.id].orEmpty()
                        val isGroup = children.isNotEmpty() ||
                            MenuActionType.fromName(parent.actionType) == MenuActionType.SUBMENU_GROUP
                        val isExpanded = expandedMap[parent.id] ?: true

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("menu_group_${parent.id}")
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            if (isGroup) {
                                                expandedMap[parent.id] = !isExpanded
                                            } else {
                                                executeAction(parent)
                                            }
                                        }
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    when {
                                        parent.customIconUri.isNotBlank() -> {
                                            CustomIconOrEmoji(
                                                customIconUri = parent.customIconUri,
                                                fallbackEmoji = "",
                                                contentDescription = parent.title,
                                                sizeDp = 30
                                            )
                                        }
                                        parent.imageUri.isNotBlank() -> {
                                            DealMediaImage(
                                                imageUri = parent.imageUri,
                                                contentDescription = parent.title,
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(RoundedCornerShape(8.dp)),
                                                contentScale = ContentScale.Crop
                                            )
                                        }
                                        else -> {
                                            Text(
                                                text = MenuIconKey.fromName(parent.iconKey).emoji,
                                                fontSize = 20.sp
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = parent.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (parent.subtitle.isNotBlank()) {
                                            Text(
                                                text = parent.subtitle,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    if (isGroup) {
                                        if (children.isNotEmpty()) {
                                            Surface(
                                                shape = RoundedCornerShape(99.dp),
                                                color = MaterialTheme.colorScheme.primaryContainer
                                            ) {
                                                Text(
                                                    text = "${children.size}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = CoralPrimary,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(6.dp))
                                        }
                                        Icon(
                                            imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    } else {
                                        Icon(
                                            imageVector = if (MenuActionType.fromName(parent.actionType) == MenuActionType.EXTERNAL_URL) {
                                                Icons.AutoMirrored.Rounded.OpenInNew
                                            } else {
                                                Icons.AutoMirrored.Rounded.KeyboardArrowRight
                                            },
                                            contentDescription = null,
                                            tint = CoralPrimary
                                        )
                                    }
                                }

                                AnimatedVisibility(visible = isGroup && isExpanded && children.isNotEmpty()) {
                                    Column {
                                        HorizontalDivider(
                                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                        )
                                        children.forEachIndexed { idx, child ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable { executeAction(child) }
                                                    .padding(start = 32.dp, end = 14.dp, top = 11.dp, bottom = 11.dp)
                                                    .testTag("submenu_item_${child.id}"),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                when {
                                                    child.customIconUri.isNotBlank() -> {
                                                        CustomIconOrEmoji(
                                                            customIconUri = child.customIconUri,
                                                            fallbackEmoji = "",
                                                            contentDescription = child.title,
                                                            sizeDp = 28
                                                        )
                                                    }
                                                    child.imageUri.isNotBlank() -> {
                                                        DealMediaImage(
                                                            imageUri = child.imageUri,
                                                            contentDescription = child.title,
                                                            modifier = Modifier
                                                                .size(32.dp)
                                                                .clip(RoundedCornerShape(8.dp)),
                                                            contentScale = ContentScale.Crop
                                                        )
                                                    }
                                                    else -> {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(28.dp)
                                                                .clip(RoundedCornerShape(8.dp)),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text(
                                                                text = MenuIconKey.fromName(child.iconKey).emoji,
                                                                fontSize = 15.sp
                                                            )
                                                        }
                                                    }
                                                }
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = child.title,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.SemiBold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    if (child.subtitle.isNotBlank()) {
                                                        Text(
                                                            text = child.subtitle,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                                Icon(
                                                    imageVector = if (MenuActionType.fromName(child.actionType) == MenuActionType.EXTERNAL_URL) {
                                                        Icons.AutoMirrored.Rounded.OpenInNew
                                                    } else {
                                                        Icons.AutoMirrored.Rounded.KeyboardArrowRight
                                                    },
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            if (idx < children.lastIndex) {
                                                HorizontalDivider(
                                                    modifier = Modifier.padding(start = 32.dp),
                                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "menu_user_cabinet_cta") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, EmeraldSecondary.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                onDismiss()
                                onOpenUserCabinet()
                            }
                            .testTag("menu_sheet_user_cabinet")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (currentUser != null) {
                                        "👤 ${currentUser.fullName} • 🪙 ${currentUser.bonusPoints}"
                                    } else {
                                        PortalText.tr(
                                            language,
                                            uk = "🎁 Кабінет користувача і Розіграші",
                                            de = "🎁 Mitgliederbereich & Gewinnspiele",
                                            en = "🎁 Member Cabinet & Giveaways",
                                            he = "🎁 אזור אישי והגרלות",
                                            fr = "🎁 Espace Membre & Cadeaux",
                                            ru = "🎁 Кабинет пользователя и Розыгрыши"
                                        )
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = EmeraldSecondary
                                )
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "Вхід по Email/тел., свої акції, адреса для подарунків і друзі",
                                        de = "Login per E-Mail/Telefon, Beiträge, Postadresse & Freunde",
                                        en = "Email/Phone sign-in, deal tips, shipping address & invites",
                                        he = "כניסה באימייל/טלפון, הצעות מבצעים ומתנות בדואר",
                                        fr = "Connexion e-mail/tél., offres, adresse postale & parrainage",
                                        ru = "Вход по Email/тел., свои акции, адрес для подарков и друзья"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = EmeraldSecondary
                            )
                        }
                    }
                }

                item(key = "menu_ai_assistant_cta") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, EmeraldSecondary.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                onDismiss()
                                onOpenAiAssistant()
                            }
                            .testTag("menu_sheet_ai_assistant")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = stringResource(R.string.cd_ai_assistant),
                                tint = EmeraldSecondary
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "🤖 ІІ-Помічник YaHalyava (безкоштовно)",
                                        de = "🤖 YaHalyava KI-Assistent (kostenlos)",
                                        en = "🤖 YaHalyava AI Copilot (Free)",
                                        he = "🤖 עוזר AI של YaHalyava (חינם)",
                                        fr = "🤖 Assistant IA YaHalyava (Gratuit)",
                                        ru = "🤖 ИИ-Помощник YaHalyava (бесплатно)"
                                    ),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = EmeraldSecondary
                                )
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "Чат про акції, перевірка підвохів і аналіз фото чеків/флаєрів",
                                        de = "Chat zu Deals, Bedingungen prüfen & Foto-Analyse",
                                        en = "Ask about deals, check catches & analyze photos",
                                        he = "צ'אט על מבצעים, בדיקת תנאים וניתוח תמונות",
                                        fr = "Posez vos questions, vérifiez les pièges et photos",
                                        ru = "Чат про акции, проверка условий и анализ фото флаеров"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = EmeraldSecondary
                            )
                        }
                    }
                }

                item(key = "menu_hunter_quiz_cta") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                onDismiss()
                                onOpenHunterQuiz()
                            }
                            .testTag("menu_sheet_hunter_quiz")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = stringResource(R.string.cd_hunter_quiz),
                                tint = CoralPrimary
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (equippedHunterBadge != null) {
                                        "${equippedHunterBadge.badgeEmoji} ${equippedHunterBadge.germanTitle}"
                                    } else {
                                        PortalText.tr(
                                            language,
                                            uk = "🇩🇪 Тест мисливця за шарою",
                                            de = "🇩🇪 Schnäppchen-Typ Quiz",
                                            en = "🇩🇪 Halyava Hunter Quiz",
                                            he = "🇩🇪 חידון צייד ההנחות",
                                            fr = "🇩🇪 Quiz Chasseur de Promos",
                                            ru = "🇩🇪 Тест охотника за халявой"
                                        )
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = CoralPrimary
                                )
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "Отримай німецький титул та колекціонуй значки",
                                        de = "Sammle witzige deutsche Spar-Titel & Badges",
                                        en = "Earn playful German titles & badges in Firestore",
                                        he = "קבלו תואר גרמני מצחיק ושמרו תגים",
                                        fr = "Débloque des titres allemands & badges Firestore",
                                        ru = "Получи шуточный немецкий титул и собери значки"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = CoralPrimary
                            )
                        }
                    }
                }

                item(key = "menu_yagame_cta") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFF97316).copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, Color(0xFFEA580C).copy(alpha = 0.42f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                onDismiss()
                                onOpenYaGame()
                            }
                            .testTag("menu_sheet_yagame")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            androidx.compose.foundation.Image(
                                painter = androidx.compose.ui.res.painterResource(id = R.drawable.yagame_logo),
                                contentDescription = com.example.ui.YaGameLocalizedText.title(language),
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(40.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = com.example.ui.YaGameLocalizedText.title(language),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFFEA580C)
                                )
                                Text(
                                    text = com.example.ui.YaGameLocalizedText.menuSubtitle(language),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = Color(0xFFEA580C)
                            )
                        }
                    }
                }

                item(key = "menu_feedback_cta") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                onDismiss()
                                onOpenFeedback()
                            }
                            .testTag("menu_sheet_feedback")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Feedback,
                                contentDescription = stringResource(R.string.cd_feedback),
                                tint = CoralPrimary
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "💬 Повідомити про помилку / Ідея",
                                        de = "💬 Fehler melden / Idee vorschlagen",
                                        en = "💬 Report Issue / Suggest Feature",
                                        he = "💬 דיווח על תקלה / הצעת רעיון",
                                        fr = "💬 Signaler un bug / Suggérer une idée",
                                        ru = "💬 Сообщить об ошибке / Идея"
                                    ),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "Прямий зв'язок з командою та статус розгляду",
                                        de = "Direkt an das Admin-Team mit Live-Status",
                                        en = "Saved to Firestore for administrator review",
                                        he = "נשמר ישירות לבדיקת המנהלים ב-Firestore",
                                        fr = "Envoyé à l'équipe admin avec suivi en direct",
                                        ru = "Прямая отправка администратору и статус проверки"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                item(key = "menu_ad_pricing_cta") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                onDismiss()
                                onOpenAdPricing()
                            }
                            .testTag("menu_sheet_ad_pricing")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "📣 Замовити рекламу на YaHalyava",
                                        de = "📣 Werbung buchen auf YaHalyava",
                                        en = "📣 Advertise on YaHalyava",
                                        he = "📣 פרסמו ב-YaHalyava",
                                        fr = "📣 Publier une pub sur YaHalyava",
                                        ru = "📣 Заказать рекламу на YaHalyava"
                                    ),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = CoralPrimary
                                )
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "Прайс у UAH, EUR, USD, BTC + Кабінет рекламодавця",
                                        de = "Preise in EUR, USD, BTC, UAH + Werbekonto",
                                        en = "Rates in UAH, EUR, USD, BTC + Advertiser Cabinet",
                                        he = "מחירון ב-UAH, EUR, USD, BTC + אזור מפרסמים",
                                        fr = "Tarifs en UAH, EUR, USD, BTC + Espace annonceur",
                                        ru = "Цены в UAH, EUR, USD, BTC + Кабинет рекламодателя"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = CoralPrimary
                            )
                        }
                    }
                }

                item(key = "menu_app_update_mode") {
                    val availableRelease = gitHubSyncState.availableUpdate
                    val dlStatus = gitHubSyncState.apkDownloadStatus
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (availableRelease != null) CoralPrimary.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("menu_sheet_auto_update_mode")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = PortalText.tr(
                                            language,
                                            uk = "🔄 Оновлення додатку: ${if (isAutoUpdateEnabled) "Авто" else "Вручну"}",
                                            de = "🔄 App-Updates: ${if (isAutoUpdateEnabled) "Auto" else "Manuell"}",
                                            en = "🔄 App Updates: ${if (isAutoUpdateEnabled) "Auto" else "Manual"}",
                                            he = "🔄 עדכוני אפליקציה: ${if (isAutoUpdateEnabled) "אוטומטי" else "ידני"}",
                                            fr = "🔄 Mises à jour : ${if (isAutoUpdateEnabled) "Auto" else "Manuel"}",
                                            ru = "🔄 Обновление приложения: ${if (isAutoUpdateEnabled) "Авто" else "Вручную"}"
                                        ),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    val statusSubtitle = when {
                                        gitHubSyncState.isSyncing -> PortalText.tr(
                                            language,
                                            uk = "Версія v${BuildConfig.VERSION_NAME} • Перевірка оновлень...",
                                            de = "Version v${BuildConfig.VERSION_NAME} • Suche nach Updates...",
                                            en = "Version v${BuildConfig.VERSION_NAME} • Checking for updates...",
                                            he = "גרסה v${BuildConfig.VERSION_NAME} • בודק עדכונים...",
                                            fr = "Version v${BuildConfig.VERSION_NAME} • Recherche...",
                                            ru = "Версия v${BuildConfig.VERSION_NAME} • Проверка обновлений..."
                                        )
                                        availableRelease != null -> PortalText.tr(
                                            language,
                                            uk = "Встановлено v${BuildConfig.VERSION_NAME} → Доступна v${availableRelease.versionName}",
                                            de = "Installiert v${BuildConfig.VERSION_NAME} → Neu v${availableRelease.versionName}",
                                            en = "Installed v${BuildConfig.VERSION_NAME} → New v${availableRelease.versionName}",
                                            he = "מותקנת v${BuildConfig.VERSION_NAME} → זמינה v${availableRelease.versionName}",
                                            fr = "Installée v${BuildConfig.VERSION_NAME} → Dispo v${availableRelease.versionName}",
                                            ru = "Установлена v${BuildConfig.VERSION_NAME} → Доступна v${availableRelease.versionName}"
                                        )
                                        gitHubSyncState.latestCheckedVersionName != null -> PortalText.tr(
                                            language,
                                            uk = "Версія v${BuildConfig.VERSION_NAME} • Встановлена остання",
                                            de = "Version v${BuildConfig.VERSION_NAME} • Aktuell",
                                            en = "Version v${BuildConfig.VERSION_NAME} • Up to date",
                                            he = "גרסה v${BuildConfig.VERSION_NAME} • עדכנית",
                                            fr = "Version v${BuildConfig.VERSION_NAME} • À jour",
                                            ru = "Версия v${BuildConfig.VERSION_NAME} • Установлена последняя"
                                        )
                                        else -> PortalText.tr(
                                            language,
                                            uk = "Версія v${BuildConfig.VERSION_NAME} (#${BuildConfig.VERSION_CODE})",
                                            de = "Version v${BuildConfig.VERSION_NAME} (#${BuildConfig.VERSION_CODE})",
                                            en = "Version v${BuildConfig.VERSION_NAME} (#${BuildConfig.VERSION_CODE})",
                                            he = "גרסה v${BuildConfig.VERSION_NAME} (#${BuildConfig.VERSION_CODE})",
                                            fr = "Version v${BuildConfig.VERSION_NAME} (#${BuildConfig.VERSION_CODE})",
                                            ru = "Версия v${BuildConfig.VERSION_NAME} (#${BuildConfig.VERSION_CODE})"
                                        )
                                    }
                                    Text(
                                        text = statusSubtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (availableRelease != null) CoralPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = isAutoUpdateEnabled,
                                    onCheckedChange = onToggleAutoUpdate,
                                    modifier = Modifier.testTag("menu_sheet_auto_update_switch")
                                )
                            }

                            if (availableRelease != null) {
                                val updateContext = LocalContext.current
                                if (dlStatus == ApkDownloadStatus.DOWNLOADING) {
                                    LinearProgressIndicator(
                                        progress = { gitHubSyncState.apkDownloadProgress.coerceIn(0, 100) / 100f },
                                        color = CoralPrimary,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                } else if (dlStatus == ApkDownloadStatus.INSTALLING) {
                                    LinearProgressIndicator(
                                        color = CoralPrimary,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                } else if (dlStatus == ApkDownloadStatus.SIGNATURE_MISMATCH) {
                                    Text(
                                        text = PortalText.tr(
                                            language,
                                            uk = "Інший підпис збірки: 1) завантажте APK, 2) видаліть стару версію та встановіть файл.",
                                            de = "Andere Signatur: 1) APK laden, 2) alte App entfernen und APK installieren.",
                                            en = "Different signing key: 1) download APK, 2) uninstall old app and install the file.",
                                            he = "חתימה שונה: 1) הורד APK, 2) הסר את הישנה והתקן.",
                                            fr = "Signature différente : 1) téléchargez l'APK, 2) désinstallez l'ancienne version.",
                                            ru = "Другая подпись сборки: 1) скачайте APK, 2) удалите старую версию и откройте файл."
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                    Button(
                                        onClick = { openExternalUrlSafely(updateContext, availableRelease.apkUrl) },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .minimumInteractiveComponentSize()
                                            .testTag("menu_sheet_download_mismatched_apk_button")
                                    ) {
                                        Text(
                                            text = PortalText.tr(language, "1. Завантажити APK v${availableRelease.versionName}", "1. APK v${availableRelease.versionName} laden", "1. Download APK v${availableRelease.versionName}", "1. הורד APK v${availableRelease.versionName}", "1. Télécharger APK v${availableRelease.versionName}", "1. Скачать APK v${availableRelease.versionName}"),
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { ApkAutoUpdater.openUninstallAppDialog(updateContext) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .minimumInteractiveComponentSize()
                                            .testTag("menu_sheet_uninstall_old_apk_button")
                                    ) {
                                        Text(
                                            text = PortalText.tr(language, "2. Видалити стару версію", "2. Alte Version entfernen", "2. Uninstall old version", "2. הסר גרסה ישנה", "2. Désinstaller l'ancienne", "2. Удалить старую версию")
                                        )
                                    }
                                } else {
                                    if (dlStatus == ApkDownloadStatus.FAILED) {
                                        Text(
                                            text = formatApkFailureMessage(language, gitHubSyncState.apkInstallFailureReason, gitHubSyncState.apkDownloadError),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                    Button(
                                        onClick = onInstallAppUpdate,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .minimumInteractiveComponentSize()
                                            .testTag("menu_sheet_install_update_button")
                                    ) {
                                        Icon(Icons.Rounded.SystemUpdate, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = when (dlStatus) {
                                                ApkDownloadStatus.NEEDS_INSTALL_PERMISSION -> PortalText.tr(language, "Дозволити та встановити v${availableRelease.versionName}", "Erlauben & v${availableRelease.versionName} installieren", "Allow & Install v${availableRelease.versionName}", "אשר והתקן v${availableRelease.versionName}", "Autoriser & Installer v${availableRelease.versionName}", "Разрешить и установить v${availableRelease.versionName}")
                                                ApkDownloadStatus.FAILED -> PortalText.tr(language, "Повторити v${availableRelease.versionName}", "v${availableRelease.versionName} wiederholen", "Retry v${availableRelease.versionName}", "נסה שוב v${availableRelease.versionName}", "Réessayer v${availableRelease.versionName}", "Повторить v${availableRelease.versionName}")
                                                else -> PortalText.tr(language, "Встановити v${availableRelease.versionName}", "v${availableRelease.versionName} installieren", "Install v${availableRelease.versionName}", "התקן v${availableRelease.versionName}", "Installer v${availableRelease.versionName}", "Установить v${availableRelease.versionName}")
                                            },
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            } else {
                                OutlinedButton(
                                    onClick = onCheckUpdatesNow,
                                    enabled = !gitHubSyncState.isSyncing,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .testTag("menu_sheet_check_updates_button")
                                ) {
                                    if (gitHubSyncState.isSyncing) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    } else {
                                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = PortalText.tr(
                                            language,
                                            uk = if (gitHubSyncState.isSyncing) "Перевірка..." else "Перевірити оновлення",
                                            de = if (gitHubSyncState.isSyncing) "Prüfe..." else "Nach Updates suchen",
                                            en = if (gitHubSyncState.isSyncing) "Checking..." else "Check for Updates",
                                            he = if (gitHubSyncState.isSyncing) "בודק..." else "בדוק עדכונים",
                                            fr = if (gitHubSyncState.isSyncing) "Vérification..." else "Vérifier les mises à jour",
                                            ru = if (gitHubSyncState.isSyncing) "Проверка..." else "Проверить обновления"
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                if (socialChannels.isNotEmpty()) {
                    item(key = "menu_messengers_reach") {
                        MessengersAndReachCard(
                            socialChannels = socialChannels,
                            language = language,
                            onShowMessage = onShowMessage
                        )
                    }
                }
            }
        }
    }
}
