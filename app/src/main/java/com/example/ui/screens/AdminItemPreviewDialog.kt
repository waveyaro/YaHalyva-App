package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.ActiveHolidayState
import com.example.data.model.AdCurrency
import com.example.data.model.AdDurationUnit
import com.example.data.model.AdPlacementEntity
import com.example.data.model.AdPlacementSlot
import com.example.data.model.AdPricingPlanEntity
import com.example.data.model.AdType
import com.example.data.model.AdvertiserEntity
import com.example.data.model.CategoryButtonEntity
import com.example.data.model.DealCategory
import com.example.data.model.DealEntity
import com.example.data.model.GiveawayEntity
import com.example.data.model.GiveawayEntryEntity
import com.example.data.model.HolidayEntity
import com.example.data.model.PortalLanguage
import com.example.data.model.SocialChannelEntity
import com.example.data.model.SocialChannelType
import com.example.data.model.SocialPlatformKey
import com.example.data.model.UserAccountEntity
import com.example.data.model.UserSubmissionEntity
import com.example.ui.PortalText
import com.example.ui.components.AdPlacementBlock
import com.example.ui.components.CustomIconOrEmoji
import com.example.ui.components.HolidayCelebrationBanner
import com.example.ui.components.formatAdRemainingLabel
import com.example.ui.components.openExternalUrlSafely
import com.example.ui.components.socialPlatformStyle
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary

sealed interface AdminPreviewTarget {
    data class Deal(val item: DealEntity) : AdminPreviewTarget
    data class Ad(val item: AdPlacementEntity) : AdminPreviewTarget
    data class PricingPlan(val item: AdPricingPlanEntity) : AdminPreviewTarget
    data class CategoryButton(val item: CategoryButtonEntity) : AdminPreviewTarget
    data class SocialChannel(val item: SocialChannelEntity) : AdminPreviewTarget
    data class Holiday(val item: HolidayEntity) : AdminPreviewTarget
    data class User(val item: UserAccountEntity) : AdminPreviewTarget
    data class Advertiser(val item: AdvertiserEntity) : AdminPreviewTarget
    data class Submission(val item: UserSubmissionEntity) : AdminPreviewTarget
    data class Giveaway(val item: GiveawayEntity, val entries: List<GiveawayEntryEntity>) : AdminPreviewTarget
}

fun adminPreviewLabel(language: PortalLanguage): String = PortalText.tr(
    language,
    uk = "Переглянути",
    de = "Ansehen",
    en = "View",
    he = "הצג",
    fr = "Voir",
    ru = "Посмотреть"
)

@Composable
fun AdminRowActionBar(
    language: PortalLanguage,
    onPreview: () -> Unit,
    onEdit: () -> Unit,
    onDelete: (() -> Unit)?,
    previewTestTag: String,
    editTestTag: String? = null,
    deleteTestTag: String? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(modifier = Modifier.weight(1f)) {
            OutlinedButton(
                onClick = onPreview,
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                border = BorderStroke(1.dp, EmeraldSecondary.copy(alpha = 0.65f)),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag(previewTestTag)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Visibility,
                    contentDescription = stringResource(R.string.cd_preview_item),
                    tint = EmeraldSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = adminPreviewLabel(language),
                    style = MaterialTheme.typography.labelLarge,
                    color = EmeraldSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        IconButton(
            onClick = onEdit,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .then(if (editTestTag != null) Modifier.testTag(editTestTag) else Modifier)
        ) {
            Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = stringResource(R.string.cd_edit_item)
            )
        }
        if (onDelete != null) {
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .then(if (deleteTestTag != null) Modifier.testTag(deleteTestTag) else Modifier)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = stringResource(R.string.cd_delete_item),
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun AdminItemPreviewDialog(
    target: AdminPreviewTarget,
    language: PortalLanguage,
    allDeals: List<DealEntity> = emptyList(),
    activeAds: List<AdPlacementEntity> = emptyList(),
    socialChannels: List<SocialChannelEntity> = emptyList(),
    onDismiss: () -> Unit,
    onEdit: (() -> Unit)? = null,
    onPrimaryAction: (() -> Unit)? = null,
    primaryActionLabel: String? = null,
    onShowMessage: (String) -> Unit
) {
    when (target) {
        is AdminPreviewTarget.Deal -> {
            val deal = target.item
            AdminFullScreenDealPreviewDialog(
                deal = deal,
                language = language,
                subtitle = "${DealCategory.fromName(deal.category).label(language)} • ${deal.brandName}",
                statusLabel = if (deal.isPublished) "Live" else "Draft",
                isStatusPositive = deal.isPublished,
                activeAds = activeAds,
                socialChannels = socialChannels,
                onDismiss = onDismiss,
                onEdit = onEdit,
                primaryActionLabel = if (!deal.isPublished) {
                    primaryActionLabel ?: PortalText.tr(language, "Опублікувати", "Veröffentlichen", "Publish", "פרסם", "Publier", "Опубликовать")
                } else {
                    null
                },
                onPrimaryAction = if (!deal.isPublished) onPrimaryAction else null,
                onShowMessage = onShowMessage,
                testTag = "admin_preview_dialog_deal"
            )
        }

        is AdminPreviewTarget.Ad -> {
            val ad = target.item
            AdminPreviewShellDialog(
                title = ad.title,
                subtitle = AdType.fromName(ad.adType).label(language),
                statusLabel = if (ad.isActive) "Live" else PortalText.tr(language, "Вимкнено", "Aus", "Off", "כבוי", "Désactivé", "Выкл."),
                isStatusPositive = ad.isActive,
                language = language,
                onDismiss = onDismiss,
                onEdit = onEdit,
                primaryActionLabel = if (!ad.isActive) primaryActionLabel else null,
                onPrimaryAction = if (!ad.isActive) onPrimaryAction else null,
                testTag = "admin_preview_dialog_ad"
            ) {
                AdPreviewContent(ad = ad, language = language, onShowMessage = onShowMessage)
            }
        }

        is AdminPreviewTarget.PricingPlan -> {
            val plan = target.item
            AdminPreviewShellDialog(
                title = plan.title,
                subtitle = AdPlacementSlot.fromName(plan.slot).label(language),
                statusLabel = if (plan.isActive) PortalText.tr(language, "Активний", "Aktiv", "Active", "פעיל", "Actif", "Активен")
                else PortalText.tr(language, "Приховано", "Aus", "Hidden", "מוסתר", "Masqué", "Скрыт"),
                isStatusPositive = plan.isActive,
                language = language,
                onDismiss = onDismiss,
                onEdit = onEdit,
                primaryActionLabel = if (!plan.isActive) primaryActionLabel else null,
                onPrimaryAction = if (!plan.isActive) onPrimaryAction else null,
                testTag = "admin_preview_dialog_plan"
            ) {
                PricingPlanPreviewContent(plan = plan, language = language)
            }
        }

        is AdminPreviewTarget.CategoryButton -> {
            val btn = target.item
            AdminPreviewShellDialog(
                title = btn.displayLabel(language),
                subtitle = btn.categoryKey,
                statusLabel = if (btn.isVisible) PortalText.tr(language, "Видима", "Sichtbar", "Visible", "גלוי", "Visible", "Видна")
                else PortalText.tr(language, "Прихована", "Versteckt", "Hidden", "מוסתר", "Masqué", "Скрыта"),
                isStatusPositive = btn.isVisible,
                language = language,
                onDismiss = onDismiss,
                onEdit = onEdit,
                primaryActionLabel = if (!btn.isVisible) primaryActionLabel else null,
                onPrimaryAction = if (!btn.isVisible) onPrimaryAction else null,
                testTag = "admin_preview_dialog_category"
            ) {
                CategoryButtonPreviewContent(button = btn, allDeals = allDeals, language = language)
            }
        }

        is AdminPreviewTarget.SocialChannel -> {
            val ch = target.item
            AdminPreviewShellDialog(
                title = ch.title,
                subtitle = SocialPlatformKey.fromName(ch.platformKey).displayName,
                statusLabel = if (ch.isVisible) PortalText.tr(language, "Видимий", "Sichtbar", "Visible", "גלוי", "Visible", "Виден")
                else PortalText.tr(language, "Прихований", "Versteckt", "Hidden", "מוסתר", "Masqué", "Скрыт"),
                isStatusPositive = ch.isVisible,
                language = language,
                onDismiss = onDismiss,
                onEdit = onEdit,
                primaryActionLabel = if (!ch.isVisible) primaryActionLabel else null,
                onPrimaryAction = if (!ch.isVisible) onPrimaryAction else null,
                testTag = "admin_preview_dialog_social"
            ) {
                SocialChannelPreviewContent(channel = ch, language = language, onShowMessage = onShowMessage)
            }
        }

        is AdminPreviewTarget.Holiday -> {
            val holiday = target.item
            AdminPreviewShellDialog(
                title = holiday.displayTitle(language),
                subtitle = holiday.dateRangeLabel(),
                statusLabel = if (holiday.isEnabled) PortalText.tr(language, "Увімкнено", "Aktiv", "Enabled", "פעיל", "Activé", "Включено")
                else PortalText.tr(language, "Вимкнено", "Aus", "Disabled", "כבוי", "Désactivé", "Выключено"),
                isStatusPositive = holiday.isEnabled,
                language = language,
                onDismiss = onDismiss,
                onEdit = onEdit,
                primaryActionLabel = if (!holiday.isEnabled) primaryActionLabel else null,
                onPrimaryAction = if (!holiday.isEnabled) onPrimaryAction else null,
                testTag = "admin_preview_dialog_holiday"
            ) {
                HolidayPreviewContent(holiday = holiday, language = language)
            }
        }

        is AdminPreviewTarget.User,
        is AdminPreviewTarget.Advertiser,
        is AdminPreviewTarget.Submission,
        is AdminPreviewTarget.Giveaway -> {
            AdminCommunityPreviewDialog(
                target = target,
                language = language,
                onDismiss = onDismiss,
                onEdit = onEdit,
                primaryActionLabel = primaryActionLabel,
                onPrimaryAction = onPrimaryAction,
                onShowMessage = onShowMessage
            )
        }
    }
}

@Composable
internal fun AdminFullScreenDealPreviewDialog(
    deal: DealEntity,
    language: PortalLanguage,
    subtitle: String,
    statusLabel: String,
    isStatusPositive: Boolean,
    activeAds: List<AdPlacementEntity>,
    socialChannels: List<SocialChannelEntity>,
    onDismiss: () -> Unit,
    onEdit: (() -> Unit)?,
    primaryActionLabel: String?,
    onPrimaryAction: (() -> Unit)?,
    onShowMessage: (String) -> Unit,
    testTag: String
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 14.dp)
                .testTag(testTag),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                AdminPreviewHeaderBar(
                    title = PortalText.tr(language, "Режим перегляду", "Vorschau-Modus", "Preview Mode", "מצב תצוגה מקדימה", "Mode aperçu", "Режим предпросмотра"),
                    subtitle = subtitle,
                    statusLabel = statusLabel,
                    isStatusPositive = isStatusPositive,
                    language = language,
                    onDismiss = onDismiss
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                Box(modifier = Modifier.weight(1f)) {
                    DealDetailScreen(
                        deal = deal,
                        language = language,
                        activeAds = activeAds,
                        onBack = onDismiss,
                        onViewRecorded = {},
                        onBookmarkToggle = {},
                        onAdClick = {},
                        onShowMessage = onShowMessage,
                        socialChannels = socialChannels
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                AdminPreviewFooterBar(
                    language = language,
                    onEdit = onEdit,
                    primaryActionLabel = primaryActionLabel,
                    onPrimaryAction = onPrimaryAction,
                    onDismiss = onDismiss
                )
            }
        }
    }
}

@Composable
internal fun AdminPreviewShellDialog(
    title: String,
    subtitle: String,
    statusLabel: String,
    isStatusPositive: Boolean,
    language: PortalLanguage,
    onDismiss: () -> Unit,
    onEdit: (() -> Unit)?,
    primaryActionLabel: String?,
    onPrimaryAction: (() -> Unit)?,
    testTag: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 580.dp)
                .fillMaxHeight(0.88f)
                .testTag(testTag),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                AdminPreviewHeaderBar(
                    title = title,
                    subtitle = subtitle,
                    statusLabel = statusLabel,
                    isStatusPositive = isStatusPositive,
                    language = language,
                    onDismiss = onDismiss
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    content = content
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                AdminPreviewFooterBar(
                    language = language,
                    onEdit = onEdit,
                    primaryActionLabel = primaryActionLabel,
                    onPrimaryAction = onPrimaryAction,
                    onDismiss = onDismiss
                )
            }
        }
    }
}

@Composable
private fun AdminPreviewHeaderBar(
    title: String,
    subtitle: String,
    statusLabel: String,
    isStatusPositive: Boolean,
    language: PortalLanguage,
    onDismiss: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Visibility,
            contentDescription = null,
            tint = EmeraldSecondary,
            modifier = Modifier.size(22.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        val pillColor = if (isStatusPositive) EmeraldSecondary else CoralPrimary
        Surface(
            shape = RoundedCornerShape(99.dp),
            color = pillColor.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, pillColor)
        ) {
            Text(
                text = statusLabel,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = pillColor,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
        IconButton(
            onClick = onDismiss,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("admin_preview_close_icon")
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = PortalText.tr(language, "Закрити", "Schließen", "Close", "סגור", "Fermer", "Закрыть")
            )
        }
    }
}

@Composable
private fun AdminPreviewFooterBar(
    language: PortalLanguage,
    onEdit: (() -> Unit)?,
    primaryActionLabel: String?,
    onPrimaryAction: (() -> Unit)?,
    onDismiss: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onPrimaryAction != null && !primaryActionLabel.isNullOrBlank()) {
            Button(
                onClick = onPrimaryAction,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("admin_preview_primary_action")
            ) {
                Text(text = primaryActionLabel, color = MaterialTheme.colorScheme.onSecondary)
            }
        }
        if (onEdit != null) {
            Button(
                onClick = onEdit,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("admin_preview_edit_button")
            ) {
                Icon(Icons.Rounded.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = PortalText.tr(language, "Редагувати", "Bearbeiten", "Edit", "ערוך", "Modifier", "Редактировать"),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
        OutlinedButton(
            onClick = onDismiss,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("admin_preview_close_button")
        ) {
            Text(PortalText.tr(language, "Закрити", "Schließen", "Close", "סגור", "Fermer", "Закрыть"))
        }
    }
}

@Composable
internal fun AdminPreviewMetaCard(
    rows: List<Pair<String, String>>
) {
    val visibleRows = rows.filter { it.second.isNotBlank() }
    if (visibleRows.isEmpty()) return
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            visibleRows.forEachIndexed { index, (label, value) ->
                if (index > 0) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = value,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun AdPreviewContent(
    ad: AdPlacementEntity,
    language: PortalLanguage,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val now = remember(ad.id, ad.expiresAtMillis) { System.currentTimeMillis() }
    val timerLabel = formatAdRemainingLabel(ad.expiresAtMillis, now, language)

    Text(
        text = PortalText.tr(language, "Як бачить користувач:", "Nutzer-Ansicht:", "User view:", "תצוגת משתמש:", "Aperçu utilisateur :", "Как видит пользователь:"),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold
    )
    AdPlacementBlock(
        ad = ad,
        language = language,
        onAdClicked = {
            if (ad.targetUrl.isBlank()) {
                onShowMessage(PortalText.tr(language, "Посилання не вказано", "Kein Link", "No URL set", "אין קישור", "Aucun lien", "Ссылка не указана"))
            }
        }
    )
    AdminPreviewMetaCard(
        listOf(
            PortalText.tr(language, "Тип", "Typ", "Type", "סוג", "Type", "Тип") to AdType.fromName(ad.adType).label(language),
            PortalText.tr(language, "Місце показу", "Platzierung", "Slot", "מיקום", "Emplacement", "Место показа") to AdPlacementSlot.fromName(ad.slot).label(language),
            PortalText.tr(language, "Таймер", "Timer", "Timer", "טיימר", "Durée", "Таймер") to timerLabel,
            PortalText.tr(language, "Висота", "Höhe", "Height", "גובה", "Hauteur", "Высота") to "${ad.heightDp} dp",
            PortalText.tr(language, "Кліки", "Klicks", "Clicks", "לחיצות", "Clics", "Клики") to ad.clicksCount.toString(),
            PortalText.tr(language, "Посилання", "Ziel-URL", "Target URL", "קישור יעד", "Lien", "Ссылка") to ad.targetUrl
        )
    )
    if (ad.targetUrl.isNotBlank()) {
        OutlinedButton(
            onClick = {
                if (!openExternalUrlSafely(context, ad.targetUrl)) {
                    onShowMessage(PortalText.tr(language, "Не вдалося відкрити посилання", "Link konnte nicht geöffnet werden", "Could not open link", "לא ניתן לפתוח קישור", "Impossible d'ouvrir le lien", "Не удалось открыть ссылку"))
                }
            },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("admin_preview_open_ad_url")
        ) {
            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(PortalText.tr(language, "Відкрити посилання", "Link öffnen", "Open link", "פתח קישור", "Ouvrir le lien", "Открыть ссылку"))
        }
    }
    if (ad.adType == AdType.HTML_CODE.name && ad.htmlCode.isNotBlank()) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = ad.htmlCode,
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                modifier = Modifier.padding(10.dp)
            )
        }
    }
}

@Composable
private fun PricingPlanPreviewContent(
    plan: AdPricingPlanEntity,
    language: PortalLanguage
) {
    val unit = AdDurationUnit.fromName(plan.durationUnit)
    val durationText = if (unit == AdDurationUnit.UNLIMITED) {
        unit.label(language)
    } else {
        "${plan.durationValue} ${unit.label(language)}"
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, EmeraldSecondary.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = plan.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold
            )
            if (plan.description.isNotBlank()) {
                Text(text = plan.description, style = MaterialTheme.typography.bodyMedium)
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AdCurrency.entries.forEach { currency ->
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, EmeraldSecondary)
                    ) {
                        Text(
                            text = plan.formattedPrice(currency),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }

    AdminPreviewMetaCard(
        listOf(
            PortalText.tr(language, "Місце показу", "Platzierung", "Slot", "מיקום", "Emplacement", "Место показа") to AdPlacementSlot.fromName(plan.slot).label(language),
            PortalText.tr(language, "Тривалість", "Dauer", "Duration", "משך", "Durée", "Длительность") to durationText,
            PortalText.tr(language, "Порядок сортування", "Sortierung", "Sort order", "סדר מיון", "Ordre", "Порядок сортировки") to plan.sortOrder.toString()
        )
    )
}

@Composable
private fun CategoryButtonPreviewContent(
    button: CategoryButtonEntity,
    allDeals: List<DealEntity>,
    language: PortalLanguage
) {
    val matchingDeals = remember(button, allDeals) {
        val isBuiltInCategory = DealCategory.entries.any { it.name == button.categoryKey }
        val kw = button.filterKeyword.ifBlank { button.customLabel }.trim()
        allDeals.filter { deal ->
            when {
                button.categoryKey == DealCategory.ALL.name -> true
                isBuiltInCategory -> deal.category == button.categoryKey
                else -> kw.isEmpty() ||
                    deal.title.contains(kw, ignoreCase = true) ||
                    deal.summary.contains(kw, ignoreCase = true) ||
                    deal.description.contains(kw, ignoreCase = true) ||
                    deal.brandName.contains(kw, ignoreCase = true) ||
                    deal.promoCode.contains(kw, ignoreCase = true)
            }
        }
    }
    val publishedCount = remember(matchingDeals) { matchingDeals.count { it.isPublished } }

    Text(
        text = PortalText.tr(language, "Вигляд кнопки у стрічці:", "Button-Vorschau:", "Button preview:", "תצוגת כפתור:", "Aperçu du bouton :", "Как выглядит кнопка в ленте:"),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold
    )
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf(false, true).forEach { isSelected ->
            FilterChip(
                selected = isSelected,
                onClick = {},
                leadingIcon = if (button.customIconUri.isNotBlank()) {
                    {
                        CustomIconOrEmoji(
                            customIconUri = button.customIconUri,
                            fallbackEmoji = "",
                            contentDescription = button.displayLabel(language),
                            sizeDp = 18
                        )
                    }
                } else {
                    null
                },
                label = { Text(button.displayLabel(language)) }
            )
        }
    }

    AdminPreviewMetaCard(
        listOf(
            PortalText.tr(language, "Ключ категорії", "Schlüssel", "Category key", "מפתח קטגוריה", "Clé", "Ключ категории") to button.categoryKey,
            PortalText.tr(language, "Тип", "Typ", "Type", "סוג", "Type", "Тип") to if (button.isBuiltIn) {
                PortalText.tr(language, "Вбудована", "Standard", "Built-in", "מובנה", "Intégré", "Встроенная")
            } else {
                PortalText.tr(language, "Власна кнопка", "Eigener Button", "Custom button", "כפתור מותאם", "Personnalisé", "Своя кнопка")
            },
            PortalText.tr(language, "Ключове слово фільтра", "Filterwort", "Filter keyword", "מילת סינון", "Mot-clé", "Ключевое слово фильтра") to button.filterKeyword.ifBlank { "—" },
            PortalText.tr(language, "Знайдено акцій", "Passende Deals", "Matching deals", "מבצעים מתאימים", "Offres correspondantes", "Найдено акций") to "$publishedCount Live / ${matchingDeals.size} " + PortalText.tr(language, "всього", "gesamt", "total", "סה\"כ", "total", "всего"),
            PortalText.tr(language, "Порядок сортування", "Sortierung", "Sort order", "סדר מיון", "Ordre", "Порядок сортировки") to button.sortOrder.toString()
        )
    )

    if (matchingDeals.isNotEmpty()) {
        Text(
            text = PortalText.tr(language, "Приклади акцій:", "Beispiele:", "Sample deals:", "דוגמאות למבצעים:", "Exemples :", "Примеры акций:"),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        matchingDeals.take(3).forEach { deal ->
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "• ${deal.title}",
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun SocialChannelPreviewContent(
    channel: SocialChannelEntity,
    language: PortalLanguage,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val platform = SocialPlatformKey.fromName(channel.platformKey)
    val type = SocialChannelType.fromName(channel.channelType)
    val (accentColor, icon) = socialPlatformStyle(platform)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = accentColor.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (channel.customIconUri.isNotBlank()) {
                CustomIconOrEmoji(
                    customIconUri = channel.customIconUri,
                    fallbackEmoji = "",
                    contentDescription = channel.title,
                    sizeDp = 36
                )
            } else {
                Icon(imageVector = icon, contentDescription = channel.title, tint = accentColor, modifier = Modifier.size(32.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = channel.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                if (channel.subtitle.isNotBlank()) {
                    Text(text = channel.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }

    AdminPreviewMetaCard(
        listOf(
            PortalText.tr(language, "Платформа", "Plattform", "Platform", "פלטפורמה", "Plateforme", "Платформа") to platform.displayName,
            PortalText.tr(language, "Тип каналу", "Kanaltyp", "Channel type", "סוג ערוץ", "Type de canal", "Тип канала") to type.label(language),
            PortalText.tr(language, "Тільки дзвінки", "Nur Anrufe", "Calls only", "שיחות בלבד", "Appels uniquement", "Только звонки") to if (channel.callsOnly) {
                PortalText.tr(language, "Так", "Ja", "Yes", "כן", "Oui", "Да")
            } else {
                PortalText.tr(language, "Ні", "Nein", "No", "לא", "Non", "Нет")
            },
            PortalText.tr(language, "Посилання", "Link", "URL", "קישור", "Lien", "Ссылка") to channel.url,
            PortalText.tr(language, "Порядок сортування", "Sortierung", "Sort order", "סדר מיון", "Ordre", "Порядок сортировки") to channel.sortOrder.toString()
        )
    )

    if (channel.url.isNotBlank()) {
        OutlinedButton(
            onClick = {
                if (!openExternalUrlSafely(context, channel.url)) {
                    onShowMessage(PortalText.tr(language, "Не вдалося відкрити посилання", "Link konnte nicht geöffnet werden", "Could not open link", "לא ניתן לפתוח קישור", "Impossible d'ouvrir le lien", "Не удалось открыть ссылку"))
                }
            },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("admin_preview_open_social_url")
        ) {
            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(PortalText.tr(language, "Відкрити посилання", "Link öffnen", "Open link", "פתח קישור", "Ouvrir le lien", "Открыть ссылку"))
        }
    }
}

@Composable
private fun HolidayPreviewContent(
    holiday: HolidayEntity,
    language: PortalLanguage
) {
    val activeState = remember(holiday, language) { ActiveHolidayState.fromEntity(holiday, language) }
    Text(
        text = PortalText.tr(language, "Вигляд банера на головній:", "Banner-Vorschau:", "Banner preview:", "תצוגת באנר:", "Aperçu de la bannière :", "Как выглядит баннер на главной:"),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold
    )
    HolidayCelebrationBanner(
        holiday = activeState,
        language = language,
        isAutoMode = true
    )
    AdminPreviewMetaCard(
        listOf(
            PortalText.tr(language, "Період дат", "Zeitraum", "Date range", "טווח תאריכים", "Dates", "Период дат") to holiday.dateRangeLabel(),
            PortalText.tr(language, "Стиль оформлення", "Design-Preset", "Style theme", "ערכת עיצוב", "Thème", "Стиль оформления") to holiday.resolvedStyleTheme().title(language),
            PortalText.tr(language, "Тип", "Typ", "Type", "סוג", "Type", "Тип") to if (holiday.isBuiltIn) {
                PortalText.tr(language, "Вбудоване свято", "Standard-Fest", "Built-in holiday", "חג מובנה", "Fête intégrée", "Встроенный праздник")
            } else {
                PortalText.tr(language, "Власне свято", "Eigenes Fest", "Custom holiday", "חג מותאם", "Fête personnalisée", "Свой праздник")
            },
            PortalText.tr(language, "Код", "Code", "Code", "קוד", "Code", "Код") to holiday.code,
            PortalText.tr(language, "Порядок сортування", "Sortierung", "Sort order", "סדר מיון", "Ordre", "Порядок сортировки") to holiday.sortOrder.toString()
        )
    )
}
