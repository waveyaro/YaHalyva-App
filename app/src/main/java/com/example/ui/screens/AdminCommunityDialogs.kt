package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AccountAccessStatus
import com.example.data.model.AdvertiserEntity
import com.example.data.model.DealCategory
import com.example.data.model.GiveawayEntity
import com.example.data.model.GiveawayEntryEntity
import com.example.data.model.PortalLanguage
import com.example.data.model.SubmissionStatus
import com.example.data.model.UserAccountEntity
import com.example.data.model.UserSubmissionEntity
import com.example.firebase.CloudPortalUser
import com.example.ui.PortalText
import com.example.ui.components.YarovoyStudioFooter
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary

@Composable
fun AdminCommunityManagementTab(
    language: PortalLanguage,
    users: List<UserAccountEntity>,
    advertisers: List<AdvertiserEntity> = emptyList(),
    submissions: List<UserSubmissionEntity>,
    giveaways: List<GiveawayEntity>,
    giveawayEntries: List<GiveawayEntryEntity>,
    onSaveUser: (UserAccountEntity) -> Unit,
    onToggleUserActive: (UserAccountEntity, Boolean) -> Unit,
    onModerateUser: (Long, Boolean, Long?, String) -> Unit = { _, _, _, _ -> },
    onDeleteUser: (UserAccountEntity) -> Unit,
    onSaveAdvertiser: (AdvertiserEntity) -> Unit = {},
    onModerateAdvertiser: (Long, Boolean, Long?, String) -> Unit = { _, _, _, _ -> },
    onDeleteAdvertiser: (AdvertiserEntity) -> Unit = {},
    onApproveSubmission: (UserSubmissionEntity) -> Unit,
    onRejectSubmission: (UserSubmissionEntity) -> Unit,
    onToggleSubmissionEnabled: (UserSubmissionEntity, Boolean) -> Unit,
    onDeleteSubmission: (UserSubmissionEntity) -> Unit,
    onSaveGiveaway: (GiveawayEntity) -> Unit,
    onDeleteGiveaway: (GiveawayEntity) -> Unit,
    onDrawWinner: (Long) -> Unit,
    onShowMessage: (String) -> Unit,
    cloudUsers: List<CloudPortalUser> = emptyList(),
    cloudUsersLoading: Boolean = false,
    cloudUsersError: String? = null,
    googleEmail: String = "",
    onSignInGoogleAdmin: () -> Unit = {},
    onRefreshCloudUsers: () -> Unit = {},
    onSaveCloudUser: (CloudPortalUser) -> Unit = {},
    onModerateCloudUser: (CloudPortalUser, Boolean, Long?, String, Boolean, Boolean, Boolean) -> Unit = { _, _, _, _, _, _, _ -> },
    onDeleteCloudUser: (CloudPortalUser) -> Unit = {}
) {
    val clipboard = LocalClipboardManager.current
    var section by remember { mutableIntStateOf(0) } // 0 = Users, 1 = Advertisers, 2 = Submissions, 3 = Giveaways
    var userSearch by remember { mutableStateOf("") }
    var advertiserSearch by remember { mutableStateOf("") }

    var editingUser by remember { mutableStateOf<UserAccountEntity?>(null) }
    var moderatingUser by remember { mutableStateOf<UserAccountEntity?>(null) }
    var previewCloudUser by remember { mutableStateOf<CloudPortalUser?>(null) }
    var editingCloudUser by remember { mutableStateOf<CloudPortalUser?>(null) }
    var moderatingCloudUser by remember { mutableStateOf<CloudPortalUser?>(null) }
    var editingAdvertiser by remember { mutableStateOf<AdvertiserEntity?>(null) }
    var moderatingAdvertiser by remember { mutableStateOf<AdvertiserEntity?>(null) }
    var editingSubmission by remember { mutableStateOf<UserSubmissionEntity?>(null) }
    var editingGiveaway by remember { mutableStateOf<GiveawayEntity?>(null) }
    var showGiveawayDialog by remember { mutableStateOf(false) }
    var previewTarget by remember { mutableStateOf<AdminPreviewTarget?>(null) }

    val pendingSubsCount = submissions.count { it.status == SubmissionStatus.PENDING.name }
    val cloudEmails = remember(cloudUsers) { cloudUsers.mapNotNull { it.email.trim().lowercase().takeIf { e -> e.isNotBlank() } }.toSet() }
    val cloudPhones = remember(cloudUsers) { cloudUsers.mapNotNull { it.phone.filter(Char::isDigit).takeIf { p -> p.length >= 6 } }.toSet() }
    val unsyncedLocalUsers = remember(users, cloudEmails, cloudPhones) {
        users.filter { u ->
            val em = u.email.trim().lowercase()
            val ph = u.phone.filter(Char::isDigit)
            val matchEmail = em.isNotBlank() && em in cloudEmails
            val matchPhone = ph.length >= 6 && ph in cloudPhones
            !matchEmail && !matchPhone
        }
    }
    val filteredUsers = remember(unsyncedLocalUsers, userSearch) {
        val q = userSearch.trim()
        if (q.isBlank()) unsyncedLocalUsers else unsyncedLocalUsers.filter {
            it.fullName.contains(q, ignoreCase = true) ||
                it.email.contains(q, ignoreCase = true) ||
                it.phone.contains(q, ignoreCase = true) ||
                it.messengerHandle.contains(q, ignoreCase = true) ||
                it.authProvider.contains(q, ignoreCase = true) ||
                it.postalAddress.contains(q, ignoreCase = true) ||
                it.birthdayDayMonth.contains(q, ignoreCase = true)
        }
    }
    val filteredAdvertisers = remember(advertisers, advertiserSearch) {
        val q = advertiserSearch.trim()
        if (q.isBlank()) advertisers else advertisers.filter {
            it.companyName.contains(q, ignoreCase = true) ||
                it.email.contains(q, ignoreCase = true) ||
                it.phone.contains(q, ignoreCase = true) ||
                it.messengerHandle.contains(q, ignoreCase = true) ||
                it.authProvider.contains(q, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "community_sub_nav") {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val totalUniqueUsers = cloudUsers.size + unsyncedLocalUsers.size
                FilterChip(
                    selected = section == 0,
                    onClick = { section = 0 },
                    label = { Text("${PortalText.tr(language, "Користувачі", "Nutzer", "Users", "משתמשים", "Utilisateurs", "Пользователи")} ($totalUniqueUsers)") },
                    modifier = Modifier.testTag("admin_comm_tab_users")
                )
                FilterChip(
                    selected = section == 1,
                    onClick = { section = 1 },
                    label = { Text("${PortalText.tr(language, "Рекламодавці", "Werbekunden", "Advertisers", "מפרסמים", "Annonceurs", "Рекламодатели")} (${advertisers.size})") },
                    modifier = Modifier.testTag("admin_comm_tab_advertisers")
                )
                FilterChip(
                    selected = section == 2,
                    onClick = { section = 2 },
                    label = { Text("${PortalText.tr(language, "Заявки", "Beiträge", "Submissions", "הצעות", "Propositions", "Заявки")} ($pendingSubsCount)") },
                    modifier = Modifier.testTag("admin_comm_tab_submissions")
                )
                FilterChip(
                    selected = section == 3,
                    onClick = { section = 3 },
                    label = { Text("${PortalText.tr(language, "Розіграші поштою", "Gewinnspiele", "Giveaways", "הגרלות", "Concours", "Розыгрыши")} (${giveaways.size})") },
                    modifier = Modifier.testTag("admin_comm_tab_giveaways")
                )
            }
        }

        when (section) {
            0 -> {
                item(key = "users_search") {
                    OutlinedTextField(
                        value = userSearch,
                        onValueChange = { userSearch = it },
                        label = { Text(PortalText.tr(language, "Пошук користувача (ім'я, тел., соцмережа)", "Nutzer suchen", "Search users (name, phone, social)", "חיפוש משתמש", "Rechercher", "Поиск (имя, тел., соцсеть)")) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_user_search_input")
                    )
                }

                item(key = "cloud_users_header") {
                    AdminCloudUsersHeaderCard(
                        cloudCount = cloudUsers.size,
                        isLoading = cloudUsersLoading,
                        googleEmail = googleEmail,
                        cloudError = cloudUsersError,
                        onRefresh = onRefreshCloudUsers,
                        onSignInGoogleAdmin = onSignInGoogleAdmin
                    )
                }

                val filteredCloud = cloudUsers.filter {
                    val q = userSearch.trim()
                    if (q.isBlank()) true else {
                        it.fullName.contains(q, true) ||
                            it.email.contains(q, true) ||
                            it.phone.contains(q, true) ||
                            it.authProvider.contains(q, true) ||
                            it.lastLoginMethod.contains(q, true) ||
                            it.lastIp.contains(q, true) ||
                            it.registrationIp.contains(q, true) ||
                            it.deviceId.contains(q, true) ||
                            it.deviceLabel.contains(q, true) ||
                            it.platform.contains(q, true)
                    }
                }
                if (filteredCloud.isNotEmpty()) {
                    items(filteredCloud, key = { "adm_cloud_user_${it.docId}" }) { cu ->
                        AdminCloudUserCard(
                            user = cu,
                            language = language,
                            onPreview = { previewCloudUser = cu },
                            onAllowLogin = { onModerateCloudUser(cu, true, null, "", false, false, false) },
                            onOpenBanDialog = { moderatingCloudUser = cu },
                            onEdit = { editingCloudUser = cu },
                            onDelete = { onDeleteCloudUser(cu) }
                        )
                    }
                }

                if (filteredUsers.isEmpty() && filteredCloud.isEmpty()) {
                    item(key = "no_users") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = PortalText.tr(
                                    language,
                                    uk = "Зареєстрованих користувачів поки немає.",
                                    de = "Noch keine registrierten Nutzer.",
                                    en = "No registered users yet.",
                                    he = "אין משתמשים רשומים עדיין.",
                                    fr = "Aucun utilisateur inscrit pour le moment.",
                                    ru = "Зарегистрированных пользователей пока нет."
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(filteredUsers, key = { "adm_user_${it.id}" }) { user ->
                        Surface(
                            onClick = { previewTarget = AdminPreviewTarget.User(user) },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (user.isActive) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.error.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_user_card_${user.id}")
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
                                            text = "${user.fullName} (🪙 ${user.bonusPoints} • 🔥 ${user.checkInStreak}д)",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        val contact = listOfNotNull(
                                            user.phone.takeIf { it.isNotBlank() },
                                            user.email.takeIf { it.isNotBlank() }
                                        ).joinToString(" • ")
                                        Text(
                                            text = contact,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Switch(
                                        checked = user.isActive,
                                        onCheckedChange = { onToggleUserActive(user, it) },
                                        modifier = Modifier.testTag("admin_user_active_switch_${user.id}")
                                    )
                                }

                                if (user.birthdayDayMonth.isNotBlank() || user.birthYear.isNotBlank()) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.Cake, contentDescription = null, modifier = Modifier.size(16.dp), tint = CoralPrimary)
                                        Text(
                                            text = listOfNotNull(
                                                user.birthdayDayMonth.takeIf { it.isNotBlank() },
                                                user.birthYear.takeIf { it.isNotBlank() }
                                            ).joinToString("."),
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }

                                if (user.postalAddress.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Rounded.LocalShipping, contentDescription = null, modifier = Modifier.size(16.dp), tint = EmeraldSecondary)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = user.postalAddress,
                                                style = MaterialTheme.typography.bodySmall,
                                                modifier = Modifier.weight(1f)
                                            )
                                            IconButton(
                                                onClick = {
                                                    clipboard.setText(AnnotatedString("${user.fullName}, ${user.phone}, ${user.postalAddress}"))
                                                    onShowMessage(
                                                        PortalText.tr(language, "Адресу для відправки скопійовано", "Adresse kopiert", "Shipping address copied", "הכתובת הועתקה", "Adresse copiée", "Адрес доставки скопирован")
                                                    )
                                                },
                                                modifier = Modifier.minimumInteractiveComponentSize()
                                            ) {
                                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }

                                if (user.giftPreferences.isNotBlank()) {
                                    Text(
                                        text = "🎁 ${user.giftPreferences}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                AccountModerationBadgesRow(
                                    authProviderCode = user.authProvider,
                                    messengerHandle = user.messengerHandle,
                                    isActive = user.isActive,
                                    banUntilMillis = user.banUntilMillis,
                                    banReason = user.banReason,
                                    language = language
                                )

                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { previewTarget = AdminPreviewTarget.User(user) },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, EmeraldSecondary.copy(alpha = 0.65f)),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("admin_preview_user_${user.id}")
                                    ) {
                                        Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp), tint = EmeraldSecondary)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(adminPreviewLabel(language), color = EmeraldSecondary)
                                    }
                                    if (user.accessStatus() != AccountAccessStatus.ACTIVE) {
                                        Button(
                                            onClick = { onModerateUser(user.id, true, null, "") },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary),
                                            modifier = Modifier.testTag("admin_allow_user_${user.id}")
                                        ) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(PortalText.tr(language, "Дозволити вхід", "Freigeben", "Allow Login", "אפשר כניסה", "Autoriser", "Разрешить вход"), color = Color.White)
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = { moderatingUser = user },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.testTag("admin_ban_user_${user.id}")
                                    ) {
                                        Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(16.dp), tint = CoralPrimary)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(PortalText.tr(language, "Бан / Доступ", "Sperre / Zeit", "Ban / Access", "באן / גישה", "Ban / Accès", "Бан / Доступ"))
                                    }
                                    OutlinedButton(
                                        onClick = { editingUser = user },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.testTag("admin_edit_user_${user.id}")
                                    ) {
                                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(PortalText.tr(language, "Редагувати", "Bearbeiten", "Edit", "ערוך", "Modifier", "Редактировать"))
                                    }
                                    OutlinedButton(
                                        onClick = { onDeleteUser(user) },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.testTag("admin_delete_user_${user.id}")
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

            1 -> {
                item(key = "advertisers_search") {
                    OutlinedTextField(
                        value = advertiserSearch,
                        onValueChange = { advertiserSearch = it },
                        label = { Text(PortalText.tr(language, "Пошук рекламодавця (компанія, email, соцмережа)", "Werbekunde suchen", "Search advertisers (brand, email, social)", "חיפוש מפרסם", "Rechercher annonceur", "Поиск рекламодателя (бренд, email, соцсеть)")) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_advertiser_search_input")
                    )
                }

                if (filteredAdvertisers.isEmpty()) {
                    item(key = "no_advertisers") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = PortalText.tr(
                                    language,
                                    uk = "Зареєстрованих рекламодавців поки немає.",
                                    de = "Noch keine Werbekunden registriert.",
                                    en = "No registered advertisers yet.",
                                    he = "אין מפרסמים רשומים עדיין.",
                                    fr = "Aucun annonceur inscrit.",
                                    ru = "Зарегистрированных рекламодателей пока нет."
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(filteredAdvertisers, key = { "adm_adv_${it.id}" }) { adv ->
                        AdminAdvertiserCard(
                            advertiser = adv,
                            language = language,
                            onPreview = { previewTarget = AdminPreviewTarget.Advertiser(adv) },
                            onAllowLogin = { onModerateAdvertiser(adv.id, true, null, "") },
                            onOpenBanDialog = { moderatingAdvertiser = adv },
                            onEdit = { editingAdvertiser = adv },
                            onDelete = { onDeleteAdvertiser(adv) }
                        )
                    }
                }
            }

            2 -> {
                if (submissions.isEmpty()) {
                    item(key = "no_submissions") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = PortalText.tr(
                                    language,
                                    uk = "Заявок від користувачів на публікацію поки немає.",
                                    de = "Noch keine Nutzer-Beiträge eingereicht.",
                                    en = "No user submissions yet.",
                                    he = "אין הצעות ממשתמשים עדיין.",
                                    fr = "Aucune proposition utilisateur.",
                                    ru = "Заявок от пользователей на рассмотрение пока нет."
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(submissions, key = { "adm_sub_${it.id}" }) { sub ->
                        val status = SubmissionStatus.fromName(sub.status)
                        val badgeColor = when (status) {
                            SubmissionStatus.PENDING -> AmberGold
                            SubmissionStatus.APPROVED -> EmeraldSecondary
                            SubmissionStatus.REJECTED -> MaterialTheme.colorScheme.error
                        }

                        Surface(
                            onClick = { previewTarget = AdminPreviewTarget.Submission(sub) },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_sub_card_${sub.id}")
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
                                            text = sub.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${sub.authorName} (${sub.authorContact})",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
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

                                Text(sub.summary, style = MaterialTheme.typography.bodySmall)

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (sub.isEnabled) {
                                            PortalText.tr(language, "Увімкнено", "Aktiv", "Enabled", "פעיל", "Activé", "Включено")
                                        } else {
                                            PortalText.tr(language, "Вимкнено", "Deaktiviert", "Disabled", "כבוי", "Désactivé", "Отключено")
                                        },
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                    Switch(
                                        checked = sub.isEnabled,
                                        onCheckedChange = { onToggleSubmissionEnabled(sub, it) }
                                    )
                                }

                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { previewTarget = AdminPreviewTarget.Submission(sub) },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, EmeraldSecondary.copy(alpha = 0.65f)),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("admin_preview_sub_${sub.id}")
                                    ) {
                                        Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp), tint = EmeraldSecondary)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(adminPreviewLabel(language), color = EmeraldSecondary)
                                    }
                                    Button(
                                        onClick = { editingSubmission = sub },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary),
                                        modifier = Modifier.testTag("admin_review_sub_${sub.id}")
                                    ) {
                                        Icon(Icons.Rounded.Edit, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(PortalText.tr(language, "Перевірити / Редагувати", "Prüfen / Bearbeiten", "Review & Edit", "בדוק וערוך", "Vérifier", "Проверить / Редакт."), color = Color.White)
                                    }

                                    if (status == SubmissionStatus.PENDING) {
                                        OutlinedButton(
                                            onClick = { onRejectSubmission(sub) },
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.error)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(PortalText.tr(language, "Відхилити", "Ablehnen", "Reject", "דחה", "Refuser", "Отклонить"))
                                        }
                                    }

                                    OutlinedButton(
                                        onClick = { onDeleteSubmission(sub) },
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

            3 -> {
                item(key = "add_giveaway_btn") {
                    Button(
                        onClick = {
                            editingGiveaway = null
                            showGiveawayDialog = true
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_add_giveaway_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(PortalText.tr(language, "Створити розіграш подарунків", "Gewinnspiel erstellen", "Create New Giveaway", "צור הגרלה", "Créer un concours", "Создать розыгрыш подарков"), color = Color.White)
                    }
                }

                items(giveaways, key = { "adm_gw_${it.id}" }) { gw ->
                    val participants = giveawayEntries.filter { it.giveawayId == gw.id }
                    Surface(
                        onClick = { previewTarget = AdminPreviewTarget.Giveaway(gw, participants) },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_gw_card_${gw.id}")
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
                                Text(
                                    text = "${gw.emoji} ${gw.title}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                Switch(
                                    checked = gw.isActive,
                                    onCheckedChange = { onSaveGiveaway(gw.copy(isActive = it)) }
                                )
                            }
                            Text(gw.prizeDescription, style = MaterialTheme.typography.bodySmall)
                            Text(
                                text = "${PortalText.tr(language, "Учасників", "Teilnehmer", "Participants", "משתתפים", "Participants", "Участников")}: ${participants.size} • ${gw.drawDateLabel}",
                                style = MaterialTheme.typography.labelMedium,
                                color = CoralPrimary
                            )

                            if (gw.winnerName.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = "🏆 ${gw.winnerName}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = EmeraldSecondary
                                        )
                                        if (gw.winnerContactSummary.isNotBlank()) {
                                            Text(gw.winnerContactSummary, style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { previewTarget = AdminPreviewTarget.Giveaway(gw, participants) },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, EmeraldSecondary.copy(alpha = 0.65f)),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("admin_preview_gw_${gw.id}")
                                ) {
                                    Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp), tint = EmeraldSecondary)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(adminPreviewLabel(language), color = EmeraldSecondary)
                                }
                                Button(
                                    onClick = { onDrawWinner(gw.id) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary),
                                    modifier = Modifier.testTag("admin_draw_winner_${gw.id}")
                                ) {
                                    Icon(Icons.Rounded.Casino, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(PortalText.tr(language, "Обрати переможця", "Gewinner ziehen", "Draw Winner", "בחר זוכה", "Tirer au sort", "Выбрать победителя"), color = Color.White)
                                }
                                OutlinedButton(
                                    onClick = {
                                        editingGiveaway = gw
                                        showGiveawayDialog = true
                                    },
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(PortalText.tr(language, "Редагувати", "Bearbeiten", "Edit", "ערוך", "Modifier", "Редактировать"))
                                }
                                OutlinedButton(
                                    onClick = { onDeleteGiveaway(gw) },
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

        item(key = "community_admin_footer") {
            YarovoyStudioFooter(language = language)
        }
    }

    editingUser?.let { targetUser ->
        AdminUserEditorDialog(
            initialUser = targetUser,
            language = language,
            onDismiss = { editingUser = null },
            onSave = { updated ->
                onSaveUser(updated)
                editingUser = null
            }
        )
    }

    moderatingUser?.let { targetUser ->
        AdminAccountModerationDialog(
            accountName = targetUser.fullName,
            isCurrentlyActive = targetUser.isActive,
            currentBanUntilMillis = targetUser.banUntilMillis,
            currentBanReason = targetUser.banReason,
            language = language,
            onDismiss = { moderatingUser = null },
            onApply = { allowLogin, banUntil, reason ->
                onModerateUser(targetUser.id, allowLogin, banUntil, reason)
                moderatingUser = null
            }
        )
    }

    previewCloudUser?.let { cu ->
        AdminCloudUserPreviewDialog(
            user = cu,
            onDismiss = { previewCloudUser = null }
        )
    }

    editingCloudUser?.let { cu ->
        AdminCloudUserEditorDialog(
            initial = cu,
            onDismiss = { editingCloudUser = null },
            onSave = { updated ->
                onSaveCloudUser(updated)
                editingCloudUser = null
            }
        )
    }

    moderatingCloudUser?.let { cu ->
        AdminAccountModerationDialog(
            accountName = cu.fullName,
            isCurrentlyActive = cu.isActive,
            currentBanUntilMillis = cu.banUntilMillis.takeIf { it > 0L },
            currentBanReason = cu.banReason,
            language = language,
            onDismiss = { moderatingCloudUser = null },
            onApply = { allowLogin, banUntil, reason ->
                onModerateCloudUser(cu, allowLogin, banUntil, reason, allowLogin.not() || banUntil != null, allowLogin.not() || banUntil != null, allowLogin.not() || banUntil != null)
                moderatingCloudUser = null
            },
            showCloudScopeOptions = true,
            onApplyCloudScope = { allowLogin, banUntil, reason, blockDevice, blockIp, blockLinks ->
                onModerateCloudUser(cu, allowLogin, banUntil, reason, blockDevice, blockIp, blockLinks)
                moderatingCloudUser = null
            }
        )
    }

    editingAdvertiser?.let { targetAdv ->
        AdminAdvertiserEditorDialog(
            initial = targetAdv,
            language = language,
            onDismiss = { editingAdvertiser = null },
            onSave = { updated ->
                onSaveAdvertiser(updated)
                editingAdvertiser = null
            }
        )
    }

    moderatingAdvertiser?.let { targetAdv ->
        AdminAccountModerationDialog(
            accountName = targetAdv.companyName,
            isCurrentlyActive = targetAdv.isActive,
            currentBanUntilMillis = targetAdv.banUntilMillis,
            currentBanReason = targetAdv.banReason,
            language = language,
            onDismiss = { moderatingAdvertiser = null },
            onApply = { allowLogin, banUntil, reason ->
                onModerateAdvertiser(targetAdv.id, allowLogin, banUntil, reason)
                moderatingAdvertiser = null
            }
        )
    }

    editingSubmission?.let { targetSub ->
        AdminSubmissionEditorDialog(
            initial = targetSub,
            language = language,
            onDismiss = { editingSubmission = null },
            onApprovePublish = { edited ->
                onApproveSubmission(edited)
                editingSubmission = null
            }
        )
    }

    if (showGiveawayDialog) {
        AdminGiveawayEditorDialog(
            initial = editingGiveaway,
            language = language,
            onDismiss = { showGiveawayDialog = false },
            onSave = { gw ->
                onSaveGiveaway(gw)
                showGiveawayDialog = false
            }
        )
    }

    previewTarget?.let { target ->
        val (primaryLabel, primaryAction) = when (target) {
            is AdminPreviewTarget.User -> if (target.item.accessStatus() != AccountAccessStatus.ACTIVE) {
                PortalText.tr(language, "Дозволити вхід", "Freigeben", "Allow Login", "אפשר כניסה", "Autoriser", "Разрешить вход") to {
                    onModerateUser(target.item.id, true, null, "")
                    previewTarget = null
                }
            } else {
                null to null
            }
            is AdminPreviewTarget.Advertiser -> if (target.item.accessStatus() != AccountAccessStatus.ACTIVE) {
                PortalText.tr(language, "Дозволити вхід", "Freigeben", "Allow Login", "אפשר כניסה", "Autoriser", "Разрешить вход") to {
                    onModerateAdvertiser(target.item.id, true, null, "")
                    previewTarget = null
                }
            } else {
                null to null
            }
            is AdminPreviewTarget.Submission -> if (SubmissionStatus.fromName(target.item.status) == SubmissionStatus.PENDING) {
                PortalText.tr(language, "Схвалити", "Freigeben", "Approve", "אשר", "Approuver", "Одобрить") to {
                    onApproveSubmission(target.item)
                    previewTarget = null
                }
            } else {
                null to null
            }
            is AdminPreviewTarget.Giveaway -> if (target.entries.isNotEmpty()) {
                PortalText.tr(language, "Обрати переможця", "Gewinner ziehen", "Draw Winner", "בחר זוכה", "Tirer au sort", "Выбрать победителя") to {
                    onDrawWinner(target.item.id)
                    previewTarget = null
                }
            } else {
                null to null
            }
            else -> null to null
        }

        AdminItemPreviewDialog(
            target = target,
            language = language,
            onDismiss = { previewTarget = null },
            onEdit = {
                previewTarget = null
                when (target) {
                    is AdminPreviewTarget.User -> editingUser = target.item
                    is AdminPreviewTarget.Advertiser -> editingAdvertiser = target.item
                    is AdminPreviewTarget.Submission -> editingSubmission = target.item
                    is AdminPreviewTarget.Giveaway -> {
                        editingGiveaway = target.item
                        showGiveawayDialog = true
                    }
                    else -> Unit
                }
            },
            primaryActionLabel = primaryLabel,
            onPrimaryAction = primaryAction,
            onShowMessage = onShowMessage
        )
    }
}

@Composable
private fun AdminUserEditorDialog(
    initialUser: UserAccountEntity,
    language: PortalLanguage,
    onDismiss: () -> Unit,
    onSave: (UserAccountEntity) -> Unit
) {
    var fullName by remember { mutableStateOf(initialUser.fullName) }
    var email by remember { mutableStateOf(initialUser.email) }
    var phone by remember { mutableStateOf(initialUser.phone) }
    var messengerHandle by remember { mutableStateOf(initialUser.messengerHandle) }
    var birthdayDayMonth by remember { mutableStateOf(initialUser.birthdayDayMonth) }
    var birthYear by remember { mutableStateOf(initialUser.birthYear) }
    var postalAddress by remember { mutableStateOf(initialUser.postalAddress) }
    var giftPreferences by remember { mutableStateOf(initialUser.giftPreferences) }
    var bonusPoints by remember { mutableStateOf(initialUser.bonusPoints.toString()) }
    var banReason by remember { mutableStateOf(initialUser.banReason) }
    var isActive by remember { mutableStateOf(initialUser.isActive) }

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
                    text = PortalText.tr(language, "Редагувати користувача", "Nutzer bearbeiten", "Edit User Account", "עריכת משתמש", "Modifier l'utilisateur", "Редактировать пользователя"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold
                )
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text(PortalText.tr(language, "Ім'я", "Name", "Name", "שם", "Nom", "Имя")) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text(PortalText.tr(language, "Телефон", "Telefon", "Phone", "טלפון", "Téléphone", "Телефон")) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = messengerHandle,
                    onValueChange = { messengerHandle = it },
                    label = { Text(PortalText.tr(language, "Месенджер / @нік", "Messenger / @Handle", "Messenger / @handle", "כינוי מסנג'ר", "Messagerie", "Мессенджер / @ник")) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = birthdayDayMonth,
                        onValueChange = { birthdayDayMonth = it },
                        label = { Text(PortalText.tr(language, "ДН (ДД.ММ)", "Geburtstag", "Birthday", "יום הולדת", "Anniv.", "День рожд.")) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = birthYear,
                        onValueChange = { birthYear = it.filter { ch -> ch.isDigit() }.take(4) },
                        label = { Text(PortalText.tr(language, "Рік", "Jahr", "Year", "שנה", "Année", "Год")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(0.7f)
                    )
                    OutlinedTextField(
                        value = bonusPoints,
                        onValueChange = { bonusPoints = it.filter { ch -> ch.isDigit() } },
                        label = { Text("🪙") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(0.7f)
                    )
                }
                OutlinedTextField(
                    value = postalAddress,
                    onValueChange = { postalAddress = it },
                    label = { Text(PortalText.tr(language, "Поштова адреса", "Postadresse", "Postal Address", "כתובת למשלוח", "Adresse postale", "Почтовый адрес")) },
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = giftPreferences,
                    onValueChange = { giftPreferences = it },
                    label = { Text(PortalText.tr(language, "Побажання до подарунків", "Wünsche", "Gift Wishes", "העדפות", "Souhaits", "Пожелания")) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = banReason,
                    onValueChange = { banReason = it },
                    label = { Text(PortalText.tr(language, "Примітка / Причина бану", "Sperrgrund / Notiz", "Moderation note / Ban reason", "הערה / סיבת חסימה", "Note / Motif", "Заметка / Причина блокировки")) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(PortalText.tr(language, "Вхід дозволено (активний)", "Konto aktiv (Login erlaubt)", "Account Active (Login Allowed)", "חשבון פעיל", "Compte actif", "Вход разрешён (активен)"))
                    Switch(checked = isActive, onCheckedChange = { isActive = it })
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) {
                        Text(PortalText.tr(language, "Скасувати", "Abbrechen", "Cancel", "ביטול", "Annuler", "Отмена"))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onSave(
                                initialUser.copy(
                                    fullName = fullName.trim().ifBlank { initialUser.fullName },
                                    email = email.trim().lowercase(),
                                    phone = phone.trim(),
                                    messengerHandle = messengerHandle.trim(),
                                    birthdayDayMonth = birthdayDayMonth.trim(),
                                    birthYear = birthYear.trim(),
                                    postalAddress = postalAddress.trim(),
                                    giftPreferences = giftPreferences.trim(),
                                    bonusPoints = bonusPoints.toIntOrNull() ?: initialUser.bonusPoints,
                                    isActive = isActive,
                                    banUntilMillis = if (isActive) initialUser.banUntilMillis else null,
                                    banReason = banReason.trim()
                                )
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary)
                    ) {
                        Text(PortalText.tr(language, "Зберегти", "Speichern", "Save", "שמור", "Enregistrer", "Сохранить"), color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminSubmissionEditorDialog(
    initial: UserSubmissionEntity,
    language: PortalLanguage,
    onDismiss: () -> Unit,
    onApprovePublish: (UserSubmissionEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial.title) }
    var category by remember { mutableStateOf(DealCategory.fromName(initial.category)) }
    var brandName by remember { mutableStateOf(initial.brandName) }
    var summary by remember { mutableStateOf(initial.summary) }
    var description by remember { mutableStateOf(initial.description) }
    var promoCode by remember { mutableStateOf(initial.promoCode) }
    var targetUrl by remember { mutableStateOf(initial.targetUrl) }
    var adminNote by remember { mutableStateOf(initial.adminNote) }
    var isEnabled by remember { mutableStateOf(initial.isEnabled) }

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
                    text = PortalText.tr(language, "Перевірка та публікація заявки", "Beitrag prüfen & veröffentlichen", "Review & Publish Submission", "בדיקה ופרסום", "Vérifier & Publier", "Проверка и публикация заявки"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(PortalText.tr(language, "Заголовок", "Titel", "Title", "כותרת", "Titre", "Заголовок")) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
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
                    label = { Text(PortalText.tr(language, "Бренд", "Marke", "Brand", "מותג", "Marque", "Бренд")) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it },
                    label = { Text(PortalText.tr(language, "Короткий опис", "Kurzbeschreibung", "Summary", "תקציר", "Résumé", "Краткое описание")) },
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(PortalText.tr(language, "Повний опис", "Beschreibung", "Description", "תיאור", "Description", "Полное описание")) },
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = promoCode,
                        onValueChange = { promoCode = it },
                        label = { Text(PortalText.tr(language, "Промокод", "Code", "Code", "קוד", "Code", "Промокод")) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = targetUrl,
                        onValueChange = { targetUrl = it },
                        label = { Text("URL") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1.2f)
                    )
                }
                OutlinedTextField(
                    value = adminNote,
                    onValueChange = { adminNote = it },
                    label = { Text(PortalText.tr(language, "Коментар для користувача", "Admin-Notiz", "Admin Note", "הערת מנהל", "Note admin", "Комментарий для пользователя")) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(PortalText.tr(language, "Показувати у стрічці одразу", "Sofort im Feed aktiv", "Active in feed", "פעיל בפיד", "Actif dans le fil", "Показывать в ленте сразу"))
                    Switch(checked = isEnabled, onCheckedChange = { isEnabled = it })
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) {
                        Text(PortalText.tr(language, "Скасувати", "Abbrechen", "Cancel", "ביטול", "Annuler", "Отмена"))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onApprovePublish(
                                initial.copy(
                                    title = title.trim(),
                                    category = category.name,
                                    brandName = brandName.trim(),
                                    summary = summary.trim(),
                                    description = description.trim(),
                                    promoCode = promoCode.trim(),
                                    targetUrl = targetUrl.trim(),
                                    adminNote = adminNote.trim(),
                                    isEnabled = isEnabled
                                )
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary)
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(PortalText.tr(language, "Схвалити і опублікувати", "Genehmigen & Veröffentlichen", "Approve & Publish", "אשר ופרסם", "Approuver & Publier", "Одобрить и опубликовать"), color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminGiveawayEditorDialog(
    initial: GiveawayEntity?,
    language: PortalLanguage,
    onDismiss: () -> Unit,
    onSave: (GiveawayEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var prizeDescription by remember { mutableStateOf(initial?.prizeDescription.orEmpty()) }
    var emoji by remember { mutableStateOf(initial?.emoji ?: "🎁") }
    var drawDateLabel by remember { mutableStateOf(initial?.drawDateLabel.orEmpty()) }
    var minPoints by remember { mutableStateOf((initial?.minPointsRequired ?: 0).toString()) }
    var isActive by remember { mutableStateOf(initial?.isActive ?: true) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 540.dp),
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
                    text = if (initial == null) {
                        PortalText.tr(language, "Новий розіграш", "Neues Gewinnspiel", "New Giveaway", "הגרלה חדשה", "Nouveau concours", "Новый розыгрыш")
                    } else {
                        PortalText.tr(language, "Редагувати розіграш", "Gewinnspiel bearbeiten", "Edit Giveaway", "עריכת הגרלה", "Modifier le concours", "Редактировать розыгрыш")
                    },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = emoji,
                        onValueChange = { emoji = it },
                        label = { Text("Emoji") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(0.35f)
                    )
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(PortalText.tr(language, "Назва розіграшу *", "Titel *", "Title *", "כותרת *", "Titre *", "Название *")) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = prizeDescription,
                    onValueChange = { prizeDescription = it },
                    label = { Text(PortalText.tr(language, "Опис призу та доставки", "Preisbeschreibung", "Prize & Shipping Info", "תיאור הפרס", "Description du lot", "Описание приза и доставки")) },
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = drawDateLabel,
                        onValueChange = { drawDateLabel = it },
                        label = { Text(PortalText.tr(language, "Коли розіграш", "Ziehungsdatum", "Draw Date", "תאריך הגרלה", "Date du tirage", "Дата розыгрыша")) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = minPoints,
                        onValueChange = { minPoints = it.filter { ch -> ch.isDigit() } },
                        label = { Text(PortalText.tr(language, "Мін. 🪙", "Min. 🪙", "Min. 🪙", "מינ׳ 🪙", "Min. 🪙", "Мин. 🪙")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(0.5f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(PortalText.tr(language, "Розіграш активний", "Aktiv", "Active", "פעיל", "Actif", "Розыгрыш активен"))
                    Switch(checked = isActive, onCheckedChange = { isActive = it })
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) {
                        Text(PortalText.tr(language, "Скасувати", "Abbrechen", "Cancel", "ביטול", "Annuler", "Отмена"))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (title.isBlank()) return@Button
                            onSave(
                                GiveawayEntity(
                                    id = initial?.id ?: 0L,
                                    title = title.trim(),
                                    prizeDescription = prizeDescription.trim(),
                                    emoji = emoji.ifBlank { "🎁" }.trim(),
                                    drawDateLabel = drawDateLabel.trim(),
                                    minPointsRequired = minPoints.toIntOrNull() ?: 0,
                                    isActive = isActive,
                                    winnerUserId = initial?.winnerUserId,
                                    winnerName = initial?.winnerName.orEmpty(),
                                    winnerContactSummary = initial?.winnerContactSummary.orEmpty()
                                )
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary)
                    ) {
                        Text(PortalText.tr(language, "Зберегти", "Speichern", "Save", "שמור", "Enregistrer", "Сохранить"), color = Color.White)
                    }
                }
            }
        }
    }
}
