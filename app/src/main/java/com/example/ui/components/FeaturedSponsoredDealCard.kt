package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.example.ui.theme.CoralPrimary

private val GermanyCharcoal = Color(0xFF1C1F24)
private val GermanyCrimson = Color(0xFFDD2C00)
private val GermanyGold = Color(0xFFFFCE00)
private val UkraineDeepBlue = Color(0xFF003B7E)

private data class PartnerVisualTheme(
    val borderColor: Color,
    val headerBrush: Brush,
    val stripeColors: List<Color>,
    val pillBg: Color,
    val pillFg: Color,
    val ctaBg: Color,
    val ctaFg: Color,
    val localSubtitle: String
)

@Composable
private fun partnerVisualTheme(
    region: SponsoredPartnerRegion,
    language: PortalLanguage
): PartnerVisualTheme {
    return when (region) {
        SponsoredPartnerRegion.UKRAINE -> PartnerVisualTheme(
            borderColor = UkraineBlue.copy(alpha = 0.72f),
            headerBrush = Brush.horizontalGradient(listOf(UkraineBlue, UkraineDeepBlue)),
            stripeColors = listOf(UkraineBlue, UkraineGold),
            pillBg = UkraineBlue,
            pillFg = UkraineGold,
            ctaBg = UkraineGold,
            ctaFg = Color(0xFF121417),
            localSubtitle = PortalText.tr(
                language,
                uk = "Локальний партнер • Україна",
                de = "Lokaler Partner • Ukraine",
                en = "Local Partner • Ukraine",
                he = "שותף מקומי • אוקראינה",
                fr = "Partenaire local • Ukraine",
                ru = "Локальный партнёр • Украина"
            )
        )

        SponsoredPartnerRegion.GERMANY,
        SponsoredPartnerRegion.NONE -> PartnerVisualTheme(
            borderColor = GermanyGold.copy(alpha = 0.8f),
            headerBrush = Brush.horizontalGradient(listOf(GermanyCharcoal, Color(0xFF2D323B))),
            stripeColors = listOf(GermanyCharcoal, GermanyCrimson, GermanyGold),
            pillBg = GermanyCharcoal,
            pillFg = GermanyGold,
            ctaBg = GermanyGold,
            ctaFg = Color(0xFF121417),
            localSubtitle = PortalText.tr(
                language,
                uk = "Локальний партнер • Німеччина",
                de = "Lokaler Partner • Deutschland",
                en = "Local Partner • Germany",
                he = "שותף מקומי • גרמניה",
                fr = "Partenaire local • Allemagne",
                ru = "Локальный партнёр • Германия"
            )
        )
    }
}

@Composable
fun SponsoredPartnerPill(
    region: SponsoredPartnerRegion,
    language: PortalLanguage,
    modifier: Modifier = Modifier
) {
    if (region == SponsoredPartnerRegion.NONE) return
    val theme = partnerVisualTheme(region, language)
    Surface(
        modifier = modifier.testTag("sponsored_partner_pill_${region.name}"),
        shape = RoundedCornerShape(99.dp),
        color = theme.pillBg,
        border = BorderStroke(1.dp, theme.pillFg.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Verified,
                contentDescription = null,
                tint = theme.pillFg,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = region.disclosureLabel(language),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun FeaturedSponsoredHeroCard(
    deal: DealEntity,
    region: SponsoredPartnerRegion,
    language: PortalLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val category = DealCategory.fromName(deal.category)
    val badge = DealBadge.fromName(deal.badge)
    val theme = partnerVisualTheme(region, language)
    val loc = deal.localized(language)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(226.dp)
            .clip(RoundedCornerShape(22.dp))
            .adaptiveFocusHighlight(accentColor = theme.ctaBg, cornerRadius = 22.dp)
            .clickable(onClick = onClick)
            .testTag("featured_sponsored_hero_${deal.id}"),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.5.dp, theme.borderColor),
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
                                Color.Black.copy(alpha = 0.25f),
                                Color.Black.copy(alpha = 0.48f),
                                Color.Black.copy(alpha = 0.92f)
                            )
                        )
                    )
            )

            // Top national partner stripe
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .align(Alignment.TopCenter)
            ) {
                theme.stripeColors.forEach { stripe ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .background(stripe)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SponsoredPartnerPill(
                        region = region,
                        language = language,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (badge != DealBadge.NONE) {
                            BadgePill(badge = badge, language = language)
                        }
                        YaHalyavaWatermarkBadge()
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = deal.brandName.uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = theme.ctaBg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Color.White.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = category.label(language),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Text(
                        text = loc.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = loc.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = theme.ctaBg
                        ) {
                            Text(
                                text = if (deal.promoCode.isNotBlank()) {
                                    deal.promoCode
                                } else {
                                    PortalText.tr(language, "До акції →", "Zum Deal →", "Claim →", "למבצע ←", "Voir →", "К акции →")
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = theme.ctaFg,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FeaturedSponsoredDealCard(
    deal: DealEntity,
    region: SponsoredPartnerRegion,
    language: PortalLanguage,
    onCardClick: () -> Unit,
    onBookmarkClick: () -> Unit,
    onCopyPromoCode: (String) -> Unit,
    onClaimOffer: () -> Unit,
    modifier: Modifier = Modifier,
    onShareClick: (() -> Unit)? = null
) {
    val category = DealCategory.fromName(deal.category)
    val badge = DealBadge.fromName(deal.badge)
    val theme = partnerVisualTheme(region, language)
    val loc = deal.localized(language)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .adaptiveFocusHighlight(accentColor = theme.ctaBg, cornerRadius = 20.dp)
            .clickable(onClick = onCardClick)
            .testTag("featured_sponsored_deal_card_${deal.id}"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, theme.borderColor),
        tonalElevation = 3.dp
    ) {
        Column {
            // National partner editorial ribbon bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(theme.headerBrush)
            ) {
                Column {
                    Row(modifier = Modifier.fillMaxWidth().height(3.dp)) {
                        theme.stripeColors.forEach { stripe ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(3.dp)
                                    .background(stripe)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = null,
                                tint = theme.ctaBg,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = region.disclosureLabel(language),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = theme.localSubtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = theme.ctaBg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Hero media block
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(174.dp)
            ) {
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
                                listOf(
                                    Color.Black.copy(alpha = 0.08f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.72f)
                                )
                            )
                        )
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
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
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
                                        .testTag("sponsored_share_button_${deal.id}")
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
                                    .testTag("sponsored_bookmark_button_${deal.id}")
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

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomStart)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f, fill = false),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        YaHalyavaLogoWatermarkStamp(
                            size = 44.dp,
                            alpha = 0.94f
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.Black.copy(alpha = 0.65f)
                        ) {
                            Text(
                                text = deal.brandName.uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = theme.ctaBg,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    YaHalyavaWatermarkBadge()
                }
            }

            // Content & Action Row
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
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
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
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

                Text(
                    text = loc.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = loc.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (deal.promoCode.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onCopyPromoCode(deal.promoCode) }
                                .testTag("sponsored_copy_code_${deal.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = deal.promoCode,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CoralPrimary,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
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
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    Button(
                        onClick = onClaimOffer,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = theme.ctaBg,
                            contentColor = theme.ctaFg
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier
                            .then(
                                if (deal.promoCode.isNotBlank()) Modifier.weight(1f) else Modifier
                            )
                            .minimumInteractiveComponentSize()
                            .testTag("sponsored_claim_button_${deal.id}")
                    ) {
                        Text(
                            text = PortalText.tr(
                                language,
                                uk = "Забрати пропозицію",
                                de = "Zum Partner-Deal",
                                en = "Claim Partner Offer",
                                he = "קבל הטבת שותף",
                                fr = "Voir l'offre partenaire",
                                ru = "Перейти к предложению"
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
