package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Feedback
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MoreTime
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SubdirectoryArrowRight
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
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
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.BuildConfig
import com.example.R
import com.example.data.local.GitHubSyncUiState
import com.example.data.model.ActiveHolidayState
import com.example.data.model.AdCurrency
import com.example.data.model.AdDurationUnit
import com.example.data.model.AdOrderEntity
import com.example.data.model.AdOrderStatus
import com.example.data.model.AdPlacementEntity
import com.example.data.model.AdPlacementSlot
import com.example.data.model.AdPricingPlanEntity
import com.example.data.model.AdType
import com.example.data.model.AdvertiserEntity
import com.example.data.model.CategoryButtonEntity
import com.example.data.model.DealCategory
import com.example.data.model.DealEntity
import com.example.data.model.GiveawayEntity
import com.example.data.model.GiveawayEntryEntity
import com.example.data.model.HOLIDAY_MODE_AUTO
import com.example.data.model.HolidayEntity
import com.example.data.model.HolidayTheme
import com.example.data.model.MenuActionType
import com.example.data.model.MenuIconKey
import com.example.data.model.MenuItemEntity
import com.example.data.model.PortalLanguage
import com.example.data.model.SocialChannelEntity
import com.example.data.model.SocialChannelType
import com.example.data.model.SocialPlatformKey
import com.example.data.model.ThemeMode
import com.example.data.model.UserAccountEntity
import com.example.data.model.UserSubmissionEntity
import com.example.data.model.detectCalendarHoliday
import com.example.firebase.FeedbackEntry
import com.example.firebase.FeedbackStatus
import com.example.ui.AdminAiDraftState
import com.example.ui.CloudStreamState
import com.example.ui.PortalText
import com.example.data.model.AdFeedConfig
import com.example.data.model.YaTechBrand
import com.example.data.model.YaTechCatalogSnapshot
import com.example.data.model.YaTechCategory
import com.example.data.model.YaTechProduct
import com.example.data.model.YaTechSettings
import com.example.ui.components.AdminFeedbackReviewTab
import com.example.ui.components.CustomIconOrEmoji
import com.example.ui.components.AdminQuickToolsCard
import com.example.ui.components.AdminRssToolsCard
import com.example.data.model.FacebookAutopostConfig
import com.example.data.model.YaGameConfig
import com.example.ui.FacebookPostFormatter
import com.example.ui.components.AdminFacebookCard
import com.example.ui.components.AdminGamezopCard
import com.example.ui.components.FacebookPostDraftDialog
import com.example.ui.components.GoogleAdSettingsCard
import com.example.ui.components.YaHalyavaLogo
import com.example.ui.components.YarovoyStudioFooter
import com.example.ui.components.formatAdRemainingLabel
import com.example.ui.components.socialPlatformStyle
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary

@Composable
fun AdminDashboardScreen(
    language: PortalLanguage,
    themeMode: ThemeMode,
    adminEmail: String,
    sessionRemainingSeconds: Int?,
    defaultSessionMinutes: Int,
    humorAutoRotate: Boolean,
    humorIntervalSeconds: Int,
    deals: List<DealEntity>,
    ads: List<AdPlacementEntity>,
    pricingPlans: List<AdPricingPlanEntity>,
    adOrders: List<AdOrderEntity>,
    menuItems: List<MenuItemEntity>,
    categoryButtons: List<CategoryButtonEntity>,
    socialChannels: List<SocialChannelEntity>,
    onBackToPortal: () -> Unit,
    onLogout: () -> Unit,
    onExtendSession: (Int) -> Unit,
    onSetSessionUnlimited: () -> Unit,
    onSetDefaultSessionDuration: (Int) -> Unit,
    onSetHumorAutoRotate: (Boolean) -> Unit,
    onSetHumorIntervalSeconds: (Int) -> Unit,
    panicButtonEnabled: Boolean = true,
    onSetPanicButtonEnabled: (Boolean) -> Unit = {},
    onSyncYarPrint: () -> Unit,
    isPromoterSyncing: Boolean = false,
    onSyncPromoter: () -> Unit = {},
    onSetLanguage: (PortalLanguage) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSaveDeal: (DealEntity) -> Unit,
    onDeleteDeal: (Long) -> Unit,
    onSaveAd: (AdPlacementEntity) -> Unit,
    onDeleteAd: (Long) -> Unit,
    onSavePricingPlan: (AdPricingPlanEntity) -> Unit,
    onDeletePricingPlan: (Long) -> Unit,
    onApproveAdOrder: (Long) -> Unit,
    onUpdateAdOrder: (AdOrderEntity) -> Unit,
    onApproveEditedAdOrder: (Long, AdPlacementEntity) -> Unit,
    onRejectAdOrder: (Long) -> Unit,
    onSaveMenuItem: (MenuItemEntity) -> Unit,
    onDeleteMenuItem: (Long) -> Unit,
    onSaveCategoryButton: (CategoryButtonEntity) -> Unit,
    onDeleteCustomCategoryButton: (String) -> Unit,
    onSaveSocialChannel: (SocialChannelEntity) -> Unit,
    onDeleteSocialChannel: (Long) -> Unit,
    onChangePassword: (String, String, (Boolean, String?) -> Unit) -> Unit,
    onUpdateEmail: (String, (Boolean, String?) -> Unit) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
    holidayEffectsEnabled: Boolean = true,
    holidayOverrideMode: String = HOLIDAY_MODE_AUTO,
    activeHoliday: ActiveHolidayState = ActiveHolidayState(),
    holidays: List<HolidayEntity> = emptyList(),
    onSaveHolidaySettings: (Boolean, String) -> Unit = { _, _ -> },
    onSaveHoliday: (HolidayEntity) -> Unit = {},
    onDeleteCustomHoliday: (HolidayEntity) -> Unit = {},
    users: List<UserAccountEntity> = emptyList(),
    advertisers: List<AdvertiserEntity> = emptyList(),
    userSubmissions: List<UserSubmissionEntity> = emptyList(),
    giveaways: List<GiveawayEntity> = emptyList(),
    giveawayEntries: List<GiveawayEntryEntity> = emptyList(),
    onAdminSaveUser: (UserAccountEntity) -> Unit = {},
    onAdminToggleUserActive: (UserAccountEntity, Boolean) -> Unit = { _, _ -> },
    onAdminModerateUser: (Long, Boolean, Long?, String) -> Unit = { _, _, _, _ -> },
    onAdminDeleteUser: (Long) -> Unit = {},
    cloudUsers: List<com.example.firebase.CloudPortalUser> = emptyList(),
    cloudUsersLoading: Boolean = false,
    cloudUsersError: String? = null,
    onSignInGoogleAdmin: () -> Unit = {},
    onRefreshCloudUsers: () -> Unit = {},
    onAdminSaveCloudUser: (com.example.firebase.CloudPortalUser) -> Unit = {},
    onAdminModerateCloudUser: (com.example.firebase.CloudPortalUser, Boolean, Long?, String, Boolean, Boolean, Boolean) -> Unit = { _, _, _, _, _, _, _ -> },
    onAdminDeleteCloudUser: (com.example.firebase.CloudPortalUser) -> Unit = {},
    onAdminSaveAdvertiser: (AdvertiserEntity) -> Unit = {},
    onAdminModerateAdvertiser: (Long, Boolean, Long?, String) -> Unit = { _, _, _, _ -> },
    onAdminDeleteAdvertiser: (Long) -> Unit = {},
    onAdminApproveSubmission: (UserSubmissionEntity) -> Unit = {},
    onAdminRejectSubmission: (UserSubmissionEntity) -> Unit = {},
    onAdminToggleSubmissionEnabled: (UserSubmissionEntity, Boolean) -> Unit = { _, _ -> },
    onAdminDeleteSubmission: (Long) -> Unit = {},
    onAdminSaveGiveaway: (GiveawayEntity) -> Unit = {},
    onAdminDeleteGiveaway: (Long) -> Unit = {},
    onAdminDrawWinner: (Long) -> Unit = {},
    isGoogleSignedIn: Boolean = false,
    googleEmail: String = "",
    fcmToken: String = "",
    onGoogleAlertsSignedIn: () -> Unit = {},
    onBroadcastCloudAlert: (com.example.fcm.CloudAlertCategory, String, String, String) -> Unit = { _, _, _, _ -> },
    onSendPersonalGiftAlert: (String, String, String) -> Unit = { _, _, _ -> },
    onOpenCloudAlerts: () -> Unit = {},
    gitHubSyncState: GitHubSyncUiState = GitHubSyncUiState(),
    onSyncGitHubNow: () -> Unit = {},
    onInstallGitHubUpdateNow: () -> Unit = {},
    onPublishCloudOta: () -> Unit = {},
    onCopyPortalFeedJson: () -> Unit = {},
    onSaveGitHubToken: (String) -> Unit = {},
    onClearGitHubToken: () -> Unit = {},
    onSetGitHubAutoPublish: (Boolean) -> Unit = {},
    onPublishGitHubNow: () -> Unit = {},
    adminFeedbackState: CloudStreamState<List<FeedbackEntry>>? = null,
    localAdminFeedback: List<FeedbackEntry> = emptyList(),
    onReviewFeedback: (String, FeedbackStatus, String) -> Unit = { _, _, _ -> },
    onDeleteFeedback: (String) -> Unit = {},
    adminAiDraftState: AdminAiDraftState = AdminAiDraftState.Idle,
    onGenerateAdminDealCopy: (title: String, brand: String, url: String, promoCode: String) -> Unit = { _, _, _, _ -> },
    onResetAdminAiDraft: () -> Unit = {},
    adFeedConfig: AdFeedConfig = AdFeedConfig(),
    onSaveAdFeedConfig: (AdFeedConfig) -> Unit = {},
    yaGameConfig: YaGameConfig = YaGameConfig(),
    onSaveYaGameConfig: (YaGameConfig) -> Unit = {},
    facebookConfig: FacebookAutopostConfig = FacebookAutopostConfig(),
    onSaveFacebookConfig: (FacebookAutopostConfig) -> Unit = {},
    yaTechCatalog: YaTechCatalogSnapshot = YaTechCatalogSnapshot(),
    yaTechSettings: YaTechSettings = YaTechSettings(),
    isYaTechSyncing: Boolean = false,
    onSaveYaTechSettings: (YaTechSettings) -> Unit = {},
    onSyncYaTechNow: () -> Unit = {},
    onApproveAllYaTech: () -> Unit = {},
    onSaveYaTechProduct: (YaTechProduct) -> Unit = {},
    onDeleteYaTechProduct: (String) -> Unit = {},
    onSaveYaTechCategory: (YaTechCategory) -> Unit = {},
    onDeleteYaTechCategory: (String) -> Unit = {},
    onSaveYaTechBrand: (YaTechBrand) -> Unit = {},
    onDeleteYaTechBrand: (String) -> Unit = {},
    onEnsureYaTechBrand: suspend (name: String, categoryId: String) -> YaTechBrand = { name, cid ->
        YaTechBrand(id = name.lowercase().replace(" ", "-"), name = name, categories = listOf(cid))
    },
    onCopyYaTechMedia: suspend (uri: Uri, productId: String) -> Result<Pair<String, Boolean>> = { _, _ ->
        Result.failure(IllegalStateException("Не підключено"))
    }
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var editingDeal by remember { mutableStateOf<DealEntity?>(null) }
    var showDealDialog by remember { mutableStateOf(false) }
    var fbDraftDeal by remember { mutableStateOf<DealEntity?>(null) }

    var editingAd by remember { mutableStateOf<AdPlacementEntity?>(null) }
    var showAdDialog by remember { mutableStateOf(false) }

    var editingPlan by remember { mutableStateOf<AdPricingPlanEntity?>(null) }
    var showPlanDialog by remember { mutableStateOf(false) }

    var editingOrder by remember { mutableStateOf<AdOrderEntity?>(null) }
    var startOrderInPreview by remember { mutableStateOf(false) }

    var editingMenuItem by remember { mutableStateOf<MenuItemEntity?>(null) }
    var presetMenuParentId by remember { mutableStateOf<Long?>(null) }
    var showMenuDialog by remember { mutableStateOf(false) }
    var previewingMenuItem by remember { mutableStateOf<MenuItemEntity?>(null) }
    var previewTarget by remember { mutableStateOf<AdminPreviewTarget?>(null) }

    var editingCategoryButton by remember { mutableStateOf<CategoryButtonEntity?>(null) }
    var showCategoryDialog by remember { mutableStateOf(false) }

    var editingSocialChannel by remember { mutableStateOf<SocialChannelEntity?>(null) }
    var showSocialDialog by remember { mutableStateOf(false) }

    var editingHoliday by remember { mutableStateOf<HolidayEntity?>(null) }
    var showHolidayDialog by remember { mutableStateOf(false) }

    var deletingDeal by remember { mutableStateOf<DealEntity?>(null) }
    var deletingAd by remember { mutableStateOf<AdPlacementEntity?>(null) }
    var deletingPlan by remember { mutableStateOf<AdPricingPlanEntity?>(null) }
    var deletingMenuItem by remember { mutableStateOf<MenuItemEntity?>(null) }
    var deletingCategoryButton by remember { mutableStateOf<CategoryButtonEntity?>(null) }
    var deletingSocialChannel by remember { mutableStateOf<SocialChannelEntity?>(null) }
    var deletingHoliday by remember { mutableStateOf<HolidayEntity?>(null) }

    var newEmailInput by remember(adminEmail) { mutableStateOf(adminEmail) }
    var currentPassInput by remember { mutableStateOf("") }
    var newPassInput by remember { mutableStateOf("") }

    var draftHolidayEnabled by remember(holidayEffectsEnabled) { mutableStateOf(holidayEffectsEnabled) }
    var draftHolidayMode by remember(holidayOverrideMode) { mutableStateOf(holidayOverrideMode) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBackToPortal,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("admin_back_to_portal")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                    YaHalyavaLogo(
                        showTagline = false,
                        language = language,
                        compact = true
                    )
                }

                Button(
                    onClick = onLogout,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    ),
                    modifier = Modifier.testTag("admin_logout_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        PortalText.tr(
                            language,
                            uk = "Вийти з адмінки",
                            de = "Abmelden",
                            en = "Exit Admin",
                            he = "יציאה",
                            fr = "Quitter",
                            ru = "Выйти из панели"
                        )
                    )
                }
            }

            // Session timer & Add Time controls
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, EmeraldSecondary.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (sessionRemainingSeconds == null) Icons.Rounded.AllInclusive else Icons.Rounded.Timer,
                            contentDescription = null,
                            tint = EmeraldSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        val timeText = if (sessionRemainingSeconds == null) {
                            PortalText.tr(language, "Сесія: ∞", "Sitzung: ∞", "Session: ∞", "זמן: ∞", "Session : ∞", "Сессия: ∞")
                        } else {
                            val mins = sessionRemainingSeconds / 60
                            val secs = sessionRemainingSeconds % 60
                            "%02d:%02d".format(mins, secs)
                        }
                        Column {
                            Text(
                                text = timeText,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.testTag("admin_session_timer_text")
                            )
                            Text(
                                text = "v${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.testTag("admin_app_version_text")
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                onExtendSession(5)
                                onShowMessage(
                                    PortalText.tr(language, "+5 хв додано", "+5 Min. hinzugefügt", "+5 min added", "נוספו 5 דקות", "+5 min ajoutées", "Добавлено +5 мин")
                                )
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("admin_add_5m_button")
                        ) {
                            Icon(Icons.Rounded.MoreTime, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("+5m", style = MaterialTheme.typography.labelMedium)
                        }

                        OutlinedButton(
                            onClick = {
                                onExtendSession(15)
                                onShowMessage(
                                    PortalText.tr(language, "+15 хв додано", "+15 Min. hinzugefügt", "+15 min added", "נוספו 15 דקות", "+15 min ajoutées", "Добавлено +15 мин")
                                )
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("admin_add_15m_button")
                        ) {
                            Text("+15m", style = MaterialTheme.typography.labelMedium)
                        }

                        OutlinedButton(
                            onClick = {
                                onSetSessionUnlimited()
                                onShowMessage(
                                    PortalText.tr(language, "Таймер вимкнено (∞)", "Kein Zeitlimit (∞)", "Unlimited session", "ללא הגבלת זמן", "Illimité", "Без таймера (∞)")
                                )
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("admin_unlimited_time_button")
                        ) {
                            Text("∞", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatChipCard(
                    title = PortalText.tr(language, "Акції", "Aktionen", "Deals", "מבצעים", "Offres", "Акции"),
                    value = "${deals.size}",
                    accent = CoralPrimary,
                    modifier = Modifier.weight(1f)
                )
                StatChipCard(
                    title = PortalText.tr(language, "Реклама", "Werbung", "Ads", "פרסומות", "Pubs", "Реклама"),
                    value = "${ads.size}",
                    accent = EmeraldSecondary,
                    modifier = Modifier.weight(1f)
                )
                StatChipCard(
                    title = PortalText.tr(language, "Перегляди", "Aufrufe", "Views", "צפיות", "Vues", "Просмотры"),
                    value = "${deals.sumOf { it.viewsCount }}",
                    accent = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }

            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.background,
                edgePadding = 8.dp
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text(PortalText.tr(language, "Матеріали", "Materialien", "Deals", "מבצעים", "Offres", "Материалы")) },
                    icon = { Icon(Icons.Rounded.LocalOffer, contentDescription = null) },
                    modifier = Modifier.testTag("admin_tab_deals")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text(PortalText.tr(language, "Реклама", "Werbung", "Ads", "פרסום", "Pubs", "Реклама")) },
                    icon = { Icon(Icons.Rounded.Campaign, contentDescription = null) },
                    modifier = Modifier.testTag("admin_tab_ads")
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text(PortalText.tr(language, "Меню", "Menü", "Menu", "תפריט", "Menu", "Меню")) },
                    icon = { Icon(Icons.Rounded.Menu, contentDescription = null) },
                    modifier = Modifier.testTag("admin_tab_menu")
                )
                Tab(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    text = { Text(PortalText.tr(language, "Соцмережі", "Socials", "Socials", "רשתות", "Réseaux", "Соцсети")) },
                    icon = { Icon(Icons.Rounded.Share, contentDescription = null) },
                    modifier = Modifier.testTag("admin_tab_social")
                )
                Tab(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    text = { Text("${PortalText.tr(language, "Люди й бізнес", "Konten", "Accounts", "חשבונות", "Comptes", "Аккаунты")} (${users.size + advertisers.size})") },
                    icon = { Icon(Icons.Rounded.Group, contentDescription = null) },
                    modifier = Modifier.testTag("admin_tab_users")
                )
                Tab(
                    selected = selectedTab == 5,
                    onClick = { selectedTab = 5 },
                    text = { Text(PortalText.tr(language, "Налаштування", "Konto", "Settings", "הגדרות", "Paramètres", "Настройки")) },
                    icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                    modifier = Modifier.testTag("admin_tab_settings")
                )
                val feedbackCountSuffix = if (adminFeedbackState is CloudStreamState.Success) {
                    " (${adminFeedbackState.data.size})"
                } else {
                    ""
                }
                Tab(
                    selected = selectedTab == 6,
                    onClick = { selectedTab = 6 },
                    text = { Text("${PortalText.tr(language, "Відгуки", "Feedback", "Feedback", "משוב", "Retours", "Отзывы")}$feedbackCountSuffix") },
                    icon = { Icon(Icons.Rounded.Feedback, contentDescription = null) },
                    modifier = Modifier.testTag("admin_tab_feedback")
                )
                Tab(
                    selected = selectedTab == 7,
                    onClick = { selectedTab = 7 },
                    text = { Text("YaTech (${yaTechCatalog.products.size})") },
                    icon = { Icon(Icons.Rounded.Bolt, contentDescription = null) },
                    modifier = Modifier.testTag("admin_tab_yatech")
                )
            }

            when (selectedTab) {
                0 -> {
                    val dealsFilterState = remember { mutableStateOf("ALL") }
                    val dealsFilter = dealsFilterState.value
                    val aidCount = remember(deals) {
                        deals.count {
                            it.category == DealCategory.HUMANITARIAN.name ||
                                it.syncKey.startsWith("aid_news_", ignoreCase = true) ||
                                it.syncKey.startsWith("to4ka_aid_", ignoreCase = true)
                        }
                    }
                    val lockedCount = remember(deals) { deals.count { !it.isLinkApproved } }
                    val displayedDeals = remember(deals, dealsFilter) {
                        when (dealsFilter) {
                            "HUMANITARIAN" -> deals.filter {
                                it.category == DealCategory.HUMANITARIAN.name ||
                                    it.syncKey.startsWith("aid_news_", ignoreCase = true) ||
                                    it.syncKey.startsWith("to4ka_aid_", ignoreCase = true)
                            }
                            "LOCKED" -> deals.filter { !it.isLinkApproved }
                            else -> deals
                        }
                    }
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item(key = "add_deal_cta") {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        editingDeal = null
                                        showDealDialog = true
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("add_deal_button")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = PortalText.tr(
                                            language,
                                            uk = "Додати матеріал / акцію",
                                            de = "Neues Material hinzufügen",
                                            en = "Add New Deal",
                                            he = "הוסף מבצע חדש",
                                            fr = "Ajouter une offre",
                                            ru = "Добавить материал / акцию"
                                        ),
                                        color = Color.White
                                    )
                                }

                                OutlinedButton(
                                    onClick = onSyncYarPrint,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(46.dp)
                                        .testTag("sync_yarprint_button")
                                ) {
                                    Icon(
                                        Icons.Rounded.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = PortalText.tr(
                                            language,
                                            uk = "Оновити інфо з yarprint.pp.ua (лого YaHalyava)",
                                            de = "Infos von yarprint.pp.ua synchronisieren",
                                            en = "Sync yarprint.pp.ua (YaHalyava logo)",
                                            he = "סנכרן מידע מ-yarprint.pp.ua",
                                            fr = "Synchroniser yarprint.pp.ua",
                                            ru = "Синхронизировать с yarprint.pp.ua (лого YaHalyava)"
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                OutlinedButton(
                                    onClick = onSyncPromoter,
                                    enabled = !isPromoterSyncing,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(46.dp)
                                        .testTag("sync_promoter_button")
                                ) {
                                    if (isPromoterSyncing) {
                                        CircularProgressIndicator(
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        Icon(
                                            Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = CoralPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = PortalText.tr(
                                            language,
                                            uk = "Автоімпорт акцій UA (гумор + лого YaHalyava)",
                                            de = "UA-Deals Auto-Import (Humor + YaHalyava-Logo)",
                                            en = "Auto-import UA Deals (Humor + YaHalyava Logo)",
                                            he = "ייבוא מבצעי UA אוטומטי (הומור + YaHalyava)",
                                            fr = "Auto-import offres UA (Humour + YaHalyava)",
                                            ru = "Автоимпорт акций UA (укр. юмор + лого YaHalyava)"
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilterChip(
                                        selected = dealsFilter == "ALL",
                                        onClick = { dealsFilterState.value = "ALL" },
                                        label = { Text(PortalText.tr(language, "Усі (${deals.size})", "Alle (${deals.size})", "All (${deals.size})", "הכל", "Tout", "Все (${deals.size})")) },
                                        modifier = Modifier.testTag("admin_deals_filter_all")
                                    )
                                    FilterChip(
                                        selected = dealsFilter == "HUMANITARIAN",
                                        onClick = { dealsFilterState.value = "HUMANITARIAN" },
                                        label = { Text(PortalText.tr(language, "🤝 Допомога ($aidCount)", "🤝 Hilfe ($aidCount)", "🤝 Aid ($aidCount)", "🤝 סיוע ($aidCount)", "🤝 Aide ($aidCount)", "🤝 Помощь ($aidCount)")) },
                                        modifier = Modifier.testTag("admin_deals_filter_aid")
                                    )
                                    FilterChip(
                                        selected = dealsFilter == "LOCKED",
                                        onClick = { dealsFilterState.value = "LOCKED" },
                                        label = { Text(PortalText.tr(language, "🔒 На перевірці ($lockedCount)", "🔒 Gesperrt ($lockedCount)", "🔒 Pending ($lockedCount)", "🔒 נעול ($lockedCount)", "🔒 En attente ($lockedCount)", "🔒 На проверке ($lockedCount)")) },
                                        modifier = Modifier.testTag("admin_deals_filter_locked")
                                    )
                                }
                            }
                        }

                        items(displayedDeals, key = { it.id }) { deal ->
                            AdminDealRow(
                                deal = deal,
                                language = language,
                                onPreview = { previewTarget = AdminPreviewTarget.Deal(deal) },
                                onTogglePublish = { onSaveDeal(deal.copy(isPublished = !deal.isPublished)) },
                                onToggleLinkApproval = {
                                    onSaveDeal(deal.copy(isLinkApproved = !deal.isLinkApproved))
                                },
                                onRevertLink = {
                                    val prev = deal.previousTargetUrl.trim()
                                    if (prev.isNotBlank()) {
                                        onSaveDeal(
                                            deal.copy(
                                                targetUrl = prev,
                                                previousTargetUrl = deal.targetUrl.trim()
                                            )
                                        )
                                    }
                                },
                                onEdit = {
                                    editingDeal = deal
                                    showDealDialog = true
                                },
                                onDelete = { deletingDeal = deal },
                                onCreateFacebookPost = { fbDraftDeal = deal }
                            )
                        }

                        item(key = "admin_deals_footer") {
                            YarovoyStudioFooter(language = language)
                        }
                    }
                }

                1 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item(key = "add_ad_cta") {
                            Button(
                                onClick = {
                                    editingAd = null
                                    showAdDialog = true
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("add_ad_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "Додати рекламу (Фото / Текст / HTML)",
                                        de = "Werbung hinzufügen (Bild / Text / HTML)",
                                        en = "Add Ad (Image / Text / HTML)",
                                        he = "הוסף פרסומת (תמונה / טקסט / HTML)",
                                        fr = "Ajouter une pub (Image / Texte / HTML)",
                                        ru = "Добавить рекламу (Фото / Текст / HTML)"
                                    ),
                                    color = Color.White
                                )
                            }
                        }

                        item(key = "ukrainian_ad_networks_helper") {
                            com.example.ui.components.UkrainianAdNetworksCard(
                                language = language,
                                onCreatePresetAd = { presetAd ->
                                    editingAd = presetAd
                                    showAdDialog = true
                                }
                            )
                        }

                        items(ads, key = { it.id }) { ad ->
                            AdminAdRow(
                                ad = ad,
                                language = language,
                                onPreview = { previewTarget = AdminPreviewTarget.Ad(ad) },
                                onToggleActive = { onSaveAd(ad.copy(isActive = !ad.isActive)) },
                                onEdit = {
                                    editingAd = ad
                                    showAdDialog = true
                                },
                                onDelete = { deletingAd = ad }
                            )
                        }

                        item(key = "pricing_section_header") {
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "Розцінки (₴ / € / $ / ₿)",
                                        de = "Werbe-Preise (₴ / € / $ / ₿)",
                                        en = "Ad Pricing Plans (₴ / € / $ / ₿)",
                                        he = "מחירון פרסום (₴ / € / $ / ₿)",
                                        fr = "Tarifs Pub (₴ / € / $ / ₿)",
                                        ru = "Расценки (₴ / € / $ / ₿)"
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                OutlinedButton(
                                    onClick = {
                                        editingPlan = null
                                        showPlanDialog = true
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("add_pricing_plan_button")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(PortalText.tr(language, "Тариф", "Tarif", "Plan", "מסלול", "Tarif", "Тариф"))
                                }
                            }
                        }

                        items(pricingPlans, key = { "admin_plan_${it.id}" }) { plan ->
                            AdminPricingPlanRow(
                                plan = plan,
                                language = language,
                                onPreview = { previewTarget = AdminPreviewTarget.PricingPlan(plan) },
                                onToggleActive = { onSavePricingPlan(plan.copy(isActive = !plan.isActive)) },
                                onEdit = {
                                    editingPlan = plan
                                    showPlanDialog = true
                                },
                                onDelete = { deletingPlan = plan }
                            )
                        }

                        item(key = "advertiser_orders_header") {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${PortalText.tr(language, "Заявки рекламодавців", "Werbe-Bestellungen", "Advertiser Orders", "הזמנות מפרסמים", "Commandes annonceurs", "Заказы рекламодателей")} (${adOrders.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        if (adOrders.isEmpty()) {
                            item(key = "admin_orders_empty") {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = PortalText.tr(
                                            language,
                                            uk = "Нових заявок на рекламу поки немає.",
                                            de = "Noch keine Werbebestellungen.",
                                            en = "No advertiser orders yet.",
                                            he = "אין הזמנות ממפרסמים עדיין.",
                                            fr = "Aucune commande pour l'instant.",
                                            ru = "Новых заявок на рекламу пока нет."
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            }
                        } else {
                            items(adOrders, key = { "admin_order_${it.id}" }) { order ->
                                AdminAdOrderRow(
                                    order = order,
                                    language = language,
                                    onPreview = {
                                        startOrderInPreview = true
                                        editingOrder = order
                                    },
                                    onEdit = {
                                        startOrderInPreview = false
                                        editingOrder = order
                                    },
                                    onApprove = { onApproveAdOrder(order.id) },
                                    onReject = { onRejectAdOrder(order.id) }
                                )
                            }
                        }

                        item(key = "admin_ads_footer") {
                            YarovoyStudioFooter(language = language)
                        }
                    }
                }

                2 -> {
                    val topMenus = remember(menuItems) { menuItems.filter { it.parentId == null } }
                    val subMenusMap = remember(menuItems) {
                        menuItems.filter { it.parentId != null }.groupBy { it.parentId!! }
                    }

                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item(key = "category_buttons_header") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "Кнопки категорій меню",
                                        de = "Kategorie-Buttons",
                                        en = "Category Menu Buttons",
                                        he = "כפתורי קטגוריות",
                                        fr = "Boutons de catégories",
                                        ru = "Кнопки категорий меню"
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                OutlinedButton(
                                    onClick = {
                                        editingCategoryButton = null
                                        showCategoryDialog = true
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("add_category_button")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(PortalText.tr(language, "Кнопка", "Button", "Button", "כפתור", "Bouton", "Кнопка"))
                                }
                            }
                        }

                        items(categoryButtons, key = { "cat_btn_${it.categoryKey}" }) { catBtn ->
                            AdminCategoryButtonRow(
                                button = catBtn,
                                language = language,
                                onPreview = { previewTarget = AdminPreviewTarget.CategoryButton(catBtn) },
                                onToggleVisible = {
                                    onSaveCategoryButton(catBtn.copy(isVisible = !catBtn.isVisible))
                                },
                                onEdit = {
                                    editingCategoryButton = catBtn
                                    showCategoryDialog = true
                                },
                                onDelete = if (!catBtn.isBuiltIn) {
                                    { deletingCategoryButton = catBtn }
                                } else {
                                    null
                                }
                            )
                        }

                        item(key = "menu_items_header") {
                            Spacer(modifier = Modifier.height(6.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "Нижнє меню та підменю",
                                        de = "Menü & Untermenüs",
                                        en = "Menu & Submenus",
                                        he = "תפריט ותתי-תפריטים",
                                        fr = "Menu & sous-menus",
                                        ru = "Нижнее меню и подменю"
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Button(
                                    onClick = {
                                        editingMenuItem = null
                                        presetMenuParentId = null
                                        showMenuDialog = true
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("add_menu_item_button")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = PortalText.tr(
                                            language,
                                            uk = "Додати пункт меню / підменю",
                                            de = "Menü / Untermenü hinzufügen",
                                            en = "Add Menu / Submenu",
                                            he = "הוסף תפריט / תת-תפריט",
                                            fr = "Ajouter menu / sous-menu",
                                            ru = "Добавить пункт меню / подменю"
                                        ),
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        items(topMenus, key = { "admin_menu_${it.id}" }) { parent ->
                            val children = subMenusMap[parent.id].orEmpty()
                            AdminMenuHierarchyCard(
                                parent = parent,
                                children = children,
                                language = language,
                                onAddSubmenu = {
                                    editingMenuItem = null
                                    presetMenuParentId = parent.id
                                    showMenuDialog = true
                                },
                                onPreview = { item ->
                                    previewingMenuItem = item
                                },
                                onToggleVisible = { item ->
                                    onSaveMenuItem(item.copy(isPublished = !item.isPublished, isVisible = true))
                                },
                                onEdit = { item ->
                                    editingMenuItem = item
                                    presetMenuParentId = item.parentId
                                    showMenuDialog = true
                                },
                                onDelete = { item ->
                                    deletingMenuItem = item
                                }
                            )
                        }

                        item(key = "admin_menu_footer") {
                            YarovoyStudioFooter(language = language)
                        }
                    }
                }

                3 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item(key = "social_reach_info") {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, EmeraldSecondary.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = PortalText.tr(
                                            language,
                                            uk = "Соцмережі та месенджери для охоплення 📢",
                                            de = "Social Media & Messenger Verwaltung 📢",
                                            en = "Social Networks & Messengers Reach 📢",
                                            he = "רשתות חברתיות ומסנג'רים 📢",
                                            fr = "Réseaux sociaux & messageries 📢",
                                            ru = "Соцсети и мессенджеры для охвата 📢"
                                        ),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = PortalText.tr(
                                            language,
                                            uk = "Редагуйте, додавайте або видаляйте соцмережі для репостів і месенджери зв'язку (вкл. D-Hive тільки дзвінки та mFamily-Radio).",
                                            de = "Soziale Netzwerke für Reichweite und Messenger (z.B. D-Hive Nur Anrufe & mFamily-Radio) bearbeiten oder löschen.",
                                            en = "Add, edit, or delete social share networks and contact messengers (incl. D-Hive calls-only & mFamily-Radio).",
                                            he = "הוסיפו, ערכו ומחקו רשתות חברתיות ומסנג'רים ליצירת קשר.",
                                            fr = "Ajoutez, modifiez ou supprimez les réseaux sociaux et messageries.",
                                            ru = "Добавляйте, редактируйте и удаляйте соцсети для охвата и мессенджеры (вкл. D-Hive только звонки и mFamily-Radio)."
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        item(key = "add_social_cta") {
                            Button(
                                onClick = {
                                    editingSocialChannel = null
                                    showSocialDialog = true
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("add_social_channel_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "Додати соцмережу або месенджер",
                                        de = "Social / Messenger hinzufügen",
                                        en = "Add Social / Messenger",
                                        he = "הוסף רשת / מסנג'ר",
                                        fr = "Ajouter réseau / messagerie",
                                        ru = "Добавить соцсеть или мессенджер"
                                    ),
                                    color = Color.White
                                )
                            }
                        }

                        items(socialChannels, key = { "admin_social_${it.id}" }) { channel ->
                            AdminSocialChannelRow(
                                channel = channel,
                                language = language,
                                onPreview = { previewTarget = AdminPreviewTarget.SocialChannel(channel) },
                                onToggleVisible = {
                                    onSaveSocialChannel(channel.copy(isVisible = !channel.isVisible))
                                },
                                onEdit = {
                                    editingSocialChannel = channel
                                    showSocialDialog = true
                                },
                                onDelete = { deletingSocialChannel = channel }
                            )
                        }

                        item(key = "admin_social_footer") {
                            YarovoyStudioFooter(language = language)
                        }
                    }
                }

                4 -> {
                    AdminCommunityManagementTab(
                        language = language,
                        users = users,
                        advertisers = advertisers,
                        submissions = userSubmissions,
                        giveaways = giveaways,
                        giveawayEntries = giveawayEntries,
                        onSaveUser = onAdminSaveUser,
                        onToggleUserActive = onAdminToggleUserActive,
                        onModerateUser = onAdminModerateUser,
                        onDeleteUser = { user -> onAdminDeleteUser(user.id) },
                        onSaveAdvertiser = onAdminSaveAdvertiser,
                        onModerateAdvertiser = onAdminModerateAdvertiser,
                        onDeleteAdvertiser = { adv -> onAdminDeleteAdvertiser(adv.id) },
                        onApproveSubmission = onAdminApproveSubmission,
                        onRejectSubmission = onAdminRejectSubmission,
                        onToggleSubmissionEnabled = onAdminToggleSubmissionEnabled,
                        onDeleteSubmission = { sub -> onAdminDeleteSubmission(sub.id) },
                        onSaveGiveaway = onAdminSaveGiveaway,
                        onDeleteGiveaway = { gw -> onAdminDeleteGiveaway(gw.id) },
                        onDrawWinner = onAdminDrawWinner,
                        onShowMessage = onShowMessage,
                        cloudUsers = cloudUsers,
                        cloudUsersLoading = cloudUsersLoading,
                        cloudUsersError = cloudUsersError,
                        googleEmail = googleEmail,
                        onSignInGoogleAdmin = onSignInGoogleAdmin,
                        onRefreshCloudUsers = onRefreshCloudUsers,
                        onSaveCloudUser = onAdminSaveCloudUser,
                        onModerateCloudUser = onAdminModerateCloudUser,
                        onDeleteCloudUser = onAdminDeleteCloudUser
                    )
                }

                5 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item(key = "github_autosync_card") {
                            com.example.ui.components.AdminGitHubAutoSyncCard(
                                syncState = gitHubSyncState,
                                language = language,
                                onSyncNow = onSyncGitHubNow,
                                onInstallUpdateNow = onInstallGitHubUpdateNow,
                                onPublishCloudOta = onPublishCloudOta,
                                onCopyPortalFeedJson = onCopyPortalFeedJson,
                                onSaveGitHubToken = onSaveGitHubToken,
                                onClearGitHubToken = onClearGitHubToken,
                                onSetGitHubAutoPublish = onSetGitHubAutoPublish,
                                onPublishGitHubNow = onPublishGitHubNow
                            )
                        }

                        item(key = "google_ad_settings_card") {
                            GoogleAdSettingsCard(
                                config = adFeedConfig,
                                language = language,
                                onSaveConfig = onSaveAdFeedConfig
                            )
                        }

                        item(key = "admin_gamezop_card") {
                            AdminGamezopCard(
                                config = yaGameConfig,
                                language = language,
                                onSaveConfig = onSaveYaGameConfig,
                                onShowMessage = onShowMessage
                            )
                        }

                        item(key = "admin_quick_tools_card") {
                            AdminQuickToolsCard(language = language)
                        }

                        item(key = "admin_rss_tools_card") {
                            AdminRssToolsCard(
                                language = language,
                                existingDeals = deals,
                                onSaveDeal = onSaveDeal,
                                onDeleteDeal = onDeleteDeal,
                                onShowMessage = onShowMessage
                            )
                        }

                        item(key = "admin_facebook_card") {
                            AdminFacebookCard(
                                config = facebookConfig,
                                language = language,
                                onSaveConfig = onSaveFacebookConfig,
                                onShowMessage = onShowMessage
                            )
                        }

                        item(key = "admin_seo_card") {
                            com.example.ui.components.AdminSeoCard(
                                language = language,
                                onShowMessage = onShowMessage
                            )
                        }

                        item(key = "admin_security_card") {
                            com.example.ui.components.AdminSecurityCard(
                                language = language,
                                googleEmail = googleEmail,
                                onShowMessage = onShowMessage
                            )
                        }

                        item(key = "admin_affiliate_card") {
                            com.example.ui.components.AdminAffiliateCard(
                                onShowMessage = onShowMessage
                            )
                        }

                        item(key = "admin_support_card") {
                            com.example.ui.components.AdminSupportCard(
                                onShowMessage = onShowMessage
                            )
                        }

                        item(key = "admin_banner_carousel_card") {
                            com.example.ui.components.AdminBannerCarouselCard(
                                onShowMessage = onShowMessage
                            )
                        }

                        item(key = "fcm_realtime_dispatch_card") {
                            com.example.ui.components.AdminFcmDispatchCard(
                                language = language,
                                isGoogleSignedIn = isGoogleSignedIn,
                                googleEmail = googleEmail,
                                fcmToken = fcmToken,
                                onSignedIn = onGoogleAlertsSignedIn,
                                onBroadcastAlert = onBroadcastCloudAlert,
                                onSendPersonalGiftAlert = onSendPersonalGiftAlert,
                                onOpenAlertsCenter = onOpenCloudAlerts,
                                onShowMessage = onShowMessage
                            )
                        }

                        item(key = "theme_card") {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = PortalText.tr(
                                            language,
                                            uk = "Тема додатку",
                                            de = "App-Design",
                                            en = "App Theme",
                                            he = "ערכת נושא",
                                            fr = "Thème",
                                            ru = "Тема приложения"
                                        ),
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf(
                                            ThemeMode.LIGHT to PortalText.tr(language, "Світла", "Hell", "Light", "בהיר", "Clair", "Светлая"),
                                            ThemeMode.DARK to PortalText.tr(language, "Темна", "Dunkel", "Dark", "כהה", "Sombre", "Тёмная"),
                                            ThemeMode.SYSTEM to PortalText.tr(language, "Авто", "System", "Auto", "אוטומטי", "Auto", "Авто")
                                        ).forEach { (mode, label) ->
                                            FilterChip(
                                                selected = themeMode == mode,
                                                onClick = { onSetThemeMode(mode) },
                                                label = { Text(label) }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item(key = "holiday_visuals_card") {
                            val detectedToday = remember { detectCalendarHoliday() }
                            val activeLabel = if (activeHoliday.isActive) {
                                "${activeHoliday.badgeEmoji} ${activeHoliday.title}"
                            } else {
                                HolidayTheme.NONE.title(language)
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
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
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = PortalText.tr(
                                                    language,
                                                    uk = "Святкова візуалізація (Календар свят)",
                                                    de = "Festtags-Visualisierung (Kalender)",
                                                    en = "Holiday Visuals (Calendar Auto-Theme)",
                                                    he = "עיצוב חגים אוטומטי לפי לוח שנה",
                                                    fr = "Visuels des fêtes (Calendrier auto)",
                                                    ru = "Праздничная визуализация (Календарь)"
                                                ),
                                                style = MaterialTheme.typography.titleMedium
                                            )
                                            Text(
                                                text = PortalText.tr(
                                                    language,
                                                    uk = "Автоматичне оформлення, власні свята, іконки та дати у календарі",
                                                    de = "Automatische Effekte, eigene Feste, Icons und Daten",
                                                    en = "Auto holiday effects, custom holidays, icons & calendar dates",
                                                    he = "אפקטים אוטומטיים, חגים מותאמים אישית ואייקונים",
                                                    fr = "Effets automatiques, fêtes personnalisées et icônes",
                                                    ru = "Авто-оформление, свои праздники, иконки и даты в календаре"
                                                ),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Switch(
                                            checked = draftHolidayEnabled,
                                            onCheckedChange = { draftHolidayEnabled = it },
                                            modifier = Modifier.testTag("admin_holiday_enabled_switch")
                                        )
                                    }

                                    Text(
                                        text = PortalText.tr(
                                            language,
                                            uk = "Зараз за календарем: ${detectedToday.badgeEmoji} ${detectedToday.title(language)} • Активно: $activeLabel",
                                            de = "Heute im Kalender: ${detectedToday.badgeEmoji} ${detectedToday.title(language)} • Aktiv: $activeLabel",
                                            en = "Today's calendar: ${detectedToday.badgeEmoji} ${detectedToday.title(language)} • Active: $activeLabel",
                                            he = "היום בלוח: ${detectedToday.badgeEmoji} ${detectedToday.title(language)} • פעיל: $activeLabel",
                                            fr = "Aujourd'hui : ${detectedToday.badgeEmoji} ${detectedToday.title(language)} • Actif : $activeLabel",
                                            ru = "Сейчас по календарю: ${detectedToday.badgeEmoji} ${detectedToday.title(language)} • Активно: $activeLabel"
                                        ),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )

                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        FilterChip(
                                            selected = draftHolidayMode == HOLIDAY_MODE_AUTO,
                                            enabled = draftHolidayEnabled,
                                            onClick = { draftHolidayMode = HOLIDAY_MODE_AUTO },
                                            label = {
                                                Text(
                                                    PortalText.tr(
                                                        language,
                                                        uk = "Авто (календар)",
                                                        de = "Auto (Kalender)",
                                                        en = "Auto (Calendar)",
                                                        he = "אוטומטי (לוח)",
                                                        fr = "Auto (Calendrier)",
                                                        ru = "Авто (календарь)"
                                                    )
                                                )
                                            },
                                            modifier = Modifier.testTag("holiday_mode_auto")
                                        )
                                        if (holidays.isEmpty()) {
                                            HolidayTheme.selectablePresets.forEach { preset ->
                                                FilterChip(
                                                    selected = draftHolidayMode == preset.code,
                                                    enabled = draftHolidayEnabled,
                                                    onClick = { draftHolidayMode = preset.code },
                                                    label = { Text("${preset.badgeEmoji} ${preset.title(language)}") },
                                                    modifier = Modifier.testTag("holiday_mode_${preset.code}")
                                                )
                                            }
                                        } else {
                                            holidays.forEach { item ->
                                                val key = item.selectionKey()
                                                FilterChip(
                                                    selected = draftHolidayMode.equals(key, ignoreCase = true),
                                                    enabled = draftHolidayEnabled,
                                                    onClick = { draftHolidayMode = key },
                                                    leadingIcon = if (item.customIconUri.isNotBlank()) {
                                                        {
                                                            CustomIconOrEmoji(
                                                                customIconUri = item.customIconUri,
                                                                fallbackEmoji = item.badgeEmoji,
                                                                contentDescription = item.displayTitle(language),
                                                                sizeDp = 18
                                                            )
                                                        }
                                                    } else {
                                                        null
                                                    },
                                                    label = {
                                                        val prefix = if (item.customIconUri.isNotBlank()) "" else "${item.badgeEmoji} "
                                                        Text("$prefix${item.displayTitle(language)}")
                                                    },
                                                    modifier = Modifier.testTag("holiday_mode_${item.id}")
                                                )
                                            }
                                        }
                                    }

                                    Button(
                                        onClick = {
                                            onSaveHolidaySettings(draftHolidayEnabled, draftHolidayMode)
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("admin_save_holiday_button")
                                    ) {
                                        Text(
                                            PortalText.tr(
                                                language,
                                                uk = "Зберегти налаштування свят",
                                                de = "Festtags-Einstellungen speichern",
                                                en = "Save Holiday Settings",
                                                he = "שמור הגדרות חגים",
                                                fr = "Enregistrer les paramètres des fêtes",
                                                ru = "Сохранить настройки праздников"
                                            )
                                        )
                                    }

                                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = PortalText.tr(
                                                language,
                                                uk = "Свята та іконки (${holidays.size})",
                                                de = "Feste & Icons (${holidays.size})",
                                                en = "Holidays & Icons (${holidays.size})",
                                                he = "חגים ואייקונים (${holidays.size})",
                                                fr = "Fêtes & Icônes (${holidays.size})",
                                                ru = "Праздники и иконки (${holidays.size})"
                                            ),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        OutlinedButton(
                                            onClick = {
                                                editingHoliday = null
                                                showHolidayDialog = true
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("add_holiday_button")
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                PortalText.tr(
                                                    language,
                                                    uk = "Додати свято",
                                                    de = "Hinzufügen",
                                                    en = "Add Holiday",
                                                    he = "הוסף חג",
                                                    fr = "Ajouter",
                                                    ru = "Добавить праздник"
                                                )
                                            )
                                        }
                                    }

                                    holidays.forEach { holidayItem ->
                                        Surface(
                                            onClick = { previewTarget = AdminPreviewTarget.Holiday(holidayItem) },
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("admin_holiday_card_${holidayItem.id}")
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
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    CustomIconOrEmoji(
                                                        customIconUri = holidayItem.customIconUri,
                                                        fallbackEmoji = holidayItem.badgeEmoji,
                                                        contentDescription = holidayItem.displayTitle(language),
                                                        sizeDp = 30
                                                    )
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = holidayItem.displayTitle(language),
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            fontWeight = FontWeight.Bold,
                                                            maxLines = 2,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Text(
                                                            text = "${holidayItem.dateRangeLabel()} • ${holidayItem.resolvedStyleTheme().title(language)}",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            maxLines = 2,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                    Switch(
                                                        checked = holidayItem.isEnabled,
                                                        onCheckedChange = { checked ->
                                                            onSaveHoliday(holidayItem.copy(isEnabled = checked))
                                                        },
                                                        modifier = Modifier.testTag("holiday_enabled_switch_${holidayItem.id}")
                                                    )
                                                }
                                                AdminRowActionBar(
                                                    language = language,
                                                    onPreview = { previewTarget = AdminPreviewTarget.Holiday(holidayItem) },
                                                    onEdit = {
                                                        editingHoliday = holidayItem
                                                        showHolidayDialog = true
                                                    },
                                                    onDelete = if (!holidayItem.isBuiltIn) {
                                                        { deletingHoliday = holidayItem }
                                                    } else {
                                                        null
                                                    },
                                                    previewTestTag = "preview_holiday_${holidayItem.id}",
                                                    editTestTag = "edit_holiday_${holidayItem.id}",
                                                    deleteTestTag = "delete_holiday_${holidayItem.id}"
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item(key = "lang_card") {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = PortalText.tr(
                                            language,
                                            uk = "Мова інтерфейсу (6 мов)",
                                            de = "Portal-Sprache (6 Sprachen)",
                                            en = "Portal Language (6 Languages)",
                                            he = "שפת הממשק (6 שפות)",
                                            fr = "Langue du portail (6 langues)",
                                            ru = "Язык интерфейса (6 языков)"
                                        ),
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        PortalLanguage.entries.forEach { langOption ->
                                            FilterChip(
                                                selected = language == langOption,
                                                onClick = { onSetLanguage(langOption) },
                                                label = { Text("${langOption.flag} ${langOption.nativeName}") }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item(key = "humor_timer_card") {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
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
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = PortalText.tr(
                                                    language,
                                                    uk = "Автозміна жартів по таймеру",
                                                    de = "Humor-Banner Timer",
                                                    en = "Auto-Rotate Humor Jokes",
                                                    he = "החלפת בדיחות אוטומטית",
                                                    fr = "Rotation auto des blagues",
                                                    ru = "Автосмена шуток по таймеру"
                                                ),
                                                style = MaterialTheme.typography.titleMedium
                                            )
                                            Text(
                                                text = PortalText.tr(
                                                    language,
                                                    uk = "Вмикайте або вимикайте зміну жартів і вибирайте інтервал",
                                                    de = "Automatischen Wechsel und Zeitintervall wählen",
                                                    en = "Toggle automatic rotation and pick interval",
                                                    he = "הפעל/כבה החלפה אוטומטית ובחר זמן",
                                                    fr = "Activer/désactiver et choisir l'intervalle",
                                                    ru = "Включайте или отключайте смену шуток и выбирайте тайминг"
                                                ),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Switch(
                                            checked = humorAutoRotate,
                                            onCheckedChange = onSetHumorAutoRotate,
                                            modifier = Modifier.testTag("admin_humor_autorotate_switch")
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        listOf(5, 10, 20, 30, 60).forEach { secs ->
                                            FilterChip(
                                                selected = humorIntervalSeconds == secs,
                                                enabled = humorAutoRotate,
                                                onClick = { onSetHumorIntervalSeconds(secs) },
                                                label = {
                                                    Text(
                                                        PortalText.tr(
                                                            language,
                                                            uk = "$secs сек",
                                                            de = "$secs Sek.",
                                                            en = "${secs}s",
                                                            he = "$secs שנ׳",
                                                            fr = "${secs}s",
                                                            ru = "$secs сек"
                                                        )
                                                    )
                                                },
                                                modifier = Modifier.testTag("humor_interval_${secs}s")
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                            Text(
                                                text = PortalText.tr(
                                                    language,
                                                    uk = "🆘 Кнопка «До зарплати 3 дні»",
                                                    de = "🆘 Button „3 Tage bis Gehalt“",
                                                    en = "🆘 “3 days to payday” button",
                                                    he = "🆘 כפתור «3 ימים למשכורת»",
                                                    fr = "🆘 Bouton « J-3 avant paie »",
                                                    ru = "🆘 Кнопка «До зарплати 3 дні»"
                                                ),
                                                style = MaterialTheme.typography.titleMedium
                                            )
                                            Text(
                                                text = PortalText.tr(
                                                    language,
                                                    uk = "Чіп-фільтр біля категорій: лише безкоштовне, пробники й розіграші",
                                                    de = "Filter-Chip: nur Gratisproben und Gewinnspiele",
                                                    en = "Filter chip: free samples and giveaways only",
                                                    he = "פילטר: דוגמיות חינם והגרלות בלבד",
                                                    fr = "Filtre : gratuits et concours uniquement",
                                                    ru = "Чип-фильтр у категорий: только бесплатное, пробники и розыгрыши"
                                                ),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Switch(
                                            checked = panicButtonEnabled,
                                            onCheckedChange = onSetPanicButtonEnabled,
                                            modifier = Modifier.testTag("admin_panic_button_switch")
                                        )
                                    }
                                }
                            }
                        }

                        item(key = "session_timer_card") {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = PortalText.tr(
                                            language,
                                            uk = "Таймер адмін-сесії",
                                            de = "Admin-Sitzungstimer",
                                            en = "Admin Session Timeout",
                                            he = "זמן סשן ניהול",
                                            fr = "Durée de session admin",
                                            ru = "Таймер сессии админ-панели"
                                        ),
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        listOf(5, 15, 30, 60, 0).forEach { mins ->
                                            FilterChip(
                                                selected = defaultSessionMinutes == mins,
                                                onClick = { onSetDefaultSessionDuration(mins) },
                                                label = {
                                                    Text(if (mins == 0) "∞" else "$mins min")
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item(key = "email_card") {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = PortalText.tr(
                                            language,
                                            uk = "Email адміна та відновлення",
                                            de = "Admin & Recovery E-Mail",
                                            en = "Admin & Recovery Email",
                                            he = "אימייל מנהל ושחזור",
                                            fr = "E-mail admin & récupération",
                                            ru = "Email администратора и восстановления"
                                        ),
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    OutlinedTextField(
                                        value = newEmailInput,
                                        onValueChange = { newEmailInput = it },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Button(
                                        onClick = {
                                            onUpdateEmail(newEmailInput) { ok, _ ->
                                                onShowMessage(
                                                    if (ok) {
                                                        PortalText.tr(language, "Email оновлено", "E-Mail aktualisiert", "Email updated", "האימייל עודכן", "E-mail mis à jour", "Email обновлён")
                                                    } else {
                                                        PortalText.tr(language, "Некоректний Email", "Ungültige E-Mail", "Invalid Email", "אימייל לא תקין", "E-mail invalide", "Некорректный Email")
                                                    }
                                                )
                                            }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary)
                                    ) {
                                        Text(
                                            PortalText.tr(language, "Зберегти Email", "E-Mail speichern", "Save Email", "שמור אימייל", "Enregistrer", "Сохранить Email"),
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }

                        item(key = "password_card") {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    var showAdminPassEdit by remember { mutableStateOf(false) }
                                    Text(
                                        text = PortalText.tr(language, "Змінити пароль", "Passwort ändern", "Change Password", "שינוי סיסמה", "Changer le mot de passe", "Сменить пароль"),
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    OutlinedTextField(
                                        value = currentPassInput,
                                        onValueChange = { currentPassInput = it },
                                        label = { Text(PortalText.tr(language, "Поточний пароль", "Aktuelles Passwort", "Current Password", "סיסמה נוכחית", "Mot de passe actuel", "Текущий пароль")) },
                                        trailingIcon = {
                                            IconButton(
                                                onClick = { showAdminPassEdit = !showAdminPassEdit },
                                                modifier = Modifier.minimumInteractiveComponentSize()
                                            ) {
                                                Icon(
                                                    if (showAdminPassEdit) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                                    contentDescription = null
                                                )
                                            }
                                        },
                                        visualTransformation = if (showAdminPassEdit) VisualTransformation.None else PasswordVisualTransformation(),
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = newPassInput,
                                        onValueChange = { newPassInput = it },
                                        label = { Text(PortalText.tr(language, "Новий пароль (мін. 6)", "Neues Passwort (min. 6)", "New Password (min. 6)", "סיסמה חדשה (מינ׳ 6)", "Nouveau mot de passe", "Новый пароль (мин. 6)")) },
                                        trailingIcon = {
                                            IconButton(
                                                onClick = { showAdminPassEdit = !showAdminPassEdit },
                                                modifier = Modifier.minimumInteractiveComponentSize()
                                            ) {
                                                Icon(
                                                    if (showAdminPassEdit) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                                    contentDescription = null
                                                )
                                            }
                                        },
                                        visualTransformation = if (showAdminPassEdit) VisualTransformation.None else PasswordVisualTransformation(),
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Button(
                                        onClick = {
                                            onChangePassword(currentPassInput, newPassInput) { ok, err ->
                                                if (ok) {
                                                    currentPassInput = ""
                                                    newPassInput = ""
                                                    onShowMessage(
                                                        PortalText.tr(language, "Пароль змінено", "Passwort geändert", "Password updated", "הסיסמה שונתה", "Mot de passe mis à jour", "Пароль успешно изменён")
                                                    )
                                                } else {
                                                    val msg = when (err) {
                                                        "PASSWORD_TOO_SHORT" -> PortalText.tr(language, "Мінімум 6 символів", "Mindestens 6 Zeichen", "At least 6 characters", "לפחות 6 תווים", "6 caractères minimum", "Минимум 6 символов")
                                                        else -> PortalText.tr(language, "Поточний пароль невірний", "Aktuelles Passwort falsch", "Wrong current password", "סיסמה נוכחית שגויה", "Mot de passe actuel incorrect", "Неверный текущий пароль")
                                                    }
                                                    onShowMessage(msg)
                                                }
                                            }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary)
                                    ) {
                                        Text(
                                            PortalText.tr(language, "Оновити пароль", "Passwort aktualisieren", "Update Password", "עדכן סיסמה", "Mettre à jour", "Обновить пароль"),
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }

                        item(key = "admin_settings_footer") {
                            YarovoyStudioFooter(language = language)
                        }
                    }
                }

                6 -> {
                    AdminFeedbackReviewTab(
                        language = language,
                        isGoogleSignedIn = isGoogleSignedIn,
                        googleEmail = googleEmail,
                        adminFeedbackState = adminFeedbackState,
                        localAdminFeedback = localAdminFeedback,
                        onReviewFeedback = onReviewFeedback,
                        onDeleteFeedback = onDeleteFeedback,
                        onShowMessage = onShowMessage
                    )
                }

                7 -> {
                    YaTechAdminTab(
                        language = language,
                        catalog = yaTechCatalog,
                        settings = yaTechSettings,
                        isSyncing = isYaTechSyncing,
                        onSaveSettings = onSaveYaTechSettings,
                        onSyncNow = onSyncYaTechNow,
                        onApproveAll = onApproveAllYaTech,
                        onSaveProduct = onSaveYaTechProduct,
                        onDeleteProduct = onDeleteYaTechProduct,
                        onSaveCategory = onSaveYaTechCategory,
                        onDeleteCategory = onDeleteYaTechCategory,
                        onSaveBrand = onSaveYaTechBrand,
                        onDeleteBrand = onDeleteYaTechBrand,
                        onEnsureBrand = onEnsureYaTechBrand,
                        onCopyPickedMedia = onCopyYaTechMedia,
                        onShowMessage = onShowMessage
                    )
                }
            }
        }
    }

    fbDraftDeal?.let { dealForFb ->
        FacebookPostDraftDialog(
            draft = FacebookPostFormatter.fromDeal(dealForFb),
            config = facebookConfig,
            language = language,
            onShowMessage = onShowMessage,
            onDismiss = { fbDraftDeal = null }
        )
    }

    if (showDealDialog) {
        AdminDealEditorDialog(
            initialDeal = editingDeal,
            language = language,
            onDismiss = { showDealDialog = false },
            onSave = { deal ->
                onSaveDeal(deal)
                showDealDialog = false
            },
            adminAiDraftState = adminAiDraftState,
            onGenerateAiCopy = onGenerateAdminDealCopy,
            onResetAiDraft = onResetAdminAiDraft
        )
    }

    if (showAdDialog) {
        AdminAdEditorDialog(
            initialAd = editingAd,
            language = language,
            onDismiss = { showAdDialog = false },
            onSave = { ad ->
                onSaveAd(ad)
                showAdDialog = false
                onShowMessage(
                    PortalText.tr(language, "Рекламу збережено", "Werbung gespeichert", "Ad saved", "המודעה נשמרה", "Publicité enregistrée", "Реклама сохранена")
                )
            }
        )
    }

    if (showPlanDialog) {
        AdminPricingPlanEditorDialog(
            initialPlan = editingPlan,
            language = language,
            onDismiss = { showPlanDialog = false },
            onSave = { plan ->
                onSavePricingPlan(plan)
                showPlanDialog = false
                onShowMessage(
                    PortalText.tr(language, "Тариф збережено", "Tarif gespeichert", "Pricing plan saved", "התוכנית נשמרה", "Tarif enregistré", "Тариф сохранён")
                )
            }
        )
    }

    if (editingOrder != null) {
        val currentOrder = editingOrder!!
        AdminAdOrderEditorDialog(
            order = currentOrder,
            language = language,
            startInPreview = startOrderInPreview,
            onDismiss = { editingOrder = null },
            onSaveOrderEdits = { updatedOrder ->
                onUpdateAdOrder(updatedOrder)
                editingOrder = updatedOrder
            },
            onApproveAndPublish = { orderId, editedAd ->
                onApproveEditedAdOrder(orderId, editedAd)
                editingOrder = null
            },
            onRejectOrder = { orderId ->
                onRejectAdOrder(orderId)
                editingOrder = null
            }
        )
    }

    if (deletingPlan != null) {
        AlertDialog(
            onDismissRequest = { deletingPlan = null },
            title = { Text(PortalText.tr(language, "Видалити тариф?", "Tarif löschen?", "Delete pricing plan?", "למחוק תוכנית?", "Supprimer ?", "Удалить тариф?")) },
            text = { Text(deletingPlan!!.title) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeletePricingPlan(deletingPlan!!.id)
                        deletingPlan = null
                    }
                ) {
                    Text(PortalText.tr(language, "Видалити", "Löschen", "Delete", "מחק", "Supprimer", "Удалить"), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingPlan = null }) {
                    Text(PortalText.tr(language, "Скасувати", "Abbrechen", "Cancel", "ביטול", "Annuler", "Отмена"))
                }
            }
        )
    }

    if (deletingDeal != null) {
        AlertDialog(
            onDismissRequest = { deletingDeal = null },
            title = { Text(PortalText.tr(language, "Видалити матеріал?", "Material löschen?", "Delete deal?", "למחוק מבצע?", "Supprimer ?", "Удалить материал?")) },
            text = { Text(deletingDeal!!.title) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteDeal(deletingDeal!!.id)
                        deletingDeal = null
                    }
                ) {
                    Text(PortalText.tr(language, "Видалити", "Löschen", "Delete", "מחק", "Supprimer", "Удалить"), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingDeal = null }) {
                    Text(PortalText.tr(language, "Скасувати", "Abbrechen", "Cancel", "ביטול", "Annuler", "Отмена"))
                }
            }
        )
    }

    if (deletingAd != null) {
        AlertDialog(
            onDismissRequest = { deletingAd = null },
            title = { Text(PortalText.tr(language, "Видалити рекламу?", "Werbung löschen?", "Delete ad?", "למחוק מודעה?", "Supprimer ?", "Удалить рекламу?")) },
            text = { Text(deletingAd!!.title) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteAd(deletingAd!!.id)
                        deletingAd = null
                    }
                ) {
                    Text(PortalText.tr(language, "Видалити", "Löschen", "Delete", "מחק", "Supprimer", "Удалить"), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingAd = null }) {
                    Text(PortalText.tr(language, "Скасувати", "Abbrechen", "Cancel", "ביטול", "Annuler", "Отмена"))
                }
            }
        )
    }

    if (showMenuDialog) {
        AdminMenuItemEditorDialog(
            initialItem = editingMenuItem,
            presetParentId = presetMenuParentId,
            topLevelMenus = menuItems.filter { it.parentId == null },
            categoryButtons = categoryButtons,
            language = language,
            onDismiss = { showMenuDialog = false },
            onSave = { item ->
                onSaveMenuItem(item)
                showMenuDialog = false
                onShowMessage(
                    PortalText.tr(language, "Меню збережено", "Menü gespeichert", "Menu saved", "התפריט נשמר", "Menu enregistré", "Меню сохранено")
                )
            }
        )
    }

    if (showCategoryDialog) {
        AdminCategoryButtonEditorDialog(
            initialButton = editingCategoryButton,
            language = language,
            onDismiss = { showCategoryDialog = false },
            onSave = { button ->
                onSaveCategoryButton(button)
                showCategoryDialog = false
                onShowMessage(
                    PortalText.tr(language, "Категорію оновлено", "Kategorie gespeichert", "Category updated", "הקטגוריה עודכנה", "Catégorie mise à jour", "Кнопка категории обновлена")
                )
            }
        )
    }

    if (deletingMenuItem != null) {
        AlertDialog(
            onDismissRequest = { deletingMenuItem = null },
            title = { Text(PortalText.tr(language, "Видалити пункт меню?", "Menüpunkt löschen?", "Delete menu item?", "למחוק פריט תפריט?", "Supprimer ?", "Удалить пункт меню?")) },
            text = { Text(deletingMenuItem!!.title) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteMenuItem(deletingMenuItem!!.id)
                        deletingMenuItem = null
                    }
                ) {
                    Text(PortalText.tr(language, "Видалити", "Löschen", "Delete", "מחק", "Supprimer", "Удалить"), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingMenuItem = null }) {
                    Text(PortalText.tr(language, "Скасувати", "Abbrechen", "Cancel", "ביטול", "Annuler", "Отмена"))
                }
            }
        )
    }

    if (deletingCategoryButton != null) {
        AlertDialog(
            onDismissRequest = { deletingCategoryButton = null },
            title = { Text(PortalText.tr(language, "Видалити кнопку категорії?", "Kategorie löschen?", "Delete category button?", "למחוק כפתור?", "Supprimer ?", "Удалить кнопку категории?")) },
            text = { Text(deletingCategoryButton!!.displayLabel(language)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteCustomCategoryButton(deletingCategoryButton!!.categoryKey)
                        deletingCategoryButton = null
                    }
                ) {
                    Text(PortalText.tr(language, "Видалити", "Löschen", "Delete", "מחק", "Supprimer", "Удалить"), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingCategoryButton = null }) {
                    Text(PortalText.tr(language, "Скасувати", "Abbrechen", "Cancel", "ביטול", "Annuler", "Отмена"))
                }
            }
        )
    }

    if (showSocialDialog) {
        AdminSocialChannelDialog(
            initialChannel = editingSocialChannel,
            language = language,
            onDismiss = { showSocialDialog = false },
            onSave = { channel ->
                onSaveSocialChannel(channel)
                showSocialDialog = false
                onShowMessage(
                    PortalText.tr(
                        language,
                        uk = "Соцмережу / месенджер збережено",
                        de = "Social / Messenger gespeichert",
                        en = "Social / Messenger saved",
                        he = "הערוץ נשמר",
                        fr = "Réseau enregistré",
                        ru = "Соцсеть / мессенджер сохранены"
                    )
                )
            }
        )
    }

    if (showHolidayDialog) {
        AdminHolidayEditorDialog(
            initialHoliday = editingHoliday,
            language = language,
            nextSortOrder = (holidays.maxOfOrNull { it.sortOrder } ?: 0) + 1,
            onDismiss = { showHolidayDialog = false },
            onSave = { holiday ->
                onSaveHoliday(holiday)
                showHolidayDialog = false
            }
        )
    }

    if (deletingHoliday != null) {
        AlertDialog(
            onDismissRequest = { deletingHoliday = null },
            title = {
                Text(
                    PortalText.tr(
                        language,
                        uk = "Видалити свято?",
                        de = "Feiertag löschen?",
                        en = "Delete holiday?",
                        he = "למחוק חג?",
                        fr = "Supprimer cette fête ?",
                        ru = "Удалить праздник?"
                    )
                )
            },
            text = { Text(deletingHoliday!!.displayTitle(language)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteCustomHoliday(deletingHoliday!!)
                        deletingHoliday = null
                    }
                ) {
                    Text(
                        PortalText.tr(language, "Видалити", "Löschen", "Delete", "מחק", "Supprimer", "Удалить"),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingHoliday = null }) {
                    Text(PortalText.tr(language, "Скасувати", "Abbrechen", "Cancel", "ביטול", "Annuler", "Отмена"))
                }
            }
        )
    }

    if (deletingSocialChannel != null) {
        AlertDialog(
            onDismissRequest = { deletingSocialChannel = null },
            title = {
                Text(
                    PortalText.tr(
                        language,
                        uk = "Видалити соцмережу / месенджер?",
                        de = "Kanal löschen?",
                        en = "Delete social channel?",
                        he = "למחוק ערוץ?",
                        fr = "Supprimer ce réseau ?",
                        ru = "Удалить соцсеть / мессенджер?"
                    )
                )
            },
            text = { Text(deletingSocialChannel!!.title) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteSocialChannel(deletingSocialChannel!!.id)
                        deletingSocialChannel = null
                    }
                ) {
                    Text(PortalText.tr(language, "Видалити", "Löschen", "Delete", "מחק", "Supprimer", "Удалить"), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingSocialChannel = null }) {
                    Text(PortalText.tr(language, "Скасувати", "Abbrechen", "Cancel", "ביטול", "Annuler", "Отмена"))
                }
            }
        )
    }

    if (previewingMenuItem != null) {
        val target = previewingMenuItem!!
        Dialog(
            onDismissRequest = { previewingMenuItem = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp, vertical = 14.dp),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                MenuItemDetailScreen(
                    menuItem = target,
                    language = language,
                    isPreview = true,
                    onBack = { previewingMenuItem = null },
                    onShowMessage = onShowMessage,
                    onEditFromPreview = {
                        previewingMenuItem = null
                        editingMenuItem = target
                        presetMenuParentId = target.parentId
                        showMenuDialog = true
                    },
                    onPublishFromPreview = {
                        onSaveMenuItem(target.copy(isPublished = true, isVisible = true))
                        previewingMenuItem = null
                        onShowMessage(
                            PortalText.tr(language, "Опубліковано в меню", "Im Menü veröffentlicht", "Published to menu", "פורסם בתפריט", "Publié dans le menu", "Опубликовано в меню")
                        )
                    }
                )
            }
        }
    }

    previewTarget?.let { target ->
        val enableLabel = PortalText.tr(language, "Увімкнути", "Aktivieren", "Enable", "הפעל", "Activer", "Включить")
        AdminItemPreviewDialog(
            target = target,
            language = language,
            allDeals = deals,
            activeAds = ads.filter { it.isActive },
            socialChannels = socialChannels,
            onDismiss = { previewTarget = null },
            onEdit = {
                previewTarget = null
                when (target) {
                    is AdminPreviewTarget.Deal -> {
                        editingDeal = target.item
                        showDealDialog = true
                    }
                    is AdminPreviewTarget.Ad -> {
                        editingAd = target.item
                        showAdDialog = true
                    }
                    is AdminPreviewTarget.PricingPlan -> {
                        editingPlan = target.item
                        showPlanDialog = true
                    }
                    is AdminPreviewTarget.CategoryButton -> {
                        editingCategoryButton = target.item
                        showCategoryDialog = true
                    }
                    is AdminPreviewTarget.SocialChannel -> {
                        editingSocialChannel = target.item
                        showSocialDialog = true
                    }
                    is AdminPreviewTarget.Holiday -> {
                        editingHoliday = target.item
                        showHolidayDialog = true
                    }
                    else -> Unit
                }
            },
            primaryActionLabel = when (target) {
                is AdminPreviewTarget.Deal -> PortalText.tr(language, "Опублікувати", "Veröffentlichen", "Publish", "פרסם", "Publier", "Опубликовать")
                is AdminPreviewTarget.CategoryButton,
                is AdminPreviewTarget.SocialChannel -> PortalText.tr(language, "Показати", "Anzeigen", "Show", "הצג", "Afficher", "Показать")
                else -> enableLabel
            },
            onPrimaryAction = {
                when (target) {
                    is AdminPreviewTarget.Deal -> onSaveDeal(target.item.copy(isPublished = true))
                    is AdminPreviewTarget.Ad -> onSaveAd(target.item.copy(isActive = true))
                    is AdminPreviewTarget.PricingPlan -> onSavePricingPlan(target.item.copy(isActive = true))
                    is AdminPreviewTarget.CategoryButton -> onSaveCategoryButton(target.item.copy(isVisible = true))
                    is AdminPreviewTarget.SocialChannel -> onSaveSocialChannel(target.item.copy(isVisible = true))
                    is AdminPreviewTarget.Holiday -> onSaveHoliday(target.item.copy(isEnabled = true))
                    else -> Unit
                }
                previewTarget = null
                onShowMessage(
                    PortalText.tr(language, "Оновлено", "Aktualisiert", "Updated", "עודכן", "Mis à jour", "Обновлено")
                )
            },
            onShowMessage = onShowMessage
        )
    }
}

@Composable
private fun StatChipCard(
    title: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = accent
            )
        }
    }
}

@Composable
internal fun AdminDealRow(
    deal: DealEntity,
    language: PortalLanguage,
    onPreview: () -> Unit,
    onTogglePublish: () -> Unit,
    onToggleLinkApproval: () -> Unit,
    onRevertLink: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onCreateFacebookPost: () -> Unit = {}
) {
    val category = DealCategory.fromName(deal.category)
    val hasBackupLink = deal.previousTargetUrl.isNotBlank() &&
        !deal.previousTargetUrl.trim().equals(deal.targetUrl.trim(), ignoreCase = true)
    Surface(
        onClick = onPreview,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_deal_card_${deal.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${category.label(language)} • ${deal.brandName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldSecondary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = deal.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = if (deal.isLinkApproved) {
                                EmeraldSecondary.copy(alpha = 0.14f)
                            } else {
                                CoralPrimary.copy(alpha = 0.14f)
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (deal.isLinkApproved) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = if (deal.isLinkApproved) EmeraldSecondary else CoralPrimary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = if (deal.isLinkApproved) {
                                        PortalText.tr(language, "Посилання відкрито", "Link aktiv", "Link active", "קישור פתוח", "Lien actif", "Ссылка открыта")
                                    } else {
                                        PortalText.tr(language, "На перевірці", "Prüfung", "Link locked", "בבדיקה", "En attente", "На проверке")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (deal.isLinkApproved) EmeraldSecondary else CoralPrimary
                                )
                            }
                        }
                        Text(
                            text = "${deal.viewsCount} ${PortalText.tr(language, "перегл.", "Aufrufe", "views", "צפיות", "vues", "просм.")} • " +
                                if (deal.isPublished) "Live" else "Draft",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (hasBackupLink) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${PortalText.tr(language, "Неактивна", "Inaktiv", "Inactive", "לא פעיל", "Inactif", "Неактивна")}: ${deal.previousTargetUrl}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Switch(checked = deal.isPublished, onCheckedChange = { onTogglePublish() })
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onToggleLinkApproval,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("toggle_deal_link_approval_${deal.id}")
                ) {
                    Icon(
                        imageVector = if (deal.isLinkApproved) Icons.Rounded.Lock else Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = if (deal.isLinkApproved) CoralPrimary else EmeraldSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (deal.isLinkApproved) {
                            PortalText.tr(language, "Закрити перехід", "Link sperren", "Lock link", "נעל קישור", "Bloquer", "Закрыть переход")
                        } else {
                            PortalText.tr(language, "Схвалити посилання", "Link freigeben", "Approve link", "אשר קישור", "Valider", "Одобрить ссылку")
                        },
                        maxLines = 1
                    )
                }
                OutlinedButton(
                    onClick = onCreateFacebookPost,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("fb_post_deal_${deal.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        tint = Color(0xFF1877F2),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = PortalText.tr(language, "Пост FB", "FB-Post", "FB Post", "פוסט FB", "Post FB", "Пост FB"),
                        maxLines = 1
                    )
                }
                if (hasBackupLink) {
                    OutlinedButton(
                        onClick = onRevertLink,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("revert_deal_link_${deal.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Restore,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = PortalText.tr(language, "Повернути минулу", "Alten Link zurück", "Revert link", "שחזר קודם", "Rétablir", "Вернуть прошлую"),
                            maxLines = 1
                        )
                    }
                }
            }
            AdminRowActionBar(
                language = language,
                onPreview = onPreview,
                onEdit = onEdit,
                onDelete = onDelete,
                previewTestTag = "preview_deal_${deal.id}",
                editTestTag = "edit_deal_${deal.id}",
                deleteTestTag = "delete_deal_${deal.id}"
            )
        }
    }
}

@Composable
private fun AdminAdRow(
    ad: AdPlacementEntity,
    language: PortalLanguage,
    onPreview: () -> Unit,
    onToggleActive: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val type = AdType.fromName(ad.adType)
    val slot = AdPlacementSlot.fromName(ad.slot)
    val now = System.currentTimeMillis()
    val timerLabel = formatAdRemainingLabel(ad.expiresAtMillis, now, language)

    Surface(
        onClick = onPreview,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_ad_card_${ad.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${type.label(language)} • ⏱ $timerLabel",
                        style = MaterialTheme.typography.labelMedium,
                        color = CoralPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = ad.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${slot.label(language)} • ${ad.clicksCount} ${PortalText.tr(language, "кліків", "Klicks", "clicks", "לחיצות", "clics", "кликов")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = ad.isActive, onCheckedChange = { onToggleActive() })
            }
            AdminRowActionBar(
                language = language,
                onPreview = onPreview,
                onEdit = onEdit,
                onDelete = onDelete,
                previewTestTag = "preview_ad_${ad.id}",
                editTestTag = "edit_ad_${ad.id}",
                deleteTestTag = "delete_ad_${ad.id}"
            )
        }
    }
}

@Composable
private fun AdminPricingPlanRow(
    plan: AdPricingPlanEntity,
    language: PortalLanguage,
    onPreview: () -> Unit,
    onToggleActive: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val unit = AdDurationUnit.fromName(plan.durationUnit)
    Surface(
        onClick = onPreview,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_plan_card_${plan.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = plan.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${plan.priceUah}₴ • €${plan.priceEur} • $${plan.priceUsd} • ${plan.priceBtc}₿",
                        style = MaterialTheme.typography.bodySmall,
                        color = EmeraldSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${AdPlacementSlot.fromName(plan.slot).label(language)} • ${
                            if (unit == AdDurationUnit.UNLIMITED) "∞" else "${plan.durationValue} ${unit.label(language)}"
                        }",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = plan.isActive, onCheckedChange = { onToggleActive() })
            }
            AdminRowActionBar(
                language = language,
                onPreview = onPreview,
                onEdit = onEdit,
                onDelete = onDelete,
                previewTestTag = "preview_pricing_plan_${plan.id}",
                editTestTag = "edit_pricing_plan_${plan.id}",
                deleteTestTag = "delete_pricing_plan_${plan.id}"
            )
        }
    }
}

@Composable
private fun AdminAdOrderRow(
    order: AdOrderEntity,
    language: PortalLanguage,
    onPreview: () -> Unit,
    onEdit: () -> Unit,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    val status = AdOrderStatus.fromName(order.status)
    val currency = AdCurrency.fromCode(order.currency)
    val unit = AdDurationUnit.fromName(order.durationUnit)
    val slot = AdPlacementSlot.fromName(order.slot)
    val badgeColor = when (status) {
        AdOrderStatus.PENDING -> AmberGold
        AdOrderStatus.APPROVED -> EmeraldSecondary
        AdOrderStatus.REJECTED -> MaterialTheme.colorScheme.error
    }

    Surface(
        onClick = onPreview,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_order_card_${order.id}")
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
                        text = "${order.companyName} (${order.advertiserEmail})",
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldSecondary
                    )
                    Text(
                        text = order.adTitle.ifBlank { order.planTitle },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onPreview,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("preview_order_${order.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Visibility,
                            contentDescription = PortalText.tr(
                                language,
                                uk = "Перегляд перед публікацією",
                                de = "Vorschau",
                                en = "Preview ad",
                                he = "תצוגה מקדימה",
                                fr = "Aperçu",
                                ru = "Предпросмотр"
                            ),
                            tint = CoralPrimary
                        )
                    }
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("edit_order_${order.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = PortalText.tr(
                                language,
                                uk = "Редагувати заявку",
                                de = "Bearbeiten",
                                en = "Edit order",
                                he = "ערוך הזמנה",
                                fr = "Modifier",
                                ru = "Редактировать заявку"
                            ),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${order.planTitle} • ${slot.label(language)} • ${currency.formatAmount(order.quotedPrice)} • ${
                        if (unit == AdDurationUnit.UNLIMITED) "∞" else "${order.durationValue} ${unit.label(language)}"
                    }",
                    style = MaterialTheme.typography.bodySmall,
                    color = CoralPrimary,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = badgeColor.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, badgeColor)
                ) {
                    Text(
                        text = status.label(language),
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            if (order.adTextHeadline.isNotBlank() || order.adTextBody.isNotBlank() || order.targetUrl.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (order.adTextHeadline.isNotBlank()) {
                            Text(
                                text = order.adTextHeadline,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (order.adTextBody.isNotBlank()) {
                            Text(
                                text = order.adTextBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (order.targetUrl.isNotBlank()) {
                            Text(
                                text = order.targetUrl,
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onPreview,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("order_row_preview_btn_${order.id}")
                ) {
                    Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = PortalText.tr(language, "Прев'ю", "Vorschau", "Preview", "תצוגה", "Aperçu", "Превью"),
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                OutlinedButton(
                    onClick = onEdit,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("order_row_edit_btn_${order.id}")
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = PortalText.tr(language, "Змінити", "Ändern", "Edit", "ערוך", "Modifier", "Править"),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            if (status == AdOrderStatus.PENDING) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onApprove,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("approve_ad_order_${order.id}")
                    ) {
                        Text(
                            PortalText.tr(language, "Схвалити і запустити", "Freigeben", "Approve & Launch", "אשר והפעל", "Approuver", "Одобрить и запустить"),
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    OutlinedButton(
                        onClick = onReject,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("reject_ad_order_${order.id}")
                    ) {
                        Text(
                            PortalText.tr(language, "Відхилити", "Ablehnen", "Reject", "דחה", "Rejeter", "Отклонить"),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminCategoryButtonRow(
    button: CategoryButtonEntity,
    language: PortalLanguage,
    onPreview: () -> Unit,
    onToggleVisible: () -> Unit,
    onEdit: () -> Unit,
    onDelete: (() -> Unit)?
) {
    Surface(
        onClick = onPreview,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_cat_btn_card_${button.categoryKey}")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (button.customIconUri.isNotBlank()) {
                    CustomIconOrEmoji(
                        customIconUri = button.customIconUri,
                        fallbackEmoji = "",
                        contentDescription = button.displayLabel(language),
                        sizeDp = 26
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = button.displayLabel(language),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (button.isBuiltIn) {
                            "${button.categoryKey}${if (button.customLabel.isNotBlank()) " • renamed" else ""}"
                        } else {
                            "Custom • ${button.filterKeyword.ifBlank { "all" }}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = button.isVisible, onCheckedChange = { onToggleVisible() })
            }
            AdminRowActionBar(
                language = language,
                onPreview = onPreview,
                onEdit = onEdit,
                onDelete = onDelete,
                previewTestTag = "preview_cat_btn_${button.categoryKey}",
                editTestTag = "edit_cat_btn_${button.categoryKey}",
                deleteTestTag = "delete_cat_btn_${button.categoryKey}"
            )
        }
    }
}

@Composable
private fun AdminMenuHierarchyCard(
    parent: MenuItemEntity,
    children: List<MenuItemEntity>,
    language: PortalLanguage,
    onAddSubmenu: () -> Unit,
    onPreview: (MenuItemEntity) -> Unit,
    onToggleVisible: (MenuItemEntity) -> Unit,
    onEdit: (MenuItemEntity) -> Unit,
    onDelete: (MenuItemEntity) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_menu_card_${parent.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onPreview(parent) },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomIconOrEmoji(
                    customIconUri = parent.customIconUri,
                    fallbackEmoji = MenuIconKey.fromName(parent.iconKey).emoji,
                    contentDescription = parent.title,
                    sizeDp = 26
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = parent.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${MenuActionType.fromName(parent.actionType).label(language)} • " +
                            if (parent.isPublished && parent.isVisible) "Live" else "Draft",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (parent.isPublished && parent.isVisible) EmeraldSecondary else CoralPrimary
                    )
                }
                Switch(
                    checked = parent.isPublished && parent.isVisible,
                    onCheckedChange = { onToggleVisible(parent) }
                )
            }
            AdminRowActionBar(
                language = language,
                onPreview = { onPreview(parent) },
                onEdit = { onEdit(parent) },
                onDelete = { onDelete(parent) },
                previewTestTag = "preview_menu_${parent.id}",
                editTestTag = "edit_menu_${parent.id}",
                deleteTestTag = "delete_menu_${parent.id}"
            )

            if (children.isNotEmpty()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                children.forEach { child ->
                    Surface(
                        onClick = { onPreview(child) },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 8.dp)
                            .testTag("admin_submenu_card_${child.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SubdirectoryArrowRight,
                                    contentDescription = null,
                                    tint = CoralPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                CustomIconOrEmoji(
                                    customIconUri = child.customIconUri,
                                    fallbackEmoji = MenuIconKey.fromName(child.iconKey).emoji,
                                    contentDescription = child.title,
                                    sizeDp = 22
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = child.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = buildString {
                                            append(if (child.isPublished && child.isVisible) "Live" else "Draft")
                                            if (child.imageUri.isNotBlank()) append(" • 🖼")
                                            val desc = child.actionValue.ifBlank {
                                                MenuActionType.fromName(child.actionType).label(language)
                                            }
                                            append(" • $desc")
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (child.isPublished && child.isVisible) {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        } else {
                                            CoralPrimary
                                        },
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Switch(
                                    checked = child.isPublished && child.isVisible,
                                    onCheckedChange = { onToggleVisible(child) }
                                )
                            }
                            AdminRowActionBar(
                                language = language,
                                onPreview = { onPreview(child) },
                                onEdit = { onEdit(child) },
                                onDelete = { onDelete(child) },
                                previewTestTag = "preview_submenu_${child.id}",
                                editTestTag = "edit_submenu_${child.id}",
                                deleteTestTag = "delete_submenu_${child.id}"
                            )
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = onAddSubmenu,
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_submenu_to_${parent.id}")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    PortalText.tr(
                        language,
                        uk = "Додати підменю до «${parent.title}»",
                        de = "Untermenü hinzufügen",
                        en = "Add Submenu",
                        he = "הוסף תת-תפריט",
                        fr = "Ajouter sous-menu",
                        ru = "Добавить подменю в «${parent.title}»"
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun AdminSocialChannelRow(
    channel: SocialChannelEntity,
    language: PortalLanguage,
    onPreview: () -> Unit,
    onToggleVisible: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val platform = SocialPlatformKey.fromName(channel.platformKey)
    val type = SocialChannelType.fromName(channel.channelType)
    val (accentColor, icon) = socialPlatformStyle(platform)

    Surface(
        onClick = onPreview,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_social_card_${channel.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (channel.customIconUri.isNotBlank()) {
                    CustomIconOrEmoji(
                        customIconUri = channel.customIconUri,
                        fallbackEmoji = "",
                        contentDescription = channel.title,
                        sizeDp = 32
                    )
                } else {
                    Icon(
                        imageVector = icon,
                        contentDescription = channel.title,
                        tint = accentColor,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = channel.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (channel.subtitle.isNotBlank()) {
                        Text(
                            text = channel.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (channel.url.isNotBlank()) {
                        Text(
                            text = channel.url,
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Switch(
                    checked = channel.isVisible,
                    onCheckedChange = { onToggleVisible() },
                    modifier = Modifier.testTag("toggle_social_${channel.id}")
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = accentColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = type.label(language),
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                if (channel.callsOnly) {
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = AmberGold.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, AmberGold)
                    ) {
                        Text(
                            text = PortalText.tr(language, "Тільки дзвінки", "Nur Anrufe", "Calls Only", "שיחות בלבד", "Appels seuls", "Только звонки"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            AdminRowActionBar(
                language = language,
                onPreview = onPreview,
                onEdit = onEdit,
                onDelete = onDelete,
                previewTestTag = "preview_social_${channel.id}",
                editTestTag = "edit_social_${channel.id}",
                deleteTestTag = "delete_social_${channel.id}"
            )
        }
    }
}
