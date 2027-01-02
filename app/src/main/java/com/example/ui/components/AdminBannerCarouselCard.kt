package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.AdminPreferencesRepository
import com.example.firebase.BannerCarouselRepository
import com.example.firebase.BannerConfig
import com.example.firebase.BannerSlide
import com.example.firebase.MediaCdnConfig
import com.example.firebase.MediaConfigRepository
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary
import kotlinx.coroutines.launch

@Composable
fun AdminBannerCarouselCard(
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val adminPrefs = remember(context) { AdminPreferencesRepository(context.applicationContext) }

    var loading by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var pendingUploadIndex by remember { mutableStateOf<Int?>(null) }
    var uploadingIndex by remember { mutableStateOf<Int?>(null) }
    var mediaCdnCfg by remember { mutableStateOf(MediaCdnConfig()) }

    var autoPlay by remember { mutableStateOf(true) }
    var heroEnabled by remember { mutableStateOf(true) }
    var feedEnabled by remember { mutableStateOf(true) }
    var adGuardEnabled by remember { mutableStateOf(true) }
    var secondsText by remember { mutableStateOf("7") }
    var feedPosText by remember { mutableStateOf("2") }
    var slides by remember { mutableStateOf(BannerCarouselRepository.DEFAULT_SLIDES) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val targetIdx = pendingUploadIndex
        pendingUploadIndex = null
        if (uri == null || targetIdx == null || targetIdx !in slides.indices) return@rememberLauncherForActivityResult
        scope.launch {
            val useCloudinary = mediaCdnCfg.isCloudinaryReady
            val token = if (useCloudinary) "" else adminPrefs.getGitHubToken()
            if (!useCloudinary && token.isBlank()) {
                onShowMessage("Вкажіть Cloudinary вище (без лімітів GitHub) або додайте GitHub Token")
                return@launch
            }
            uploadingIndex = targetIdx
            val uploadResult = if (useCloudinary) {
                MediaConfigRepository.uploadImageToCloudinary(context, uri, mediaCdnCfg)
            } else {
                BannerCarouselRepository.uploadBannerImageToGitHub(context, uri, token)
            }
            uploadResult
                .onSuccess { uploadedUrl ->
                    if (targetIdx in slides.indices) {
                        slides = slides.toMutableList().also {
                            it[targetIdx] = it[targetIdx].copy(imageUrl = uploadedUrl)
                        }
                    }
                    onShowMessage(
                        if (useCloudinary) "Завантажено в Cloudinary (авто-оптимізація)! Натисніть «Зберегти карусель»"
                        else "Картинку завантажено в GitHub! Натисніть «Зберегти карусель»"
                    )
                }
                .onFailure { err ->
                    onShowMessage(err.message ?: "Не вдалося завантажити картинку")
                }
            uploadingIndex = null
        }
    }

    fun applyConfig(cfg: BannerConfig) {
        autoPlay = cfg.autoPlay
        heroEnabled = cfg.heroCarouselEnabled
        feedEnabled = cfg.feedCarouselEnabled
        adGuardEnabled = cfg.adGuardEnabled
        secondsText = cfg.rotationSeconds.toString()
        feedPosText = cfg.feedAfterCard.toString()
        slides = BannerCarouselRepository.parseSlides(cfg.slidesJson)
    }

    suspend fun reload() {
        loading = true
        applyConfig(BannerCarouselRepository.refreshOnce(context))
        mediaCdnCfg = MediaConfigRepository.refreshOnce(context)
        loading = false
    }

    LaunchedEffect(Unit) { reload() }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("admin_banner_carousel_card"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Collections, contentDescription = null, tint = CoralPrimary, modifier = Modifier.size(22.dp))
                    Text("Карусель банерів (5+ слайдів)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                IconButton(
                    onClick = { scope.launch { reload() } },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Оновити налаштування банерів")
                }
            }

            if (loading) Text("Завантаження…", style = MaterialTheme.typography.bodySmall)

            AdminMediaCdnCard(
                config = mediaCdnCfg,
                onConfigSaved = { mediaCdnCfg = it },
                onShowMessage = onShowMessage
            )

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Як додати картинку: вставте https:// посилання або натисніть «З телефону» (якщо вказано Cloudinary вище — без лімітів GitHub + авто-WebP).",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(10.dp)
                )
            }

            BannerSwitchRow("Автозміна слайдів", autoPlay) { autoPlay = it }
            BannerSwitchRow("Головний банер під пошуком", heroEnabled) { heroEnabled = it }
            BannerSwitchRow("Слот у стрічці між акціями", feedEnabled) { feedEnabled = it }
            BannerSwitchRow("Ad-Guard (не поруч із Google рекламою)", adGuardEnabled) { adGuardEnabled = it }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = secondsText,
                    onValueChange = { secondsText = it.filter { c -> c.isDigit() }.take(2) },
                    label = { Text("Час зміни (3–60 с)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = feedPosText,
                    onValueChange = { feedPosText = it.filter { c -> c.isDigit() }.take(2) },
                    label = { Text("Після картки №") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        if (slides.size < 15) {
                            slides = slides + BannerSlide(
                                id = "s_${System.currentTimeMillis()}",
                                title = "Новий промо-банер",
                                actionType = "URL",
                                enabled = true
                            )
                        }
                    },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Додати банер")
                }
                OutlinedButton(
                    onClick = { slides = BannerCarouselRepository.DEFAULT_SLIDES },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Стартові (3D)") }
            }

            slides.forEachIndexed { idx, slide ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val resId = BannerCarouselRepository.BUILTIN_DRAWABLES[slide.imageKey]
                            if (slide.imageUrl.isNotBlank()) {
                                AsyncImage(
                                    model = slide.imageUrl,
                                    contentDescription = slide.title,
                                    placeholder = painterResource(resId ?: R.drawable.yh_hero_banner),
                                    error = painterResource(resId ?: R.drawable.yh_hero_banner),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.width(84.dp).height(48.dp).clip(RoundedCornerShape(8.dp))
                                )
                            } else {
                                Image(
                                    painter = painterResource(resId ?: R.drawable.yh_hero_banner),
                                    contentDescription = slide.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.width(84.dp).height(48.dp).clip(RoundedCornerShape(8.dp))
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Слайд #${idx + 1}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                Switch(
                                    checked = slide.enabled,
                                    onCheckedChange = { c ->
                                        slides = slides.toMutableList().also { it[idx] = slide.copy(enabled = c) }
                                    }
                                )
                            }
                            IconButton(
                                onClick = {
                                    if (idx > 0) {
                                        slides = slides.toMutableList().also {
                                            val tmp = it[idx - 1]; it[idx - 1] = it[idx]; it[idx] = tmp
                                        }
                                    }
                                },
                                enabled = idx > 0,
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) { Icon(Icons.Rounded.ArrowUpward, contentDescription = "Вище") }
                            IconButton(
                                onClick = {
                                    if (idx < slides.lastIndex) {
                                        slides = slides.toMutableList().also {
                                            val tmp = it[idx + 1]; it[idx + 1] = it[idx]; it[idx] = tmp
                                        }
                                    }
                                },
                                enabled = idx < slides.lastIndex,
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) { Icon(Icons.Rounded.ArrowDownward, contentDescription = "Нижче") }
                            IconButton(
                                onClick = { slides = slides.toMutableList().also { it.removeAt(idx) } },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) { Icon(Icons.Rounded.Delete, contentDescription = "Видалити слайд") }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = slide.showInHero,
                                onClick = { slides = slides.toMutableList().also { it[idx] = slide.copy(showInHero = !slide.showInHero) } },
                                label = { Text("Головний") }
                            )
                            FilterChip(
                                selected = slide.showInFeed,
                                onClick = { slides = slides.toMutableList().also { it[idx] = slide.copy(showInFeed = !slide.showInFeed) } },
                                label = { Text("Стрічка") }
                            )
                        }

                        OutlinedTextField(
                            value = slide.title,
                            onValueChange = { v -> slides = slides.toMutableList().also { it[idx] = slide.copy(title = v.take(100)) } },
                            label = { Text("Назва") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = slide.imageUrl,
                            onValueChange = { v -> slides = slides.toMutableList().also { it[idx] = slide.copy(imageUrl = v.take(400)) } },
                            label = { Text("https:// нова картинка (необов'язково)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                            modifier = Modifier.fillMaxWidth()
                        )
                        val isUploadingThis = uploadingIndex == idx
                        OutlinedButton(
                            onClick = {
                                pendingUploadIndex = idx
                                imagePickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            enabled = uploadingIndex == null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("admin_banner_upload_btn_$idx")
                        ) {
                            if (isUploadingThis) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("Завантаження…")
                            } else {
                                Icon(
                                    Icons.Rounded.AddPhotoAlternate,
                                    contentDescription = "Вибрати картинку з телефону",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("З телефону (галерея)")
                            }
                        }

                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                "HOTSPOTS" to "6 кнопок",
                                "SUPPORT" to "Підтримка",
                                "URL" to "Посилання",
                                "YATECH" to "YaTech",
                                "YAGAME" to "YaGame",
                                "AID" to "Допомога",
                                "JOKE" to "Жарт"
                            ).forEach { (code, lbl) ->
                                FilterChip(
                                    selected = slide.actionType == code,
                                    onClick = { slides = slides.toMutableList().also { it[idx] = slide.copy(actionType = code) } },
                                    label = { Text(lbl) }
                                )
                            }
                        }

                        if (slide.actionType == "URL") {
                            OutlinedTextField(
                                value = slide.targetUrl,
                                onValueChange = { v -> slides = slides.toMutableList().also { it[idx] = slide.copy(targetUrl = v.take(400)) } },
                                label = { Text("https:// куди вести при кліку") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            Button(
                onClick = {
                    if (saving) return@Button
                    val encoded = BannerCarouselRepository.encodeSlides(slides)
                    if (BannerCarouselRepository.parseSlides(encoded).isEmpty()) {
                        onShowMessage("Додайте хоча б один слайд із картинкою")
                        return@Button
                    }
                    saving = true
                    scope.launch {
                        val draft = BannerConfig(
                            autoPlay = autoPlay,
                            rotationSeconds = (secondsText.toIntOrNull() ?: 7).coerceIn(3, 60),
                            heroCarouselEnabled = heroEnabled,
                            feedCarouselEnabled = feedEnabled,
                            feedAfterCard = (feedPosText.toIntOrNull() ?: 2).coerceIn(1, 20),
                            adGuardEnabled = adGuardEnabled,
                            slidesJson = encoded
                        )
                        BannerCarouselRepository.saveConfig(context, draft)
                            .onSuccess {
                                applyConfig(it)
                                onShowMessage("Карусель банерів збережено!")
                            }
                            .onFailure {
                                onShowMessage("Помилка збереження (потрібен вхід адміністратора)")
                            }
                        saving = false
                    }
                },
                enabled = !saving,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("admin_save_banners_button")
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (saving) "Збереження…" else "Зберегти карусель")
            }
        }
    }
}

@Composable
private fun BannerSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
