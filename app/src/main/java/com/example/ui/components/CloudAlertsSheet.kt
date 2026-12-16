package com.example.ui.components

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.model.PortalLanguage
import com.example.data.model.UserAccountEntity
import com.example.fcm.CloudAlertCategory
import com.example.fcm.YaHalyavaNotificationHelper
import com.example.firebase.PersonalizedAlert
import com.example.firebase.SiteBroadcastAlert
import com.example.firebase.onGoogleSignInClicked
import com.example.firebase.safeCreateCredentialManager
import com.example.ui.CloudStreamState
import com.example.ui.PortalText
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary

@Composable
fun GoogleSignInAlertsCard(
    language: PortalLanguage,
    onSignedIn: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { safeCreateCredentialManager(context) }
    var isLoading by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, EmeraldSecondary.copy(alpha = 0.45f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = EmeraldSecondary
                )
                Text(
                    text = PortalText.tr(
                        language,
                        uk = "Хмарні сповіщення (FCM) та персональні подарунки",
                        de = "Cloud-Benachrichtigungen (FCM) & Geschenke",
                        en = "Real-Time Cloud Alerts (FCM) & Gift Tracking",
                        he = "התראות ענן בזמן אמת ומתנות אישיות",
                        fr = "Alertes Cloud (FCM) & Cadeaux personnalisés",
                        ru = "Облачные уведомления (FCM) и подарки"
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Text(
                text = PortalText.tr(
                    language,
                    uk = "Увійдіть через Google, щоб синхронізувати FCM-токен пристрою та миттєво отримувати сповіщення про новинки сайту, оновлення й ваші персональні подарунки.",
                    de = "Melden Sie sich mit Google an, um FCM-Pushs für neue Deals, Updates und Gewinne zu erhalten.",
                    en = "Sign in with Google to register your device FCM token and receive real-time alerts for new site content, updates, and personalized gift info.",
                    he = "התחברו עם Google כדי לרשום התראות בזמן אמת על תוכן חדש, עדכונים ומתנות אישיות.",
                    fr = "Connectez-vous avec Google pour activer les alertes FCM en temps réel (nouveautés, mises à jour et cadeaux).",
                    ru = "Войдите через Google, чтобы подключить FCM-уведомления в реальном времени о новинках сайта, обновлениях и персональных подарках."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Button(
                onClick = {
                    isLoading = true
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {
                            isLoading = false
                            onSignedIn()
                        },
                        onAuthError = { err ->
                            isLoading = false
                            onShowMessage(err)
                        },
                        scope = scope,
                        onAuthCancelled = {
                            isLoading = false
                            onShowMessage(
                                PortalText.tr(
                                    language,
                                    uk = "Вхід через Google скасовано.",
                                    de = "Google-Anmeldung abgebrochen.",
                                    en = "Google Sign-In cancelled.",
                                    he = "הכניסה עם Google בוטלה.",
                                    fr = "Connexion Google annulée.",
                                    ru = "Вход через Google отменён."
                                )
                            )
                        }
                    )
                },
                enabled = !isLoading,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("google_signin_fcm_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onSecondary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = PortalText.tr(
                            language,
                            uk = "Увійти через Google для Push-сповіщень",
                            de = "Mit Google für Push-Alerts anmelden",
                            en = "Sign in with Google for Real-Time Alerts",
                            he = "התחבר עם Google להתראות בזמן אמת",
                            fr = "Se connecter avec Google (Alertes)",
                            ru = "Войти через Google для Push-уведомлений"
                        ),
                        color = MaterialTheme.colorScheme.onSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun CloudAlertsDialog(
    language: PortalLanguage,
    isGoogleSignedIn: Boolean,
    googleEmail: String,
    fcmToken: String,
    topicNewContent: Boolean,
    topicSiteUpdates: Boolean,
    topicGiftAlerts: Boolean,
    personalizedAlertsState: CloudStreamState<List<PersonalizedAlert>>?,
    siteBroadcastsState: CloudStreamState<List<SiteBroadcastAlert>>?,
    localUser: UserAccountEntity?,
    onUpdateTopics: (Boolean, Boolean, Boolean) -> Unit,
    onRefreshFcmToken: () -> Unit,
    onAcknowledgeAlert: (String) -> Unit,
    onDeletePersonalizedAlert: (String) -> Unit,
    onSendTestGiftAlert: () -> Unit,
    onOpenDealId: (Long) -> Unit,
    onSignOutGoogle: () -> Unit,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var hasNotifPermission by remember {
        mutableStateOf(YaHalyavaNotificationHelper.hasNotificationPermission(context))
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
        onShowMessage(
            if (granted) {
                PortalText.tr(language, "Дозвіл на сповіщення надано!", "Benachrichtigungen erlaubt!", "Notification permission granted!", "הרשאת התראות אושרה!", "Notifications autorisées !", "Разрешение на уведомления получено!")
            } else {
                PortalText.tr(language, "Без дозволу сповіщення будуть лише всередині додатку.", "Ohne Berechtigung nur In-App-Hinweise.", "Notifications will appear in-app only until enabled in system settings.", "ללא הרשאה ההתראות יופיעו רק באפליקציה.", "Alertes visibles uniquement dans l'app.", "Без разрешения уведомления будут видны только внутри приложения.")
            }
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(max = 760.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = CoralPrimary
                        )
                        Text(
                            text = PortalText.tr(
                                language,
                                uk = "Центр FCM сповіщень",
                                de = "FCM Benachrichtigungen",
                                en = "Real-Time FCM Alerts",
                                he = "מרכז התראות FCM",
                                fr = "Centre d'alertes FCM",
                                ru = "Центр FCM-уведомлений"
                            ),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("close_cloud_alerts_dialog")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close)
                        )
                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        item(key = "notif_perm_banner") {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                border = BorderStroke(1.dp, AmberGold),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Rounded.NotificationsOff, contentDescription = null, tint = CoralPrimary)
                                        Text(
                                            text = PortalText.tr(
                                                language,
                                                uk = "Увімкніть системні push-сповіщення Android, щоб не пропустити акції та розіграші!",
                                                de = "System-Benachrichtigungen aktivieren, um nichts zu verpassen!",
                                                en = "Enable Android notification permission so real-time alerts appear in your status bar.",
                                                he = "אפשרו התראות מערכת כדי לקבל התראות בזמן אמת.",
                                                fr = "Activez les notifications système pour recevoir les alertes push.",
                                                ru = "Включите системные уведомления Android, чтобы не пропустить акции и призы!"
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("request_post_notifications_btn")
                                    ) {
                                        Text(
                                            PortalText.tr(language, "Дозволити сповіщення", "Erlauben", "Allow Notifications", "אפשר התראות", "Autoriser", "Разрешить уведомления"),
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (!isGoogleSignedIn) {
                        item(key = "google_signin_prompt") {
                            GoogleSignInAlertsCard(
                                language = language,
                                onSignedIn = {
                                    onShowMessage(
                                        PortalText.tr(language, "Хмарні сповіщення підключено!", "Cloud-Alerts aktiv!", "Cloud alerts connected!", "התראות הענן חוברו!", "Alertes cloud activées !", "Облачные уведомления подключены!")
                                    )
                                },
                                onShowMessage = onShowMessage
                            )
                        }
                    } else {
                        item(key = "fcm_status_card") {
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
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "✅ $googleEmail",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = if (fcmToken.isNotBlank()) {
                                                    "FCM Token: ${fcmToken.take(18)}…"
                                                } else {
                                                    PortalText.tr(language, "Отримання FCM-токена...", "FCM-Token wird geladen...", "Registering FCM token...", "טוען אסימון FCM...", "Enregistrement FCM...", "Получение FCM-токена...")
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(
                                            onClick = onRefreshFcmToken,
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(Icons.Rounded.Refresh, contentDescription = "Refresh FCM token")
                                        }
                                        IconButton(
                                            onClick = onSignOutGoogle,
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("google_signout_fcm_button")
                                        ) {
                                            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Sign out Google")
                                        }
                                    }

                                    TopicToggleRow(
                                        label = PortalText.tr(language, "🔥 Новий контент і шара (topic: new_content)", "🔥 Neue Deals (new_content)", "🔥 New site content & deals (new_content)", "🔥 תוכן ומבצעים חדשים", "🔥 Nouveaux bons plans", "🔥 Новый контент и акции (new_content)"),
                                        checked = topicNewContent,
                                        onCheckedChange = { onUpdateTopics(it, topicSiteUpdates, topicGiftAlerts) }
                                    )
                                    TopicToggleRow(
                                        label = PortalText.tr(language, "🔄 Оновлення сайту і додатку (topic: site_updates)", "🔄 Website-Updates (site_updates)", "🔄 Site & app updates (site_updates)", "🔄 עדכוני אתר ואפליקציה", "🔄 Mises à jour du site", "🔄 Обновления сайта и приложения (site_updates)"),
                                        checked = topicSiteUpdates,
                                        onCheckedChange = { onUpdateTopics(topicNewContent, it, topicGiftAlerts) }
                                    )
                                    TopicToggleRow(
                                        label = PortalText.tr(language, "🎁 Персональні подарунки та призи (topic: gift_alerts)", "🎁 Persönliche Geschenke (gift_alerts)", "🎁 Personalized gift & prize alerts (gift_alerts)", "🎁 מתנות אישיות והגרלות", "🎁 Cadeaux personnalisés", "🎁 Персональные подарки и розыгрыши (gift_alerts)"),
                                        checked = topicGiftAlerts,
                                        onCheckedChange = { onUpdateTopics(topicNewContent, topicSiteUpdates, it) }
                                    )

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (fcmToken.isNotBlank()) {
                                            OutlinedButton(
                                                onClick = {
                                                    clipboard.setText(AnnotatedString(fcmToken))
                                                    onShowMessage("FCM token copied")
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(PortalText.tr(language, "Копіювати токен", "Token kopieren", "Copy FCM Token", "העתק אסימון", "Copier token", "Копировать токен"), maxLines = 1)
                                            }
                                        }
                                        OutlinedButton(
                                            onClick = onSendTestGiftAlert,
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("test_personal_gift_alert_btn")
                                        ) {
                                            Text(
                                                PortalText.tr(language, "Тест подарунка 🎁", "Test-Geschenk 🎁", "Test Gift Alert 🎁", "בדיקת מתנה 🎁", "Test Cadeau 🎁", "Тест подарка 🎁"),
                                                maxLines = 1
                                            )
                                        }
                                    }
                                    if (localUser?.postalAddress?.isNotBlank() == true) {
                                        Text(
                                            text = "📦 ${localUser.postalAddress}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldSecondary
                                        )
                                    }
                                }
                            }
                        }

                        item(key = "personalized_header") {
                            Text(
                                text = PortalText.tr(
                                    language,
                                    uk = "🎁 Ваші персональні подарункові сповіщення",
                                    de = "🎁 Persönliche Geschenk-Infos",
                                    en = "🎁 Personalized Gift & Giveaway Alerts",
                                    he = "🎁 התראות מתנה אישיות",
                                    fr = "🎁 Alertes cadeaux personnalisées",
                                    ru = "🎁 Ваши персональные уведомления о подарках"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        when (personalizedAlertsState) {
                            CloudStreamState.Loading, null -> {
                                item(key = "p_loading") {
                                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                                }
                            }
                            is CloudStreamState.Error -> {
                                item(key = "p_err") {
                                    Text(
                                        text = personalizedAlertsState.message,
                                        color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                            is CloudStreamState.Success -> {
                                if (personalizedAlertsState.data.isEmpty()) {
                                    item(key = "p_empty") {
                                        Text(
                                            text = PortalText.tr(
                                                language,
                                                uk = "Персональних подарункових сповіщень поки немає.",
                                                de = "Noch keine persönlichen Hinweise.",
                                                en = "No personalized gift alerts yet.",
                                                he = "עדיין אין התראות מתנה אישיות.",
                                                fr = "Aucune alerte cadeau pour le moment.",
                                                ru = "Персональных уведомлений о подарках пока нет."
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                } else {
                                    items(personalizedAlertsState.data, key = { "p_${it.id}" }) { alert ->
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (alert.acknowledged) {
                                                MaterialTheme.colorScheme.surface
                                            } else {
                                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                            },
                                            border = BorderStroke(
                                                1.dp,
                                                if (alert.acknowledged) MaterialTheme.colorScheme.outline else CoralPrimary
                                            ),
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
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = CoralPrimary, modifier = Modifier.size(18.dp))
                                                        Text(alert.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                                    }
                                                    IconButton(
                                                        onClick = { onDeletePersonalizedAlert(alert.id) },
                                                        modifier = Modifier.minimumInteractiveComponentSize()
                                                    ) {
                                                        Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.cd_delete_item), tint = MaterialTheme.colorScheme.error)
                                                    }
                                                }
                                                Text(alert.body, style = MaterialTheme.typography.bodySmall)
                                                if (alert.giftTag.isNotBlank() || alert.promoCode.isNotBlank()) {
                                                    Text(
                                                        text = listOfNotNull(
                                                            alert.giftTag.takeIf { it.isNotBlank() },
                                                            alert.promoCode.takeIf { it.isNotBlank() }?.let { "Promo: $it" }
                                                        ).joinToString(" • "),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = EmeraldSecondary,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                                if (!alert.acknowledged) {
                                                    OutlinedButton(
                                                        onClick = { onAcknowledgeAlert(alert.id) },
                                                        shape = RoundedCornerShape(10.dp)
                                                    ) {
                                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text(PortalText.tr(language, "Позначити прочитаним", "Gelesen", "Mark Read", "סמן כנקרא", "Marquer lu", "Отметить прочитанным"))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item(key = "broadcast_header") {
                            Text(
                                text = PortalText.tr(
                                    language,
                                    uk = "📢 Стрічка сповіщень сайту та оновлень",
                                    de = "📢 Website- & Update-Meldungen",
                                    en = "📢 Live Site Content & Update Alerts",
                                    he = "📢 התראות תוכן ועדכוני אתר",
                                    fr = "📢 Alertes nouveautés & mises à jour",
                                    ru = "📢 Лента уведомлений сайта и обновлений"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        when (siteBroadcastsState) {
                            CloudStreamState.Loading, null -> {
                                item(key = "b_loading") {
                                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                                }
                            }
                            is CloudStreamState.Error -> {
                                item(key = "b_err") {
                                    Text(
                                        text = siteBroadcastsState.message,
                                        color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                            is CloudStreamState.Success -> {
                                if (siteBroadcastsState.data.isEmpty()) {
                                    item(key = "b_empty") {
                                        Text(
                                            text = PortalText.tr(
                                                language,
                                                uk = "Поки немає загальних сповіщень з сайту.",
                                                de = "Noch keine Broadcast-Meldungen.",
                                                en = "No site broadcast alerts published yet.",
                                                he = "אין התראות שידור עדיין.",
                                                fr = "Aucune alerte publiée pour l'instant.",
                                                ru = "Общих уведомлений с сайта пока нет."
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                } else {
                                    items(siteBroadcastsState.data, key = { "b_${it.id}" }) { alert ->
                                        val cat = CloudAlertCategory.fromWire(alert.category)
                                        val icon = when (cat) {
                                            CloudAlertCategory.NEW_CONTENT -> Icons.Rounded.Campaign
                                            CloudAlertCategory.SITE_UPDATE -> Icons.Rounded.SystemUpdate
                                            CloudAlertCategory.GIFT_INFO -> Icons.Rounded.CardGiftcard
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable(enabled = alert.dealId > 0L) {
                                                    onOpenDealId(alert.dealId)
                                                    onDismiss()
                                                }
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Icon(icon, contentDescription = null, tint = EmeraldSecondary, modifier = Modifier.size(18.dp))
                                                    Text(alert.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                                }
                                                Text(alert.body, style = MaterialTheme.typography.bodySmall)
                                                if (alert.promoCode.isNotBlank()) {
                                                    Text(
                                                        text = "Promo: ${alert.promoCode}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = CoralPrimary,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopicToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f)
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
