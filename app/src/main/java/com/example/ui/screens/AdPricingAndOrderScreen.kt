package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AdCurrency
import com.example.data.model.AdDurationUnit
import com.example.data.model.AdPlacementSlot
import com.example.data.model.AdPricingPlanEntity
import com.example.data.model.AdvertiserEntity
import com.example.data.model.PortalLanguage
import com.example.ui.PortalText
import com.example.ui.localized
import com.example.ui.components.DealMediaImage
import com.example.ui.components.YaHalyavaLogo
import com.example.ui.components.YarovoyStudioFooter
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdPricingAndOrderScreen(
    language: PortalLanguage,
    plans: List<AdPricingPlanEntity>,
    currentAdvertiser: AdvertiserEntity?,
    onBack: () -> Unit,
    onOpenAdvertiserCabinet: () -> Unit,
    onSubmitOrder: (
        plan: AdPricingPlanEntity,
        currency: AdCurrency,
        adTitle: String,
        headline: String,
        body: String,
        targetUrl: String,
        imageUri: String,
        onDone: (Boolean) -> Unit
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedCurrency by remember { mutableStateOf(AdCurrency.UAH) }
    var selectedPlanId by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(plans) {
        if (selectedPlanId == null && plans.isNotEmpty()) {
            selectedPlanId = plans.first().id
        }
    }

    val selectedPlan = plans.firstOrNull { it.id == selectedPlanId } ?: plans.firstOrNull()

    var adTitle by remember { mutableStateOf("") }
    var adHeadline by remember { mutableStateOf("") }
    var adBody by remember { mutableStateOf("") }
    var targetUrl by remember { mutableStateOf("https://") }
    var imageUri by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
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

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 780.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("ad_pricing_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                    Text(
                        text = PortalText.tr(
                            language,
                            uk = "Реклама та розцінки",
                            de = "Werbung & Preise",
                            en = "Ad Pricing & Order",
                            he = "מחירון פרסום והזמנה",
                            fr = "Tarifs Pub & Commande",
                            ru = "Расценки и заказ рекламы"
                        ),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                OutlinedButton(
                    onClick = onOpenAdvertiserCabinet,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("open_advertiser_cabinet_from_pricing")
                ) {
                    Icon(Icons.Rounded.AccountCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = currentAdvertiser?.companyName ?: PortalText.tr(
                            language, "Кабінет", "Konto", "Cabinet", "אזור אישי", "Espace", "Кабинет"
                        ),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "pricing_humor_header") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            YaHalyavaLogo(language = language, compact = true)
                            Text(
                                text = PortalText.tr(
                                    language,
                                    uk = "😂 Конкуренти вже тут, а ви ще в роздумах?",
                                    de = "😂 Ihre Konkurrenz wirbt schon — worauf warten?",
                                    en = "😂 Competitors are already live — why wait?",
                                    he = "😂 המתחרים כבר כאן — למה לחכות?",
                                    fr = "😂 Vos concurrents sont déjà là !",
                                    ru = "😂 Конкуренты уже рекламируются — не тормози!"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = CoralPrimary
                            )
                            Text(
                                text = PortalText.tr(
                                    language,
                                    uk = "Обирайте валюту (UAH ₴, EUR €, USD $, Bitcoin ₿), тариф та запускайте рекламу на YaHalyava!",
                                    de = "Währung wählen (UAH ₴, EUR €, USD $, Bitcoin ₿), Paket aussuchen & buchen!",
                                    en = "Pick your currency (UAH ₴, EUR €, USD $, Bitcoin ₿), select a plan, and launch!",
                                    he = "בחרו מטבע (UAH ₴, EUR €, USD $, Bitcoin ₿), מסלול והזמינו פרסום!",
                                    fr = "Choisissez votre devise (UAH ₴, EUR €, USD $, Bitcoin ₿) et lancez votre pub !",
                                    ru = "Выбирайте валюту (UAH ₴, EUR €, USD $, Bitcoin ₿), тариф и заказывайте рекламу!"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                item(key = "currency_selector") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = PortalText.tr(
                                language,
                                uk = "Валюта розрахунку",
                                de = "Währung wählen",
                                en = "Select Currency",
                                he = "בחירת מטבע",
                                fr = "Choisir la devise",
                                ru = "Валюта оплаты"
                            ),
                            style = MaterialTheme.typography.labelLarge
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AdCurrency.entries.forEach { currency ->
                                val isSelected = selectedCurrency == currency
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedCurrency = currency },
                                    label = {
                                        Text(
                                            text = "${currency.symbol} ${currency.code}",
                                            fontWeight = FontWeight.Bold
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmeraldSecondary,
                                        selectedLabelColor = Color.White
                                    ),
                                    modifier = Modifier.testTag("currency_chip_${currency.code}")
                                )
                            }
                        }
                    }
                }

                items(plans, key = { "plan_${it.id}" }) { plan ->
                    val locPlan = plan.localized(language)
                    val isSelected = selectedPlan?.id == plan.id
                    val durationUnit = AdDurationUnit.fromName(plan.durationUnit)
                    val slot = AdPlacementSlot.fromName(plan.slot)

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) EmeraldSecondary else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { selectedPlanId = plan.id }
                            .testTag("pricing_plan_card_${plan.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = EmeraldSecondary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Text(
                                        text = locPlan.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = CoralPrimary
                                ) {
                                    Text(
                                        text = plan.formattedPrice(selectedCurrency),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }
                            }

                            if (locPlan.description.isNotBlank()) {
                                Text(
                                    text = locPlan.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                MiniPricePill("${slot.label(language)}")
                                MiniPricePill(
                                    if (durationUnit == AdDurationUnit.UNLIMITED) {
                                        "∞"
                                    } else {
                                        "${plan.durationValue} ${durationUnit.label(language)}"
                                    }
                                )
                                AdCurrency.entries.forEach { cur ->
                                    MiniPricePill(
                                        text = plan.formattedPrice(cur),
                                        highlight = cur == selectedCurrency
                                    )
                                }
                            }
                        }
                    }
                }

                if (selectedPlan != null) {
                    item(key = "order_form_section") {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.Campaign, contentDescription = null, tint = CoralPrimary)
                                    val selLocPlan = selectedPlan.localized(language)
                                    Text(
                                        text = PortalText.tr(
                                            language,
                                            uk = "Оформити замовлення: ${selLocPlan.title}",
                                            de = "Werbung bestellen: ${selLocPlan.title}",
                                            en = "Order Ad: ${selLocPlan.title}",
                                            he = "הזמנת פרסום: ${selLocPlan.title}",
                                            fr = "Commander : ${selLocPlan.title}",
                                            ru = "Оформить рекламу: ${selLocPlan.title}"
                                        ),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }

                                if (currentAdvertiser == null) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = AmberGold.copy(alpha = 0.2f),
                                        border = BorderStroke(1.dp, AmberGold),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = PortalText.tr(
                                                    language,
                                                    uk = "Для замовлення реклами увійдіть або зареєструйте рекламний кабінет!",
                                                    de = "Bitte melden Sie sich im Werbekonto an oder registrieren Sie sich!",
                                                    en = "Sign in or register in the Advertiser Cabinet to submit an order!",
                                                    he = "התחברו או הירשמו בחשבון המפרסם כדי לשלוח הזמנה!",
                                                    fr = "Connectez-vous ou inscrivez-vous dans l'espace annonceur !",
                                                    ru = "Для заказа рекламы войдите или зарегистрируйтесь в рекламном кабинете!"
                                                ),
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Button(
                                                onClick = onOpenAdvertiserCabinet,
                                                shape = RoundedCornerShape(10.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("signin_before_order_button")
                                            ) {
                                                Text(
                                                    PortalText.tr(
                                                        language,
                                                        uk = "Увійти / Реєстрація рекламодавця",
                                                        de = "Anmelden / Registrieren",
                                                        en = "Sign In / Register Advertiser",
                                                        he = "התחברות / הרשמה למפרסם",
                                                        fr = "Connexion / Inscription",
                                                        ru = "Вход / Регистрация рекламодателя"
                                                    ),
                                                    color = Color.White
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Text(
                                        text = "${currentAdvertiser.companyName} (${currentAdvertiser.email}) • ${selectedPlan.formattedPrice(selectedCurrency)}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = EmeraldSecondary
                                    )
                                }

                                OutlinedTextField(
                                    value = adTitle,
                                    onValueChange = {
                                        adTitle = it
                                        validationError = null
                                    },
                                    label = {
                                        Text(PortalText.tr(language, "Назва кампанії *", "Kampagnenname *", "Campaign Name *", "שם קמפיין *", "Nom campagne *", "Название кампании *"))
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("order_ad_title_input")
                                )

                                OutlinedTextField(
                                    value = adHeadline,
                                    onValueChange = { adHeadline = it },
                                    label = {
                                        Text(PortalText.tr(language, "Заголовок реклами", "Anzeigen-Überschrift", "Ad Headline", "כותרת המודעה", "Titre de l'annonce", "Заголовок рекламы"))
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = adBody,
                                    onValueChange = { adBody = it },
                                    label = {
                                        Text(PortalText.tr(language, "Опис пропозиції", "Anzeigentext", "Ad Description", "תיאור ההצעה", "Description", "Текст предложения"))
                                    },
                                    minLines = 2,
                                    maxLines = 4,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = targetUrl,
                                    onValueChange = {
                                        targetUrl = it
                                        validationError = null
                                    },
                                    label = { Text("URL (https://...)") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                if (imageUri.isNotBlank()) {
                                    DealMediaImage(
                                        imageUri = imageUri,
                                        contentDescription = adTitle.ifBlank { "Ad banner" },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(120.dp)
                                            .clip(RoundedCornerShape(12.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            imagePickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(PortalText.tr(language, "Банер (опціонально)", "Banner wählen", "Pick Banner", "הוסף תמונה", "Bannière", "Баннер (опционально)"))
                                    }
                                    if (imageUri.isNotBlank()) {
                                        OutlinedButton(
                                            onClick = { imageUri = "" },
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text("✕")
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
                                        if (currentAdvertiser == null) {
                                            onOpenAdvertiserCabinet()
                                            return@Button
                                        }
                                        if (adTitle.trim().isEmpty()) {
                                            validationError = PortalText.tr(
                                                language,
                                                uk = "Введіть назву рекламної кампанії.",
                                                de = "Bitte Kampagnennamen eingeben.",
                                                en = "Please enter campaign name.",
                                                he = "נא להזין שם קמפיין.",
                                                fr = "Veuillez entrer un nom.",
                                                ru = "Введите название рекламной кампании."
                                            )
                                            return@Button
                                        }
                                        val cleanUrl = targetUrl.trim()
                                        if (cleanUrl.isNotEmpty() && cleanUrl != "https://" &&
                                            !cleanUrl.startsWith("http://", ignoreCase = true) &&
                                            !cleanUrl.startsWith("https://", ignoreCase = true)
                                        ) {
                                            validationError = PortalText.tr(
                                                language,
                                                uk = "Посилання має починатися з https:// або http://",
                                                de = "URL muss mit https:// oder http:// beginnen",
                                                en = "URL must start with https:// or http://",
                                                he = "הכתובת חייבת להתחיל ב-https://",
                                                fr = "L'URL doit commencer par https://",
                                                ru = "Ссылка должна начинаться с https:// или http://"
                                            )
                                            return@Button
                                        }
                                        onSubmitOrder(
                                            selectedPlan,
                                            selectedCurrency,
                                            adTitle,
                                            adHeadline,
                                            adBody,
                                            if (cleanUrl == "https://") "" else cleanUrl,
                                            imageUri
                                        ) { ok ->
                                            if (ok) {
                                                adTitle = ""
                                                adHeadline = ""
                                                adBody = ""
                                                targetUrl = "https://"
                                                imageUri = ""
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("submit_ad_order_button")
                                ) {
                                    Icon(Icons.Rounded.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (currentAdvertiser == null) {
                                            PortalText.tr(language, "Увійти та замовити", "Anmelden & Buchen", "Sign In & Order", "התחבר והזמן", "Se connecter & Commander", "Войти и заказать")
                                        } else {
                                            PortalText.tr(
                                                language,
                                                uk = "Замовити (${selectedPlan.formattedPrice(selectedCurrency)})",
                                                de = "Jetzt buchen (${selectedPlan.formattedPrice(selectedCurrency)})",
                                                en = "Submit Order (${selectedPlan.formattedPrice(selectedCurrency)})",
                                                he = "הזמן (${selectedPlan.formattedPrice(selectedCurrency)})",
                                                fr = "Commander (${selectedPlan.formattedPrice(selectedCurrency)})",
                                                ru = "Заказать (${selectedPlan.formattedPrice(selectedCurrency)})"
                                            )
                                        },
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "ad_pricing_footer") {
                    YarovoyStudioFooter(language = language)
                }
            }
        }
    }
}

@Composable
private fun MiniPricePill(text: String, highlight: Boolean = false) {
    Surface(
        shape = RoundedCornerShape(99.dp),
        color = if (highlight) {
            EmeraldSecondary.copy(alpha = 0.2f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        },
        border = if (highlight) BorderStroke(1.dp, EmeraldSecondary) else null
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (highlight) FontWeight.ExtraBold else FontWeight.Medium,
            color = if (highlight) EmeraldSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}
