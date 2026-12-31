package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AdPlacementEntity
import com.example.data.model.AdPlacementSlot
import com.example.data.model.DealBadge
import com.example.data.model.AdFeedConfig
import com.example.data.model.DealCategory
import com.example.data.model.DealEntity
import com.example.data.model.PortalLanguage
import com.example.data.model.SocialChannelEntity
import com.example.data.model.SponsoredPartnerRegion
import com.example.ui.DealAiHelperMode
import com.example.ui.DealAiHelperState
import com.example.ui.PortalText
import com.example.ui.localized
import com.example.ui.components.AdMobBannerCard
import com.example.ui.components.AdPlacementBlock
import com.example.ui.components.BadgePill
import com.example.ui.components.DealMediaImage
import com.example.ui.components.SocialShareSection
import com.example.ui.components.SocialShareTarget
import com.example.ui.components.SponsoredPartnerPill
import com.example.ui.components.YaHalyavaVerifiedMarkPill
import com.example.ui.components.YaHalyavaWatermarkBadge
import com.example.ui.components.YarovoyStudioFooter
import com.example.ui.components.openExternalUrlSafely
import com.example.ui.components.shareToSocialTarget
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DealDetailScreen(
    deal: DealEntity?,
    language: PortalLanguage,
    activeAds: List<AdPlacementEntity>,
    onBack: () -> Unit,
    onViewRecorded: (Long) -> Unit,
    onBookmarkToggle: (DealEntity) -> Unit,
    onAdClick: (AdPlacementEntity) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
    socialChannels: List<SocialChannelEntity> = emptyList(),
    dealAiHelperState: DealAiHelperState = DealAiHelperState.Idle,
    onRunDealAiHelper: (DealEntity, DealAiHelperMode) -> Unit = { _, _ -> },
    onResetDealAiHelper: () -> Unit = {},
    adFeedConfig: AdFeedConfig = AdFeedConfig()
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val bottomAds = activeAds.filter { it.slot == AdPlacementSlot.DETAIL_BOTTOM.name }

    LaunchedEffect(deal?.id) {
        if (deal != null) {
            onViewRecorded(deal.id)
        }
        onResetDealAiHelper()
    }

    if (deal == null) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = PortalText.tr(
                    language,
                    uk = "Акцію не знайдено",
                    de = "Aktion nicht gefunden",
                    en = "Deal not found",
                    he = "המבצע לא נמצא",
                    fr = "Offre introuvable",
                    ru = "Акция не найдена"
                ),
                style = MaterialTheme.typography.titleMedium
            )
        }
        return
    }

    val category = DealCategory.fromName(deal.category)
    val badge = DealBadge.fromName(deal.badge)
    val loc = deal.localized(language)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "hero_image") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                ) {
                    DealMediaImage(
                        imageUri = deal.imageUri,
                        contentDescription = loc.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.55f)
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("detail_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.cd_back),
                                    tint = Color.White
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.55f)
                            ) {
                                IconButton(
                                    onClick = { onBookmarkToggle(deal) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = if (deal.isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                        contentDescription = stringResource(R.string.cd_bookmark_deal),
                                        tint = if (deal.isBookmarked) CoralPrimary else Color.White
                                    )
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.55f)
                            ) {
                                IconButton(
                                    onClick = {
                                        shareToSocialTarget(
                                            context = context,
                                            clipboard = clipboard,
                                            target = SocialShareTarget.SYSTEM_CHOOSER,
                                            title = loc.title,
                                            summary = loc.summary,
                                            url = if (deal.isLinkApproved) deal.targetUrl else "",
                                            promoCode = deal.promoCode,
                                            language = language,
                                            onShowMessage = onShowMessage
                                        )
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("detail_top_share_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Share,
                                        contentDescription = stringResource(R.string.cd_share_deal),
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    }

                    val detailIsAidDeal = deal.category == com.example.data.model.DealCategory.HUMANITARIAN.name ||
                        deal.syncKey.startsWith("aid_news_", ignoreCase = true) ||
                        deal.syncKey.startsWith("to4ka_aid_", ignoreCase = true)
                    com.example.ui.components.YaHalyavaLogoWatermarkStamp(
                        size = 72.dp,
                        alpha = 0.98f,
                        logoResId = if (detailIsAidDeal) R.drawable.yadopoboga_logo else R.drawable.yahalyava_badge_wm,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(10.dp)
                    )

                    YaHalyavaWatermarkBadge(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                    )
                }
            }

            item(key = "meta_and_title") {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    val sponsoredRegion = SponsoredPartnerRegion.fromDeal(deal)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (sponsoredRegion != SponsoredPartnerRegion.NONE) {
                            SponsoredPartnerPill(
                                region = sponsoredRegion,
                                language = language,
                                modifier = Modifier.align(Alignment.CenterVertically)
                            )
                        }
                        if (badge != DealBadge.NONE) {
                            BadgePill(
                                badge = badge,
                                language = language,
                                modifier = Modifier.align(Alignment.CenterVertically)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        ) {
                            Text(
                                text = category.label(language),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = deal.brandName,
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldSecondary,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                        if (deal.syncKey.startsWith("promoter_") ||
                            deal.brandName.contains("YaHalyava", ignoreCase = true)
                        ) {
                            YaHalyavaVerifiedMarkPill(
                                language = language,
                                modifier = Modifier.align(Alignment.CenterVertically)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = loc.title,
                        style = MaterialTheme.typography.headlineMedium
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (loc.expiresAtLabel.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = CoralPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = loc.expiresAtLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Visibility,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "${deal.viewsCount} ${
                                    PortalText.tr(
                                        language,
                                        uk = "перегл.",
                                        de = "Aufrufe",
                                        en = "views",
                                        he = "צפיות",
                                        fr = "vues",
                                        ru = "просм."
                                    )
                                }",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (deal.promoCode.isNotBlank()) {
                item(key = "promo_code_box") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                clipboard.setText(AnnotatedString(deal.promoCode))
                                onShowMessage(
                                    PortalText.tr(
                                        language,
                                        uk = "Промокод скопійовано: ${deal.promoCode}",
                                        de = "Gutscheincode kopiert: ${deal.promoCode}",
                                        en = "Promo code copied: ${deal.promoCode}",
                                        he = "הקוד הועתק: ${deal.promoCode}",
                                        fr = "Code promo copié : ${deal.promoCode}",
                                        ru = "Промокод скопирован: ${deal.promoCode}"
                                    )
                                )
                            },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.5.dp, CoralPrimary.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "Секретний промокод",
                                        de = "Aktionscode / Gutschein",
                                        en = "Promo Code",
                                        he = "קוד קופון",
                                        fr = "Code promo",
                                        ru = "Промокод акции"
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = deal.promoCode,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = CoralPrimary
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(CoralPrimary)
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "Копіювати",
                                        de = "Kopieren",
                                        en = "Copy",
                                        he = "העתק",
                                        fr = "Copier",
                                        ru = "Копировать"
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            item(key = "description_card") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = loc.summary,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = PortalText.tr(
                                language,
                                uk = "Як забрати свою шару",
                                de = "Details & Teilnahme",
                                en = "How to claim & details",
                                he = "פרטים והשתתפות",
                                fr = "Détails et participation",
                                ru = "Условия и участие"
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = loc.description,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item(key = "deal_ai_helper_card") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                    border = BorderStroke(1.dp, EmeraldSecondary.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = EmeraldSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = PortalText.tr(
                                    language,
                                    uk = "ІІ-помічник по цій акції (безкоштовно)",
                                    de = "KI-Helfer zu diesem Deal (kostenlos)",
                                    en = "Free AI Deal Assistant",
                                    he = "עוזר AI למבצע (חינם)",
                                    fr = "Assistant IA gratuit pour cette offre",
                                    ru = "ИИ-помощник по этой акции (бесплатно)"
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = EmeraldSecondary
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onRunDealAiHelper(deal, DealAiHelperMode.CATCH_AND_TIPS) },
                                enabled = dealAiHelperState !is DealAiHelperState.Loading,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("deal_ai_check_catch_btn")
                            ) {
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "🔍 Перевірити підвох",
                                        de = "🔍 Haken prüfen",
                                        en = "🔍 Check catch",
                                        he = "🔍 בדוק תנאים",
                                        fr = "🔍 Vérifier piège",
                                        ru = "🔍 Проверить подвох"
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1
                                )
                            }
                            OutlinedButton(
                                onClick = { onRunDealAiHelper(deal, DealAiHelperMode.FUNNY_SHARE_POST) },
                                enabled = dealAiHelperState !is DealAiHelperState.Loading,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("deal_ai_funny_post_btn")
                            ) {
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "😂 Пост з гумором",
                                        de = "😂 Lustiger Post",
                                        en = "😂 Funny post",
                                        he = "😂 פוסט מצחיק",
                                        fr = "😂 Post drôle",
                                        ru = "😂 Весёлый пост"
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1
                                )
                            }
                        }

                        when (dealAiHelperState) {
                            DealAiHelperState.Idle -> Unit
                            DealAiHelperState.Loading -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = EmeraldSecondary
                                    )
                                    Text(
                                        text = PortalText.tr(language, "ІІ аналізує акцію...", "KI prüft...", "AI is analyzing...", "AI מנתח...", "IA analyse...", "ИИ анализирует акцию..."),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                            is DealAiHelperState.Error -> {
                                Text(
                                    text = dealAiHelperState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            is DealAiHelperState.Success -> {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = dealAiHelperState.text,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        OutlinedButton(
                                            onClick = {
                                                clipboard.setText(AnnotatedString(dealAiHelperState.text))
                                                onShowMessage(
                                                    PortalText.tr(
                                                        language,
                                                        uk = "Текст від ІІ скопійовано!",
                                                        de = "KI-Text kopiert!",
                                                        en = "AI text copied!",
                                                        he = "הטקסט הועתק!",
                                                        fr = "Texte IA copié !",
                                                        ru = "Текст от ИИ скопирован!"
                                                    )
                                                )
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.testTag("copy_deal_ai_result_btn")
                                        ) {
                                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(PortalText.tr(language, "Копіювати", "Kopieren", "Copy", "העתק", "Copier", "Копировать"))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "deal_freshness_vote") {
                com.example.ui.components.DealFreshnessVoteRow(
                    dealKey = deal.syncKey.ifBlank { deal.id.toString() },
                    dealTitle = loc.title,
                    onShowMessage = onShowMessage,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            item(key = "deal_social_share") {
                SocialShareSection(
                    title = loc.title,
                    summary = loc.summary.ifBlank { loc.description.take(180) },
                    url = if (deal.isLinkApproved) deal.targetUrl else "",
                    promoCode = deal.promoCode,
                    language = language,
                    onShowMessage = onShowMessage,
                    modifier = Modifier.padding(horizontal = 16.dp),
                    socialChannels = socialChannels
                )
            }

            if (deal.targetUrl.isNotBlank()) {
                item(key = "cta_button") {
                    if (deal.isLinkApproved) {
                        Button(
                            onClick = {
                                val opened = openExternalUrlSafely(context, deal.targetUrl)
                                if (!opened) {
                                    onShowMessage(
                                        PortalText.tr(
                                            language,
                                            uk = "Некоректне посилання",
                                            de = "Ungültiger Link",
                                            en = "Invalid link",
                                            he = "קישור לא תקין",
                                            fr = "Lien invalide",
                                            ru = "Некорректная ссылка"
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
                                .testTag("open_deal_link_button")
                        ) {
                            Text(
                                text = PortalText.tr(
                                    language,
                                    uk = "Забрати шару зараз!",
                                    de = "Zur Aktion & Mitmachen",
                                    en = "Claim Offer Now",
                                    he = "למבצע ולהשתתפות",
                                    fr = "Profiter de l'offre",
                                    ru = "Перейти к акции"
                                ),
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
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Button(
                                onClick = {},
                                enabled = false,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("open_deal_link_locked")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "Посилання на перевірці",
                                        de = "Link wird geprüft",
                                        en = "Link under review",
                                        he = "הקישור בבדיקה",
                                        fr = "Lien en vérification",
                                        ru = "Ссылка на проверке"
                                    ),
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            Text(
                                text = PortalText.tr(
                                    language,
                                    uk = "Акція вже доступна для перегляду. Перехід за посиланням відкриється після перевірки адміністратором.",
                                    de = "Der Deal ist lesbar. Der externe Link wird nach Prüfung durch den Admin freigeschaltet.",
                                    en = "You can read the offer now. External link opens after admin approval.",
                                    he = "המבצע זמין לצפייה. המעבר לקישור ייפתח לאחר אישור המנהל.",
                                    fr = "L'offre est consultable. Le lien s'ouvrira après validation par l'administrateur.",
                                    ru = "Акция уже доступна для просмотра. Переход по ссылке откроется после проверки администратором."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (bottomAds.isNotEmpty()) {
                items(bottomAds, key = { "detail_ad_${it.id}" }) { ad ->
                    AdPlacementBlock(
                        ad = ad,
                        language = language,
                        onAdClicked = onAdClick,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            if (adFeedConfig.googleAdsEnabled) {
                item(key = "detail_admob_banner") {
                    AdMobBannerCard(
                        language = language,
                        compact = false,
                        enabled = true,
                        testTagSuffix = "detail",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
            }

            item(key = "detail_footer") {
                YarovoyStudioFooter(language = language)
            }
        }
    }
}
