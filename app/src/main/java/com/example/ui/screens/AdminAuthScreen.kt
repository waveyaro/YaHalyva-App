package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MarkEmailRead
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.example.data.model.PortalLanguage
import com.example.ui.PortalText
import com.example.ui.RecoveryUiState
import com.example.ui.components.YaHalyavaLogo
import com.example.ui.components.YarovoyStudioFooter
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary

@Composable
fun AdminAuthScreen(
    language: PortalLanguage,
    registeredEmail: String,
    authErrorKey: String?,
    recoveryState: RecoveryUiState,
    onLogin: (String, String) -> Unit,
    onClearAuthError: () -> Unit,
    onStartRecovery: (String) -> Unit,
    onConfirmRecovery: (String, String, String) -> Unit,
    onResetRecovery: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isRecoveryMode by rememberSaveable { mutableStateOf(false) }

    var emailInput by rememberSaveable { mutableStateOf("") }
    var passwordInput by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    var recoveryEmailInput by rememberSaveable { mutableStateOf("") }
    var recoveryCodeInput by rememberSaveable { mutableStateOf("") }
    var newPasswordInput by rememberSaveable { mutableStateOf("") }
    var showLocalCodeHelper by rememberSaveable { mutableStateOf(false) }
    var mailLaunchStatus by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("admin_auth_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back)
                    )
                }
                YaHalyavaLogo(showTagline = true, language = language)
                Spacer(modifier = Modifier.width(48.dp))
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                tonalElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isRecoveryMode) Icons.Rounded.MarkEmailRead else Icons.Rounded.AdminPanelSettings,
                            contentDescription = null,
                            tint = CoralPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isRecoveryMode) {
                                    PortalText.tr(
                                        language,
                                        uk = "Відновлення пароля по Email",
                                        de = "Passwort per E-Mail zurücksetzen",
                                        en = "Reset Password via Email",
                                        he = "איפוס סיסמה בדוא״ל",
                                        fr = "Réinitialiser par e-mail",
                                        ru = "Восстановление пароля по Email"
                                    )
                                } else {
                                    PortalText.tr(
                                        language,
                                        uk = "Вхід в Адмін-панель",
                                        de = "Admin-Bereich Anmeldung",
                                        en = "Admin Panel Sign In",
                                        he = "כניסה לפאנל הניהול",
                                        fr = "Connexion Admin",
                                        ru = "Вход в Админ-панель"
                                    )
                                },
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = if (isRecoveryMode) {
                                    PortalText.tr(
                                        language,
                                        uk = "Надіслати код відновлення на пошту адміна",
                                        de = "Wiederherstellungscode an Admin-E-Mail senden",
                                        en = "Send recovery code to admin email",
                                        he = "שליחת קוד שחזור למייל המנהל",
                                        fr = "Envoyer le code de récupération",
                                        ru = "Отправка кода восстановления на почту администратора"
                                    )
                                } else {
                                    PortalText.tr(
                                        language,
                                        uk = "Керування акціями та рекламою",
                                        de = "Materialien, Deals & Werbung verwalten",
                                        en = "Manage deals, text, image & HTML ads",
                                        he = "ניהול מבצעים ופרסומות",
                                        fr = "Gérer les offres et publicités",
                                        ru = "Управление акциями, материалами и рекламой"
                                    )
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (!isRecoveryMode) {
                        OutlinedTextField(
                            value = emailInput,
                            onValueChange = {
                                emailInput = it
                                onClearAuthError()
                            },
                            label = {
                                Text(
                                    PortalText.tr(
                                        language,
                                        uk = "Email адміна",
                                        de = "Admin E-Mail",
                                        en = "Admin Email",
                                        he = "דוא״ל מנהל",
                                        fr = "E-mail admin",
                                        ru = "Email администратора"
                                    )
                                )
                            },
                            placeholder = { Text(registeredEmail) },
                            leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_email_input")
                        )

                        OutlinedTextField(
                            value = passwordInput,
                            onValueChange = {
                                passwordInput = it
                                onClearAuthError()
                            },
                            label = {
                                Text(
                                    PortalText.tr(
                                        language,
                                        uk = "Пароль",
                                        de = "Passwort",
                                        en = "Password",
                                        he = "סיסמה",
                                        fr = "Mot de passe",
                                        ru = "Пароль"
                                    )
                                )
                            },
                            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                            trailingIcon = {
                                IconButton(
                                    onClick = { passwordVisible = !passwordVisible },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = null
                                    )
                                }
                            },
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_password_input")
                        )

                        if (authErrorKey != null) {
                            Text(
                                text = PortalText.tr(
                                    language,
                                    uk = "Невірний email або пароль.",
                                    de = "Ungültige E-Mail oder falsches Passwort.",
                                    en = "Invalid email or password.",
                                    he = "אימייל או סיסמה שגויים.",
                                    fr = "E-mail ou mot de passe incorrect.",
                                    ru = "Неверный email или пароль."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Button(
                            onClick = { onLogin(emailInput, passwordInput) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("admin_login_button")
                        ) {
                            Text(
                                text = PortalText.tr(
                                    language,
                                    uk = "Увійти",
                                    de = "Anmelden",
                                    en = "Sign In",
                                    he = "התחבר",
                                    fr = "Se connecter",
                                    ru = "Войти в админку"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = {
                                    recoveryEmailInput = emailInput.ifBlank { registeredEmail }
                                    mailLaunchStatus = null
                                    showLocalCodeHelper = false
                                    onResetRecovery()
                                    isRecoveryMode = true
                                },
                                modifier = Modifier.testTag("forgot_password_button")
                            ) {
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "Забули пароль? Відновити по Email",
                                        de = "Passwort vergessen?",
                                        en = "Forgot password?",
                                        he = "שכחת סיסמה?",
                                        fr = "Mot de passe oublié ?",
                                        ru = "Забыли пароль? Восстановить по Email"
                                    ),
                                    color = CoralPrimary
                                )
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = recoveryEmailInput,
                            onValueChange = { recoveryEmailInput = it },
                            label = {
                                Text(
                                    PortalText.tr(
                                        language,
                                        uk = "Email адміністратора",
                                        de = "Registrierte E-Mail",
                                        en = "Registered Email",
                                        he = "אימייל רשום",
                                        fr = "E-mail enregistré",
                                        ru = "Email администратора"
                                    )
                                )
                            },
                            placeholder = { Text(registeredEmail) },
                            leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("recovery_email_input")
                        )

                        Button(
                            onClick = {
                                mailLaunchStatus = null
                                onStartRecovery(recoveryEmailInput)
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("send_recovery_code_button")
                        ) {
                            Text(
                                text = PortalText.tr(
                                    language,
                                    uk = "Надіслати код на пошту",
                                    de = "Code generieren & senden",
                                    en = "Send recovery code",
                                    he = "שלח קוד שחזור",
                                    fr = "Envoyer le code",
                                    ru = "Отправить код на почту"
                                ),
                                color = Color.White
                            )
                        }

                        if (recoveryState is RecoveryUiState.Error) {
                            val errText = when (recoveryState.messageKey) {
                                "EMAIL_MISMATCH" -> PortalText.tr(
                                    language,
                                    uk = "Цей email не збігається з поштою адміна.",
                                    de = "Diese E-Mail stimmt nicht mit dem Admin-Konto überein.",
                                    en = "Email does not match the admin account.",
                                    he = "האימייל אינו תואם לחשבון המנהל.",
                                    fr = "Cet e-mail ne correspond pas au compte admin.",
                                    ru = "Указанный email не совпадает с почтой администратора."
                                )
                                "INVALID_CODE" -> PortalText.tr(
                                    language,
                                    uk = "Невірний код відновлення.",
                                    de = "Der Wiederherstellungscode ist falsch.",
                                    en = "Invalid recovery code.",
                                    he = "קוד שחזור שגוי.",
                                    fr = "Code de récupération invalide.",
                                    ru = "Неверный код восстановления."
                                )
                                "CODE_EXPIRED" -> PortalText.tr(
                                    language,
                                    uk = "Термін дії коду вичерпано.",
                                    de = "Der Code ist abgelaufen.",
                                    en = "Recovery code expired.",
                                    he = "פג תוקף הקוד.",
                                    fr = "Le code a expiré.",
                                    ru = "Срок кода истёк. Запросите новый код."
                                )
                                else -> PortalText.tr(
                                    language,
                                    uk = "Новий пароль має бути мінімум 6 символів.",
                                    de = "Mindestens 6 Zeichen erforderlich.",
                                    en = "Password must be at least 6 characters.",
                                    he = "סיסמה חייבת להכיל לפחות 6 תווים.",
                                    fr = "6 caractères minimum requis.",
                                    ru = "Минимум 6 символов."
                                )
                            }
                            Text(
                                text = errText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        AnimatedVisibility(visible = recoveryState is RecoveryUiState.CodeGenerated) {
                            val generated = recoveryState as? RecoveryUiState.CodeGenerated
                            if (generated != null) {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = "${generated.email} (15 min)",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                            )

                                            OutlinedButton(
                                                onClick = {
                                                    val launched = launchRecoveryEmailIntent(
                                                        context = context,
                                                        toEmail = generated.email,
                                                        code = generated.generatedCode,
                                                        language = language
                                                    )
                                                    mailLaunchStatus = if (launched) {
                                                        PortalText.tr(
                                                            language,
                                                            uk = "Поштовий клієнт відкрито.",
                                                            de = "E-Mail-App geöffnet.",
                                                            en = "Email app opened.",
                                                            he = "אפליקציית המייל נפתחה.",
                                                            fr = "Application e-mail ouverte.",
                                                            ru = "Почтовый клиент открыт."
                                                        )
                                                    } else {
                                                        showLocalCodeHelper = true
                                                        PortalText.tr(
                                                            language,
                                                            uk = "Поштовий клієнт не знайдено. Код показано нижче.",
                                                            de = "Keine E-Mail-App gefunden. Code unten sichtbar.",
                                                            en = "No email app found. Code shown below.",
                                                            he = "לא נמצאה אפליקציית מייל. הקוד מוצג למטה.",
                                                            fr = "Aucune app e-mail trouvée. Code affiché ci-dessous.",
                                                            ru = "На устройстве не найден почтовый клиент. Код показан ниже."
                                                        )
                                                    }
                                                },
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    PortalText.tr(
                                                        language,
                                                        uk = "Відкрити пошту (mailto)",
                                                        de = "E-Mail-App öffnen",
                                                        en = "Open Email App",
                                                        he = "פתח אפליקציית מייל",
                                                        fr = "Ouvrir l'app e-mail",
                                                        ru = "Открыть почту для отправки"
                                                    )
                                                )
                                            }

                                            if (mailLaunchStatus != null) {
                                                Text(
                                                    text = mailLaunchStatus!!,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                                )
                                            }

                                            TextButton(onClick = { showLocalCodeHelper = !showLocalCodeHelper }) {
                                                Text(
                                                    if (showLocalCodeHelper) {
                                                        PortalText.tr(language, "Приховати код", "Code ausblenden", "Hide code", "הסתר קוד", "Masquer", "Скрыть код")
                                                    } else {
                                                        PortalText.tr(
                                                            language,
                                                            uk = "Показати код на екрані",
                                                            de = "Code direkt anzeigen",
                                                            en = "Show code on screen",
                                                            he = "הצג קוד על המסך",
                                                            fr = "Afficher le code",
                                                            ru = "Показать код на экране"
                                                        )
                                                    }
                                                )
                                            }

                                            if (showLocalCodeHelper) {
                                                Text(
                                                    text = "Code: ${generated.generatedCode}",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = CoralPrimary
                                                )
                                            }
                                        }
                                    }

                                    OutlinedTextField(
                                        value = recoveryCodeInput,
                                        onValueChange = { recoveryCodeInput = it },
                                        label = { Text(PortalText.tr(language, "6-значний код", "6-stelliger Code", "6-digit code", "קוד בן 6 ספרות", "Code à 6 chiffres", "6-значный код")) },
                                        leadingIcon = { Icon(Icons.Rounded.Key, contentDescription = null) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("recovery_code_input")
                                    )

                                    var showRecoveryPassword by remember { mutableStateOf(false) }
                                    OutlinedTextField(
                                        value = newPasswordInput,
                                        onValueChange = { newPasswordInput = it },
                                        label = { Text(PortalText.tr(language, "Новий пароль (мін. 6)", "Neues Passwort (min. 6)", "New password (min. 6)", "סיסמה חדשה (מינ׳ 6)", "Nouveau mot de passe", "Новый пароль (мин. 6)")) },
                                        leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                                        trailingIcon = {
                                            IconButton(
                                                onClick = { showRecoveryPassword = !showRecoveryPassword },
                                                modifier = Modifier.minimumInteractiveComponentSize()
                                            ) {
                                                Icon(
                                                    imageVector = if (showRecoveryPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                                    contentDescription = null
                                                )
                                            }
                                        },
                                        visualTransformation = if (showRecoveryPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("recovery_new_password_input")
                                    )

                                    Button(
                                        onClick = {
                                            onConfirmRecovery(
                                                generated.email,
                                                recoveryCodeInput,
                                                newPasswordInput
                                            )
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp)
                                            .testTag("confirm_recovery_button")
                                    ) {
                                        Text(
                                            text = PortalText.tr(
                                                language,
                                                uk = "Зберегти пароль і увійти",
                                                de = "Passwort speichern & anmelden",
                                                en = "Save Password & Sign In",
                                                he = "שמור סיסמה והתחבר",
                                                fr = "Enregistrer et se connecter",
                                                ru = "Сохранить новый пароль и войти"
                                            ),
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }

                        TextButton(
                            onClick = {
                                isRecoveryMode = false
                                onResetRecovery()
                            },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text(
                                PortalText.tr(
                                    language,
                                    uk = "Назад до входу",
                                    de = "Zurück zur Anmeldung",
                                    en = "Back to sign in",
                                    he = "חזרה להתחברות",
                                    fr = "Retour à la connexion",
                                    ru = "Назад ко входу"
                                )
                            )
                        }
                    }
                }
            }

            YarovoyStudioFooter(language = language)
        }
    }
}

private fun launchRecoveryEmailIntent(
    context: Context,
    toEmail: String,
    code: String,
    language: PortalLanguage
): Boolean {
    val subject = PortalText.tr(
        language,
        uk = "YaHalyava Admin — Код відновлення пароля",
        de = "YaHalyava Admin — Wiederherstellungscode",
        en = "YaHalyava Admin — Password Recovery Code",
        he = "YaHalyava Admin — קוד שחזור סיסמה",
        fr = "YaHalyava Admin — Code de récupération",
        ru = "YaHalyava Admin — Код восстановления пароля"
    )
    val body = "YaHalyava Admin recovery code: $code (valid 15 min)."
    val uri = Uri.parse(
        "mailto:${Uri.encode(toEmail)}?subject=${Uri.encode(subject)}&body=${Uri.encode(body)}"
    )
    val intent = Intent(Intent.ACTION_SENDTO, uri)
    return try {
        context.startActivity(intent)
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
}
