package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.DealBadge
import com.example.data.model.DealCategory
import com.example.data.model.DealEntity
import com.example.data.model.PortalLanguage
import com.example.data.model.SponsoredPartnerRegion
import com.example.ui.AdminAiDraftState
import com.example.ui.PortalText
import com.example.ui.components.DealMediaImage
import com.example.ui.components.FeaturedSponsoredDealCard
import com.example.util.ImageUrlUtils
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary

@Composable
fun AdminDealEditorDialog(
    initialDeal: DealEntity?,
    language: PortalLanguage,
    onDismiss: () -> Unit,
    onSave: (DealEntity) -> Unit,
    adminAiDraftState: AdminAiDraftState = AdminAiDraftState.Idle,
    onGenerateAiCopy: (title: String, brand: String, url: String, promoCode: String) -> Unit = { _, _, _, _ -> },
    onResetAiDraft: () -> Unit = {}
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val dealKey = remember(initialDeal?.id, initialDeal?.syncKey) {
        "${initialDeal?.id ?: 0L}_${initialDeal?.syncKey.orEmpty()}"
    }

    var title by remember(dealKey) { mutableStateOf(initialDeal?.title.orEmpty()) }
    var brandName by remember(dealKey) { mutableStateOf(initialDeal?.brandName.orEmpty()) }
    var summary by remember(dealKey) { mutableStateOf(initialDeal?.summary.orEmpty()) }
    var description by remember(dealKey) { mutableStateOf(initialDeal?.description.orEmpty()) }
    var category by remember(dealKey) {
        mutableStateOf(
            DealCategory.fromName(initialDeal?.category ?: DealCategory.GRATISPROBEN.name)
                .let { if (it == DealCategory.ALL) DealCategory.GRATISPROBEN else it }
        )
    }
    var badge by remember(dealKey) {
        mutableStateOf(DealBadge.fromName(initialDeal?.badge ?: DealBadge.GRATIS.name))
    }
    var promoCode by remember(dealKey) { mutableStateOf(initialDeal?.promoCode.orEmpty()) }
    val originalTargetUrl = remember(dealKey) { initialDeal?.targetUrl.orEmpty().trim() }
    var targetUrl by remember(dealKey) { mutableStateOf(initialDeal?.targetUrl.orEmpty()) }
    var previousTargetUrl by remember(dealKey) { mutableStateOf(initialDeal?.previousTargetUrl.orEmpty()) }
    var isLinkApproved by remember(dealKey) { mutableStateOf(initialDeal?.isLinkApproved ?: true) }
    var expiresAtLabel by remember(dealKey) { mutableStateOf(initialDeal?.expiresAtLabel.orEmpty()) }
    var imageUri by remember(dealKey) { mutableStateOf(initialDeal?.imageUri ?: "drawable:img_deal_samples") }
    var isFeatured by remember(dealKey) { mutableStateOf(initialDeal?.isFeatured ?: false) }
    var isPublished by remember(dealKey) { mutableStateOf(initialDeal?.isPublished ?: true) }
    var sponsoredRegion by remember(dealKey) { mutableStateOf(SponsoredPartnerRegion.fromDeal(initialDeal)) }
    var validationError by remember(dealKey) { mutableStateOf<String?>(null) }
    var isCopyingImage by remember(dealKey) { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        onResetAiDraft()
    }

    LaunchedEffect(adminAiDraftState) {
        if (adminAiDraftState is AdminAiDraftState.Ready) {
            summary = adminAiDraftState.summary
            description = adminAiDraftState.description
            validationError = null
        } else if (adminAiDraftState is AdminAiDraftState.Error) {
            validationError = adminAiDraftState.message
        }
    }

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
            coroutineScope.launch {
                isCopyingImage = true
                try {
                    val persisted = copyPickedImageToAppStorage(context, uri)
                    imageUri = persisted ?: uri.toString()
                } finally {
                    isCopyingImage = false
                }
            }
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
                        text = if (initialDeal == null) {
                            PortalText.tr(language, "Додати матеріал", "Neues Material", "Add Material", "הוסף מבצע", "Ajouter une offre", "Добавить материал")
                        } else {
                            PortalText.tr(language, "Редагувати матеріал", "Material bearbeiten", "Edit Material", "ערוך מבצע", "Modifier l'offre", "Редактировать материал")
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

                Text(
                    text = PortalText.tr(
                        language,
                        uk = "Партнерський статус / Шаблони локальних акцій",
                        de = "Partner-Status / Lokale Deal-Vorlagen",
                        en = "Sponsored Partner Status / Local Templates",
                        he = "סטטוס שותף ממומן / תבניות מקומיות",
                        fr = "Statut partenaire / Modèles locaux",
                        ru = "Партнёрский статус / Шаблоны локальных акций"
                    ),
                    style = MaterialTheme.typography.labelLarge
                )

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SponsoredPartnerRegion.entries.forEach { region ->
                        FilterChip(
                            selected = sponsoredRegion == region,
                            onClick = {
                                sponsoredRegion = region
                                if (region != SponsoredPartnerRegion.NONE) {
                                    isFeatured = true
                                }
                            },
                            label = { Text(region.label(language)) },
                            modifier = Modifier.testTag("deal_sponsored_region_${region.name}")
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            sponsoredRegion = SponsoredPartnerRegion.UKRAINE
                            isFeatured = true
                            isPublished = true
                            category = DealCategory.GUTSCHEINE
                            badge = DealBadge.TOP
                            brandName = "Локальний Партнер UA"
                            title = "🇺🇦 Партнерська знижка -25% + доставка по Україні"
                            summary = "Локальний український партнер: спеціальний промокод для користувачів YaHalyava."
                            description = "1. Скопіюйте промокод нижче.\n2. Перейдіть на сайт локального українського партнера.\n3. Отримайте бонус або знижку при оформленні замовлення."
                            promoCode = "HALYAVAUA"
                            expiresAtLabel = "Актуально зараз"
                            imageUri = "drawable:img_hero_promo"
                            if (targetUrl.isBlank()) targetUrl = "https://salesdoubler.pro"
                            validationError = null
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("deal_template_ua_partner")
                    ) {
                        Text(
                            PortalText.tr(language, "🇺🇦 Шаблон UA", "🇺🇦 UA Vorlage", "🇺🇦 UA Template", "🇺🇦 תבנית UA", "🇺🇦 Modèle UA", "🇺🇦 Шаблон UA"),
                            maxLines = 1
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            sponsoredRegion = SponsoredPartnerRegion.GERMANY
                            isFeatured = true
                            isPublished = true
                            category = DealCategory.GUTSCHEINE
                            badge = DealBadge.HOT
                            brandName = "Lokaler Partner DE"
                            title = "🇩🇪 20 € Rabatt + Gratis Versand bei Partner-Shops"
                            summary = "Локальна пропозиція в Німеччині: ексклюзивний бонус і безкоштовна доставка."
                            description = "1. Gutscheincode kopieren.\n2. Zum deutschen Partner-Shop wechseln.\n3. Im Warenkorb einlösen und sofort sparen!"
                            promoCode = "SPARDE20"
                            expiresAtLabel = "Nur kurze Zeit"
                            imageUri = "drawable:img_ad_banner_de"
                            if (targetUrl.isBlank()) targetUrl = "https://www.google.com/search?q=gutscheine+deutschland"
                            validationError = null
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("deal_template_de_partner")
                    ) {
                        Text(
                            PortalText.tr(language, "🇩🇪 Шаблон DE", "🇩🇪 DE Vorlage", "🇩🇪 DE Template", "🇩🇪 תבנית DE", "🇩🇪 Modèle DE", "🇩🇪 Шаблон DE"),
                            maxLines = 1
                        )
                    }
                }

                DealMediaImage(
                    imageUri = imageUri,
                    contentDescription = stringResource(R.string.cd_deal_image),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(14.dp)),
                    contentScale = ContentScale.Crop
                )

                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(PortalText.tr(language, "Обрати фото з галереї", "Bild wählen", "Pick from gallery", "בחר תמונה מהגלריה", "Choisir une image", "Выбрать из галереи"))
                }

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "drawable:img_deal_samples" to "Proben",
                        "drawable:img_deal_prizes" to "Prizes",
                        "drawable:img_hero_promo" to "Promo",
                        "drawable:img_ad_banner_de" to "Banner"
                    ).forEach { (presetUri, label) ->
                        FilterChip(
                            selected = imageUri == presetUri,
                            onClick = { imageUri = presetUri },
                            label = { Text(label) }
                        )
                    }
                }

                OutlinedTextField(
                    value = imageUri,
                    onValueChange = { imageUri = it },
                    label = { Text(PortalText.tr(language, "URL картинки (https://, Google Drive, Dropbox)", "Bild-URL (https://, Google Drive, Dropbox)", "Image URL (https://, Google Drive, Dropbox)", "כתובת תמונה (https://, Google Drive, Dropbox)", "URL d'image (https://, Google Drive, Dropbox)", "URL картинки (https://, Google Drive, Dropbox)")) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                val trimmedImg = imageUri.trim()
                if (trimmedImg.startsWith("content://", ignoreCase = true) ||
                    trimmedImg.startsWith("file://", ignoreCase = true)
                ) {
                    Text(
                        text = PortalText.tr(
                            language,
                            uk = "Фото збережено локально на цьому телефоні. Для сайту та всіх пристроїв: експортуйте portal-feed.json (фото стиснеться автоматично) або вставте посилання Google Drive / Dropbox / ImgBB / https://",
                            de = "Foto lokal gespeichert. Für Website & alle Geräte: portal-feed.json exportieren oder Link von Google Drive / Dropbox / ImgBB einfügen.",
                            en = "Saved locally on this phone. For website & all devices: export portal-feed.json (auto-embedded) or paste a Google Drive / Dropbox / ImgBB / https:// link.",
                            he = "נשמר מקומית במכשיר. לאתר ולכל המכשירים: ייצאו portal-feed.json או הדביקו קישור Google Drive / Dropbox / ImgBB.",
                            fr = "Enregistrée localement. Pour le site et les autres appareils : exportez portal-feed.json ou collez un lien Google Drive / Dropbox / ImgBB.",
                            ru = "Фото сохранено на этом телефоне. Для сайта и всех устройств: экспортируйте portal-feed.json (фото встроится автоматически) или вставьте ссылку Google Drive / Dropbox / ImgBB / https://"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else if (trimmedImg.contains("drive.google.com", ignoreCase = true) ||
                    trimmedImg.contains("dropbox.com", ignoreCase = true)
                ) {
                    Text(
                        text = PortalText.tr(
                            language,
                            uk = "Посилання з хмари буде автоматично перетворено у прямий формат картинки (переконайтеся, що доступ «Усім за посиланням»).",
                            de = "Cloud-Link wird automatisch umgewandelt (Freigabe: „Jeder mit dem Link“).",
                            en = "Cloud link will auto-convert to direct image format (make sure sharing is set to 'Anyone with the link').",
                            he = "קישור הענן יומר אוטומטית לתצוגת תמונה (וודאו שיתוף ל'כל מי שעם הקישור').",
                            fr = "Le lien cloud sera converti automatiquement (partage : « Tous les utilisateurs disposant du lien »).",
                            ru = "Облачная ссылка автоматически преобразуется в прямую картинку (убедитесь, что открыт доступ «Все, у кого есть ссылка»)."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = EmeraldSecondary
                    )
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        validationError = null
                    },
                    label = { Text(PortalText.tr(language, "Заголовок *", "Titel *", "Title *", "כותרת *", "Titre *", "Заголовок *")) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_deal_title")
                )

                OutlinedTextField(
                    value = brandName,
                    onValueChange = { brandName = it },
                    label = { Text(PortalText.tr(language, "Бренд / Магазин", "Marke / Shop", "Brand / Store", "מותג / חנות", "Marque", "Бренд / Магазин")) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = PortalText.tr(language, "Категорія", "Kategorie", "Category", "קטגוריה", "Catégorie", "Категория"),
                    style = MaterialTheme.typography.labelLarge
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DealCategory.editableCategories.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.label(language)) }
                        )
                    }
                }

                Text(
                    text = PortalText.tr(language, "Бейдж", "Badge", "Badge", "תג", "Badge", "Бейдж"),
                    style = MaterialTheme.typography.labelLarge
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DealBadge.entries.forEach { b ->
                        FilterChip(
                            selected = badge == b,
                            onClick = { badge = b },
                            label = {
                                Text(
                                    if (b == DealBadge.NONE) "-" else b.label(language)
                                )
                            }
                        )
                    }
                }

                OutlinedButton(
                    onClick = { onGenerateAiCopy(title, brandName, targetUrl, promoCode) },
                    enabled = adminAiDraftState !is AdminAiDraftState.Loading,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("editor_generate_ai_copy_btn")
                ) {
                    if (adminAiDraftState is AdminAiDraftState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = EmeraldSecondary
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = EmeraldSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        PortalText.tr(
                            language,
                            uk = "✨ Згенерувати гуморний опис ІІ",
                            de = "✨ KI-Text mit Humor generieren",
                            en = "✨ Generate witty AI copy",
                            he = "✨ צור תיאור מצחיק ב-AI",
                            fr = "✨ Générer un texte IA drôle",
                            ru = "✨ Сгенерировать описание с юмором (ИИ)"
                        ),
                        color = EmeraldSecondary
                    )
                }

                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it },
                    label = { Text(PortalText.tr(language, "Короткий опис *", "Kurzbeschreibung *", "Short Summary *", "תיאור קצר *", "Résumé *", "Краткое описание *")) },
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_deal_summary")
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(PortalText.tr(language, "Повний текст і кроки", "Vollständiger Text", "Full Details & Steps", "פרטים מלאים", "Description complète", "Полный текст и шаги")) },
                    minLines = 4,
                    maxLines = 7,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = promoCode,
                        onValueChange = { promoCode = it },
                        label = { Text(PortalText.tr(language, "Промокод", "Code", "Promo Code", "קוד קופון", "Code promo", "Промокод")) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = expiresAtLabel,
                        onValueChange = { expiresAtLabel = it },
                        label = { Text(PortalText.tr(language, "Термін дії", "Gültig bis", "Expires", "תוקף", "Expire le", "Срок")) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                val activeUrlTrimmed = targetUrl.trim()
                val displayedPrevUrl = when {
                    originalTargetUrl.isNotBlank() &&
                        !originalTargetUrl.equals(activeUrlTrimmed, ignoreCase = true) &&
                        !activeUrlTrimmed.equals(previousTargetUrl.trim(), ignoreCase = true) -> originalTargetUrl
                    previousTargetUrl.isNotBlank() &&
                        !previousTargetUrl.trim().equals(activeUrlTrimmed, ignoreCase = true) -> previousTargetUrl.trim()
                    else -> ""
                }

                OutlinedTextField(
                    value = targetUrl,
                    onValueChange = { next ->
                        val prevTrim = targetUrl.trim()
                        if (next.trim() != prevTrim && originalTargetUrl.isNotBlank() && !next.trim().equals(originalTargetUrl, ignoreCase = true)) {
                            previousTargetUrl = originalTargetUrl
                            isLinkApproved = true
                        }
                        targetUrl = next
                    },
                    label = { Text(PortalText.tr(language, "Активне посилання (https://...)", "Aktiver Link (https://...)", "Active URL (https://...)", "קישור פעיל (https://...)", "Lien actif (https://...)", "Активная ссылка (https://...)")) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_deal_target_url")
                )

                if (displayedPrevUrl.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "Попереднє посилання",
                                        de = "Vorheriger Link",
                                        en = "Previous link",
                                        he = "קישור קודם",
                                        fr = "Lien précédent",
                                        ru = "Предыдущая ссылка"
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                                ) {
                                    Text(
                                        text = PortalText.tr(
                                            language,
                                            uk = "НЕАКТИВНА",
                                            de = "INAKTIV",
                                            en = "INACTIVE",
                                            he = "לא פעיל",
                                            fr = "INACTIF",
                                            ru = "НЕАКТИВНА"
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = displayedPrevUrl,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    textDecoration = TextDecoration.LineThrough
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            OutlinedButton(
                                onClick = {
                                    val oldActive = targetUrl.trim()
                                    targetUrl = displayedPrevUrl
                                    previousTargetUrl = oldActive
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("revert_previous_url_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Restore,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    PortalText.tr(
                                        language,
                                        uk = "Повернути це посилання",
                                        de = "Diesen Link wiederherstellen",
                                        en = "Revert to this link",
                                        he = "שחזר קישור זה",
                                        fr = "Rétablir ce lien",
                                        ru = "Вернуть эту ссылку"
                                    )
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
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(PortalText.tr(language, "Опубліковано", "Veröffentlicht", "Published", "פורסם", "Publié", "Опубликовано"))
                            Switch(checked = isPublished, onCheckedChange = { isPublished = it })
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(PortalText.tr(language, "Закріпити в топі", "Hervorheben", "Featured", "מומלץ", "À la une", "В главные акции"))
                            Switch(checked = isFeatured, onCheckedChange = { isFeatured = it })
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (!isLinkApproved) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = null,
                                            tint = CoralPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Text(
                                        PortalText.tr(
                                            language,
                                            uk = "Дозволити перехід за посиланням",
                                            de = "Link-Weiterleitung erlauben",
                                            en = "Allow external link click",
                                            he = "אפשר מעבר לקישור",
                                            fr = "Autoriser l'ouverture du lien",
                                            ru = "Разрешить переход по ссылке"
                                        )
                                    )
                                }
                                Text(
                                    text = if (isLinkApproved) {
                                        PortalText.tr(
                                            language,
                                            uk = "Посилання перевірено і відкрито користувачам",
                                            de = "Geprüft & für Nutzer aktiv",
                                            en = "Reviewed & active for users",
                                            he = "נבדק ופתוח למשתמשים",
                                            fr = "Vérifié et actif",
                                            ru = "Ссылка проверена и открыта пользователям"
                                        )
                                    } else {
                                        PortalText.tr(
                                            language,
                                            uk = "Акцію видно, але перехід закрито до перевірки",
                                            de = "Deal sichtbar, Link bis Prüfung gesperrt",
                                            en = "Deal visible, link locked until approved",
                                            he = "המבצע גלוי, הקישור חסום עד אישור",
                                            fr = "Offre visible, lien bloqué avant validation",
                                            ru = "Акцию видно, но переход закрыт до проверки"
                                        )
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isLinkApproved) EmeraldSecondary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = isLinkApproved,
                                onCheckedChange = { isLinkApproved = it },
                                modifier = Modifier.testTag("deal_link_approved_switch")
                            )
                        }
                    }
                }

                if (sponsoredRegion != SponsoredPartnerRegion.NONE && title.isNotBlank()) {
                    Text(
                        text = PortalText.tr(
                            language,
                            uk = "Попередній перегляд партнерської картки",
                            de = "Live-Vorschau Partner-Karte",
                            en = "Sponsored Card Live Preview",
                            he = "תצוגה מקדימה של כרטיס שותף",
                            fr = "Aperçu carte partenaire",
                            ru = "Предпросмотр партнёрской карточки"
                        ),
                        style = MaterialTheme.typography.labelLarge
                    )
                    FeaturedSponsoredDealCard(
                        deal = DealEntity(
                            id = initialDeal?.id ?: 0L,
                            title = title.trim(),
                            summary = summary.ifBlank { title.trim() },
                            description = description,
                            category = category.name,
                            badge = badge.name,
                            brandName = brandName.ifBlank { "YaHalyava Partner" },
                            promoCode = promoCode.trim(),
                            targetUrl = targetUrl.trim(),
                            imageUri = imageUri.trim(),
                            expiresAtLabel = expiresAtLabel.trim(),
                            isFeatured = isFeatured,
                            isPublished = isPublished,
                            viewsCount = initialDeal?.viewsCount ?: 0,
                            syncKey = SponsoredPartnerRegion.applyToSyncKey(
                                existingSyncKey = initialDeal?.syncKey.orEmpty(),
                                region = sponsoredRegion,
                                fallbackId = initialDeal?.id ?: 0L
                            )
                        ),
                        region = sponsoredRegion,
                        language = language,
                        onCardClick = {},
                        onBookmarkClick = {},
                        onCopyPromoCode = {},
                        onClaimOffer = {}
                    )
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
                        if (title.isBlank() || summary.isBlank()) {
                            validationError = PortalText.tr(
                                language,
                                uk = "Заповніть заголовок і короткий опис.",
                                de = "Bitte Titel und Kurzbeschreibung ausfüllen.",
                                en = "Please enter title and summary.",
                                he = "נא למלא כותרת ותיאור קצר.",
                                fr = "Veuillez remplir le titre et le résumé.",
                                ru = "Заполните заголовок и краткое описание."
                            )
                            return@Button
                        }
                        val now = System.currentTimeMillis()
                        val rawTargetUrl = targetUrl.trim()
                        val normalizedTargetUrl = when {
                            rawTargetUrl.isBlank() -> ""
                            rawTargetUrl.startsWith("http://", ignoreCase = true) ||
                                rawTargetUrl.startsWith("https://", ignoreCase = true) -> rawTargetUrl
                            Regex("^[a-zA-Z0-9-]+(\\.[a-zA-Z0-9-]+)+([/?#].*)?$").matches(rawTargetUrl) ->
                                "https://$rawTargetUrl"
                            else -> rawTargetUrl
                        }
                        val finalPreviousUrl = when {
                            originalTargetUrl.isNotBlank() &&
                                !originalTargetUrl.equals(normalizedTargetUrl, ignoreCase = true) -> originalTargetUrl
                            previousTargetUrl.isNotBlank() &&
                                !previousTargetUrl.trim().equals(normalizedTargetUrl, ignoreCase = true) -> previousTargetUrl.trim()
                            else -> ""
                        }
                        val resolvedSyncKey = SponsoredPartnerRegion.applyToSyncKey(
                            existingSyncKey = initialDeal?.syncKey.orEmpty(),
                            region = sponsoredRegion,
                            fallbackId = initialDeal?.id ?: 0L,
                            now = now
                        )
                        onSave(
                            DealEntity(
                                id = initialDeal?.id ?: 0L,
                                title = title.trim(),
                                summary = summary.trim(),
                                description = description.trim().ifBlank { summary.trim() },
                                category = category.name,
                                badge = badge.name,
                                brandName = brandName.trim().ifBlank { "YaHalyava" },
                                promoCode = promoCode.trim(),
                                targetUrl = normalizedTargetUrl,
                                imageUri = ImageUrlUtils.normalizeCloudImageUrl(imageUri),
                                expiresAtLabel = expiresAtLabel.trim(),
                                isFeatured = isFeatured,
                                isPublished = isPublished,
                                isBookmarked = initialDeal?.isBookmarked ?: false,
                                viewsCount = initialDeal?.viewsCount ?: 0,
                                createdAt = initialDeal?.createdAt ?: now,
                                syncKey = resolvedSyncKey,
                                previousTargetUrl = finalPreviousUrl,
                                isLinkApproved = isLinkApproved
                            )
                        )
                    },
                    enabled = !isCopyingImage,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("save_deal_button")
                ) {
                    Text(
                        text = if (isCopyingImage) {
                            PortalText.tr(language, "Збереження фото...", "Foto wird gespeichert...", "Saving photo...", "שומר תמונה...", "Enregistrement de la photo...", "Сохранение фото...")
                        } else {
                            PortalText.tr(language, "Зберегти матеріал", "Material speichern", "Save Material", "שמור מבצע", "Enregistrer", "Сохранить материал")
                        },
                        color = Color.White
                    )
                }
            }
        }
    }
}

private suspend fun copyPickedImageToAppStorage(
    context: Context,
    sourceUri: Uri
): String? = withContext(Dispatchers.IO) {
    runCatching {
        val dir = File(context.filesDir, "deal_images")
        if (!dir.exists()) dir.mkdirs()
        val rawBytes = context.contentResolver.openInputStream(sourceUri)?.use { it.readBytes() }
            ?: return@runCatching null
        val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size)
            ?: return@runCatching null
        val maxSide = 1080
        val largest = maxOf(decoded.width, decoded.height)
        val scaled = if (largest > maxSide) {
            val scale = maxSide.toFloat() / largest.toFloat()
            Bitmap.createScaledBitmap(
                decoded,
                (decoded.width * scale).toInt().coerceAtLeast(1),
                (decoded.height * scale).toInt().coerceAtLeast(1),
                true
            )
        } else {
            decoded
        }
        val outFile = File(dir, "deal_${System.currentTimeMillis()}.jpg")
        FileOutputStream(outFile).use { fos ->
            scaled.compress(Bitmap.CompressFormat.JPEG, 82, fos)
        }
        if (scaled !== decoded) scaled.recycle()
        decoded.recycle()
        Uri.fromFile(outFile).toString()
    }.getOrNull()
}
