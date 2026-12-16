package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.PortalLanguage
import com.example.data.model.SocialChannelEntity
import com.example.data.model.SocialChannelType
import com.example.data.model.SocialPlatformKey
import com.example.ui.PortalText
import com.example.ui.components.CustomIconOrEmoji
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary

@Composable
fun AdminSocialChannelDialog(
    initialChannel: SocialChannelEntity?,
    language: PortalLanguage,
    onDismiss: () -> Unit,
    onSave: (SocialChannelEntity) -> Unit
) {
    val context = LocalContext.current

    var title by remember { mutableStateOf(initialChannel?.title.orEmpty()) }
    var subtitle by remember { mutableStateOf(initialChannel?.subtitle.orEmpty()) }
    var channelType by remember {
        mutableStateOf(
            SocialChannelType.fromName(initialChannel?.channelType ?: SocialChannelType.SHARE_SOCIAL.name)
        )
    }
    var platformKey by remember {
        mutableStateOf(
            SocialPlatformKey.fromName(initialChannel?.platformKey ?: SocialPlatformKey.CUSTOM.name)
        )
    }
    var url by remember { mutableStateOf(initialChannel?.url.orEmpty()) }
    var callsOnly by remember { mutableStateOf(initialChannel?.callsOnly ?: false) }
    var customIconUri by remember { mutableStateOf(initialChannel?.customIconUri.orEmpty()) }
    var sortOrderText by remember { mutableStateOf((initialChannel?.sortOrder ?: 0).toString()) }
    var isVisible by remember { mutableStateOf(initialChannel?.isVisible ?: true) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val iconPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            customIconUri = uri.toString()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (initialChannel == null) {
                            PortalText.tr(
                                language,
                                uk = "Додати соцмережу / месенджер",
                                de = "Social / Messenger hinzufügen",
                                en = "Add Social / Messenger",
                                he = "הוסף רשת חברתית / מסנג'ר",
                                fr = "Ajouter un réseau / messagerie",
                                ru = "Добавить соцсеть / мессенджер"
                            )
                        } else {
                            PortalText.tr(
                                language,
                                uk = "Редагувати соцмережу / месенджер",
                                de = "Social / Messenger bearbeiten",
                                en = "Edit Social / Messenger",
                                he = "ערוך רשת חברתית / מסנג'ר",
                                fr = "Modifier le réseau",
                                ru = "Редактировать соцсеть / мессенджер"
                            )
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close))
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        validationError = null
                    },
                    label = {
                        Text(
                            PortalText.tr(
                                language,
                                uk = "Назва (напр. Instagram, D-Hive, Telegram) *",
                                de = "Name (z.B. Instagram, D-Hive, Telegram) *",
                                en = "Name (e.g. Instagram, D-Hive, Telegram) *",
                                he = "שם (למשל Instagram, D-Hive) *",
                                fr = "Nom (ex. Instagram, D-Hive) *",
                                ru = "Название (напр. Instagram, D-Hive, Telegram) *"
                            )
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_social_title")
                )

                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = {
                        Text(
                            PortalText.tr(
                                language,
                                uk = "Опис / підказка (напр. Тільки дзвінки або Чат)",
                                de = "Beschreibung / Hinweis",
                                en = "Subtitle / Note (e.g. Calls Only or Community)",
                                he = "תיאור קצר",
                                fr = "Sous-titre / note",
                                ru = "Описание / пометка (напр. Только звонки или Чат)"
                            )
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_social_subtitle")
                )

                Text(
                    text = PortalText.tr(language, "Призначення", "Typ / Zweck", "Channel Type", "סוג ערוץ", "Type", "Назначение"),
                    style = MaterialTheme.typography.labelLarge
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SocialChannelType.entries.forEach { type ->
                        FilterChip(
                            selected = channelType == type,
                            onClick = {
                                channelType = type
                                if (type == SocialChannelType.CALL_ONLY_MESSENGER) {
                                    callsOnly = true
                                } else if (type == SocialChannelType.SHARE_SOCIAL) {
                                    callsOnly = false
                                }
                            },
                            label = { Text(type.label(language)) },
                            modifier = Modifier.testTag("social_type_${type.name}")
                        )
                    }
                }

                Text(
                    text = PortalText.tr(language, "Платформа / іконка", "Plattform / Icon", "Platform / Icon", "פלטפורמה", "Plateforme", "Платформа / иконка"),
                    style = MaterialTheme.typography.labelLarge
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SocialPlatformKey.entries.forEach { pKey ->
                        FilterChip(
                            selected = platformKey == pKey,
                            onClick = {
                                platformKey = pKey
                                if (title.isBlank()) {
                                    title = pKey.displayName
                                }
                            },
                            label = { Text(pKey.displayName) },
                            modifier = Modifier.testTag("social_platform_${pKey.name}")
                        )
                    }
                }

                OutlinedTextField(
                    value = url,
                    onValueChange = {
                        url = it
                        validationError = null
                    },
                    label = {
                        Text(
                            PortalText.tr(
                                language,
                                uk = "Посилання (https://... або viber://...)",
                                de = "Link (https://... oder viber://...)",
                                en = "Link URL (https://... or viber://...)",
                                he = "קישור (https://...)",
                                fr = "Lien (https://...)",
                                ru = "Ссылка (https://... или viber://...)"
                            )
                        )
                    },
                    placeholder = { Text("https://dhive.app/j/CK4D-Z4P") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_social_url")
                )

                // Custom Icon Picker with format hint
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CustomIconOrEmoji(
                                customIconUri = customIconUri,
                                fallbackEmoji = "🌐",
                                contentDescription = title.ifBlank { "Social icon" },
                                sizeDp = 36
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "Своя іконка (необов'язково)",
                                        de = "Eigenes Icon (optional)",
                                        en = "Custom Icon (optional)",
                                        he = "אייקון מותאם אישית",
                                        fr = "Icône personnalisée",
                                        ru = "Своя иконка (необязательно)"
                                    ),
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "Формат: PNG / JPG / WebP • 128×128 px (1:1)",
                                        de = "Format: PNG / JPG / WebP • 128×128 px (1:1)",
                                        en = "Format: PNG / JPG / WebP • 128×128 px (1:1)",
                                        he = "פורמט: PNG / JPG / WebP • 128×128 px",
                                        fr = "Format : PNG / JPG / WebP • 128×128 px",
                                        ru = "Формат: PNG / JPG / WebP • 128×128 px (1:1)"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldSecondary
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    iconPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(PortalText.tr(language, "Обрати іконку", "Icon wählen", "Pick Icon", "בחר אייקון", "Choisir", "Выбрать"))
                            }

                            if (customIconUri.isNotBlank()) {
                                OutlinedButton(
                                    onClick = { customIconUri = "" },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(PortalText.tr(language, "Скинути", "Reset", "Clear", "נקה", "Effacer", "Сбросить"))
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Call, contentDescription = null, tint = CoralPrimary, modifier = Modifier.size(18.dp))
                        Text(
                            PortalText.tr(
                                language,
                                uk = "Помітка «Тільки дзвінки 📞»",
                                de = "Hinweis „Nur Anrufe 📞“",
                                en = "Badge: Calls Only 📞",
                                he = "תגית: שיחות בלבד 📞",
                                fr = "Badge : Appels uniquement 📞",
                                ru = "Пометка «Только звонки 📞»"
                            )
                        )
                    }
                    Switch(
                        checked = callsOnly,
                        onCheckedChange = { callsOnly = it },
                        modifier = Modifier.testTag("editor_social_calls_only_switch")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = sortOrderText,
                        onValueChange = { sortOrderText = it.filter { ch -> ch.isDigit() }.take(3) },
                        label = { Text(PortalText.tr(language, "Порядок", "Reihenfolge", "Order", "סדר", "Ordre", "Порядок")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(PortalText.tr(language, "Показувати", "Sichtbar", "Visible", "גלוי", "Visible", "Показывать"))
                        Switch(
                            checked = isVisible,
                            onCheckedChange = { isVisible = it },
                            modifier = Modifier.testTag("editor_social_visible_switch")
                        )
                    }
                }

                if (validationError != null) {
                    Text(
                        text = validationError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Button(
                    onClick = {
                        val cleanTitle = title.trim()
                        val cleanUrl = url.trim()
                        if (cleanTitle.isBlank()) {
                            validationError = PortalText.tr(
                                language,
                                uk = "Вкажіть назву соцмережі або месенджера.",
                                de = "Bitte einen Namen eingeben.",
                                en = "Please enter a name.",
                                he = "נא להזין שם.",
                                fr = "Entrez un nom.",
                                ru = "Укажите название соцсети или мессенджера."
                            )
                            return@Button
                        }
                        if (cleanUrl.isNotBlank() &&
                            !cleanUrl.startsWith("https://", ignoreCase = true) &&
                            !cleanUrl.startsWith("http://", ignoreCase = true) &&
                            !cleanUrl.startsWith("viber://", ignoreCase = true)
                        ) {
                            validationError = PortalText.tr(
                                language,
                                uk = "Посилання має починатися з https://, http:// або viber://",
                                de = "Link muss mit https://, http:// oder viber:// beginnen.",
                                en = "URL must start with https://, http:// or viber://",
                                he = "הקישור חייב להתחיל ב-https:// או http://",
                                fr = "L'URL doit commencer par https:// ou http://",
                                ru = "Ссылка должна начинаться с https://, http:// или viber://"
                            )
                            return@Button
                        }
                        if (channelType != SocialChannelType.SHARE_SOCIAL && cleanUrl.isBlank()) {
                            validationError = PortalText.tr(
                                language,
                                uk = "Для месенджера вкажіть посилання для переходу.",
                                de = "Bitte Link für den Messenger eingeben.",
                                en = "Please provide messenger URL.",
                                he = "נא להזין קישור למסנג'ר.",
                                fr = "Veuillez indiquer le lien du messager.",
                                ru = "Для мессенджера укажите ссылку."
                            )
                            return@Button
                        }
                        onSave(
                            SocialChannelEntity(
                                id = initialChannel?.id ?: 0L,
                                title = cleanTitle,
                                subtitle = subtitle.trim(),
                                channelType = channelType.name,
                                platformKey = platformKey.name,
                                url = cleanUrl,
                                callsOnly = callsOnly,
                                customIconUri = customIconUri.trim(),
                                sortOrder = sortOrderText.toIntOrNull() ?: 0,
                                isVisible = isVisible
                            )
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("save_social_channel_button")
                ) {
                    Text(
                        text = PortalText.tr(
                            language,
                            uk = "Зберегти канал",
                            de = "Kanal speichern",
                            en = "Save Channel",
                            he = "שמור ערוץ",
                            fr = "Enregistrer",
                            ru = "Сохранить канал"
                        ),
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
