package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DealBadge
import com.example.data.model.DealCategory
import com.example.data.model.DealEntity
import com.example.data.model.PortalLanguage
import com.example.data.model.SponsoredPartnerRegion
import com.example.ui.PortalText
import com.example.ui.localized
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary

@Composable
fun HeroSpotlightCard(
    deal: DealEntity,
    language: PortalLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sponsoredRegion = SponsoredPartnerRegion.fromDeal(deal)
    if (sponsoredRegion != SponsoredPartnerRegion.NONE) {
        FeaturedSponsoredHeroCard(
            deal = deal,
            region = sponsoredRegion,
            language = language,
            onClick = onClick,
            modifier = modifier
        )
        return
    }
    val category = DealCategory.fromName(deal.category)
    val badge = DealBadge.fromName(deal.badge)
    val loc = deal.localized(language)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(216.dp)
            .clip(RoundedCornerShape(22.dp))
            .adaptiveFocusHighlight(cornerRadius = 22.dp)
            .clickable(onClick = onClick)
            .testTag("hero_deal_card_${deal.id}"),
        shape = RoundedCornerShape(22.dp),
        tonalElevation = 4.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            DealMediaImage(
                imageUri = deal.imageUri,
                contentDescription = loc.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.15f),
                                Color.Black.copy(alpha = 0.45f),
                                Color.Black.copy(alpha = 0.88f)
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = Color.Black.copy(alpha = 0.55f)
                ) {
                    Text(
                        text = category.label(language).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    YaHalyavaWatermarkBadge()
                    if (badge != DealBadge.NONE) {
                        BadgePill(badge = badge, language = language)
                    }
                }
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Text(
                    text = deal.brandName,
                    style = MaterialTheme.typography.labelMedium,
                    color = AmberGold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = loc.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = loc.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            YaHalyavaLogoWatermarkStamp(
                size = 52.dp,
                alpha = 0.90f,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
            )
        }
    }
}

@Composable
fun DealFeedCard(
    deal: DealEntity,
    language: PortalLanguage,
    onCardClick: () -> Unit,
    onBookmarkClick: () -> Unit,
    onCopyPromoCode: (String) -> Unit,
    modifier: Modifier = Modifier,
    onShareClick: (() -> Unit)? = null
) {
    val sponsoredRegion = SponsoredPartnerRegion.fromDeal(deal)
    if (sponsoredRegion != SponsoredPartnerRegion.NONE) {
        val context = LocalContext.current
        FeaturedSponsoredDealCard(
            deal = deal,
            region = sponsoredRegion,
            language = language,
            onCardClick = onCardClick,
            onBookmarkClick = onBookmarkClick,
            onCopyPromoCode = onCopyPromoCode,
            onClaimOffer = {
                if (deal.isLinkApproved && deal.targetUrl.isNotBlank()) {
                    openExternalUrlSafely(context, deal.targetUrl)
                } else {
                    onCardClick()
                }
            },
            modifier = modifier,
            onShareClick = onShareClick
        )
        return
    }
    val category = DealCategory.fromName(deal.category)
    val badge = DealBadge.fromName(deal.badge)
    val loc = deal.localized(language)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .adaptiveFocusHighlight(cornerRadius = 18.dp)
            .clickable(onClick = onCardClick)
            .testTag("deal_card_${deal.id}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        tonalElevation = 1.dp
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(168.dp)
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
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (badge != DealBadge.NONE) {
                            BadgePill(badge = badge, language = language)
                        }
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                        ) {
                            Text(
                                text = category.label(language),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (onShareClick != null) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                            ) {
                                IconButton(
                                    onClick = onShareClick,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(40.dp)
                                        .testTag("share_button_${deal.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Share,
                                        contentDescription = stringResource(R.string.cd_share_deal),
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                        ) {
                            IconButton(
                                onClick = onBookmarkClick,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(40.dp)
                                    .testTag("bookmark_button_${deal.id}")
                            ) {
                                Icon(
                                    imageVector = if (deal.isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = stringResource(R.string.cd_bookmark_deal),
                                    tint = if (deal.isBookmarked) CoralPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                val isAidDeal = category == DealCategory.HUMANITARIAN ||
                    deal.syncKey.startsWith("aid_news_", ignoreCase = true) ||
                    deal.syncKey.startsWith("to4ka_aid_", ignoreCase = true)
                YaHalyavaLogoWatermarkStamp(
                    size = 56.dp,
                    alpha = 0.98f,
                    logoResId = if (isAidDeal) R.drawable.yadopoboga_logo else R.drawable.yahalyava_badge_wm,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                )

                YaHalyavaWatermarkBadge(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                )
            }

            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f, fill = false),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = deal.brandName.uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldSecondary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (deal.syncKey.startsWith("promoter_") ||
                            deal.brandName.contains("YaHalyava", ignoreCase = true)
                        ) {
                            YaHalyavaVerifiedMarkPill(language = language)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Visibility,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${deal.viewsCount}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = loc.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = loc.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (!deal.isLinkApproved) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = CoralPrimary.copy(alpha = 0.12f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = CoralPrimary,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = PortalText.tr(
                                    language,
                                    uk = "Посилання на перевірці",
                                    de = "Link in Prüfung",
                                    en = "Link under review",
                                    he = "קישור בבדיקה",
                                    fr = "Lien en vérification",
                                    ru = "Ссылка на проверке"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = CoralPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (loc.expiresAtLabel.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = CoralPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = loc.expiresAtLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    if (deal.promoCode.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onCopyPromoCode(deal.promoCode) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = deal.promoCode,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CoralPrimary,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = PortalText.tr(
                                        language,
                                        uk = "Скопіювати код",
                                        de = "Code kopieren",
                                        en = "Copy code",
                                        he = "העתק קוד",
                                        fr = "Copier le code",
                                        ru = "Копировать код"
                                    ),
                                    tint = CoralPrimary,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BadgePill(
    badge: DealBadge,
    language: PortalLanguage,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (badge) {
        DealBadge.HOT -> CoralPrimary to Color.White
        DealBadge.GRATIS -> EmeraldSecondary to Color.White
        DealBadge.NEU -> Color(0xFF1E88E5) to Color.White
        DealBadge.TOP -> AmberGold to Color(0xFF1F1600)
        DealBadge.NONE -> return
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(99.dp),
        color = bg
    ) {
        Text(
            text = badge.label(language),
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}
