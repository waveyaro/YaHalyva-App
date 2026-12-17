package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Feedback
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.model.AccountAccessStatus
import com.example.data.model.AccountModerationHelper
import com.example.data.model.LOCAL_FEEDBACK_ID_PREFIX
import com.example.data.model.PortalLanguage
import com.example.data.model.UserAccountEntity
import com.example.firebase.FeedbackCategory
import com.example.firebase.FeedbackEntry
import com.example.firebase.FeedbackRepository
import com.example.firebase.FeedbackStatus
import com.example.firebase.FeedbackType
import com.example.firebase.isFirebaseAuthConfigured
import com.example.firebase.onGoogleSignInClicked
import com.example.firebase.safeCreateCredentialManager
import com.example.ui.CloudStreamState
import com.example.ui.PortalText
import com.example.ui.components.HumanChallenge
import com.example.ui.components.HumanCheckCard
import com.example.ui.components.YarovoyStudioFooter
import com.example.ui.components.humanCheckErrorMessage
import com.example.ui.components.resolveModerationErrorMessage
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun FeedbackScreen(
    language: PortalLanguage,
    isGoogleSignedIn: Boolean,
    googleDisplayName: String,
    googleEmail: String,
    localUser: UserAccountEntity?,
    userFeedbackState: CloudStreamState<List<FeedbackEntry>>?,
    isSubmitting: Boolean,
    lastSubmittedId: String?,
    onClearLastSubmitted: () -> Unit,
    onSubmitFeedback: (
        authorName: String,
        authorEmail: String,
        type: FeedbackType,
        category: FeedbackCategory,
        title: String,
        message: String,
        appVersion: String
    ) -> Unit,
    onUpdatePendingFeedback: (
        feedbackId: String,
        type: FeedbackType,
        category: FeedbackCategory,
        title: String,
        message: String,
        appVersion: String
    ) -> Unit,
    onDeleteFeedback: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    isFirebaseAuthReady: Boolean = true,
    onOpenUserLogin: () -> Unit = {},
    onOpenUserRegister: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { safeCreateCredentialManager(context) }
    val canUseGoogleAuth = remember(context, isFirebaseAuthReady) {
        isFirebaseAuthReady && isFirebaseAuthConfigured(context)
    }

    var selectedType by rememberSaveable { mutableStateOf(FeedbackType.ISSUE) }
    var selectedCategory by rememberSaveable { mutableStateOf(FeedbackCategory.UI_UX) }
    var titleInput by rememberSaveable { mutableStateOf("") }
    var messageInput by rememberSaveable { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }
    var humanChallenge by remember { mutableStateOf(HumanChallenge.generate()) }
    var humanAnswer by remember { mutableStateOf("") }
    var lastSubmitMillis by rememberSaveable { mutableLongStateOf(0L) }

    var editingEntry by remember { mutableStateOf<FeedbackEntry?>(null) }
    var deletingEntry by remember { mutableStateOf<FeedbackEntry?>(null) }
    var isSigningIn by remember { mutableStateOf(false) }

    val localAccessStatus = localUser?.accessStatus()
    val isLocalUserBlocked = !isGoogleSignedIn && localUser != null && localAccessStatus != AccountAccessStatus.ACTIVE
    val isSignedInForFeedback = isGoogleSignedIn || (localUser != null && localAccessStatus == AccountAccessStatus.ACTIVE)

    val resolvedAuthorName = remember(localUser, googleDisplayName, googleEmail) {
        localUser?.fullName?.takeIf { it.isNotBlank() }
            ?: googleDisplayName.takeIf { it.isNotBlank() }
            ?: googleEmail.substringBefore("@").takeIf { it.isNotBlank() }
            ?: "YaHalyava Member"
    }
    val resolvedAuthorEmail = remember(googleEmail, localUser) {
        googleEmail.ifBlank { localUser?.email.orEmpty() }
    }
    val resolvedAuthorContact = remember(googleEmail, localUser, isGoogleSignedIn) {
        if (isGoogleSignedIn && googleEmail.isNotBlank()) {
            googleEmail
        } else {
            listOf(localUser?.email.orEmpty().trim(), localUser?.phone.orEmpty().trim())
                .filter { it.isNotBlank() }
                .joinToString(" • ")
        }
    }
    val appVersionLabel = remember {
        "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"
    }

    LaunchedEffect(lastSubmittedId) {
        if (lastSubmittedId != null) {
            titleInput = ""
            messageInput = ""
            humanAnswer = ""
            humanChallenge = HumanChallenge.generate()
            lastSubmitMillis = System.currentTimeMillis()
            validationError = null
            onClearLastSubmitted()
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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("feedback_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = PortalText.tr(
                            language,
                            uk = "Відгуки та ідеї",
                            de = "Feedback & Ideen",
                            en = "Feedback & Bug Reports",
                            he = "משוב ודיווח תקלות",
                            fr = "Retours & Suggestions",
                            ru = "Отзывы и предложения"
                        ),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (isSignedInForFeedback) {
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = EmeraldSecondary.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, EmeraldSecondary.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = EmeraldSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = resolvedAuthorName,
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldSecondary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item(key = "feedback_hero") {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            CoralPrimary.copy(alpha = 0.14f),
                                            EmeraldSecondary.copy(alpha = 0.10f)
                                        )
                                    )
                                )
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Feedback,
                                    contentDescription = stringResource(R.string.cd_feedback),
                                    tint = CoralPrimary
                                )
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "Допоможіть зробити YaHalyava ще кращою",
                                        de = "Helfen Sie uns, YaHalyava zu verbessern",
                                        en = "Help Shape YaHalyava",
                                        he = "עזרו לנו לשפר את YaHalyava",
                                        fr = "Aidez-nous à améliorer YaHalyava",
                                        ru = "Помогите сделать YaHalyava ещё лучше"
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Text(
                                text = PortalText.tr(
                                    language,
                                    uk = "Повідомляйте про помилки або пропонуйте нові функції. Вхід через Google синхронізує звернення в хмарі, а вхід по Email чи телефону зберігає їх у додатку для адміністратора.",
                                    de = "Melden Sie Fehler oder schlagen Sie neue Funktionen vor. Google synchronisiert in der Cloud; E-Mail/Telefon speichert lokal für den Admin.",
                                    en = "Report issues or suggest features. Google syncs to the cloud; Email or Phone accounts save directly on this device for admin review.",
                                    he = "דווחו על תקלות או הציעו רעיונות. Google מסנכרן לענן; אימייל או טלפון נשמרים במכשיר לבדיקת מנהל.",
                                    fr = "Signalez un bug ou proposez une idée. Google synchronise dans le cloud ; e-mail/téléphone enregistre sur cet appareil.",
                                    ru = "Сообщайте об ошибках или предлагайте идеи. Вход через Google синхронизирует обращения в облаке, а по Email или телефону — сохраняет в приложении для администратора."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (isLocalUserBlocked && localUser != null) {
                    item(key = "feedback_blocked_gate") {
                        val blockKey = if (localAccessStatus == AccountAccessStatus.TEMP_BANNED && localUser.banUntilMillis != null) {
                            AccountModerationHelper.encodeTempBanError(localUser.banUntilMillis, localUser.banReason)
                        } else {
                            AccountModerationHelper.encodePermanentBlockError(localUser.banReason)
                        }
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("feedback_blocked_card")
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Rounded.Block, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                Text(
                                    text = resolveModerationErrorMessage(blockKey, language)
                                        ?: PortalText.tr(
                                            language,
                                            uk = "Надсилання відгуків для цього акаунту обмежено адміністратором.",
                                            de = "Feedback ist für dieses Konto gesperrt.",
                                            en = "Feedback submission is restricted for this account.",
                                            he = "שליחת משוב חסומה עבור חשבון זה.",
                                            fr = "L'envoi de retours est restreint pour ce compte.",
                                            ru = "Отправка отзывов для этого аккаунта ограничена администратором."
                                        ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }
                } else if (!isSignedInForFeedback) {
                    item(key = "feedback_auth_gate") {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, EmeraldSecondary.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("feedback_auth_gate_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = EmeraldSecondary
                                    )
                                    Text(
                                        text = PortalText.tr(
                                            language,
                                            uk = "Реєстрація для надсилання відгуку",
                                            de = "Anmeldung für Feedback erforderlich",
                                            en = "Register or Sign In to Write Feedback",
                                            he = "נדרשת הרשמה או כניסה לשליחת משוב",
                                            fr = "Inscription requise pour écrire",
                                            ru = "Войдите или зарегистрируйтесь, чтобы написать"
                                        ),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "Щоб ми бачили, що пише реальна людина, а не бот, створіть акаунт по Email, номеру телефону або увійдіть через Google. Після входу ви одразу повернетеся сюди.",
                                        de = "Damit wir echte Nutzer von Bots unterscheiden können, melden Sie sich per E-Mail, Telefon oder Google an.",
                                        en = "To keep bots and spam out, please register or sign in with Email, Phone, or Google. You will return here automatically.",
                                        he = "כדי להגן מפני בוטים וספאם, הירשמו או התחברו באמצעות אימייל, טלפון או Google.",
                                        fr = "Pour éviter les bots et le spam, inscrivez-vous ou connectez-vous par e-mail, téléphone ou Google.",
                                        ru = "Чтобы отличить реальных людей от ботов, зарегистрируйтесь или войдите по Email, номеру телефона или через Google. После входа вы сразу вернётесь сюда."
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Button(
                                    onClick = onOpenUserRegister,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("feedback_register_email_phone_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PersonAdd,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = PortalText.tr(
                                            language,
                                            uk = "Зареєструватися (Email / телефон)",
                                            de = "Registrieren (E-Mail / Telefon)",
                                            en = "Register (Email / Phone)",
                                            he = "הרשמה (אימייל / טלפון)",
                                            fr = "S'inscrire (E-mail / téléphone)",
                                            ru = "Зарегистрироваться (Email / телефон)"
                                        ),
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                OutlinedButton(
                                    onClick = onOpenUserLogin,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("feedback_login_email_phone_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Email,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = PortalText.tr(
                                            language,
                                            uk = "Увійти (Email / телефон)",
                                            de = "Anmelden (E-Mail / Telefon)",
                                            en = "Sign In (Email / Phone)",
                                            he = "התחברות (אימייל / טלפון)",
                                            fr = "Se connecter (E-mail / téléphone)",
                                            ru = "Войти (Email / телефон)"
                                        ),
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))

                                if (canUseGoogleAuth) {
                                    Button(
                                        onClick = {
                                            isSigningIn = true
                                            onGoogleSignInClicked(
                                                context = context,
                                                credentialManager = credentialManager,
                                                onAuthSuccess = {
                                                    isSigningIn = false
                                                    onShowMessage(
                                                        PortalText.tr(
                                                            language,
                                                            uk = "Вхід виконано! Тепер можна надіслати відгук.",
                                                            de = "Angemeldet! Sie können jetzt Feedback senden.",
                                                            en = "Signed in! You can now submit feedback.",
                                                            he = "התחברת בהצלחה! כעת ניתן לשלוח משוב.",
                                                            fr = "Connecté ! Vous pouvez envoyer votre retour.",
                                                            ru = "Вход выполнен! Теперь можно отправить отзыв."
                                                        )
                                                    )
                                                },
                                                onAuthError = { err ->
                                                    isSigningIn = false
                                                    onShowMessage(err)
                                                },
                                                scope = scope,
                                                onAuthCancelled = {
                                                    isSigningIn = false
                                                }
                                            )
                                        },
                                        enabled = !isSigningIn,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp)
                                            .testTag("feedback_google_signin_button")
                                    ) {
                                        if (isSigningIn) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(20.dp),
                                                color = MaterialTheme.colorScheme.onSecondary,
                                                strokeWidth = 2.dp
                                            )
                                        } else {
                                            Text(
                                                text = PortalText.tr(
                                                    language,
                                                    uk = "Увійти через Google (хмара)",
                                                    de = "Mit Google anmelden (Cloud)",
                                                    en = "Sign in with Google (Cloud)",
                                                    he = "התחבר עם Google (ענן)",
                                                    fr = "Se connecter avec Google (Cloud)",
                                                    ru = "Войти через Google (облако)"
                                                ),
                                                color = MaterialTheme.colorScheme.onSecondary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                } else {
                                    Text(
                                        text = PortalText.tr(
                                            language,
                                            uk = "Вхід через Google тимчасово недоступний у цій збірці APK (відсутній файл налаштування Firebase). Скористайтеся входом по Email або телефону вище.",
                                            de = "Google-Anmeldung ist in diesem APK-Build nicht aktiviert. Bitte nutzen Sie E-Mail oder Telefon oben.",
                                            en = "Google Sign-In is unavailable in this APK build (Firebase config not bundled). Please use Email or Phone above.",
                                            he = "התחברות עם Google אינה זמינה בגרסת APK זו. השתמשו באימייל או בטלפון למעלה.",
                                            fr = "Connexion Google indisponible dans cet APK. Utilisez e-mail ou téléphone ci-dessus.",
                                            ru = "Вход через Google недоступен в этой сборке APK (не добавлен файл настройки Firebase). Используйте вход по Email или телефону выше."
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.testTag("feedback_google_unavailable_hint")
                                    )
                                }
                            }
                        }
                    }
                } else {
                    item(key = "feedback_form") {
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
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "Тип звернення",
                                        de = "Art des Feedbacks",
                                        en = "Feedback Type",
                                        he = "סוג הפנייה",
                                        fr = "Type de retour",
                                        ru = "Тип обращения"
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    FeedbackType.entries.forEach { type ->
                                        val isSelected = selectedType == type
                                        val accent = if (type == FeedbackType.ISSUE) CoralPrimary else EmeraldSecondary
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = { selectedType = type },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = if (type == FeedbackType.ISSUE) Icons.Rounded.BugReport else Icons.Rounded.Lightbulb,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = type.label(language),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = accent,
                                                selectedLabelColor = Color.White,
                                                selectedLeadingIconColor = Color.White
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .minimumInteractiveComponentSize()
                                                .testTag("feedback_type_${type.wireValue.lowercase()}")
                                        )
                                    }
                                }

                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "Розділ",
                                        de = "Bereich",
                                        en = "Category",
                                        he = "קטגוריה",
                                        fr = "Catégorie",
                                        ru = "Раздел"
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FeedbackCategory.entries.forEach { cat ->
                                        val selected = selectedCategory == cat
                                        FilterChip(
                                            selected = selected,
                                            onClick = { selectedCategory = cat },
                                            label = { Text(cat.label(language)) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                            ),
                                            modifier = Modifier.testTag("feedback_cat_${cat.wireValue.lowercase()}")
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = titleInput,
                                    onValueChange = {
                                        if (it.length <= FeedbackRepository.MAX_TITLE_LEN) {
                                            titleInput = it
                                            validationError = null
                                        }
                                    },
                                    label = {
                                        Text(
                                            PortalText.tr(
                                                language,
                                                uk = "Короткий заголовок (мін. 3 символи) *",
                                                de = "Kurzer Titel (min. 3 Zeichen) *",
                                                en = "Short Summary Title (min. 3 chars) *",
                                                he = "כותרת קצרה (מינ׳ 3 תווים) *",
                                                fr = "Titre court (min. 3 car.) *",
                                                ru = "Краткий заголовок (мин. 3 символа) *"
                                            )
                                        )
                                    },
                                    supportingText = {
                                        Text("${titleInput.trim().length}/${FeedbackRepository.MAX_TITLE_LEN}")
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("feedback_title_input")
                                )

                                OutlinedTextField(
                                    value = messageInput,
                                    onValueChange = {
                                        if (it.length <= FeedbackRepository.MAX_MESSAGE_LEN) {
                                            messageInput = it
                                            validationError = null
                                        }
                                    },
                                    label = {
                                        Text(
                                            if (selectedType == FeedbackType.ISSUE) {
                                                PortalText.tr(
                                                    language,
                                                    uk = "Опишіть помилку та кроки відтворення (мін. 10 символів) *",
                                                    de = "Beschreiben Sie das Problem (min. 10 Zeichen) *",
                                                    en = "Describe what happened & steps to reproduce (min. 10 chars) *",
                                                    he = "תארו את התקלה וכיצד לשחזר אותה (מינ׳ 10 תווים) *",
                                                    fr = "Décrivez le problème rencontré (min. 10 car.) *",
                                                    ru = "Опишите проблему и шаги воспроизведения (мин. 10 символов) *"
                                                )
                                            } else {
                                                PortalText.tr(
                                                    language,
                                                    uk = "Опишіть вашу ідею або побажання (мін. 10 символів) *",
                                                    de = "Beschreiben Sie Ihre Idee (min. 10 Zeichen) *",
                                                    en = "Describe your feature idea & why it helps (min. 10 chars) *",
                                                    he = "תארו את ההצעה שלכם וכיצד היא תעזור (מינ׳ 10 תווים) *",
                                                    fr = "Décrivez votre idée et son utilité (min. 10 car.) *",
                                                    ru = "Опишите вашу идею и чем она полезна (мин. 10 символов) *"
                                                )
                                            }
                                        )
                                    },
                                    supportingText = {
                                        Text("${messageInput.trim().length}/${FeedbackRepository.MAX_MESSAGE_LEN}")
                                    },
                                    minLines = 4,
                                    maxLines = 8,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("feedback_message_input")
                                )

                                Text(
                                    text = buildString {
                                        append(resolvedAuthorName)
                                        if (resolvedAuthorContact.isNotBlank()) append(" • $resolvedAuthorContact")
                                        append(if (isGoogleSignedIn) " • Cloud" else " • Email/Тел")
                                        append(" • v$appVersionLabel")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                HumanCheckCard(
                                    language = language,
                                    challenge = humanChallenge,
                                    answer = humanAnswer,
                                    onAnswerChange = {
                                        humanAnswer = it
                                        validationError = null
                                    },
                                    onRefresh = {
                                        humanChallenge = HumanChallenge.generate()
                                        humanAnswer = ""
                                        validationError = null
                                    },
                                    testTagPrefix = "feedback_captcha"
                                )

                                if (validationError != null) {
                                    Text(
                                        text = validationError!!,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.testTag("feedback_validation_error")
                                    )
                                }

                                Button(
                                    onClick = {
                                        val now = System.currentTimeMillis()
                                        val remainingSec = ((FEEDBACK_SUBMIT_COOLDOWN_MS - (now - lastSubmitMillis) + 999L) / 1000L)
                                        if (lastSubmitMillis > 0L && now - lastSubmitMillis < FEEDBACK_SUBMIT_COOLDOWN_MS) {
                                            validationError = PortalText.tr(
                                                language,
                                                uk = "Зачекайте $remainingSec сек. перед наступним відправленням.",
                                                de = "Bitte warten Sie $remainingSec Sek. vor dem nächsten Senden.",
                                                en = "Please wait $remainingSec sec before sending again.",
                                                he = "המתינו $remainingSec שניות לפני שליחה נוספת.",
                                                fr = "Veuillez patienter $remainingSec s avant de renvoyer.",
                                                ru = "Подождите $remainingSec сек. перед следующей отправкой."
                                            )
                                            return@Button
                                        }
                                        val cleanTitle = titleInput.trim()
                                        val cleanMsg = messageInput.trim()
                                        if (cleanTitle.length < FeedbackRepository.MIN_TITLE_LEN) {
                                            validationError = PortalText.tr(
                                                language,
                                                uk = "Заголовок має містити щонайменше 3 символи.",
                                                de = "Der Titel muss mindestens 3 Zeichen lang sein.",
                                                en = "Title must be at least 3 characters long.",
                                                he = "הכותרת חייבת להכיל לפחות 3 תווים.",
                                                fr = "Le titre doit contenir au moins 3 caractères.",
                                                ru = "Заголовок должен содержать минимум 3 символа."
                                            )
                                            return@Button
                                        }
                                        if (cleanMsg.length < FeedbackRepository.MIN_MESSAGE_LEN) {
                                            validationError = PortalText.tr(
                                                language,
                                                uk = "Опис має містити щонайменше 10 символів.",
                                                de = "Die Beschreibung muss mindestens 10 Zeichen lang sein.",
                                                en = "Description must be at least 10 characters long.",
                                                he = "התיאור חייב להכיל לפחות 10 תווים.",
                                                fr = "La description doit contenir au moins 10 caractères.",
                                                ru = "Описание должно содержать минимум 10 символов."
                                            )
                                            return@Button
                                        }
                                        if (!humanChallenge.matches(humanAnswer)) {
                                            validationError = humanCheckErrorMessage(language)
                                            humanChallenge = HumanChallenge.generate()
                                            humanAnswer = ""
                                            return@Button
                                        }
                                        onSubmitFeedback(
                                            resolvedAuthorName,
                                            resolvedAuthorEmail.ifBlank { resolvedAuthorContact },
                                            selectedType,
                                            selectedCategory,
                                            cleanTitle,
                                            cleanMsg,
                                            appVersionLabel
                                        )
                                    },
                                    enabled = !isSubmitting,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("feedback_submit_button")
                                ) {
                                    if (isSubmitting) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            color = Color.White,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Send,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = PortalText.tr(
                                                language,
                                                uk = "Надіслати відгук",
                                                de = "Feedback absenden",
                                                en = "Submit Feedback",
                                                he = "שלח משוב",
                                                fr = "Envoyer le retour",
                                                ru = "Отправить отзыв"
                                            ),
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "feedback_history_header") {
                        Text(
                            text = PortalText.tr(
                                language,
                                uk = "Мої звернення",
                                de = "Meine Einsendungen",
                                en = "My Submitted Feedback",
                                he = "הפניות שלי",
                                fr = "Mes retours envoyés",
                                ru = "Мои обращения"
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    when (userFeedbackState) {
                        null, CloudStreamState.Loading -> {
                            item(key = "feedback_loading") {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(18.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                                        Text(
                                            text = PortalText.tr(
                                                language,
                                                uk = "Завантаження ваших звернень...",
                                                de = "Lade Ihre Einträge...",
                                                en = "Loading your feedback...",
                                                he = "טוען את הפניות שלך...",
                                                fr = "Chargement de vos retours...",
                                                ru = "Загрузка ваших обращений..."
                                            ),
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }
                        }

                        is CloudStreamState.Error -> {
                            item(key = "feedback_error") {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = userFeedbackState.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            }
                        }

                        is CloudStreamState.Success -> {
                            val entries = userFeedbackState.data
                            if (entries.isEmpty()) {
                                item(key = "feedback_empty") {
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(20.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = EmeraldSecondary,
                                                modifier = Modifier.size(28.dp)
                                            )
                                            Text(
                                                text = PortalText.tr(
                                                    language,
                                                    uk = "Ви ще не надсилали звернень. Скористайтеся формою вище!",
                                                    de = "Noch kein Feedback gesendet. Nutzen Sie das Formular oben!",
                                                    en = "No submissions yet. Share an issue or feature idea above!",
                                                    he = "עדיין לא נשלחו פניות. השתמשו בטופס למעלה!",
                                                    fr = "Aucun retour envoyé pour le moment.",
                                                    ru = "Вы ещё не отправляли отзывов. Заполните форму выше!"
                                                ),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            } else {
                                items(entries, key = { it.id }) { entry ->
                                    UserFeedbackEntryCard(
                                        entry = entry,
                                        language = language,
                                        onEdit = { editingEntry = entry },
                                        onDelete = { deletingEntry = entry }
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "feedback_footer") {
                    YarovoyStudioFooter(language = language)
                }
            }
        }
    }

    editingEntry?.let { entry ->
        EditOwnFeedbackDialog(
            entry = entry,
            language = language,
            onDismiss = { editingEntry = null },
            onSave = { newType, newCat, newTitle, newMessage ->
                onUpdatePendingFeedback(
                    entry.id,
                    newType,
                    newCat,
                    newTitle,
                    newMessage,
                    appVersionLabel
                )
                editingEntry = null
            }
        )
    }

    deletingEntry?.let { entry ->
        AlertDialog(
            onDismissRequest = { deletingEntry = null },
            title = {
                Text(
                    PortalText.tr(
                        language,
                        uk = "Видалити звернення?",
                        de = "Eintrag löschen?",
                        en = "Delete Feedback?",
                        he = "למחוק את הפנייה?",
                        fr = "Supprimer ce retour ?",
                        ru = "Удалить обращение?"
                    )
                )
            },
            text = { Text(entry.title) },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteFeedback(entry.id)
                        deletingEntry = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(PortalText.tr(language, "Видалити", "Löschen", "Delete", "מחק", "Supprimer", "Удалить"))
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingEntry = null }) {
                    Text(PortalText.tr(language, "Скасувати", "Abbrechen", "Cancel", "ביטול", "Annuler", "Отмена"))
                }
            }
        )
    }
}

@Composable
private fun UserFeedbackEntryCard(
    entry: FeedbackEntry,
    language: PortalLanguage,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val type = FeedbackType.fromWire(entry.type)
    val category = FeedbackCategory.fromWire(entry.category)
    val status = FeedbackStatus.fromWire(entry.status)
    val statusColor = feedbackStatusColor(status)
    val dateFormat = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()) }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("user_feedback_card_${entry.id}")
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
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = (if (type == FeedbackType.ISSUE) CoralPrimary else EmeraldSecondary).copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = type.shortBadge(language),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (type == FeedbackType.ISSUE) CoralPrimary else EmeraldSecondary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = category.label(language),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = statusColor.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = status.label(language),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = entry.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                text = entry.message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (entry.adminNote.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldSecondary.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, EmeraldSecondary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = PortalText.tr(
                                language,
                                uk = "Відповідь адміністратора:",
                                de = "Admin-Antwort:",
                                en = "Administrator Response:",
                                he = "תגובת מנהל:",
                                fr = "Réponse de l'administrateur :",
                                ru = "Ответ администратора:"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldSecondary
                        )
                        Text(
                            text = entry.adminNote,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = buildString {
                        append(entry.createdAt?.toDate()?.let { dateFormat.format(it) } ?: "...")
                        append(if (entry.id.startsWith(LOCAL_FEEDBACK_ID_PREFIX)) " • Email/Тел" else " • Cloud")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (status == FeedbackStatus.NEW) {
                        IconButton(
                            onClick = onEdit,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("feedback_edit_${entry.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = stringResource(R.string.cd_edit_item),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("feedback_delete_${entry.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = stringResource(R.string.cd_delete_item),
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EditOwnFeedbackDialog(
    entry: FeedbackEntry,
    language: PortalLanguage,
    onDismiss: () -> Unit,
    onSave: (FeedbackType, FeedbackCategory, String, String) -> Unit
) {
    var editType by remember { mutableStateOf(FeedbackType.fromWire(entry.type)) }
    var editCat by remember { mutableStateOf(FeedbackCategory.fromWire(entry.category)) }
    var editTitle by remember { mutableStateOf(entry.title) }
    var editMessage by remember { mutableStateOf(entry.message) }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                PortalText.tr(
                    language,
                    uk = "Редагувати звернення",
                    de = "Eintrag bearbeiten",
                    en = "Edit Feedback",
                    he = "עריכת פנייה",
                    fr = "Modifier le retour",
                    ru = "Редактировать обращение"
                )
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FeedbackType.entries.forEach { t ->
                        FilterChip(
                            selected = editType == t,
                            onClick = { editType = t },
                            label = { Text(t.shortBadge(language)) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FeedbackCategory.entries.forEach { c ->
                        FilterChip(
                            selected = editCat == c,
                            onClick = { editCat = c },
                            label = { Text(c.label(language)) }
                        )
                    }
                }
                OutlinedTextField(
                    value = editTitle,
                    onValueChange = {
                        if (it.length <= FeedbackRepository.MAX_TITLE_LEN) {
                            editTitle = it
                            err = null
                        }
                    },
                    label = { Text(PortalText.tr(language, "Заголовок *", "Titel *", "Title *", "כותרת *", "Titre *", "Заголовок *")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = editMessage,
                    onValueChange = {
                        if (it.length <= FeedbackRepository.MAX_MESSAGE_LEN) {
                            editMessage = it
                            err = null
                        }
                    },
                    label = { Text(PortalText.tr(language, "Опис *", "Beschreibung *", "Description *", "תיאור *", "Description *", "Описание *")) },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
                if (err != null) {
                    Text(err!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val t = editTitle.trim()
                    val m = editMessage.trim()
                    if (t.length < FeedbackRepository.MIN_TITLE_LEN || m.length < FeedbackRepository.MIN_MESSAGE_LEN) {
                        err = PortalText.tr(
                            language,
                            uk = "Мінімум 3 символи в заголовку і 10 в описі.",
                            de = "Min. 3 Zeichen Titel und 10 Zeichen Text.",
                            en = "Title min 3 chars and description min 10 chars.",
                            he = "כותרת מינ׳ 3 תווים ותיאור מינ׳ 10 תווים.",
                            fr = "Titre min 3 car., description min 10 car.",
                            ru = "Минимум 3 символа в заголовке и 10 в описании."
                        )
                        return@Button
                    }
                    onSave(editType, editCat, t, m)
                }
            ) {
                Text(PortalText.tr(language, "Зберегти", "Speichern", "Save", "שמור", "Enregistrer", "Сохранить"))
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text(PortalText.tr(language, "Скасувати", "Abbrechen", "Cancel", "ביטול", "Annuler", "Отмена"))
            }
        }
    )
}

private const val FEEDBACK_SUBMIT_COOLDOWN_MS = 15_000L

fun feedbackStatusColor(status: FeedbackStatus): Color = when (status) {
    FeedbackStatus.NEW -> CoralPrimary
    FeedbackStatus.IN_REVIEW -> AmberGold
    FeedbackStatus.PLANNED -> Color(0xFF2563EB)
    FeedbackStatus.RESOLVED -> EmeraldSecondary
    FeedbackStatus.CLOSED -> Color(0xFF64748B)
}
