package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Feedback
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.LOCAL_FEEDBACK_ID_PREFIX
import com.example.data.model.PortalLanguage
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
import com.example.ui.screens.feedbackStatusColor
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun AdminFeedbackReviewTab(
    language: PortalLanguage,
    isGoogleSignedIn: Boolean,
    googleEmail: String,
    adminFeedbackState: CloudStreamState<List<FeedbackEntry>>?,
    onReviewFeedback: (feedbackId: String, status: FeedbackStatus, adminNote: String) -> Unit,
    onDeleteFeedback: (feedbackId: String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
    localAdminFeedback: List<FeedbackEntry> = emptyList()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { safeCreateCredentialManager(context) }
    val isFirebaseReady = remember(context) { isFirebaseAuthConfigured(context) }

    var typeFilter by remember { mutableStateOf<FeedbackType?>(null) }
    var statusFilter by remember { mutableStateOf<FeedbackStatus?>(null) }
    var reviewingEntry by remember { mutableStateOf<FeedbackEntry?>(null) }
    var deletingEntry by remember { mutableStateOf<FeedbackEntry?>(null) }
    var isSigningIn by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
    ) {
        if (!isGoogleSignedIn) {
            item(key = "admin_feedback_google_gate") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, EmeraldSecondary.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Feedback, contentDescription = null, tint = EmeraldSecondary)
                            Text(
                                text = PortalText.tr(
                                    language,
                                    uk = "Увійдіть через Google-акаунт адміністратора",
                                    de = "Mit Admin-Google-Konto anmelden",
                                    en = "Sign in with Admin Google Account",
                                    he = "התחברו עם חשבון Google של מנהל",
                                    fr = "Connexion Google administrateur",
                                    ru = "Войдите через Google-аккаунт администратора"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                            Text(
                                text = if (isFirebaseReady) {
                                    PortalText.tr(
                                        language,
                                        uk = "Звернення від користувачів Email/телефон уже показані нижче. Щоб бачити також хмарні відгуки з Firestore, увійдіть через Google (waveyaro@gmail.com).",
                                        de = "Lokales E-Mail/Telefon-Feedback sehen Sie unten. Melden Sie sich mit Google an, um auch Cloud-Feedback zu prüfen.",
                                        en = "Email/Phone feedback from this device is shown below. Sign in with Google to also view cloud Firestore entries.",
                                        he = "משוב מאימייל/טלפון מוצג למטה. התחברו עם Google כדי לצפות גם בפניות מהענן.",
                                        fr = "Les retours e-mail/téléphone s'affichent ci-dessous. Connectez-vous avec Google pour voir aussi le cloud.",
                                        ru = "Отзывы пользователей по Email/телефону уже показаны ниже. Чтобы видеть также облачные отзывы из Firestore, войдите через Google."
                                    )
                                } else {
                                    PortalText.tr(
                                        language,
                                        uk = "У цій збірці APK хмарна синхронізація Firebase вимкнена (відсутній файл налаштування). Локальні відгуки від користувачів Email/телефон відображаються нижче.",
                                        de = "Firebase Cloud ist in diesem Build nicht aktiv. Lokales E-Mail/Telefon-Feedback wird unten angezeigt.",
                                        en = "Firebase cloud sync is not configured in this APK build. Email/Phone feedback on this device appears below.",
                                        he = "סנכרון הענן של Firebase אינו זמין בגרסה זו. משוב מקומי מאימייל/טלפון מוצג למטה.",
                                        fr = "Firebase Cloud n'est pas configuré dans cet APK. Les retours locaux s'affichent ci-dessous.",
                                        ru = "В этой сборке APK облако Firebase не подключено (нет файла настройки). Отзывы пользователей по Email/телефону показаны ниже."
                                    )
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (isFirebaseReady) {
                                Button(
                                    onClick = {
                                        isSigningIn = true
                                        onGoogleSignInClicked(
                                            context = context,
                                            credentialManager = credentialManager,
                                            onAuthSuccess = { isSigningIn = false },
                                            onAuthError = { err ->
                                                isSigningIn = false
                                                onShowMessage(err)
                                            },
                                            scope = scope,
                                            onAuthCancelled = { isSigningIn = false }
                                        )
                                    },
                                    enabled = !isSigningIn,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("admin_feedback_google_signin")
                                ) {
                                    if (isSigningIn) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            color = MaterialTheme.colorScheme.onSecondary,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Text(
                                            PortalText.tr(language, "Увійти через Google", "Mit Google anmelden", "Sign in with Google", "התחבר עם Google", "Se connecter avec Google", "Войти через Google"),
                                            color = MaterialTheme.colorScheme.onSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "admin_feedback_header") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, EmeraldSecondary.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = EmeraldSecondary)
                            Text(
                                text = if (isGoogleSignedIn) {
                                    "Cloud + Email/Тел • $googleEmail"
                                } else {
                                    PortalText.tr(
                                        language,
                                        uk = "Відгуки користувачів (Email / телефон) • ${localAdminFeedback.size}",
                                        de = "Nutzer-Feedback (E-Mail / Telefon) • ${localAdminFeedback.size}",
                                        en = "User Feedback (Email / Phone) • ${localAdminFeedback.size}",
                                        he = "משוב משתמשים (אימייל / טלפון) • ${localAdminFeedback.size}",
                                        fr = "Retours utilisateurs (E-mail / téléphone) • ${localAdminFeedback.size}",
                                        ru = "Отзывы пользователей (Email / телефон) • ${localAdminFeedback.size}"
                                    )
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldSecondary
                            )
                        }

                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = typeFilter == null,
                                onClick = { typeFilter = null },
                                label = { Text(PortalText.tr(language, "Усі типи", "Alle Typen", "All Types", "הכל", "Tous", "Все типы")) }
                            )
                            FeedbackType.entries.forEach { t ->
                                FilterChip(
                                    selected = typeFilter == t,
                                    onClick = { typeFilter = t },
                                    label = { Text(t.shortBadge(language)) }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = statusFilter == null,
                                onClick = { statusFilter = null },
                                label = { Text(PortalText.tr(language, "Усі статуси", "Alle Status", "All Statuses", "כל הסטטוסים", "Tous statuts", "Все статусы")) }
                            )
                            FeedbackStatus.entries.forEach { s ->
                                FilterChip(
                                    selected = statusFilter == s,
                                    onClick = { statusFilter = s },
                                    label = { Text(s.label(language)) }
                                )
                            }
                        }
                    }
                }
            }

            if (isGoogleSignedIn && (adminFeedbackState == null || adminFeedbackState is CloudStreamState.Loading)) {
                item(key = "admin_feedback_loading") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                        Text(
                            PortalText.tr(
                                language,
                                uk = "Завантаження хмарних відгуків...",
                                de = "Lade Cloud-Feedback...",
                                en = "Loading cloud feedback queue...",
                                he = "טוען משוב מהענן...",
                                fr = "Chargement des retours cloud...",
                                ru = "Загрузка облачных отзывов..."
                            )
                        )
                    }
                }
            } else if (isGoogleSignedIn && adminFeedbackState is CloudStreamState.Error) {
                item(key = "admin_feedback_error") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = adminFeedbackState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            if (isFirebaseReady) {
                                OutlinedButton(
                                    onClick = {
                                        onGoogleSignInClicked(
                                            context = context,
                                            credentialManager = credentialManager,
                                            onAuthSuccess = {},
                                            onAuthError = onShowMessage,
                                            scope = scope
                                        )
                                    },
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        PortalText.tr(
                                            language,
                                            uk = "Змінити Google-акаунт",
                                            de = "Google-Konto wechseln",
                                            en = "Switch Google Admin Account",
                                            he = "החלף חשבון Google",
                                            fr = "Changer de compte Google",
                                            ru = "Сменить Google-аккаунт"
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            val cloudItems = if (isGoogleSignedIn && adminFeedbackState is CloudStreamState.Success) {
                adminFeedbackState.data
            } else {
                emptyList()
            }
            val merged = (cloudItems + localAdminFeedback)
                .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
            val filtered = merged.filter { item ->
                (typeFilter == null || item.type == typeFilter?.wireValue) &&
                    (statusFilter == null || item.status == statusFilter?.wireValue)
            }
            if (filtered.isEmpty() && !(isGoogleSignedIn && (adminFeedbackState == null || adminFeedbackState is CloudStreamState.Loading))) {
                item(key = "admin_feedback_empty") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = PortalText.tr(
                                language,
                                uk = "Немає звернень за обраними фільтрами.",
                                de = "Keine Feedback-Einträge gefunden.",
                                en = "No feedback entries match the selected filters.",
                                he = "אין פניות התואמות לסינון.",
                                fr = "Aucun retour pour ces filtres.",
                                ru = "Нет обращений по выбранным фильтрам."
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(filtered, key = { it.id }) { entry ->
                    AdminFeedbackCard(
                        entry = entry,
                        language = language,
                        onReview = { reviewingEntry = entry },
                        onDelete = { deletingEntry = entry }
                    )
                }
            }

        item(key = "admin_feedback_footer") {
            YarovoyStudioFooter(language = language)
        }
    }

    reviewingEntry?.let { entry ->
        AdminFeedbackReviewDialog(
            entry = entry,
            language = language,
            onDismiss = { reviewingEntry = null },
            onSave = { newStatus, note ->
                onReviewFeedback(entry.id, newStatus, note)
                reviewingEntry = null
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
                        uk = "Видалити відгук?",
                        de = "Feedback löschen?",
                        en = "Delete Feedback Entry?",
                        he = "למחוק משוב?",
                        fr = "Supprimer ce retour ?",
                        ru = "Удалить отзыв?"
                    )
                )
            },
            text = { Text("${entry.authorName}: ${entry.title}") },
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
private fun AdminFeedbackCard(
    entry: FeedbackEntry,
    language: PortalLanguage,
    onReview: () -> Unit,
    onDelete: () -> Unit
) {
    val type = FeedbackType.fromWire(entry.type)
    val category = FeedbackCategory.fromWire(entry.category)
    val status = FeedbackStatus.fromWire(entry.status)
    val statusColor = feedbackStatusColor(status)
    val dateFormat = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()) }

    Surface(
        onClick = onReview,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_feedback_card_${entry.id}")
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
                    Icon(
                        imageVector = if (type == FeedbackType.ISSUE) Icons.Rounded.BugReport else Icons.Rounded.Lightbulb,
                        contentDescription = null,
                        tint = if (type == FeedbackType.ISSUE) CoralPrimary else EmeraldSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "${type.shortBadge(language)} • ${category.label(language)}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = statusColor.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = status.label(language),
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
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

            Text(
                text = buildString {
                    append(entry.authorName)
                    if (entry.authorEmail.isNotBlank()) append(" (${entry.authorEmail})")
                    append(if (entry.id.startsWith(LOCAL_FEEDBACK_ID_PREFIX)) " • Email/Тел" else " • Cloud")
                    if (entry.appVersion.isNotBlank()) append(" • v${entry.appVersion}")
                    entry.createdAt?.toDate()?.let { append(" • ${dateFormat.format(it)}") }
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (entry.adminNote.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = AmberGold.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = entry.adminNote,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onReview,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("admin_review_feedback_${entry.id}")
                ) {
                    Icon(Icons.Rounded.RateReview, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        PortalText.tr(
                            language,
                            uk = "Розглянути / Відповісти",
                            de = "Prüfen / Antworten",
                            en = "Review & Respond",
                            he = "בדוק והשב",
                            fr = "Examiner / Répondre",
                            ru = "Рассмотреть / Ответить"
                        )
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("admin_delete_feedback_${entry.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = stringResource(R.string.cd_delete_item),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminFeedbackReviewDialog(
    entry: FeedbackEntry,
    language: PortalLanguage,
    onDismiss: () -> Unit,
    onSave: (FeedbackStatus, String) -> Unit
) {
    var selectedStatus by remember { mutableStateOf(FeedbackStatus.fromWire(entry.status)) }
    var noteInput by remember { mutableStateOf(entry.adminNote) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                PortalText.tr(
                    language,
                    uk = "Модерація звернення",
                    de = "Feedback-Prüfung",
                    en = "Review Feedback",
                    he = "בדיקת משוב",
                    fr = "Modération du retour",
                    ru = "Модерация обращения"
                )
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FeedbackStatus.entries.forEach { st ->
                        FilterChip(
                            selected = selectedStatus == st,
                            onClick = { selectedStatus = st },
                            label = { Text(st.label(language)) },
                            modifier = Modifier.testTag("admin_feedback_status_${st.wireValue.lowercase()}")
                        )
                    }
                }
                OutlinedTextField(
                    value = noteInput,
                    onValueChange = {
                        if (it.length <= FeedbackRepository.MAX_ADMIN_NOTE_LEN) {
                            noteInput = it
                        }
                    },
                    label = {
                        Text(
                            PortalText.tr(
                                language,
                                uk = "Коментар адміністратора (видимий автору)",
                                de = "Admin-Notiz (für Nutzer sichtbar)",
                                en = "Admin Note (visible to user)",
                                he = "הערת מנהל (גלויה למשתמש)",
                                fr = "Note admin (visible par l'auteur)",
                                ru = "Комментарий администратора (виден автору)"
                            )
                        )
                    },
                    supportingText = {
                        Text("${noteInput.trim().length}/${FeedbackRepository.MAX_ADMIN_NOTE_LEN}")
                    },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_feedback_note_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(selectedStatus, noteInput.trim()) },
                modifier = Modifier.testTag("admin_feedback_save_review")
            ) {
                Text(PortalText.tr(language, "Зберегти статус", "Status speichern", "Save Review", "שמור סטטוס", "Enregistrer", "Сохранить статус"))
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text(PortalText.tr(language, "Скасувати", "Abbrechen", "Cancel", "ביטול", "Annuler", "Отмена"))
            }
        }
    )
}
