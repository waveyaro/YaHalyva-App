package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.RssFeedImporter
import com.example.data.model.DealCategory
import com.example.data.model.DealEntity
import com.example.data.model.PortalLanguage
import com.example.ui.PortalText
import com.example.ui.components.DealFeedCard
import com.example.ui.components.SocialShareTarget
import com.example.ui.components.YarovoyStudioFooter
import com.example.ui.components.rememberAdaptiveDeviceMetrics
import com.example.ui.components.shareToSocialTarget
import com.example.ui.theme.CoralPrimary
import kotlinx.coroutines.launch

const val TO4KA_HUMANITARIAN_RSS_URL = "https://to4ka.fun/category/novyny/feed/"

fun isHumanitarianAidDeal(deal: DealEntity): Boolean =
    deal.category == DealCategory.HUMANITARIAN.name ||
        deal.syncKey.startsWith("to4ka_aid_", ignoreCase = true)

@Composable
fun HumanitarianAidScreen(
    language: PortalLanguage,
    allDeals: List<DealEntity>,
    isAdminAuthenticated: Boolean,
    onBack: () -> Unit,
    onDealClick: (DealEntity) -> Unit,
    onBookmarkClick: (DealEntity) -> Unit,
    onSaveImportedDeal: (DealEntity) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showApprovedOnly by remember { mutableStateOf(false) }
    var isSyncingRss by remember { mutableStateOf(false) }

    val visibleAidDeals = remember(allDeals, showApprovedOnly) {
        allDeals
            .filter { it.isPublished && isHumanitarianAidDeal(it) }
            .filter { !showApprovedOnly || it.isLinkApproved }
            .sortedByDescending { it.createdAt }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            val adaptive = rememberAdaptiveDeviceMetrics(maxWidth, maxHeight)
            val rows = remember(visibleAidDeals, adaptive.feedColumns) {
                visibleAidDeals.chunked(adaptive.feedColumns.coerceAtLeast(1))
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = adaptive.maxContentWidth),
                contentPadding = PaddingValues(adaptive.horizontalPadding),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "aid_top_bar") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("aid_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = PortalText.tr(
                                    language,
                                    "Назад", "Zurück", "Back", "חזור", "Retour", "Назад"
                                )
                            )
                        }
                        Text(
                            text = PortalText.tr(
                                language,
                                uk = "Гуманітарна допомога",
                                de = "Humanitäre Hilfe",
                                en = "Humanitarian Aid",
                                he = "סיוע הומניטרי",
                                fr = "Aide humanitaire",
                                ru = "Гуманитарная помощь"
                            ),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item(key = "aid_info_banner") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VolunteerActivism,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "Новини про виплати, продукти й підтримку",
                                        de = "News zu Hilfen, Zahlungen & Unterstützung",
                                        en = "Aid, payments & support news",
                                        he = "חדשות על סיוע ותמיכה",
                                        fr = "Actualités d'aide et de soutien",
                                        ru = "Новости о выплатах, продуктах и поддержке"
                                    ),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = CoralPrimary,
                                    modifier = Modifier.size(16.dp).padding(top = 2.dp)
                                )
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "Автоматично оновлюється з to4ka.fun/category/novyny/. Усі зовнішні посилання проходять перевірку адміністратором перед відкриттям.",
                                        de = "Automatische News von to4ka.fun/category/novyny/. Alle externen Links werden vor Freigabe vom Admin geprüft.",
                                        en = "Auto-updated from to4ka.fun/category/novyny/. All external links stay locked until admin approval.",
                                        he = "מתעדכן אוטומטית מ-to4ka.fun. כל הקישורים נעולים עד לאישור מנהל.",
                                        fr = "Mis à jour depuis to4ka.fun. Tous les liens restent verrouillés jusqu'à validation.",
                                        ru = "Автоматически обновляется с to4ka.fun/category/novyny/. Все внешние ссылки проходят проверку администратором перед открытием."
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FilterChip(
                                    selected = !showApprovedOnly,
                                    onClick = { showApprovedOnly = false },
                                    label = {
                                        Text(
                                            PortalText.tr(
                                                language,
                                                "Усі (${allDeals.count { it.isPublished && isHumanitarianAidDeal(it) }})",
                                                "Alle", "All", "הכל", "Tout", "Все"
                                            )
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CoralPrimary,
                                        selectedLabelColor = Color.White
                                    ),
                                    modifier = Modifier.testTag("aid_filter_all_chip")
                                )
                                FilterChip(
                                    selected = showApprovedOnly,
                                    onClick = { showApprovedOnly = true },
                                    label = {
                                        Text(
                                            PortalText.tr(
                                                language,
                                                "✓ Перевірені",
                                                "✓ Geprüft", "✓ Approved", "✓ מאושר", "✓ Vérifiés", "✓ Проверенные"
                                            )
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CoralPrimary,
                                        selectedLabelColor = Color.White
                                    ),
                                    modifier = Modifier.testTag("aid_filter_approved_chip")
                                )
                            }

                            if (isAdminAuthenticated) {
                                OutlinedButton(
                                    onClick = {
                                        isSyncingRss = true
                                        scope.launch {
                                            val existingKeys = allDeals.mapNotNull {
                                                it.syncKey.takeIf { key -> key.isNotBlank() }
                                            }.toSet()
                                            val result = RssFeedImporter.fetchAndBuildDeals(
                                                feedUrl = TO4KA_HUMANITARIAN_RSS_URL,
                                                existingSyncKeys = existingKeys,
                                                publishAsLocked = false
                                            )
                                            isSyncingRss = false
                                            result.onSuccess { imported ->
                                                imported.deals.forEach { deal ->
                                                    onSaveImportedDeal(
                                                        deal.copy(
                                                            category = DealCategory.HUMANITARIAN.name,
                                                            brandName = "to4ka.fun • Допомога",
                                                            isLinkApproved = false
                                                        )
                                                    )
                                                }
                                                onShowMessage(
                                                    PortalText.tr(
                                                        language,
                                                        "Імпортовано чернеток (з замком): ${imported.deals.size}, дублів: ${imported.skippedDuplicates}",
                                                        "Entwürfe importiert: ${imported.deals.size}",
                                                        "Imported locked drafts: ${imported.deals.size}",
                                                        "יובאו טיוטות: ${imported.deals.size}",
                                                        "Brouillons importés : ${imported.deals.size}",
                                                        "Импортировано черновиков (с замком): ${imported.deals.size}, дублей: ${imported.skippedDuplicates}"
                                                    )
                                                )
                                            }.onFailure { err ->
                                                onShowMessage(err.message ?: "Помилка завантаження новин")
                                            }
                                        }
                                    },
                                    enabled = !isSyncingRss,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("aid_admin_import_button"),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    if (isSyncingRss) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.Refresh,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = PortalText.tr(
                                            language,
                                            uk = "Адмін: підтягнути to4ka.fun (з замком)",
                                            de = "Admin: to4ka.fun laden (gesperrt)",
                                            en = "Admin: fetch to4ka.fun (locked)",
                                            he = "מנהל: משוך חדשות (נעול)",
                                            fr = "Admin : importer to4ka.fun",
                                            ru = "Админ: загрузить to4ka.fun (с замком)"
                                        ),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }

                if (visibleAidDeals.isEmpty()) {
                    item(key = "aid_empty") {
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
                                    imageVector = Icons.Rounded.VolunteerActivism,
                                    contentDescription = null,
                                    tint = CoralPrimary,
                                    modifier = Modifier.size(44.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "Новини готуються до публікації",
                                        de = "Noch keine geprüften Einträge",
                                        en = "No published aid news yet",
                                        he = "אין עדיין חדשות",
                                        fr = "Aucune actualité pour l'instant",
                                        ru = "Новости готовятся к публикации"
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "Свіжі новини з to4ka.fun/category/novyny/ автоматично завантажуються при оновленні порталу та перевіряються адміністратором.",
                                        de = "Neue Beiträge von to4ka.fun werden automatisch geladen und geprüft.",
                                        en = "Fresh posts from to4ka.fun/category/novyny/ sync automatically and are reviewed by admin.",
                                        he = "חדשות מ-to4ka.fun מסתנכרנות אוטומטית ונבדקות על ידי מנהל.",
                                        fr = "Les nouveautés de to4ka.fun se synchronisent automatiquement.",
                                        ru = "Свежие новости с to4ka.fun/category/novyny/ подтягиваются автоматически и проверяются администратором."
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(rows, key = { row -> row.joinToString("_") { it.id.toString() } }) { rowDeals ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowDeals.forEach { deal ->
                                Box(modifier = Modifier.weight(1f)) {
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
                                            shareToSocialTarget(
                                                context = context,
                                                clipboard = clipboard,
                                                target = SocialShareTarget.SYSTEM_CHOOSER,
                                                title = deal.title,
                                                summary = deal.summary,
                                                url = if (deal.isLinkApproved) deal.targetUrl else "",
                                                promoCode = deal.promoCode,
                                                language = language,
                                                onShowMessage = onShowMessage
                                            )
                                        }
                                    )
                                }
                            }
                            repeat((adaptive.feedColumns - rowDeals.size).coerceAtLeast(0)) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                item(key = "aid_footer") {
                    YarovoyStudioFooter(language = language)
                }
            }
        }
    }
}
