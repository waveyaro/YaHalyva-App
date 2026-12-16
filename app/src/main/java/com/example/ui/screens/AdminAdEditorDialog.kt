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
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Visibility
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.AdDurationUnit
import com.example.data.model.AdPlacementEntity
import com.example.data.model.AdPlacementSlot
import com.example.data.model.AdType
import com.example.data.model.PortalLanguage
import com.example.ui.PortalText
import com.example.ui.components.DealMediaImage
import com.example.ui.components.HtmlAdBannerView
import com.example.ui.components.TextAdBannerView
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary

@Composable
fun AdminAdEditorDialog(
    initialAd: AdPlacementEntity?,
    language: PortalLanguage,
    onDismiss: () -> Unit,
    onSave: (AdPlacementEntity) -> Unit
) {
    val context = LocalContext.current

    var title by remember { mutableStateOf(initialAd?.title.orEmpty()) }
    var adType by remember { mutableStateOf(AdType.fromName(initialAd?.adType ?: AdType.IMAGE_BANNER.name)) }
    var slot by remember { mutableStateOf(AdPlacementSlot.fromName(initialAd?.slot ?: AdPlacementSlot.FEED_INLINE.name)) }
    var imageUri by remember { mutableStateOf(initialAd?.imageUri?.ifBlank { "drawable:img_ad_banner_de" } ?: "drawable:img_ad_banner_de") }
    var targetUrl by remember { mutableStateOf(initialAd?.targetUrl.orEmpty()) }
    var htmlCode by remember { mutableStateOf(initialAd?.htmlCode.orEmpty()) }
    var textHeadline by remember { mutableStateOf(initialAd?.textHeadline.orEmpty()) }
    var textBody by remember { mutableStateOf(initialAd?.textBody.orEmpty()) }
    var textCtaLabel by remember { mutableStateOf(initialAd?.textCtaLabel.orEmpty()) }
    var textAccentColor by remember { mutableStateOf(initialAd?.textAccentColor?.ifBlank { "CORAL" } ?: "CORAL") }
    var heightDp by remember { mutableIntStateOf(initialAd?.heightDp ?: 120) }
    var isActive by remember { mutableStateOf(initialAd?.isActive ?: true) }
    var durationUnit by remember {
        mutableStateOf(AdDurationUnit.fromName(initialAd?.durationUnit ?: AdDurationUnit.UNLIMITED.name))
    }
    var durationValueText by remember {
        mutableStateOf(
            if ((initialAd?.durationValue ?: 0) > 0) initialAd!!.durationValue.toString() else "24"
        )
    }
    val isNewAd = initialAd == null || initialAd.id == 0L
    var resetTimerFromNow by remember { mutableStateOf(isNewAd) }
    var showHtmlPreview by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            imageUri = uri.toString()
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
            color = MaterialTheme.colorScheme.surface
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
                        text = if (isNewAd) {
                            PortalText.tr(language, "Додати рекламу", "Neue Werbung", "Add Ad Placement", "הוסף פרסומת", "Ajouter une pub", "Добавить рекламу")
                        } else {
                            PortalText.tr(language, "Редагувати рекламу", "Werbung bearbeiten", "Edit Ad Placement", "ערוך פרסומת", "Modifier la pub", "Редактировать рекламу")
                        },
                        style = MaterialTheme.typography.titleLarge
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_back))
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        validationError = null
                    },
                    label = { Text(PortalText.tr(language, "Назва реклами *", "Name der Anzeige *", "Ad Name *", "שם המודעה *", "Nom de l'annonce *", "Название рекламы *")) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_ad_title")
                )

                Text(
                    text = PortalText.tr(language, "Формат реклами", "Werbeformat", "Ad Format", "פורמט פרסומת", "Format", "Формат рекламы"),
                    style = MaterialTheme.typography.labelLarge
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AdType.entries.forEach { type ->
                        FilterChip(
                            selected = adType == type,
                            onClick = {
                                adType = type
                                validationError = null
                            },
                            label = { Text(type.label(language)) },
                            modifier = Modifier.testTag("ad_type_chip_${type.name}")
                        )
                    }
                }

                Text(
                    text = PortalText.tr(language, "Місце розміщення", "Platzierung (Slot)", "Placement Slot", "מיקום", "Emplacement", "Место размещения"),
                    style = MaterialTheme.typography.labelLarge
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AdPlacementSlot.entries.forEach { s ->
                        FilterChip(
                            selected = slot == s,
                            onClick = { slot = s },
                            label = { Text(s.label(language)) }
                        )
                    }
                }

                when (adType) {
                    AdType.IMAGE_BANNER -> {
                        Text(
                            text = PortalText.tr(language, "Висота (dp)", "Höhe (dp)", "Height (dp)", "גובה (dp)", "Hauteur (dp)", "Высота (dp)"),
                            style = MaterialTheme.typography.labelLarge
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(96, 120, 160, 240).forEach { h ->
                                FilterChip(
                                    selected = heightDp == h,
                                    onClick = { heightDp = h },
                                    label = { Text("${h}dp") }
                                )
                            }
                        }

                        DealMediaImage(
                            imageUri = imageUri,
                            contentDescription = stringResource(R.string.cd_ad_banner),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(heightDp.coerceIn(80, 180).dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(PortalText.tr(language, "З галереї", "Bild wählen", "Pick image", "בחר תמונה", "Image", "Картинка"))
                            }
                            OutlinedButton(
                                onClick = { imageUri = "drawable:img_ad_banner_de" },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("DE Banner")
                            }
                        }

                        OutlinedTextField(
                            value = imageUri,
                            onValueChange = { imageUri = it },
                            label = { Text("Image URL") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = targetUrl,
                            onValueChange = { targetUrl = it },
                            label = { Text("Target URL (https://...)") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    AdType.TEXT_AD -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = PortalText.tr(language, "Швидкий шаблон", "Vorlage", "Quick Preset", "תבנית מהירה", "Modèle rapide", "Быстрый шаблон"),
                                style = MaterialTheme.typography.labelLarge
                            )
                            TextButton(
                                onClick = {
                                    if (title.isBlank()) title = "UA CPA Partner"
                                    textHeadline = "🇺🇦 Гарячі знижки та кешбек UA"
                                    textBody = "Підключіть своє партнерське посилання SalesDoubler або Admitad UA."
                                    textCtaLabel = "Забрати →"
                                    textAccentColor = "UKRAINE"
                                    if (targetUrl.isBlank()) targetUrl = "https://www.salesdoubler.com.ua"
                                    validationError = null
                                },
                                modifier = Modifier.testTag("ad_ua_cpa_preset_button")
                            ) {
                                Text("🇺🇦 UA CPA")
                            }
                        }
                        OutlinedTextField(
                            value = textHeadline,
                            onValueChange = {
                                textHeadline = it
                                validationError = null
                            },
                            label = {
                                Text(
                                    PortalText.tr(
                                        language,
                                        uk = "Заголовок текстової реклами *",
                                        de = "Text-Überschrift *",
                                        en = "Text Ad Headline *",
                                        he = "כותרת מודעת טקסט *",
                                        fr = "Titre de l'annonce *",
                                        ru = "Заголовок текстовой рекламы *"
                                    )
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("editor_text_ad_headline")
                        )

                        OutlinedTextField(
                            value = textBody,
                            onValueChange = { textBody = it },
                            label = {
                                Text(
                                    PortalText.tr(
                                        language,
                                        uk = "Основний текст оголошення",
                                        de = "Anzeigentext",
                                        en = "Ad Copy / Description",
                                        he = "תוכן המודעה",
                                        fr = "Texte de l'annonce",
                                        ru = "Текст объявления"
                                    )
                                )
                            },
                            minLines = 2,
                            maxLines = 4,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("editor_text_ad_body")
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = textCtaLabel,
                                onValueChange = { textCtaLabel = it },
                                label = { Text(PortalText.tr(language, "Текст кнопки", "Button-Text", "CTA Label", "טקסט כפתור", "Bouton", "Кнопка")) },
                                placeholder = { Text("Детальніше →") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = targetUrl,
                                onValueChange = { targetUrl = it },
                                label = { Text("Link (https://...)") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Text(
                            text = PortalText.tr(language, "Стиль картки", "Stil / Farbe", "Card Style", "סגנון כרטיס", "Couleur", "Стиль карточки"),
                            style = MaterialTheme.typography.labelLarge
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                "CORAL" to "Coral",
                                "EMERALD" to "Emerald",
                                "GOLD" to "Gold",
                                "UKRAINE" to "UA 🇺🇦"
                            ).forEach { (key, label) ->
                                FilterChip(
                                    selected = textAccentColor == key,
                                    onClick = { textAccentColor = key },
                                    label = { Text(label) }
                                )
                            }
                        }

                        if (textHeadline.isNotBlank() || textBody.isNotBlank()) {
                            TextAdBannerView(
                                headline = textHeadline.ifBlank { title.ifBlank { "Preview" } },
                                body = textBody,
                                ctaLabel = textCtaLabel,
                                accentKey = textAccentColor,
                                targetUrl = targetUrl,
                                language = language,
                                onClick = {}
                            )
                        }
                    }

                    AdType.HTML_CODE -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "HTML-Code (UA / DE)",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                TextButton(
                                    onClick = {
                                        htmlCode = DEFAULT_UKRAINIAN_HTML_AD_SNIPPET
                                        showHtmlPreview = true
                                    },
                                    modifier = Modifier.testTag("ad_ua_html_template_button")
                                ) {
                                    Text("UA 🇺🇦")
                                }
                                TextButton(
                                    onClick = {
                                        htmlCode = DEFAULT_GERMAN_HTML_AD_SNIPPET
                                        showHtmlPreview = true
                                    },
                                    modifier = Modifier.testTag("ad_de_html_template_button")
                                ) {
                                    Icon(Icons.Rounded.Code, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("DE")
                                }
                            }
                        }

                        OutlinedTextField(
                            value = htmlCode,
                            onValueChange = {
                                htmlCode = it
                                validationError = null
                            },
                            placeholder = { Text("<a href=\"https://...\">...</a>") },
                            minLines = 5,
                            maxLines = 10,
                            textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("editor_ad_html_code")
                        )

                        Text(
                            text = PortalText.tr(
                                language,
                                uk = "Підтримуються <img>, <a href=\"https://...\"> та #HEX-кольори. <script> (AdSense JS) вирізаються — вставляйте прямі UA-партнерські посилання.",
                                de = "Unterstützt <img>, <a href=\"https://...\"> & #HEX-Farben. <script>-Tags werden aus Sicherheitsgründen entfernt.",
                                en = "Supports <img>, <a href=\"https://...\"> & #HEX colors. <script> tags (e.g. AdSense JS) are stripped — use direct partner links.",
                                he = "תומך ב-<img>, <a href=\"https://...\"> וצבעי #HEX. תגיות <script> מוסרות — השתמשו בקישור שותפים ישיר.",
                                fr = "Prend en charge <img>, <a href=\"https://...\"> et #HEX. Les balises <script> sont supprimées.",
                                ru = "Поддерживаются <img>, <a href=\"https://...\"> и #HEX-цвета. Теги <script> (AdSense JS) вырезаются — используйте прямые UA-партнёрские ссылки."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedButton(
                            onClick = { showHtmlPreview = !showHtmlPreview },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                if (showHtmlPreview) {
                                    PortalText.tr(language, "Сховати прев'ю", "Vorschau ausblenden", "Hide preview", "הסתר תצוגה", "Masquer", "Скрыть предпросмотр")
                                } else {
                                    PortalText.tr(language, "Перевірити HTML", "HTML-Vorschau", "Preview HTML", "תצוגה מקדימה", "Aperçu HTML", "Предпросмотр HTML")
                                }
                            )
                        }

                        if (showHtmlPreview && htmlCode.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, EmeraldSecondary.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                HtmlAdBannerView(
                                    htmlSnippet = htmlCode,
                                    heightDp = heightDp.coerceIn(72, 260),
                                    language = language,
                                    onLinkClicked = {},
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(6.dp)
                                )
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(PortalText.tr(language, "Реклама активна (вкл/викл)", "Anzeige aktiv (Ein/Aus)", "Ad Active (Manual On/Off)", "מודעה פעילה (ידני)", "Active (On/Off)", "Реклама активна (вкл/выкл)"))
                            Switch(
                                checked = isActive,
                                onCheckedChange = { isActive = it },
                                modifier = Modifier.testTag("editor_ad_active_switch")
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Timer, contentDescription = null, tint = EmeraldSecondary, modifier = Modifier.size(18.dp))
                            Text(
                                text = PortalText.tr(
                                    language,
                                    uk = "Таймер показу (хв / год / міс / роки)",
                                    de = "Laufzeit-Timer (Min / Std / Mon / Jahre)",
                                    en = "Display Timer (Min / Hours / Months / Years)",
                                    he = "טיימר תצוגה (דקות / שעות / חודשים / שנים)",
                                    fr = "Minuteur d'affichage (Min / Heures / Mois / Ans)",
                                    ru = "Таймер показа (минуты / часы / месяцы / годы)"
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                color = EmeraldSecondary
                            )
                        }

                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AdDurationUnit.entries.forEach { unit ->
                                FilterChip(
                                    selected = durationUnit == unit,
                                    onClick = {
                                        durationUnit = unit
                                        resetTimerFromNow = true
                                    },
                                    label = { Text(unit.label(language)) },
                                    modifier = Modifier.testTag("ad_duration_unit_${unit.name}")
                                )
                            }
                        }

                        if (durationUnit != AdDurationUnit.UNLIMITED) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = durationValueText,
                                    onValueChange = {
                                        durationValueText = it.filter { ch -> ch.isDigit() }.take(5)
                                        resetTimerFromNow = true
                                    },
                                    label = {
                                        Text(PortalText.tr(language, "Кількість", "Dauer", "Amount", "כמות", "Durée", "Количество"))
                                    },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("editor_ad_duration_value")
                                )
                                if (initialAd != null) {
                                    FilterChip(
                                        selected = resetTimerFromNow,
                                        onClick = { resetTimerFromNow = !resetTimerFromNow },
                                        label = {
                                            Text(PortalText.tr(language, "Відлік з зараз", "Ab jetzt", "Restart now", "התחל מעכשיו", "Dès maintenant", "Заново сейчас"))
                                        }
                                    )
                                }
                            }
                        }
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
                        if (title.isBlank()) {
                            validationError = PortalText.tr(
                                language,
                                uk = "Вкажіть назву реклами.",
                                de = "Bitte Namen eingeben.",
                                en = "Please enter ad name.",
                                he = "נא להזין שם מודעה.",
                                fr = "Entrez un nom d'annonce.",
                                ru = "Укажите название рекламы."
                            )
                            return@Button
                        }
                        if (adType == AdType.HTML_CODE && htmlCode.isBlank()) {
                            validationError = PortalText.tr(
                                language,
                                uk = "Вставте HTML-код реклами.",
                                de = "Bitte HTML-Code einfügen.",
                                en = "Please enter HTML code.",
                                he = "נא להזין קוד HTML.",
                                fr = "Entrez le code HTML.",
                                ru = "Вставьте HTML-код рекламы."
                            )
                            return@Button
                        }
                        if (adType == AdType.TEXT_AD && textHeadline.isBlank()) {
                            validationError = PortalText.tr(
                                language,
                                uk = "Введіть заголовок текстової реклами.",
                                de = "Bitte Text-Überschrift eingeben.",
                                en = "Please enter a text ad headline.",
                                he = "נא להזין כותרת למודעת הטקסט.",
                                fr = "Entrez un titre pour l'annonce.",
                                ru = "Введите заголовок текстовой рекламы."
                            )
                            return@Button
                        }
                        val now = System.currentTimeMillis()
                        val parsedDuration = if (durationUnit == AdDurationUnit.UNLIMITED) {
                            0
                        } else {
                            (durationValueText.toIntOrNull() ?: 1).coerceAtLeast(1)
                        }
                        val computedExpiresAt = when {
                            durationUnit == AdDurationUnit.UNLIMITED -> null
                            initialAd == null || resetTimerFromNow ||
                                initialAd.durationUnit != durationUnit.name ||
                                initialAd.durationValue != parsedDuration ->
                                durationUnit.computeExpiresAt(now, parsedDuration)
                            else -> initialAd.expiresAtMillis
                        }
                        onSave(
                            AdPlacementEntity(
                                id = initialAd?.id ?: 0L,
                                title = title.trim(),
                                adType = adType.name,
                                slot = slot.name,
                                imageUri = imageUri.trim(),
                                targetUrl = targetUrl.trim(),
                                htmlCode = htmlCode,
                                textHeadline = textHeadline.trim(),
                                textBody = textBody.trim(),
                                textCtaLabel = textCtaLabel.trim(),
                                textAccentColor = textAccentColor,
                                heightDp = heightDp,
                                isActive = isActive,
                                durationValue = parsedDuration,
                                durationUnit = durationUnit.name,
                                expiresAtMillis = computedExpiresAt,
                                clicksCount = initialAd?.clicksCount ?: 0,
                                createdAt = initialAd?.createdAt ?: now
                            )
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("save_ad_button")
                ) {
                    Text(
                        text = PortalText.tr(language, "Зберегти рекламу", "Werbung speichern", "Save Ad", "שמור מודעה", "Enregistrer", "Сохранить рекламу"),
                        color = Color.White
                    )
                }
            }
        }
    }
}

private val DEFAULT_UKRAINIAN_HTML_AD_SNIPPET = """
<div style="font-family:sans-serif;background:linear-gradient(135deg,#0057B7,#003B7E);color:#fff;padding:14px 16px;border-radius:14px;display:flex;align-items:center;justify-content:space-between;">
  <div>
    <div style="font-size:10px;font-weight:700;opacity:0.9;letter-spacing:0.6px;">РЕКЛАМА • УКРАЇНА 🇺🇦</div>
    <div style="font-size:15px;font-weight:800;margin-top:3px;">Кешбек та промокоди UA до -60%!</div>
    <div style="font-size:12px;opacity:0.92;margin-top:2px;">SalesDoubler / Admitad партнерська пропозиція</div>
  </div>
  <a href="https://www.salesdoubler.com.ua" style="background:#FFD700;color:#1A1C1E;text-decoration:none;font-weight:800;font-size:12px;padding:9px 13px;border-radius:10px;white-space:nowrap;">Забрати →</a>
</div>
""".trimIndent()

private val DEFAULT_GERMAN_HTML_AD_SNIPPET = """
<div style="font-family:sans-serif;background:linear-gradient(135deg,#FF5722,#FF8A65);color:#fff;padding:14px 16px;border-radius:14px;display:flex;align-items:center;justify-content:space-between;">
  <div>
    <div style="font-size:10px;font-weight:700;opacity:0.9;letter-spacing:0.6px;">ANZEIGE • DEUTSCHLAND</div>
    <div style="font-size:15px;font-weight:800;margin-top:3px;">Gratis Versand + 20 € Rabatt!</div>
    <div style="font-size:12px;opacity:0.92;margin-top:2px;">Nur für kurze Zeit bei Partner-Shops</div>
  </div>
  <a href="https://www.google.com/search?q=deals+deutschland" style="background:#fff;color:#D84315;text-decoration:none;font-weight:800;font-size:12px;padding:9px 13px;border-radius:10px;white-space:nowrap;">Zum Angebot</a>
</div>
""".trimIndent()
