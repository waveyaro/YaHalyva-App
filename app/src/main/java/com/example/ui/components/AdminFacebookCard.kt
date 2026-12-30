package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RssFeed
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.FacebookAutopostConfig
import com.example.data.model.FacebookPostDraft
import com.example.data.model.PortalLanguage
import com.example.ui.FacebookPostFormatter
import com.example.ui.PortalText

private val FacebookBlue = Color(0xFF1877F2)

@Composable
fun AdminFacebookCard(
    config: FacebookAutopostConfig,
    language: PortalLanguage,
    onSaveConfig: (FacebookAutopostConfig) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var enabled by remember { mutableStateOf(config.enabled) }
    var pageUrl by remember { mutableStateOf(config.pageUrl) }
    var groupUrl by remember { mutableStateOf(config.groupUrl) }
    var hashtags by remember { mutableStateOf(config.defaultHashtags) }
    var incDeals by remember { mutableStateOf(config.includeDeals) }
    var incAid by remember { mutableStateOf(config.includeAid) }
    var incYaTech by remember { mutableStateOf(config.includeYaTech) }
    var incYaGame by remember { mutableStateOf(config.includeYaGame) }
    var showSampleDialog by remember { mutableStateOf(false) }

    LaunchedEffect(config) {
        enabled = config.enabled
        pageUrl = config.pageUrl
        groupUrl = config.groupUrl
        hashtags = config.defaultHashtags
        incDeals = config.includeDeals
        incAid = config.includeAid
        incYaTech = config.includeYaTech
        incYaGame = config.includeYaGame
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, FacebookBlue.copy(alpha = 0.42f)),
        modifier = Modifier.fillMaxWidth()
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
                    imageVector = Icons.Rounded.Public,
                    contentDescription = null,
                    tint = FacebookBlue
                )
                Text(
                    text = PortalText.tr(
                        language,
                        uk = "Facebook (Meta) — Автопостинг і група",
                        de = "Facebook (Meta) — Autoposting & Gruppe",
                        en = "Facebook (Meta) — Autopost & Group",
                        he = "Facebook (Meta) — פרסום אוטומטי וקבוצה",
                        fr = "Facebook (Meta) — Autopost & Groupe",
                        ru = "Facebook (Meta) — Автопостинг и группа"
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = PortalText.tr(
                    language,
                    uk = "Meta дозволяє автопостинг лише на публічні Сторінки (Facebook Page). Підключіть rss-facebook.xml у Make.com або Zapier — усі 4 розділи публікуватимуться автоматично, а у прив'язану Групу пост копіюється в один клік.",
                    de = "Meta erlaubt Autoposting nur für öffentliche Seiten. Verbinden Sie rss-facebook.xml in Make.com oder Zapier; für die Gruppe gibt es 1-Klick-Post-Kopien.",
                    en = "Meta supports autoposting only for public Facebook Pages. Connect rss-facebook.xml in Make.com or Zapier for all 4 sections, and use 1-tap copy for your linked Group.",
                    he = "Meta תומכת בפרסום אוטומטי רק בדפי Facebook ציבוריים. חברו את rss-facebook.xml ב-Make או Zapier, והעתיקו לקבוצה בלחיצה אחת.",
                    fr = "Meta autorise l'autopost uniquement sur les Pages publiques. Connectez rss-facebook.xml dans Make ou Zapier, et copiez en 1 clic pour le Groupe.",
                    ru = "Meta разрешает автопостинг только на публичные Страницы (Facebook Page). Подключите rss-facebook.xml в Make.com или Zapier — все 4 раздела будут выходить автоматически, а в привязанную Группу пост копируется в один клик."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        FacebookPostFormatter.copyToClipboard(context, "YaHalyava Facebook RSS", FacebookAutopostConfig.RSS_FEED_URL)
                        onShowMessage(
                            PortalText.tr(
                                language,
                                uk = "Скопійовано: ${FacebookAutopostConfig.RSS_FEED_URL}",
                                de = "Kopiert: ${FacebookAutopostConfig.RSS_FEED_URL}",
                                en = "Copied: ${FacebookAutopostConfig.RSS_FEED_URL}",
                                he = "הועתק: ${FacebookAutopostConfig.RSS_FEED_URL}",
                                fr = "Copié : ${FacebookAutopostConfig.RSS_FEED_URL}",
                                ru = "Скопировано: ${FacebookAutopostConfig.RSS_FEED_URL}"
                            )
                        )
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("admin_fb_copy_rss_btn")
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        PortalText.tr(language, "Копіювати RSS", "RSS kopieren", "Copy RSS", "העתק RSS", "Copier RSS", "Копировать RSS"),
                        maxLines = 1
                    )
                }

                OutlinedButton(
                    onClick = { openExternalUrl(context, FacebookAutopostConfig.RSS_FEED_URL, onShowMessage) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("admin_fb_open_rss_btn")
                ) {
                    Icon(Icons.Rounded.RssFeed, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("RSS", maxLines = 1)
                }

                OutlinedButton(
                    onClick = { openExternalUrl(context, FacebookAutopostConfig.MAKE_URL, onShowMessage) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("admin_fb_make_btn")
                ) {
                    Text("Make.com", maxLines = 1)
                }

                OutlinedButton(
                    onClick = { openExternalUrl(context, FacebookAutopostConfig.ZAPIER_URL, onShowMessage) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("admin_fb_zapier_btn")
                ) {
                    Text("Zapier", maxLines = 1)
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = PortalText.tr(
                        language,
                        uk = "Пам'ятка полів Make / Zapier:\nFeed: rss-facebook.xml • Message ← description • Link ← link • Photo ← enclosure / media:content",
                        de = "Make / Zapier Felder:\nFeed: rss-facebook.xml • Message ← description • Link ← link • Photo ← enclosure / media:content",
                        en = "Make / Zapier mapping:\nFeed: rss-facebook.xml • Message ← description • Link ← link • Photo ← enclosure / media:content",
                        he = "שדות ל-Make / Zapier:\nFeed: rss-facebook.xml • Message ← description • Link ← link • Photo ← enclosure / media:content",
                        fr = "Champs Make / Zapier :\nFeed : rss-facebook.xml • Message ← description • Link ← link • Photo ← enclosure / media:content",
                        ru = "Памятка полей Make / Zapier:\nFeed: rss-facebook.xml • Message ← description • Link ← link • Photo ← enclosure / media:content"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = PortalText.tr(
                        language,
                        uk = "Увімкнути блок Facebook (соцмережі)",
                        de = "Facebook-Block aktivieren",
                        en = "Enable Facebook links & block",
                        he = "הפעל בלוק Facebook",
                        fr = "Activer le bloc Facebook",
                        ru = "Включить блок Facebook (соцсети)"
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = enabled,
                    onCheckedChange = { enabled = it },
                    modifier = Modifier.testTag("admin_fb_enabled_toggle")
                )
            }

            OutlinedTextField(
                value = pageUrl,
                onValueChange = { pageUrl = it },
                singleLine = true,
                label = {
                    Text(
                        PortalText.tr(
                            language,
                            uk = "URL Сторінки Facebook (https://facebook.com/...)",
                            de = "Facebook-Seiten-URL",
                            en = "Facebook Page URL (HTTPS)",
                            he = "כתובת עמוד Facebook",
                            fr = "URL de la Page Facebook",
                            ru = "URL Страницы Facebook (https://facebook.com/...)"
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_fb_page_url_input")
            )

            OutlinedTextField(
                value = groupUrl,
                onValueChange = { groupUrl = it },
                singleLine = true,
                label = {
                    Text(
                        PortalText.tr(
                            language,
                            uk = "URL прив'язаної Групи Facebook",
                            de = "Verknüpfte Facebook-Gruppen-URL",
                            en = "Linked Facebook Group URL (HTTPS)",
                            he = "כתובת קבוצת Facebook מקושרת",
                            fr = "URL du Groupe Facebook lié",
                            ru = "URL привязанной Группы Facebook"
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_fb_group_url_input")
            )

            OutlinedTextField(
                value = hashtags,
                onValueChange = { hashtags = it.take(180) },
                singleLine = true,
                label = {
                    Text(
                        PortalText.tr(
                            language,
                            uk = "Додаткові хештеги",
                            de = "Zusätzliche Hashtags",
                            en = "Default hashtags",
                            he = "האשטגים קבועים",
                            fr = "Hashtags par défaut",
                            ru = "Дополнительные хештеги"
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_fb_hashtags_input")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = incDeals,
                    onClick = { incDeals = !incDeals },
                    label = { Text(PortalText.tr(language, "Акції", "Deals", "Deals", "מבצעים", "Offres", "Акции")) }
                )
                FilterChip(
                    selected = incAid,
                    onClick = { incAid = !incAid },
                    label = { Text(PortalText.tr(language, "Допомога", "Hilfe", "Aid", "עזרה", "Aide", "Помощь")) }
                )
                FilterChip(
                    selected = incYaTech,
                    onClick = { incYaTech = !incYaTech },
                    label = { Text("YaTech") }
                )
                FilterChip(
                    selected = incYaGame,
                    onClick = { incYaGame = !incYaGame },
                    label = { Text("YaGame") }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        val cleanPage = pageUrl.trim()
                        val cleanGroup = groupUrl.trim()
                        if (!FacebookAutopostConfig.isValidFacebookUrl(cleanPage)) {
                            onShowMessage(
                                PortalText.tr(
                                    language,
                                    uk = "URL Сторінки має бути https://facebook.com/...",
                                    de = "Seiten-URL muss https://facebook.com/... sein",
                                    en = "Page URL must be https://facebook.com/...",
                                    he = "כתובת העמוד חייבת להיות https://facebook.com/...",
                                    fr = "L'URL de la Page doit commencer par https://facebook.com/...",
                                    ru = "URL Страницы должен начинаться с https://facebook.com/..."
                                )
                            )
                            return@Button
                        }
                        if (!FacebookAutopostConfig.isValidFacebookUrl(cleanGroup)) {
                            onShowMessage(
                                PortalText.tr(
                                    language,
                                    uk = "URL Групи має бути https://facebook.com/groups/...",
                                    de = "Gruppen-URL muss https://facebook.com/groups/... sein",
                                    en = "Group URL must be https://facebook.com/groups/...",
                                    he = "כתובת הקבוצה חייבת להיות https://facebook.com/groups/...",
                                    fr = "L'URL du Groupe doit commencer par https://facebook.com/groups/...",
                                    ru = "URL Группы должен начинаться с https://facebook.com/groups/..."
                                )
                            )
                            return@Button
                        }
                        val next = FacebookAutopostConfig(
                            enabled = enabled,
                            pageUrl = cleanPage,
                            groupUrl = cleanGroup,
                            defaultHashtags = hashtags,
                            includeDeals = incDeals,
                            includeAid = incAid,
                            includeYaTech = incYaTech,
                            includeYaGame = incYaGame
                        ).normalized()
                        onSaveConfig(next)
                        onShowMessage(
                            PortalText.tr(
                                language,
                                uk = "Налаштування Facebook збережено!",
                                de = "Facebook-Einstellungen gespeichert!",
                                en = "Facebook settings saved!",
                                he = "הגדרות Facebook נשמרו!",
                                fr = "Paramètres Facebook enregistrés !",
                                ru = "Настройки Facebook сохранены!"
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FacebookBlue,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("admin_fb_save_btn")
                ) {
                    Text(
                        PortalText.tr(language, "Зберегти", "Speichern", "Save", "שמור", "Enregistrer", "Сохранить"),
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = { showSampleDialog = true },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("admin_fb_sample_post_btn")
                ) {
                    Text(
                        PortalText.tr(language, "Тест поста", "Test-Post", "Sample post", "פוסט לדוגמה", "Aperçu", "Тест поста"),
                        maxLines = 1
                    )
                }

                if (pageUrl.trim().isNotEmpty() && FacebookAutopostConfig.isValidFacebookUrl(pageUrl)) {
                    OutlinedButton(
                        onClick = { openExternalUrl(context, pageUrl.trim(), onShowMessage) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("admin_fb_open_page_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }

                if (groupUrl.trim().isNotEmpty() && FacebookAutopostConfig.isValidFacebookUrl(groupUrl)) {
                    OutlinedButton(
                        onClick = { openExternalUrl(context, groupUrl.trim(), onShowMessage) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("admin_fb_open_group_btn")
                    ) {
                        Icon(Icons.Rounded.Group, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }

    if (showSampleDialog) {
        FacebookPostDraftDialog(
            draft = FacebookPostFormatter.sampleYaGameDraft(),
            config = FacebookAutopostConfig(
                enabled = enabled,
                pageUrl = pageUrl,
                groupUrl = groupUrl,
                defaultHashtags = hashtags,
                includeDeals = incDeals,
                includeAid = incAid,
                includeYaTech = incYaTech,
                includeYaGame = incYaGame
            ).normalized(),
            language = language,
            onShowMessage = onShowMessage,
            onDismiss = { showSampleDialog = false }
        )
    }
}

@Composable
fun FacebookPostDraftDialog(
    draft: FacebookPostDraft,
    config: FacebookAutopostConfig,
    language: PortalLanguage,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var text by remember(draft, config) {
        mutableStateOf(FacebookPostFormatter.format(draft, config))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = PortalText.tr(
                    language,
                    uk = "Пост для Facebook (YaHalyava)",
                    de = "Facebook-Beitrag (YaHalyava)",
                    en = "Facebook Post (YaHalyava)",
                    he = "פוסט ל-Facebook (YaHalyava)",
                    fr = "Post Facebook (YaHalyava)",
                    ru = "Пост для Facebook (YaHalyava)"
                ),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    minLines = 7,
                    maxLines = 12,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("fb_post_draft_textfield")
                )

                Button(
                    onClick = {
                        FacebookPostFormatter.copyToClipboard(context, "YaHalyava Facebook Post", text)
                        onShowMessage(
                            PortalText.tr(
                                language,
                                uk = "Текст поста скопійовано!",
                                de = "Beitragstext kopiert!",
                                en = "Post text copied!",
                                he = "טקסט הפוסט הועתק!",
                                fr = "Texte du post copié !",
                                ru = "Текст поста скопирован!"
                            )
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("fb_post_copy_btn")
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        PortalText.tr(
                            language,
                            uk = "Скопіювати пост",
                            de = "Beitrag kopieren",
                            en = "Copy post",
                            he = "העתק פוסט",
                            fr = "Copier le post",
                            ru = "Скопировать пост"
                        )
                    )
                }

                if (config.groupUrl.isNotBlank()) {
                    OutlinedButton(
                        onClick = {
                            FacebookPostFormatter.copyToClipboard(context, "YaHalyava Facebook Post", text)
                            openExternalUrl(context, config.groupUrl, onShowMessage)
                            onShowMessage(
                                PortalText.tr(
                                    language,
                                    uk = "Скопійовано! Вставте пост у Групу Facebook.",
                                    de = "Kopiert! In Facebook-Gruppe einfügen.",
                                    en = "Copied! Paste into your Facebook Group.",
                                    he = "הועתק! הדביקו בקבוצת Facebook.",
                                    fr = "Copié ! Collez dans votre Groupe Facebook.",
                                    ru = "Скопировано! Вставьте пост в Группу Facebook."
                                )
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("fb_post_open_group_btn")
                    ) {
                        Icon(Icons.Rounded.Group, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            PortalText.tr(
                                language,
                                uk = "Скопіювати і відкрити Групу",
                                de = "Kopieren & Gruppe öffnen",
                                en = "Copy & open Group",
                                he = "העתק ופתח קבוצה",
                                fr = "Copier et ouvrir le Groupe",
                                ru = "Скопировать и открыть Группу"
                            )
                        )
                    }
                }

                if (config.pageUrl.isNotBlank()) {
                    OutlinedButton(
                        onClick = {
                            FacebookPostFormatter.copyToClipboard(context, "YaHalyava Facebook Post", text)
                            openExternalUrl(context, config.pageUrl, onShowMessage)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("fb_post_open_page_btn")
                    ) {
                        Icon(Icons.Rounded.Public, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            PortalText.tr(
                                language,
                                uk = "Скопіювати і відкрити Сторінку",
                                de = "Kopieren & Seite öffnen",
                                en = "Copy & open Page",
                                he = "העתק ופתח עמוד",
                                fr = "Copier et ouvrir la Page",
                                ru = "Скопировать и открыть Страницу"
                            )
                        )
                    }
                }

                OutlinedButton(
                    onClick = {
                        FacebookPostFormatter.copyToClipboard(context, "YaHalyava Facebook Post", text)
                        openExternalUrl(context, FacebookPostFormatter.buildSharerUrl(draft), onShowMessage)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("fb_post_sharer_btn")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        PortalText.tr(
                            language,
                            uk = "Поділитися (Facebook Share)",
                            de = "Teilen (Facebook Share)",
                            en = "Share on Facebook",
                            he = "שתף ב-Facebook",
                            fr = "Partager sur Facebook",
                            ru = "Поделиться (Facebook Share)"
                        )
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(PortalText.tr(language, "Закрити", "Schließen", "Close", "סגור", "Fermer", "Закрыть"))
            }
        }
    )
}

private fun openExternalUrl(
    context: Context,
    url: String,
    onShowMessage: (String) -> Unit
) {
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }.onFailure {
        onShowMessage("Не вдалося відкрити посилання на цьому пристрої")
    }
}
