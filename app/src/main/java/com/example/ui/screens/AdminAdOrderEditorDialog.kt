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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Save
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.AdCurrency
import com.example.data.model.AdDurationUnit
import com.example.data.model.AdOrderEntity
import com.example.data.model.AdOrderStatus
import com.example.data.model.AdPlacementEntity
import com.example.data.model.AdPlacementSlot
import com.example.data.model.AdType
import com.example.data.model.PortalLanguage
import com.example.ui.PortalText
import com.example.ui.components.AdPlacementBlock
import com.example.ui.components.DealMediaImage
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary

@Composable
fun AdminAdOrderEditorDialog(
    order: AdOrderEntity,
    language: PortalLanguage,
    startInPreview: Boolean = false,
    onDismiss: () -> Unit,
    onSaveOrderEdits: (AdOrderEntity) -> Unit,
    onApproveAndPublish: (Long, AdPlacementEntity) -> Unit,
    onRejectOrder: ((Long) -> Unit)? = null
) {
    val context = LocalContext.current
    val currency = AdCurrency.fromCode(order.currency)
    val orderStatus = AdOrderStatus.fromName(order.status)

    var adTitle by remember(order.id) { mutableStateOf(order.adTitle.ifBlank { order.planTitle }) }
    var adType by remember(order.id) {
        mutableStateOf(
            if (order.imageUri.isNotBlank()) AdType.IMAGE_BANNER else AdType.TEXT_AD
        )
    }
    var slot by remember(order.id) { mutableStateOf(AdPlacementSlot.fromName(order.slot)) }
    var textHeadline by remember(order.id) {
        mutableStateOf(order.adTextHeadline.ifBlank { order.adTitle })
    }
    var textBody by remember(order.id) { mutableStateOf(order.adTextBody) }
    var textCtaLabel by remember(order.id) { mutableStateOf("Детальніше →") }
    var textAccentColor by remember(order.id) { mutableStateOf("UKRAINE") }
    var targetUrl by remember(order.id) { mutableStateOf(order.targetUrl) }
    var imageUri by remember(order.id) { mutableStateOf(order.imageUri) }
    var heightDp by remember(order.id) { mutableIntStateOf(128) }
    var htmlCode by remember(order.id) { mutableStateOf("") }
    var durationUnit by remember(order.id) { mutableStateOf(AdDurationUnit.fromName(order.durationUnit)) }
    var durationValueText by remember(order.id) {
        mutableStateOf(
            if (order.durationValue > 0) order.durationValue.toString() else "24"
        )
    }

    var showPreview by remember(order.id, startInPreview) { mutableStateOf(startInPreview) }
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
            validationError = null
        }
    }

    fun parsedDuration(): Int = if (durationUnit == AdDurationUnit.UNLIMITED) {
        0
    } else {
        (durationValueText.toIntOrNull() ?: 1).coerceAtLeast(1)
    }

    fun validateInputs(): Boolean {
        val cleanTitle = adTitle.trim()
        val cleanUrl = targetUrl.trim()
        if (cleanTitle.isBlank()) {
            validationError = PortalText.tr(
                language,
                uk = "Вкажіть назву реклами.",
                de = "Bitte Namen eingeben.",
                en = "Please enter ad name.",
                he = "נא להזין שם מודעה.",
                fr = "Entrez un nom d'annonce.",
                ru = "Укажите название рекламы."
            )
            return false
        }
        if (cleanUrl.isNotBlank() &&
            !cleanUrl.startsWith("https://", ignoreCase = true) &&
            !cleanUrl.startsWith("http://", ignoreCase = true)
        ) {
            validationError = PortalText.tr(
                language,
                uk = "Посилання має починатися з https:// або http://",
                de = "Link muss mit https:// oder http:// beginnen.",
                en = "Target URL must start with https:// or http://",
                he = "הקישור חייב להתחיל ב-https:// או http://",
                fr = "Le lien doit commencer par https:// ou http://",
                ru = "Ссылка должна начинаться с https:// или http://"
            )
            return false
        }
        if (adType == AdType.IMAGE_BANNER && imageUri.trim().isBlank()) {
            validationError = PortalText.tr(
                language,
                uk = "Оберіть зображення для банера або перемкніть формат на текстову рекламу.",
                de = "Bitte ein Banner-Bild wählen oder zu Textanzeige wechseln.",
                en = "Pick a banner image or switch format to Text Ad.",
                he = "בחרו תמונה לבאנר או עברו למודעת טקסט.",
                fr = "Choisissez une image ou passez au format texte.",
                ru = "Выберите изображение баннера или переключите формат на текстовую рекламу."
            )
            return false
        }
        if (adType == AdType.TEXT_AD && textHeadline.trim().isBlank()) {
            validationError = PortalText.tr(
                language,
                uk = "Введіть заголовок текстової реклами.",
                de = "Bitte Text-Überschrift eingeben.",
                en = "Please enter text ad headline.",
                he = "נא להזין כותרת למודעת הטקסט.",
                fr = "Entrez le titre de l'annonce.",
                ru = "Введите заголовок текстовой рекламы."
            )
            return false
        }
        if (adType == AdType.HTML_CODE && htmlCode.trim().isBlank()) {
            validationError = PortalText.tr(
                language,
                uk = "Вставте HTML-код реклами або оберіть інший формат.",
                de = "Bitte HTML-Code einfügen.",
                en = "Please enter HTML code or pick another format.",
                he = "נא להזין קוד HTML.",
                fr = "Entrez le code HTML.",
                ru = "Вставьте HTML-код рекламы или выберите другой формат."
            )
            return false
        }
        return true
    }

    fun buildCandidateAdPlacement(): AdPlacementEntity {
        val now = System.currentTimeMillis()
        val parsed = parsedDuration()
        return AdPlacementEntity(
            id = 0L,
            title = adTitle.trim().ifBlank { order.planTitle },
            adType = adType.name,
            slot = slot.name,
            imageUri = imageUri.trim(),
            targetUrl = targetUrl.trim(),
            htmlCode = htmlCode,
            textHeadline = textHeadline.trim().ifBlank { adTitle.trim() },
            textBody = textBody.trim(),
            textCtaLabel = textCtaLabel.trim().ifBlank { "Детальніше →" },
            textAccentColor = textAccentColor,
            heightDp = heightDp,
            isActive = true,
            durationValue = parsed,
            durationUnit = durationUnit.name,
            expiresAtMillis = durationUnit.computeExpiresAt(now, parsed),
            createdAt = now
        )
    }

    fun buildUpdatedOrder(): AdOrderEntity {
        val parsed = parsedDuration()
        return order.copy(
            slot = slot.name,
            adTitle = adTitle.trim().ifBlank { order.planTitle },
            adTextHeadline = textHeadline.trim().ifBlank { adTitle.trim() },
            adTextBody = textBody.trim(),
            targetUrl = targetUrl.trim(),
            imageUri = imageUri.trim(),
            durationValue = parsed,
            durationUnit = durationUnit.name
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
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
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (showPreview) {
                            IconButton(
                                onClick = { showPreview = false },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("order_preview_back_to_edit_icon")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.cd_back)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (showPreview) {
                                    PortalText.tr(
                                        language,
                                        uk = "Перегляд перед публікацією",
                                        de = "Vorschau vor Veröffentlichung",
                                        en = "Pre-Publish Ad Preview",
                                        he = "תצוגה מקדימה לפני פרסום",
                                        fr = "Aperçu avant publication",
                                        ru = "Просмотр перед публикацией"
                                    )
                                } else {
                                    PortalText.tr(
                                        language,
                                        uk = "Редагування заявки #${order.id}",
                                        de = "Bestellung #${order.id} bearbeiten",
                                        en = "Edit Ad Order #${order.id}",
                                        he = "עריכת הזמנה #${order.id}",
                                        fr = "Modifier la commande #${order.id}",
                                        ru = "Редактирование заявки #${order.id}"
                                    )
                                },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${order.companyName} • ${order.advertiserEmail}",
                                style = MaterialTheme.typography.bodySmall,
                                color = EmeraldSecondary
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("close_order_editor_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close)
                        )
                    }
                }

                // Order Summary Strip
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AmberGold.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "${order.planTitle} • ${currency.formatAmount(order.quotedPrice)} • ${orderStatus.label(language)}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (showPreview) {
                                PortalText.tr(
                                    language,
                                    uk = "Ось так реклама відображатиметься на порталі після публікації.",
                                    de = "So erscheint die Anzeige nach der Freigabe auf dem Portal.",
                                    en = "This is how the ad will appear live on the portal once published.",
                                    he = "כך המודעה תופיע באתר לאחר הפרסום.",
                                    fr = "Voici comment l'annonce apparaîtra sur le portail.",
                                    ru = "Так реклама будет выглядеть на портале после публикации."
                                )
                            } else {
                                PortalText.tr(
                                    language,
                                    uk = "Виправте помилки рекламодавця, натисніть «Перегляд», а потім схваліть і опублікуйте.",
                                    de = "Tippfehler korrigieren, Vorschau prüfen und dann veröffentlichen.",
                                    en = "Fix any advertiser typos, preview live rendering, then approve and publish.",
                                    he = "תקנו שגיאות, צפו בתצוגה מקדימה ואז אשרו לפרסום.",
                                    fr = "Corrigez les fautes, prévisualisez puis approuvez.",
                                    ru = "Исправьте ошибки рекламодателя, проверьте просмотр и затем публикуйте."
                                )
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (showPreview) {
                    val candidateAd = buildCandidateAdPlacement()

                    // Live rendered ad block identical to portal feed/header
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.5.dp, EmeraldSecondary.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = PortalText.tr(
                                    language,
                                    uk = "Живий рендер блоку на порталі:",
                                    de = "Live-Vorschau im Portal:",
                                    en = "Live Portal Rendering:",
                                    he = "תצוגה חיה באתר:",
                                    fr = "Rendu réel sur le portail :",
                                    ru = "Живой рендер блока на портале:"
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldSecondary,
                                fontWeight = FontWeight.Bold
                            )
                            AdPlacementBlock(
                                ad = candidateAd,
                                language = language,
                                onAdClicked = {}
                            )
                        }
                    }

                    // Preview metadata check
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${PortalText.tr(language, "Місце", "Slot", "Slot", "מיקום", "Emplacement", "Место")}: ${slot.label(language)}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "${PortalText.tr(language, "Таймер", "Laufzeit", "Timer", "טיימר", "Durée", "Таймер")}: ${
                                    if (durationUnit == AdDurationUnit.UNLIMITED) "∞"
                                    else "${parsedDuration()} ${durationUnit.label(language)}"
                                }",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "${PortalText.tr(language, "Посилання", "Link", "Target URL", "קישור", "Lien", "Ссылка")}: ${
                                    candidateAd.targetUrl.ifBlank { "—" }
                                }",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (candidateAd.targetUrl.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else CoralPrimary
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showPreview = false },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("back_to_edit_order_button")
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(PortalText.tr(language, "Редагувати", "Bearbeiten", "Edit", "עריכה", "Modifier", "Править"))
                        }

                        OutlinedButton(
                            onClick = {
                                if (validateInputs()) {
                                    onSaveOrderEdits(buildUpdatedOrder())
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("preview_save_ad_order_edits_button")
                        ) {
                            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(PortalText.tr(language, "Зберегти", "Speichern", "Save", "שמור", "Enregistrer", "Сохранить"))
                        }
                    }

                    Button(
                        onClick = {
                            if (validateInputs()) {
                                onApproveAndPublish(order.id, buildCandidateAdPlacement())
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("preview_approve_ad_order_button")
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = PortalText.tr(
                                language,
                                uk = "Схвалити і опублікувати",
                                de = "Freigeben & Veröffentlichen",
                                en = "Approve & Publish Live",
                                he = "אשר ופרסם",
                                fr = "Approuver et publier",
                                ru = "Одобрить и опубликовать"
                            ),
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    // EDIT MODE
                    OutlinedTextField(
                        value = adTitle,
                        onValueChange = {
                            adTitle = it
                            validationError = null
                        },
                        label = {
                            Text(
                                PortalText.tr(
                                    language,
                                    uk = "Назва рекламної кампанії *",
                                    de = "Kampagnentitel *",
                                    en = "Ad Title *",
                                    he = "שם הקמפיין *",
                                    fr = "Titre de la campagne *",
                                    ru = "Название рекламы *"
                                )
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("order_editor_title")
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
                                modifier = Modifier.testTag("order_ad_type_${type.name}")
                            )
                        }
                    }

                    Text(
                        text = PortalText.tr(language, "Місце розміщення", "Platzierung", "Placement Slot", "מיקום", "Emplacement", "Место размещения"),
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
                                label = { Text(s.label(language)) },
                                modifier = Modifier.testTag("order_slot_${s.name}")
                            )
                        }
                    }

                    when (adType) {
                        AdType.IMAGE_BANNER -> {
                            Text(
                                text = PortalText.tr(language, "Висота банера (dp)", "Banner-Höhe (dp)", "Banner Height (dp)", "גובה באנר (dp)", "Hauteur (dp)", "Высота баннера (dp)"),
                                style = MaterialTheme.typography.labelLarge
                            )
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(96, 128, 160, 220).forEach { h ->
                                    FilterChip(
                                        selected = heightDp == h,
                                        onClick = { heightDp = h },
                                        label = { Text("${h}dp") }
                                    )
                                }
                            }

                            if (imageUri.isNotBlank()) {
                                DealMediaImage(
                                    imageUri = imageUri,
                                    contentDescription = stringResource(R.string.cd_ad_banner),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(heightDp.coerceIn(84, 180).dp)
                                        .clip(RoundedCornerShape(12.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("order_pick_image_button")
                                ) {
                                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(PortalText.tr(language, "З галереї", "Bild wählen", "Pick Image", "בחר תמונה", "Choisir image", "Из галереи"))
                                }

                                if (imageUri.isNotBlank()) {
                                    OutlinedButton(
                                        onClick = { imageUri = "" },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("order_clear_image_button")
                                    ) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(PortalText.tr(language, "Очистити", "Leeren", "Clear", "נקה", "Effacer", "Очистить"))
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = imageUri,
                                onValueChange = {
                                    imageUri = it
                                    validationError = null
                                },
                                label = { Text("Image URL / URI") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("order_editor_image_url")
                            )
                        }

                        AdType.TEXT_AD -> {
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
                                            uk = "Заголовок оголошення *",
                                            de = "Anzeigen-Überschrift *",
                                            en = "Text Ad Headline *",
                                            he = "כותרת המודעה *",
                                            fr = "Titre de l'annonce *",
                                            ru = "Заголовок объявления *"
                                        )
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("order_editor_headline")
                            )

                            OutlinedTextField(
                                value = textBody,
                                onValueChange = { textBody = it },
                                label = {
                                    Text(
                                        PortalText.tr(
                                            language,
                                            uk = "Текст реклами (опис)",
                                            de = "Anzeigentext",
                                            en = "Ad Copy / Description",
                                            he = "טקסט המודעה",
                                            fr = "Texte de l'annonce",
                                            ru = "Текст объявления"
                                        )
                                    )
                                },
                                minLines = 2,
                                maxLines = 5,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("order_editor_body")
                            )

                            OutlinedTextField(
                                value = textCtaLabel,
                                onValueChange = { textCtaLabel = it },
                                label = {
                                    Text(PortalText.tr(language, "Текст кнопки", "Button-Text", "CTA Button Label", "טקסט כפתור", "Bouton", "Текст кнопки"))
                                },
                                placeholder = { Text("Детальніше →") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("order_editor_cta")
                            )

                            Text(
                                text = PortalText.tr(language, "Колір / стиль блоку", "Karten-Stil", "Card Accent", "צבע כרטיס", "Style", "Цвет карточки"),
                                style = MaterialTheme.typography.labelLarge
                            )
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    "UKRAINE" to "UA 🇺🇦",
                                    "CORAL" to "Coral",
                                    "EMERALD" to "Emerald",
                                    "GOLD" to "Gold"
                                ).forEach { (key, label) ->
                                    FilterChip(
                                        selected = textAccentColor == key,
                                        onClick = { textAccentColor = key },
                                        label = { Text(label) }
                                    )
                                }
                            }
                        }

                        AdType.HTML_CODE -> {
                            OutlinedTextField(
                                value = htmlCode,
                                onValueChange = {
                                    htmlCode = it
                                    validationError = null
                                },
                                label = { Text("HTML-Code") },
                                placeholder = { Text("<a href=\"https://...\">...</a>") },
                                minLines = 4,
                                maxLines = 8,
                                textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("order_editor_html")
                            )
                        }
                    }

                    OutlinedTextField(
                        value = targetUrl,
                        onValueChange = {
                            targetUrl = it
                            validationError = null
                        },
                        label = { Text("Target URL (https://...)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("order_editor_target_url")
                    )

                    // Also keep text fields accessible even when banner image is picked if advertiser entered text
                    if (adType == AdType.IMAGE_BANNER) {
                        OutlinedTextField(
                            value = textHeadline,
                            onValueChange = { textHeadline = it },
                            label = {
                                Text(PortalText.tr(language, "Заголовок у заявці (резерв)", "Überschrift (optional)", "Order Headline (note)", "כותרת בהזמנה", "Titre (note)", "Заголовок в заявке"))
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = textBody,
                            onValueChange = { textBody = it },
                            label = {
                                Text(PortalText.tr(language, "Коментар / текст заявки", "Notiz / Text", "Order Description", "תיאור בהזמנה", "Description", "Текст заявки"))
                            },
                            minLines = 2,
                            maxLines = 3,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Duration Timer Controls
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
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.Timer, contentDescription = null, tint = EmeraldSecondary, modifier = Modifier.size(18.dp))
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "Таймер показу (хв / год / міс / роки)",
                                        de = "Laufzeit-Timer (Min / Std / Mon / Jahre)",
                                        en = "Display Timer (Min / Hours / Months / Years)",
                                        he = "טיימר תצוגה (דקות / שעות / חודשים / שנים)",
                                        fr = "Minuteur (Min / Heures / Mois / Ans)",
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
                                        onClick = { durationUnit = unit },
                                        label = { Text(unit.label(language)) },
                                        modifier = Modifier.testTag("order_duration_unit_${unit.name}")
                                    )
                                }
                            }

                            if (durationUnit != AdDurationUnit.UNLIMITED) {
                                OutlinedTextField(
                                    value = durationValueText,
                                    onValueChange = {
                                        durationValueText = it.filter { ch -> ch.isDigit() }.take(5)
                                    },
                                    label = {
                                        Text(PortalText.tr(language, "Тривалість", "Dauer", "Amount", "כמות", "Durée", "Количество"))
                                    },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("order_duration_value")
                                )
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

                    // Prominent Pre-Publish Preview Button
                    OutlinedButton(
                        onClick = {
                            if (validateInputs()) {
                                showPreview = true
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, CoralPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("preview_ad_order_button")
                    ) {
                        Icon(Icons.Rounded.Visibility, contentDescription = null, tint = CoralPrimary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = PortalText.tr(
                                language,
                                uk = "Перегляд перед публікацією",
                                de = "Vorschau vor Veröffentlichung",
                                en = "Preview Before Publishing",
                                he = "תצוגה מקדימה לפני פרסום",
                                fr = "Aperçu avant publication",
                                ru = "Просмотр перед публикацией"
                            ),
                            color = CoralPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (validateInputs()) {
                                    onSaveOrderEdits(buildUpdatedOrder())
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("save_ad_order_edits_button")
                        ) {
                            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = PortalText.tr(language, "Зберегти правки", "Speichern", "Save Edits", "שמור עריכה", "Enregistrer", "Сохранить"),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        Button(
                            onClick = {
                                if (validateInputs()) {
                                    onApproveAndPublish(order.id, buildCandidateAdPlacement())
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("approve_edited_ad_order_button")
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = PortalText.tr(language, "Опублікувати", "Live schalten", "Publish", "פרסם", "Publier", "Опубликовать"),
                                color = Color.White,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    if (orderStatus == AdOrderStatus.PENDING && onRejectOrder != null) {
                        TextButton(
                            onClick = { onRejectOrder(order.id) },
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .minimumInteractiveComponentSize()
                                .testTag("reject_ad_order_dialog_button")
                        ) {
                            Text(
                                text = PortalText.tr(language, "Відхилити заявку", "Auftrag ablehnen", "Reject Order", "דחה הזמנה", "Rejeter la commande", "Отклонить заявку"),
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}
