package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AccountAccessStatus
import com.example.data.model.AdvertiserEntity
import com.example.data.model.DealBadge
import com.example.data.model.DealEntity
import com.example.data.model.GiveawayEntity
import com.example.data.model.GiveawayEntryEntity
import com.example.data.model.PortalLanguage
import com.example.data.model.SubmissionStatus
import com.example.data.model.UserAccountEntity
import com.example.data.model.UserSubmissionEntity
import com.example.ui.PortalText
import com.example.ui.theme.EmeraldSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun AdminCommunityPreviewDialog(
    target: AdminPreviewTarget,
    language: PortalLanguage,
    onDismiss: () -> Unit,
    onEdit: (() -> Unit)?,
    primaryActionLabel: String?,
    onPrimaryAction: (() -> Unit)?,
    onShowMessage: (String) -> Unit
) {
    when (target) {
        is AdminPreviewTarget.User -> {
            val user = target.item
            val isActive = user.accessStatus() == AccountAccessStatus.ACTIVE
            AdminPreviewShellDialog(
                title = user.fullName,
                subtitle = "🪙 ${user.bonusPoints} • 🔥 ${user.checkInStreak}д",
                statusLabel = if (isActive) PortalText.tr(language, "Активний", "Aktiv", "Active", "פעיל", "Actif", "Активен")
                else PortalText.tr(language, "Обмежено", "Gesperrt", "Restricted", "מוגבל", "Restreint", "Ограничен"),
                isStatusPositive = isActive,
                language = language,
                onDismiss = onDismiss,
                onEdit = onEdit,
                primaryActionLabel = primaryActionLabel,
                onPrimaryAction = onPrimaryAction,
                testTag = "admin_preview_dialog_user"
            ) {
                UserPreviewContent(user = user, language = language, onShowMessage = onShowMessage)
            }
        }

        is AdminPreviewTarget.Advertiser -> {
            val adv = target.item
            val isActive = adv.accessStatus() == AccountAccessStatus.ACTIVE
            AdminPreviewShellDialog(
                title = adv.companyName,
                subtitle = adv.email,
                statusLabel = if (isActive) PortalText.tr(language, "Активний", "Aktiv", "Active", "פעיל", "Actif", "Активен")
                else PortalText.tr(language, "Обмежено", "Gesperrt", "Restricted", "מוגבל", "Restreint", "Ограничен"),
                isStatusPositive = isActive,
                language = language,
                onDismiss = onDismiss,
                onEdit = onEdit,
                primaryActionLabel = primaryActionLabel,
                onPrimaryAction = onPrimaryAction,
                testTag = "admin_preview_dialog_advertiser"
            ) {
                AdvertiserPreviewContent(advertiser = adv, language = language)
            }
        }

        is AdminPreviewTarget.Submission -> {
            val sub = target.item
            val status = SubmissionStatus.fromName(sub.status)
            val previewDeal = remember(sub) {
                DealEntity(
                    id = -sub.id,
                    title = sub.title,
                    summary = sub.summary,
                    description = sub.description.ifBlank { sub.summary },
                    category = sub.category,
                    badge = DealBadge.NEU.name,
                    brandName = sub.brandName.ifBlank { sub.authorName },
                    promoCode = sub.promoCode,
                    targetUrl = sub.targetUrl,
                    imageUri = sub.imageUri.ifBlank { "drawable:img_deal_samples" },
                    isPublished = status == SubmissionStatus.APPROVED,
                    createdAt = sub.createdAt
                )
            }
            AdminFullScreenDealPreviewDialog(
                deal = previewDeal,
                language = language,
                subtitle = "${sub.authorName} • ${sub.authorContact}",
                statusLabel = status.label(language),
                isStatusPositive = status == SubmissionStatus.APPROVED,
                activeAds = emptyList(),
                socialChannels = emptyList(),
                onDismiss = onDismiss,
                onEdit = onEdit,
                primaryActionLabel = primaryActionLabel,
                onPrimaryAction = onPrimaryAction,
                onShowMessage = onShowMessage,
                testTag = "admin_preview_dialog_submission"
            )
        }

        is AdminPreviewTarget.Giveaway -> {
            val gw = target.item
            AdminPreviewShellDialog(
                title = "${gw.emoji} ${gw.title}",
                subtitle = gw.drawDateLabel,
                statusLabel = if (gw.isActive) PortalText.tr(language, "Активний", "Aktiv", "Active", "פעיל", "Actif", "Активен")
                else PortalText.tr(language, "Завершено", "Beendet", "Inactive", "הסתיים", "Terminé", "Завершён"),
                isStatusPositive = gw.isActive,
                language = language,
                onDismiss = onDismiss,
                onEdit = onEdit,
                primaryActionLabel = primaryActionLabel,
                onPrimaryAction = onPrimaryAction,
                testTag = "admin_preview_dialog_giveaway"
            ) {
                GiveawayPreviewContent(
                    giveaway = gw,
                    entries = target.entries,
                    language = language,
                    onShowMessage = onShowMessage
                )
            }
        }

        else -> Unit
    }
}

@Composable
private fun UserPreviewContent(
    user: UserAccountEntity,
    language: PortalLanguage,
    onShowMessage: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val dateFormat = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()) }
    val birthday = listOfNotNull(
        user.birthdayDayMonth.takeIf { it.isNotBlank() },
        user.birthYear.takeIf { it.isNotBlank() }
    ).joinToString(".")

    AccountModerationBadgesRow(
        authProviderCode = user.authProvider,
        messengerHandle = user.messengerHandle,
        isActive = user.isActive,
        banUntilMillis = user.banUntilMillis,
        banReason = user.banReason,
        language = language
    )

    AdminPreviewMetaCard(
        listOf(
            PortalText.tr(language, "Телефон", "Telefon", "Phone", "טלפון", "Téléphone", "Телефон") to user.phone,
            "Email" to user.email,
            PortalText.tr(language, "Дата народження", "Geburtstag", "Birthday", "תאריך לידה", "Anniversaire", "День рождения") to birthday,
            PortalText.tr(language, "Поштова адреса", "Postadresse", "Postal address", "כתובת למשלוח", "Adresse postale", "Почтовый адрес") to user.postalAddress,
            PortalText.tr(language, "Побажання до подарунків", "Geschenkwünsche", "Gift preferences", "העדפות מתנה", "Préférences cadeaux", "Пожелания к подаркам") to user.giftPreferences,
            PortalText.tr(language, "Код запрошення", "Einladungscode", "Invite code", "קוד הזמנה", "Code d'invitation", "Код приглашения") to user.inviteCode,
            PortalText.tr(language, "Запрошено друзів", "Eingeladene Freunde", "Invited friends", "חברים שהוזמנו", "Amis invités", "Приглашено друзей") to user.invitedFriendsCount.toString(),
            PortalText.tr(language, "Реєстрація", "Registriert", "Registered", "נרשם", "Inscrit", "Регистрация") to dateFormat.format(Date(user.createdAt))
        )
    )

    if (user.postalAddress.isNotBlank()) {
        OutlinedButton(
            onClick = {
                clipboard.setText(AnnotatedString("${user.fullName}, ${user.phone}, ${user.postalAddress}"))
                onShowMessage(
                    PortalText.tr(language, "Адресу скопійовано", "Adresse kopiert", "Address copied", "הכתובת הועתקה", "Adresse copiée", "Адрес скопирован")
                )
            },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("admin_preview_copy_user_address")
        ) {
            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(PortalText.tr(language, "Скопіювати адресу доставки", "Adresse kopieren", "Copy shipping address", "העתק כתובת למשלוח", "Copier l'adresse", "Скопировать адрес доставки"))
        }
    }
}

@Composable
private fun AdvertiserPreviewContent(
    advertiser: AdvertiserEntity,
    language: PortalLanguage
) {
    val dateFormat = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()) }

    AccountModerationBadgesRow(
        authProviderCode = advertiser.authProvider,
        messengerHandle = advertiser.messengerHandle,
        isActive = advertiser.isActive,
        banUntilMillis = advertiser.banUntilMillis,
        banReason = advertiser.banReason,
        language = language
    )

    AdminPreviewMetaCard(
        listOf(
            PortalText.tr(language, "Компанія / Бренд", "Unternehmen / Marke", "Company / Brand", "חברה / מותג", "Entreprise / Marque", "Компания / Бренд") to advertiser.companyName,
            "Email" to advertiser.email,
            PortalText.tr(language, "Телефон", "Telefon", "Phone", "טלפון", "Téléphone", "Телефон") to advertiser.phone,
            PortalText.tr(language, "Месенджер", "Messenger", "Messenger", "מסנג'ר", "Messagerie", "Мессенджер") to advertiser.messengerHandle,
            PortalText.tr(language, "Реєстрація", "Registriert", "Registered", "נרשם", "Inscrit", "Регистрация") to dateFormat.format(Date(advertiser.createdAt))
        )
    )
}

@Composable
private fun GiveawayPreviewContent(
    giveaway: GiveawayEntity,
    entries: List<GiveawayEntryEntity>,
    language: PortalLanguage,
    onShowMessage: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current

    if (giveaway.prizeDescription.isNotBlank()) {
        Text(text = giveaway.prizeDescription, style = MaterialTheme.typography.bodyLarge)
    }

    if (giveaway.winnerName.isNotBlank()) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
            border = BorderStroke(1.dp, EmeraldSecondary),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "🏆 ${giveaway.winnerName}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldSecondary
                )
                if (giveaway.winnerContactSummary.isNotBlank()) {
                    Text(text = giveaway.winnerContactSummary, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }

    AdminPreviewMetaCard(
        listOf(
            PortalText.tr(language, "Дата розіграшу", "Ziehungsdatum", "Draw date", "תאריך הגרלה", "Date du tirage", "Дата розыгрыша") to giveaway.drawDateLabel,
            PortalText.tr(language, "Мін. балів", "Min. Punkte", "Min. points", "מינ׳ נקודות", "Points min.", "Мин. баллов") to giveaway.minPointsRequired.toString(),
            PortalText.tr(language, "Учасників", "Teilnehmer", "Participants", "משתתפים", "Participants", "Участников") to entries.size.toString()
        )
    )

    Text(
        text = "${PortalText.tr(language, "Список учасників", "Teilnehmerliste", "Participants", "רשימת משתתפים", "Participants", "Список участников")} (${entries.size})",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold
    )
    if (entries.isEmpty()) {
        Text(
            text = PortalText.tr(language, "Поки немає учасників.", "Noch keine Teilnehmer.", "No participants yet.", "אין משתתפים עדיין.", "Aucun participant pour le moment.", "Пока нет участников."),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    } else {
        entries.forEach { entry ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(text = entry.userName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        if (entry.contactInfo.isNotBlank()) {
                            Text(text = entry.contactInfo, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (entry.postalAddress.isNotBlank()) {
                            Text(text = "📦 ${entry.postalAddress}", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            clipboard.setText(AnnotatedString("${entry.userName}, ${entry.contactInfo}, ${entry.postalAddress}"))
                            onShowMessage(
                                PortalText.tr(language, "Дані учасника скопійовано", "Daten kopiert", "Participant copied", "פרטים הועתקו", "Copié", "Данные участника скопированы")
                            )
                        },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}
