package com.example.firebase

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import com.example.YaHalyavaApplication
import com.example.data.model.AuthProviderType
import com.example.data.model.PortalLanguage
import com.example.ui.PortalText
import com.google.firebase.FirebaseException
import com.google.firebase.auth.OAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

private const val SOCIAL_TAG = "SocialAuth"

// Flip to true after enabling Facebook provider in Firebase Console
// (Authentication -> Sign-in method -> Add new provider -> Facebook).
private const val FACEBOOK_OAUTH_ENABLED_IN_FIREBASE = false

private tailrec fun Context?.findHostActivity(): Activity? = when (this) {
    is Activity -> this
    is android.content.ContextWrapper -> baseContext.findHostActivity()
    else -> null
}

data class SocialAuthProfile(
    val provider: AuthProviderType,
    val providerUserId: String,
    val displayName: String,
    val email: String,
    val phone: String,
    val messengerHandle: String = ""
)

sealed interface MessengerPhoneAuthState {
    data object Idle : MessengerPhoneAuthState
    data class Sending(val provider: AuthProviderType) : MessengerPhoneAuthState
    data class CodeSent(
        val provider: AuthProviderType,
        val phone: String,
        val handle: String,
        val verificationId: String,
        val resendToken: PhoneAuthProvider.ForceResendingToken?
    ) : MessengerPhoneAuthState
    data class Verifying(val provider: AuthProviderType) : MessengerPhoneAuthState
    data class Error(val message: String) : MessengerPhoneAuthState
}

fun signInWithGoogleForCabinet(
    context: Context,
    credentialManager: CredentialManager?,
    language: PortalLanguage,
    scope: CoroutineScope,
    onSuccess: (SocialAuthProfile) -> Unit,
    onError: (String) -> Unit,
    onCancelled: () -> Unit
) {
    onGoogleSignInClicked(
        context = context,
        credentialManager = credentialManager,
        onAuthSuccess = {
            val user = safeFirebaseAuth(context)?.currentUser
            if (user == null) {
                onError(
                    PortalText.tr(
                        language,
                        uk = "Не вдалося отримати профіль Google.",
                        de = "Google-Profil konnte nicht geladen werden.",
                        en = "Could not retrieve Google profile.",
                        he = "לא ניתן לטעון פרופיל Google.",
                        fr = "Impossible de récupérer le profil Google.",
                        ru = "Не удалось получить профиль Google."
                    )
                )
            } else {
                onSuccess(
                    SocialAuthProfile(
                        provider = AuthProviderType.GOOGLE,
                        providerUserId = user.uid,
                        displayName = user.displayName.orEmpty(),
                        email = user.email.orEmpty(),
                        phone = user.phoneNumber.orEmpty()
                    )
                )
            }
        },
        onAuthError = { msg -> onError(msg) },
        scope = scope,
        onAuthCancelled = onCancelled
    )
}

fun signInWithFacebookForCabinet(
    context: Context,
    language: PortalLanguage,
    scope: CoroutineScope,
    onSuccess: (SocialAuthProfile) -> Unit,
    onError: (String) -> Unit
) {
    if (!FACEBOOK_OAUTH_ENABLED_IN_FIREBASE) {
        onError(
            PortalText.tr(
                language,
                uk = "Вхід через Facebook ще не увімкнено у Firebase Console (Authentication → Sign-in method → Додати Facebook). Поки що використовуйте Google або Email/телефон.",
                de = "Facebook-Login ist in der Firebase Console noch nicht aktiviert. Bitte Google oder E-Mail/Telefon nutzen.",
                en = "Facebook Sign-In is not enabled in Firebase Console yet (Authentication → Sign-in method → Add Facebook). Use Google or Email/Phone for now.",
                he = "התחברות Facebook עדיין לא הופעלה במסוף Firebase. השתמשו ב-Google או אימייל/טלפון.",
                fr = "La connexion Facebook n'est pas encore activée dans Firebase Console. Utilisez Google ou e-mail/téléphone.",
                ru = "Вход через Facebook ещё не включён в Firebase Console (Authentication → Sign-in method → Добавить Facebook). Чтобы не вылетало приложение, пока используйте Google или Email/телефон."
            )
        )
        return
    }
    val auth = safeFirebaseAuth(context)
    val activity = context.findHostActivity()
    if (auth == null || activity == null) {
        onError(
            PortalText.tr(
                language,
                uk = "Firebase Auth недоступний на цьому пристрої.",
                de = "Firebase Auth auf diesem Gerät nicht verfügbar.",
                en = "Firebase Auth is unavailable on this device.",
                he = "Firebase Auth אינו זמין במכשיר זה.",
                fr = "Firebase Auth indisponible sur cet appareil.",
                ru = "Firebase Auth недоступен на этом устройстве."
            )
        )
        return
    }

    val provider = OAuthProvider.newBuilder("facebook.com")
        .addCustomParameter("display", "popup")
        .build()

    scope.launch {
        try {
            val pending = auth.pendingAuthResult
            val result = if (pending != null) {
                pending.await()
            } else {
                auth.startActivityForSignInWithProvider(activity, provider).await()
            }
            val user = result.user ?: auth.currentUser
            if (user == null) {
                onError(
                    PortalText.tr(
                        language,
                        uk = "Не вдалося отримати дані профілю Facebook.",
                        de = "Facebook-Profildaten nicht erhalten.",
                        en = "Could not retrieve Facebook profile.",
                        he = "לא התקבלו פרטי Facebook.",
                        fr = "Profil Facebook introuvable.",
                        ru = "Не удалось получить профиль Facebook."
                    )
                )
            } else {
                onSuccess(
                    SocialAuthProfile(
                        provider = AuthProviderType.FACEBOOK,
                        providerUserId = user.uid,
                        displayName = user.displayName.orEmpty(),
                        email = user.email.orEmpty(),
                        phone = user.phoneNumber.orEmpty()
                    )
                )
            }
        } catch (t: Throwable) {
            Log.w(SOCIAL_TAG, "Facebook sign-in failed: ${t.message}", t)
            YaHalyavaApplication.recordNonFatal("facebook_sign_in", t)
            val msg = t.localizedMessage.orEmpty()
            val friendly = if (msg.contains("operation-not-allowed", ignoreCase = true) ||
                msg.contains("CONFIGURATION_NOT_FOUND", ignoreCase = true) ||
                msg.contains("provider", ignoreCase = true)
            ) {
                PortalText.tr(
                    language,
                    uk = "Увімкніть Facebook OAuth у Firebase Console (Authentication → Sign-in method).",
                    de = "Bitte Facebook-Login in der Firebase Console aktivieren.",
                    en = "Enable Facebook provider in Firebase Console (Authentication → Sign-in method).",
                    he = "יש להפעיל התחברות Facebook במסוף Firebase.",
                    fr = "Activez Facebook dans Firebase Console.",
                    ru = "Включите вход через Facebook в Firebase Console (Authentication → Sign-in method)."
                )
            } else {
                msg.ifBlank { "Facebook sign-in failed" }
            }
            onError(friendly)
        }
    }
}

fun startMessengerPhoneVerification(
    context: Context,
    provider: AuthProviderType,
    rawPhone: String,
    messengerHandle: String,
    language: PortalLanguage,
    scope: CoroutineScope,
    onStateChanged: (MessengerPhoneAuthState) -> Unit,
    onVerified: (SocialAuthProfile) -> Unit
) {
    val auth = safeFirebaseAuth(context)
    val activity = context.findHostActivity()
    if (auth == null || activity == null) {
        onStateChanged(
            MessengerPhoneAuthState.Error(
                PortalText.tr(
                    language,
                    uk = "Firebase Phone Auth недоступний.",
                    de = "Firebase Phone Auth nicht verfügbar.",
                    en = "Firebase Phone Auth is unavailable.",
                    he = "אימות טלפון אינו זמין.",
                    fr = "Firebase Phone Auth indisponible.",
                    ru = "Firebase Phone Auth недоступен."
                )
            )
        )
        return
    }

    val cleanedDigits = rawPhone.trim().filter { it.isDigit() }
    if (cleanedDigits.length < 9 || cleanedDigits.length > 15) {
        onStateChanged(
            MessengerPhoneAuthState.Error(
                PortalText.tr(
                    language,
                    uk = "Введіть номер у міжнародному форматі (напр. +380...)",
                    de = "Telefonnummer im internationalen Format eingeben (+49...)",
                    en = "Enter phone in international format (e.g. +380...)",
                    he = "הזינו מספר בפורמט בינלאומי (+972...)",
                    fr = "Entrez le numéro au format international (+33...)",
                    ru = "Введите номер в международном формате (+380...)"
                )
            )
        )
        return
    }
    val e164Phone = "+$cleanedDigits"
    val cleanHandle = messengerHandle.trim()

    onStateChanged(MessengerPhoneAuthState.Sending(provider))

    val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
        override fun onVerificationCompleted(credential: PhoneAuthCredential) {
            scope.launch {
                completePhoneCredentialSignIn(
                    context = context,
                    credential = credential,
                    provider = provider,
                    fallbackPhone = e164Phone,
                    messengerHandle = cleanHandle,
                    language = language,
                    onStateChanged = onStateChanged,
                    onVerified = onVerified
                )
            }
        }

        override fun onVerificationFailed(e: FirebaseException) {
            Log.w(SOCIAL_TAG, "Phone verification failed: ${e.message}", e)
            YaHalyavaApplication.recordNonFatal("messenger_phone_verify", e)
            onStateChanged(
                MessengerPhoneAuthState.Error(
                    e.localizedMessage ?: PortalText.tr(
                        language,
                        uk = "Не вдалося надіслати SMS-код. Перевірте Phone Auth у Firebase Console.",
                        de = "SMS-Code konnte nicht gesendet werden.",
                        en = "Could not send SMS code. Check Phone provider in Firebase Console.",
                        he = "שליחת קוד SMS נכשלה.",
                        fr = "Impossible d'envoyer le code SMS.",
                        ru = "Не удалось отправить SMS-код. Проверьте Phone Auth в Firebase Console."
                    )
                )
            )
        }

        override fun onCodeSent(
            verificationId: String,
            token: PhoneAuthProvider.ForceResendingToken
        ) {
            onStateChanged(
                MessengerPhoneAuthState.CodeSent(
                    provider = provider,
                    phone = e164Phone,
                    handle = cleanHandle,
                    verificationId = verificationId,
                    resendToken = token
                )
            )
        }
    }

    try {
        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(e164Phone)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
            .build()
        PhoneAuthProvider.verifyPhoneNumber(options)
    } catch (t: Throwable) {
        YaHalyavaApplication.recordNonFatal("phone_verify_options", t)
        onStateChanged(
            MessengerPhoneAuthState.Error(t.localizedMessage ?: "Phone verification failed")
        )
    }
}

fun confirmMessengerSmsCode(
    context: Context,
    codeSentState: MessengerPhoneAuthState.CodeSent,
    smsCode: String,
    language: PortalLanguage,
    scope: CoroutineScope,
    onStateChanged: (MessengerPhoneAuthState) -> Unit,
    onVerified: (SocialAuthProfile) -> Unit
) {
    val cleanCode = smsCode.trim()
    if (cleanCode.length < 4) {
        onStateChanged(
            MessengerPhoneAuthState.Error(
                PortalText.tr(
                    language,
                    uk = "Введіть 6-значний SMS-код.",
                    de = "Bitte 6-stelligen SMS-Code eingeben.",
                    en = "Enter the 6-digit SMS code.",
                    he = "הזינו קוד בן 6 ספרות.",
                    fr = "Entrez le code SMS à 6 chiffres.",
                    ru = "Введите 6-значный SMS-код."
                )
            )
        )
        return
    }
    scope.launch {
        onStateChanged(MessengerPhoneAuthState.Verifying(codeSentState.provider))
        try {
            val credential = PhoneAuthProvider.getCredential(codeSentState.verificationId, cleanCode)
            completePhoneCredentialSignIn(
                context = context,
                credential = credential,
                provider = codeSentState.provider,
                fallbackPhone = codeSentState.phone,
                messengerHandle = codeSentState.handle,
                language = language,
                onStateChanged = onStateChanged,
                onVerified = onVerified
            )
        } catch (t: Throwable) {
            YaHalyavaApplication.recordNonFatal("phone_code_confirm", t)
            onStateChanged(
                MessengerPhoneAuthState.Error(t.localizedMessage ?: "Invalid SMS code")
            )
        }
    }
}

private suspend fun completePhoneCredentialSignIn(
    context: Context,
    credential: PhoneAuthCredential,
    provider: AuthProviderType,
    fallbackPhone: String,
    messengerHandle: String,
    language: PortalLanguage,
    onStateChanged: (MessengerPhoneAuthState) -> Unit,
    onVerified: (SocialAuthProfile) -> Unit
) {
    val auth = safeFirebaseAuth(context)
    if (auth == null) {
        onStateChanged(MessengerPhoneAuthState.Error("Firebase Auth unavailable"))
        return
    }
    try {
        val result = auth.signInWithCredential(credential).await()
        val user = result.user ?: auth.currentUser
        if (user == null) {
            onStateChanged(
                MessengerPhoneAuthState.Error(
                    PortalText.tr(language, "Помилка підтвердження телефону.", "Fehler bei Verifizierung.", "Phone verification failed.", "האימות נכשל.", "Échec de vérification.", "Ошибка подтверждения телефона.")
                )
            )
        } else {
            onStateChanged(MessengerPhoneAuthState.Idle)
            onVerified(
                SocialAuthProfile(
                    provider = provider,
                    providerUserId = user.uid,
                    displayName = user.displayName.orEmpty().ifBlank { messengerHandle },
                    email = user.email.orEmpty(),
                    phone = user.phoneNumber.orEmpty().ifBlank { fallbackPhone },
                    messengerHandle = messengerHandle
                )
            )
        }
    } catch (t: Throwable) {
        YaHalyavaApplication.recordNonFatal("phone_sign_in_credential", t)
        onStateChanged(
            MessengerPhoneAuthState.Error(t.localizedMessage ?: "Verification error")
        )
    }
}
