package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.QuestionMark
import androidx.compose.material.icons.rounded.RssFeed
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.PortalLanguage
import com.example.data.model.SocialChannelEntity
import com.example.data.model.SocialPlatformKey
import com.example.ui.PortalText

private const val SUPPORT_EMAIL = "waveyaro@gmail.com"
private const val FAQ_URL = "https://yahalyva.pp.ua/guides/faq.html"
private const val RSS_URL = "https://yahalyva.pp.ua/rss.xml"

@Composable
fun SupportHelpFab(
    language: PortalLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val label = PortalText.tr(
        language,
        uk = "Підтримка та допомога",
        de = "Support & Hilfe",
        en = "Support & Help",
        he = "תמיכה ועזרה",
        fr = "Support et aide",
        ru = "Поддержка и помощь"
    )
    Surface(
        shape = CircleShape,
        border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.72f)),
        shadowElevation = 4.dp,
        color = Color.Transparent,
        modifier = modifier
    ) {
        FloatingActionButton(
            onClick = onClick,
            shape = CircleShape,
            containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.94f),
            contentColor = MaterialTheme.colorScheme.onSecondary,
            elevation = FloatingActionButtonDefaults.elevation(
                defaultElevation = 0.dp,
                pressedElevation = 2.dp
            ),
            modifier = Modifier
                .size(48.dp)
                .testTag("support_help_fab")
        ) {
            Icon(
                imageVector = Icons.Rounded.QuestionMark,
                contentDescription = label,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupportHelpSheet(
    language: PortalLanguage,
    socialChannels: List<SocialChannelEntity>,
    isScreenProtectionActive: Boolean,
    onOpenFeedback: () -> Unit,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val telegramUrl = remember(socialChannels) {
        socialChannels.firstOrNull { ch ->
            val u = ch.url.trim()
            ch.platformKey.equals(SocialPlatformKey.TELEGRAM.name, ignoreCase = true) &&
                u.startsWith("https://t.me/", ignoreCase = true) &&
                u.length > "https://t.me/".length
        }?.url?.trim().orEmpty()
    }

    val openErrorMsg = PortalText.tr(
        language,
        uk = "Не вдалося відкрити посилання на цьому пристрої",
        de = "Link konnte auf diesem Gerät nicht geöffnet werden",
        en = "Could not open the link on this device",
        he = "לא ניתן לפתוח את הקישור במכשיר זה",
        fr = "Impossible d'ouvrir le lien sur cet appareil",
        ru = "Не удалось открыть ссылку на этом устройстве"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        modifier = Modifier.testTag("support_help_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            color = MaterialTheme.colorScheme.secondary,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.QuestionMark,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = PortalText.tr(
                            language,
                            uk = "Підтримка YaHalyava",
                            de = "YaHalyava Support",
                            en = "YaHalyava Support",
                            he = "תמיכה YaHalyava",
                            fr = "Support YaHalyava",
                            ru = "Поддержка YaHalyava"
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = PortalText.tr(
                            language,
                            uk = "Швидкі способи зв'язатися з командою без зайвих реєстрацій",
                            de = "Schneller Kontakt zum Team ohne zusätzliche Registrierung",
                            en = "Quick ways to reach the team without extra sign-ups",
                            he = "דרכים מהירות ליצירת קשר ללא הרשמה נוספת",
                            fr = "Contacter rapidement l'équipe sans inscription",
                            ru = "Быстрые способы связаться с командой без лишних регистраций"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("support_header_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = PortalText.tr(
                            language,
                            uk = "Закрити",
                            de = "Schließen",
                            en = "Close",
                            he = "סגור",
                            fr = "Fermer",
                            ru = "Закрыть"
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Button(
                onClick = {
                    onDismiss()
                    onOpenFeedback()
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("support_open_feedback_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.EditNote,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = PortalText.tr(
                        language,
                        uk = "Написати через форму",
                        de = "Über Formular schreiben",
                        en = "Write via feedback form",
                        he = "שלח הודעה דרך הטופס",
                        fr = "Écrire via le formulaire",
                        ru = "Написать через форму"
                    ),
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            SupportActionOutlineButton(
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.Email,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp)
                    )
                },
                text = PortalText.tr(
                    language,
                    uk = "Прямий Email: $SUPPORT_EMAIL",
                    de = "Direkte E-Mail: $SUPPORT_EMAIL",
                    en = "Direct Email: $SUPPORT_EMAIL",
                    he = "אימייל ישיר: $SUPPORT_EMAIL",
                    fr = "Email direct : $SUPPORT_EMAIL",
                    ru = "Прямой Email: $SUPPORT_EMAIL"
                ),
                testTag = "support_email_btn",
                onClick = {
                    val sent = launchExternalIntent(
                        context = context,
                        intent = Intent(
                            Intent.ACTION_SENDTO,
                            Uri.parse("mailto:$SUPPORT_EMAIL?subject=YaHalyava%20Support")
                        )
                    )
                    if (!sent) onShowMessage(openErrorMsg)
                }
            )

            if (telegramUrl.isNotEmpty()) {
                SupportActionOutlineButton(
                    icon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp)
                        )
                    },
                    text = "Telegram YaHalyava",
                    testTag = "support_telegram_btn",
                    onClick = {
                        val sent = launchExternalIntent(
                            context = context,
                            intent = Intent(Intent.ACTION_VIEW, Uri.parse(telegramUrl))
                        )
                        if (!sent) onShowMessage(openErrorMsg)
                    }
                )
            }

            SupportActionOutlineButton(
                icon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp)
                    )
                },
                text = PortalText.tr(
                    language,
                    uk = "Часті запитання (FAQ)",
                    de = "Häufige Fragen (FAQ)",
                    en = "FAQ",
                    he = "שאלות נפוצות (FAQ)",
                    fr = "Questions fréquentes (FAQ)",
                    ru = "Частые вопросы (FAQ)"
                ),
                testTag = "support_faq_btn",
                onClick = {
                    val sent = launchExternalIntent(
                        context = context,
                        intent = Intent(Intent.ACTION_VIEW, Uri.parse(FAQ_URL))
                    )
                    if (!sent) onShowMessage(openErrorMsg)
                }
            )

            SupportActionOutlineButton(
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.RssFeed,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp)
                    )
                },
                text = PortalText.tr(
                    language,
                    uk = "Підписатися через RSS",
                    de = "Per RSS abonnieren",
                    en = "Subscribe via RSS",
                    he = "הרשמה דרך RSS",
                    fr = "S'abonner via RSS",
                    ru = "Подписаться через RSS"
                ),
                testTag = "support_rss_btn",
                onClick = {
                    val sent = launchExternalIntent(
                        context = context,
                        intent = Intent(Intent.ACTION_VIEW, Uri.parse(RSS_URL))
                    )
                    if (!sent) onShowMessage(openErrorMsg)
                }
            )

            if (isScreenProtectionActive) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = PortalText.tr(
                                language,
                                uk = "У додатку увімкнено системний захист від скріншотів і запису екрана.",
                                de = "In der App ist der Systemschutz gegen Screenshots und Aufnahmen aktiv.",
                                en = "System screenshot and screen-recording protection is active in this app.",
                                he = "הגנת מערכת מפני צילומי מסך והקלטה פעילה באפליקציה.",
                                fr = "La protection contre les captures et l'enregistrement d'écran est active.",
                                ru = "В приложении включена системная защита от скриншотов и записи экрана."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("support_close_btn")
            ) {
                Text(
                    text = PortalText.tr(
                        language,
                        uk = "Закрити",
                        de = "Schließen",
                        en = "Close",
                        he = "סגור",
                        fr = "Fermer",
                        ru = "Закрыть"
                    ),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun SupportActionOutlineButton(
    icon: @Composable () -> Unit,
    text: String,
    testTag: String,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag(testTag)
    ) {
        icon()
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun launchExternalIntent(context: Context, intent: Intent): Boolean {
    return runCatching {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        true
    }.getOrDefault(false)
}
