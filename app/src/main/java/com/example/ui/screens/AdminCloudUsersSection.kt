package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AccountAccessStatus
import com.example.data.model.AccountModerationHelper
import com.example.data.model.AuthProviderType
import com.example.data.model.PortalLanguage
import com.example.firebase.CloudPortalUser
import com.example.ui.PortalText
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun formatCloudTs(millis: Long): String {
    if (millis <= 0L) return "—"
    return runCatching {
        SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(millis))
    }.getOrDefault("—")
}

@Composable
fun AdminCloudUsersHeaderCard(
    cloudCount: Int,
    isLoading: Boolean,
    googleEmail: String = "",
    cloudError: String? = null,
    onRefresh: () -> Unit,
    onSignInGoogleAdmin: () -> Unit = {}
) {
    val isAdminGoogle = googleEmail.equals("waveyaro@gmail.com", ignoreCase = true)
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isAdminGoogle && cloudError.isNullOrBlank()) {
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
        } else {
            AmberGold.copy(alpha = 0.14f)
        },
        border = BorderStroke(
            1.dp,
            if (isAdminGoogle && cloudError.isNullOrBlank()) {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
            } else {
                AmberGold.copy(alpha = 0.55f)
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Cloud,
                        contentDescription = null,
                        tint = if (isAdminGoogle) EmeraldSecondary else CoralPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Хмарна база користувачів (Web + Android): $cloudCount",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isAdminGoogle) {
                                "✓ Підключено: $googleEmail"
                            } else if (googleEmail.isNotBlank()) {
                                "Зараз Google: $googleEmail (потрібен waveyaro@gmail.com)"
                            } else {
                                "Немає входу Google (потрібен waveyaro@gmail.com)"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isAdminGoogle) EmeraldSecondary else MaterialTheme.colorScheme.error
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(
                    onClick = onRefresh,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("admin_cloud_users_refresh_btn")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isLoading) "..." else "Оновити")
                }
            }

            if (!cloudError.isNullOrBlank()) {
                Text(
                    text = "⚠ $cloudError",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            if (!isAdminGoogle) {
                Text(
                    text = "Щоб побачити ВСІХ користувачів із сайту та всіх смартфонів (з IP, пристроєм і баном по IP/посиланнях), натисніть нижче та оберіть waveyaro@gmail.com.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = onSignInGoogleAdmin,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("admin_cloud_users_google_signin_btn")
                ) {
                    Text(
                        text = if (googleEmail.isBlank()) {
                            "G  Увійти Google (waveyaro@gmail.com)"
                        } else {
                            "G  Змінити Google на waveyaro@gmail.com"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun AdminCloudUserCard(
    user: CloudPortalUser,
    language: PortalLanguage,
    onPreview: () -> Unit,
    onAllowLogin: () -> Unit,
    onOpenBanDialog: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val now = System.currentTimeMillis()
    val status = AccountModerationHelper.resolveStatus(
        isActive = user.isActive,
        banUntilMillis = user.banUntilMillis.takeIf { it > 0L },
        nowMillis = now
    )
    val regProvider = AuthProviderType.fromCode(user.authProvider)
    val loginProvider = AuthProviderType.fromCode(user.lastLoginMethod.ifBlank { user.authProvider })
    val platformBadge = when (user.platform.uppercase()) {
        "ANDROID" -> "📱 Android"
        "WEB" -> "💻 Web"
        else -> "☁️"
    }
    val ipDisplay = user.lastIp.ifBlank { user.registrationIp }

    Surface(
        onClick = onPreview,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            when (status) {
                AccountAccessStatus.ACTIVE -> MaterialTheme.colorScheme.outline
                AccountAccessStatus.TEMP_BANNED -> AmberGold
                AccountAccessStatus.PERMANENTLY_BLOCKED -> MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_cloud_user_card_${user.docId}")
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
                        text = "${user.fullName} (🪙 ${user.bonusPoints})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    val contact = listOfNotNull(
                        user.email.takeIf { it.isNotBlank() },
                        user.phone.takeIf { it.isNotBlank() },
                        user.region.takeIf { it.isNotBlank() }
                    ).joinToString(" • ")
                    if (contact.isNotBlank()) {
                        Text(
                            text = contact,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = "Реєстр.: ${regProvider.badgeEmoji} ${regProvider.displayLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = platformBadge,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                if (status != AccountAccessStatus.ACTIVE && user.blockLinks) {
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = "🔗 Посилання заборонено",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Text(
                text = buildString {
                    append("Ост. вхід: ${loginProvider.badgeEmoji} ${loginProvider.displayLabel}")
                    if (user.lastLoginAtMillis > 0L) append(" (${formatCloudTs(user.lastLoginAtMillis)})")
                    if (ipDisplay.isNotBlank()) append("\nIP: $ipDisplay")
                    if (user.deviceLabel.isNotBlank()) append(" • ${user.deviceLabel}")
                    else if (user.deviceId.isNotBlank()) append(" • ID: ${user.deviceId.take(14)}")
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            AccountModerationBadgesRow(
                authProviderCode = user.authProvider,
                messengerHandle = "",
                isActive = user.isActive,
                banUntilMillis = user.banUntilMillis.takeIf { it > 0L },
                banReason = user.banReason,
                language = language
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onPreview,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, EmeraldSecondary.copy(alpha = 0.65f)),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp), tint = EmeraldSecondary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(adminPreviewLabel(language), color = EmeraldSecondary)
                }
                if (status != AccountAccessStatus.ACTIVE) {
                    Button(
                        onClick = onAllowLogin,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Дозволити", color = Color.White)
                    }
                }
                OutlinedButton(
                    onClick = onOpenBanDialog,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(16.dp), tint = CoralPrimary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Бан / Доступ")
                }
                OutlinedButton(
                    onClick = onEdit,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Ред.")
                }
                OutlinedButton(
                    onClick = onDelete,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Видалити", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
fun AdminCloudUserPreviewDialog(
    user: CloudPortalUser,
    onDismiss: () -> Unit
) {
    val regProvider = AuthProviderType.fromCode(user.authProvider)
    val loginProvider = AuthProviderType.fromCode(user.lastLoginMethod.ifBlank { user.authProvider })
    val rows = listOf(
        "Ім'я" to user.fullName,
        "Email" to user.email.ifBlank { "—" },
        "Телефон" to user.phone.ifBlank { "—" },
        "Регіон" to user.region,
        "Бонусні бали" to user.bonusPoints.toString(),
        "Титул" to user.hunterBadge.ifBlank { "—" },
        "Спосіб реєстрації" to "${regProvider.badgeEmoji} ${regProvider.displayLabel}",
        "Останній вхід" to "${loginProvider.badgeEmoji} ${loginProvider.displayLabel} (${formatCloudTs(user.lastLoginAtMillis)})",
        "Платформа" to user.platform,
        "IP реєстрації" to user.registrationIp.ifBlank { "—" },
        "Останній IP" to user.lastIp.ifBlank { "—" },
        "Пристрій" to user.deviceLabel.ifBlank { "—" },
        "Device ID" to user.deviceId.ifBlank { "—" },
        "Блок пристрою / IP / посилань" to "${if (user.blockDevice) "Пристрій ✓" else "Пристрій —"} / ${if (user.blockIp) "IP ✓" else "IP —"} / ${if (user.blockLinks) "Посилання ✓" else "Посилання —"}",
        "Причина блокування" to user.banReason.ifBlank { "—" },
        "Дата реєстрації" to formatCloudTs(user.createdAtMillis)
    )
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
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = user.fullName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold
                )
                AdminPreviewMetaCard(rows)
                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Закрити")
                }
            }
        }
    }
}

@Composable
fun AdminCloudUserEditorDialog(
    initial: CloudPortalUser,
    onDismiss: () -> Unit,
    onSave: (CloudPortalUser) -> Unit
) {
    var fullName by remember { mutableStateOf(initial.fullName) }
    var email by remember { mutableStateOf(initial.email) }
    var phone by remember { mutableStateOf(initial.phone) }
    var region by remember { mutableStateOf(initial.region) }
    var points by remember { mutableStateOf(initial.bonusPoints.toString()) }
    var badge by remember { mutableStateOf(initial.hunterBadge) }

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
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Редагувати користувача (хмара)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
                OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Ім'я") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Телефон") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = region, onValueChange = { region = it }, label = { Text("Регіон") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(
                        value = points,
                        onValueChange = { points = it.filter { ch -> ch.isDigit() }.take(7) },
                        label = { Text("Бали") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(value = badge, onValueChange = { badge = it }, label = { Text("Титул") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Скасувати") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onSave(
                                initial.copy(
                                    fullName = fullName.trim().ifBlank { initial.fullName },
                                    email = email.trim().lowercase(),
                                    phone = phone.trim(),
                                    region = region.trim().ifBlank { "UA" },
                                    bonusPoints = points.toIntOrNull() ?: initial.bonusPoints,
                                    hunterBadge = badge.trim()
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary)
                    ) {
                        Text("Зберегти", color = Color.White)
                    }
                }
            }
        }
    }
}
