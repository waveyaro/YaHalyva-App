package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.YarPrintSiteSync
import com.example.data.model.MenuIconKey
import com.example.data.model.MenuItemEntity
import com.example.data.model.PortalLanguage
import com.example.data.model.SocialChannelEntity
import com.example.ui.PortalText
import com.example.ui.components.DealMediaImage
import com.example.ui.components.SocialShareSection
import com.example.ui.components.SocialShareTarget
import com.example.ui.components.YaHalyavaWatermarkBadge
import com.example.ui.components.YarovoyStudioFooter
import com.example.ui.components.openExternalUrlSafely
import com.example.ui.components.shareToSocialTarget
import com.example.data.model.AdFeedConfig
import com.example.ui.components.AdMobBannerCard
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary

@Composable
fun MenuItemDetailScreen(
    menuItem: MenuItemEntity?,
    language: PortalLanguage,
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
    isPreview: Boolean = false,
    onEditFromPreview: (() -> Unit)? = null,
    onPublishFromPreview: (() -> Unit)? = null,
    socialChannels: List<SocialChannelEntity> = emptyList(),
    adFeedConfig: AdFeedConfig = AdFeedConfig()
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    if (menuItem == null) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = PortalText.tr(
                    language,
                    uk = "Матеріал меню не знайдено",
                    de = "Menü-Inhalt nicht gefunden",
                    en = "Menu content not found",
                    he = "תוכן התפריט לא נמצא",
                    fr = "Contenu introuvable",
                    ru = "Материал меню не найден"
                ),
                style = MaterialTheme.typography.titleMedium
            )
        }
        return
    }

    val resolvedUrl = menuItem.actionValue.trim().let { raw ->
        if (raw.contains("yarprint.pp.ua", ignoreCase = true)) {
            YarPrintSiteSync.localizedSiteUrl(language)
        } else {
            raw
        }
    }
    val hasValidWebsiteUrl = resolvedUrl.startsWith("http://", ignoreCase = true) ||
        resolvedUrl.startsWith("https://", ignoreCase = true)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
        ) {
            if (isPreview) {
                Surface(
                    color = AmberGold.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, AmberGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = PortalText.tr(
                                language,
                                uk = "Попередній перегляд перед публікацією",
                                de = "Vorschau vor Veröffentlichung",
                                en = "Pre-publish Preview",
                                he = "תצוגה מקדימה לפני פרסום",
                                fr = "Aperçu avant publication",
                                ru = "Предпросмотр перед публикацией"
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = if (menuItem.isPublished) EmeraldSecondary else CoralPrimary
                        ) {
                            Text(
                                text = if (menuItem.isPublished) "LIVE" else "DRAFT",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (menuItem.imageUri.isNotBlank()) {
                    item(key = "menu_hero_image") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(236.dp)
                        ) {
                            DealMediaImage(
                                imageUri = menuItem.imageUri,
                                contentDescription = menuItem.title,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            com.example.ui.components.YaHalyavaLogoWatermarkStamp(
                                size = 60.dp,
                                alpha = 0.94f,
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(10.dp)
                            )
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.55f),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(14.dp)
                            ) {
                                IconButton(
                                    onClick = onBack,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("menu_detail_back_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = stringResource(R.string.cd_back),
                                        tint = Color.White
                                    )
                                }
                            }
                            if (!isPreview) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.Black.copy(alpha = 0.55f),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(14.dp)
                                ) {
                                    IconButton(
                                        onClick = {
                                            shareToSocialTarget(
                                                context = context,
                                                clipboard = clipboard,
                                                target = SocialShareTarget.SYSTEM_CHOOSER,
                                                title = menuItem.title,
                                                summary = menuItem.subtitle.ifBlank { menuItem.bodyText.take(180) },
                                                url = resolvedUrl,
                                                language = language,
                                                onShowMessage = onShowMessage
                                            )
                                        },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("menu_detail_top_share_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Share,
                                            contentDescription = stringResource(R.string.cd_share_deal),
                                            tint = Color.White
                                        )
                                    }
                                }
                            }
                            YaHalyavaWatermarkBadge(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(12.dp)
                            )
                        }
                    }
                } else {
                    item(key = "menu_top_bar_no_image") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("menu_detail_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.cd_back)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = menuItem.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            if (!isPreview) {
                                IconButton(
                                    onClick = {
                                        shareToSocialTarget(
                                            context = context,
                                            clipboard = clipboard,
                                            target = SocialShareTarget.SYSTEM_CHOOSER,
                                            title = menuItem.title,
                                            summary = menuItem.subtitle.ifBlank { menuItem.bodyText.take(180) },
                                            url = resolvedUrl,
                                            language = language,
                                            onShowMessage = onShowMessage
                                        )
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("menu_detail_top_share_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Share,
                                        contentDescription = stringResource(R.string.cd_share_deal),
                                        tint = CoralPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "menu_title_section") {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            com.example.ui.components.CustomIconOrEmoji(
                                customIconUri = menuItem.customIconUri,
                                fallbackEmoji = MenuIconKey.fromName(menuItem.iconKey).emoji,
                                contentDescription = menuItem.title,
                                sizeDp = 32
                            )
                            Text(
                                text = menuItem.title,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        if (menuItem.subtitle.isNotBlank()) {
                            Text(
                                text = menuItem.subtitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = EmeraldSecondary
                            )
                        }
                    }
                }

                if (menuItem.bodyText.isNotBlank()) {
                    item(key = "menu_body_card") {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Text(
                                text = menuItem.bodyText,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }

                if (!isPreview) {
                    item(key = "menu_social_share") {
                        SocialShareSection(
                            title = menuItem.title,
                            summary = menuItem.subtitle.ifBlank { menuItem.bodyText.take(180) },
                            url = resolvedUrl,
                            language = language,
                            onShowMessage = onShowMessage,
                            modifier = Modifier.padding(horizontal = 16.dp),
                            socialChannels = socialChannels
                        )
                    }
                }

                if (hasValidWebsiteUrl) {
                    item(key = "menu_cta_button") {
                        Button(
                            onClick = {
                                val opened = openExternalUrlSafely(context, resolvedUrl)
                                if (!opened) {
                                    onShowMessage(
                                        PortalText.tr(
                                            language,
                                            uk = "Не вдалося відкрити сайт",
                                            de = "Link konnte nicht geöffnet werden",
                                            en = "Could not open link",
                                            he = "לא ניתן לפתוח את הקישור",
                                            fr = "Impossible d'ouvrir le lien",
                                            ru = "Не удалось открыть сайт"
                                        )
                                    )
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .height(54.dp)
                                .testTag("menu_open_website_button")
                        ) {
                            Text(
                                text = menuItem.ctaLabel.ifBlank {
                                    PortalText.tr(
                                        language,
                                        uk = "Перейти на сайт →",
                                        de = "Zur Website →",
                                        en = "Visit Website →",
                                        he = "מעבר לאתר ←",
                                        fr = "Visiter le site →",
                                        ru = "Перейти на сайт →"
                                    )
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                    }
                }

                if (!isPreview && adFeedConfig.googleAdsEnabled) {
                    item(key = "menu_detail_admob_banner") {
                        AdMobBannerCard(
                            language = language,
                            compact = false,
                            enabled = true,
                            testTagSuffix = "menu_info",
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )
                    }
                }

                item(key = "menu_detail_footer") {
                    YarovoyStudioFooter(language = language)
                }
            }

            if (isPreview && (onEditFromPreview != null || onPublishFromPreview != null)) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (onEditFromPreview != null) {
                            OutlinedButton(
                                onClick = onEditFromPreview,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("preview_back_to_edit_button")
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    PortalText.tr(
                                        language,
                                        uk = "Редагувати",
                                        de = "Bearbeiten",
                                        en = "Edit",
                                        he = "ערוך",
                                        fr = "Modifier",
                                        ru = "Редактировать"
                                    )
                                )
                            }
                        }
                        if (onPublishFromPreview != null) {
                            Button(
                                onClick = onPublishFromPreview,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("preview_publish_button")
                            ) {
                                Icon(Icons.Rounded.Public, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    PortalText.tr(
                                        language,
                                        uk = "Опублікувати",
                                        de = "Veröffentlichen",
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
    }
}
