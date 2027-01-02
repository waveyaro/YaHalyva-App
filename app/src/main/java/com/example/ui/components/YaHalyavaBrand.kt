package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Base64
import com.example.util.ImageUrlUtils
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.local.YarPrintSiteSync
import com.example.data.model.PortalLanguage
import com.example.ui.PortalText
import com.example.ui.screens.LegalDocType
import com.example.ui.screens.LocalOpenLegalDoc
import com.example.ui.screens.shortTabLabel
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary
import com.example.ui.theme.InterFamily

val UkraineBlue = Color(0xFF0057B7)
val UkraineGold = Color(0xFFFFD700)

@Composable
fun TopPatrioticBanner(
    language: PortalLanguage,
    modifier: Modifier = Modifier
) {
    val line1 = PortalText.tr(
        language,
        uk = "Немає війни • Слава Україні!",
        de = "Kein Krieg • Ruhm der Ukraine!",
        en = "No War • Glory to Ukraine!",
        he = "אין מלחמה • תהילה לאוקראינה!",
        fr = "Pas de guerre • Gloire à l'Ukraine !",
        ru = "Нет войне • Слава Украине!"
    )
    val line2 = PortalText.tr(
        language,
        uk = "Зроблено в Україні",
        de = "Hergestellt in der Ukraine",
        en = "Made in Ukraine",
        he = "תוצרת אוקראינה",
        fr = "Fabriqué en Ukraine",
        ru = "Сделано в Украине"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("top_patriotic_banner"),
        shape = RoundedCornerShape(14.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, UkraineGold.copy(alpha = 0.55f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            UkraineBlue,
                            Color(0xFF004494),
                            Color(0xFF0057B7)
                        )
                    )
                )
                .padding(horizontal = 12.dp, vertical = 9.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CreativeUkrainianTridentFlag(
                    modifier = Modifier.size(width = 34.dp, height = 22.dp)
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text = line1,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = UkraineGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = line2,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = UkraineGold.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, UkraineGold.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = "${language.flag} ${language.shortLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = UkraineGold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun YaHalyavaWatermarkBadge(
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = Color.Black.copy(alpha = 0.66f),
        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        Brush.linearGradient(listOf(CoralPrimary, AmberGold))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.CardGiftcard,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(11.dp)
                )
            }
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Bold)) {
                        append("Ya")
                    }
                    withStyle(SpanStyle(color = AmberGold, fontWeight = FontWeight.ExtraBold)) {
                        append("Halyava")
                    }
                },
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
            )
        }
    }
}

@Composable
fun YaHalyavaVerifiedMarkPill(
    language: PortalLanguage,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(99.dp),
        color = CoralPrimary.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.CardGiftcard,
                contentDescription = null,
                tint = CoralPrimary,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = PortalText.tr(
                    language,
                    uk = "YaHalyava Маркування",
                    de = "YaHalyava Geprüft",
                    en = "YaHalyava Branded",
                    he = "מותג YaHalyava",
                    fr = "Label YaHalyava",
                    ru = "Маркировка YaHalyava"
                ),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                fontWeight = FontWeight.ExtraBold,
                color = CoralPrimary,
                maxLines = 1
            )
        }
    }
}

@Composable
fun YaHalyavaLogo(
    modifier: Modifier = Modifier,
    showTagline: Boolean = true,
    language: PortalLanguage = PortalLanguage.UK,
    compact: Boolean = false,
    showKicker: Boolean = true
) {
    val badgeSize = if (compact) 34.dp else 40.dp
    val badgeRadius = if (compact) 10.dp else 12.dp
    val wordmarkSize = if (compact) 18.sp else 20.sp
    val kickerTopSpace = if (showKicker) (if (compact) 11.dp else 13.dp) else 0.dp
    val subDirection = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    Row(
        modifier = modifier.testTag("yahalyava_brand_logo"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(badgeSize)
                .clip(RoundedCornerShape(badgeRadius))
                .background(
                    Brush.linearGradient(
                        colors = listOf(CoralPrimary, AmberGold)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.CardGiftcard,
                contentDescription = stringResource(R.string.cd_brand_logo),
                tint = Color.White,
                modifier = Modifier.size(if (compact) 19.dp else 22.dp)
            )
        }

        Spacer(modifier = Modifier.width(if (compact) 7.dp else 9.dp))

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(verticalArrangement = Arrangement.Center) {
                Box {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(
                                SpanStyle(
                                    color = MaterialTheme.colorScheme.onBackground,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            ) {
                                append("Ya")
                            }
                            withStyle(
                                SpanStyle(
                                    color = CoralPrimary,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            ) {
                                append("Halyava")
                            }
                        },
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = wordmarkSize,
                            letterSpacing = (-0.4).sp,
                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                        ),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = kickerTopSpace)
                    )

                    if (showKicker) {
                        CompositionLocalProvider(LocalLayoutDirection provides subDirection) {
                            Text(
                                text = PortalText.brandWorldTagline(language),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = InterFamily,
                                    fontSize = if (compact) 9.sp else 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    letterSpacing = 0.2.sp,
                                    lineHeight = 11.sp,
                                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                                ),
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(end = 2.dp)
                                    .testTag("yahalyava_world_kicker")
                            )
                        }
                    }
                }

                if (showTagline) {
                    CompositionLocalProvider(LocalLayoutDirection provides subDirection) {
                        Text(
                            text = PortalText.brandMotoTagline(language),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = if (compact) 8.sp else 9.sp,
                                letterSpacing = 0.6.sp,
                                lineHeight = 11.sp,
                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                            ),
                            color = EmeraldSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .testTag("yahalyava_moto_tagline")
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun UkrainianHumorBanner(
    language: PortalLanguage,
    jokeIndex: Int,
    humorAutoRotate: Boolean,
    humorIntervalSeconds: Int,
    onNextJoke: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jokes = PortalText.jokes(language)
    val current = jokes[jokeIndex % jokes.size]

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onNextJoke)
            .testTag("humor_banner"),
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            UkraineBlue.copy(alpha = 0.92f),
                            Color(0xFF003E8A),
                            CoralPrimary.copy(alpha = 0.88f)
                        )
                    )
                )
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = UkraineGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = current.first,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = UkraineGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (humorAutoRotate) {
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = Color.White.copy(alpha = 0.16f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Timer,
                                        contentDescription = null,
                                        tint = UkraineGold,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "${humorIntervalSeconds}s",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = Color.White
                                    )
                                }
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = PortalText.tr(
                                    language,
                                    uk = "Ще жарт",
                                    de = "Nächster",
                                    en = "Next joke",
                                    he = "עוד בדיחה",
                                    fr = "Suivant",
                                    ru = "Ещё шутка"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                }

                AnimatedContent(targetState = current.second, label = "humor_joke") { text ->
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun YarovoyStudioFooter(
    language: PortalLanguage = PortalLanguage.UK,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val localizedYarPrintUrl = YarPrintSiteSync.localizedSiteUrl(language)
    val openLegal = LocalOpenLegalDoc.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(99.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CreativeUkrainianTridentFlag(modifier = Modifier.size(width = 30.dp, height = 20.dp))
                Text(
                    text = PortalText.tr(
                        language,
                        uk = "made Yarovoy studio • Зроблено в Україні",
                        de = "made Yarovoy studio • Hergestellt in der Ukraine",
                        en = "made Yarovoy studio • Made in Ukraine",
                        he = "made Yarovoy studio • תוצרת אוקראינה",
                        fr = "made Yarovoy studio • Fabriqué en Ukraine",
                        ru = "made Yarovoy studio • Сделано в Украине"
                    ),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.5.sp,
                        letterSpacing = 0.4.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Surface(
            modifier = Modifier
                .clip(RoundedCornerShape(99.dp))
                .clickable { openExternalUrlSafely(context, localizedYarPrintUrl) }
                .testTag("yarprint_footer_link"),
            shape = RoundedCornerShape(99.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
            border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.35f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "YarPrint your style, here with us",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = CoralPrimary
                )
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = UkraineBlue
                ) {
                    Text(
                        text = "${language.flag} ${language.shortLabel}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = UkraineGold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = "https://yarprint.pp.ua",
                    tint = CoralPrimary,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        if (openLegal != null) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.Center
            ) {
                val legalItems = listOf(
                    LegalDocType.ABOUT,
                    LegalDocType.TERMS,
                    LegalDocType.DATA_POLICY,
                    LegalDocType.PRIVACY,
                    LegalDocType.COPYRIGHT
                )
                legalItems.forEachIndexed { index, doc ->
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { openLegal(doc) }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                            .testTag("footer_legal_${doc.routeKey}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (index < legalItems.lastIndex) {
                                "${doc.shortTabLabel(language)}  •"
                            } else {
                                doc.shortTabLabel(language)
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CreativeUkrainianTridentFlag(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Top blue half of Ukrainian flag badge
        drawRoundRect(
            color = UkraineBlue,
            topLeft = Offset.Zero,
            size = Size(w, h * 0.54f),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
        )
        // Bottom gold half
        drawRoundRect(
            color = UkraineGold,
            topLeft = Offset(0f, h * 0.48f),
            size = Size(w, h * 0.52f),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
        )
        // Crisp horizontal divide
        drawRect(
            color = UkraineBlue,
            topLeft = Offset(0f, 0f),
            size = Size(w, h * 0.5f)
        )
        drawRect(
            color = UkraineGold,
            topLeft = Offset(0f, h * 0.5f),
            size = Size(w, h * 0.5f)
        )

        // Creative minimal Tryzub (Trident) silhouette centered in bright contrast
        val cx = w * 0.5f
        val topY = h * 0.14f
        val botY = h * 0.86f
        val midY = h * 0.60f
        val wingX = w * 0.20f

        val tridentPath = Path().apply {
            // Left prong
            moveTo(cx - wingX, topY + h * 0.08f)
            lineTo(cx - wingX, midY)
            lineTo(cx + wingX, midY)
            // Right prong
            lineTo(cx + wingX, topY + h * 0.08f)
            // Center spear
            moveTo(cx, topY)
            lineTo(cx, botY)
            // Base diamond tip
            moveTo(cx - wingX * 0.45f, botY - h * 0.12f)
            lineTo(cx, botY)
            lineTo(cx + wingX * 0.45f, botY - h * 0.12f)
        }
        drawPath(
            path = tridentPath,
            color = Color(0xFF0B1F44),
            style = Stroke(
                width = 2.6.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
        drawPath(
            path = tridentPath,
            color = Color.White,
            style = Stroke(
                width = 1.4.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

@Composable
fun DealMediaImage(
    imageUri: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val bundledResId = when (imageUri.trim()) {
        "drawable:img_hero_promo" -> R.drawable.img_hero_promo_1796315687994
        "drawable:img_deal_samples" -> R.drawable.img_deal_samples_1796315687202
        "drawable:img_deal_prizes" -> R.drawable.img_deal_prizes_1796315688180
        "drawable:img_ad_banner_de" -> R.drawable.img_ad_banner_de_1796315687784
        else -> null
    }

    when {
        bundledResId != null -> {
            Image(
                painter = painterResource(id = bundledResId),
                contentDescription = contentDescription,
                modifier = modifier,
                contentScale = contentScale
            )
        }
        imageUri.isNotBlank() -> {
            val context = LocalContext.current
            val normalizedUri = remember(imageUri) {
                ImageUrlUtils.normalizeCloudImageUrl(imageUri)
            }
            val decodedDataBytes = remember(normalizedUri) {
                if (ImageUrlUtils.isSafeRasterDataUrl(normalizedUri)) {
                    val b64 = normalizedUri.substringAfter(",", "")
                    runCatching { Base64.decode(b64, Base64.DEFAULT) }.getOrNull()
                } else {
                    null
                }
            }
            val imageModel: Any = when {
                decodedDataBytes != null -> decodedDataBytes
                normalizedUri.startsWith("http://") || normalizedUri.startsWith("https://") ->
                    ImageRequest.Builder(context)
                        .data(normalizedUri)
                        .addHeader(
                            "User-Agent",
                            "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
                        )
                        .apply {
                            if (normalizedUri.contains("promoter.in.ua", ignoreCase = true)) {
                                addHeader("Referer", "https://promoter.in.ua/")
                            }
                        }
                        .crossfade(true)
                        .build()
                else -> normalizedUri
            }
            AsyncImage(
                model = imageModel,
                contentDescription = contentDescription,
                modifier = modifier,
                contentScale = contentScale,
                placeholder = painterResource(id = R.drawable.img_hero_promo_1796315687994),
                error = painterResource(id = R.drawable.img_deal_samples_1796315687202)
            )
        }
        else -> {
            Box(
                modifier = modifier.background(
                    Brush.linearGradient(
                        listOf(
                            CoralPrimary.copy(alpha = 0.16f),
                            EmeraldSecondary.copy(alpha = 0.16f)
                        )
                    )
                ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalOffer,
                    contentDescription = contentDescription,
                    tint = CoralPrimary,
                    modifier = Modifier.size(36.dp)
                )
            }
        }
    }
}

fun openExternalUrlSafely(context: Context, rawUrl: String): Boolean {
    if (com.example.firebase.AccessGuardState.isLinksBlocked()) {
        android.widget.Toast.makeText(
            context,
            com.example.firebase.AccessGuardState.blockedLinksMessage(),
            android.widget.Toast.LENGTH_LONG
        ).show()
        return false
    }
    val trimmed = rawUrl.trim()
    if (trimmed.isEmpty()) return false
    val uri = runCatching { Uri.parse(trimmed) }.getOrNull() ?: return false
    val scheme = uri.scheme?.lowercase() ?: return false
    if (scheme != "http" && scheme != "https") return false
    return runCatching {
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    }.getOrDefault(false)
}

@Composable
fun CustomIconOrEmoji(
    customIconUri: String,
    fallbackEmoji: String,
    contentDescription: String,
    sizeDp: Int = 24,
    modifier: Modifier = Modifier
) {
    if (customIconUri.isNotBlank()) {
        DealMediaImage(
            imageUri = customIconUri,
            contentDescription = contentDescription,
            modifier = modifier
                .size(sizeDp.dp)
                .clip(RoundedCornerShape(6.dp)),
            contentScale = ContentScale.Crop
        )
    } else if (fallbackEmoji.isNotBlank()) {
        Text(
            text = fallbackEmoji,
            fontSize = (sizeDp * 0.72f).sp,
            modifier = modifier
        )
    }
}

@Composable
fun OrderYourAdPromoBanner(
    language: PortalLanguage,
    onOpenPricing: () -> Unit,
    onOpenAdvertiserCabinet: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onOpenPricing)
            .testTag("order_your_ad_promo_banner"),
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        border = BorderStroke(1.2.dp, AmberGold.copy(alpha = 0.75f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF1F1638),
                            Color(0xFF3E194D),
                            Color(0xFFB33817)
                        )
                    )
                )
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = PortalText.adPromoBannerCopy(language),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 20.sp
                    ),
                    color = Color.White
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = UkraineGold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .clickable(onClick = onOpenPricing)
                            .testTag("promo_banner_pricing_cta")
                    ) {
                        Text(
                            text = PortalText.tr(
                                language,
                                uk = "Прайс і замовлення (₴/€/$/₿) →",
                                de = "Preise & Buchen (€/$/₿/₴) →",
                                en = "Ad Rates & Order ($/€/₿/₴) →",
                                he = "מחירון והזמנת פרסום →",
                                fr = "Tarifs & Commander (€/$/₿) →",
                                ru = "Расценки и заказ (₴/€/$/₿) →"
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF181410),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = Color.White.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .clickable(onClick = onOpenAdvertiserCabinet)
                            .testTag("promo_banner_advertiser_cabinet_cta")
                    ) {
                        Text(
                            text = PortalText.tr(
                                language,
                                uk = "Кабінет",
                                de = "Konto",
                                en = "Cabinet",
                                he = "אזור אישי",
                                fr = "Espace",
                                ru = "Кабинет"
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }
    }
}

fun formatAdRemainingLabel(
    expiresAtMillis: Long?,
    nowMillis: Long,
    language: PortalLanguage
): String {
    if (expiresAtMillis == null) return "∞"
    val diff = expiresAtMillis - nowMillis
    if (diff <= 0L) {
        return PortalText.tr(
            language,
            uk = "Час вийшов",
            de = "Abgelaufen",
            en = "Expired",
            he = "פג תוקף",
            fr = "Expiré",
            ru = "Истёк"
        )
    }
    val totalMinutes = (diff / 60_000L).coerceAtLeast(1L)
    val days = totalMinutes / (60L * 24L)
    val hours = (totalMinutes % (60L * 24L)) / 60L
    val mins = totalMinutes % 60L
    return when {
        days >= 365L -> "${days / 365L}y ${days % 365L}d"
        days >= 1L -> "${days}d ${hours}h"
        hours >= 1L -> "${hours}h ${mins}m"
        else -> "${mins}m"
    }
}

@Composable
fun YaHalyavaStartupSplash(
    language: PortalLanguage,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        revealed = true
    }

    val logoScale by animateFloatAsState(
        targetValue = if (revealed) 1f else 0.78f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "splash_logo_scale"
    )
    val contentAlpha by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = tween(durationMillis = 360),
        label = "splash_content_alpha"
    )

    val wittySplashLine = remember(language) {
        val options = when (language) {
            PortalLanguage.UK -> listOf(
                "Заряджаємо радар шари на 100% — гаманець може спати спокійно! 🦊",
                "Козацька розвідка вже фільтрує найжирніші знижки та подарунки... 🔥",
                "Шукаємо халяву швидше, ніж сусід встигає відкрити браузер! ⚡",
                "Заварюємо безкоштовну каву і розпаковуємо свіжі промокоди ☕"
            )
            PortalLanguage.DE -> listOf(
                "Schnäppchen-Radar läuft auf 100 % — dein Geldbeutel darf ausruhen! 🦊",
                "Frische Gratisproben, Gutscheine & Humor werden geladen... 🔥"
            )
            PortalLanguage.EN -> listOf(
                "Charging the freebie radar to 100% — your wallet can nap! 🦊",
                "Brewing fresh promo codes, free samples & Ukrainian humor... 🔥"
            )
            PortalLanguage.HE -> listOf(
                "טוענים את מכ\"ם המתנות ל-100% — הארנק יכול לנוח! 🦊"
            )
            PortalLanguage.FR -> listOf(
                "Radar à bons plans chargé à 100 % — votre portefeuille souffle ! 🦊"
            )
            PortalLanguage.RU -> listOf(
                "Заряжаем радар халявы на 100% — кошелёк может спать спокойно! 🦊",
                "Собираем свежие акции, подарки и порцию юмора... 🔥"
            )
        }
        options.random()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF0D1B33),
                        Color(0xFF14243D),
                        Color(0xFF23182E)
                    )
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp)
            .testTag("yahalyava_startup_splash")
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .alpha(contentAlpha),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(236.dp)
                    .scale(logoScale)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                CoralPrimary.copy(alpha = 0.42f),
                                AmberGold.copy(alpha = 0.22f),
                                Color.Transparent
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.splash_logo_circle),
                    contentDescription = stringResource(R.string.cd_brand_logo),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(216.dp)
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = PortalText.brandWorldTagline(language).uppercase(),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 14.sp,
                        letterSpacing = 2.4.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = UkraineGold,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.ExtraBold)) {
                            append("Ya")
                        }
                        withStyle(SpanStyle(color = CoralPrimary, fontWeight = FontWeight.ExtraBold)) {
                            append("Halyava")
                        }
                    },
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 40.sp,
                        letterSpacing = (-0.6).sp
                    ),
                    textAlign = TextAlign.Center
                )

                Text(
                    text = PortalText.brandMotoTagline(language),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 13.5.sp,
                        letterSpacing = 1.2.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color(0xFF4ADE80),
                    textAlign = TextAlign.Center
                )
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                modifier = Modifier.padding(horizontal = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(
                        color = UkraineGold,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = wittySplashLine,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 15.sp,
                            lineHeight = 21.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = Color.White,
                        textAlign = TextAlign.Start
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(99.dp),
            color = Color.White.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, UkraineGold.copy(alpha = 0.65f)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 14.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CreativeUkrainianTridentFlag(modifier = Modifier.size(width = 28.dp, height = 18.dp))
                Text(
                    text = PortalText.tr(
                        language,
                        uk = "made Yarovoy studio • Зроблено в Україні",
                        de = "made Yarovoy studio • Hergestellt in der Ukraine",
                        en = "made Yarovoy studio • Made in Ukraine",
                        he = "made Yarovoy studio • תוצרת אוקראינה",
                        fr = "made Yarovoy studio • Fabriqué en Ukraine",
                        ru = "made Yarovoy studio • Сделано в Украине"
                    ),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color.White
                )
            }
        }
    }
}

