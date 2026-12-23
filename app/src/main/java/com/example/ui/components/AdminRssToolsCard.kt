package com.example.ui.components

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.RssFeedImporter
import com.example.data.model.DealEntity
import com.example.data.model.PortalLanguage
import com.example.ui.PortalText
import kotlinx.coroutines.launch

private const val RSS_PREFS_NAME = "yahalyava_rss_admin_prefs"
private const val KEY_LAST_RSS_URL = "last_rss_url"
private const val DEFAULT_PROMO_RSS_URL = "https://promoter.in.ua/feed/"
private const val OUTGOING_RSS_URL = "https://yahalyva.pp.ua/rss.xml"

/**
 * Admin-only RSS panel:
 * 1) Share/open YaHalyava's outgoing RSS 2.0 feed (which never leaks unapproved links).
 * 2) Import external RSS/Atom feeds strictly as locked drafts (isLinkApproved = false).
 */
@Composable
fun AdminRssToolsCard(
    language: PortalLanguage,
    existingDeals: List<DealEntity>,
    onSaveDeal: (DealEntity) -> Unit,
    onDeleteDeal: (Long) -> Unit = {},
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val prefs = remember(context) {
        context.getSharedPreferences(RSS_PREFS_NAME, Context.MODE_PRIVATE)
    }

    var rssUrl by remember {
        val saved = prefs.getString(KEY_LAST_RSS_URL, "").orEmpty()
        mutableStateOf(
            if (saved.isBlank() || saved.contains("pravda.com.ua", ignoreCase = true)) {
                DEFAULT_PROMO_RSS_URL
            } else {
                saved
            }
        )
    }
    var publishAsLocked by remember { mutableStateOf(false) }
    var isImporting by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf<String?>(null) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("admin_rss_tools_card"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = PortalText.tr(
                    language,
                    uk = "\uD83D\uDCE1 RSS-стрічка та імпорт",
                    de = "\uD83D\uDCE1 RSS-Feed & Import",
                    en = "\uD83D\uDCE1 RSS Feed & Import",
                    he = "\uD83D\uDCE1 RSS וייבוא",
                    fr = "\uD83D\uDCE1 Flux RSS et import",
                    ru = "\uD83D\uDCE1 RSS-лента и импорт"
                ),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = PortalText.tr(
                        language,
                        uk = "Усі імпортовані акції зберігаються з заблокованим посиланням — користувачі не перейдуть, доки ви не перевірите й не відредагуєте акцію.",
                        de = "Alle importierten Deals werden mit gesperrtem Link gespeichert, bis Sie sie prüfen und freigeben.",
                        en = "All imported deals stay link-locked until you review and approve them.",
                        he = "כל המבצעים המיובאים נשמרים עם קישור נעול עד לבדיקת מנהל.",
                        fr = "Tous les bons plans importés restent verrouillés jusqu'à votre validation.",
                        ru = "Все импортированные акции сохраняются с заблокированной ссылкой — пользователи не смогут перейти, пока вы не отредактируете и не одобрите акцию."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 16.sp
                )
            }

            // Outgoing RSS feed row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { openExternalUrlSafely(context, OUTGOING_RSS_URL) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_open_own_rss"),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp)
                ) {
                    Text(
                        text = PortalText.tr(language, "Наш RSS", "Unser RSS", "Our RSS", "RSS", "Notre RSS", "Наш RSS"),
                        maxLines = 1,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = OUTGOING_RSS_URL,
                        modifier = Modifier.size(16.dp)
                    )
                }
                OutlinedButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(OUTGOING_RSS_URL))
                        onShowMessage(
                            PortalText.tr(
                                language,
                                "Скопійовано: $OUTGOING_RSS_URL",
                                "Kopiert: $OUTGOING_RSS_URL",
                                "Copied: $OUTGOING_RSS_URL",
                                "הועתק: $OUTGOING_RSS_URL",
                                "Copié : $OUTGOING_RSS_URL",
                                "Скопировано: $OUTGOING_RSS_URL"
                            )
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_copy_own_rss"),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = PortalText.tr(language, "Копіювати", "Kopieren", "Copy", "העתק", "Copier", "Копировать"),
                        maxLines = 1,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Incoming RSS URL input
            OutlinedTextField(
                value = rssUrl,
                onValueChange = { rssUrl = it },
                label = {
                    Text(
                        PortalText.tr(
                            language,
                            "URL зовнішньої RSS/Atom-стрічки",
                            "Externe RSS/Atom-URL",
                            "External RSS/Atom URL",
                            "כתובת RSS חיצונית",
                            "URL RSS/Atom externe",
                            "URL внешней RSS/Atom-ленты"
                        )
                    )
                },
                placeholder = { Text(DEFAULT_PROMO_RSS_URL) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_rss_url_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        rssUrl = DEFAULT_PROMO_RSS_URL
                        prefs.edit().putString(KEY_LAST_RSS_URL, DEFAULT_PROMO_RSS_URL).apply()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_rss_preset_promoter"),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Text(text = "🎁 Promoter", maxLines = 1, fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = {
                        val aidUrl = "https://to4ka.fun/category/novyny/feed/"
                        rssUrl = aidUrl
                        prefs.edit().putString(KEY_LAST_RSS_URL, aidUrl).apply()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_rss_preset_to4ka"),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Text(text = "🤝 to4ka.fun", maxLines = 1, fontWeight = FontWeight.SemiBold)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = PortalText.tr(
                        language,
                        uk = "Одразу показувати в стрічці з замком \uD83D\uDD12 (інакше — чернетка)",
                        de = "Sofort gesperrt anzeigen (sonst Entwurf)",
                        en = "Show immediately as locked \uD83D\uDD12 (else draft)",
                        he = "הצג מיד כנעול (אחרת טיוטה)",
                        fr = "Afficher verrouillé (sinon brouillon)",
                        ru = "Сразу показывать с замком \uD83D\uDD12 (иначе — черновик)"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )
                Switch(
                    checked = publishAsLocked,
                    onCheckedChange = { publishAsLocked = it },
                    modifier = Modifier.testTag("admin_rss_publish_locked_switch")
                )
            }

            Button(
                onClick = {
                    val trimmed = rssUrl.trim()
                    if (trimmed.isBlank()) {
                        statusText = PortalText.tr(
                            language,
                            "Введіть https:// посилання на RSS-стрічку",
                            "Bitte RSS-URL eingeben",
                            "Enter an https:// RSS feed URL",
                            "הזן כתובת RSS",
                            "Saisissez une URL RSS",
                            "Введите https:// ссылку на RSS-ленту"
                        )
                        return@Button
                    }
                    prefs.edit().putString(KEY_LAST_RSS_URL, trimmed).apply()
                    isImporting = true
                    statusText = null
                    scope.launch {
                        val existingKeys = existingDeals.mapNotNull {
                            it.syncKey.takeIf { key -> key.isNotBlank() }
                        }.toSet()
                        val result = RssFeedImporter.fetchAndBuildDeals(
                            feedUrl = trimmed,
                            existingSyncKeys = existingKeys,
                            publishAsLocked = publishAsLocked
                        )
                        isImporting = false
                        result.onSuccess { imported ->
                            imported.deals.forEach { deal -> onSaveDeal(deal) }
                            val msg = PortalText.tr(
                                language,
                                uk = "Готово! Додано ${imported.deals.size} нових (пропущено дублів: ${imported.skippedDuplicates}). Усі посилання заблоковано до вашої перевірки.",
                                de = "Fertig! ${imported.deals.size} neu (${imported.skippedDuplicates} Duplikate). Alle Links bleiben gesperrt.",
                                en = "Done! Added ${imported.deals.size} new (${imported.skippedDuplicates} duplicates). All links are locked.",
                                he = "נוספו ${imported.deals.size} פריטים (כפילויות: ${imported.skippedDuplicates}).",
                                fr = "${imported.deals.size} ajoutés (${imported.skippedDuplicates} doublons). Liens verrouillés.",
                                ru = "Готово! Добавлено ${imported.deals.size} новых (дублей пропущено: ${imported.skippedDuplicates}). Все ссылки заблокированы до вашей проверки."
                            )
                            statusText = msg
                            onShowMessage(msg)
                        }.onFailure { err ->
                            val errMsg = err.message ?: "Помилка завантаження RSS"
                            statusText = errMsg
                            onShowMessage(errMsg)
                        }
                    }
                },
                enabled = !isImporting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("admin_rss_import_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isImporting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = PortalText.tr(
                        language,
                        uk = "Імпортувати RSS (з замком)",
                        de = "RSS importieren (gesperrt)",
                        en = "Import RSS (locked)",
                        he = "ייבא RSS (נעול)",
                        fr = "Importer RSS (verrouillé)",
                        ru = "Импортировать RSS (с замком)"
                    ),
                    fontWeight = FontWeight.SemiBold
                )
            }

            val draftRssDeals = remember(existingDeals) {
                existingDeals.filter {
                    it.id > 0L && it.syncKey.startsWith("rss_") && !it.isPublished && !it.isLinkApproved
                }
            }
            if (draftRssDeals.isNotEmpty()) {
                OutlinedButton(
                    onClick = {
                        draftRssDeals.forEach { onDeleteDeal(it.id) }
                        val msg = PortalText.tr(
                            language,
                            uk = "Видалено чернеток RSS: ${draftRssDeals.size}",
                            de = "RSS-Entwürfe gelöscht: ${draftRssDeals.size}",
                            en = "Deleted RSS drafts: ${draftRssDeals.size}",
                            he = "נמחקו טיוטות RSS: ${draftRssDeals.size}",
                            fr = "Brouillons RSS supprimés : ${draftRssDeals.size}",
                            ru = "Удалено черновиков RSS: ${draftRssDeals.size}"
                        )
                        statusText = msg
                        onShowMessage(msg)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_rss_clear_drafts_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = PortalText.tr(
                            language,
                            uk = "\uD83D\uDDD1\uFE0F Видалити чернетки RSS (${draftRssDeals.size})",
                            de = "\uD83D\uDDD1\uFE0F RSS-Entwürfe löschen (${draftRssDeals.size})",
                            en = "\uD83D\uDDD1\uFE0F Clear RSS drafts (${draftRssDeals.size})",
                            he = "\uD83D\uDDD1\uFE0F מחק טיוטות RSS (${draftRssDeals.size})",
                            fr = "\uD83D\uDDD1\uFE0F Effacer brouillons RSS (${draftRssDeals.size})",
                            ru = "\uD83D\uDDD1\uFE0F Удалить черновики RSS (${draftRssDeals.size})"
                        ),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (!statusText.isNullOrBlank()) {
                Text(
                    text = statusText.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
