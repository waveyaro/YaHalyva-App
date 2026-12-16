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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.RestartAlt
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
import androidx.compose.material3.TextButton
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
import com.example.data.model.HolidayEntity
import com.example.data.model.HolidayTheme
import com.example.data.model.PortalLanguage
import com.example.ui.PortalText
import com.example.ui.components.CustomIconOrEmoji
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary

private val HOLIDAY_EMOJI_PRESETS = listOf(
    "🎅🎁",
    "🎄⭐",
    "🎆🥂",
    "💘🌹",
    "🐣🌷",
    "🇺🇦🌾",
    "🎃🕯️",
    "🎂🎈",
    "🎁✨",
    "❄️⛄",
    "☀️🍉",
    "🏆🔥"
)

@Composable
fun AdminHolidayEditorDialog(
    initialHoliday: HolidayEntity?,
    language: PortalLanguage,
    nextSortOrder: Int,
    onDismiss: () -> Unit,
    onSave: (HolidayEntity) -> Unit
) {
    val context = LocalContext.current
    val isBuiltIn = initialHoliday?.isBuiltIn == true
    val builtInDefaultTheme = if (isBuiltIn) {
        HolidayTheme.fromCode(initialHoliday?.code)
    } else {
        HolidayTheme.NONE
    }

    var customTitle by remember { mutableStateOf(initialHoliday?.customTitle.orEmpty()) }
    var customGreeting by remember { mutableStateOf(initialHoliday?.customGreeting.orEmpty()) }
    var badgeEmoji by remember {
        mutableStateOf(
            initialHoliday?.badgeEmoji
                ?: HolidayTheme.NEW_YEAR.badgeEmoji
        )
    }
    var customIconUri by remember { mutableStateOf(initialHoliday?.customIconUri.orEmpty()) }
    var stylePreset by remember {
        mutableStateOf(
            initialHoliday?.resolvedStyleTheme() ?: HolidayTheme.NEW_YEAR
        )
    }
    var startDayText by remember { mutableStateOf((initialHoliday?.startDay ?: 1).toString()) }
    var startMonthText by remember { mutableStateOf((initialHoliday?.startMonth ?: 12).toString()) }
    var endDayText by remember { mutableStateOf((initialHoliday?.endDay ?: 31).toString()) }
    var endMonthText by remember { mutableStateOf((initialHoliday?.endMonth ?: 12).toString()) }
    var isEnabled by remember { mutableStateOf(initialHoliday?.isEnabled ?: true) }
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (initialHoliday == null) {
                                PortalText.tr(
                                    language,
                                    uk = "Нове свято",
                                    de = "Neuer Feiertag",
                                    en = "Add Holiday",
                                    he = "הוסף חג חדש",
                                    fr = "Nouvelle fête",
                                    ru = "Новый праздник"
                                )
                            } else {
                                PortalText.tr(
                                    language,
                                    uk = "Редагувати свято",
                                    de = "Feiertag bearbeiten",
                                    en = "Edit Holiday",
                                    he = "ערוך חג",
                                    fr = "Modifier la fête",
                                    ru = "Редактировать праздник"
                                )
                            },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                        if (isBuiltIn && builtInDefaultTheme != HolidayTheme.NONE) {
                            Text(
                                text = builtInDefaultTheme.title(language),
                                style = MaterialTheme.typography.bodySmall,
                                color = EmeraldSecondary
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close)
                        )
                    }
                }

                OutlinedTextField(
                    value = customTitle,
                    onValueChange = {
                        customTitle = it
                        validationError = null
                    },
                    label = {
                        Text(
                            if (isBuiltIn) {
                                PortalText.tr(
                                    language,
                                    uk = "Назва (порожньо = стандартна)",
                                    de = "Name (leer = Standard)",
                                    en = "Title (blank = built-in default)",
                                    he = "שם החג (ריק = ברירת מחדל)",
                                    fr = "Nom (vide = défaut)",
                                    ru = "Название (пусто = стандартное)"
                                )
                            } else {
                                PortalText.tr(
                                    language,
                                    uk = "Назва свята",
                                    de = "Name des Feiertags",
                                    en = "Holiday Title",
                                    he = "שם החג",
                                    fr = "Nom de la fête",
                                    ru = "Название праздника"
                                )
                            }
                        )
                    },
                    placeholder = {
                        if (isBuiltIn && builtInDefaultTheme != HolidayTheme.NONE) {
                            Text(builtInDefaultTheme.title(language))
                        } else {
                            Text("День міста / День шопінгу")
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("holiday_editor_title")
                )

                OutlinedTextField(
                    value = customGreeting,
                    onValueChange = { customGreeting = it },
                    label = {
                        Text(
                            PortalText.tr(
                                language,
                                uk = "Текст привітання на банері",
                                de = "Begrüßungstext auf dem Banner",
                                en = "Greeting Banner Text",
                                he = "טקסט ברכה לבאנר",
                                fr = "Texte de bannière festive",
                                ru = "Текст поздравления на баннере"
                            )
                        )
                    },
                    placeholder = {
                        if (isBuiltIn && builtInDefaultTheme != HolidayTheme.NONE) {
                            Text(builtInDefaultTheme.greetingBanner(language))
                        } else {
                            Text(
                                PortalText.tr(
                                    language,
                                    uk = "Святкові знижки та подарунки на YaHalyava!",
                                    de = "Festliche Rabatte & Geschenke!",
                                    en = "Festive discounts and gifts on YaHalyava!",
                                    he = "הנחות חגיגיות ומתנות ב-YaHalyava!",
                                    fr = "Promos festives et cadeaux sur YaHalyava !",
                                    ru = "Праздничные скидки и подарки на YaHalyava!"
                                )
                            )
                        }
                    },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("holiday_editor_greeting")
                )

                // Custom Icon & Emoji Picker Card
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CustomIconOrEmoji(
                                customIconUri = customIconUri,
                                fallbackEmoji = badgeEmoji.ifBlank { stylePreset.badgeEmoji },
                                contentDescription = customTitle.ifBlank { stylePreset.title(language) },
                                sizeDp = 40
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "Іконка свята (Своя картинка або Emoji)",
                                        de = "Festtags-Icon (Eigenes Bild oder Emoji)",
                                        en = "Holiday Icon (Custom Image or Emoji)",
                                        he = "אייקון לחג (תמונה או אמוג׳י)",
                                        fr = "Icône de fête (Image ou Emoji)",
                                        ru = "Иконка праздника (Своя картинка или Emoji)"
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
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
                                    .testTag("holiday_editor_pick_icon")
                            ) {
                                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    PortalText.tr(
                                        language,
                                        uk = "Вибрати іконку",
                                        de = "Icon wählen",
                                        en = "Pick Icon",
                                        he = "בחר אייקון",
                                        fr = "Choisir icône",
                                        ru = "Выбрать иконку"
                                    )
                                )
                            }

                            if (customIconUri.isNotBlank()) {
                                OutlinedButton(
                                    onClick = { customIconUri = "" },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("holiday_editor_clear_icon")
                                ) {
                                    Icon(
                                        Icons.Rounded.DeleteOutline,
                                        contentDescription = stringResource(R.string.cd_delete_item),
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = badgeEmoji,
                            onValueChange = { badgeEmoji = it.take(8) },
                            label = {
                                Text(
                                    PortalText.tr(
                                        language,
                                        uk = "Emoji-іконка (якщо без картинки)",
                                        de = "Emoji-Icon (Fallback)",
                                        en = "Emoji Icon (Fallback)",
                                        he = "אמוג׳י לחג",
                                        fr = "Icône Emoji",
                                        ru = "Emoji-иконка (если без картинки)"
                                    )
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("holiday_editor_emoji")
                        )

                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            HOLIDAY_EMOJI_PRESETS.forEach { presetEmoji ->
                                FilterChip(
                                    selected = badgeEmoji == presetEmoji,
                                    onClick = { badgeEmoji = presetEmoji },
                                    label = { Text(presetEmoji) }
                                )
                            }
                        }
                    }
                }

                // Calendar Date Range
                Text(
                    text = PortalText.tr(
                        language,
                        uk = "Період у календарі (День і Місяць)",
                        de = "Kalenderzeitraum (Tag & Monat)",
                        en = "Calendar Window (Day & Month)",
                        he = "טווח תאריכים בלוח (יום וחודש)",
                        fr = "Période calendaire (Jour & Mois)",
                        ru = "Период в календаре (День и Месяц)"
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = startDayText,
                        onValueChange = { startDayText = it.filter { ch -> ch.isDigit() }.take(2) },
                        label = { Text(PortalText.tr(language, "З дня", "Ab Tag", "From D", "מיום", "Du jour", "С дня")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("holiday_editor_start_day")
                    )
                    OutlinedTextField(
                        value = startMonthText,
                        onValueChange = { startMonthText = it.filter { ch -> ch.isDigit() }.take(2) },
                        label = { Text(PortalText.tr(language, "Міс.", "Mon.", "From M", "חודש", "Mois", "Мес.")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("holiday_editor_start_month")
                    )
                    OutlinedTextField(
                        value = endDayText,
                        onValueChange = { endDayText = it.filter { ch -> ch.isDigit() }.take(2) },
                        label = { Text(PortalText.tr(language, "По день", "Bis Tag", "To D", "עד יום", "Au jour", "По день")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("holiday_editor_end_day")
                    )
                    OutlinedTextField(
                        value = endMonthText,
                        onValueChange = { endMonthText = it.filter { ch -> ch.isDigit() }.take(2) },
                        label = { Text(PortalText.tr(language, "Міс.", "Mon.", "To M", "חודש", "Mois", "Мес.")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("holiday_editor_end_month")
                    )
                }

                Text(
                    text = PortalText.tr(
                        language,
                        uk = "Ефект анімації та палітра кольорів",
                        de = "Animations-Effekt & Farbpalette",
                        en = "Animation Effect & Color Palette",
                        he = "אפקט אנימציה וצבעים",
                        fr = "Effet visuel & palette",
                        ru = "Эффект анимации и палитра цветов"
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HolidayTheme.selectablePresets.forEach { preset ->
                        FilterChip(
                            selected = stylePreset == preset,
                            onClick = { stylePreset = preset },
                            label = { Text("${preset.badgeEmoji} ${preset.title(language)}") },
                            modifier = Modifier.testTag("holiday_style_preset_${preset.code}")
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = PortalText.tr(
                            language,
                            uk = "Активно в авто-календарі",
                            de = "Im Auto-Kalender aktiv",
                            en = "Active in Auto-Calendar",
                            he = "פעיל בלוח האוטומטי",
                            fr = "Actif dans le calendrier auto",
                            ru = "Активно в авто-календаре"
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Switch(
                        checked = isEnabled,
                        onCheckedChange = { isEnabled = it },
                        modifier = Modifier.testTag("holiday_editor_enabled_switch")
                    )
                }

                if (isBuiltIn && builtInDefaultTheme != HolidayTheme.NONE) {
                    TextButton(
                        onClick = {
                            customTitle = ""
                            customGreeting = ""
                            badgeEmoji = builtInDefaultTheme.badgeEmoji
                            customIconUri = ""
                            stylePreset = builtInDefaultTheme
                        },
                        modifier = Modifier.testTag("holiday_editor_reset_default")
                    ) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            PortalText.tr(
                                language,
                                uk = "Скинути до стандартного оформлення",
                                de = "Auf Standard zurücksetzen",
                                en = "Reset to Built-In Default",
                                he = "אפס לברירת מחדל",
                                fr = "Réinitialiser par défaut",
                                ru = "Сбросить к стандартному виду"
                            )
                        )
                    }
                }

                if (validationError != null) {
                    Text(
                        text = validationError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(PortalText.tr(language, "Скасувати", "Abbrechen", "Cancel", "ביטול", "Annuler", "Отмена"))
                    }
                    Button(
                        onClick = {
                            val sDay = startDayText.toIntOrNull()
                            val sMonth = startMonthText.toIntOrNull()
                            val eDay = endDayText.toIntOrNull()
                            val eMonth = endMonthText.toIntOrNull()

                            when {
                                !isBuiltIn && customTitle.isBlank() -> {
                                    validationError = PortalText.tr(
                                        language,
                                        uk = "Введіть назву нового свята.",
                                        de = "Bitte Namen des Feiertags eingeben.",
                                        en = "Please enter a holiday title.",
                                        he = "נא להזין שם לחג.",
                                        fr = "Veuillez saisir un nom de fête.",
                                        ru = "Введите название нового праздника."
                                    )
                                }
                                sDay == null || sMonth == null || eDay == null || eMonth == null ||
                                    sDay !in 1..31 || eDay !in 1..31 || sMonth !in 1..12 || eMonth !in 1..12 -> {
                                    validationError = PortalText.tr(
                                        language,
                                        uk = "Перевірте дати: день від 1 до 31, місяць від 1 до 12.",
                                        de = "Datum prüfen: Tag 1–31, Monat 1–12.",
                                        en = "Check dates: day 1–31, month 1–12.",
                                        he = "בדקו תאריכים: יום 1-31, חודש 1-12.",
                                        fr = "Vérifiez les dates : jour 1–31, mois 1–12.",
                                        ru = "Проверьте даты: день 1–31, месяц 1–12."
                                    )
                                }
                                else -> {
                                    val resolvedCode = initialHoliday?.code
                                        ?: "CUSTOM_${System.currentTimeMillis()}"
                                    onSave(
                                        HolidayEntity(
                                            id = initialHoliday?.id ?: 0L,
                                            code = resolvedCode,
                                            customTitle = customTitle.trim(),
                                            customGreeting = customGreeting.trim(),
                                            badgeEmoji = badgeEmoji.trim().ifBlank { stylePreset.badgeEmoji },
                                            customIconUri = customIconUri.trim(),
                                            stylePreset = stylePreset.code,
                                            startMonth = sMonth,
                                            startDay = sDay,
                                            endMonth = eMonth,
                                            endDay = eDay,
                                            isEnabled = isEnabled,
                                            isBuiltIn = isBuiltIn,
                                            sortOrder = initialHoliday?.sortOrder ?: nextSortOrder
                                        )
                                    )
                                    onDismiss()
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("holiday_editor_save")
                    ) {
                        Text(
                            PortalText.tr(language, "Зберегти", "Speichern", "Save", "שמור", "Enregistrer", "Сохранить"),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
