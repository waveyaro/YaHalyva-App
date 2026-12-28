package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.DealEntity
import com.example.data.model.PortalLanguage
import com.example.ui.PortalText
import com.example.ui.localized
import com.example.ui.components.DealFeedCard
import com.example.ui.components.SocialShareTarget
import com.example.ui.components.YaHalyavaLogo
import com.example.ui.components.YarovoyStudioFooter
import com.example.ui.components.shareToSocialTarget
import com.example.ui.theme.CoralPrimary

@Composable
fun SavedDealsScreen(
    language: PortalLanguage,
    bookmarkedDeals: List<DealEntity>,
    onDealClick: (DealEntity) -> Unit,
    onBookmarkClick: (DealEntity) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        androidx.compose.foundation.layout.BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            val adaptive = com.example.ui.components.rememberAdaptiveDeviceMetrics(maxWidth, maxHeight)
            val savedRows = androidx.compose.runtime.remember(bookmarkedDeals, adaptive.feedColumns) {
                bookmarkedDeals.chunked(adaptive.feedColumns.coerceAtLeast(1))
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = adaptive.maxContentWidth),
                contentPadding = PaddingValues(adaptive.horizontalPadding),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "saved_header") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        YaHalyavaLogo(language = language, compact = true)
                        Text(
                            text = PortalText.tr(
                                language,
                                uk = "Моя скарбничка шари",
                                de = "Gespeicherte Aktionen",
                                en = "Saved Deals",
                                he = "מבצעים שמורים",
                                fr = "Offres enregistrées",
                                ru = "Избранные акции"
                            ),
                            style = MaterialTheme.typography.headlineMedium
                        )
                    }
                }

                if (bookmarkedDeals.isEmpty()) {
                    item(key = "saved_empty") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier.padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.BookmarkBorder,
                                    contentDescription = null,
                                    tint = CoralPrimary,
                                    modifier = Modifier.size(44.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "У скарбничці поки порожньо!",
                                        de = "Noch keine Favoriten gespeichert",
                                        en = "No saved deals yet",
                                        he = "אין מבצעים שמורים עדיין",
                                        fr = "Aucun favori pour l'instant",
                                        ru = "Пока нет сохранённых акций"
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "Натисни на закладку на будь-якій акції, щоб не загубити халяву.",
                                        de = "Tippe auf das Lesezeichen-Symbol, um spannende Deals zu merken.",
                                        en = "Tap the bookmark icon on any deal to save it for later.",
                                        he = "לחץ על סמל הסימנייה כדי לשמור מבצעים לכאן.",
                                        fr = "Appuyez sur le signet d'une offre pour l'enregistrer ici.",
                                        ru = "Нажмите на значок закладки на любой карточке, чтобы сохранить её здесь."
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(savedRows, key = { row -> "saved_row_${row.first().id}" }) { rowDeals ->
                        androidx.compose.foundation.layout.Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            rowDeals.forEach { deal ->
                                DealFeedCard(
                                    deal = deal,
                                    language = language,
                                    onCardClick = { onDealClick(deal) },
                                    onBookmarkClick = { onBookmarkClick(deal) },
                                    onCopyPromoCode = { code ->
                                        clipboard.setText(AnnotatedString(code))
                                        onShowMessage(
                                            PortalText.tr(
                                                language,
                                                uk = "Промокод скопійовано: $code",
                                                de = "Code kopiert: $code",
                                                en = "Code copied: $code",
                                                he = "הקוד הועתק: $code",
                                                fr = "Code copié : $code",
                                                ru = "Промокод скопирован: $code"
                                            )
                                        )
                                    },
                                    onShareClick = {
                                        val loc = deal.localized(language)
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
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(adaptive.feedColumns - rowDeals.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                item(key = "saved_footer") {
                    YarovoyStudioFooter(language = language)
                }
            }
        }
    }
}
