package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AdCurrency
import com.example.data.model.AdDurationUnit
import com.example.data.model.AdOrderEntity
import com.example.data.model.AdOrderStatus
import com.example.data.model.AdvertiserEntity
import com.example.data.model.PortalLanguage
import com.example.firebase.SocialAuthProfile
import com.example.ui.PortalText
import com.example.ui.RecoveryUiState
import com.example.ui.components.CabinetSwitcherBar
import com.example.ui.components.SocialAuthButtonsCard
import com.example.ui.components.YaHalyavaLogo
import com.example.ui.components.YarovoyStudioFooter
import com.example.ui.components.resolveModerationErrorMessage
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary

@Composable
fun AdvertiserCabinetScreen(
    language: PortalLanguage,
    currentAdvertiser: AdvertiserEntity?,
    orders: List<AdOrderEntity>,
    authErrorKey: String?,
    recoveryState: RecoveryUiState,
    onLogin: (String, String) -> Unit,
    onRegister: (String, String, String, String, String) -> Unit,
    onLogout: () -> Unit,
    onClearAuthError: () -> Unit,
    onStartRecovery: (String) -> Unit,
    onConfirmRecovery: (String, String, String) -> Unit,
    onResetRecovery: () -> Unit,
    onOpenAdPricing: () -> Unit,
    onSocialAuth: (SocialAuthProfile) -> Unit = {},
    onSwitchToUserCabinet: () -> Unit = {},
    onShowMessage: (String) -> Unit = {},
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("advertiser_cabinet_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                    Text(
                        text = PortalText.tr(
                            language,
                            uk = "Кабінет рекламодавця",
                            de = "Werbekonto",
                            en = "Advertiser Cabinet",
                            he = "אזור מפרסם",
                            fr = "Espace Annonceur",
                            ru = "Кабинет рекламодателя"
                        ),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                if (currentAdvertiser != null) {
                    OutlinedButton(
                        onClick = onLogout,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("advertiser_logout_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(PortalText.tr(language, "Вийти", "Abmelden", "Logout", "יציאה", "Sortir", "Выйти"))
                    }
                }
            }

            CabinetSwitcherBar(
                language = language,
                isAdvertiserSelected = true,
                onSelectUserCabinet = onSwitchToUserCabinet,
                onSelectAdvertiserCabinet = {}
            )

            if (currentAdvertiser == null) {
                AdvertiserAuthSection(
                    language = language,
                    authErrorKey = authErrorKey,
                    recoveryState = recoveryState,
                    onLogin = onLogin,
                    onRegister = onRegister,
                    onSocialAuth = onSocialAuth,
                    onShowMessage = onShowMessage,
                    onClearAuthError = onClearAuthError,
                    onStartRecovery = onStartRecovery,
                    onConfirmRecovery = onConfirmRecovery,
                    onResetRecovery = onResetRecovery
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "advertiser_profile_card") {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, EmeraldSecondary.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = currentAdvertiser.companyName,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                val contactSummary = listOfNotNull(
                                    currentAdvertiser.email.takeIf { it.isNotBlank() },
                                    currentAdvertiser.phone.takeIf { it.isNotBlank() },
                                    currentAdvertiser.messengerHandle.takeIf { it.isNotBlank() }
                                ).joinToString(" • ")
                                if (contactSummary.isNotBlank()) {
                                    Text(
                                        text = contactSummary,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Button(
                                    onClick = onOpenAdPricing,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("cabinet_order_new_ad_button")
                                ) {
                                    Icon(Icons.Rounded.AddShoppingCart, contentDescription = null, tint = Color.White)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = PortalText.tr(
                                            language,
                                            uk = "Замовити нову рекламу",
                                            de = "Neue Werbung buchen",
                                            en = "Order New Ad",
                                            he = "הזמן פרסומת חדשה",
                                            fr = "Commander une pub",
                                            ru = "Заказать новую рекламу"
                                        ),
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    item(key = "orders_header") {
                        Text(
                            text = "${PortalText.tr(language, "Мої замовлення реклами", "Meine Werbeaufträge", "My Ad Orders", "הזמנות הפרסום שלי", "Mes commandes pub", "Мои заказы рекламы")} (${orders.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    if (orders.isEmpty()) {
                        item(key = "empty_orders") {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "Поки що немає замовлень. Натисніть «Замовити нову рекламу» — не дайте конкурентам фору! 😄",
                                        de = "Noch keine Aufträge vorhanden.",
                                        en = "No ad orders yet. Click 'Order New Ad' above!",
                                        he = "אין הזמנות עדיין.",
                                        fr = "Aucune commande pour le moment.",
                                        ru = "Заказов пока нет. Нажмите «Заказать новую рекламу»!"
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(orders, key = { "my_order_${it.id}" }) { order ->
                            val status = AdOrderStatus.fromName(order.status)
                            val currency = AdCurrency.fromCode(order.currency)
                            val durationUnit = AdDurationUnit.fromName(order.durationUnit)
                            val statusColor = when (status) {
                                AdOrderStatus.PENDING -> AmberGold
                                AdOrderStatus.APPROVED -> EmeraldSecondary
                                AdOrderStatus.REJECTED -> MaterialTheme.colorScheme.error
                            }

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = order.adTitle,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(99.dp),
                                            color = statusColor.copy(alpha = 0.18f),
                                            border = BorderStroke(1.dp, statusColor)
                                        ) {
                                            Text(
                                                text = status.label(language),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = statusColor,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${order.planTitle} • ${currency.formatAmount(order.quotedPrice)} • ${
                                            if (durationUnit == AdDurationUnit.UNLIMITED) "∞" else "${order.durationValue} ${durationUnit.label(language)}"
                                        }",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CoralPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    if (order.adTextHeadline.isNotBlank()) {
                                        Text(order.adTextHeadline, style = MaterialTheme.typography.bodySmall)
                                    }
                                    if (order.targetUrl.isNotBlank()) {
                                        Text(
                                            text = order.targetUrl,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "cabinet_footer") {
                        YarovoyStudioFooter(language = language)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdvertiserAuthSection(
    language: PortalLanguage,
    authErrorKey: String?,
    recoveryState: RecoveryUiState,
    onLogin: (String, String) -> Unit,
    onRegister: (String, String, String, String, String) -> Unit,
    onSocialAuth: (SocialAuthProfile) -> Unit,
    onShowMessage: (String) -> Unit,
    onClearAuthError: () -> Unit,
    onStartRecovery: (String) -> Unit,
    onConfirmRecovery: (String, String, String) -> Unit,
    onResetRecovery: () -> Unit
) {
    val context = LocalContext.current
    var modeTab by remember { mutableIntStateOf(0) } // 0 = Login, 1 = Register, 2 = Recovery

    var companyName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var messengerHandle by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    var recoveryEmail by remember { mutableStateOf("") }
    var recoveryCode by remember { mutableStateOf("") }
    var recoveryNewPass by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, EmeraldSecondary.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                YaHalyavaLogo(language = language, compact = true)
                Text(
                    text = PortalText.tr(
                        language,
                        uk = "Рекламний кабінет для вашого бренду та партнерів",
                        de = "Werbeplattform für Ihre Marke & Aktionen",
                        en = "Business & Partner Advertising Portal",
                        he = "פורטל הפרסום והשותפים לעסקים",
                        fr = "Portail publicitaire pour votre marque",
                        ru = "Рекламный кабинет для вашего бренда и партнёров"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        SocialAuthButtonsCard(
            language = language,
            isAdvertiserFlow = true,
            onAuthenticated = onSocialAuth,
            onMessage = { msg ->
                localError = msg
                onShowMessage(msg)
            }
        )

        TabRow(selectedTabIndex = modeTab) {
            Tab(
                selected = modeTab == 0,
                onClick = {
                    modeTab = 0
                    localError = null
                    onClearAuthError()
                },
                text = { Text(PortalText.tr(language, "Вхід", "Anmelden", "Login", "כניסה", "Connexion", "Вход")) },
                modifier = Modifier.testTag("advertiser_tab_login")
            )
            Tab(
                selected = modeTab == 1,
                onClick = {
                    modeTab = 1
                    localError = null
                    onClearAuthError()
                },
                text = { Text(PortalText.tr(language, "Реєстрація", "Registrieren", "Register", "הרשמה", "Inscription", "Регистрация")) },
                modifier = Modifier.testTag("advertiser_tab_register")
            )
            Tab(
                selected = modeTab == 2,
                onClick = {
                    modeTab = 2
                    localError = null
                    onClearAuthError()
                },
                text = { Text(PortalText.tr(language, "Пароль?", "Passwort?", "Recover", "שחזור", "Oublié ?", "Пароль?")) },
                modifier = Modifier.testTag("advertiser_tab_recover")
            )
        }

        val resolvedAuthError = localError ?: resolveModerationErrorMessage(authErrorKey, language) ?: when (authErrorKey) {
            "INVALID_CREDENTIALS" -> PortalText.tr(language, "Невірний Email/телефон або пароль.", "E-Mail oder Passwort falsch.", "Invalid credentials.", "פרטי התחברות שגויים.", "Identifiants invalides.", "Неверный Email/телефон или пароль.")
            "EMAIL_EXISTS" -> PortalText.tr(language, "Акаунт із цим Email вже існує.", "E-Mail bereits registriert.", "Email already registered.", "אימייל כבר קיים.", "E-mail déjà utilisé.", "Этот Email уже зарегистрирован.")
            "PHONE_EXISTS" -> PortalText.tr(language, "Акаунт із цим телефоном вже існує.", "Telefon bereits registriert.", "Phone already registered.", "הטלפון כבר קיים.", "Téléphone déjà utilisé.", "Этот телефон уже зарегистрирован.")
            "CONTACT_REQUIRED" -> PortalText.tr(language, "Вкажіть Email або телефон.", "E-Mail oder Telefon erforderlich.", "Provide Email or Phone.", "יש להזין אימייל או טלפון.", "E-mail ou téléphone requis.", "Укажите Email или телефон.")
            "INVALID_EMAIL" -> PortalText.tr(language, "Введіть коректний Email.", "Ungültige E-Mail.", "Enter a valid email.", "הזן אימייל תקין.", "E-mail invalide.", "Введите корректный Email.")
            "INVALID_PHONE" -> PortalText.tr(language, "Некоректний номер телефону.", "Ungültige Telefonnummer.", "Invalid phone number.", "מספר טלפון לא תקין.", "Numéro invalide.", "Некорректный номер телефона.")
            "EMPTY_COMPANY" -> PortalText.tr(language, "Введіть назву бренду або компанії.", "Firmennamen eingeben.", "Enter brand or company name.", "הזן שם חברה.", "Nom de l'entreprise.", "Введите название бренда или компании.")
            "PASSWORD_TOO_SHORT" -> PortalText.tr(language, "Пароль має містити мінімум 6 символів.", "Mindestens 6 Zeichen.", "Password must be at least 6 chars.", "לפחות 6 תווים.", "6 caractères minimum.", "Пароль должен быть не короче 6 символов.")
            else -> null
        }

        when (modeTab) {
            0 -> {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = email,
                            onValueChange = {
                                email = it
                                localError = null
                                onClearAuthError()
                            },
                            label = {
                                Text(
                                    PortalText.tr(
                                        language,
                                        uk = "Email або телефон",
                                        de = "E-Mail oder Telefon",
                                        en = "Email or Phone",
                                        he = "אימייל או טלפון",
                                        fr = "E-mail ou téléphone",
                                        ru = "Email или телефон"
                                    )
                                )
                            },
                            leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("advertiser_login_email")
                        )
                        OutlinedTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                localError = null
                                onClearAuthError()
                            },
                            label = { Text(PortalText.tr(language, "Пароль", "Passwort", "Password", "סיסמה", "Mot de passe", "Пароль")) },
                            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                            trailingIcon = {
                                IconButton(
                                    onClick = { showPassword = !showPassword },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = null
                                    )
                                }
                            },
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("advertiser_login_password")
                        )

                        if (resolvedAuthError != null) {
                            Text(
                                text = resolvedAuthError,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Button(
                            onClick = { onLogin(email, password) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("advertiser_login_submit")
                        ) {
                            Text(PortalText.tr(language, "Увійти в кабінет", "Einloggen", "Sign In", "כניסה", "Se connecter", "Войти в кабинет"), color = Color.White)
                        }

                        TextButton(
                            onClick = {
                                recoveryEmail = email
                                modeTab = 2
                                onResetRecovery()
                            },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text(PortalText.tr(language, "Забули пароль? Відновити", "Passwort vergessen?", "Forgot password? Recover", "שכחת סיסמה?", "Mot de passe oublié ?", "Забыли пароль? Восстановить"))
                        }
                    }
                }
            }

            1 -> {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = companyName,
                            onValueChange = {
                                companyName = it
                                localError = null
                                onClearAuthError()
                            },
                            label = { Text(PortalText.tr(language, "Компанія / Бренд *", "Firma / Marke *", "Company / Brand *", "שם חברה / מותג *", "Entreprise *", "Компания / Бренд *")) },
                            leadingIcon = { Icon(Icons.Rounded.Business, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("advertiser_reg_company")
                        )
                        OutlinedTextField(
                            value = email,
                            onValueChange = {
                                email = it
                                localError = null
                                onClearAuthError()
                            },
                            label = { Text("Email") },
                            leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("advertiser_reg_email")
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = {
                                phone = it
                                localError = null
                                onClearAuthError()
                            },
                            label = { Text(PortalText.tr(language, "Телефон (або для месенджера)", "Telefon", "Phone (optional)", "טלפון", "Téléphone", "Телефон (по желанию)")) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("advertiser_reg_phone")
                        )
                        OutlinedTextField(
                            value = messengerHandle,
                            onValueChange = { messengerHandle = it },
                            label = { Text(PortalText.tr(language, "Telegram / Viber / WhatsApp (@нік)", "Messenger (@Handle)", "Telegram / Viber / WhatsApp (@handle)", "קישור מסנג'ר", "Messagerie (@pseudo)", "Telegram / Viber / WhatsApp (@ник)")) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("advertiser_reg_messenger")
                        )
                        OutlinedTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                localError = null
                                onClearAuthError()
                            },
                            label = { Text(PortalText.tr(language, "Пароль (мін. 6) *", "Passwort (min. 6) *", "Password (min. 6) *", "סיסמה (מינ׳ 6) *", "Mot de passe *", "Пароль (мин. 6) *")) },
                            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                            trailingIcon = {
                                IconButton(
                                    onClick = { showPassword = !showPassword },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = null
                                    )
                                }
                            },
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("advertiser_reg_password")
                        )
                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = {
                                confirmPassword = it
                                localError = null
                            },
                            label = { Text(PortalText.tr(language, "Повторіть пароль *", "Passwort wiederholen *", "Confirm Password *", "אימות סיסמה *", "Confirmer *", "Повторите пароль *")) },
                            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                            trailingIcon = {
                                IconButton(
                                    onClick = { showPassword = !showPassword },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = null
                                    )
                                }
                            },
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("advertiser_reg_confirm")
                        )

                        if (resolvedAuthError != null) {
                            Text(
                                text = resolvedAuthError,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Button(
                            onClick = {
                                if (password != confirmPassword) {
                                    localError = PortalText.tr(language, "Паролі не співпадають.", "Passwörter stimmen nicht überein.", "Passwords do not match.", "הסיסמאות אינן תואמות.", "Mots de passe différents.", "Пароли не совпадают.")
                                    return@Button
                                }
                                onRegister(companyName, email, password, phone, messengerHandle)
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("advertiser_reg_submit")
                        ) {
                            Text(PortalText.tr(language, "Створити рекламний кабінет", "Werbekonto erstellen", "Create Advertiser Account", "צור חשבון מפרסם", "Créer un compte", "Создать рекламный кабинет"), color = Color.White)
                        }
                    }
                }
            }

            2 -> {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = PortalText.tr(
                                language,
                                uk = "Відновлення пароля по Email",
                                de = "Passwort per E-Mail zurücksetzen",
                                en = "Password Recovery by Email",
                                he = "שחזור סיסמה באימייל",
                                fr = "Récupération par e-mail",
                                ru = "Восстановление пароля по Email"
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedTextField(
                            value = recoveryEmail,
                            onValueChange = { recoveryEmail = it },
                            label = { Text("Email") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("advertiser_recovery_email")
                        )

                        Button(
                            onClick = { onStartRecovery(recoveryEmail) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("advertiser_send_recovery_code")
                        ) {
                            Text(PortalText.tr(language, "Надіслати код відновлення", "Code senden", "Send Recovery Code", "שלח קוד שחזור", "Envoyer le code", "Отправить код восстановления"), color = Color.White)
                        }

                        if (recoveryState is RecoveryUiState.CodeGenerated) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                border = BorderStroke(1.dp, EmeraldSecondary)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "${PortalText.tr(language, "Код для", "Code für", "Code for", "קוד עבור", "Code pour", "Код для")} ${recoveryState.email}: ${recoveryState.generatedCode}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            runCatching {
                                                val intent = Intent(Intent.ACTION_SENDTO).apply {
                                                    data = Uri.parse("mailto:${recoveryState.email}")
                                                    putExtra(Intent.EXTRA_SUBJECT, "YaHalyava Advertiser Recovery")
                                                    putExtra(Intent.EXTRA_TEXT, "Recovery code: ${recoveryState.generatedCode}")
                                                }
                                                context.startActivity(intent)
                                            }
                                        },
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(PortalText.tr(language, "Відкрити поштовий клієнт", "E-Mail-App öffnen", "Open Mail App", "פתח אפליקציית מייל", "Ouvrir l'e-mail", "Открыть почту"))
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = recoveryCode,
                                onValueChange = { recoveryCode = it },
                                label = { Text(PortalText.tr(language, "6-значний код", "6-stelliger Code", "6-digit code", "קוד בן 6 ספרות", "Code à 6 chiffres", "6-значный код")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("advertiser_recovery_code_input")
                            )
                            OutlinedTextField(
                                value = recoveryNewPass,
                                onValueChange = { recoveryNewPass = it },
                                label = { Text(PortalText.tr(language, "Новий пароль (мін. 6)", "Neues Passwort", "New Password (min. 6)", "סיסמה חדשה", "Nouveau mot de passe", "Новый пароль (мин. 6)")) },
                                trailingIcon = {
                                    IconButton(
                                        onClick = { showPassword = !showPassword },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                            contentDescription = null
                                        )
                                    }
                                },
                                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("advertiser_recovery_new_password")
                            )
                            Button(
                                onClick = { onConfirmRecovery(recoveryEmail, recoveryCode, recoveryNewPass) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("advertiser_confirm_recovery_button")
                            ) {
                                Text(PortalText.tr(language, "Зберегти пароль і увійти", "Speichern & Einloggen", "Save Password & Login", "שמור והתחבר", "Enregistrer & Connexion", "Сохранить пароль и войти"), color = Color.White)
                            }
                        }

                        if (recoveryState is RecoveryUiState.Error) {
                            val errText = when (recoveryState.messageKey) {
                                "EMAIL_NOT_FOUND" -> PortalText.tr(language, "Рекламодавця з таким Email не знайдено.", "E-Mail nicht gefunden.", "Advertiser email not found.", "אימייל לא נמצא.", "E-mail introuvable.", "Рекламодатель с таким Email не найден.")
                                "CODE_EXPIRED" -> PortalText.tr(language, "Код застарів. Запросіть новий.", "Code abgelaufen.", "Code expired.", "הקוד פג.", "Code expiré.", "Код устарел.")
                                "PASSWORD_TOO_SHORT" -> PortalText.tr(language, "Мінімум 6 символів.", "Mindestens 6 Zeichen.", "Min. 6 characters.", "מינ׳ 6 תווים.", "Min. 6 caractères.", "Минимум 6 символов.")
                                else -> PortalText.tr(language, "Невірний код.", "Falscher Code.", "Invalid code.", "קוד שגוי.", "Code invalide.", "Неверный код.")
                            }
                            Text(errText, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        YarovoyStudioFooter(language = language)
    }
}
