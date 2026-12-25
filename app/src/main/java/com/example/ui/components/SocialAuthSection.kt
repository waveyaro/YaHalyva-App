package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AccountModerationHelper
import com.example.data.model.AuthProviderType
import com.example.data.model.PortalLanguage
import com.example.firebase.MessengerPhoneAuthState
import com.example.firebase.SocialAuthProfile
import com.example.firebase.confirmMessengerSmsCode
import com.example.firebase.safeCreateCredentialManager
import com.example.firebase.signInWithFacebookForCabinet
import com.example.firebase.signInWithGoogleForCabinet
import com.example.firebase.startMessengerPhoneVerification
import com.example.ui.PortalText
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary

fun resolveModerationErrorMessage(
    authErrorKey: String?,
    language: PortalLanguage
): String? {
    if (authErrorKey == null) return null
    val tempBan = AccountModerationHelper.parseTempBanError(authErrorKey)
    if (tempBan != null) {
        val (untilMillis, reason) = tempBan
        val left = AccountModerationHelper.formatRemainingDuration(untilMillis, language)
        val base = PortalText.tr(
            language,
            uk = "Тимчасовий бан ще $left.",
            de = "Temporäre Sperre noch $left.",
            en = "Temporarily banned for $left.",
            he = "החשבון חסום זמנית לעוד $left.",
            fr = "Banni temporairement encore $left.",
            ru = "Временный бан ещё $left."
        )
        return if (reason.isNotBlank()) "$base ($reason)" else base
    }
    val permanentReason = AccountModerationHelper.parsePermanentBlockReason(authErrorKey)
    if (permanentReason != null) {
        val base = PortalText.tr(
            language,
            uk = "Вхід заблоковано адміністратором.",
            de = "Zugang vom Admin gesperrt.",
            en = "Login blocked by administrator.",
            he = "הכניסה נחסמה על ידי המנהל.",
            fr = "Accès bloqué par l'administrateur.",
            ru = "Вход заблокирован администратором."
        )
        return if (permanentReason.isNotBlank()) "$base ($permanentReason)" else base
    }
    return null
}

@Composable
fun CabinetSwitcherBar(
    language: PortalLanguage,
    isAdvertiserSelected: Boolean,
    onSelectUserCabinet: () -> Unit,
    onSelectAdvertiserCabinet: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (!isAdvertiserSelected) CoralPrimary else Color.Transparent,
                modifier = Modifier
                    .weight(1f)
                    .clickable(enabled = isAdvertiserSelected) { onSelectUserCabinet() }
                    .testTag("cabinet_switch_user")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        tint = if (!isAdvertiserSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = PortalText.tr(
                            language,
                            uk = "Користувач",
                            de = "Mitglied",
                            en = "Member",
                            he = "משתמש",
                            fr = "Membre",
                            ru = "Пользователь"
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (!isAdvertiserSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isAdvertiserSelected) EmeraldSecondary else Color.Transparent,
                modifier = Modifier
                    .weight(1f)
                    .clickable(enabled = !isAdvertiserSelected) { onSelectAdvertiserCabinet() }
                    .testTag("cabinet_switch_advertiser")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Campaign,
                        contentDescription = null,
                        tint = if (isAdvertiserSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = PortalText.tr(
                            language,
                            uk = "Рекламодавець",
                            de = "Werbekonto",
                            en = "Advertiser",
                            he = "מפרסם",
                            fr = "Annonceur",
                            ru = "Рекламодатель"
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isAdvertiserSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun SocialAuthButtonsCard(
    language: PortalLanguage,
    isAdvertiserFlow: Boolean,
    onAuthenticated: (SocialAuthProfile) -> Unit,
    onMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { safeCreateCredentialManager(context) }

    var busyProvider by remember { mutableStateOf<AuthProviderType?>(null) }
    var showMessengerDialog by remember { mutableStateOf(false) }
    var selectedMessenger by remember { mutableStateOf(AuthProviderType.TELEGRAM) }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (isAdvertiserFlow) {
                    PortalText.tr(
                        language,
                        uk = "Швидкий вхід / реєстрація рекламодавця",
                        de = "Schnellanmeldung für Werbekunden",
                        en = "Quick Advertiser Sign-In / Registration",
                        he = "כניסה / הרשמה מהירה למפרסם",
                        fr = "Connexion rapide annonceur",
                        ru = "Быстрый вход / регистрация рекламодателя"
                    )
                } else {
                    PortalText.tr(
                        language,
                        uk = "Швидкий вхід через соцмережі та месенджери",
                        de = "Anmeldung über Socials & Messenger",
                        en = "Sign in / Register via Socials & Messengers",
                        he = "כניסה / הרשמה דרך רשתות ומסנג'ר",
                        fr = "Connexion via Réseaux & Messageries",
                        ru = "Вход / регистрация через соцсети и мессенджеры"
                    )
                },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        busyProvider = AuthProviderType.GOOGLE
                        signInWithGoogleForCabinet(
                            context = context,
                            credentialManager = credentialManager,
                            language = language,
                            scope = scope,
                            onSuccess = { profile ->
                                busyProvider = null
                                onAuthenticated(profile)
                            },
                            onError = { err ->
                                busyProvider = null
                                onMessage(err)
                            },
                            onCancelled = {
                                busyProvider = null
                                val sha1 = com.example.firebase.getAppSigningSha1Colon(context)
                                val shaNote = if (sha1.isNotBlank()) "\nSHA-1: $sha1" else ""
                                onMessage(
                                    PortalText.tr(
                                        language,
                                        uk = "Вхід через Google перервано або SHA-1 ключа APK не збігається з Firebase.$shaNote",
                                        de = "Google-Anmeldung abgebrochen oder SHA-1 des APK stimmt nicht überein.$shaNote",
                                        en = "Google Sign-In was cancelled or APK SHA-1 does not match Firebase.$shaNote",
                                        he = "התחברות Google בוטלה או ש-SHA-1 לא תואם.$shaNote",
                                        fr = "Connexion Google annulée ou SHA-1 différent.$shaNote",
                                        ru = "Вход через Google прерван или SHA-1 ключа APK не совпадает с Firebase.$shaNote"
                                    )
                                )
                            }
                        )
                    },
                    enabled = busyProvider == null,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag(if (isAdvertiserFlow) "adv_social_google_btn" else "user_social_google_btn")
                ) {
                    if (busyProvider == AuthProviderType.GOOGLE) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Text("G", fontWeight = FontWeight.ExtraBold, color = CoralPrimary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Google", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                OutlinedButton(
                    onClick = {
                        busyProvider = AuthProviderType.FACEBOOK
                        signInWithFacebookForCabinet(
                            context = context,
                            language = language,
                            scope = scope,
                            onSuccess = { profile ->
                                busyProvider = null
                                onAuthenticated(profile)
                            },
                            onError = { err ->
                                busyProvider = null
                                onMessage(err)
                            }
                        )
                    },
                    enabled = busyProvider == null,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag(if (isAdvertiserFlow) "adv_social_facebook_btn" else "user_social_facebook_btn")
                ) {
                    if (busyProvider == AuthProviderType.FACEBOOK) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Text("f", fontWeight = FontWeight.ExtraBold, color = Color(0xFF1877F2))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Facebook", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    AuthProviderType.TELEGRAM to Color(0xFF0088CC),
                    AuthProviderType.WHATSAPP to Color(0xFF25D366),
                    AuthProviderType.VIBER to Color(0xFF7360F2)
                ).forEach { (messenger, tint) ->
                    OutlinedButton(
                        onClick = {
                            selectedMessenger = messenger
                            showMessengerDialog = true
                        },
                        enabled = busyProvider == null,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, tint.copy(alpha = 0.55f)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag(
                                if (isAdvertiserFlow) "adv_social_${messenger.code.lowercase()}_btn"
                                else "user_social_${messenger.code.lowercase()}_btn"
                            )
                    ) {
                        Text(messenger.badgeEmoji)
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(messenger.displayLabel, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }

    if (showMessengerDialog) {
        MessengerVerificationDialog(
            language = language,
            initialProvider = selectedMessenger,
            onDismiss = { showMessengerDialog = false },
            onVerified = { profile ->
                showMessengerDialog = false
                onAuthenticated(profile)
            }
        )
    }
}

@Composable
private fun MessengerVerificationDialog(
    language: PortalLanguage,
    initialProvider: AuthProviderType,
    onDismiss: () -> Unit,
    onVerified: (SocialAuthProfile) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var provider by remember { mutableStateOf(initialProvider) }
    var phoneInput by remember { mutableStateOf("") }
    var handleInput by remember { mutableStateOf("") }
    var smsCodeInput by remember { mutableStateOf("") }
    var authState by remember { mutableStateOf<MessengerPhoneAuthState>(MessengerPhoneAuthState.Idle) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 520.dp),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, tint = EmeraldSecondary)
                    Text(
                        text = PortalText.tr(
                            language,
                            uk = "Вхід через месенджер (SMS-підтвердження)",
                            de = "Messenger-Login (SMS-Bestätigung)",
                            en = "Messenger Sign-In (SMS Verification)",
                            he = "כניסה דרך מסנג'ר (אימות SMS)",
                            fr = "Connexion Messagerie (Code SMS)",
                            ru = "Вход через мессенджер (SMS-подтверждение)"
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        AuthProviderType.TELEGRAM,
                        AuthProviderType.WHATSAPP,
                        AuthProviderType.VIBER
                    ).forEach { option ->
                        FilterChip(
                            selected = provider == option,
                            onClick = { provider = option },
                            label = { Text("${option.badgeEmoji} ${option.displayLabel}") }
                        )
                    }
                }

                val codeSent = authState as? MessengerPhoneAuthState.CodeSent
                if (codeSent == null) {
                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { phoneInput = it },
                        label = {
                            Text(
                                PortalText.tr(
                                    language,
                                    uk = "Телефон у ${provider.displayLabel} (+380...)",
                                    de = "${provider.displayLabel}-Telefon (+49...)",
                                    en = "${provider.displayLabel} Phone (+380...)",
                                    he = "טלפון ב-${provider.displayLabel}",
                                    fr = "Téléphone ${provider.displayLabel}",
                                    ru = "Телефон в ${provider.displayLabel} (+380...)"
                                )
                            )
                        },
                        leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("messenger_auth_phone_input")
                    )

                    OutlinedTextField(
                        value = handleInput,
                        onValueChange = { handleInput = it },
                        label = {
                            Text(
                                PortalText.tr(
                                    language,
                                    uk = "Нік / @username (за бажанням)",
                                    de = "Benutzername / @Handle (optional)",
                                    en = "Username / @handle (optional)",
                                    he = "שם משתמש (רשות)",
                                    fr = "Pseudo / @handle (optionnel)",
                                    ru = "Ник / @username (по желанию)"
                                )
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("messenger_auth_handle_input")
                    )
                } else {
                    Text(
                        text = PortalText.tr(
                            language,
                            uk = "SMS-код надіслано на ${codeSent.phone}. Введіть код нижче:",
                            de = "SMS-Code an ${codeSent.phone} gesendet:",
                            en = "SMS verification code sent to ${codeSent.phone}:",
                            he = "קוד SMS נשלח אל ${codeSent.phone}:",
                            fr = "Code SMS envoyé au ${codeSent.phone} :",
                            ru = "SMS-код отправлен на ${codeSent.phone}. Введите код:"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = EmeraldSecondary,
                        fontWeight = FontWeight.SemiBold
                    )

                    OutlinedTextField(
                        value = smsCodeInput,
                        onValueChange = { smsCodeInput = it.filter { ch -> ch.isDigit() }.take(6) },
                        label = { Text("SMS Code") },
                        leadingIcon = { Icon(Icons.Rounded.Sms, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("messenger_auth_sms_code_input")
                    )
                }

                val err = (authState as? MessengerPhoneAuthState.Error)?.message
                if (err != null) {
                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                val isBusy = authState is MessengerPhoneAuthState.Sending || authState is MessengerPhoneAuthState.Verifying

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
                            if (codeSent == null) {
                                startMessengerPhoneVerification(
                                    context = context,
                                    provider = provider,
                                    rawPhone = phoneInput,
                                    messengerHandle = handleInput,
                                    language = language,
                                    scope = scope,
                                    onStateChanged = { authState = it },
                                    onVerified = onVerified
                                )
                            } else {
                                confirmMessengerSmsCode(
                                    context = context,
                                    codeSentState = codeSent,
                                    smsCode = smsCodeInput,
                                    language = language,
                                    scope = scope,
                                    onStateChanged = { authState = it },
                                    onVerified = onVerified
                                )
                            }
                        },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary),
                        modifier = Modifier.testTag("messenger_auth_submit")
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = if (codeSent == null) {
                                    PortalText.tr(language, "Надіслати код", "Code senden", "Send Code", "שלח קוד", "Envoyer", "Отправить код")
                                } else {
                                    PortalText.tr(language, "Підтвердити і увійти", "Bestätigen", "Verify & Sign In", "אמת והתחבר", "Valider", "Подтвердить и войти")
                                },
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
