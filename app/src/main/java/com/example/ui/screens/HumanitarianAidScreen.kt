package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.HumanitarianAidSync
import com.example.data.model.DealCategory
import com.example.data.model.DealEntity
import com.example.data.model.PortalLanguage
import com.example.ui.PortalText
import com.example.ui.components.DealFeedCard
import com.example.ui.localizeAidBrandName
import com.example.ui.localized
import com.example.ui.components.SocialShareTarget
import com.example.ui.components.YarovoyStudioFooter
import com.example.ui.components.rememberAdaptiveDeviceMetrics
import com.example.ui.components.shareToSocialTarget
import com.example.ui.theme.CoralPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

fun isHumanitarianAidDeal(deal: DealEntity): Boolean =
    deal.category == DealCategory.HUMANITARIAN.name ||
        deal.syncKey.startsWith("aid_news_", ignoreCase = true) ||
        deal.syncKey.startsWith("to4ka_aid_", ignoreCase = true)

@Composable
fun HumanitarianAidScreen(
    language: PortalLanguage,
    allDeals: List<DealEntity>,
    isAdminAuthenticated: Boolean,
    onBack: () -> Unit,
    onDealClick: (DealEntity) -> Unit,
    onBookmarkClick: (DealEntity) -> Unit,
    onSaveDeal: (DealEntity) -> Unit,
    onDeleteDeal: (Long) -> Unit = {},
    onSyncHumanitarianNews: (manual: Boolean) -> Unit = {},
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showApprovedOnly by remember { mutableStateOf(false) }
    var isSyncing by remember { mutableStateOf(false) }
    var editingDeal by remember { mutableStateOf<DealEntity?>(null) }
    var showDealDialog by remember { mutableStateOf(false) }
    var previewTarget by remember { mutableStateOf<AdminPreviewTarget?>(null) }
    var deletingDeal by remember { mutableStateOf<DealEntity?>(null) }

    // Scrub any legacy source names in display copy
    val sanitizedAllAidDeals = remember(allDeals, language) {
        allDeals
            .filter { isHumanitarianAidDeal(it) }
            .map { deal ->
                val cleanTitle = HumanitarianAidSync.scrubSourceBrand(deal.title).ifBlank { deal.title }
                val cleanSummary = HumanitarianAidSync.scrubSourceBrand(deal.summary).ifBlank { deal.summary }
                val cleanDesc = HumanitarianAidSync.scrubSourceBrand(deal.description).ifBlank { deal.description }
                val cleanBrand = if (deal.brandName.contains("to4ka", ignoreCase = true) ||
                    deal.brandName.contains("YaHalyava • Допомога", ignoreCase = true) ||
                    deal.brandName.isBlank()
                ) {
                    localizeAidBrandName(language)
                } else {
                    deal.brandName
                }
                deal.copy(
                    title = cleanTitle,
                    summary = cleanSummary,
                    description = cleanDesc,
                    brandName = cleanBrand
                )
            }
            .sortedByDescending { it.createdAt }
    }

    // Automatically refresh humanitarian news if the screen is empty on first open
    LaunchedEffect(Unit) {
        if (sanitizedAllAidDeals.isEmpty()) {
            onSyncHumanitarianNews(false)
        }
    }

    val visibleAidDeals = remember(sanitizedAllAidDeals, isAdminAuthenticated, showApprovedOnly) {
        sanitizedAllAidDeals
            .filter { isAdminAuthenticated || it.isPublished }
            .filter { !showApprovedOnly || it.isLinkApproved }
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
                        Image(
                            painter = painterResource(id = R.drawable.yadopoboga_logo),
                            contentDescription = "YaDopoboga",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(40.dp)
                        )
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
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.yadopoboga_logo),
                                    contentDescription = "YaDopoboga",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(76.dp)
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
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
                                                uk = "Автоматично оновлюється з відкритих джерел та партнерів. Усі зовнішні посилання проходять перевірку адміністратором перед відкриттям.",
                                                de = "Automatische Aktualisierung aus offenen Quellen. Alle externen Links werden vor Freigabe geprüft.",
                                                en = "Auto-updated from open sources and partners. All external links stay locked until admin approval.",
                                                he = "מתעדכן אוטומטית ממקורות פתוחים. כל הקישורים נעולים עד לאישור מנהל.",
                                                fr = "Mis à jour automatiquement. Tous les liens restent verrouillés jusqu'à validation.",
                                                ru = "Автоматически обновляется из открытых источников и от партнёров. Все внешние ссылки проходят проверку администратором перед открытием."
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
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
                                        val allCount = sanitizedAllAidDeals.count { isAdminAuthenticated || it.isPublished }
                                        Text(
                                            PortalText.tr(
                                                language,
                                                "Усі ($allCount)",
                                                "Alle ($allCount)",
                                                "All ($allCount)",
                                                "הכל ($allCount)",
                                                "Tout ($allCount)",
                                                "Все ($allCount)"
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

                            OutlinedButton(
                                onClick = {
                                    isSyncing = true
                                    onSyncHumanitarianNews(true)
                                    scope.launch {
                                        delay(1400)
                                        isSyncing = false
                                    }
                                },
                                enabled = !isSyncing,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("aid_refresh_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                if (isSyncing) {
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
                                        uk = "Оновити новини допомоги",
                                        de = "Hilfe-News aktualisieren",
                                        en = "Refresh aid news",
                                        he = "רענן חדשות",
                                        fr = "Actualiser les actualités",
                                        ru = "Обновить новости помощи"
                                    ),
                                    fontWeight = FontWeight.SemiBold
                                )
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
                                        uk = "Свіжі новини автоматично завантажуються при оновленні порталу та перевіряються адміністратором. Натисніть «Оновити новини допомоги» вище.",
                                        de = "Neue Beiträge werden automatisch geladen und vom Admin geprüft.",
                                        en = "Fresh aid news syncs automatically and is reviewed by admin. Tap Refresh above.",
                                        he = "חדשות מסתנכרנות אוטומטית ונבדקות על ידי מנהל.",
                                        fr = "Les actualités se synchronisent automatiquement.",
                                        ru = "Свежие новости загружаются автоматически и проверяются администратором. Нажмите «Обновить новости помощи» выше."
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else if (isAdminAuthenticated) {
                    // Identical moderation card UX as AdminDashboardScreen -> Матеріали
                    items(visibleAidDeals, key = { "admin_aid_${it.id}" }) { deal ->
                        val rawOriginal = allDeals.firstOrNull { it.id == deal.id } ?: deal
                        AdminDealRow(
                            deal = deal,
                            language = language,
                            onPreview = { previewTarget = AdminPreviewTarget.Deal(deal) },
                            onTogglePublish = { onSaveDeal(rawOriginal.copy(isPublished = !rawOriginal.isPublished)) },
                            onToggleLinkApproval = { onSaveDeal(rawOriginal.copy(isLinkApproved = !rawOriginal.isLinkApproved)) },
                            onRevertLink = {
                                val prev = rawOriginal.previousTargetUrl.trim()
                                if (prev.isNotBlank()) {
                                    onSaveDeal(
                                        rawOriginal.copy(
                                            targetUrl = prev,
                                            previousTargetUrl = rawOriginal.targetUrl.trim()
                                        )
                                    )
                                }
                            },
                            onEdit = {
                                editingDeal = rawOriginal
                                showDealDialog = true
                            },
                            onDelete = { deletingDeal = rawOriginal }
                        )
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
                                            val locDeal = deal.localized(language)
                                            shareToSocialTarget(
                                                context = context,
                                                clipboard = clipboard,
                                                target = SocialShareTarget.SYSTEM_CHOOSER,
                                                title = locDeal.title,
                                                summary = locDeal.summary,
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

    if (showDealDialog) {
        AdminDealEditorDialog(
            initialDeal = editingDeal,
            language = language,
            onDismiss = { showDealDialog = false },
            onSave = { updated ->
                onSaveDeal(updated)
                showDealDialog = false
            }
        )
    }

    previewTarget?.let { target ->
        AdminItemPreviewDialog(
            target = target,
            language = language,
            allDeals = allDeals,
            activeAds = emptyList(),
            socialChannels = emptyList(),
            onDismiss = { previewTarget = null },
            onEdit = {
                previewTarget = null
                if (target is AdminPreviewTarget.Deal) {
                    editingDeal = allDeals.firstOrNull { it.id == target.item.id } ?: target.item
                    showDealDialog = true
                }
            },
            onPrimaryAction = {
                previewTarget = null
                if (target is AdminPreviewTarget.Deal) {
                    onDealClick(target.item)
                }
            },
            primaryActionLabel = PortalText.tr(language, "Відкрити сторінку", "Seite öffnen", "Open page", "פתח דף", "Ouvrir", "Открыть страницу"),
            onShowMessage = onShowMessage
        )
    }

    deletingDeal?.let { deal ->
        AlertDialog(
            onDismissRequest = { deletingDeal = null },
            title = {
                Text(PortalText.tr(language, "Видалити новину?", "Eintrag löschen?", "Delete item?", "למחוק?", "Supprimer ?", "Удалить новость?"))
            },
            text = { Text(deal.title) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteDeal(deal.id)
                        deletingDeal = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(PortalText.tr(language, "Видалити", "Löschen", "Delete", "מחק", "Supprimer", "Удалить"))
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingDeal = null }) {
                    Text(PortalText.tr(language, "Скасувати", "Abbrechen", "Cancel", "ביטול", "Annuler", "Отмена"))
                }
            }
        )
    }
}
