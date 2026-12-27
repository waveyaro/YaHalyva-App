package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Feedback
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.DealCategory
import com.example.data.model.DealEntity
import com.example.data.model.GiveawayEntity
import com.example.data.model.GiveawayEntryEntity
import com.example.data.model.PortalLanguage
import com.example.data.model.SubmissionStatus
import com.example.data.model.UserAccountEntity
import com.example.data.model.UserSubmissionEntity
import com.example.firebase.HunterBadgeProfile
import com.example.firebase.SocialAuthProfile
import com.example.ui.PortalText
import com.example.ui.RecoveryUiState
import com.example.ui.components.CabinetSwitcherBar
import com.example.ui.components.HumanChallenge
import com.example.ui.components.HumanCheckCard
import com.example.ui.components.SocialAuthButtonsCard
import com.example.ui.components.YaHalyavaLogo
import com.example.ui.components.YarovoyStudioFooter
import com.example.ui.components.humanCheckErrorMessage
import com.example.ui.components.resolveModerationErrorMessage
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary

@Composable
fun UserCabinetScreen(
    language: PortalLanguage,
    currentUser: UserAccountEntity?,
    userSubmissions: List<UserSubmissionEntity>,
    activeGiveaways: List<GiveawayEntity>,
    allGiveawayEntries: List<GiveawayEntryEntity>,
    latestDeals: List<DealEntity>,
    authErrorKey: String?,
    recoveryState: RecoveryUiState,
    onLogin: (String, String) -> Unit,
    onRegister: (
        fullName: String,
        email: String,
        phone: String,
        password: String,
        birthdayDayMonth: String,
        birthYear: String,
        postalAddress: String,
        giftPreferences: String,
        wantsAlerts: Boolean,
        invitedByCode: String
    ) -> Unit,
    onLogout: () -> Unit,
    onClearAuthError: () -> Unit,
    onStartRecovery: (String) -> Unit,
    onConfirmRecovery: (String, String, String) -> Unit,
    onResetRecovery: () -> Unit,
    onUpdateProfile: (
        userId: Long,
        fullName: String,
        email: String,
        phone: String,
        birthdayDayMonth: String,
        birthYear: String,
        postalAddress: String,
        giftPreferences: String,
        wantsAlerts: Boolean,
        onDone: (Boolean, String?) -> Unit
    ) -> Unit,
    onClaimDailyCheckIn: () -> Unit,
    onRecordInviteReward: () -> Unit,
    onSaveSubmission: (UserSubmissionEntity) -> Unit,
    onDeleteSubmission: (Long) -> Unit,
    onJoinGiveaway: (Long) -> Unit,
    onOpenDeal: (DealEntity) -> Unit,
    onShowMessage: (String) -> Unit,
    onSocialAuth: (SocialAuthProfile) -> Unit = {},
    onSwitchToAdvertiserCabinet: () -> Unit = {},
    onOpenFeedback: () -> Unit = {},
    equippedHunterBadge: HunterBadgeProfile? = null,
    onOpenHunterQuiz: () -> Unit = {},
    initialAuthTab: Int = 0,
    initialAuthTabNonce: Int = 0,
    returnToFeedbackHint: Boolean = false,
    initialSubTab: Int = 0,
    initialSubTabNonce: Int = 0,
    openSubmissionDialogOnLaunch: Boolean = false,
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
                            .testTag("user_cabinet_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                    Text(
                        text = PortalText.tr(
                            language,
                            uk = "Кабінет мисливця за шарою",
                            de = "Mitgliederbereich",
                            en = "Member Club & Giveaways",
                            he = "מועדון חברים והגרלות",
                            fr = "Espace Membre & Cadeaux",
                            ru = "Кабинет пользователя"
                        ),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                if (currentUser != null) {
                    OutlinedButton(
                        onClick = onLogout,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("user_logout_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(PortalText.tr(language, "Вийти", "Abmelden", "Logout", "יציאה", "Sortir", "Выйти"))
                    }
                }
            }

            CabinetSwitcherBar(
                language = language,
                isAdvertiserSelected = false,
                onSelectUserCabinet = {},
                onSelectAdvertiserCabinet = onSwitchToAdvertiserCabinet
            )

            if (currentUser == null) {
                UserAuthSection(
                    language = language,
                    authErrorKey = authErrorKey,
                    recoveryState = recoveryState,
                    initialAuthTab = initialAuthTab,
                    initialAuthTabNonce = initialAuthTabNonce,
                    returnToFeedbackHint = returnToFeedbackHint,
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
                UserCabinetContent(
                    language = language,
                    user = currentUser,
                    userSubmissions = userSubmissions,
                    activeGiveaways = activeGiveaways,
                    allGiveawayEntries = allGiveawayEntries,
                    latestDeals = latestDeals,
                    onUpdateProfile = onUpdateProfile,
                    onClaimDailyCheckIn = onClaimDailyCheckIn,
                    onRecordInviteReward = onRecordInviteReward,
                    onSaveSubmission = onSaveSubmission,
                    onDeleteSubmission = onDeleteSubmission,
                    onJoinGiveaway = onJoinGiveaway,
                    onOpenDeal = onOpenDeal,
                    onSwitchToAdvertiserCabinet = onSwitchToAdvertiserCabinet,
                    onOpenFeedback = onOpenFeedback,
                    equippedHunterBadge = equippedHunterBadge,
                    onOpenHunterQuiz = onOpenHunterQuiz,
                    initialSubTab = initialSubTab,
                    initialSubTabNonce = initialSubTabNonce,
                    openSubmissionDialogOnLaunch = openSubmissionDialogOnLaunch,
                    onShowMessage = onShowMessage
                )
            }
        }
    }
}

@Composable
private fun UserAuthSection(
    language: PortalLanguage,
    authErrorKey: String?,
    recoveryState: RecoveryUiState,
    initialAuthTab: Int = 0,
    initialAuthTabNonce: Int = 0,
    returnToFeedbackHint: Boolean = false,
    onLogin: (String, String) -> Unit,
    onRegister: (String, String, String, String, String, String, String, String, Boolean, String) -> Unit,
    onSocialAuth: (SocialAuthProfile) -> Unit,
    onShowMessage: (String) -> Unit,
    onClearAuthError: () -> Unit,
    onStartRecovery: (String) -> Unit,
    onConfirmRecovery: (String, String, String) -> Unit,
    onResetRecovery: () -> Unit
) {
    val context = LocalContext.current
    var modeTab by remember { mutableIntStateOf(initialAuthTab.coerceIn(0, 2)) } // 0 = Login, 1 = Register, 2 = Recover
    var regChallenge by remember { mutableStateOf(HumanChallenge.generate()) }
    var regChallengeAnswer by remember { mutableStateOf("") }

    LaunchedEffect(initialAuthTab, initialAuthTabNonce) {
        if (initialAuthTabNonce > 0) {
            modeTab = initialAuthTab.coerceIn(0, 2)
        }
    }

    LaunchedEffect(authErrorKey) {
        if (authErrorKey != null && modeTab == 1) {
            regChallenge = HumanChallenge.generate()
            regChallengeAnswer = ""
        }
    }

    var loginContact by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }
    var showLoginPassword by remember { mutableStateOf(false) }

    var fullName by remember { mutableStateOf("") }
    var regEmail by remember { mutableStateOf("") }
    var regPhone by remember { mutableStateOf("") }
    var regPassword by remember { mutableStateOf("") }
    var regConfirmPassword by remember { mutableStateOf("") }
    var showRegPassword by remember { mutableStateOf(false) }
    var showRegConfirmPassword by remember { mutableStateOf(false) }

    var showOptionalDetails by remember { mutableStateOf(true) }
    var birthdayDayMonth by remember { mutableStateOf("") }
    var birthYear by remember { mutableStateOf("") }
    var postalAddress by remember { mutableStateOf("") }
    var giftPreferences by remember { mutableStateOf("") }
    var invitedByCode by remember { mutableStateOf("") }
    var wantsNewDealAlerts by remember { mutableStateOf(true) }

    var recoveryContact by remember { mutableStateOf("") }
    var recoveryCode by remember { mutableStateOf("") }
    var recoveryNewPassword by remember { mutableStateOf("") }
    var showRecoveryPassword by remember { mutableStateOf(false) }

    var localError by remember { mutableStateOf<String?>(null) }

    val resolvedError = localError ?: resolveModerationErrorMessage(authErrorKey, language) ?: when (authErrorKey) {
        "INVALID_CREDENTIALS" -> PortalText.tr(language, "Невірний Email/телефон або пароль.", "Falsche Zugangsdaten.", "Invalid email/phone or password.", "פרטי התחברות שגויים.", "Identifiants invalides.", "Неверный Email/телефон или пароль.")
        "EMPTY_NAME" -> PortalText.tr(language, "Вкажіть ваше ім'я або нікнейм.", "Bitte Namen eingeben.", "Enter your name.", "הזן שם.", "Entrez votre nom.", "Укажите ваше имя.")
        "CONTACT_REQUIRED" -> PortalText.tr(language, "Вкажіть хоча б Email або номер телефону.", "E-Mail oder Telefon erforderlich.", "Provide Email or Phone.", "יש להזין אימייל או טלפון.", "E-mail ou téléphone requis.", "Укажите Email или номер телефона.")
        "INVALID_EMAIL" -> PortalText.tr(language, "Некоректний формат Email.", "Ungültige E-Mail.", "Invalid Email format.", "אימייל לא תקין.", "E-mail invalide.", "Некорректный формат Email.")
        "INVALID_PHONE" -> PortalText.tr(language, "Вкажіть коректний номер телефону (мін. 9 цифр).", "Ungültige Telefonnummer.", "Enter a valid phone number (min 9 digits).", "מספר טלפון לא תקין.", "Numéro invalide.", "Введите корректный номер телефона (мин. 9 цифр).")
        "EMAIL_EXISTS" -> PortalText.tr(language, "Користувач з таким Email вже існує.", "E-Mail bereits registriert.", "Email already registered.", "האימייל כבר קיים.", "E-mail déjà utilisé.", "Пользователь с таким Email уже существует.")
        "PHONE_EXISTS" -> PortalText.tr(language, "Користувач з таким телефоном вже існує.", "Telefon bereits registriert.", "Phone already registered.", "הטלפון כבר קיים.", "Téléphone déjà utilisé.", "Пользователь с таким телефоном уже существует.")
        "PASSWORD_TOO_SHORT" -> PortalText.tr(language, "Пароль має містити мінімум 6 символів.", "Mindestens 6 Zeichen.", "Password must be at least 6 chars.", "מינימום 6 תווים.", "6 caractères minimum.", "Пароль должен быть не короче 6 символов.")
        else -> null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (returnToFeedbackHint) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = EmeraldSecondary.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, EmeraldSecondary.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("user_auth_feedback_hint")
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Feedback, contentDescription = null, tint = EmeraldSecondary)
                    Text(
                        text = PortalText.tr(
                            language,
                            uk = "Увійдіть або зареєструйтеся по Email чи телефону, щоб надіслати відгук — після входу ви повернетеся назад автоматично.",
                            de = "Melden Sie sich per E-Mail oder Telefon an, um Feedback zu senden. Danach geht es automatisch zurück.",
                            en = "Sign in or register with Email or Phone to write feedback — you'll return automatically right after.",
                            he = "התחברו או הירשמו עם אימייל או טלפון לשליחת משוב — תחזרו אוטומטית מיד לאחר מכן.",
                            fr = "Connectez-vous ou inscrivez-vous par e-mail ou téléphone pour écrire un retour — retour automatique ensuite.",
                            ru = "Войдите или зарегистрируйтесь по Email или телефону, чтобы написать отзыв — после входа вы вернётесь обратно автоматически."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                YaHalyavaLogo(language = language, compact = true)
                Text(
                    text = PortalText.tr(
                        language,
                        uk = "🎁 Клуб постійних гостей YaHalyava!",
                        de = "🎁 YaHalyava VIP-Club!",
                        en = "🎁 Join the YaHalyava Insider Club!",
                        he = "🎁 הצטרפו למועדון YaHalyava!",
                        fr = "🎁 Rejoignez le Club YaHalyava !",
                        ru = "🎁 Клуб подписчиков и розыгрышей YaHalyava!"
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = CoralPrimary
                )
                Text(
                    text = PortalText.tr(
                        language,
                        uk = "Реєструйтеся по Email, телефону або через соцмережі й месенджери, отримуйте монети та вигравайте подарунки!",
                        de = "Per E-Mail, Telefon oder Social/Messenger anmelden & Preise gewinnen!",
                        en = "Register by Email, Phone, Socials or Messengers, collect coins & win postal giveaways!",
                        he = "הירשמו באימייל, טלפון או רשתות חברתיות וזכו במתנות!",
                        fr = "Inscrivez-vous par e-mail, téléphone ou réseaux sociaux !",
                        ru = "Регистрируйтесь по Email, телефону или через соцсети и мессенджеры, получайте монеты и выигрывайте подарки!"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        SocialAuthButtonsCard(
            language = language,
            isAdvertiserFlow = false,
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
                modifier = Modifier.testTag("user_auth_tab_login")
            )
            Tab(
                selected = modeTab == 1,
                onClick = {
                    modeTab = 1
                    localError = null
                    onClearAuthError()
                },
                text = { Text(PortalText.tr(language, "Реєстрація", "Registrieren", "Register", "הרשמה", "Inscription", "Регистрация")) },
                modifier = Modifier.testTag("user_auth_tab_register")
            )
            Tab(
                selected = modeTab == 2,
                onClick = {
                    modeTab = 2
                    localError = null
                    onClearAuthError()
                },
                text = { Text(PortalText.tr(language, "Відновлення", "Passwort?", "Recover", "שחזור", "Récupérer", "Восстановление")) },
                modifier = Modifier.testTag("user_auth_tab_recover")
            )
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
                            value = loginContact,
                            onValueChange = {
                                loginContact = it
                                localError = null
                                onClearAuthError()
                            },
                            label = {
                                Text(
                                    PortalText.tr(
                                        language,
                                        uk = "Email або номер телефону",
                                        de = "E-Mail oder Telefonnummer",
                                        en = "Email or Phone Number",
                                        he = "אימייל או מספר טלפון",
                                        fr = "E-mail ou numéro de téléphone",
                                        ru = "Email или номер телефона"
                                    )
                                )
                            },
                            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("user_login_contact")
                        )

                        OutlinedTextField(
                            value = loginPassword,
                            onValueChange = {
                                loginPassword = it
                                localError = null
                                onClearAuthError()
                            },
                            label = { Text(PortalText.tr(language, "Пароль", "Passwort", "Password", "סיסמה", "Mot de passe", "Пароль")) },
                            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                            trailingIcon = {
                                IconButton(
                                    onClick = { showLoginPassword = !showLoginPassword },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("user_login_password_eye")
                                ) {
                                    Icon(
                                        imageVector = if (showLoginPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = PortalText.tr(language, "Показати/приховати пароль", "Passwort anzeigen", "Toggle password visibility", "הצג/הסתר סיסמה", "Afficher/masquer", "Показать/скрыть пароль")
                                    )
                                }
                            },
                            visualTransformation = if (showLoginPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("user_login_password")
                        )

                        if (resolvedError != null) {
                            Text(
                                text = resolvedError,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Button(
                            onClick = { onLogin(loginContact, loginPassword) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("user_login_submit")
                        ) {
                            Text(
                                PortalText.tr(language, "Увійти в кабінет", "Einloggen", "Sign In", "כניסה", "Se connecter", "Войти в кабинет"),
                                color = Color.White
                            )
                        }

                        TextButton(
                            onClick = {
                                recoveryContact = loginContact
                                modeTab = 2
                                onResetRecovery()
                            },
                            modifier = Modifier
                                .align(Alignment.End)
                                .testTag("user_forgot_password_btn")
                        ) {
                            Text(
                                PortalText.tr(
                                    language,
                                    uk = "Забули пароль? Відновити по Email/тел.",
                                    de = "Passwort vergessen?",
                                    en = "Forgot password? Recover",
                                    he = "שכחת סיסמה? שחזור",
                                    fr = "Mot de passe oublié ?",
                                    ru = "Забыли пароль? Восстановить"
                                )
                            )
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
                            value = fullName,
                            onValueChange = {
                                fullName = it
                                localError = null
                                onClearAuthError()
                            },
                            label = { Text(PortalText.tr(language, "Ім'я або нікнейм *", "Name / Spitzname *", "Name / Nickname *", "שם מלא / כינוי *", "Nom *", "Имя или никнейм *")) },
                            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("user_reg_name")
                        )

                        Text(
                            text = PortalText.tr(
                                language,
                                uk = "Вкажіть Email або Телефон (можна обидва для зручного відновлення):",
                                de = "E-Mail oder Telefon angeben (gerne auch beides):",
                                en = "Enter Email or Phone (or both for easy recovery & prize contact):",
                                he = "הזינו אימייל או טלפון (או שניהם לשחזור נוח ויצירת קשר לזכייה):",
                                fr = "Indiquez un e-mail ou un téléphone (ou les deux) :",
                                ru = "Укажите Email или телефон (можно оба — для входа и связи при выигрыше):"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedTextField(
                            value = regEmail,
                            onValueChange = {
                                regEmail = it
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
                                .testTag("user_reg_email")
                        )

                        OutlinedTextField(
                            value = regPhone,
                            onValueChange = {
                                regPhone = it
                                localError = null
                                onClearAuthError()
                            },
                            label = { Text(PortalText.tr(language, "Номер телефону (+380...)", "Telefonnummer", "Phone Number (+380...)", "מספר טלפון", "Téléphone", "Номер телефона (+380...)")) },
                            leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("user_reg_phone")
                        )

                        OutlinedTextField(
                            value = regPassword,
                            onValueChange = {
                                regPassword = it
                                localError = null
                                onClearAuthError()
                            },
                            label = { Text(PortalText.tr(language, "Пароль (мін. 6) *", "Passwort (min. 6) *", "Password (min. 6) *", "סיסמה (מינ׳ 6) *", "Mot de passe *", "Пароль (мин. 6) *")) },
                            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                            trailingIcon = {
                                IconButton(
                                    onClick = { showRegPassword = !showRegPassword },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("user_reg_password_eye")
                                ) {
                                    Icon(
                                        imageVector = if (showRegPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = PortalText.tr(language, "Показати/приховати пароль", "Passwort anzeigen", "Toggle password visibility", "הצג/הסתר סיסמה", "Afficher/masquer", "Показать/скрыть пароль")
                                    )
                                }
                            },
                            visualTransformation = if (showRegPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("user_reg_password")
                        )

                        OutlinedTextField(
                            value = regConfirmPassword,
                            onValueChange = {
                                regConfirmPassword = it
                                localError = null
                            },
                            label = { Text(PortalText.tr(language, "Повторіть пароль *", "Passwort wiederholen *", "Confirm Password *", "אימות סיסמה *", "Confirmer le mot de passe *", "Повторите пароль *")) },
                            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                            trailingIcon = {
                                IconButton(
                                    onClick = { showRegConfirmPassword = !showRegConfirmPassword },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("user_reg_confirm_eye")
                                ) {
                                    Icon(
                                        imageVector = if (showRegConfirmPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = PortalText.tr(language, "Показати/приховати пароль", "Passwort anzeigen", "Toggle password visibility", "הצג/הסתר סיסמה", "Afficher/masquer", "Показать/скрыть пароль")
                                    )
                                }
                            },
                            visualTransformation = if (showRegConfirmPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("user_reg_confirm")
                        )

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showOptionalDetails = !showOptionalDetails }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "🎁 Дані для подарунків і розіграшів (за бажанням)",
                                        de = "🎁 Angaben für Post-Gewinne (optional)",
                                        en = "🎁 Birthday & Postal Delivery Info (Optional)",
                                        he = "🎁 פרטים למשלוח מתנות בדואר (רשות)",
                                        fr = "🎁 Infos cadeaux & adresse postale (optionnel)",
                                        ru = "🎁 Данные для подарков по почте (по желанию)"
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = if (showOptionalDetails) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = null
                                )
                            }
                        }

                        if (showOptionalDetails) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = birthdayDayMonth,
                                    onValueChange = { birthdayDayMonth = it },
                                    label = { Text(PortalText.tr(language, "День нар. (ДД.ММ)", "Geburtstag (TT.MM)", "Birthday (DD.MM)", "יום הולדת (DD.MM)", "Naissance (JJ.MM)", "День рожд. (ДД.ММ)")) },
                                    leadingIcon = { Icon(Icons.Rounded.Cake, contentDescription = null) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("user_reg_birthday")
                                )
                                OutlinedTextField(
                                    value = birthYear,
                                    onValueChange = { birthYear = it.filter { ch -> ch.isDigit() }.take(4) },
                                    label = { Text(PortalText.tr(language, "Рік (бажано)", "Jahr (opt.)", "Year (opt.)", "שנה (רשות)", "Année (opt.)", "Год рожд. (по жел.)")) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(0.8f)
                                        .testTag("user_reg_birthyear")
                                )
                            }
                            OutlinedTextField(
                                value = postalAddress,
                                onValueChange = { postalAddress = it },
                                label = { Text(PortalText.tr(language, "Поштова адреса (Місто, відділення НП / індекс)", "Postadresse für Gewinne (optional)", "Postal Address for Gifts (optional)", "כתובת למשלוח בדואר (רשות)", "Adresse postale (optionnel)", "Почтовый адрес для подарков (по желанию)")) },
                                leadingIcon = { Icon(Icons.Rounded.LocalShipping, contentDescription = null) },
                                minLines = 2,
                                maxLines = 3,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("user_reg_address")
                            )
                            OutlinedTextField(
                                value = giftPreferences,
                                onValueChange = { giftPreferences = it },
                                label = { Text(PortalText.tr(language, "Побажання щодо призів (розмір футболки, смаки...)", "Geschenkwunsch (optional)", "Gift Wishes (optional)", "העדפות מתנה (רשות)", "Souhaits cadeaux", "Пожелания к подаркам (по желанию)")) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = invitedByCode,
                                onValueChange = { invitedByCode = it },
                                label = { Text(PortalText.tr(language, "Код запрошення друга (+25 монет)", "Einladungscode (+25 Punkte)", "Friend's Invite Code (+25 pts)", "קוד הזמנה מחבר (+25)", "Code parrain (+25 pts)", "Промокод друга (+25 монет)")) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = PortalText.tr(
                                    language,
                                    uk = "Отримувати новинки та запрошення на розіграші",
                                    de = "Über neue Deals & Gewinnspiele informieren",
                                    en = "Notify me about new deals & giveaways",
                                    he = "קבל עדכונים על מבצעים והגרלות חדשות",
                                    fr = "M'alerter des nouveautés et cadeaux",
                                    ru = "Узнавать первым о новинках и розыгрышах"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = wantsNewDealAlerts,
                                onCheckedChange = { wantsNewDealAlerts = it }
                            )
                        }

                        HumanCheckCard(
                            language = language,
                            challenge = regChallenge,
                            answer = regChallengeAnswer,
                            onAnswerChange = {
                                regChallengeAnswer = it
                                localError = null
                            },
                            onRefresh = {
                                regChallenge = HumanChallenge.generate()
                                regChallengeAnswer = ""
                                localError = null
                            },
                            testTagPrefix = "user_reg_captcha"
                        )

                        if (resolvedError != null) {
                            Text(
                                text = resolvedError,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Button(
                            onClick = {
                                if (regPassword != regConfirmPassword) {
                                    localError = PortalText.tr(language, "Паролі не співпадають.", "Passwörter stimmen nicht überein.", "Passwords do not match.", "הסיסמאות אינן תואמות.", "Mots de passe différents.", "Пароли не совпадают.")
                                    return@Button
                                }
                                if (!regChallenge.matches(regChallengeAnswer)) {
                                    localError = humanCheckErrorMessage(language)
                                    regChallenge = HumanChallenge.generate()
                                    regChallengeAnswer = ""
                                    return@Button
                                }
                                onRegister(
                                    fullName,
                                    regEmail,
                                    regPhone,
                                    regPassword,
                                    birthdayDayMonth,
                                    birthYear,
                                    postalAddress,
                                    giftPreferences,
                                    wantsNewDealAlerts,
                                    invitedByCode
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("user_reg_submit")
                        ) {
                            Text(
                                PortalText.tr(language, "Зареєструватися і отримати +25 монет 🎉", "Konto erstellen (+25 Punkte)", "Create Account (+25 Bonus Coins)", "הרשמה וקבלת בונוס 🎉", "Créer mon compte 🎉", "Зарегистрироваться (+25 монет) 🎉"),
                                color = Color.White
                            )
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
                                uk = "Відновлення пароля (Email або Телефон)",
                                de = "Passwort zurücksetzen (E-Mail / Telefon)",
                                en = "Password Recovery (Email or Phone)",
                                he = "שחזור סיסמה (אימייל או טלפון)",
                                fr = "Récupération (E-mail ou Téléphone)",
                                ru = "Восстановление пароля (Email или Телефон)"
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        OutlinedTextField(
                            value = recoveryContact,
                            onValueChange = { recoveryContact = it },
                            label = { Text(PortalText.tr(language, "Ваш Email або телефон", "E-Mail oder Telefon", "Your Email or Phone", "אימייל או טלפון", "E-mail ou téléphone", "Ваш Email или телефон")) },
                            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("user_recovery_contact")
                        )

                        Button(
                            onClick = { onStartRecovery(recoveryContact) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("user_send_recovery_code")
                        ) {
                            Text(
                                PortalText.tr(language, "Отримати 6-значний код", "Code anfordern", "Get Recovery Code", "קבל קוד שחזור", "Recevoir le code", "Получить код восстановления"),
                                color = Color.White
                            )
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
                                                val target = recoveryState.email
                                                val intent = if (target.contains("@")) {
                                                    Intent(Intent.ACTION_SENDTO).apply {
                                                        data = Uri.parse("mailto:$target")
                                                        putExtra(Intent.EXTRA_SUBJECT, "YaHalyava Recovery Code")
                                                        putExtra(Intent.EXTRA_TEXT, "Code: ${recoveryState.generatedCode}")
                                                    }
                                                } else {
                                                    Intent(Intent.ACTION_SENDTO).apply {
                                                        data = Uri.parse("smsto:$target")
                                                        putExtra("sms_body", "YaHalyava recovery code: ${recoveryState.generatedCode}")
                                                    }
                                                }
                                                context.startActivity(intent)
                                            }
                                        },
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(PortalText.tr(language, "Надіслати код у пошту / SMS", "Per Mail/SMS senden", "Open Mail / SMS App", "פתח מייל / SMS", "Ouvrir Mail / SMS", "Открыть Почту / SMS"))
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = recoveryCode,
                                onValueChange = { recoveryCode = it },
                                label = { Text(PortalText.tr(language, "6-значний код", "6-stelliger Code", "6-digit code", "קוד בן 6 ספרות", "Code à 6 chiffres", "6-значный код")) },
                                leadingIcon = { Icon(Icons.Rounded.Key, contentDescription = null) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("user_recovery_code_input")
                            )

                            OutlinedTextField(
                                value = recoveryNewPassword,
                                onValueChange = { recoveryNewPassword = it },
                                label = { Text(PortalText.tr(language, "Новий пароль (мін. 6)", "Neues Passwort", "New Password (min. 6)", "סיסמה חדשה", "Nouveau mot de passe", "Новый пароль (мин. 6)")) },
                                leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                                trailingIcon = {
                                    IconButton(
                                        onClick = { showRecoveryPassword = !showRecoveryPassword },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("user_recovery_password_eye")
                                    ) {
                                        Icon(
                                            imageVector = if (showRecoveryPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                            contentDescription = PortalText.tr(language, "Показати/приховати пароль", "Passwort anzeigen", "Toggle password visibility", "הצג/הסתר סיסמה", "Afficher/masquer", "Показать/скрыть пароль")
                                        )
                                    }
                                },
                                visualTransformation = if (showRecoveryPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("user_recovery_new_password")
                            )

                            Button(
                                onClick = { onConfirmRecovery(recoveryContact, recoveryCode, recoveryNewPassword) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("user_confirm_recovery_button")
                            ) {
                                Text(PortalText.tr(language, "Зберегти пароль і увійти", "Speichern & Einloggen", "Save Password & Sign In", "שמור והתחבר", "Enregistrer & Connexion", "Сохранить пароль и войти"), color = Color.White)
                            }
                        }

                        if (recoveryState is RecoveryUiState.Error) {
                            val errText = when (recoveryState.messageKey) {
                                "CONTACT_NOT_FOUND" -> PortalText.tr(language, "Користувача з таким Email або телефоном не знайдено.", "Nutzer nicht gefunden.", "User not found.", "משתמש לא נמצא.", "Compte introuvable.", "Пользователь с таким Email или телефоном не найден.")
                                "ACCOUNT_DISABLED" -> PortalText.tr(language, "Акаунт вимкнено адміністратором.", "Konto deaktiviert.", "Account disabled.", "חשבון מושבת.", "Compte désactivé.", "Аккаунт отключён администратором.")
                                "CODE_EXPIRED" -> PortalText.tr(language, "Код застарів. Запросіть новий.", "Code abgelaufen.", "Code expired.", "הקוד פג.", "Code expiré.", "Код устарел.")
                                "PASSWORD_TOO_SHORT" -> PortalText.tr(language, "Мінімум 6 символів.", "Mindestens 6 Zeichen.", "Min. 6 chars.", "מינ׳ 6 תווים.", "Min. 6 caractères.", "Минимум 6 символов.")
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

@Composable
private fun UserCabinetContent(
    language: PortalLanguage,
    user: UserAccountEntity,
    userSubmissions: List<UserSubmissionEntity>,
    activeGiveaways: List<GiveawayEntity>,
    allGiveawayEntries: List<GiveawayEntryEntity>,
    latestDeals: List<DealEntity>,
    onUpdateProfile: (Long, String, String, String, String, String, String, String, Boolean, (Boolean, String?) -> Unit) -> Unit,
    onClaimDailyCheckIn: () -> Unit,
    onRecordInviteReward: () -> Unit,
    onSaveSubmission: (UserSubmissionEntity) -> Unit,
    onDeleteSubmission: (Long) -> Unit,
    onJoinGiveaway: (Long) -> Unit,
    onOpenDeal: (DealEntity) -> Unit,
    onSwitchToAdvertiserCabinet: () -> Unit,
    onOpenFeedback: () -> Unit,
    equippedHunterBadge: HunterBadgeProfile? = null,
    onOpenHunterQuiz: () -> Unit = {},
    initialSubTab: Int = 0,
    initialSubTabNonce: Int = 0,
    openSubmissionDialogOnLaunch: Boolean = false,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var subTab by remember { mutableIntStateOf(initialSubTab.coerceIn(0, 3)) } // 0 = Giveaways/What's New, 1 = Submit Deal, 2 = Profile, 3 = Invite Friends
    var showSubmissionDialog by remember { mutableStateOf(false) }
    var editingSubmission by remember { mutableStateOf<UserSubmissionEntity?>(null) }

    LaunchedEffect(initialSubTabNonce, initialSubTab, openSubmissionDialogOnLaunch) {
        if (initialSubTabNonce > 0) {
            subTab = initialSubTab.coerceIn(0, 3)
            if (openSubmissionDialogOnLaunch && initialSubTab == 1) {
                editingSubmission = null
                showSubmissionDialog = true
            }
        }
    }

    val todayEpoch = System.currentTimeMillis() / (24L * 60L * 60L * 1000L)
    val alreadyCheckedInToday = user.lastCheckInDayEpoch >= todayEpoch

    Column(modifier = Modifier.fillMaxSize()) {
        // Loyal Member Engagement Summary Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, EmeraldSecondary.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "👋 ${user.fullName}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                        val contactLine = listOfNotNull(
                            user.phone.takeIf { it.isNotBlank() },
                            user.email.takeIf { it.isNotBlank() }
                        ).joinToString(" • ")
                        Text(
                            text = contactLine,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = AmberGold.copy(alpha = 0.25f),
                        border = BorderStroke(1.dp, AmberGold)
                    ) {
                        Text(
                            text = "🪙 ${user.bonusPoints}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                if (equippedHunterBadge != null) {
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = CoralPrimary.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .clickable(onClick = onOpenHunterQuiz)
                            .testTag("user_cabinet_equipped_badge")
                    ) {
                        Text(
                            text = "${equippedHunterBadge.badgeEmoji} ${equippedHunterBadge.germanTitle} (${equippedHunterBadge.badgeLabel})",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = CoralPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onClaimDailyCheckIn,
                        enabled = !alreadyCheckedInToday,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("user_daily_checkin_button")
                    ) {
                        Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (alreadyCheckedInToday) {
                                PortalText.tr(language, "Бонус взято (${user.checkInStreak} дн.)", "Abgeholt (${user.checkInStreak}T)", "Claimed (${user.checkInStreak}d)", "נאסף (${user.checkInStreak})", "Reçu (${user.checkInStreak}j)", "Взято (${user.checkInStreak} дн.)")
                            } else {
                                PortalText.tr(language, "Щоденний бонус!", "Tagesbonus!", "Daily Bonus!", "בונוס יומי!", "Bonus du jour!", "Бонус дня!")
                            },
                            color = Color.White,
                            maxLines = 1
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            val inviteText = PortalText.tr(
                                language,
                                uk = "Привіт! Лови шару, промокоди та подарунки на YaHalyava 🇺🇦 Реєструйся з моїм кодом ${user.inviteCode} і отримай +25 бонусних монет!",
                                de = "Hey! Gratis-Deals & Gewinnspiele auf YaHalyava! Nutze meinen Code ${user.inviteCode} für +25 Punkte!",
                                en = "Hey! Grab freebies & postal giveaways on YaHalyava! Use my invite code ${user.inviteCode} for +25 bonus coins!",
                                he = "היי! קבלו מתנות והגרלות ב-YaHalyava! השתמשו בקוד ${user.inviteCode} לבונוס +25!",
                                fr = "Salut ! Des bons plans et cadeaux sur YaHalyava ! Code parrain ${user.inviteCode} (+25 pts) !",
                                ru = "Привет! Лови халяву, промокоды и подарки на YaHalyava! Регистрируйся с кодом ${user.inviteCode} и получи +25 бонусных монет!"
                            )
                            clipboard.setText(AnnotatedString(user.inviteCode))
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, inviteText)
                            }
                            try {
                                context.startActivity(Intent.createChooser(shareIntent, null))
                                onRecordInviteReward()
                            } catch (_: ActivityNotFoundException) {
                                onShowMessage(inviteText)
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("user_quick_invite_button")
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(PortalText.tr(language, "Запросити", "Einladen", "Invite", "הזמן", "Inviter", "Пригласить"))
                    }
                }

                OutlinedButton(
                    onClick = onSwitchToAdvertiserCabinet,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("user_promote_switch_advertiser")
                ) {
                    Text(
                        text = PortalText.tr(
                            language,
                            uk = "📣 Хочете прорекламувати свій продукт? → Кабінет рекламодателя",
                            de = "📣 Eigenes Produkt bewerben? → Werbekonto öffnen",
                            en = "📣 Want to promote your product? → Advertiser Cabinet",
                            he = "📣 רוצה לפרסם מוצר משלך? ← עבור לאזור מפרסם",
                            fr = "📣 Promouvoir votre produit ? → Espace Annonceur",
                            ru = "📣 Хотите прорекламировать свой продукт? → Кабинет рекламодателя"
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onOpenFeedback,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("user_cabinet_feedback_button")
                ) {
                    Icon(Icons.Rounded.Feedback, contentDescription = null, modifier = Modifier.size(16.dp), tint = CoralPrimary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = PortalText.tr(
                            language,
                            uk = "Повідомити про помилку або запропонувати ідею",
                            de = "Fehler melden oder Funktion vorschlagen",
                            en = "Report an Issue or Suggest a Feature",
                            he = "דווח על תקלה או הצע רעיון",
                            fr = "Signaler un bug ou suggérer une idée",
                            ru = "Сообщить об ошибке или предложить идею"
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onOpenHunterQuiz,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("user_cabinet_quiz_button")
                ) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(16.dp), tint = AmberGold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (equippedHunterBadge != null) {
                            "${equippedHunterBadge.badgeEmoji} " + PortalText.tr(
                                language,
                                uk = "Тест мисливця: колекція німецьких значків",
                                de = "Schnäppchen-Quiz & Abzeichen-Sammlung",
                                en = "Halyava Hunter Quiz & German Badges",
                                he = "חידון צייד ההנחות ותגים גרמניים",
                                fr = "Quiz Chasseur & Badges Allemands",
                                ru = "Тест охотника и коллекция немецких значков"
                            )
                        } else {
                            PortalText.tr(
                                language,
                                uk = "Пройти тест мисливця за шарою 🇩🇪🦊",
                                de = "Schnäppchen-Typ Quiz starten 🇩🇪🦊",
                                en = "Take Halyava Hunter Personality Quiz 🇩🇪🦊",
                                he = "חידון צייד ההנחות הגרמני 🇩🇪🦊",
                                fr = "Faire le Quiz Chasseur de Promos 🇩🇪🦊",
                                ru = "Пройти тест охотника за халявой 🇩🇪🦊"
                            )
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        ScrollableTabRow(selectedTabIndex = subTab, edgePadding = 12.dp) {
            Tab(
                selected = subTab == 0,
                onClick = { subTab = 0 },
                text = { Text(PortalText.tr(language, "🎁 Розіграші і нове", "🎁 Gewinnspiele", "🎁 Giveaways & New", "🎁 הגרלות וחדשות", "🎁 Cadeaux & Actus", "🎁 Розыгрыши и новое")) },
                modifier = Modifier.testTag("user_tab_giveaways")
            )
            Tab(
                selected = subTab == 1,
                onClick = { subTab = 1 },
                text = { Text("${PortalText.tr(language, "📝 Мої пропозиції", "📝 Einreichen", "📝 Submit Deal", "📝 ההצעות שלי", "📝 Proposer", "📝 Предложить")} (${userSubmissions.size})") },
                modifier = Modifier.testTag("user_tab_submissions")
            )
            Tab(
                selected = subTab == 2,
                onClick = { subTab = 2 },
                text = { Text(PortalText.tr(language, "👤 Профіль і Пошта", "👤 Profil & Post", "👤 Profile & Mail", "👤 פרופיל וכתובת", "👤 Profil & Poste", "👤 Профиль и Почта")) },
                modifier = Modifier.testTag("user_tab_profile")
            )
            Tab(
                selected = subTab == 3,
                onClick = { subTab = 3 },
                text = { Text(PortalText.tr(language, "🚀 Друзі (${user.invitedFriendsCount})", "🚀 Freunde", "🚀 Referrals", "🚀 חברים", "🚀 Parrainage", "🚀 Друзья (${user.invitedFriendsCount})")) },
                modifier = Modifier.testTag("user_tab_referrals")
            )
        }

        when (subTab) {
            0 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (user.postalAddress.isBlank() || user.birthdayDayMonth.isBlank()) {
                        item(key = "fill_address_nudge") {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                border = BorderStroke(1.dp, AmberGold),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { subTab = 2 }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Rounded.LocalShipping, contentDescription = null, tint = CoralPrimary)
                                    Text(
                                        text = PortalText.tr(
                                            language,
                                            uk = "Вкажіть дату народження та поштову адресу у вкладці «Профіль», щоб ми могли надсилати виграні подарунки поштою!",
                                            de = "Bitte Adresse & Geburtstag im Profil angeben, damit wir Gewinne per Post verschicken können!",
                                            en = "Add your Birthday & Postal Address in Profile so we can ship prizes right to your mailbox!",
                                            he = "הוסיפו יום הולדת וכתובת למשלוח בפרופיל כדי שנוכל לשלוח מתנות!",
                                            fr = "Ajoutez votre adresse postale et date d'anniversaire dans Profil pour recevoir vos cadeaux !",
                                            ru = "Укажите день рождения и почтовый адрес в «Профиле», чтобы админ мог отправлять вам призы по почте!"
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    item(key = "giveaways_title") {
                        Text(
                            text = PortalText.tr(
                                language,
                                uk = "🎁 Активні розіграші призів (${activeGiveaways.size})",
                                de = "🎁 Aktive Gewinnspiele (${activeGiveaways.size})",
                                en = "🎁 Active Giveaways (${activeGiveaways.size})",
                                he = "🎁 הגרלות פעילות (${activeGiveaways.size})",
                                fr = "🎁 Concours actifs (${activeGiveaways.size})",
                                ru = "🎁 Активные розыгрыши призов (${activeGiveaways.size})"
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    items(activeGiveaways, key = { "gw_${it.id}" }) { giveaway ->
                        val entriesCount = allGiveawayEntries.count { it.giveawayId == giveaway.id }
                        val alreadyEntered = allGiveawayEntries.any { it.giveawayId == giveaway.id && it.userId == user.id }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(giveaway.emoji, style = MaterialTheme.typography.headlineSmall)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = giveaway.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (giveaway.drawDateLabel.isNotBlank()) {
                                            Text(
                                                text = "📅 ${giveaway.drawDateLabel}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = CoralPrimary
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = giveaway.prizeDescription,
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = "${PortalText.tr(language, "Учасників", "Teilnehmer", "Participants", "משתתפים", "Participants", "Участников")}: $entriesCount" +
                                        if (giveaway.minPointsRequired > 0) " • 🪙 ${giveaway.minPointsRequired}+" else " • 🆓",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                if (giveaway.winnerName.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "🏆 ${PortalText.tr(language, "Переможець", "Gewinner", "Winner", "זוכה", "Gagnant", "Победитель")}: ${giveaway.winnerName}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = EmeraldSecondary,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                } else {
                                    Button(
                                        onClick = { onJoinGiveaway(giveaway.id) },
                                        enabled = !alreadyEntered,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (alreadyEntered) EmeraldSecondary else CoralPrimary
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("join_giveaway_${giveaway.id}")
                                    ) {
                                        Icon(
                                            if (alreadyEntered) Icons.Rounded.CheckCircle else Icons.Rounded.CardGiftcard,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (alreadyEntered) {
                                                PortalText.tr(language, "Ви вже берете участь ✅", "Du nimmst teil ✅", "Entered ✅", "נרשמת להגרלה ✅", "Inscrit ✅", "Вы участвуете ✅")
                                            } else {
                                                PortalText.tr(language, "Взяти участь за 1 клік 🎉", "Jetzt teilnehmen 🎉", "Enter Giveaway 🎉", "השתתף בהגרלה 🎉", "Participer 🎉", "Участвовать в 1 клик 🎉")
                                            },
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (latestDeals.isNotEmpty()) {
                        item(key = "whats_new_title") {
                            Text(
                                text = PortalText.tr(
                                    language,
                                    uk = "🔔 Що нового на сайті (для підписників)",
                                    de = "🔔 Neu auf dem Portal",
                                    en = "🔔 What's New on YaHalyava",
                                    he = "🔔 מה חדש באתר",
                                    fr = "🔔 Nouveautés du portail",
                                    ru = "🔔 Что нового на сайте (для подписчиков)"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        items(latestDeals.take(4), key = { "sub_new_${it.id}" }) { deal ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenDeal(deal) }
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = deal.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = deal.summary,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2
                                    )
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "add_submission_cta") {
                        Button(
                            onClick = {
                                editingSubmission = null
                                showSubmissionDialog = true
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("user_add_submission_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = PortalText.tr(
                                    language,
                                    uk = "Додати новину / шару на розгляд (+50🪙)",
                                    de = "Deal / Tipp zur Prüfung einreichen (+50🪙)",
                                    en = "Submit Deal / News for Review (+50🪙)",
                                    he = "הצע מבצע / ידיעה לבדיקה (+50🪙)",
                                    fr = "Proposer une offre / actu (+50🪙)",
                                    ru = "Добавить акцию / новость на рассмотрение (+50🪙)"
                                ),
                                color = Color.White
                            )
                        }
                    }

                    if (userSubmissions.isEmpty()) {
                        item(key = "empty_user_subs") {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "Ви ще не пропонували матеріалів. Поділіться крутою акцією чи промокодом — після перевірки адміном вона з'явиться на головній!",
                                        de = "Noch keine Beiträge eingereicht.",
                                        en = "No submissions yet. Share a cool freebie or promo code!",
                                        he = "עדיין לא שלחת הצעות.",
                                        fr = "Aucune proposition pour le moment.",
                                        ru = "Вы пока не отправляли предложений. Поделитесь выгодной акцией — после проверки админом она попадёт в ленту!"
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(userSubmissions, key = { "my_sub_${it.id}" }) { sub ->
                            val status = SubmissionStatus.fromName(sub.status)
                            val badgeColor = when (status) {
                                SubmissionStatus.PENDING -> AmberGold
                                SubmissionStatus.APPROVED -> EmeraldSecondary
                                SubmissionStatus.REJECTED -> MaterialTheme.colorScheme.error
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
                                            text = sub.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(99.dp),
                                            color = badgeColor.copy(alpha = 0.18f),
                                            border = BorderStroke(1.dp, badgeColor)
                                        ) {
                                            Text(
                                                text = status.label(language),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = badgeColor,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = sub.summary,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (sub.adminNote.isNotBlank()) {
                                        Text(
                                            text = "💬 ${sub.adminNote}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CoralPrimary
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        if (status == SubmissionStatus.PENDING) {
                                            OutlinedButton(
                                                onClick = {
                                                    editingSubmission = sub
                                                    showSubmissionDialog = true
                                                },
                                                shape = RoundedCornerShape(10.dp)
                                            ) {
                                                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(PortalText.tr(language, "Редагувати", "Bearbeiten", "Edit", "ערוך", "Modifier", "Редактировать"))
                                            }
                                        }
                                        OutlinedButton(
                                            onClick = { onDeleteSubmission(sub.id) },
                                            shape = RoundedCornerShape(10.dp)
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
                    }
                }
            }

            2 -> {
                var editName by remember(user.id, user.fullName) { mutableStateOf(user.fullName) }
                var editEmail by remember(user.id, user.email) { mutableStateOf(user.email) }
                var editPhone by remember(user.id, user.phone) { mutableStateOf(user.phone) }
                var editBday by remember(user.id, user.birthdayDayMonth) { mutableStateOf(user.birthdayDayMonth) }
                var editYear by remember(user.id, user.birthYear) { mutableStateOf(user.birthYear) }
                var editAddress by remember(user.id, user.postalAddress) { mutableStateOf(user.postalAddress) }
                var editWishes by remember(user.id, user.giftPreferences) { mutableStateOf(user.giftPreferences) }
                var editAlerts by remember(user.id, user.wantsNewDealAlerts) { mutableStateOf(user.wantsNewDealAlerts) }
                var profileError by remember { mutableStateOf<String?>(null) }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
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
                                    uk = "Редагування профілю та поштових даних",
                                    de = "Profil & Postadresse bearbeiten",
                                    en = "Edit Profile & Shipping Details",
                                    he = "עריכת פרופיל ופרטי משלוח",
                                    fr = "Modifier le profil & l'adresse",
                                    ru = "Редактирование профиля и адреса для подарков"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            OutlinedTextField(
                                value = editName,
                                onValueChange = { editName = it; profileError = null },
                                label = { Text(PortalText.tr(language, "Ім'я / Нікнейм *", "Name *", "Name *", "שם *", "Nom *", "Имя / Ник *")) },
                                leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("user_profile_name")
                            )
                            OutlinedTextField(
                                value = editEmail,
                                onValueChange = { editEmail = it; profileError = null },
                                label = { Text("Email") },
                                leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("user_profile_email")
                            )
                            OutlinedTextField(
                                value = editPhone,
                                onValueChange = { editPhone = it; profileError = null },
                                label = { Text(PortalText.tr(language, "Телефон", "Telefon", "Phone", "טלפון", "Téléphone", "Телефон")) },
                                leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("user_profile_phone")
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = editBday,
                                    onValueChange = { editBday = it },
                                    label = { Text(PortalText.tr(language, "День народж. (ДД.ММ)", "Geburtstag (TT.MM)", "Birthday (DD.MM)", "יום הולדת", "Anniversaire", "День рожд. (ДД.ММ)")) },
                                    leadingIcon = { Icon(Icons.Rounded.Cake, contentDescription = null) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("user_profile_birthday")
                                )
                                OutlinedTextField(
                                    value = editYear,
                                    onValueChange = { editYear = it.filter { ch -> ch.isDigit() }.take(4) },
                                    label = { Text(PortalText.tr(language, "Рік (бажано)", "Jahr (opt.)", "Year (opt.)", "שנה", "Année", "Год (по жел.)")) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(0.8f)
                                        .testTag("user_profile_birthyear")
                                )
                            }
                            OutlinedTextField(
                                value = editAddress,
                                onValueChange = { editAddress = it },
                                label = { Text(PortalText.tr(language, "Адреса доставки поштою (для подарунків)", "Postadresse für Gewinne", "Postal Address for Gifts", "כתובת למשלוח מתנות", "Adresse postale", "Адрес доставки почтой (для подарков)")) },
                                leadingIcon = { Icon(Icons.Rounded.LocalShipping, contentDescription = null) },
                                minLines = 2,
                                maxLines = 3,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("user_profile_address")
                            )
                            OutlinedTextField(
                                value = editWishes,
                                onValueChange = { editWishes = it },
                                label = { Text(PortalText.tr(language, "Побажання щодо призів (за бажанням)", "Geschenkwunsch", "Gift Wishes", "העדפות מתנה", "Souhaits", "Пожелания к подаркам (по желанию)")) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = PortalText.tr(language, "Сповіщення про новинки та призи", "Neuigkeiten-Benachrichtigungen", "New deal & giveaway alerts", "התראות על חדשות והגרלות", "Alertes nouveautés", "Уведомления о новинках и розыгрышах"),
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1f)
                                )
                                Switch(checked = editAlerts, onCheckedChange = { editAlerts = it })
                            }

                            if (profileError != null) {
                                Text(profileError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                            }

                            Button(
                                onClick = {
                                    onUpdateProfile(
                                        user.id,
                                        editName,
                                        editEmail,
                                        editPhone,
                                        editBday,
                                        editYear,
                                        editAddress,
                                        editWishes,
                                        editAlerts
                                    ) { ok, err ->
                                        if (!ok) {
                                            profileError = when (err) {
                                                "EMPTY_NAME" -> PortalText.tr(language, "Ім'я не може бути порожнім", "Name erforderlich", "Name required", "נדרש שם", "Nom requis", "Введите имя")
                                                "CONTACT_REQUIRED" -> PortalText.tr(language, "Вкажіть Email або телефон", "E-Mail oder Telefon", "Email or phone required", "נדרש אימייל או טלפון", "Contact requis", "Укажите Email или телефон")
                                                "INVALID_EMAIL" -> PortalText.tr(language, "Некоректний Email", "Ungültige E-Mail", "Invalid Email", "אימייל לא תקין", "E-mail invalide", "Некорректный Email")
                                                "INVALID_PHONE" -> PortalText.tr(language, "Некоректний телефон", "Ungültiges Telefon", "Invalid phone", "טלפון לא תקין", "Téléphone invalide", "Некорректный телефон")
                                                "EMAIL_EXISTS", "PHONE_EXISTS" -> PortalText.tr(language, "Цей контакт вже зайнятий іншим профілем", "Bereits vergeben", "Already in use", "כבר בשימוש", "Déjà utilisé", "Этот контакт уже занят")
                                                else -> PortalText.tr(language, "Помилка збереження", "Speicherfehler", "Save error", "שגיאת שמירה", "Erreur", "Ошибка сохранения")
                                            }
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("user_profile_save_button")
                            ) {
                                Text(PortalText.tr(language, "Зберегти зміни", "Änderungen speichern", "Save Changes", "שמור שינויים", "Enregistrer", "Сохранить изменения"), color = Color.White)
                            }
                        }
                    }

                    YarovoyStudioFooter(language = language)
                }
            }

            3 -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = PortalText.tr(
                                    language,
                                    uk = "🚀 Запрошуйте друзів та отримуйте подарунки!",
                                    de = "🚀 Freunde einladen & Punkte sammeln!",
                                    en = "🚀 Invite Friends & Earn Bonus Coins!",
                                    he = "🚀 הזמינו חברים וקבלו בונוסים!",
                                    fr = "🚀 Invitez vos amis & gagnez des points !",
                                    ru = "🚀 Приглашайте друзей и увеличивайте шансы на призы!"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = CoralPrimary
                            )
                            Text(
                                text = PortalText.tr(
                                    language,
                                    uk = "Кожен запрошений друг, який вкаже ваш код при реєстрації, дає +25 монет другу і +30 монет вам! А за кожен репост запрошення ми одразу нараховуємо +10 монет.",
                                    de = "Jeder eingeladene Freund bringt +30 Punkte für dich und +25 für deinen Freund!",
                                    en = "Each friend who registers with your code gets +25 coins and earns you +30 coins! Sharing directly adds +10 coins too.",
                                    he = "כל חבר שנרשם עם הקוד שלכם מקבל +25 נקודות ומעניק לכם +30 נקודות!",
                                    fr = "Chaque ami inscrit avec votre code reçoit +25 pts et vous gagnez +30 pts !",
                                    ru = "Каждый друг, указавший ваш код, получает +25 монет и приносит вам +30 монет! А за отправку приглашения сразу начисляем +10 монет."
                                ),
                                style = MaterialTheme.typography.bodySmall
                            )

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = PortalText.tr(language, "Ваш персональний код:", "Ihr Code:", "Your Invite Code:", "קוד ההזמנה שלך:", "Votre code :", "Ваш персональный код:"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = user.inviteCode,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = EmeraldSecondary
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            clipboard.setText(AnnotatedString(user.inviteCode))
                                            onShowMessage(
                                                PortalText.tr(language, "Код скопійовано: ${user.inviteCode}", "Code kopiert", "Code copied", "הקוד הועתק", "Code copié", "Код скопирован: ${user.inviteCode}")
                                            )
                                        },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = null)
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    val msg = PortalText.tr(
                                        language,
                                        uk = "Привіт! Лови гарячі акції та подарунки на YaHalyava 🔥 Введи мій код ${user.inviteCode} і отримай +25 монет!",
                                        de = "Hey! Schau dir YaHalyava an! Mein Code: ${user.inviteCode} (+25 Punkte)!",
                                        en = "Join YaHalyava for freebies & giveaways! Use code ${user.inviteCode} for +25 coins!",
                                        he = "בואו ל-YaHalyava! קוד הזמנה: ${user.inviteCode} (+25 נקודות)!",
                                        fr = "Rejoins YaHalyava avec mon code ${user.inviteCode} (+25 pts) !",
                                        ru = "Привет! Заходи в YaHalyava за акциями и подарками 🔥 Укажи мой код ${user.inviteCode} при регистрации и получи +25 монет!"
                                    )
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, msg)
                                    }
                                    try {
                                        context.startActivity(Intent.createChooser(intent, null))
                                        onRecordInviteReward()
                                    } catch (_: ActivityNotFoundException) {
                                        clipboard.setText(AnnotatedString(msg))
                                        onShowMessage(msg)
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(PortalText.tr(language, "Надіслати запрошення друзям", "Einladung teilen", "Share Invite with Friends", "שתף הזמנה", "Partager l'invitation", "Отправить приглашение друзьям"), color = Color.White)
                            }
                        }
                    }

                    YarovoyStudioFooter(language = language)
                }
            }
        }
    }

    if (showSubmissionDialog) {
        UserSubmissionEditorDialog(
            user = user,
            initial = editingSubmission,
            language = language,
            onDismiss = { showSubmissionDialog = false },
            onSave = { item ->
                onSaveSubmission(item)
                showSubmissionDialog = false
            }
        )
    }
}

@Composable
private fun UserSubmissionEditorDialog(
    user: UserAccountEntity,
    initial: UserSubmissionEntity?,
    language: PortalLanguage,
    onDismiss: () -> Unit,
    onSave: (UserSubmissionEntity) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var category by remember { mutableStateOf(DealCategory.fromName(initial?.category ?: DealCategory.GRATISPROBEN.name)) }
    var brandName by remember { mutableStateOf(initial?.brandName.orEmpty()) }
    var summary by remember { mutableStateOf(initial?.summary.orEmpty()) }
    var description by remember { mutableStateOf(initial?.description.orEmpty()) }
    var promoCode by remember { mutableStateOf(initial?.promoCode.orEmpty()) }
    var targetUrl by remember { mutableStateOf(initial?.targetUrl.orEmpty()) }
    var imageUri by remember { mutableStateOf(initial?.imageUri.orEmpty()) }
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = PortalText.tr(
                        language,
                        uk = "Запропонувати акцію або новину",
                        de = "Deal / Nachricht einreichen",
                        en = "Submit Deal or News Tip",
                        he = "הצעת מבצע או חדשות",
                        fr = "Proposer une offre / actu",
                        ru = "Предложить акцию или новость"
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; validationError = null },
                    label = { Text(PortalText.tr(language, "Заголовок *", "Titel *", "Title *", "כותרת *", "Titre *", "Заголовок *")) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("user_sub_title_input")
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

                OutlinedTextField(
                    value = brandName,
                    onValueChange = { brandName = it },
                    label = { Text(PortalText.tr(language, "Магазин / Бренд", "Marke", "Store / Brand", "מותג", "Marque", "Магазин / Бренд")) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it; validationError = null },
                    label = { Text(PortalText.tr(language, "Короткий опис *", "Kurzbeschreibung *", "Summary *", "תקציר *", "Résumé *", "Краткое описание *")) },
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("user_sub_summary_input")
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(PortalText.tr(language, "Деталі та як отримати", "Details", "Details & Instructions", "פרטים נוספים", "Détails", "Подробности")) },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = promoCode,
                        onValueChange = { promoCode = it },
                        label = { Text(PortalText.tr(language, "Промокод", "Code", "Promo Code", "קוד", "Code", "Промокод")) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = targetUrl,
                        onValueChange = { targetUrl = it },
                        label = { Text(PortalText.tr(language, "Посилання (https://...)", "Link", "Link", "קישור", "Lien", "Ссылка (https://...)")) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1.3f)
                    )
                }

                OutlinedButton(
                    onClick = {
                        imagePickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        if (imageUri.isNotBlank()) {
                            PortalText.tr(language, "Фото вибрано ✓", "Bild gewählt ✓", "Photo selected ✓", "תמונה נבחרה ✓", "Photo choisie ✓", "Фото выбрано ✓")
                        } else {
                            PortalText.tr(language, "Додати фото з галереї (за бажанням)", "Bild aus Galerie wählen", "Attach Photo (Optional)", "צרף תמונה", "Joindre une photo", "Прикрепить фото (по желанию)")
                        }
                    )
                }

                if (validationError != null) {
                    Text(validationError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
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
                            if (title.isBlank() || summary.isBlank()) {
                                validationError = PortalText.tr(language, "Заповніть заголовок та опис.", "Titel und Beschreibung ausfüllen.", "Title and summary required.", "מלא כותרת ותקציר.", "Titre et résumé requis.", "Заполните заголовок и описание.")
                                return@Button
                            }
                            val contact = listOfNotNull(
                                user.phone.takeIf { it.isNotBlank() },
                                user.email.takeIf { it.isNotBlank() }
                            ).joinToString(" • ")
                            onSave(
                                UserSubmissionEntity(
                                    id = initial?.id ?: 0L,
                                    userId = user.id,
                                    authorName = user.fullName,
                                    authorContact = contact,
                                    title = title.trim(),
                                    category = category.name,
                                    brandName = brandName.trim(),
                                    summary = summary.trim(),
                                    description = description.trim(),
                                    promoCode = promoCode.trim(),
                                    targetUrl = targetUrl.trim(),
                                    imageUri = imageUri.trim(),
                                    status = SubmissionStatus.PENDING.name,
                                    isEnabled = true
                                )
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                        modifier = Modifier.testTag("user_sub_save_button")
                    ) {
                        Text(PortalText.tr(language, "Надіслати адміну", "Einreichen", "Submit for Review", "שלח לבדיקה", "Envoyer", "Отправить админу"), color = Color.White)
                    }
                }
            }
        }
    }
}
