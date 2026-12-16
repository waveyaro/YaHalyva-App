package com.example.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.YarPrintSiteSync
import com.example.data.model.PortalLanguage
import com.example.data.model.SocialChannelEntity
import com.example.data.model.SocialChannelType
import com.example.data.model.SocialPlatformKey
import com.example.ui.PortalText
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.DHiveCallGreen
import com.example.ui.theme.EmeraldSecondary
import com.example.ui.theme.FacebookBlue
import com.example.ui.theme.FamilyRadioIndigo
import com.example.ui.theme.InstagramPink
import com.example.ui.theme.TelegramBlue
import com.example.ui.theme.TikTokTeal
import com.example.ui.theme.ViberPurple
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.XSlate
import com.example.ui.theme.YouTubeRed

enum class SocialShareTarget {
    TELEGRAM,
    WHATSAPP,
    VIBER,
    FACEBOOK,
    COPY_POST,
    SYSTEM_CHOOSER
}

fun socialPlatformStyle(platformKey: SocialPlatformKey): Pair<Color, ImageVector> = when (platformKey) {
    SocialPlatformKey.TELEGRAM -> TelegramBlue to Icons.AutoMirrored.Rounded.Send
    SocialPlatformKey.WHATSAPP -> WhatsAppGreen to Icons.AutoMirrored.Rounded.Chat
    SocialPlatformKey.VIBER -> ViberPurple to Icons.Rounded.Forum
    SocialPlatformKey.FACEBOOK -> FacebookBlue to Icons.Rounded.Public
    SocialPlatformKey.INSTAGRAM -> InstagramPink to Icons.Rounded.CameraAlt
    SocialPlatformKey.TIKTOK -> TikTokTeal to Icons.Rounded.MusicNote
    SocialPlatformKey.YOUTUBE -> YouTubeRed to Icons.Rounded.PlayCircle
    SocialPlatformKey.X_TWITTER -> XSlate to Icons.Rounded.Share
    SocialPlatformKey.DHIVE_CALL -> DHiveCallGreen to Icons.Rounded.Call
    SocialPlatformKey.FAMILY_RADIO -> FamilyRadioIndigo to Icons.Rounded.Radio
    SocialPlatformKey.CUSTOM -> CoralPrimary to Icons.Rounded.Public
}

fun buildSocialShareText(
    title: String,
    summary: String,
    url: String,
    promoCode: String = "",
    language: PortalLanguage
): String {
    val cleanTitle = title.trim()
    val cleanSummary = summary.trim().take(240)
    val cleanUrl = url.trim().takeIf {
        it.startsWith("http://", ignoreCase = true) || it.startsWith("https://", ignoreCase = true)
    }.orEmpty()
    val signature = PortalText.tr(
        language,
        uk = "— Прочитано в YaHalyava 🇺🇦",
        de = "— Gelesen auf YaHalyava 🇺🇦",
        en = "— Read on YaHalyava 🇺🇦",
        he = "— נקרא ב-YaHalyava 🇺🇦",
        fr = "— Lu sur YaHalyava 🇺🇦",
        ru = "— Прочитано в YaHalyava 🇺🇦"
    )
    return buildString {
        if (cleanTitle.isNotBlank()) {
            append("🔥 ").append(cleanTitle)
        }
        if (cleanSummary.isNotBlank()) {
            if (isNotEmpty()) append("\n")
            append(cleanSummary)
        }
        if (promoCode.isNotBlank()) {
            if (isNotEmpty()) append("\n")
            append("🎟 ").append(promoCode.trim())
        }
        if (cleanUrl.isNotBlank()) {
            if (isNotEmpty()) append("\n")
            append("🔗 ").append(cleanUrl)
        }
        if (isNotEmpty()) append("\n")
        append(signature)
    }
}

fun shareToSocialTarget(
    context: Context,
    clipboard: ClipboardManager,
    target: SocialShareTarget,
    title: String,
    summary: String,
    url: String,
    promoCode: String = "",
    language: PortalLanguage,
    onShowMessage: (String) -> Unit
) {
    val shareText = buildSocialShareText(
        title = title,
        summary = summary,
        url = url,
        promoCode = promoCode,
        language = language
    )
    val safeUrl = url.trim().takeIf {
        it.startsWith("http://", ignoreCase = true) || it.startsWith("https://", ignoreCase = true)
    } ?: YarPrintSiteSync.localizedSiteUrl(language)

    if (target == SocialShareTarget.COPY_POST) {
        clipboard.setText(AnnotatedString(shareText))
        onShowMessage(
            PortalText.tr(
                language,
                uk = "Текст і посилання скопійовано! Вставляйте в соцмережі 🔥",
                de = "Text & Link kopiert! Jetzt in Social Media teilen 🔥",
                en = "Post text & link copied! Ready for social media 🔥",
                he = "הטקסט והקישור הועתקו! מוכן לשיתוף 🔥",
                fr = "Texte et lien copiés ! Prêt à partager 🔥",
                ru = "Текст и ссылка скопированы! Можно вставлять в соцсети 🔥"
            )
        )
        return
    }

    fun launchChooserFallback() {
        val baseIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title.trim())
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        val chooserTitle = PortalText.tr(
            language,
            uk = "Поділитися через YaHalyava",
            de = "Teilen über YaHalyava",
            en = "Share via YaHalyava",
            he = "שתף דרך YaHalyava",
            fr = "Partager via YaHalyava",
            ru = "Поделиться через YaHalyava"
        )
        try {
            context.startActivity(Intent.createChooser(baseIntent, chooserTitle))
        } catch (_: ActivityNotFoundException) {
            clipboard.setText(AnnotatedString(shareText))
            onShowMessage(
                PortalText.tr(
                    language,
                    uk = "Не знайдено соцмереж — текст скопійовано в буфер!",
                    de = "Keine App gefunden — Text in Zwischenablage kopiert!",
                    en = "No share app found — copied to clipboard!",
                    he = "לא נמצאה אפליקציית שיתוף — הטקסט הועתק!",
                    fr = "Aucune appli trouvée — texte copié !",
                    ru = "Соцсети не найдены — текст скопирован в буфер!"
                )
            )
        }
    }

    fun trySendToPackages(vararg packages: String): Boolean {
        for (pkg in packages) {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                setPackage(pkg)
                putExtra(Intent.EXTRA_SUBJECT, title.trim())
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            try {
                context.startActivity(intent)
                return true
            } catch (_: Exception) {
                // Try next package or fallback
            }
        }
        return false
    }

    when (target) {
        SocialShareTarget.TELEGRAM -> {
            val sentDirect = trySendToPackages(
                "org.telegram.messenger",
                "org.telegram.messenger.web",
                "org.thunderdog.challegram"
            )
            if (!sentDirect) {
                val webUri = "https://t.me/share/url?url=${Uri.encode(safeUrl)}&text=${Uri.encode(shareText)}"
                if (!openExternalUrlSafely(context, webUri)) {
                    launchChooserFallback()
                }
            }
        }

        SocialShareTarget.WHATSAPP -> {
            val sentDirect = trySendToPackages("com.whatsapp", "com.whatsapp.w4b")
            if (!sentDirect) {
                val webUri = "https://api.whatsapp.com/send?text=${Uri.encode(shareText)}"
                if (!openExternalUrlSafely(context, webUri)) {
                    launchChooserFallback()
                }
            }
        }

        SocialShareTarget.VIBER -> {
            val sentDirect = trySendToPackages("com.viber.voip")
            if (!sentDirect) {
                val viberDeepLink = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("viber://forward?text=${Uri.encode(shareText)}")
                )
                try {
                    context.startActivity(viberDeepLink)
                } catch (_: Exception) {
                    launchChooserFallback()
                }
            }
        }

        SocialShareTarget.FACEBOOK -> {
            val sentDirect = trySendToPackages("com.facebook.katana", "com.facebook.lite")
            if (!sentDirect) {
                val webUri = "https://www.facebook.com/sharer/sharer.php?u=${Uri.encode(safeUrl)}&quote=${Uri.encode(shareText)}"
                if (!openExternalUrlSafely(context, webUri)) {
                    launchChooserFallback()
                }
            }
        }

        SocialShareTarget.SYSTEM_CHOOSER -> launchChooserFallback()
        SocialShareTarget.COPY_POST -> Unit
    }
}

fun shareViaDynamicChannel(
    context: Context,
    clipboard: ClipboardManager,
    channel: SocialChannelEntity,
    title: String,
    summary: String,
    url: String,
    promoCode: String,
    language: PortalLanguage,
    onShowMessage: (String) -> Unit
) {
    val platform = SocialPlatformKey.fromName(channel.platformKey)
    when (platform) {
        SocialPlatformKey.TELEGRAM -> shareToSocialTarget(
            context, clipboard, SocialShareTarget.TELEGRAM, title, summary, url, promoCode, language, onShowMessage
        )
        SocialPlatformKey.WHATSAPP -> shareToSocialTarget(
            context, clipboard, SocialShareTarget.WHATSAPP, title, summary, url, promoCode, language, onShowMessage
        )
        SocialPlatformKey.VIBER -> shareToSocialTarget(
            context, clipboard, SocialShareTarget.VIBER, title, summary, url, promoCode, language, onShowMessage
        )
        SocialPlatformKey.FACEBOOK -> shareToSocialTarget(
            context, clipboard, SocialShareTarget.FACEBOOK, title, summary, url, promoCode, language, onShowMessage
        )
        else -> {
            val shareText = buildSocialShareText(title, summary, url, promoCode, language)
            clipboard.setText(AnnotatedString(shareText))
            val openedCustom = if (channel.url.isNotBlank()) {
                openExternalUrlSafely(context, channel.url)
            } else {
                false
            }
            if (openedCustom) {
                onShowMessage(
                    PortalText.tr(
                        language,
                        uk = "Текст скопійовано! Відкриваємо ${channel.title}…",
                        de = "Text kopiert! Öffne ${channel.title}…",
                        en = "Post copied! Opening ${channel.title}…",
                        he = "הטקסט הועתק! פותח את ${channel.title}…",
                        fr = "Texte copié ! Ouverture de ${channel.title}…",
                        ru = "Текст скопирован! Открываем ${channel.title}…"
                    )
                )
            } else {
                shareToSocialTarget(
                    context, clipboard, SocialShareTarget.SYSTEM_CHOOSER, title, summary, url, promoCode, language, onShowMessage
                )
            }
        }
    }
}

@Composable
fun SocialShareSection(
    title: String,
    summary: String,
    url: String,
    promoCode: String = "",
    language: PortalLanguage,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
    socialChannels: List<SocialChannelEntity> = emptyList()
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    val shareChannels = socialChannels.filter {
        it.isVisible && SocialChannelType.fromName(it.channelType) == SocialChannelType.SHARE_SOCIAL
    }
    val messengers = socialChannels.filter {
        it.isVisible && SocialChannelType.fromName(it.channelType) != SocialChannelType.SHARE_SOCIAL
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, EmeraldSecondary.copy(alpha = 0.45f)),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            CoralPrimary.copy(alpha = 0.08f),
                            EmeraldSecondary.copy(alpha = 0.08f)
                        )
                    )
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(CoralPrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = PortalText.tr(
                            language,
                            uk = "Поділитися у соцмережах 📢",
                            de = "In sozialen Netzwerken teilen 📢",
                            en = "Share on Social Media 📢",
                            he = "שתפו ברשתות החברתיות 📢",
                            fr = "Partager sur les réseaux 📢",
                            ru = "Поделиться в соцсетях 📢"
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = PortalText.tr(
                            language,
                            uk = "Хорошу новину та шару в собі не тримай — перешли друзям!",
                            de = "Gute News oder Deals gefunden? Direkt an Freunde weiterleiten!",
                            en = "Found great news or a deal? Send it to your friends right away!",
                            he = "מצאתם כתבה או מתנה שווה? שלחו ישר לחברים!",
                            fr = "Une bonne info ou un bon plan ? Partagez-le avec vos amis !",
                            ru = "Хорошую новость и халяву в одиночку не прячь — скинь друзьям!"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (shareChannels.isEmpty()) {
                    SocialNetworkPill(
                        label = "Telegram",
                        icon = Icons.AutoMirrored.Rounded.Send,
                        accentColor = TelegramBlue,
                        onClick = {
                            shareToSocialTarget(context, clipboard, SocialShareTarget.TELEGRAM, title, summary, url, promoCode, language, onShowMessage)
                        },
                        modifier = Modifier.testTag("share_social_telegram")
                    )
                    SocialNetworkPill(
                        label = "WhatsApp",
                        icon = Icons.AutoMirrored.Rounded.Chat,
                        accentColor = WhatsAppGreen,
                        onClick = {
                            shareToSocialTarget(context, clipboard, SocialShareTarget.WHATSAPP, title, summary, url, promoCode, language, onShowMessage)
                        },
                        modifier = Modifier.testTag("share_social_whatsapp")
                    )
                    SocialNetworkPill(
                        label = "Viber",
                        icon = Icons.Rounded.Forum,
                        accentColor = ViberPurple,
                        onClick = {
                            shareToSocialTarget(context, clipboard, SocialShareTarget.VIBER, title, summary, url, promoCode, language, onShowMessage)
                        },
                        modifier = Modifier.testTag("share_social_viber")
                    )
                    SocialNetworkPill(
                        label = "Facebook",
                        icon = Icons.Rounded.Public,
                        accentColor = FacebookBlue,
                        onClick = {
                            shareToSocialTarget(context, clipboard, SocialShareTarget.FACEBOOK, title, summary, url, promoCode, language, onShowMessage)
                        },
                        modifier = Modifier.testTag("share_social_facebook")
                    )
                } else {
                    shareChannels.forEach { channel ->
                        val platform = SocialPlatformKey.fromName(channel.platformKey)
                        val (accentColor, icon) = socialPlatformStyle(platform)
                        SocialNetworkPill(
                            label = channel.title,
                            icon = icon,
                            accentColor = accentColor,
                            customIconUri = channel.customIconUri,
                            onClick = {
                                shareViaDynamicChannel(
                                    context = context,
                                    clipboard = clipboard,
                                    channel = channel,
                                    title = title,
                                    summary = summary,
                                    url = url,
                                    promoCode = promoCode,
                                    language = language,
                                    onShowMessage = onShowMessage
                                )
                            },
                            modifier = Modifier.testTag("share_social_channel_${channel.id}")
                        )
                    }
                }

                SocialNetworkPill(
                    label = PortalText.tr(language, "Копіювати", "Kopieren", "Copy", "העתק", "Copier", "Копировать"),
                    icon = Icons.Rounded.ContentCopy,
                    accentColor = EmeraldSecondary,
                    onClick = {
                        shareToSocialTarget(
                            context = context,
                            clipboard = clipboard,
                            target = SocialShareTarget.COPY_POST,
                            title = title,
                            summary = summary,
                            url = url,
                            promoCode = promoCode,
                            language = language,
                            onShowMessage = onShowMessage
                        )
                    },
                    modifier = Modifier.testTag("share_social_copy")
                )
            }

            Button(
                onClick = {
                    shareToSocialTarget(
                        context = context,
                        clipboard = clipboard,
                        target = SocialShareTarget.SYSTEM_CHOOSER,
                        title = title,
                        summary = summary,
                        url = url,
                        promoCode = promoCode,
                        language = language,
                        onShowMessage = onShowMessage
                    )
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("share_social_all_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = PortalText.tr(
                        language,
                        uk = "Усі соцмережі (Instagram, Threads, X…)",
                        de = "Alle Apps (Instagram, Threads, X…)",
                        en = "All Social Apps (Instagram, Threads, X…)",
                        he = "כל הרשתות (Instagram, Threads, X…)",
                        fr = "Tous les réseaux (Instagram, Threads, X…)",
                        ru = "Все соцсети (Instagram, Threads, X…)"
                    ),
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            if (messengers.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = PortalText.tr(
                            language,
                            uk = "Прямий зв'язок та месенджери:",
                            de = "Direktkontakt & Messenger:",
                            en = "Direct Contact & Messengers:",
                            he = "יצירת קשר ומסנג'רים:",
                            fr = "Contact direct & messageries :",
                            ru = "Прямая связь и мессенджеры:"
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldSecondary,
                        fontWeight = FontWeight.Bold
                    )
                    messengers.forEach { messenger ->
                        MessengerChannelRow(
                            channel = messenger,
                            language = language,
                            onShowMessage = onShowMessage
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MessengersAndReachCard(
    socialChannels: List<SocialChannelEntity>,
    language: PortalLanguage,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val visible = socialChannels.filter { it.isVisible }
    if (visible.isEmpty()) return

    val context = LocalContext.current
    val messengers = visible.filter {
        SocialChannelType.fromName(it.channelType) != SocialChannelType.SHARE_SOCIAL
    }
    val socials = visible.filter {
        SocialChannelType.fromName(it.channelType) == SocialChannelType.SHARE_SOCIAL
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = PortalText.tr(
                    language,
                    uk = "Зв'язок, месенджери та соцмережі 📲",
                    de = "Kontakt, Messenger & Social Media 📲",
                    en = "Contact, Messengers & Socials 📲",
                    he = "קשר, מסנג'רים ורשתות חברתיות 📲",
                    fr = "Contact, messageries & réseaux 📲",
                    ru = "Связь, мессенджеры и соцсети 📲"
                ),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )

            if (messengers.isNotEmpty()) {
                messengers.forEach { messenger ->
                    MessengerChannelRow(
                        channel = messenger,
                        language = language,
                        onShowMessage = onShowMessage
                    )
                }
            }

            if (socials.isNotEmpty()) {
                val clipboard = LocalClipboardManager.current
                Text(
                    text = PortalText.tr(
                        language,
                        uk = "Поділитися додатком для більшого охоплення:",
                        de = "App für mehr Reichweite teilen:",
                        en = "Share app for bigger reach:",
                        he = "שתפו את האפליקציה לחשיפה גדולה יותר:",
                        fr = "Partagez l'appli pour plus de portée :",
                        ru = "Поделиться приложением для большего охвата:"
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    socials.forEach { channel ->
                        val platform = SocialPlatformKey.fromName(channel.platformKey)
                        val (accentColor, icon) = socialPlatformStyle(platform)
                        SocialNetworkPill(
                            label = channel.title,
                            icon = icon,
                            accentColor = accentColor,
                            customIconUri = channel.customIconUri,
                            onClick = {
                                shareViaDynamicChannel(
                                    context = context,
                                    clipboard = clipboard,
                                    channel = channel,
                                    title = "YaHalyava — ${PortalText.tr(language, "Шара, знижки та новини", "Gratis-Deals & News", "Freebies, Deals & News", "מתנות, מבצעים וחדשות", "Bons plans & actus", "Халява, скидки и новости")}",
                                    summary = PortalText.tr(
                                        language,
                                        uk = "Знижки, подарунки, промокоди й український гумор в одному додатку!",
                                        de = "Gratisproben, Gutscheine & Humor in einer App!",
                                        en = "Freebies, promo codes & Ukrainian humor in one app!",
                                        he = "מתנות, קופונים והומור אוקראיני באפליקציה אחת!",
                                        fr = "Bons plans, codes promo et humour dans une seule appli !",
                                        ru = "Акции, подарки, промокоды и украинский юмор в одном приложении!"
                                    ),
                                    url = YarPrintSiteSync.localizedSiteUrl(language),
                                    promoCode = "",
                                    language = language,
                                    onShowMessage = onShowMessage
                                )
                            },
                            modifier = Modifier.testTag("home_social_pill_${channel.id}")
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MessengerChannelRow(
    channel: SocialChannelEntity,
    language: PortalLanguage,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val platform = SocialPlatformKey.fromName(channel.platformKey)
    val channelType = SocialChannelType.fromName(channel.channelType)
    val isCallsOnly = channel.callsOnly || channelType == SocialChannelType.CALL_ONLY_MESSENGER
    val (accentColor, icon) = socialPlatformStyle(platform)

    Surface(
        onClick = {
            if (!openExternalUrlSafely(context, channel.url)) {
                onShowMessage(
                    PortalText.tr(
                        language,
                        uk = "Не вдалося відкрити посилання: ${channel.url}",
                        de = "Link konnte nicht geöffnet werden",
                        en = "Could not open link",
                        he = "לא ניתן לפתוח את הקישור",
                        fr = "Impossible d'ouvrir le lien",
                        ru = "Не удалось открыть ссылку: ${channel.url}"
                    )
                )
            }
        },
        shape = RoundedCornerShape(14.dp),
        color = accentColor.copy(alpha = 0.11f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f)),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .testTag("messenger_channel_${channel.id}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (channel.customIconUri.isNotBlank()) {
                CustomIconOrEmoji(
                    customIconUri = channel.customIconUri,
                    fallbackEmoji = "",
                    contentDescription = channel.title,
                    sizeDp = 34
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(accentColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = channel.title,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = channel.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (isCallsOnly) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = AmberGold
                        ) {
                            Text(
                                text = PortalText.tr(
                                    language,
                                    uk = "Тільки дзвінки",
                                    de = "Nur Anrufe",
                                    en = "Calls Only",
                                    he = "שיחות בלבד",
                                    fr = "Appels seuls",
                                    ru = "Только звонки"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF1A1C1E),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                if (channel.subtitle.isNotBlank()) {
                    Text(
                        text = channel.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = channel.url,
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                contentDescription = channel.title,
                tint = accentColor,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun SocialNetworkPill(
    label: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    customIconUri: String = ""
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = accentColor.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f)),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (customIconUri.isNotBlank()) {
                CustomIconOrEmoji(
                    customIconUri = customIconUri,
                    fallbackEmoji = "",
                    contentDescription = label,
                    sizeDp = 18
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
