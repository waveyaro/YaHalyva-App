package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.PortalLanguage
import com.example.fcm.CloudAlertCategory
import com.example.ui.PortalText
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary

@Composable
fun AdminFcmDispatchCard(
    language: PortalLanguage,
    isGoogleSignedIn: Boolean,
    googleEmail: String,
    fcmToken: String,
    onSignedIn: () -> Unit,
    onBroadcastAlert: (CloudAlertCategory, String, String, String) -> Unit,
    onSendPersonalGiftAlert: (String, String, String) -> Unit,
    onOpenAlertsCenter: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf(CloudAlertCategory.NEW_CONTENT) }
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var promoCode by remember { mutableStateOf("") }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = CoralPrimary
                    )
                    Text(
                        text = PortalText.tr(
                            language,
                            uk = "FCM Push-сповіщення в реальному часі",
                            de = "FCM Echtzeit-Benachrichtigungen",
                            en = "FCM Real-Time Alerts Dispatch",
                            he = "שליחת התראות FCM בזמן אמת",
                            fr = "Alertes FCM en temps réel",
                            ru = "FCM Push-уведомления в реальном времени"
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                OutlinedButton(
                    onClick = onOpenAlertsCenter,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        PortalText.tr(language, "Стрічка", "Feed", "Alerts", "התראות", "Alertes", "Лента"),
                        maxLines = 1
                    )
                }
            }

            if (!isGoogleSignedIn) {
                GoogleSignInAlertsCard(
                    language = language,
                    onSignedIn = onSignedIn,
                    onShowMessage = onShowMessage
                )
            } else {
                Text(
                    text = "✅ $googleEmail • FCM: ${fcmToken.take(16).ifBlank { "syncing..." }}",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldSecondary
                )

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == CloudAlertCategory.NEW_CONTENT,
                        onClick = { selectedCategory = CloudAlertCategory.NEW_CONTENT },
                        label = {
                            Text(PortalText.tr(language, "🔥 Новий контент", "🔥 Neuer Inhalt", "🔥 New Content", "🔥 תוכן חדש", "🔥 Nouveautés", "🔥 Новый контент"))
                        }
                    )
                    FilterChip(
                        selected = selectedCategory == CloudAlertCategory.SITE_UPDATE,
                        onClick = { selectedCategory = CloudAlertCategory.SITE_UPDATE },
                        label = {
                            Text(PortalText.tr(language, "🔄 Оновлення", "🔄 Update", "🔄 Site Update", "🔄 עדכון", "🔄 Mise à jour", "🔄 Обновление"))
                        }
                    )
                    FilterChip(
                        selected = selectedCategory == CloudAlertCategory.GIFT_INFO,
                        onClick = { selectedCategory = CloudAlertCategory.GIFT_INFO },
                        label = {
                            Text(PortalText.tr(language, "🎁 Подарунок", "🎁 Geschenk", "🎁 Gift Info", "🎁 מתנה", "🎁 Cadeau", "🎁 Подарок"))
                        }
                    )
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(PortalText.tr(language, "Заголовок сповіщення *", "Titel *", "Alert Title *", "כותרת התראה *", "Titre *", "Заголовок уведомления *")) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_fcm_title_input")
                )

                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text(PortalText.tr(language, "Текст сповіщення *", "Nachricht *", "Alert Message *", "תוכן ההודעה *", "Message *", "Текст уведомления *")) },
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_fcm_body_input")
                )

                OutlinedTextField(
                    value = promoCode,
                    onValueChange = { promoCode = it },
                    label = { Text(PortalText.tr(language, "Промокод або подарунок (опц.)", "Promo-Code (optional)", "Promo / Gift Tag (optional)", "קוד הטבה (רשות)", "Code promo (opt.)", "Промокод / Подарок (опц.)")) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (title.isBlank() || body.isBlank()) {
                                onShowMessage(
                                    PortalText.tr(language, "Вкажіть заголовок і текст.", "Titel und Text eingeben.", "Enter alert title and message.", "הזן כותרת והודעה.", "Saisissez titre et message.", "Укажите заголовок и текст.")
                                )
                                return@Button
                            }
                            if (selectedCategory == CloudAlertCategory.GIFT_INFO) {
                                onSendPersonalGiftAlert(title, body, promoCode)
                            } else {
                                onBroadcastAlert(selectedCategory, title, body, promoCode)
                            }
                            title = ""
                            body = ""
                            promoCode = ""
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_fcm_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Send,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (selectedCategory == CloudAlertCategory.GIFT_INFO) {
                                PortalText.tr(language, "Надіслати подарунковий алерт", "Geschenk-Alert senden", "Send Personalized Gift Alert", "שלח התראת מתנה", "Envoyer alerte cadeau", "Отправить подарок-алерт")
                            } else {
                                PortalText.tr(language, "Опублікувати алерт всім", "An alle senden", "Publish Real-Time Alert", "פרסם התראה בזמן אמת", "Publier l'alerte", "Опубликовать алерт всем")
                            },
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    }
}
