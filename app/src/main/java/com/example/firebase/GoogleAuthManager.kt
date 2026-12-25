package com.example.firebase

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val TAG = "Auth"

private tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun safeFirebaseAuth(context: Context): FirebaseAuth? {
    return try {
        val appContext = context.applicationContext ?: context
        if (FirebaseApp.getApps(appContext).isEmpty()) {
            FirebaseApp.initializeApp(appContext)
        }
        if (FirebaseApp.getApps(appContext).isEmpty()) {
            null
        } else {
            Firebase.auth
        }
    } catch (t: Throwable) {
        Log.w(TAG, "FirebaseAuth unavailable on this device/build: ${t.message}")
        com.example.YaHalyavaApplication.recordNonFatal("safeFirebaseAuth", t)
        null
    }
}

fun isFirebaseAuthConfigured(context: Context): Boolean {
    return safeFirebaseAuth(context) != null && resolveWebClientId(context).isNotEmpty()
}

fun safeCreateCredentialManager(context: Context): CredentialManager? {
    return try {
        CredentialManager.create(context)
    } catch (t: Throwable) {
        Log.w(TAG, "CredentialManager unavailable on this device: ${t.message}")
        com.example.YaHalyavaApplication.recordNonFatal("safeCreateCredentialManager", t)
        null
    }
}

fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager?,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    val auth = safeFirebaseAuth(context)
    if (auth == null || credentialManager == null) {
        onUnauthenticated()
        return
    }
    if (auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val clientId = resolveWebClientId(context)
    if (clientId.isEmpty()) {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    scope.launch {
        try {
            val activityContext = context.findActivity() ?: run {
                onUnauthenticated()
                return@launch
            }
            val cred = credentialManager.getCredential(activityContext, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Throwable) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager?,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val auth = safeFirebaseAuth(context)
    if (auth == null) {
        onAuthError(localizedGoogleUnavailableMessage(context, "NO_FIREBASE"))
        return
    }
    if (credentialManager == null) {
        onAuthError(localizedGoogleUnavailableMessage(context, "NO_CRED_MGR"))
        return
    }
    val clientId = resolveWebClientId(context)
    if (clientId.isEmpty()) {
        onAuthError(localizedGoogleUnavailableMessage(context, "NO_CLIENT_ID"))
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    scope.launch {
        try {
            val activityContext = context.findActivity()
                ?: throw IllegalStateException("Google Sign-In requires an Activity context.")
            val cred = credentialManager.getCredential(activityContext, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError("Unexpected credential type returned by Google Sign-In.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Log.e(TAG, "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "Google Sign-In failed")
        }
    }
}

fun signOutGoogle(
    credentialManager: CredentialManager?,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {},
    context: Context? = null
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager?.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Throwable) {
                Log.w(TAG, "Failed to clear credential state: ${e.message}")
            } finally {
                try {
                    val auth = context?.let { safeFirebaseAuth(it) } ?: runCatching { Firebase.auth }.getOrNull()
                    auth?.signOut()
                } catch (_: Throwable) {
                }
                onSignOutComplete()
            }
        }
    }
}

private fun resolveWebClientId(context: Context): String {
    return try {
        val pkg = context.packageName
        var resId = context.resources.getIdentifier("default_web_client_id", "string", pkg)
        if (resId == 0) {
            val appCtx = context.applicationContext
            if (appCtx != null && appCtx.packageName != pkg) {
                resId = appCtx.resources.getIdentifier("default_web_client_id", "string", appCtx.packageName)
            }
        }
        if (resId != 0) context.getString(resId).trim() else ""
    } catch (_: Exception) {
        ""
    }
}

fun getAppSigningSha1Colon(context: Context): String {
    return try {
        val pm = context.packageManager
        val pkg = context.packageName
        val certBytes: ByteArray? = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
            val info = pm.getPackageInfo(pkg, android.content.pm.PackageManager.GET_SIGNING_CERTIFICATES)
            val signingInfo = info.signingInfo
            val sig = if (signingInfo?.hasMultipleSigners() == true) {
                signingInfo.apkContentsSigners.firstOrNull()
            } else {
                signingInfo?.signingCertificateHistory?.firstOrNull()
            }
            sig?.toByteArray()
        } else {
            @Suppress("DEPRECATION")
            val info = pm.getPackageInfo(pkg, android.content.pm.PackageManager.GET_SIGNATURES)
            @Suppress("DEPRECATION")
            info.signatures?.firstOrNull()?.toByteArray()
        }
        if (certBytes == null) return ""
        val md = java.security.MessageDigest.getInstance("SHA-1")
        md.digest(certBytes).joinToString(":") { "%02X".format(it) }
    } catch (_: Throwable) {
        ""
    }
}

fun localizedGoogleUnavailableMessage(context: Context, reason: String = ""): String {
    val lang = runCatching {
        context.resources.configuration.locales[0]?.language?.lowercase().orEmpty()
    }.getOrDefault("")
    val suffix = if (reason.isNotBlank()) " [$reason]" else ""
    return when (lang) {
        "ru" -> "Вход через Google недоступен в этой сборке без настройки Firebase$suffix. Войдите или зарегистрируйтесь по Email или телефону."
        "de" -> "Google-Anmeldung ist in diesem Build nicht konfiguriert$suffix. Bitte per E-Mail oder Telefon anmelden."
        "en" -> "Google Sign-In is not configured in this build$suffix. Please sign in or register using Email or Phone."
        "he" -> "התחברות עם Google אינה זמינה בגרסה זו$suffix. הירשמו באמצעות אימייל או טלפון."
        "fr" -> "La connexion Google n'est pas configurée dans cette version$suffix. Connectez-vous par e-mail ou téléphone."
        else -> "Вхід через Google недоступний у цій збірці без налаштування Firebase$suffix. Увійдіть або зареєструйтеся за Email чи телефоном."
    }
}
