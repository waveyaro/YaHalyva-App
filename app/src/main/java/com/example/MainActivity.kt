package com.example

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.AdminPreferencesRepository
import com.example.data.local.ApkAutoUpdater
import com.example.data.local.YaHalyavaDatabase
import com.example.data.local.YaHalyavaRepository
import com.example.data.local.YaTechRepository
import com.example.data.model.DealCategory
import com.example.data.model.HOLIDAY_MODE_AUTO
import com.example.data.model.HolidayTheme
import com.example.data.model.LOCAL_FEEDBACK_ID_PREFIX
import com.example.data.model.ThemeMode
import com.example.fcm.CloudAlertCategory
import com.example.fcm.YaHalyavaNotificationHelper
import com.example.firebase.CloudAlertsRepository
import com.example.firebase.CloudBookmarksRepository
import com.example.firebase.FeedbackEntry
import com.example.firebase.FeedbackRepository
import com.example.firebase.HunterBadgeProfile
import com.example.firebase.HunterQuizRepository
import com.example.firebase.PersonalizedAlert
import com.example.firebase.PortalCloudContentRepository
import com.example.firebase.SiteBroadcastAlert
import com.example.firebase.YaHalyavaAnalytics
import com.example.firebase.attemptAutoSignIn
import com.example.firebase.authStateFlow
import com.example.firebase.configureAppCheck
import com.example.firebase.isFirebaseAuthConfigured
import com.example.firebase.safeCreateCredentialManager
import com.example.firebase.safeFirebaseAuth
import com.example.firebase.signOutGoogle
import com.example.ui.AiAssistantViewModel
import com.example.ui.CloudAlertsViewModel
import com.example.ui.CloudStreamState
import com.example.ui.FeedbackViewModel
import com.example.ui.HunterQuizViewModel
import com.example.ui.PortalText
import com.example.ui.SmartSearchViewModel
import com.example.ui.YaHalyavaViewModel
import com.example.ui.components.AiAssistantDialog
import com.example.ui.components.CloudAlertsDialog
import com.example.ui.components.ContentProtectionFlagEffect
import com.example.ui.components.ContentProtectionWatermark
import com.example.ui.components.HolidayVisualOverlay
import com.example.ui.components.PortalMenuSheet
import com.example.ui.components.SmartSearchDialog
import com.example.ui.components.SupportHelpFab
import com.example.ui.components.SupportHelpSheet
import com.example.ui.components.YaHalyavaStartupSplash
import com.example.ui.screens.AdPricingAndOrderScreen
import com.example.ui.screens.AdminAuthScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AdvertiserCabinetScreen
import com.example.ui.screens.DealDetailScreen
import com.example.ui.screens.FeedbackScreen
import com.example.ui.screens.HumanitarianAidScreen
import com.example.ui.screens.HunterQuizScreen
import com.example.ui.screens.MenuItemDetailScreen
import com.example.ui.screens.PortalHomeScreen
import com.example.ui.screens.LegalDocType
import com.example.ui.screens.LegalInfoScreen
import com.example.ui.screens.LocalOpenLegalDoc
import com.example.ui.screens.SavedDealsScreen
import com.example.ui.screens.UserCabinetScreen
import com.example.ui.screens.YaGameScreen
import com.example.ui.screens.YaTechScreen
import com.example.ui.theme.YaHalyavaTheme
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import com.microsoft.clarity.Clarity
import com.microsoft.clarity.ClarityConfig
import com.microsoft.clarity.models.LogLevel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

object Routes {
    const val HOME = "portal_home"
    const val SAVED = "saved_deals"
    const val HUMANITARIAN_AID = "humanitarian_aid"
    const val YATECH = "yatech_catalog"
    const val YAGAME = "yagame_hub"
    const val DETAIL = "deal_detail/{dealId}"
    const val MENU_DETAIL = "menu_detail/{menuId}"
    const val ADMIN = "admin_panel"
    const val AD_PRICING = "ad_pricing"
    const val ADVERTISER_CABINET = "advertiser_cabinet"
    const val USER_CABINET = "user_cabinet"
    const val FEEDBACK = "feedback"
    const val HUNTER_QUIZ = "hunter_quiz"
    const val LEGAL = "legal/{docType}"

    fun detail(dealId: Long): String = "deal_detail/$dealId"
    fun menuDetail(menuId: Long): String = "menu_detail/$menuId"
    fun legal(docType: String): String = "legal/$docType"
}

class MainActivity : ComponentActivity() {
    private val pendingOpenAlerts = mutableStateOf(false)
    private val pendingOpenDealId = mutableStateOf<Long?>(null)
    private val pendingDeepLinkRoute = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        YaHalyavaApplication.logStartupStage("main_activity_on_create")
        runCatching { configureAppCheck(this, intent) }
            .onFailure { YaHalyavaApplication.recordNonFatal("configureAppCheck", it) }
        YaHalyavaApplication.logStartupStage("app_check_done")
        runCatching { YaHalyavaNotificationHelper.ensureNotificationChannels(this) }
            .onFailure { YaHalyavaApplication.recordNonFatal("ensureNotificationChannels", it) }
        // Microsoft Clarity Android (rollback 13-52)
        runCatching {
            val clarityConfig = ClarityConfig(
                projectId = "zx1p995pms",
                logLevel = LogLevel.None
            )
            Clarity.initialize(applicationContext, clarityConfig)
        }.onFailure { YaHalyavaApplication.recordNonFatal("clarityInit", it) }
        runCatching { enableEdgeToEdge() }
            .onFailure { YaHalyavaApplication.recordNonFatal("enableEdgeToEdge", it) }
        handleNotificationIntent(intent)
        YaHalyavaApplication.logStartupStage("room_and_prefs_init")

        val db = YaHalyavaDatabase.getInstance(applicationContext)
        val repository = YaHalyavaRepository(
            db.dealDao(),
            db.adPlacementDao(),
            db.menuDao(),
            db.advertisingDao(),
            db.socialChannelDao(),
            db.userCommunityDao(),
            db.holidayDao()
        )
        val adminPrefs = AdminPreferencesRepository(applicationContext)

        setContent {
            val vm: YaHalyavaViewModel = viewModel(
                factory = YaHalyavaViewModel.Factory(repository, adminPrefs)
            )
            val themeMode by vm.themeMode.collectAsStateWithLifecycle()
            val language by vm.language.collectAsStateWithLifecycle()
            val activeHoliday by vm.activeHoliday.collectAsStateWithLifecycle()
            val openAlertsSignal by pendingOpenAlerts
            val openDealIdSignal by pendingOpenDealId
            val deepLinkRouteSignal by pendingDeepLinkRoute

            val isDarkTheme = when (themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            val layoutDirection = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

            CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                YaHalyavaTheme(
                    darkTheme = isDarkTheme,
                    activeHoliday = activeHoliday
                ) {
                    YaHalyavaApp(
                        viewModel = vm,
                        adminPrefs = adminPrefs,
                        isDarkTheme = isDarkTheme,
                        openAlertsSignal = openAlertsSignal,
                        onConsumeOpenAlertsSignal = { pendingOpenAlerts.value = false },
                        openDealIdSignal = openDealIdSignal,
                        onConsumeOpenDealIdSignal = { pendingOpenDealId.value = null },
                        deepLinkRouteSignal = deepLinkRouteSignal,
                        onConsumeDeepLinkRouteSignal = { pendingDeepLinkRoute.value = null }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        ApkAutoUpdater.setForegroundActivity(this)
    }

    override fun onPause() {
        ApkAutoUpdater.setForegroundActivity(null)
        super.onPause()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(intent: Intent?) {
        if (intent == null) return
        if (intent.getBooleanExtra(YaHalyavaNotificationHelper.EXTRA_OPEN_ALERTS, false)) {
            val dealId = intent.getLongExtra(YaHalyavaNotificationHelper.EXTRA_DEAL_ID, 0L)
            if (dealId > 0L) {
                pendingOpenDealId.value = dealId
            } else {
                pendingOpenAlerts.value = true
            }
            intent.removeExtra(YaHalyavaNotificationHelper.EXTRA_OPEN_ALERTS)
            return
        }
        if (intent.action == Intent.ACTION_VIEW) {
            val uri = intent.data ?: return
            if (uri.scheme == "https" && uri.host.equals("yahalyva.pp.ua", ignoreCase = true)) {
                val path = (uri.path ?: "").lowercase()
                val frag = (uri.fragment ?: "").lowercase()
                val refCode = uri.getQueryParameter("ref")
                if (!refCode.isNullOrBlank()) {
                    val scope = when {
                        frag.contains("yatech") || path.startsWith("/yatech") || path.startsWith("/tech/") -> {
                            when {
                                !uri.getQueryParameter("product").isNullOrBlank() -> "YATECH_PRODUCT"
                                !uri.getQueryParameter("brand").isNullOrBlank() -> "YATECH_BRAND"
                                else -> "YATECH_CATALOG"
                            }
                        }
                        else -> "PORTAL"
                    }
                    val itemRef = uri.getQueryParameter("product") ?: uri.getQueryParameter("brand") ?: path
                    lifecycleScope.launch {
                        com.example.firebase.GrowthAffiliateRepository.captureIncomingRefCode(
                            applicationContext,
                            refCode,
                            scope,
                            itemRef
                        )
                    }
                }
                pendingDeepLinkRoute.value = when {
                    frag.contains("yatech") || path.startsWith("/yatech") || path.startsWith("/tech/") -> Routes.YATECH
                    frag.contains("aid") || frag.contains("dopomoha") || path.startsWith("/aid") -> Routes.HUMANITARIAN_AID
                    frag.contains("yagame") || path.startsWith("/games/") -> Routes.YAGAME
                    else -> Routes.HOME
                }
            }
        }
    }
}

@Composable
fun YaHalyavaApp(
    viewModel: YaHalyavaViewModel,
    adminPrefs: AdminPreferencesRepository,
    isDarkTheme: Boolean,
    openAlertsSignal: Boolean = false,
    onConsumeOpenAlertsSignal: () -> Unit = {},
    openDealIdSignal: Long? = null,
    onConsumeOpenDealIdSignal: () -> Unit = {},
    deepLinkRouteSignal: String? = null,
    onConsumeDeepLinkRouteSignal: () -> Unit = {}
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val appContext = context.applicationContext
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) {
        runCatching { safeCreateCredentialManager(context) }
            .onFailure { YaHalyavaApplication.recordNonFatal("createCredentialManager", it) }
            .getOrNull()
    }
    val firebaseAuth = remember(appContext) {
        runCatching { safeFirebaseAuth(appContext) }
            .onFailure { YaHalyavaApplication.recordNonFatal("safeFirebaseAuth", it) }
            .getOrNull()
    }
    val isFirebaseAuthReady = remember(appContext, firebaseAuth) {
        firebaseAuth != null && isFirebaseAuthConfigured(appContext)
    }
    var returnToFeedbackAfterAuth by rememberSaveable { mutableStateOf(false) }
    var userCabinetInitialTab by rememberSaveable { mutableIntStateOf(0) }
    var userCabinetTabNonce by rememberSaveable { mutableIntStateOf(0) }
    var userCabinetInitialSubTab by rememberSaveable { mutableIntStateOf(0) }
    var userCabinetSubTabNonce by rememberSaveable { mutableIntStateOf(0) }
    var openSubmissionOnCabinetLaunch by rememberSaveable { mutableStateOf(false) }

    val firebaseUserFlow = remember(firebaseAuth) {
        firebaseAuth?.authStateFlow() ?: flowOf<FirebaseUser?>(null)
    }
    val firebaseUser by firebaseUserFlow
        .collectAsStateWithLifecycle(initialValue = firebaseAuth?.currentUser)

    LaunchedEffect(firebaseUser?.uid) {
        YaHalyavaApplication.setUserContext(firebaseUser?.uid)
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.onAppResumed()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        YaHalyavaApplication.logStartupStage("compose_first_launched_effect")
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {},
            onUnauthenticated = {},
            scope = scope
        )
    }

    val language by viewModel.language.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val activeHoliday by viewModel.activeHoliday.collectAsStateWithLifecycle()
    val activeHolidayState by viewModel.activeHolidayState.collectAsStateWithLifecycle()
    val allHolidaysAdmin by viewModel.allHolidaysForAdmin.collectAsStateWithLifecycle()
    val holidayEffectsEnabled by viewModel.holidayEffectsEnabled.collectAsStateWithLifecycle()
    val holidayOverrideMode by viewModel.holidayOverrideMode.collectAsStateWithLifecycle()
    val jokeIndex by viewModel.jokeIndex.collectAsStateWithLifecycle()
    val humorAutoRotate by viewModel.humorAutoRotate.collectAsStateWithLifecycle()
    val humorIntervalSeconds by viewModel.humorIntervalSeconds.collectAsStateWithLifecycle()
    val panicButtonEnabled by viewModel.panicButtonEnabled.collectAsStateWithLifecycle()
    val isPanicModeActive by viewModel.isPanicModeActive.collectAsStateWithLifecycle()
    val panicQuoteIndex by viewModel.panicQuoteIndex.collectAsStateWithLifecycle()
    val selectedCategoryKey by viewModel.selectedCategoryKey.collectAsStateWithLifecycle()
    val visibleCategoryButtons by viewModel.visibleCategoryButtons.collectAsStateWithLifecycle()
    val visibleMenuItems by viewModel.visibleMenuItems.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val filteredDeals by viewModel.filteredDeals.collectAsStateWithLifecycle()
    val featuredDeals by viewModel.featuredDeals.collectAsStateWithLifecycle()
    val bookmarkedDeals by viewModel.bookmarkedDeals.collectAsStateWithLifecycle()
    val activeAds by viewModel.activeAds.collectAsStateWithLifecycle()
    val adFeedConfig by viewModel.adFeedConfig.collectAsStateWithLifecycle()
    val yaGameConfig by viewModel.yaGameConfig.collectAsStateWithLifecycle()
    val facebookConfig by viewModel.facebookConfig.collectAsStateWithLifecycle()
    var isPlayingFullScreenGame by rememberSaveable { mutableStateOf(false) }
    val activePricingPlans by viewModel.activePricingPlans.collectAsStateWithLifecycle()
    val currentAdvertiser by viewModel.currentAdvertiser.collectAsStateWithLifecycle()
    val advertiserOrders by viewModel.advertiserOrders.collectAsStateWithLifecycle()
    val advertiserAuthErrorKey by viewModel.advertiserAuthErrorKey.collectAsStateWithLifecycle()
    val advertiserRecoveryState by viewModel.advertiserRecoveryState.collectAsStateWithLifecycle()

    val isAdminAuthenticated by viewModel.isAdminAuthenticated.collectAsStateWithLifecycle()
    val sessionRemainingSeconds by viewModel.sessionRemainingSeconds.collectAsStateWithLifecycle()
    val defaultSessionMinutes by viewModel.defaultSessionMinutes.collectAsStateWithLifecycle()
    val adminEmail by viewModel.adminEmail.collectAsStateWithLifecycle()
    val authErrorKey by viewModel.authErrorKey.collectAsStateWithLifecycle()
    val recoveryState by viewModel.recoveryState.collectAsStateWithLifecycle()
    val allDealsAdmin by viewModel.allDealsForAdmin.collectAsStateWithLifecycle()
    val allAdsAdmin by viewModel.allAdsForAdmin.collectAsStateWithLifecycle()
    val allPricingPlansAdmin by viewModel.allPricingPlansForAdmin.collectAsStateWithLifecycle()
    val allAdOrdersAdmin by viewModel.allAdOrdersForAdmin.collectAsStateWithLifecycle()
    val allMenuItemsAdmin by viewModel.allMenuItemsForAdmin.collectAsStateWithLifecycle()
    val allCategoryButtonsAdmin by viewModel.allCategoryButtonsForAdmin.collectAsStateWithLifecycle()
    val visibleSocialChannels by viewModel.visibleSocialChannels.collectAsStateWithLifecycle()
    val allSocialChannelsAdmin by viewModel.allSocialChannelsForAdmin.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val currentUserSubmissions by viewModel.currentUserSubmissions.collectAsStateWithLifecycle()
    val activeGiveaways by viewModel.activeGiveaways.collectAsStateWithLifecycle()
    val allGiveawayEntries by viewModel.allGiveawayEntries.collectAsStateWithLifecycle()
    val allUsersAdmin by viewModel.allUsersForAdmin.collectAsStateWithLifecycle()
    val allAdvertisersAdmin by viewModel.allAdvertisersForAdmin.collectAsStateWithLifecycle()
    val allSubmissionsAdmin by viewModel.allSubmissionsForAdmin.collectAsStateWithLifecycle()
    val weeklyHunter = remember(allSubmissionsAdmin) {
        val approved = allSubmissionsAdmin.filter {
            it.status == com.example.data.model.SubmissionStatus.APPROVED.name &&
                it.authorName.isNotBlank()
        }
        if (approved.isEmpty()) {
            null
        } else {
            val weekAgo = System.currentTimeMillis() - 7L * 24L * 60L * 60L * 1000L
            val recent = approved.filter { it.createdAt >= weekAgo }
            val pool = recent.ifEmpty { approved }
            pool.groupingBy { it.authorName.trim() }
                .eachCount()
                .maxByOrNull { it.value }
                ?.let { it.key to it.value }
        }
    }
    val currentUserLocalFeedback by viewModel.currentUserLocalFeedback.collectAsStateWithLifecycle()
    val allLocalFeedbackAdmin by viewModel.allLocalFeedbackForAdmin.collectAsStateWithLifecycle()
    val lastLocalFeedbackSubmittedId by viewModel.lastLocalFeedbackSubmittedId.collectAsStateWithLifecycle()
    val allGiveawaysAdmin by viewModel.allGiveawaysForAdmin.collectAsStateWithLifecycle()
    val userAuthErrorKey by viewModel.userAuthErrorKey.collectAsStateWithLifecycle()
    val userRecoveryState by viewModel.userRecoveryState.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val gitHubSyncState by viewModel.gitHubSyncState.collectAsStateWithLifecycle()
    val isPromoterSyncing by viewModel.isPromoterSyncing.collectAsStateWithLifecycle()
    val autoUpdateAppMode by viewModel.autoUpdateAppMode.collectAsStateWithLifecycle()

    var fcmToken by remember { mutableStateOf("") }
    var topicNewContent by remember { mutableStateOf(true) }
    var topicSiteUpdates by remember { mutableStateOf(true) }
    var topicGiftAlerts by remember { mutableStateOf(true) }
    var personalizedAlertsState by remember { mutableStateOf<CloudStreamState<List<PersonalizedAlert>>?>(null) }
    var siteBroadcastsState by remember { mutableStateOf<CloudStreamState<List<SiteBroadcastAlert>>?>(null) }
    var unreadAlertsCount by remember { mutableIntStateOf(0) }

    val cloudVm: CloudAlertsViewModel? = if (firebaseUser != null) {
        val uid = firebaseUser!!.uid
        key(uid) {
            val vm = viewModel<CloudAlertsViewModel>(
                key = "cloud_alerts_$uid",
                factory = viewModelFactory {
                    initializer {
                        CloudAlertsViewModel(
                            repository = CloudAlertsRepository(appContext),
                            adminPrefs = adminPrefs,
                            currentUserId = uid
                        )
                    }
                }
            )
            fcmToken = vm.fcmToken.collectAsStateWithLifecycle().value
            topicNewContent = vm.topicNewContent.collectAsStateWithLifecycle().value
            topicSiteUpdates = vm.topicSiteUpdates.collectAsStateWithLifecycle().value
            topicGiftAlerts = vm.topicGiftAlerts.collectAsStateWithLifecycle().value
            personalizedAlertsState = vm.personalizedAlertsState.collectAsStateWithLifecycle().value
            siteBroadcastsState = vm.siteBroadcastsState.collectAsStateWithLifecycle().value
            unreadAlertsCount = vm.unreadPersonalizedCount.collectAsStateWithLifecycle().value
            val cloudStatus = vm.cloudActionStatus.collectAsStateWithLifecycle().value

            LaunchedEffect(uid) {
                vm.monitorRealtimeAlertsForNotifications(appContext)
            }
            LaunchedEffect(uid) {
                runCatching { PortalCloudContentRepository(appContext) }
                    .getOrNull()
                    ?.observePublishedContent()
                    ?.catch { error ->
                        val rootError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (rootError == null && error is CancellationException) throw error
                        Log.w("YaHalyavaApp", "Cloud OTA stream error", rootError ?: error)
                    }
                    ?.collect { items ->
                        viewModel.applyCloudPortalContent(items)
                    }
            }
            LaunchedEffect(uid) {
                runCatching { CloudBookmarksRepository(appContext) }
                    .getOrNull()
                    ?.observeBookmarks(uid)
                    ?.catch { error ->
                        val rootError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (rootError == null && error is CancellationException) throw error
                        Log.w("YaHalyavaApp", "Cloud bookmarks stream error", rootError ?: error)
                    }
                    ?.collect { entries ->
                        viewModel.applyCloudBookmarks(entries)
                    }
            }
            LaunchedEffect(uid, currentUser) {
                vm.syncCurrentSubscription(currentUser)
                viewModel.refreshAccessGuardOnStartup()
                if (firebaseUser?.email.equals("waveyaro@gmail.com", ignoreCase = true)) {
                    viewModel.refreshCloudPortalUsers()
                }
            }
            LaunchedEffect(cloudStatus) {
                if (cloudStatus != null) {
                    snackbarHostState.showSnackbar(cloudStatus)
                    vm.clearCloudActionStatus()
                }
            }
            vm
        }
    } else {
        fcmToken = ""
        personalizedAlertsState = null
        siteBroadcastsState = null
        unreadAlertsCount = 0
        null
    }

    var userFeedbackState by remember { mutableStateOf<CloudStreamState<List<FeedbackEntry>>?>(null) }
    var adminFeedbackState by remember { mutableStateOf<CloudStreamState<List<FeedbackEntry>>?>(null) }
    var isSubmittingFeedback by remember { mutableStateOf(false) }
    var lastSubmittedFeedbackId by remember { mutableStateOf<String?>(null) }

    val feedbackVm: FeedbackViewModel? = if (firebaseUser != null) {
        val uid = firebaseUser!!.uid
        val adminFeedEnabled = isAdminAuthenticated
        key(uid, adminFeedEnabled) {
            val vm = viewModel<FeedbackViewModel>(
                key = "feedback_${uid}_$adminFeedEnabled",
                factory = viewModelFactory {
                    initializer {
                        FeedbackViewModel(
                            repository = FeedbackRepository(appContext),
                            currentUserId = uid,
                            isAdminFeedEnabled = adminFeedEnabled
                        )
                    }
                }
            )
            userFeedbackState = vm.userFeedbackState.collectAsStateWithLifecycle().value
            adminFeedbackState = if (adminFeedEnabled) {
                vm.adminFeedbackState.collectAsStateWithLifecycle().value
            } else {
                null
            }
            isSubmittingFeedback = vm.isSubmitting.collectAsStateWithLifecycle().value
            lastSubmittedFeedbackId = vm.lastSubmittedId.collectAsStateWithLifecycle().value
            val feedbackActionMsg = vm.actionMessage.collectAsStateWithLifecycle().value
            LaunchedEffect(feedbackActionMsg) {
                if (feedbackActionMsg != null) {
                    snackbarHostState.showSnackbar(feedbackActionMsg)
                    vm.clearActionMessage()
                }
            }
            vm
        }
    } else {
        userFeedbackState = null
        adminFeedbackState = null
        isSubmittingFeedback = false
        lastSubmittedFeedbackId = null
        null
    }

    var hunterBadgesState by remember { mutableStateOf<CloudStreamState<List<HunterBadgeProfile>>?>(null) }
    var equippedHunterBadge by remember { mutableStateOf<HunterBadgeProfile?>(null) }
    var isSavingHunterQuiz by remember { mutableStateOf(false) }

    val hunterQuizVm: HunterQuizViewModel? = if (firebaseUser != null) {
        val uid = firebaseUser!!.uid
        key(uid) {
            val vm = viewModel<HunterQuizViewModel>(
                key = "hunter_quiz_$uid",
                factory = viewModelFactory {
                    initializer {
                        HunterQuizViewModel(
                            repository = HunterQuizRepository(appContext),
                            currentUserId = uid
                        )
                    }
                }
            )
            hunterBadgesState = vm.badgesState.collectAsStateWithLifecycle().value
            equippedHunterBadge = vm.equippedBadge.collectAsStateWithLifecycle().value
            isSavingHunterQuiz = vm.isSaving.collectAsStateWithLifecycle().value
            val quizActionMsg = vm.actionMessage.collectAsStateWithLifecycle().value
            LaunchedEffect(quizActionMsg) {
                if (quizActionMsg != null) {
                    snackbarHostState.showSnackbar(quizActionMsg)
                    vm.clearActionMessage()
                }
            }
            vm
        }
    } else {
        hunterBadgesState = null
        equippedHunterBadge = null
        isSavingHunterQuiz = false
        null
    }

    val smartSearchVm: SmartSearchViewModel = viewModel()
    val smartSearchUiState by smartSearchVm.uiState.collectAsStateWithLifecycle()

    val aiAssistantVm: AiAssistantViewModel = viewModel()
    val aiMessages by aiAssistantVm.messages.collectAsStateWithLifecycle()
    val isAiChatBusy by aiAssistantVm.isChatBusy.collectAsStateWithLifecycle()
    val aiChatError by aiAssistantVm.chatError.collectAsStateWithLifecycle()
    val dealAiHelperState by aiAssistantVm.dealHelperState.collectAsStateWithLifecycle()
    val adminAiDraftState by aiAssistantVm.adminDraftState.collectAsStateWithLifecycle()

    var showMenuSheet by rememberSaveable { mutableStateOf(false) }
    var showCloudAlertsDialog by rememberSaveable { mutableStateOf(false) }
    var showSmartSearchDialog by rememberSaveable { mutableStateOf(false) }
    var showAiAssistantDialog by rememberSaveable { mutableStateOf(false) }
    var showSupportSheet by rememberSaveable { mutableStateOf(false) }
    var showStartupSplash by rememberSaveable { mutableStateOf(true) }
    var homeScrollSignal by remember { mutableIntStateOf(0) }
    var fullBlockStatus by remember { mutableStateOf(com.example.firebase.FullBlockStatus()) }

    LaunchedEffect(Unit) {
        if (showStartupSplash) {
            delay(1450L)
            showStartupSplash = false
        }
    }

    LaunchedEffect(currentUser?.id, currentUser?.email) {
        runCatching {
            fullBlockStatus = com.example.firebase.SecurityShieldRepository.runStartupProtectionCheck(
                context = appContext,
                email = currentUser?.email.orEmpty(),
                phone = currentUser?.phone.orEmpty(),
                displayName = currentUser?.fullName.orEmpty(),
                force = false
            )
        }
    }

    LaunchedEffect(openAlertsSignal) {
        if (openAlertsSignal) {
            showCloudAlertsDialog = true
            onConsumeOpenAlertsSignal()
        }
    }

    LaunchedEffect(openDealIdSignal) {
        if (openDealIdSignal != null && openDealIdSignal > 0L) {
            navController.navigate(Routes.detail(openDealIdSignal)) {
                launchSingleTop = true
            }
            onConsumeOpenDealIdSignal()
        }
    }

    LaunchedEffect(deepLinkRouteSignal) {
        val target = deepLinkRouteSignal ?: return@LaunchedEffect
        navController.navigate(target) {
            popUpTo(Routes.HOME) { inclusive = false }
            launchSingleTop = true
        }
        onConsumeDeepLinkRouteSignal()
    }

    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    val appContextForYaTech = LocalContext.current.applicationContext
    val yaTechRepository = remember(appContextForYaTech) { YaTechRepository(appContextForYaTech) }
    val yaTechCatalog by yaTechRepository.catalog.collectAsStateWithLifecycle()
    val yaTechSettings by yaTechRepository.settings.collectAsStateWithLifecycle()
    val isYaTechSyncing by yaTechRepository.isSyncing.collectAsStateWithLifecycle()

    LaunchedEffect(yaTechRepository) {
        yaTechRepository.syncFromRemote()
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showTopLevelNav = !isPlayingFullScreenGame && currentRoute in listOf(Routes.HOME, Routes.SAVED, Routes.YATECH, Routes.YAGAME, Routes.ADMIN)

    val navHomeLabel = PortalText.tr(language, "Шара", "Deals", "Deals", "מבצעים", "Offres", "Акции")
    val navSavedLabel = PortalText.tr(language, "Скарбничка", "Gemerkte", "Saved", "שמורים", "Favoris", "Избранное")
    val navMenuLabel = PortalText.tr(language, "Меню", "Menü", "Menu", "תפריט", "Menu", "Меню")
    val navAdminLabel = PortalText.tr(language, "Адмінка", "Admin", "Admin", "ניהול", "Admin", "Админ")

    fun goHomeAndReset() {
        showMenuSheet = false
        viewModel.goHomeResetFilters()
        homeScrollSignal += 1
        navController.navigate(Routes.HOME) {
            popUpTo(Routes.HOME) { inclusive = false }
            launchSingleTop = true
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val adaptiveMetrics = com.example.ui.components.rememberAdaptiveDeviceMetrics(
            availableWidth = maxWidth,
            availableHeight = maxHeight
        )
        val useRail = adaptiveMetrics.useNavigationRail

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            floatingActionButton = {
                val showSupportFab = showTopLevelNav &&
                    !showMenuSheet &&
                    !showStartupSplash &&
                    !isPlayingFullScreenGame &&
                    currentRoute in listOf(Routes.HOME, Routes.SAVED, Routes.YATECH, Routes.YAGAME)
                if (showSupportFab) {
                    SupportHelpFab(
                        language = language,
                        onClick = { showSupportSheet = true }
                    )
                }
            },
            bottomBar = {
                if (showTopLevelNav && !useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        NavigationBarItem(
                            selected = !showMenuSheet && currentRoute == Routes.HOME,
                            onClick = { goHomeAndReset() },
                            icon = {
                                Icon(
                                    imageVector = if (currentRoute == Routes.HOME) Icons.Rounded.Home else Icons.Outlined.Home,
                                    contentDescription = null
                                )
                            },
                            label = { Text(navHomeLabel) },
                            modifier = Modifier.testTag("nav_home")
                        )
                        NavigationBarItem(
                            selected = !showMenuSheet && currentRoute == Routes.SAVED,
                            onClick = {
                                showMenuSheet = false
                                navController.navigate(Routes.SAVED) {
                                    popUpTo(Routes.HOME) { inclusive = false }
                                    launchSingleTop = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (currentRoute == Routes.SAVED) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = null
                                )
                            },
                            label = { Text(navSavedLabel) },
                            modifier = Modifier.testTag("nav_saved")
                        )
                        if (yaTechSettings.isEnabled) {
                            NavigationBarItem(
                                selected = !showMenuSheet && currentRoute == Routes.YATECH,
                                onClick = {
                                    showMenuSheet = false
                                    navController.navigate(Routes.YATECH) {
                                        popUpTo(Routes.HOME) { inclusive = false }
                                        launchSingleTop = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Bolt,
                                        contentDescription = "YaTech"
                                    )
                                },
                                label = { Text("YaTech", maxLines = 1) },
                                modifier = Modifier.testTag("nav_yatech")
                            )
                        }
                        NavigationBarItem(
                            selected = !showMenuSheet && currentRoute == Routes.YAGAME,
                            onClick = {
                                showMenuSheet = false
                                navController.navigate(Routes.YAGAME) {
                                    popUpTo(Routes.HOME) { inclusive = false }
                                    launchSingleTop = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.SportsEsports,
                                    contentDescription = "YaGame"
                                )
                            },
                            label = { Text("YaGame", maxLines = 1) },
                            modifier = Modifier.testTag("nav_yagame")
                        )
                        NavigationBarItem(
                            selected = showMenuSheet,
                            onClick = { showMenuSheet = true },
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.Menu,
                                    contentDescription = navMenuLabel
                                )
                            },
                            label = { Text(navMenuLabel) },
                            modifier = Modifier.testTag("nav_menu")
                        )
                        NavigationBarItem(
                            selected = !showMenuSheet && currentRoute == Routes.ADMIN,
                            onClick = {
                                showMenuSheet = false
                                navController.navigate(Routes.ADMIN) {
                                    popUpTo(Routes.HOME) { inclusive = false }
                                    launchSingleTop = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (currentRoute == Routes.ADMIN) Icons.Rounded.AdminPanelSettings else Icons.Outlined.AdminPanelSettings,
                                    contentDescription = null
                                )
                            },
                            label = { Text(navAdminLabel) },
                            modifier = Modifier.testTag("nav_admin")
                        )
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showTopLevelNav && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        NavigationRailItem(
                            selected = !showMenuSheet && currentRoute == Routes.HOME,
                            onClick = { goHomeAndReset() },
                            icon = {
                                Icon(
                                    imageVector = if (currentRoute == Routes.HOME) Icons.Rounded.Home else Icons.Outlined.Home,
                                    contentDescription = null
                                )
                            },
                            label = { Text(navHomeLabel) }
                        )
                        NavigationRailItem(
                            selected = !showMenuSheet && currentRoute == Routes.SAVED,
                            onClick = {
                                showMenuSheet = false
                                navController.navigate(Routes.SAVED) {
                                    popUpTo(Routes.HOME) { inclusive = false }
                                    launchSingleTop = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (currentRoute == Routes.SAVED) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = null
                                )
                            },
                            label = { Text(navSavedLabel) }
                        )
                        if (yaTechSettings.isEnabled) {
                            NavigationRailItem(
                                selected = !showMenuSheet && currentRoute == Routes.YATECH,
                                onClick = {
                                    showMenuSheet = false
                                    navController.navigate(Routes.YATECH) {
                                        popUpTo(Routes.HOME) { inclusive = false }
                                        launchSingleTop = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Bolt,
                                        contentDescription = "YaTech"
                                    )
                                },
                                label = { Text("YaTech") }
                            )
                        }
                        NavigationRailItem(
                            selected = !showMenuSheet && currentRoute == Routes.YAGAME,
                            onClick = {
                                showMenuSheet = false
                                navController.navigate(Routes.YAGAME) {
                                    popUpTo(Routes.HOME) { inclusive = false }
                                    launchSingleTop = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.SportsEsports,
                                    contentDescription = "YaGame"
                                )
                            },
                            label = { Text("YaGame") }
                        )
                        NavigationRailItem(
                            selected = showMenuSheet,
                            onClick = { showMenuSheet = true },
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.Menu,
                                    contentDescription = navMenuLabel
                                )
                            },
                            label = { Text(navMenuLabel) }
                        )
                        NavigationRailItem(
                            selected = !showMenuSheet && currentRoute == Routes.ADMIN,
                            onClick = {
                                showMenuSheet = false
                                navController.navigate(Routes.ADMIN) {
                                    popUpTo(Routes.HOME) { inclusive = false }
                                    launchSingleTop = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (currentRoute == Routes.ADMIN) Icons.Rounded.AdminPanelSettings else Icons.Outlined.AdminPanelSettings,
                                    contentDescription = null
                                )
                            },
                            label = { Text(navAdminLabel) }
                        )
                    }
                }

                CompositionLocalProvider(
                    LocalOpenLegalDoc provides { doc ->
                        navController.navigate(Routes.legal(doc.routeKey)) {
                            launchSingleTop = true
                        }
                    }
                ) {
                NavHost(
                    navController = navController,
                    startDestination = Routes.HOME,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(Routes.HOME) {
                        PortalHomeScreen(
                            language = language,
                            isDarkTheme = isDarkTheme,
                            jokeIndex = jokeIndex,
                            humorAutoRotate = humorAutoRotate,
                            humorIntervalSeconds = humorIntervalSeconds,
                            panicButtonEnabled = panicButtonEnabled,
                            isPanicModeActive = isPanicModeActive,
                            panicQuoteIndex = panicQuoteIndex,
                            onTogglePanicMode = viewModel::togglePanicMode,
                            onNextPanicQuote = viewModel::nextPanicQuote,
                            onDisablePanicMode = viewModel::disablePanicMode,
                            weeklyHunterName = weeklyHunter?.first,
                            weeklyHunterCount = weeklyHunter?.second ?: 0,
                            onOpenShareFind = {
                                userCabinetInitialSubTab = 1
                                userCabinetSubTabNonce += 1
                                openSubmissionOnCabinetLaunch = true
                                navController.navigate(Routes.USER_CABINET) {
                                    launchSingleTop = true
                                }
                            },
                            selectedCategoryKey = selectedCategoryKey,
                            categoryButtons = visibleCategoryButtons,
                            searchQuery = searchQuery,
                            deals = filteredDeals,
                            featuredDeals = featuredDeals,
                            activeAds = activeAds,
                            onSelectLanguage = viewModel::setLanguage,
                            onToggleTheme = { viewModel.toggleTheme(isDarkTheme) },
                            onNextJoke = viewModel::nextJoke,
                            onCategoryKeySelected = viewModel::selectCategoryKey,
                            onSearchQueryChange = viewModel::updateSearchQuery,
                            onDealClick = { deal ->
                                navController.navigate(Routes.detail(deal.id))
                            },
                            onBookmarkClick = viewModel::toggleBookmark,
                            onAdClick = { ad -> viewModel.recordAdClick(ad.id) },
                            onOpenAdmin = {
                                navController.navigate(Routes.ADMIN) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenAdPricing = {
                                navController.navigate(Routes.AD_PRICING) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenAdvertiserCabinet = {
                                navController.navigate(Routes.ADVERTISER_CABINET) {
                                    launchSingleTop = true
                                }
                            },
                            onShowMessage = viewModel::postStatusMessage,
                            homeScrollSignal = homeScrollSignal,
                            socialChannels = visibleSocialChannels,
                            activeHoliday = activeHolidayState,
                            isHolidayAutoMode = holidayOverrideMode == HOLIDAY_MODE_AUTO,
                            currentUser = currentUser,
                            onOpenUserCabinet = {
                                navController.navigate(Routes.USER_CABINET) {
                                    launchSingleTop = true
                                }
                            },
                            unreadAlertsCount = unreadAlertsCount,
                            onOpenCloudAlerts = { showCloudAlertsDialog = true },
                            onOpenSmartSearch = { showSmartSearchDialog = true },
                            gitHubSyncState = gitHubSyncState,
                            onInstallAppUpdate = viewModel::installOrDownloadAvailableUpdate,
                            onDismissAppUpdate = viewModel::dismissAppUpdateBanner,
                            onDismissLiveAnnouncement = viewModel::dismissLiveAnnouncement,
                            onOpenFeedback = {
                                navController.navigate(Routes.FEEDBACK) {
                                    launchSingleTop = true
                                }
                            },
                            equippedHunterBadge = equippedHunterBadge,
                            onOpenHunterQuiz = {
                                navController.navigate(Routes.HUNTER_QUIZ) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenAiAssistant = { showAiAssistantDialog = true },
                            onOpenHumanitarianAid = {
                                navController.navigate(Routes.HUMANITARIAN_AID) {
                                    launchSingleTop = true
                                }
                            },
                            showYaTechButton = yaTechSettings.isEnabled,
                            onOpenYaTech = {
                                navController.navigate(Routes.YATECH) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenYaGame = {
                                navController.navigate(Routes.YAGAME) {
                                    launchSingleTop = true
                                }
                            },
                            isAutoUpdateEnabled = autoUpdateAppMode,
                            onToggleAutoUpdate = viewModel::setAutoUpdateAppMode,
                            adFeedConfig = adFeedConfig
                        )
                    }

                    composable(Routes.HUMANITARIAN_AID) {
                        HumanitarianAidScreen(
                            language = language,
                            allDeals = allDealsAdmin,
                            isAdminAuthenticated = isAdminAuthenticated,
                            onBack = { navController.popBackStack() },
                            onDealClick = { deal ->
                                navController.navigate(Routes.detail(deal.id))
                            },
                            onBookmarkClick = viewModel::toggleBookmark,
                            onSaveDeal = viewModel::saveDeal,
                            onDeleteDeal = viewModel::deleteDeal,
                            onSyncHumanitarianNews = viewModel::syncHumanitarianAidNow,
                            onShowMessage = viewModel::postStatusMessage
                        )
                    }

                    composable(Routes.YATECH) {
                        YaTechScreen(
                            language = language,
                            catalog = yaTechCatalog,
                            settings = yaTechSettings,
                            isSyncing = isYaTechSyncing,
                            isAdminAuthenticated = isAdminAuthenticated,
                            onBack = { navController.popBackStack() },
                            onSyncNow = {
                                scope.launch {
                                    val res = yaTechRepository.syncFromRemote()
                                    viewModel.postStatusMessage(res.message)
                                }
                            },
                            onOpenAdmin = {
                                navController.navigate(Routes.ADMIN) {
                                    launchSingleTop = true
                                }
                            },
                            onShowMessage = viewModel::postStatusMessage
                        )
                    }

                    composable(Routes.YAGAME) {
                        YaGameScreen(
                            language = language,
                            config = yaGameConfig,
                            onBack = { navController.popBackStack() },
                            onShowMessage = viewModel::postStatusMessage,
                            onActiveGameModeChanged = { active -> isPlayingFullScreenGame = active }
                        )
                    }

                    composable(Routes.SAVED) {
                        SavedDealsScreen(
                            language = language,
                            bookmarkedDeals = bookmarkedDeals,
                            onDealClick = { deal ->
                                navController.navigate(Routes.detail(deal.id))
                            },
                            onBookmarkClick = viewModel::toggleBookmark,
                            onShowMessage = viewModel::postStatusMessage
                        )
                    }

                    composable(
                        route = Routes.DETAIL,
                        arguments = listOf(navArgument("dealId") { type = NavType.LongType })
                    ) { backStackEntry ->
                        val dealId = backStackEntry.arguments?.getLong("dealId") ?: 0L
                        val deal by viewModel.observeDeal(dealId)
                            .collectAsStateWithLifecycle(initialValue = null)
                        DealDetailScreen(
                            deal = deal,
                            language = language,
                            activeAds = activeAds,
                            onBack = { navController.popBackStack() },
                            onViewRecorded = viewModel::recordDealView,
                            onBookmarkToggle = viewModel::toggleBookmark,
                            onAdClick = { ad -> viewModel.recordAdClick(ad.id) },
                            onShowMessage = viewModel::postStatusMessage,
                            socialChannels = visibleSocialChannels,
                            dealAiHelperState = dealAiHelperState,
                            onRunDealAiHelper = { targetDeal, mode ->
                                YaHalyavaAnalytics.logAiAssistantUsed(appContext, "deal_${mode.name.lowercase()}")
                                aiAssistantVm.runDealHelper(targetDeal, mode, language)
                            },
                            onResetDealAiHelper = aiAssistantVm::resetDealHelper,
                            adFeedConfig = adFeedConfig
                        )
                    }

                    composable(
                        route = Routes.MENU_DETAIL,
                        arguments = listOf(navArgument("menuId") { type = NavType.LongType })
                    ) { backStackEntry ->
                        val menuId = backStackEntry.arguments?.getLong("menuId") ?: 0L
                        val menuItem by viewModel.observeMenuItem(menuId)
                            .collectAsStateWithLifecycle(initialValue = null)
                        MenuItemDetailScreen(
                            menuItem = menuItem,
                            language = language,
                            onBack = { navController.popBackStack() },
                            onShowMessage = viewModel::postStatusMessage,
                            socialChannels = visibleSocialChannels,
                            adFeedConfig = adFeedConfig
                        )
                    }

                    composable(Routes.AD_PRICING) {
                        AdPricingAndOrderScreen(
                            language = language,
                            plans = activePricingPlans,
                            currentAdvertiser = currentAdvertiser,
                            onBack = { navController.popBackStack() },
                            onOpenAdvertiserCabinet = {
                                navController.navigate(Routes.ADVERTISER_CABINET) {
                                    launchSingleTop = true
                                }
                            },
                            onSubmitOrder = { plan, cur, adTitle, head, body, url, img, onDone ->
                                viewModel.submitAdOrder(plan, cur, adTitle, head, body, url, img) { ok ->
                                    onDone(ok)
                                    if (ok) {
                                        navController.navigate(Routes.ADVERTISER_CABINET) {
                                            launchSingleTop = true
                                        }
                                    }
                                }
                            }
                        )
                    }

                    composable(Routes.ADVERTISER_CABINET) {
                        AdvertiserCabinetScreen(
                            language = language,
                            currentAdvertiser = currentAdvertiser,
                            orders = advertiserOrders,
                            authErrorKey = advertiserAuthErrorKey,
                            recoveryState = advertiserRecoveryState,
                            onLogin = viewModel::loginAdvertiser,
                            onRegister = viewModel::registerAdvertiser,
                            onLogout = viewModel::logoutAdvertiser,
                            onClearAuthError = viewModel::clearAdvertiserAuthError,
                            onStartRecovery = viewModel::startAdvertiserRecovery,
                            onConfirmRecovery = viewModel::confirmAdvertiserRecovery,
                            onResetRecovery = viewModel::resetAdvertiserRecoveryState,
                            onOpenAdPricing = {
                                navController.navigate(Routes.AD_PRICING) {
                                    launchSingleTop = true
                                }
                            },
                            onSocialAuth = viewModel::loginAdvertiserWithSocial,
                            onSwitchToUserCabinet = {
                                viewModel.switchAdvertiserToUserCabinet {
                                    navController.navigate(Routes.USER_CABINET) {
                                        popUpTo(Routes.HOME) { inclusive = false }
                                        launchSingleTop = true
                                    }
                                }
                            },
                            onShowMessage = viewModel::postStatusMessage,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.USER_CABINET) {
                        LaunchedEffect(currentUser?.id, returnToFeedbackAfterAuth) {
                            if (currentUser != null && returnToFeedbackAfterAuth) {
                                returnToFeedbackAfterAuth = false
                                navController.navigate(Routes.FEEDBACK) {
                                    popUpTo(Routes.USER_CABINET) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        }
                        UserCabinetScreen(
                            language = language,
                            currentUser = currentUser,
                            userSubmissions = currentUserSubmissions,
                            activeGiveaways = activeGiveaways,
                            allGiveawayEntries = allGiveawayEntries,
                            latestDeals = filteredDeals,
                            authErrorKey = userAuthErrorKey,
                            recoveryState = userRecoveryState,
                            onLogin = viewModel::loginUser,
                            onRegister = viewModel::registerUser,
                            onLogout = viewModel::logoutUser,
                            onClearAuthError = viewModel::clearUserAuthError,
                            onStartRecovery = viewModel::startUserRecovery,
                            onConfirmRecovery = viewModel::confirmUserRecovery,
                            onResetRecovery = viewModel::resetUserRecoveryState,
                            onUpdateProfile = viewModel::updateUserProfile,
                            onClaimDailyCheckIn = viewModel::claimDailyUserCheckIn,
                            onRecordInviteReward = viewModel::recordUserInviteReward,
                            onSaveSubmission = viewModel::saveOwnSubmission,
                            onDeleteSubmission = viewModel::deleteOwnSubmission,
                            onJoinGiveaway = viewModel::joinGiveaway,
                            onOpenDeal = { deal ->
                                navController.navigate(Routes.detail(deal.id))
                            },
                            onShowMessage = viewModel::postStatusMessage,
                            onSocialAuth = viewModel::loginUserWithSocial,
                            onSwitchToAdvertiserCabinet = {
                                viewModel.switchUserToAdvertiserCabinet {
                                    navController.navigate(Routes.ADVERTISER_CABINET) {
                                        popUpTo(Routes.HOME) { inclusive = false }
                                        launchSingleTop = true
                                    }
                                }
                            },
                            onOpenFeedback = {
                                navController.navigate(Routes.FEEDBACK) {
                                    launchSingleTop = true
                                }
                            },
                            equippedHunterBadge = equippedHunterBadge,
                            onOpenHunterQuiz = {
                                navController.navigate(Routes.HUNTER_QUIZ) {
                                    launchSingleTop = true
                                }
                            },
                            initialAuthTab = userCabinetInitialTab,
                            initialAuthTabNonce = userCabinetTabNonce,
                            returnToFeedbackHint = returnToFeedbackAfterAuth,
                            initialSubTab = userCabinetInitialSubTab,
                            initialSubTabNonce = userCabinetSubTabNonce,
                            openSubmissionDialogOnLaunch = openSubmissionOnCabinetLaunch,
                            onBack = {
                                returnToFeedbackAfterAuth = false
                                openSubmissionOnCabinetLaunch = false
                                navController.popBackStack()
                            }
                        )
                    }

                    composable(Routes.FEEDBACK) {
                        val effectiveUserFeedbackState: CloudStreamState<List<FeedbackEntry>>? =
                            remember(firebaseUser?.uid, userFeedbackState, currentUser?.id, currentUserLocalFeedback) {
                                if (firebaseUser != null) {
                                    when (val cloud = userFeedbackState) {
                                        is CloudStreamState.Success -> CloudStreamState.Success(
                                            (cloud.data + currentUserLocalFeedback)
                                                .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                                        )
                                        else -> cloud
                                    }
                                } else if (currentUser != null) {
                                    CloudStreamState.Success(currentUserLocalFeedback)
                                } else {
                                    null
                                }
                            }
                        val effectiveLastSubmittedId = lastSubmittedFeedbackId ?: lastLocalFeedbackSubmittedId
                        FeedbackScreen(
                            language = language,
                            isGoogleSignedIn = firebaseUser != null,
                            googleDisplayName = firebaseUser?.displayName.orEmpty(),
                            googleEmail = firebaseUser?.email.orEmpty(),
                            localUser = currentUser,
                            userFeedbackState = effectiveUserFeedbackState,
                            isSubmitting = isSubmittingFeedback,
                            lastSubmittedId = effectiveLastSubmittedId,
                            onClearLastSubmitted = {
                                feedbackVm?.clearLastSubmittedId()
                                viewModel.clearLastLocalFeedbackSubmittedId()
                            },
                            onSubmitFeedback = { authorName, authorEmail, type, category, title, message, appVersion ->
                                YaHalyavaAnalytics.logFeedbackSubmitted(appContext, type.name)
                                if (firebaseUser != null && feedbackVm != null) {
                                    feedbackVm.submitFeedback(
                                        authorName = authorName,
                                        authorEmail = authorEmail,
                                        type = type,
                                        category = category,
                                        title = title,
                                        message = message,
                                        appVersion = appVersion,
                                        successMessage = PortalText.tr(
                                            language,
                                            uk = "Дякуємо! Відгук збережено в хмарі для розгляду.",
                                            de = "Danke! Feedback in der Cloud gespeichert.",
                                            en = "Thank you! Feedback submitted to the cloud for review.",
                                            he = "תודה! המשוב נשמר בענן לבדיקה.",
                                            fr = "Merci ! Retour enregistré dans le cloud.",
                                            ru = "Спасибо! Отзыв сохранён в облаке на рассмотрение."
                                        )
                                    )
                                } else if (currentUser != null) {
                                    viewModel.submitLocalFeedback(
                                        type = type,
                                        category = category,
                                        title = title,
                                        message = message,
                                        appVersion = appVersion
                                    )
                                }
                            },
                            onUpdatePendingFeedback = { feedbackId, type, category, title, message, appVersion ->
                                if (feedbackId.startsWith(LOCAL_FEEDBACK_ID_PREFIX)) {
                                    viewModel.updateOwnPendingLocalFeedback(
                                        prefixedId = feedbackId,
                                        type = type,
                                        category = category,
                                        title = title,
                                        message = message,
                                        appVersion = appVersion
                                    )
                                } else {
                                    feedbackVm?.updateOwnPendingFeedback(
                                        feedbackId = feedbackId,
                                        type = type,
                                        category = category,
                                        title = title,
                                        message = message,
                                        appVersion = appVersion,
                                        successMessage = PortalText.tr(
                                            language,
                                            uk = "Звернення оновлено.",
                                            de = "Feedback aktualisiert.",
                                            en = "Feedback updated.",
                                            he = "הפנייה עודכנה.",
                                            fr = "Retour mis à jour.",
                                            ru = "Обращение обновлено."
                                        )
                                    )
                                }
                            },
                            onDeleteFeedback = { feedbackId ->
                                if (feedbackId.startsWith(LOCAL_FEEDBACK_ID_PREFIX)) {
                                    viewModel.deleteOwnLocalFeedback(feedbackId)
                                } else {
                                    feedbackVm?.deleteFeedback(
                                        feedbackId = feedbackId,
                                        successMessage = PortalText.tr(
                                            language,
                                            uk = "Звернення видалено.",
                                            de = "Eintrag gelöscht.",
                                            en = "Feedback deleted.",
                                            he = "הפנייה נמחקה.",
                                            fr = "Retour supprimé.",
                                            ru = "Обращение удалено."
                                        )
                                    )
                                }
                            },
                            onShowMessage = viewModel::postStatusMessage,
                            onBack = { navController.popBackStack() },
                            isFirebaseAuthReady = isFirebaseAuthReady,
                            onOpenUserLogin = {
                                userCabinetInitialTab = 0
                                userCabinetTabNonce += 1
                                returnToFeedbackAfterAuth = true
                                navController.navigate(Routes.USER_CABINET) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenUserRegister = {
                                userCabinetInitialTab = 1
                                userCabinetTabNonce += 1
                                returnToFeedbackAfterAuth = true
                                navController.navigate(Routes.USER_CABINET) {
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(Routes.HUNTER_QUIZ) {
                        HunterQuizScreen(
                            language = language,
                            isGoogleSignedIn = firebaseUser != null,
                            googleDisplayName = firebaseUser?.displayName.orEmpty(),
                            badgesState = hunterBadgesState,
                            isSaving = isSavingHunterQuiz,
                            onSaveArchetype = { archetype ->
                                YaHalyavaAnalytics.logHunterQuizCompleted(appContext, archetype.key)
                                hunterQuizVm?.saveQuizArchetype(
                                    archetype = archetype,
                                    successMessage = PortalText.tr(
                                        language,
                                        uk = "Титул «${archetype.germanTitle}» збережено в Firestore!",
                                        de = "Titel „${archetype.germanTitle}“ in Firestore gespeichert!",
                                        en = "Unlocked \"${archetype.germanTitle}\" in Firestore!",
                                        he = "התואר \"${archetype.germanTitle}\" נשמר ב-Firestore!",
                                        fr = "Titre « ${archetype.germanTitle} » enregistré dans Firestore !",
                                        ru = "Титул «${archetype.germanTitle}» сохранён в Firestore!"
                                    )
                                )
                            },
                            onEquipBadge = { badgeId ->
                                hunterQuizVm?.equipBadge(
                                    badgeId = badgeId,
                                    successMessage = PortalText.tr(
                                        language,
                                        uk = "Значок активовано!",
                                        de = "Abzeichen aktiviert!",
                                        en = "Badge equipped!",
                                        he = "התג הופעל!",
                                        fr = "Badge équipé !",
                                        ru = "Значок надет!"
                                    )
                                )
                            },
                            onDeleteBadge = { badgeId ->
                                hunterQuizVm?.deleteBadge(
                                    badgeId = badgeId,
                                    successMessage = PortalText.tr(
                                        language,
                                        uk = "Значок видалено.",
                                        de = "Abzeichen entfernt.",
                                        en = "Badge removed.",
                                        he = "התג הוסר.",
                                        fr = "Badge supprimé.",
                                        ru = "Значок удалён."
                                    )
                                )
                            },
                            onShowMessage = viewModel::postStatusMessage,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = Routes.LEGAL,
                        arguments = listOf(navArgument("docType") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val docType = LegalDocType.fromKey(backStackEntry.arguments?.getString("docType"))
                        LegalInfoScreen(
                            initialDocType = docType,
                            language = language,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.ADMIN) {
                        if (!isAdminAuthenticated) {
                            AdminAuthScreen(
                                language = language,
                                registeredEmail = adminEmail,
                                authErrorKey = authErrorKey,
                                recoveryState = recoveryState,
                                onLogin = viewModel::loginAdmin,
                                onClearAuthError = viewModel::clearAuthError,
                                onStartRecovery = viewModel::startPasswordRecovery,
                                onConfirmRecovery = viewModel::confirmPasswordRecovery,
                                onResetRecovery = viewModel::resetRecoveryState,
                                onBack = { goHomeAndReset() }
                            )
                        } else {
                            AdminDashboardScreen(
                                language = language,
                                themeMode = themeMode,
                                adminEmail = adminEmail,
                                sessionRemainingSeconds = sessionRemainingSeconds,
                                defaultSessionMinutes = defaultSessionMinutes,
                                humorAutoRotate = humorAutoRotate,
                                humorIntervalSeconds = humorIntervalSeconds,
                                deals = allDealsAdmin,
                                ads = allAdsAdmin,
                                pricingPlans = allPricingPlansAdmin,
                                adOrders = allAdOrdersAdmin,
                                menuItems = allMenuItemsAdmin,
                                categoryButtons = allCategoryButtonsAdmin,
                                socialChannels = allSocialChannelsAdmin,
                                onBackToPortal = { goHomeAndReset() },
                                onLogout = {
                                    viewModel.logoutAdmin(reasonExpired = false)
                                    goHomeAndReset()
                                },
                                onExtendSession = viewModel::extendAdminSession,
                                onSetSessionUnlimited = viewModel::setSessionUnlimited,
                                onSetDefaultSessionDuration = viewModel::setDefaultSessionDuration,
                                onSetHumorAutoRotate = viewModel::setHumorAutoRotate,
                                onSetHumorIntervalSeconds = viewModel::setHumorIntervalSeconds,
                                panicButtonEnabled = panicButtonEnabled,
                                onSetPanicButtonEnabled = viewModel::setPanicButtonEnabled,
                                onSyncYarPrint = {
                                    viewModel.syncYarPrintNow()
                                    cloudVm?.dispatchSiteBroadcast(
                                        appContext = appContext,
                                        category = CloudAlertCategory.SITE_UPDATE,
                                        title = "yarprint.pp.ua Synced",
                                        body = "Latest deals and YaHalyava portal content updated from yarprint.pp.ua.",
                                        targetUrl = "https://yarprint.pp.ua"
                                    )
                                },
                                isPromoterSyncing = isPromoterSyncing,
                                onSyncPromoter = viewModel::syncPromoterInUaNow,
                                onSetLanguage = viewModel::setLanguage,
                                onSetThemeMode = viewModel::setThemeMode,
                                onSaveDeal = { deal ->
                                    val isNewPublished = deal.id == 0L && deal.isPublished
                                    viewModel.saveDeal(deal)
                                    if (isNewPublished) {
                                        cloudVm?.dispatchSiteBroadcast(
                                            appContext = appContext,
                                            category = CloudAlertCategory.NEW_CONTENT,
                                            title = deal.title,
                                            body = deal.summary,
                                            promoCode = deal.promoCode,
                                            targetUrl = deal.targetUrl
                                        )
                                    }
                                },
                                onDeleteDeal = viewModel::deleteDeal,
                                onSaveAd = viewModel::saveAd,
                                onDeleteAd = viewModel::deleteAd,
                                onSavePricingPlan = viewModel::savePricingPlan,
                                onDeletePricingPlan = viewModel::deletePricingPlan,
                                onApproveAdOrder = viewModel::approveAdOrder,
                                onUpdateAdOrder = viewModel::updateAdOrder,
                                onApproveEditedAdOrder = viewModel::approveEditedAdOrder,
                                onRejectAdOrder = viewModel::rejectAdOrder,
                                onSaveMenuItem = viewModel::saveMenuItem,
                                onDeleteMenuItem = viewModel::deleteMenuItem,
                                onSaveCategoryButton = viewModel::saveCategoryButton,
                                onDeleteCustomCategoryButton = viewModel::deleteCustomCategoryButton,
                                onSaveSocialChannel = viewModel::saveSocialChannel,
                                onDeleteSocialChannel = viewModel::deleteSocialChannel,
                                onChangePassword = viewModel::changeAdminPassword,
                                onUpdateEmail = viewModel::updateAdminEmail,
                                onShowMessage = viewModel::postStatusMessage,
                                holidayEffectsEnabled = holidayEffectsEnabled,
                                holidayOverrideMode = holidayOverrideMode,
                                activeHoliday = activeHolidayState,
                                holidays = allHolidaysAdmin,
                                onSaveHolidaySettings = viewModel::saveHolidaySettings,
                                onSaveHoliday = viewModel::saveHoliday,
                                onDeleteCustomHoliday = viewModel::deleteCustomHoliday,
                                users = allUsersAdmin,
                                advertisers = allAdvertisersAdmin,
                                userSubmissions = allSubmissionsAdmin,
                                giveaways = allGiveawaysAdmin,
                                giveawayEntries = allGiveawayEntries,
                                onAdminSaveUser = viewModel::adminSaveUser,
                                onAdminToggleUserActive = viewModel::adminToggleUserActive,
                                onAdminModerateUser = viewModel::adminModerateUser,
                                onAdminDeleteUser = viewModel::adminDeleteUser,
                                cloudUsers = viewModel.cloudPortalUsers.collectAsStateWithLifecycle().value,
                                cloudUsersLoading = viewModel.cloudUsersLoading.collectAsStateWithLifecycle().value,
                                cloudUsersError = viewModel.cloudUsersError.collectAsStateWithLifecycle().value,
                                onSignInGoogleAdmin = {
                                    com.example.firebase.onGoogleSignInClicked(
                                        context = context,
                                        credentialManager = credentialManager,
                                        scope = scope,
                                        onAuthSuccess = {
                                            viewModel.refreshCloudPortalUsers(showToastOnError = true)
                                            viewModel.postStatusMessage("✓ Google-акаунт підключено")
                                        },
                                        onAuthError = { err ->
                                            viewModel.postStatusMessage("Google вхід: $err")
                                        }
                                    )
                                },
                                onRefreshCloudUsers = { viewModel.refreshCloudPortalUsers(showToastOnError = true) },
                                onAdminSaveCloudUser = viewModel::adminSaveCloudUser,
                                onAdminModerateCloudUser = viewModel::adminModerateCloudUser,
                                onAdminDeleteCloudUser = viewModel::adminDeleteCloudUser,
                                onAdminSaveAdvertiser = viewModel::adminSaveAdvertiser,
                                onAdminModerateAdvertiser = viewModel::adminModerateAdvertiser,
                                onAdminDeleteAdvertiser = viewModel::adminDeleteAdvertiser,
                                onAdminApproveSubmission = viewModel::adminApproveAndPublishSubmission,
                                onAdminRejectSubmission = viewModel::adminRejectSubmission,
                                onAdminToggleSubmissionEnabled = viewModel::adminToggleSubmissionEnabled,
                                onAdminDeleteSubmission = viewModel::adminDeleteSubmission,
                                onAdminSaveGiveaway = viewModel::adminSaveGiveaway,
                                onAdminDeleteGiveaway = viewModel::adminDeleteGiveaway,
                                onAdminDrawWinner = { giveawayId ->
                                    viewModel.adminDrawGiveawayWinner(giveawayId)
                                    cloudVm?.dispatchSiteBroadcast(
                                        appContext = appContext,
                                        category = CloudAlertCategory.GIFT_INFO,
                                        title = "Giveaway Winner Selected!",
                                        body = "Check your Member Cabinet for prize & postal gift tracking."
                                    )
                                },
                                isGoogleSignedIn = firebaseUser != null,
                                googleEmail = firebaseUser?.email.orEmpty(),
                                fcmToken = fcmToken,
                                onGoogleAlertsSignedIn = {
                                    viewModel.postStatusMessage("FCM cloud alerts activated")
                                },
                                onBroadcastCloudAlert = { category, alertTitle, alertBody, promo ->
                                    cloudVm?.dispatchSiteBroadcast(
                                        appContext = appContext,
                                        category = category,
                                        title = alertTitle,
                                        body = alertBody,
                                        promoCode = promo
                                    )
                                },
                                onSendPersonalGiftAlert = { alertTitle, alertBody, promo ->
                                    cloudVm?.sendPersonalGiftAlertToSelf(
                                        appContext = appContext,
                                        title = alertTitle,
                                        body = alertBody,
                                        promoCode = promo
                                    )
                                },
                                onOpenCloudAlerts = { showCloudAlertsDialog = true },
                                gitHubSyncState = gitHubSyncState,
                                onSyncGitHubNow = { viewModel.syncGitHubNow(manual = true) },
                                onInstallGitHubUpdateNow = viewModel::installOrDownloadAvailableUpdate,
                                onPublishCloudOta = viewModel::publishAllContentToCloudOta,
                                onCopyPortalFeedJson = {
                                    viewModel.exportPortalFeedJson { json ->
                                        clipboard.setText(AnnotatedString(json))
                                        viewModel.postStatusMessage(
                                            PortalText.tr(
                                                language,
                                                uk = "portal-feed.json скопійовано! Вставте у GitHub, і додаток оновиться у всіх без APK.",
                                                de = "portal-feed.json kopiert! Bei GitHub einfügen — Live-Update ohne APK.",
                                                en = "portal-feed.json copied! Paste on GitHub to update all users with zero APK download.",
                                                he = "portal-feed.json הועתק! הדביקו ב-GitHub לעדכון חי ללא הורדת APK.",
                                                fr = "portal-feed.json copié ! Collez sur GitHub pour mettre à jour sans APK.",
                                                ru = "portal-feed.json скопирован! Вставьте в GitHub — контент обновится у всех без скачивания APK."
                                            )
                                        )
                                    }
                                },
                                onSaveGitHubToken = viewModel::saveGitHubToken,
                                onClearGitHubToken = viewModel::clearGitHubToken,
                                onSetGitHubAutoPublish = viewModel::setGitHubAutoPublishEnabled,
                                onPublishGitHubNow = { viewModel.publishPortalFeedToGitHubNow(manual = true) },
                                adFeedConfig = adFeedConfig,
                                onSaveAdFeedConfig = viewModel::saveAdFeedConfig,
                                yaGameConfig = yaGameConfig,
                                onSaveYaGameConfig = viewModel::saveYaGameConfig,
                                facebookConfig = facebookConfig,
                                onSaveFacebookConfig = viewModel::saveFacebookConfig,
                                yaTechCatalog = yaTechCatalog,
                                yaTechSettings = yaTechSettings,
                                isYaTechSyncing = isYaTechSyncing,
                                onSaveYaTechSettings = { next -> scope.launch { yaTechRepository.saveSettings(next) } },
                                onSyncYaTechNow = {
                                    scope.launch {
                                        val res = yaTechRepository.syncFromRemote()
                                        viewModel.postStatusMessage(res.message)
                                    }
                                },
                                onApproveAllYaTech = { scope.launch { yaTechRepository.approveAllProducts() } },
                                onSaveYaTechProduct = { p -> scope.launch { yaTechRepository.upsertProduct(p) } },
                                onDeleteYaTechProduct = { id -> scope.launch { yaTechRepository.deleteProduct(id) } },
                                onSaveYaTechCategory = { c -> scope.launch { yaTechRepository.upsertCategory(c) } },
                                onDeleteYaTechCategory = { id -> scope.launch { yaTechRepository.deleteCategory(id) } },
                                onSaveYaTechBrand = { b -> scope.launch { yaTechRepository.upsertBrand(b) } },
                                onDeleteYaTechBrand = { id -> scope.launch { yaTechRepository.deleteBrand(id) } },
                                onEnsureYaTechBrand = { name, categoryId -> yaTechRepository.ensureBrand(name, categoryId) },
                                onCopyYaTechMedia = { uri, productId -> yaTechRepository.copyPickedMediaToLocal(uri, productId) },
                                adminFeedbackState = adminFeedbackState,
                                localAdminFeedback = allLocalFeedbackAdmin,
                                onReviewFeedback = { feedbackId, status, adminNote ->
                                    if (feedbackId.startsWith(LOCAL_FEEDBACK_ID_PREFIX)) {
                                        viewModel.adminReviewLocalFeedback(feedbackId, status, adminNote)
                                    } else {
                                        feedbackVm?.reviewFeedbackAsAdmin(
                                            feedbackId = feedbackId,
                                            status = status,
                                            adminNote = adminNote,
                                            successMessage = PortalText.tr(
                                                language,
                                                uk = "Статус відгуку оновлено.",
                                                de = "Feedback-Status aktualisiert.",
                                                en = "Feedback review saved.",
                                                he = "סטטוס המשוב עודכן.",
                                                fr = "Modération enregistrée.",
                                                ru = "Статус отзыва обновлён."
                                            )
                                        )
                                    }
                                },
                                onDeleteFeedback = { feedbackId ->
                                    if (feedbackId.startsWith(LOCAL_FEEDBACK_ID_PREFIX)) {
                                        viewModel.adminDeleteLocalFeedback(feedbackId)
                                    } else {
                                        feedbackVm?.deleteFeedback(
                                            feedbackId = feedbackId,
                                            successMessage = PortalText.tr(
                                                language,
                                                uk = "Відгук видалено.",
                                                de = "Feedback gelöscht.",
                                                en = "Feedback deleted.",
                                                he = "המשוב נמחק.",
                                                fr = "Retour supprimé.",
                                                ru = "Отзыв удалён."
                                            )
                                        )
                                    }
                                },
                                adminAiDraftState = adminAiDraftState,
                                onGenerateAdminDealCopy = { title, brand, url, promo ->
                                    YaHalyavaAnalytics.logAiAssistantUsed(appContext, "admin_copywriter")
                                    aiAssistantVm.generateAdminDealCopy(
                                        title = title,
                                        brand = brand,
                                        url = url,
                                        promoCode = promo,
                                        language = language
                                    )
                                },
                                onResetAdminAiDraft = aiAssistantVm::resetAdminDraft
                            )
                        }
                    }
                }
                }
            }
        }

        ContentProtectionFlagEffect(isAdminAuthenticated = isAdminAuthenticated)

        if (activeHoliday != HolidayTheme.NONE) {
            HolidayVisualOverlay(
                holiday = activeHoliday,
                isDarkTheme = isDarkTheme
            )
        }

        ContentProtectionWatermark(
            visible = !isAdminAuthenticated,
            isDarkTheme = isDarkTheme
        )

        if (showMenuSheet) {
            PortalMenuSheet(
                language = language,
                menuItems = visibleMenuItems,
                categoryButtons = visibleCategoryButtons,
                selectedCategoryKey = selectedCategoryKey,
                onSelectCategoryKey = { key ->
                    viewModel.selectCategoryKey(key)
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.HOME) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onSearchKeyword = { keyword ->
                    viewModel.selectCategoryKey(DealCategory.ALL.name)
                    viewModel.updateSearchQuery(keyword)
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.HOME) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onOpenMenuItemDetail = { menuId ->
                    navController.navigate(Routes.menuDetail(menuId))
                },
                onOpenAdmin = {
                    navController.navigate(Routes.ADMIN) {
                        popUpTo(Routes.HOME) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onOpenAdPricing = {
                    navController.navigate(Routes.AD_PRICING) {
                        launchSingleTop = true
                    }
                },
                onDismiss = { showMenuSheet = false },
                socialChannels = visibleSocialChannels,
                onShowMessage = viewModel::postStatusMessage,
                currentUser = currentUser,
                onOpenUserCabinet = {
                    navController.navigate(Routes.USER_CABINET) {
                        launchSingleTop = true
                    }
                },
                onOpenFeedback = {
                    navController.navigate(Routes.FEEDBACK) {
                        launchSingleTop = true
                    }
                },
                equippedHunterBadge = equippedHunterBadge,
                onOpenHunterQuiz = {
                    navController.navigate(Routes.HUNTER_QUIZ) {
                        launchSingleTop = true
                    }
                },
                onOpenYaGame = {
                    navController.navigate(Routes.YAGAME) {
                        launchSingleTop = true
                    }
                },
                onOpenAiAssistant = { showAiAssistantDialog = true },
                isAutoUpdateEnabled = autoUpdateAppMode,
                onToggleAutoUpdate = viewModel::setAutoUpdateAppMode,
                gitHubSyncState = gitHubSyncState,
                onCheckUpdatesNow = { viewModel.syncGitHubNow(manual = true) },
                onInstallAppUpdate = viewModel::installOrDownloadAvailableUpdate
            )
        }

        if (showCloudAlertsDialog) {
            CloudAlertsDialog(
                language = language,
                isGoogleSignedIn = firebaseUser != null,
                googleEmail = firebaseUser?.email.orEmpty(),
                fcmToken = fcmToken,
                topicNewContent = topicNewContent,
                topicSiteUpdates = topicSiteUpdates,
                topicGiftAlerts = topicGiftAlerts,
                personalizedAlertsState = personalizedAlertsState,
                siteBroadcastsState = siteBroadcastsState,
                localUser = currentUser,
                onUpdateTopics = { newContent, siteUpdates, giftAlerts ->
                    cloudVm?.updateTopicPreferences(newContent, siteUpdates, giftAlerts, currentUser)
                },
                onRefreshFcmToken = {
                    cloudVm?.refreshFcmToken(currentUser)
                },
                onAcknowledgeAlert = { alertId ->
                    cloudVm?.acknowledgeAlert(alertId)
                },
                onDeletePersonalizedAlert = { alertId ->
                    cloudVm?.deletePersonalizedAlert(alertId)
                },
                onSendTestGiftAlert = {
                    cloudVm?.sendPersonalGiftAlertToSelf(
                        appContext = appContext,
                        title = PortalText.tr(
                            language,
                            uk = "Персональний подарунок від YaHalyava 🎁",
                            de = "Persönliches Geschenk von YaHalyava 🎁",
                            en = "Personalized Gift Info from YaHalyava 🎁",
                            he = "מידע על מתנה אישית מ-YaHalyava 🎁",
                            fr = "Cadeau personnalisé YaHalyava 🎁",
                            ru = "Персональный подарок от YaHalyava 🎁"
                        ),
                        body = if (currentUser?.postalAddress?.isNotBlank() == true) {
                            "Gift check active for ${currentUser?.fullName} (${currentUser?.postalAddress})."
                        } else {
                            "You are subscribed for personalized birthday & giveaway alerts!"
                        },
                        promoCode = "GIFT-YAHALYAVA",
                        giftTag = "VIP Gift Alert"
                    )
                },
                onOpenDealId = { dealId ->
                    navController.navigate(Routes.detail(dealId)) {
                        launchSingleTop = true
                    }
                },
                onSignOutGoogle = {
                    signOutGoogle(
                        credentialManager = credentialManager,
                        scope = scope,
                        context = appContext,
                        onSignOutComplete = {
                            viewModel.postStatusMessage(
                                PortalText.tr(
                                    language,
                                    uk = "Вийшли з Google FCM",
                                    de = "Von Google FCM abgemeldet",
                                    en = "Signed out of Google FCM",
                                    he = "התנתקת מ-Google FCM",
                                    fr = "Déconnecté de Google FCM",
                                    ru = "Вышли из Google FCM"
                                )
                            )
                        }
                    )
                },
                onShowMessage = viewModel::postStatusMessage,
                onDismiss = { showCloudAlertsDialog = false }
            )
        }

        if (showSmartSearchDialog) {
            SmartSearchDialog(
                language = language,
                initialQuery = searchQuery,
                uiState = smartSearchUiState,
                onRunMatch = { query, bitmap ->
                    YaHalyavaAnalytics.logSmartSearchUsed(appContext, hasPhoto = bitmap != null)
                    smartSearchVm.runSmartSearch(
                        query = query,
                        imageBitmap = bitmap,
                        catalog = allDealsAdmin.ifEmpty { filteredDeals },
                        language = language,
                        currentUser = currentUser
                    )
                },
                onSelectDeal = { deal ->
                    navController.navigate(Routes.detail(deal.id)) {
                        launchSingleTop = true
                    }
                },
                onDismiss = { showSmartSearchDialog = false }
            )
        }

        if (showAiAssistantDialog) {
            AiAssistantDialog(
                language = language,
                messages = aiMessages,
                isBusy = isAiChatBusy,
                errorMessage = aiChatError,
                onSend = { prompt, bitmap ->
                    YaHalyavaAnalytics.logAiAssistantUsed(
                        appContext,
                        if (bitmap != null) "chat_photo" else "chat_text"
                    )
                    aiAssistantVm.sendChatMessage(
                        promptText = prompt,
                        imageBitmap = bitmap,
                        catalog = allDealsAdmin.ifEmpty { filteredDeals },
                        language = language,
                        currentUser = currentUser
                    )
                },
                onResetChat = { aiAssistantVm.resetChat(language) },
                onDismiss = { showAiAssistantDialog = false }
            )
        }

        if (showSupportSheet) {
            SupportHelpSheet(
                language = language,
                socialChannels = visibleSocialChannels,
                isScreenProtectionActive = !isAdminAuthenticated,
                onOpenFeedback = {
                    navController.navigate(Routes.FEEDBACK) {
                        launchSingleTop = true
                    }
                },
                onShowMessage = viewModel::postStatusMessage,
                onDismiss = { showSupportSheet = false }
            )
        }
        }

        AnimatedVisibility(
            visible = showStartupSplash,
            enter = fadeIn(animationSpec = tween(durationMillis = 150)),
            exit = fadeOut(animationSpec = tween(durationMillis = 420)) +
                scaleOut(targetScale = 1.04f, animationSpec = tween(durationMillis = 420))
        ) {
            YaHalyavaStartupSplash(
                language = language,
                onDismiss = { showStartupSplash = false }
            )
        }

        if (fullBlockStatus.isBlocked && !showStartupSplash) {
            com.example.ui.components.BlockedAccessOverlay(
                status = fullBlockStatus,
                onRecheck = {
                    scope.launch {
                        runCatching {
                            fullBlockStatus = com.example.firebase.SecurityShieldRepository.runStartupProtectionCheck(
                                context = appContext,
                                email = currentUser?.email.orEmpty(),
                                phone = currentUser?.phone.orEmpty(),
                                displayName = currentUser?.fullName.orEmpty(),
                                force = true
                            )
                        }
                    }
                }
            )
        }
    }
}

