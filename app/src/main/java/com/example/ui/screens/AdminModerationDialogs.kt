package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AccountAccessStatus
import com.example.data.model.AccountModerationHelper
import com.example.data.model.AdvertiserEntity
import com.example.data.model.AuthProviderType
import com.example.data.model.PortalLanguage
import com.example.ui.PortalText
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary

@Composable
fun AccountModerationBadgesRow(
    authProviderCode: String,
    messengerHandle: String,
    isActive: Boolean,
    banUntilMillis: Long?,
    banReason: String,
    language: PortalLanguage,
    modifier: Modifier = Modifier
) {
    val provider = AuthProviderType.fromCode(authProviderCode)
    val now = System.currentTimeMillis()
    val status = AccountModerationHelper.resolveStatus(isActive, banUntilMillis, now)

    val (statusColor, statusText) = when (status) {
        AccountAccessStatus.ACTIVE -> EmeraldSecondary to PortalText.tr(
            language,
            uk = "Вхід дозволено",
            de = "Aktiv",
            en = "Active",
            he = "פעיל",
            fr = "Actif",
            ru = "Вход разрешён"
        )
        AccountAccessStatus.TEMP_BANNED -> {
            val left = AccountModerationHelper.formatRemainingDuration(banUntilMillis ?: now, language, now)
            AmberGold to PortalText.tr(
                language,
                uk = "Бан ще $left",
                de = "Sperre $left",
                en = "Banned $left",
                he = "חסום $left",
                fr = "Banni $left",
                ru = "Бан ещё $left"
            )
        }
        AccountAccessStatus.PERMANENTLY_BLOCKED -> MaterialTheme.colorScheme.error to PortalText.tr(
            language,
            uk = "Заблоковано",
            de = "Gesperrt",
            en = "Blocked",
            he = "חסום לצמיתות",
            fr = "Bloqué",
            ru = "Заблокирован"
        )
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(99.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
            ) {
                val handleSuffix = if (messengerHandle.isNotBlank()) " ($messengerHandle)" else ""
                Text(
                    text = "${provider.badgeEmoji} ${provider.displayLabel}$handleSuffix",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(99.dp),
                color = statusColor.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, statusColor)
            ) {
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (status == AccountAccessStatus.TEMP_BANNED) MaterialTheme.colorScheme.onSurface else statusColor,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }

        if (status != AccountAccessStatus.ACTIVE && banReason.isNotBlank()) {
            Text(
                text = "${PortalText.tr(language, "Причина", "Grund", "Reason", "סיבה", "Raison", "Причина")}: $banReason",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
fun AdminAdvertiserCard(
    advertiser: AdvertiserEntity,
    language: PortalLanguage,
    onPreview: () -> Unit = {},
    onAllowLogin: () -> Unit,
    onOpenBanDialog: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val status = advertiser.accessStatus()
    Surface(
        onClick = onPreview,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            when (status) {
                AccountAccessStatus.ACTIVE -> MaterialTheme.colorScheme.outline
                AccountAccessStatus.TEMP_BANNED -> AmberGold
                AccountAccessStatus.PERMANENTLY_BLOCKED -> MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_adv_card_${advertiser.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "📣 ${advertiser.companyName}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            val contact = listOfNotNull(
                advertiser.email.takeIf { it.isNotBlank() },
                advertiser.phone.takeIf { it.isNotBlank() }
            ).joinToString(" • ")
            if (contact.isNotBlank()) {
                Text(
                    text = contact,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AccountModerationBadgesRow(
                authProviderCode = advertiser.authProvider,
                messengerHandle = advertiser.messengerHandle,
                isActive = advertiser.isActive,
                banUntilMillis = advertiser.banUntilMillis,
                banReason = advertiser.banReason,
                language = language
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onPreview,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, EmeraldSecondary.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("admin_preview_adv_${advertiser.id}")
                ) {
                    Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp), tint = EmeraldSecondary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(adminPreviewLabel(language), color = EmeraldSecondary)
                }
                if (status != AccountAccessStatus.ACTIVE) {
                    Button(
                        onClick = onAllowLogin,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary),
                        modifier = Modifier.testTag("admin_allow_adv_${advertiser.id}")
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(PortalText.tr(language, "Дозволити вхід", "Freigeben", "Allow Login", "אפשר כניסה", "Autoriser", "Разрешить вход"), color = Color.White)
                    }
                }
                OutlinedButton(
                    onClick = onOpenBanDialog,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("admin_ban_adv_${advertiser.id}")
                ) {
                    Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(16.dp), tint = CoralPrimary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(PortalText.tr(language, "Бан / Блок", "Sperren / Zeitban", "Ban / Access", "חסימה / באן", "Ban / Accès", "Бан / Доступ"))
                }
                OutlinedButton(
                    onClick = onEdit,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("admin_edit_adv_${advertiser.id}")
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(PortalText.tr(language, "Редагувати", "Bearbeiten", "Edit", "ערוך", "Modifier", "Редактировать"))
                }
                OutlinedButton(
                    onClick = onDelete,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("admin_delete_adv_${advertiser.id}")
                ) {
                    Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        PortalText.tr(language, "Видалити", "Löschen", "Delete", "מחק", "Supprimer", "Удалить"),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun AdminAccountModerationDialog(
    accountName: String,
    isCurrentlyActive: Boolean,
    currentBanUntilMillis: Long?,
    currentBanReason: String,
    language: PortalLanguage,
    onDismiss: () -> Unit,
    onApply: (allowLogin: Boolean, banUntilMillis: Long?, reason: String) -> Unit
) {
    // 0 = Allow login, 1 = 15m, 2 = 1h, 3 = 24h, 4 = 7d, 5 = 30d, 6 = Custom hours, 7 = Permanent block
    val initialMode = when (AccountModerationHelper.resolveStatus(isCurrentlyActive, currentBanUntilMillis)) {
        AccountAccessStatus.PERMANENTLY_BLOCKED -> 7
        AccountAccessStatus.TEMP_BANNED -> 6
        AccountAccessStatus.ACTIVE -> 2 // default ready to pick 1h ban if opening dialog
    }
    var selectedMode by remember { mutableIntStateOf(initialMode) }
    var customHoursInput by remember { mutableStateOf("2") }
    var reasonInput by remember { mutableStateOf(currentBanReason) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 540.dp),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = PortalText.tr(
                        language,
                        uk = "Керування входом: $accountName",
                        de = "Zugangssteuerung: $accountName",
                        en = "Access Control: $accountName",
                        he = "בקרת גישה: $accountName",
                        fr = "Contrôle d'accès : $accountName",
                        ru = "Управление входом: $accountName"
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )

                val options = listOf(
                    0 to PortalText.tr(language, "✅ Дозволити вхід (зняти бан)", "✅ Zugang erlauben", "✅ Allow Login (Unban)", "✅ אפשר כניסה", "✅ Autoriser l'accès", "✅ Разрешить вход (снять бан)"),
                    1 to PortalText.tr(language, "⏳ Бан на 15 хв", "⏳ 15 Min.", "⏳ 15 min Ban", "⏳ 15 דקות", "⏳ 15 min", "⏳ Бан на 15 мин"),
                    2 to PortalText.tr(language, "⏳ Бан на 1 годину", "⏳ 1 Std.", "⏳ 1 hour Ban", "⏳ שעה", "⏳ 1 heure", "⏳ Бан на 1 час"),
                    3 to PortalText.tr(language, "⏳ Бан на 24 години", "⏳ 24 Std.", "⏳ 24 hours Ban", "⏳ 24 שעות", "⏳ 24 heures", "⏳ Бан на 24 часа"),
                    4 to PortalText.tr(language, "⏳ Бан на 7 днів", "⏳ 7 Tage", "⏳ 7 days Ban", "⏳ 7 ימים", "⏳ 7 jours", "⏳ Бан на 7 дней"),
                    5 to PortalText.tr(language, "⏳ Бан на 30 днів", "⏳ 30 Tage", "⏳ 30 days Ban", "⏳ 30 ימים", "⏳ 30 jours", "⏳ Бан на 30 дней"),
                    6 to PortalText.tr(language, "🕒 Свій час (години)", "🕒 Eigene Stunden", "🕒 Custom Hours", "🕒 שעות מותאמות", "🕒 Durée perso", "🕒 Своё время (часы)"),
                    7 to PortalText.tr(language, "⛔ Блокувати назавжди", "⛔ Dauerhaft sperren", "⛔ Permanent Block", "⛔ חסימה לצמיתות", "⛔ Bloquer définitivement", "⛔ Заблокировать навсегда")
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    options.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { (idx, label) ->
                                FilterChip(
                                    selected = selectedMode == idx,
                                    onClick = { selectedMode = idx },
                                    label = { Text(label, maxLines = 1) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("ban_mode_chip_$idx")
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                if (selectedMode == 6) {
                    OutlinedTextField(
                        value = customHoursInput,
                        onValueChange = { customHoursInput = it.filter { ch -> ch.isDigit() }.take(5) },
                        label = { Text(PortalText.tr(language, "Кількість годин бану", "Sperrdauer (Stunden)", "Ban Duration (Hours)", "משך החסימה בשעות", "Durée (heures)", "Длительность бана (часы)")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ban_custom_hours_input")
                    )
                }

                if (selectedMode != 0) {
                    OutlinedTextField(
                        value = reasonInput,
                        onValueChange = { reasonInput = it },
                        label = { Text(PortalText.tr(language, "Причина блокування (видно користувачу)", "Grund (sichtbar)", "Reason (shown to user)", "סיבת החסימה", "Motif", "Причина блокировки (видна пользователю)")) },
                        singleLine = false,
                        minLines = 2,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ban_reason_input")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(PortalText.tr(language, "Скасувати", "Abbrechen", "Cancel", "ביטול", "Annuler", "Отмена"))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val now = System.currentTimeMillis()
                            when (selectedMode) {
                                0 -> onApply(true, null, "")
                                1 -> onApply(true, now + 15L * 60_000L, reasonInput)
                                2 -> onApply(true, now + 60L * 60_000L, reasonInput)
                                3 -> onApply(true, now + 24L * 60L * 60_000L, reasonInput)
                                4 -> onApply(true, now + 7L * 24L * 60L * 60_000L, reasonInput)
                                5 -> onApply(true, now + 30L * 24L * 60L * 60_000L, reasonInput)
                                6 -> {
                                    val hrs = (customHoursInput.toLongOrNull() ?: 1L).coerceAtLeast(1L)
                                    onApply(true, now + hrs * 60L * 60_000L, reasonInput)
                                }
                                else -> onApply(false, null, reasonInput)
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selectedMode == 0) EmeraldSecondary else CoralPrimary
                        ),
                        modifier = Modifier.testTag("ban_apply_button")
                    ) {
                        Icon(
                            imageVector = if (selectedMode == 0) Icons.Rounded.CheckCircle else Icons.Rounded.Block,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            PortalText.tr(language, "Застосувати", "Übernehmen", "Apply", "החל", "Appliquer", "Применить"),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminAdvertiserEditorDialog(
    initial: AdvertiserEntity,
    language: PortalLanguage,
    onDismiss: () -> Unit,
    onSave: (AdvertiserEntity) -> Unit
) {
    var companyName by remember { mutableStateOf(initial.companyName) }
    var email by remember { mutableStateOf(initial.email) }
    var phone by remember { mutableStateOf(initial.phone) }
    var messengerHandle by remember { mutableStateOf(initial.messengerHandle) }
    var isActive by remember { mutableStateOf(initial.isActive) }
    var banReason by remember { mutableStateOf(initial.banReason) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 560.dp),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = PortalText.tr(language, "Редагувати рекламодавця", "Werbekunden bearbeiten", "Edit Advertiser", "עריכת מפרסם", "Modifier l'annonceur", "Редактировать рекламодателя"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold
                )
                OutlinedTextField(
                    value = companyName,
                    onValueChange = { companyName = it },
                    label = { Text(PortalText.tr(language, "Компанія / Бренд", "Firma / Marke", "Company / Brand", "שם חברה / מותג", "Entreprise", "Компания / Бренд")) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text(PortalText.tr(language, "Телефон", "Telefon", "Phone", "טלפון", "Téléphone", "Телефон")) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = messengerHandle,
                        onValueChange = { messengerHandle = it },
                        label = { Text(PortalText.tr(language, "Месенджер / @нік", "Messenger / @Handle", "Messenger / @handle", "כינוי מסנג'ר", "Messagerie", "Мессенджер / @ник")) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = banReason,
                    onValueChange = { banReason = it },
                    label = { Text(PortalText.tr(language, "Примітка / Причина бану", "Sperrgrund / Notiz", "Moderation note / Ban reason", "הערה / סיבת חסימה", "Note / Motif", "Заметка / Причина блокировки")) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(PortalText.tr(language, "Вхід дозволено (активний)", "Konto aktiv (Login erlaubt)", "Account Active (Login Allowed)", "חשבון פעיל", "Compte actif", "Вход разрешён (активен)"))
                    Switch(checked = isActive, onCheckedChange = { isActive = it })
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) {
                        Text(PortalText.tr(language, "Скасувати", "Abbrechen", "Cancel", "ביטול", "Annuler", "Отмена"))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onSave(
                                initial.copy(
                                    companyName = companyName.trim().ifBlank { initial.companyName },
                                    email = email.trim().lowercase(),
                                    phone = phone.trim(),
                                    messengerHandle = messengerHandle.trim(),
                                    isActive = isActive,
                                    banUntilMillis = if (isActive) initial.banUntilMillis else null,
                                    banReason = banReason.trim()
                                )
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary)
                    ) {
                        Text(PortalText.tr(language, "Зберегти", "Speichern", "Save", "שמור", "Enregistrer", "Сохранить"), color = Color.White)
                    }
                }
            }
        }
    }
}
