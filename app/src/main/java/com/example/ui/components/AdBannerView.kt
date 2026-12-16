package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.text.HtmlCompat
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AdPlacementEntity
import com.example.data.model.AdType
import com.example.data.model.PortalLanguage
import com.example.ui.PortalText
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralDark
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary

@Composable
fun AdPlacementBlock(
    ad: AdPlacementEntity,
    language: PortalLanguage,
    onAdClicked: (AdPlacementEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val adType = AdType.fromName(ad.adType)
    val clampedHeight = ad.heightDp.coerceIn(72, 340).dp

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        tonalElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = PortalText.tr(
                        language,
                        uk = "РЕКЛАМА • СПОНСОР",
                        de = "ANZEIGE • WERBUNG",
                        en = "AD • SPONSORED",
                        he = "פרסומת • ממומן",
                        fr = "PUBLICITÉ • SPONSOR",
                        ru = "РЕКЛАМА • СПОНСОР"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (ad.targetUrl.isNotBlank() || adType == AdType.HTML_CODE) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = stringResource(R.string.cd_ad_banner),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            when (adType) {
                AdType.IMAGE_BANNER -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(clampedHeight)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                onAdClicked(ad)
                                if (ad.targetUrl.isNotBlank()) {
                                    openExternalUrlSafely(context, ad.targetUrl)
                                }
                            }
                    ) {
                        DealMediaImage(
                            imageUri = ad.imageUri,
                            contentDescription = ad.title.ifBlank { stringResource(R.string.cd_ad_banner) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(clampedHeight),
                            contentScale = ContentScale.Crop
                        )
                        YaHalyavaWatermarkBadge(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(8.dp)
                        )
                    }
                }

                AdType.TEXT_AD -> {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        TextAdBannerView(
                            headline = ad.textHeadline.ifBlank { ad.title },
                            body = ad.textBody,
                            ctaLabel = ad.textCtaLabel,
                            accentKey = ad.textAccentColor,
                            targetUrl = ad.targetUrl,
                            language = language,
                            onClick = {
                                onAdClicked(ad)
                                if (ad.targetUrl.isNotBlank()) {
                                    openExternalUrlSafely(context, ad.targetUrl)
                                }
                            }
                        )
                        YaHalyavaWatermarkBadge(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                        )
                    }
                }

                AdType.HTML_CODE -> {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        HtmlAdBannerView(
                            htmlSnippet = ad.htmlCode,
                            heightDp = ad.heightDp.coerceIn(72, 340),
                            language = language,
                            onLinkClicked = { url ->
                                onAdClicked(ad)
                                openExternalUrlSafely(context, url)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                        )
                        YaHalyavaWatermarkBadge(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TextAdBannerView(
    headline: String,
    body: String,
    ctaLabel: String,
    accentKey: String,
    targetUrl: String,
    language: PortalLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gradient = when (accentKey.uppercase()) {
        "EMERALD" -> listOf(EmeraldSecondary, Color(0xFF004D40))
        "GOLD" -> listOf(Color(0xFF795500), Color(0xFFB26A00))
        "UKRAINE" -> listOf(UkraineBlue, Color(0xFF003B7E))
        else -> listOf(CoralPrimary, CoralDark)
    }
    val ctaBg = if (accentKey.uppercase() == "UKRAINE") UkraineGold else AmberGold

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.linearGradient(gradient))
            .clickable(enabled = targetUrl.isNotBlank(), onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Campaign,
                        contentDescription = null,
                        tint = ctaBg,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = PortalText.tr(
                            language,
                            uk = "ТЕКСТОВА РЕКЛАМА",
                            de = "TEXT-ANZEIGE",
                            en = "SPONSORED TEXT",
                            he = "מודעת טקסט",
                            fr = "ANNONCE TEXTE",
                            ru = "ТЕКСТОВАЯ РЕКЛАМА"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = ctaBg
                    )
                }
                Text(
                    text = headline,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (body.isNotBlank()) {
                    Text(
                        text = body,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.92f),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (ctaLabel.isNotBlank() || targetUrl.isNotBlank()) {
                Spacer(modifier = Modifier.width(12.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ctaBg
                ) {
                    Text(
                        text = ctaLabel.ifBlank {
                            PortalText.tr(language, "Детальніше →", "Öffnen →", "Open →", "פתח ←", "Ouvrir →", "Открыть →")
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF1A1C1E),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                    )
                }
            }
        }
    }
}

private data class ParsedHtmlAd(
    val imageUrl: String?,
    val linkUrl: String?,
    val ctaText: String?,
    val lines: List<String>,
    val accentColors: List<Color>
)

@Composable
fun HtmlAdBannerView(
    htmlSnippet: String,
    heightDp: Int,
    language: PortalLanguage,
    onLinkClicked: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val parsed = remember(htmlSnippet) { parseHtmlAdSnippet(htmlSnippet) }
    val gradientColors = if (parsed.accentColors.size >= 2) {
        parsed.accentColors.take(2)
    } else if (parsed.accentColors.size == 1) {
        listOf(parsed.accentColors.first(), parsed.accentColors.first().copy(alpha = 0.85f))
    } else {
        listOf(EmeraldSecondary, Color(0xFF0F766E))
    }

    val targetUrl = parsed.linkUrl.orEmpty()

    if (!parsed.imageUrl.isNullOrBlank()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(heightDp.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable(enabled = targetUrl.isNotBlank()) {
                    onLinkClicked(targetUrl)
                }
        ) {
            AsyncImage(
                model = parsed.imageUrl,
                contentDescription = parsed.lines.firstOrNull() ?: stringResource(R.string.cd_ad_banner),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(heightDp.dp),
                contentScale = ContentScale.Crop,
                placeholder = painterResource(id = R.drawable.img_ad_banner_de_1796315687784),
                error = painterResource(id = R.drawable.img_ad_banner_de_1796315687784)
            )
        }
        return
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = heightDp.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.linearGradient(gradientColors))
            .clickable(enabled = targetUrl.isNotBlank()) {
                onLinkClicked(targetUrl)
            }
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val badgeLine = parsed.lines.firstOrNull()?.takeIf {
                    it.contains("ANZEIGE", ignoreCase = true) ||
                        it.contains("WERBUNG", ignoreCase = true) ||
                        it.contains("DEUTSCHLAND", ignoreCase = true) ||
                        it.contains("РЕКЛАМА", ignoreCase = true) ||
                        it.contains("ПАРТНЕР", ignoreCase = true) ||
                        it.contains("УКРАЇНА", ignoreCase = true) ||
                        it.contains("УКРАИНА", ignoreCase = true) ||
                        it.contains("СПОНСОР", ignoreCase = true)
                }
                val contentLines = if (badgeLine != null) parsed.lines.drop(1) else parsed.lines

                if (badgeLine != null) {
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = Color.White.copy(alpha = 0.22f)
                    ) {
                        Text(
                            text = badgeLine,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                val headline = contentLines.getOrNull(0)
                    ?: PortalText.tr(
                        language,
                        uk = "Партнерська пропозиція",
                        de = "Partner-Angebot",
                        en = "Partner Offer",
                        he = "הצעת שותפים",
                        fr = "Offre partenaire",
                        ru = "Партнёрское предложение"
                    )
                val subtitle = contentLines.getOrNull(1)

                Text(
                    text = headline,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            val buttonLabel = parsed.ctaText
                ?: if (targetUrl.isNotBlank()) {
                    PortalText.tr(language, "Відкрити →", "Öffnen →", "Open →", "פתח ←", "Ouvrir →", "Открыть →")
                } else {
                    null
                }

            if (buttonLabel != null) {
                Spacer(modifier = Modifier.width(12.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = AmberGold
                ) {
                    Text(
                        text = buttonLabel,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF1A1C1E),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                    )
                }
            } else if (parsed.lines.isEmpty()) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Rounded.Code,
                    contentDescription = null,
                    tint = Color.White
                )
            }
        }
    }
}

private fun parseHtmlAdSnippet(rawHtml: String): ParsedHtmlAd {
    val hrefRegex = Regex("""href\s*=\s*["'](https?://[^"']+)["']""", RegexOption.IGNORE_CASE)
    val anchorRegex = Regex(
        """<a[^>]*href\s*=\s*["'](https?://[^"']+)["'][^>]*>(.*?)</a>""",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )
    val imgRegex = Regex("""<img[^>]*src\s*=\s*["'](https?://[^"']+)["'][^>]*>""", RegexOption.IGNORE_CASE)
    val hexColorRegex = Regex("""#([0-9a-fA-F]{6})""")

    val imgUrl = imgRegex.find(rawHtml)?.groupValues?.getOrNull(1)
    val anchorMatch = anchorRegex.find(rawHtml)
    val linkUrl = anchorMatch?.groupValues?.getOrNull(1) ?: hrefRegex.find(rawHtml)?.groupValues?.getOrNull(1)
    val rawAnchorInner = anchorMatch?.groupValues?.getOrNull(2).orEmpty()
    val anchorPlainText = HtmlCompat.fromHtml(
        rawAnchorInner.replace(Regex("<[^>]+>"), " "),
        HtmlCompat.FROM_HTML_MODE_COMPACT
    ).toString().trim().replace(Regex("\\s+"), " ")

    val ctaText = anchorPlainText.takeIf { it.isNotBlank() && it.length <= 28 }

    val noStyleOrScript = rawHtml
        .replace(Regex("""<style[^>]*>.*?</style>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), "")
        .replace(Regex("""<script[^>]*>.*?</script>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), "")

    val plainText = HtmlCompat.fromHtml(noStyleOrScript, HtmlCompat.FROM_HTML_MODE_COMPACT).toString()
    val lines = plainText
        .lines()
        .map { it.trim() }
        .filter { it.isNotBlank() && it != ctaText }
        .distinct()

    val extractedColors = hexColorRegex.findAll(rawHtml)
        .mapNotNull { match ->
            val hex = match.groupValues[1]
            runCatching { Color(android.graphics.Color.parseColor("#$hex")) }.getOrNull()
        }
        .filter { color ->
            val luma = (0.299f * color.red + 0.587f * color.green + 0.114f * color.blue)
            luma in 0.12f..0.72f
        }
        .distinct()
        .toList()

    val fallbackColors = if (extractedColors.isEmpty()) {
        listOf(CoralPrimary, Color(0xFFD84315))
    } else {
        extractedColors
    }

    return ParsedHtmlAd(
        imageUrl = imgUrl,
        linkUrl = linkUrl,
        ctaText = ctaText,
        lines = lines,
        accentColors = fallbackColors
    )
}
