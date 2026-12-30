package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.local.AdminPreferencesRepository
import com.example.data.local.ApkAutoUpdater
import com.example.data.local.ApkDownloadStatus
import com.example.data.local.ApkInstallEvent
import com.example.data.local.ApkInstallFailureReason
import com.example.data.local.ApkVerificationResult
import com.example.data.local.GitHubAutoSyncManager
import com.example.data.local.GitHubReleaseInfo
import com.example.data.local.GitHubSyncUiState
import com.example.data.local.YaHalyavaRepository
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.example.data.model.AccountAccessStatus
import com.example.data.model.AccountModerationHelper
import com.example.data.model.ActiveHolidayState
import com.example.data.model.AdCurrency
import com.example.data.model.AdFeedConfig
import com.example.data.model.FacebookAutopostConfig
import com.example.data.model.YaGameConfig
import com.example.data.model.AdOrderEntity
import com.example.data.model.AdOrderStatus
import com.example.data.model.AdPlacementEntity
import com.example.data.model.AdPricingPlanEntity
import com.example.data.model.AdvertiserEntity
import com.example.data.model.CategoryButtonEntity
import com.example.data.model.DealBadge
import com.example.data.model.DealCategory
import com.example.data.model.DealEntity
import com.example.data.model.GiveawayEntity
import com.example.data.model.GiveawayEntryEntity
import com.example.data.model.HOLIDAY_MODE_AUTO
import com.example.data.model.HolidayEntity
import com.example.data.model.HolidayTheme
import com.example.data.model.LOCAL_FEEDBACK_ID_PREFIX
import com.example.data.model.LocalFeedbackEntity
import com.example.data.model.MenuItemEntity
import com.example.data.model.PortalLanguage
import com.example.data.model.SocialChannelEntity
import com.example.data.model.ThemeMode
import com.example.data.model.UserAccountEntity
import com.example.data.model.UserSubmissionEntity
import com.example.data.model.resolveActiveHolidayState
import com.example.data.model.resolveEffectiveHoliday
import com.example.firebase.CloudBookmarkEntry
import com.example.firebase.CloudBookmarksRepository
import com.example.firebase.FeedbackCategory
import com.example.firebase.FeedbackEntry
import com.example.firebase.FeedbackStatus
import com.example.firebase.FeedbackType
import com.example.firebase.CloudPortalUser
import com.example.firebase.PortalCloudContentRepository
import com.example.firebase.PortalContentItem
import com.example.firebase.PortalContentType
import com.example.firebase.PortalUsersRepository
import com.example.firebase.SocialAuthProfile
import com.example.firebase.YaHalyavaAnalytics
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.example.ui.components.resolveModerationErrorMessage
import java.util.Calendar
import java.util.Date
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

sealed interface RecoveryUiState {
    data object Idle : RecoveryUiState
    data class CodeGenerated(val email: String, val generatedCode: String) : RecoveryUiState
    data object Completed : RecoveryUiState
    data class Error(val messageKey: String) : RecoveryUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class YaHalyavaViewModel(
    private val repository: YaHalyavaRepository,
    private val adminPrefs: AdminPreferencesRepository
) : ViewModel() {

    private val portalUsersRepo by lazy { PortalUsersRepository(adminPrefs.appContext) }

    private val _cloudPortalUsers = MutableStateFlow<List<CloudPortalUser>>(emptyList())
    val cloudPortalUsers: StateFlow<List<CloudPortalUser>> = _cloudPortalUsers.asStateFlow()

    private val _cloudUsersLoading = MutableStateFlow(false)
    val cloudUsersLoading: StateFlow<Boolean> = _cloudUsersLoading.asStateFlow()

    private val _cloudUsersError = MutableStateFlow<String?>(null)
    val cloudUsersError: StateFlow<String?> = _cloudUsersError.asStateFlow()

    val language: StateFlow<PortalLanguage> = adminPrefs.portalLanguage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PortalLanguage.UK)

    val themeMode: StateFlow<ThemeMode> = adminPrefs.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThemeMode.SYSTEM)

    val defaultSessionMinutes: StateFlow<Int> = adminPrefs.adminSessionMinutes
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            AdminPreferencesRepository.DEFAULT_SESSION_MINUTES
        )

    val humorAutoRotate: StateFlow<Boolean> = adminPrefs.humorAutoRotate
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val humorIntervalSeconds: StateFlow<Int> = adminPrefs.humorIntervalSeconds
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            AdminPreferencesRepository.DEFAULT_HUMOR_INTERVAL_SECONDS
        )

    val panicButtonEnabled: StateFlow<Boolean> = adminPrefs.panicButtonEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    private val _isPanicModeActive = MutableStateFlow(false)
    val isPanicModeActive: StateFlow<Boolean> = _isPanicModeActive.asStateFlow()

    private val _panicQuoteIndex = MutableStateFlow(0)
    val panicQuoteIndex: StateFlow<Int> = _panicQuoteIndex.asStateFlow()

    val holidayEffectsEnabled: StateFlow<Boolean> = adminPrefs.holidayEffectsEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val holidayOverrideMode: StateFlow<String> = adminPrefs.holidayOverrideMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HOLIDAY_MODE_AUTO)

    val adminEmail: StateFlow<String> = adminPrefs.adminEmail
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            AdminPreferencesRepository.DEFAULT_ADMIN_EMAIL
        )

    val autoUpdateAppMode: StateFlow<Boolean> = adminPrefs.autoUpdateAppMode
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    private val _selectedCategoryKey = MutableStateFlow(DealCategory.ALL.name)
    val selectedCategoryKey: StateFlow<String> = _selectedCategoryKey.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isAdminAuthenticated = MutableStateFlow(false)
    val isAdminAuthenticated: StateFlow<Boolean> = _isAdminAuthenticated.asStateFlow()

    private val _sessionRemainingSeconds = MutableStateFlow<Int?>(null)
    val sessionRemainingSeconds: StateFlow<Int?> = _sessionRemainingSeconds.asStateFlow()

    private val _authErrorKey = MutableStateFlow<String?>(null)
    val authErrorKey: StateFlow<String?> = _authErrorKey.asStateFlow()

    private val _recoveryState = MutableStateFlow<RecoveryUiState>(RecoveryUiState.Idle)
    val recoveryState: StateFlow<RecoveryUiState> = _recoveryState.asStateFlow()

    // Advertiser auth & recovery states
    private val _advertiserAuthErrorKey = MutableStateFlow<String?>(null)
    val advertiserAuthErrorKey: StateFlow<String?> = _advertiserAuthErrorKey.asStateFlow()

    private val _advertiserRecoveryState = MutableStateFlow<RecoveryUiState>(RecoveryUiState.Idle)
    val advertiserRecoveryState: StateFlow<RecoveryUiState> = _advertiserRecoveryState.asStateFlow()

    // Regular user auth & recovery states
    private val _userAuthErrorKey = MutableStateFlow<String?>(null)
    val userAuthErrorKey: StateFlow<String?> = _userAuthErrorKey.asStateFlow()

    private val _userRecoveryState = MutableStateFlow<RecoveryUiState>(RecoveryUiState.Idle)
    val userRecoveryState: StateFlow<RecoveryUiState> = _userRecoveryState.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _jokeIndex = MutableStateFlow(0)
    val jokeIndex: StateFlow<Int> = _jokeIndex.asStateFlow()

    private val _gitHubSyncState = MutableStateFlow(GitHubSyncUiState())
    val gitHubSyncState: StateFlow<GitHubSyncUiState> = _gitHubSyncState.asStateFlow()

    val adFeedConfig: StateFlow<AdFeedConfig> = adminPrefs.adFeedConfig
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AdFeedConfig())

    val yaGameConfig: StateFlow<YaGameConfig> = adminPrefs.yaGameConfig
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), YaGameConfig())

    val facebookConfig: StateFlow<FacebookAutopostConfig> = adminPrefs.facebookConfig
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FacebookAutopostConfig())

    private val _isPromoterSyncing = MutableStateFlow(false)
    val isPromoterSyncing: StateFlow<Boolean> = _isPromoterSyncing.asStateFlow()

    private var timerJob: Job? = null
    private var apkDownloadJob: Job? = null
    private var gitHubAutoPublishJob: Job? = null
    private val gitHubPublishMutex = Mutex()
    private var pendingInstallAfterPermission = false
    private var previousCloudBookmarkKeys: Set<String> = emptySet()

    private val clockTickerFlow: Flow<Long> = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(15_000L)
        }
    }

    val allHolidaysForAdmin: StateFlow<List<HolidayEntity>> = repository.allHolidays
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeHolidayState: StateFlow<ActiveHolidayState> = combine(
        holidayEffectsEnabled,
        holidayOverrideMode,
        allHolidaysForAdmin,
        language,
        clockTickerFlow
    ) { enabled, mode, holidays, lang, nowMillis ->
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        resolveActiveHolidayState(enabled, mode, holidays, lang, cal)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        ActiveHolidayState.fromBuiltInTheme(
            resolveEffectiveHoliday(true, HOLIDAY_MODE_AUTO),
            PortalLanguage.UK
        )
    )

    val activeHoliday: StateFlow<HolidayTheme> = combine(
        activeHolidayState,
        MutableStateFlow(Unit)
    ) { state, _ -> state.styleTheme }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            resolveEffectiveHoliday(true, HOLIDAY_MODE_AUTO)
        )

    val visibleCategoryButtons: StateFlow<List<CategoryButtonEntity>> = repository.visibleCategoryButtons
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCategoryButtonsForAdmin: StateFlow<List<CategoryButtonEntity>> = repository.allCategoryButtons
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val visibleMenuItems: StateFlow<List<MenuItemEntity>> = repository.visibleMenuItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMenuItemsForAdmin: StateFlow<List<MenuItemEntity>> = repository.allMenuItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredDeals: StateFlow<List<DealEntity>> = combine(
        repository.publishedDeals,
        _selectedCategoryKey,
        _searchQuery,
        visibleCategoryButtons,
        combine(_isPanicModeActive, panicButtonEnabled) { active, enabled -> active && enabled }
    ) { deals, categoryKey, query, categoryButtons, isPanicActive ->
        val trimmed = query.trim()
        val selectedCustomButton = categoryButtons.firstOrNull { it.categoryKey == categoryKey }
        val isBuiltInCategory = DealCategory.entries.any { it.name == categoryKey }

        deals.filter { deal ->
            val isAid = deal.category == DealCategory.HUMANITARIAN.name ||
                deal.syncKey.startsWith("aid_news_", ignoreCase = true) ||
                deal.syncKey.startsWith("to4ka_aid_", ignoreCase = true)
            val matchesCategory = if (isPanicActive) {
                !isAid && (
                    deal.category == DealCategory.GRATISPROBEN.name ||
                        deal.category == DealCategory.GEWINNSPIELE.name ||
                        deal.badge == DealBadge.GRATIS.name
                    )
            } else {
                when {
                    categoryKey == DealCategory.ALL.name -> true
                    isBuiltInCategory -> deal.category == categoryKey
                    selectedCustomButton != null -> {
                        val kw = selectedCustomButton.filterKeyword.ifBlank { selectedCustomButton.customLabel }.trim()
                        kw.isEmpty() ||
                            deal.title.contains(kw, ignoreCase = true) ||
                            deal.summary.contains(kw, ignoreCase = true) ||
                            deal.description.contains(kw, ignoreCase = true) ||
                            deal.brandName.contains(kw, ignoreCase = true) ||
                            deal.promoCode.contains(kw, ignoreCase = true)
                    }
                    else -> true
                }
            }
            val matchesQuery = trimmed.isEmpty() ||
                deal.title.contains(trimmed, ignoreCase = true) ||
                deal.summary.contains(trimmed, ignoreCase = true) ||
                deal.description.contains(trimmed, ignoreCase = true) ||
                deal.brandName.contains(trimmed, ignoreCase = true) ||
                deal.promoCode.contains(trimmed, ignoreCase = true)
            matchesCategory && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val featuredDeals: StateFlow<List<DealEntity>> = repository.publishedDeals
        .combine(MutableStateFlow(Unit)) { deals, _ -> deals.filter { it.isFeatured } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarkedDeals: StateFlow<List<DealEntity>> = repository.bookmarkedDeals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allDealsForAdmin: StateFlow<List<DealEntity>> = repository.allDeals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeAds: StateFlow<List<AdPlacementEntity>> = combine(
        repository.activeAds,
        clockTickerFlow
    ) { ads, nowMillis ->
        ads.filter { it.isCurrentlyLive(nowMillis) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAdsForAdmin: StateFlow<List<AdPlacementEntity>> = repository.allAds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activePricingPlans: StateFlow<List<AdPricingPlanEntity>> = repository.activePricingPlans
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPricingPlansForAdmin: StateFlow<List<AdPricingPlanEntity>> = repository.allPricingPlans
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAdOrdersForAdmin: StateFlow<List<AdOrderEntity>> = repository.allAdOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val visibleSocialChannels: StateFlow<List<SocialChannelEntity>> = repository.visibleSocialChannels
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSocialChannelsForAdmin: StateFlow<List<SocialChannelEntity>> = repository.allSocialChannels
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentAdvertiser: StateFlow<AdvertiserEntity?> = adminPrefs.advertiserSessionId
        .flatMapLatest { id ->
            if (id == null) flowOf(null) else repository.observeAdvertiser(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val advertiserOrders: StateFlow<List<AdOrderEntity>> = adminPrefs.advertiserSessionId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.observeOrdersForAdvertiser(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentUser: StateFlow<UserAccountEntity?> = adminPrefs.userSessionId
        .flatMapLatest { id ->
            if (id == null) flowOf(null) else repository.observeUser(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val currentUserSubmissions: StateFlow<List<UserSubmissionEntity>> = adminPrefs.userSessionId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.observeSubmissionsForUser(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeGiveaways: StateFlow<List<GiveawayEntity>> = repository.activeGiveaways
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allGiveawayEntries: StateFlow<List<GiveawayEntryEntity>> = repository.allGiveawayEntries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allUsersForAdmin: StateFlow<List<UserAccountEntity>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAdvertisersForAdmin: StateFlow<List<AdvertiserEntity>> = repository.allAdvertisers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSubmissionsForAdmin: StateFlow<List<UserSubmissionEntity>> = repository.allUserSubmissions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentUserLocalFeedback: StateFlow<List<FeedbackEntry>> = adminPrefs.userSessionId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.observeLocalFeedbackForUser(id)
        }
        .map { list -> list.map { it.toFeedbackEntry() } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allLocalFeedbackForAdmin: StateFlow<List<FeedbackEntry>> = repository.allLocalFeedback
        .map { list -> list.map { it.toFeedbackEntry() } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _lastLocalFeedbackSubmittedId = MutableStateFlow<String?>(null)
    val lastLocalFeedbackSubmittedId: StateFlow<String?> = _lastLocalFeedbackSubmittedId.asStateFlow()

    val allGiveawaysForAdmin: StateFlow<List<GiveawayEntity>> = repository.allGiveaways
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            ApkAutoUpdater.installEvents.collect { event ->
                handleApkInstallEvent(event)
            }
        }

        viewModelScope.launch {
            repository.ensureSeeded()
            val savedFeedVersion = adminPrefs.lastGitHubFeedVersion.first()
            val savedSyncMillis = adminPrefs.lastGitHubSyncMillis.first()
            val hasToken = adminPrefs.hasGitHubToken.first()
            val autoPub = adminPrefs.gitHubAutoPublishEnabled.first()
            _gitHubSyncState.value = _gitHubSyncState.value.copy(
                lastFeedVersion = savedFeedVersion,
                lastSyncMillis = savedSyncMillis,
                hasGitHubToken = hasToken,
                gitHubAutoPublishEnabled = autoPub
            )
            val currentLang = adminPrefs.portalLanguage.first()
            repository.syncFromYarPrintSite(currentLang)
            launch { syncPromoterInUaInternal(manual = false) }
            launch { syncHumanitarianAidInternal(manual = false) }
            syncGitHubInternal(manual = false)
        }

        // Background zero-APK auto-sync (GitHub + deals + humanitarian news -> YaHalyava) every 5 minutes while app is active
        viewModelScope.launch {
            while (true) {
                delay(5 * 60_000L)
                launch { syncPromoterInUaInternal(manual = false) }
                launch { syncHumanitarianAidInternal(manual = false) }
                syncGitHubInternal(manual = false)
            }
        }

        // Enforce active session moderation immediately if admin bans/blocks signed-in user or advertiser
        viewModelScope.launch {
            currentUser.collectLatest { user ->
                if (user != null && user.accessStatus() != AccountAccessStatus.ACTIVE) {
                    adminPrefs.setUserSessionId(null)
                    val key = if (user.accessStatus() == AccountAccessStatus.TEMP_BANNED) {
                        AccountModerationHelper.encodeTempBanError(user.banUntilMillis ?: System.currentTimeMillis(), user.banReason)
                    } else {
                        AccountModerationHelper.encodePermanentBlockError(user.banReason)
                    }
                    _userAuthErrorKey.value = key
                    resolveModerationErrorMessage(key, language.value)?.let { postStatusMessage(it) }
                }
            }
        }
        viewModelScope.launch {
            currentAdvertiser.collectLatest { adv ->
                if (adv != null && adv.accessStatus() != AccountAccessStatus.ACTIVE) {
                    adminPrefs.setAdvertiserSessionId(null)
                    val key = if (adv.accessStatus() == AccountAccessStatus.TEMP_BANNED) {
                        AccountModerationHelper.encodeTempBanError(adv.banUntilMillis ?: System.currentTimeMillis(), adv.banReason)
                    } else {
                        AccountModerationHelper.encodePermanentBlockError(adv.banReason)
                    }
                    _advertiserAuthErrorKey.value = key
                    resolveModerationErrorMessage(key, language.value)?.let { postStatusMessage(it) }
                }
            }
        }

        // Timed automatic joke rotation controlled by Admin settings
        viewModelScope.launch {
            combine(humorAutoRotate, humorIntervalSeconds) { enabled, seconds ->
                enabled to seconds
            }.collectLatest { (enabled, seconds) ->
                if (enabled) {
                    while (true) {
                        delay(seconds * 1000L)
                        nextJoke()
                    }
                }
            }
        }
    }

    fun observeDeal(dealId: Long): Flow<DealEntity?> = repository.observeDeal(dealId)

    fun observeMenuItem(menuId: Long): Flow<MenuItemEntity?> = repository.observeMenuItem(menuId)

    fun setLanguage(lang: PortalLanguage) {
        viewModelScope.launch {
            adminPrefs.setLanguage(lang)
            runCatching { repository.syncFromYarPrintSite(lang) }
        }
    }

    fun toggleTheme(currentlyDark: Boolean) {
        viewModelScope.launch {
            adminPrefs.setThemeMode(if (currentlyDark) ThemeMode.LIGHT else ThemeMode.DARK)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            adminPrefs.setThemeMode(mode)
        }
    }

    fun setHumorAutoRotate(enabled: Boolean) {
        viewModelScope.launch {
            adminPrefs.setHumorAutoRotate(enabled)
        }
    }

    fun setHumorIntervalSeconds(seconds: Int) {
        viewModelScope.launch {
            adminPrefs.setHumorIntervalSeconds(seconds)
        }
    }

    fun setPanicButtonEnabled(enabled: Boolean) {
        if (!enabled) {
            _isPanicModeActive.value = false
        }
        viewModelScope.launch {
            adminPrefs.setPanicButtonEnabled(enabled)
        }
    }

    fun togglePanicMode() {
        if (!panicButtonEnabled.value) {
            _isPanicModeActive.value = false
            return
        }
        val next = !_isPanicModeActive.value
        _isPanicModeActive.value = next
        if (next) {
            _selectedCategoryKey.value = DealCategory.ALL.name
            _panicQuoteIndex.value = _panicQuoteIndex.value + 1
        }
    }

    fun nextPanicQuote() {
        _panicQuoteIndex.value = _panicQuoteIndex.value + 1
    }

    fun disablePanicMode() {
        _isPanicModeActive.value = false
    }

    fun saveHolidaySettings(enabled: Boolean, mode: String) {
        viewModelScope.launch {
            adminPrefs.saveHolidaySettings(enabled, mode)
            postStatusMessage(
                if (!enabled) {
                    PortalText.tr(
                        language.value,
                        uk = "Святкову візуалізацію вимкнено та збережено",
                        de = "Festtags-Effekte deaktiviert und gespeichert",
                        en = "Holiday visuals disabled and saved",
                        he = "אפקטי החגים כובו ונשמרו",
                        fr = "Effets de fêtes désactivés et enregistrés",
                        ru = "Праздничная визуализация отключена и сохранена"
                    )
                } else {
                    PortalText.tr(
                        language.value,
                        uk = "Святкові налаштування збережено!",
                        de = "Festtags-Einstellungen gespeichert!",
                        en = "Holiday settings saved!",
                        he = "הגדרות החגים נשמרו!",
                        fr = "Paramètres des fêtes enregistrés !",
                        ru = "Настройки праздников сохранены!"
                    )
                }
            )
        }
    }

    fun saveHoliday(holiday: HolidayEntity) {
        viewModelScope.launch {
            repository.saveHoliday(holiday)
            postStatusMessage(
                PortalText.tr(
                    language.value,
                    uk = "Свято збережено!",
                    de = "Feiertag gespeichert!",
                    en = "Holiday saved!",
                    he = "החג נשמר!",
                    fr = "Fête enregistrée !",
                    ru = "Праздник сохранён!"
                )
            )
        }
    }

    fun deleteCustomHoliday(holiday: HolidayEntity) {
        viewModelScope.launch {
            if (holidayOverrideMode.value.equals(holiday.selectionKey(), ignoreCase = true)) {
                adminPrefs.saveHolidaySettings(holidayEffectsEnabled.value, HOLIDAY_MODE_AUTO)
            }
            repository.deleteCustomHoliday(holiday.id)
            postStatusMessage(
                PortalText.tr(
                    language.value,
                    uk = "Свято видалено",
                    de = "Feiertag gelöscht",
                    en = "Holiday deleted",
                    he = "החג נמחק",
                    fr = "Fête supprimée",
                    ru = "Праздник удалён"
                )
            )
        }
    }

    fun syncYarPrintNow() {
        viewModelScope.launch {
            repository.syncFromYarPrintSite(language.value)
            postStatusMessage(
                PortalText.tr(
                    language.value,
                    uk = "Дані з yarprint.pp.ua оновлено під логотипом YaHalyava",
                    de = "Daten von yarprint.pp.ua unter YaHalyava-Logo aktualisiert",
                    en = "Synced yarprint.pp.ua info with YaHalyava branding",
                    he = "המידע מ-yarprint.pp.ua סונכרן תחת לוגו YaHalyava",
                    fr = "Infos yarprint.pp.ua synchronisées avec le logo YaHalyava",
                    ru = "Данные с yarprint.pp.ua обновлены с логотипом YaHalyava"
                )
            )
        }
    }

    fun syncPromoterInUaNow() {
        viewModelScope.launch {
            syncPromoterInUaInternal(manual = true)
        }
    }

    fun syncHumanitarianAidNow(manual: Boolean = true) {
        viewModelScope.launch {
            syncHumanitarianAidInternal(manual = manual)
        }
    }

    private suspend fun syncHumanitarianAidInternal(manual: Boolean) {
        try {
            val protectedKeys = adminPrefs.adminEditedDealKeys.first()
            val stats = repository.syncHumanitarianAidNews(protectedSyncKeys = protectedKeys)
            if (manual) {
                if (stats.error == null) {
                    postStatusMessage(
                        PortalText.tr(
                            language.value,
                            uk = "Новини допомоги оновлено: +${stats.insertedCount} нових, ${stats.updatedCount} оновлено (посилання з 🔒).",
                            de = "Hilfe-News aktualisiert: +${stats.insertedCount} neu, ${stats.updatedCount} aktualisiert.",
                            en = "Aid news updated: +${stats.insertedCount} new, ${stats.updatedCount} updated (links locked).",
                            he = "חדשות סיוע עודכנו: +${stats.insertedCount}.",
                            fr = "Actualités d'aide : +${stats.insertedCount} nouvelles.",
                            ru = "Новости помощи обновлены: +${stats.insertedCount} новых, ${stats.updatedCount} обновлено (ссылки с 🔒)."
                        )
                    )
                } else {
                    postStatusMessage(
                        PortalText.tr(
                            language.value,
                            uk = "Не вдалося оновити новини допомоги (${stats.error})",
                            de = "Hilfe-News konnten nicht geladen werden (${stats.error})",
                            en = "Could not refresh aid news (${stats.error})",
                            he = "לא ניתן לרענן חדשות (${stats.error})",
                            fr = "Échec de mise à jour (${stats.error})",
                            ru = "Не удалось обновить новости помощи (${stats.error})"
                        )
                    )
                }
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: Throwable) {
            if (manual) {
                postStatusMessage(
                    PortalText.tr(
                        language.value,
                        uk = "Помилка оновлення новин допомоги",
                        de = "Fehler beim Laden der Hilfe-News",
                        en = "Error refreshing aid news",
                        he = "שגיאה בטעינת חדשות",
                        fr = "Erreur de chargement",
                        ru = "Ошибка обновления новостей помощи"
                    )
                )
            }
        }
    }

    private suspend fun syncPromoterInUaInternal(manual: Boolean) {
        if (_isPromoterSyncing.value) return
        _isPromoterSyncing.value = true
        try {
            val protectedKeys = adminPrefs.adminEditedDealKeys.first()
            val stats = repository.syncFromPromoterInUa(protectedSyncKeys = protectedKeys)
            if (stats.error == null && stats.totalSynced > 0) {
                adminPrefs.savePromoterSyncMillis(System.currentTimeMillis())
                if (manual) {
                    postStatusMessage(
                        PortalText.tr(
                            language.value,
                            uk = "Додано ${stats.insertedCount} і оновлено ${stats.updatedCount} публікацій під брендом YaHalyava! 🦊",
                            de = "${stats.insertedCount} neue & ${stats.updatedCount} aktualisierte Deals mit YaHalyava-Branding!",
                            en = "Added ${stats.insertedCount} & updated ${stats.updatedCount} YaHalyava-branded deals!",
                            he = "נוספו ${stats.insertedCount} ועודכנו ${stats.updatedCount} מבצעים במיתוג YaHalyava!",
                            fr = "${stats.insertedCount} ajoutées et ${stats.updatedCount} mises à jour sous YaHalyava !",
                            ru = "Добавлено ${stats.insertedCount} и обновлено ${stats.updatedCount} публикаций с логотипом YaHalyava! 🦊"
                        )
                    )
                }
            } else if (manual) {
                postStatusMessage(
                    PortalText.tr(
                        language.value,
                        uk = "Не вдалося отримати нові публікації (${stats.error ?: "порожня стрічка"})",
                        de = "Keine neuen Beiträge abrufbar (${stats.error ?: "leer"})",
                        en = "Could not fetch fresh deals (${stats.error ?: "empty"})",
                        he = "לא ניתן היה למשוך פרסומים חדשים (${stats.error ?: "ריק"})",
                        fr = "Impossible de récupérer de nouvelles offres (${stats.error ?: "vide"})",
                        ru = "Не удалось загрузить новые публикации (${stats.error ?: "пусто"})"
                    )
                )
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            if (manual) {
                postStatusMessage(
                    PortalText.tr(
                        language.value,
                        uk = "Помилка автосинхронізації: ${t.message ?: "невідома"}",
                        de = "Auto-Sync-Fehler: ${t.message ?: "unbekannt"}",
                        en = "Auto-sync error: ${t.message ?: "unknown"}",
                        he = "שגיאת סנכרון אוטומטי: ${t.message ?: "לא ידוע"}",
                        fr = "Erreur de sync auto : ${t.message ?: "inconnue"}",
                        ru = "Ошибка автосинхронизации: ${t.message ?: "неизвестно"}"
                    )
                )
            }
        } finally {
            _isPromoterSyncing.value = false
        }
    }

    fun syncGitHubNow(manual: Boolean = true) {
        viewModelScope.launch {
            syncGitHubInternal(manual = manual)
        }
    }

    fun dismissAppUpdateBanner(versionCode: Int) {
        viewModelScope.launch {
            adminPrefs.setDismissedUpdateVersionCode(versionCode)
            _gitHubSyncState.value = _gitHubSyncState.value.copy(availableUpdate = null)
        }
    }

    fun setAutoUpdateAppMode(enabled: Boolean) {
        viewModelScope.launch {
            adminPrefs.setAutoUpdateAppMode(enabled)
            val pendingRelease = _gitHubSyncState.value.availableUpdate
            if (enabled && pendingRelease != null && _gitHubSyncState.value.apkDownloadStatus == ApkDownloadStatus.IDLE) {
                startAutomaticApkDownload(pendingRelease, forcePrompt = false)
            }
        }
    }

    fun dismissLiveAnnouncement(announcementId: String) {
        viewModelScope.launch {
            adminPrefs.setDismissedAnnouncementId(announcementId)
            _gitHubSyncState.value = _gitHubSyncState.value.copy(liveAnnouncement = null)
        }
    }

    private suspend fun syncGitHubInternal(manual: Boolean) {
        if (_gitHubSyncState.value.isSyncing) return
        _gitHubSyncState.value = _gitHubSyncState.value.copy(
            isSyncing = true,
            lastError = null
        )
        try {
            val installedSigningSha256 = withContext(Dispatchers.IO) {
                ApkAutoUpdater.getInstalledSigningSha256(adminPrefs.appContext)
            }
            val result = GitHubAutoSyncManager.fetchUpdates(installedSigningSha256 = installedSigningSha256)
            val now = System.currentTimeMillis()
            var dealsCount = _gitHubSyncState.value.syncedDealsCount
            var adsCount = _gitHubSyncState.value.syncedAdsCount
            var giveawaysCount = _gitHubSyncState.value.syncedGiveawaysCount
            var menuItemsCount = _gitHubSyncState.value.syncedMenuItemsCount
            var feedVersion = _gitHubSyncState.value.lastFeedVersion
            var activeAnnouncement = _gitHubSyncState.value.liveAnnouncement

            val feed = result.feed
            if (feed != null) {
                val previousFeedVersion = adminPrefs.lastGitHubFeedVersion.first()
                val isNewerFeed = feed.feedVersion > previousFeedVersion
                val protectedLocalKeys = if (isNewerFeed) {
                    emptySet()
                } else {
                    adminPrefs.localPendingDealKeys.first()
                }
                val stats = repository.syncFromGitHubFeed(
                    payload = feed,
                    protectedLocalKeys = protectedLocalKeys
                )
                if (isNewerFeed) {
                    val remoteKeys = feed.deals.map { it.syncKey }.filter { it.isNotBlank() }.toSet()
                    if (remoteKeys.isNotEmpty()) {
                        adminPrefs.clearLocalPendingDealKeys(remoteKeys)
                    }
                    feed.adConfig?.let { remoteCfg ->
                        adminPrefs.saveAdFeedConfig(remoteCfg)
                    }
                }
                dealsCount = stats.dealsUpserted
                adsCount = stats.adsUpserted
                giveawaysCount = stats.giveawaysUpserted
                menuItemsCount = stats.menuItemsUpserted
                feedVersion = feed.feedVersion
                adminPrefs.saveGitHubSyncMetadata(feed.feedVersion, now)

                val dismissedAnnId = adminPrefs.dismissedAnnouncementId.first()
                val ann = feed.announcement
                activeAnnouncement = if (ann != null && ann.isActive && ann.id != dismissedAnnId) {
                    ann
                } else {
                    activeAnnouncement
                }
            }

            val dismissedUpdateCode = adminPrefs.dismissedUpdateVersionCode.first()
            val candidateRelease = result.latestRelease
            val isNewer = candidateRelease != null && GitHubAutoSyncManager.isUpdateAvailable(candidateRelease)
            val updateAvailable = if (
                candidateRelease != null &&
                isNewer &&
                (manual || candidateRelease.versionCode != dismissedUpdateCode)
            ) {
                if (manual && candidateRelease.versionCode == dismissedUpdateCode) {
                    adminPrefs.setDismissedUpdateVersionCode(0)
                }
                candidateRelease
            } else {
                null
            }

            val syncError = if (feed == null && candidateRelease == null) {
                result.feedError ?: result.releaseError
            } else {
                null
            }

            val prevState = _gitHubSyncState.value
            val isDifferentUpdate = updateAvailable != null && (
                prevState.availableUpdate?.versionCode != updateAvailable.versionCode ||
                    prevState.availableUpdate?.cacheKey != updateAvailable.cacheKey
                )
            val isKnownSignatureMismatch = updateAvailable != null &&
                !installedSigningSha256.isNullOrBlank() &&
                updateAvailable.signingSha256.isNotBlank() &&
                !updateAvailable.signingSha256.equals(installedSigningSha256, ignoreCase = true)
            val shouldResetDownload = apkDownloadJob?.isActive != true &&
                (isDifferentUpdate || (manual && prevState.apkDownloadStatus in setOf(ApkDownloadStatus.FAILED, ApkDownloadStatus.SIGNATURE_MISMATCH)))

            val nextDownloadStatus = when {
                isKnownSignatureMismatch -> ApkDownloadStatus.SIGNATURE_MISMATCH
                shouldResetDownload -> ApkDownloadStatus.IDLE
                else -> prevState.apkDownloadStatus
            }

            _gitHubSyncState.value = prevState.copy(
                isSyncing = false,
                lastSyncMillis = if (feed != null || candidateRelease != null) now else prevState.lastSyncMillis,
                lastFeedVersion = feedVersion,
                syncedDealsCount = dealsCount,
                syncedAdsCount = adsCount,
                syncedGiveawaysCount = giveawaysCount,
                syncedMenuItemsCount = menuItemsCount,
                liveAnnouncement = activeAnnouncement,
                availableUpdate = updateAvailable,
                latestCheckedVersionName = candidateRelease?.versionName ?: prevState.latestCheckedVersionName,
                apkDownloadStatus = nextDownloadStatus,
                apkDownloadProgress = if (shouldResetDownload || isKnownSignatureMismatch) 0 else prevState.apkDownloadProgress,
                apkDownloadError = if (shouldResetDownload || isKnownSignatureMismatch) null else prevState.apkDownloadError,
                apkInstallFailureReason = when {
                    isKnownSignatureMismatch -> ApkInstallFailureReason.SIGNATURE_MISMATCH
                    shouldResetDownload -> null
                    else -> prevState.apkInstallFailureReason
                },
                releaseError = if (candidateRelease == null) result.releaseError else null,
                lastError = syncError
            )

            val isAutoUpdateEnabled = adminPrefs.autoUpdateAppMode.first()
            if (updateAvailable != null && isAutoUpdateEnabled && !isKnownSignatureMismatch) {
                startAutomaticApkDownload(updateAvailable, forcePrompt = false)
            }

            if (manual) {
                val msg = when {
                    updateAvailable != null -> PortalText.tr(
                        language.value,
                        uk = "Знайдено нову версію v${updateAvailable.versionName}!",
                        de = "Neue Version v${updateAvailable.versionName} gefunden!",
                        en = "New version v${updateAvailable.versionName} found!",
                        he = "נמצאה גרסה חדשה v${updateAvailable.versionName}!",
                        fr = "Nouvelle version v${updateAvailable.versionName} trouvée !",
                        ru = "Найдена новая версия v${updateAvailable.versionName}!"
                    )
                    syncError != null -> PortalText.tr(
                        language.value,
                        uk = "Не вдалося перевірити оновлення на GitHub ($syncError)",
                        de = "GitHub-Sync fehlgeschlagen ($syncError)",
                        en = "GitHub sync failed ($syncError)",
                        he = "סנכרון GitHub נכשל ($syncError)",
                        fr = "Échec de sync GitHub ($syncError)",
                        ru = "Не удалось проверить обновления на GitHub ($syncError)"
                    )
                    candidateRelease == null && result.releaseError != null -> PortalText.tr(
                        language.value,
                        uk = "Стрічку оновлено (v$feedVersion), але APK-реліз не знайдено (${result.releaseError})",
                        de = "Feed aktualisiert (v$feedVersion), aber kein APK-Release (${result.releaseError})",
                        en = "Feed synced (v$feedVersion), but no APK release found (${result.releaseError})",
                        he = "הפיד עודכן (v$feedVersion), אך לא נמצא APK (${result.releaseError})",
                        fr = "Flux synchronisé (v$feedVersion), aucun APK trouvé (${result.releaseError})",
                        ru = "Лента обновлена (v$feedVersion), но релиз APK не найден (${result.releaseError})"
                    )
                    else -> PortalText.tr(
                        language.value,
                        uk = "Встановлена остання версія v${BuildConfig.VERSION_NAME} • Стрічка v$feedVersion",
                        de = "Aktuellste Version v${BuildConfig.VERSION_NAME} • Feed v$feedVersion",
                        en = "Up to date: v${BuildConfig.VERSION_NAME} • Feed v$feedVersion",
                        he = "מותקנת הגרסה העדכנית v${BuildConfig.VERSION_NAME} • פיד v$feedVersion",
                        fr = "À jour : v${BuildConfig.VERSION_NAME} • Flux v$feedVersion",
                        ru = "Установлена последняя версия v${BuildConfig.VERSION_NAME} • Лента v$feedVersion"
                    )
                }
                postStatusMessage(msg)
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            _gitHubSyncState.value = _gitHubSyncState.value.copy(
                isSyncing = false,
                lastError = t.message ?: "SYNC_ERROR"
            )
        }
    }

    fun applyCloudPortalContent(items: List<PortalContentItem>) {
        viewModelScope.launch {
            val protectedLocalKeys = adminPrefs.localPendingDealKeys.first()
            val stats = repository.syncFromCloudPortalContent(
                items = items,
                protectedLocalKeys = protectedLocalKeys
            )
            val dismissedAnnId = adminPrefs.dismissedAnnouncementId.first()
            val cloudAnnouncementItem = items.firstOrNull {
                PortalContentType.fromWire(it.itemType) == PortalContentType.ANNOUNCEMENT && it.published
            }
            val cloudAnnouncement = cloudAnnouncementItem?.let { ann ->
                val annId = ann.syncKey.ifBlank { ann.id }
                if (annId.isNotBlank() && annId != dismissedAnnId) {
                    com.example.data.local.GitHubAnnouncement(
                        id = annId,
                        title = ann.title,
                        message = ann.body.ifBlank { ann.summary },
                        targetUrl = ann.targetUrl,
                        isActive = true
                    )
                } else {
                    null
                }
            }
            _gitHubSyncState.value = _gitHubSyncState.value.copy(
                cloudSyncedCount = stats.totalSynced,
                lastCloudSyncMillis = System.currentTimeMillis(),
                liveAnnouncement = cloudAnnouncement ?: _gitHubSyncState.value.liveAnnouncement
            )
        }
    }

    fun applyCloudBookmarks(entries: List<CloudBookmarkEntry>) {
        viewModelScope.launch {
            val newKeys = entries.map { it.bookmarkKey }.toSet()
            val removedKeys = previousCloudBookmarkKeys - newKeys
            previousCloudBookmarkKeys = newKeys
            repository.applyCloudBookmarks(entries, removedKeys)
        }
    }

    fun publishAllContentToCloudOta() {
        if (_gitHubSyncState.value.isPublishingCloudOta) return
        viewModelScope.launch {
            _gitHubSyncState.value = _gitHubSyncState.value.copy(isPublishingCloudOta = true)
            try {
                val repo = runCatching { PortalCloudContentRepository(adminPrefs.appContext) }.getOrNull()
                if (repo == null) {
                    postStatusMessage(
                        PortalText.tr(
                            language.value,
                            uk = "Firebase ще не ініціалізований для хмарного оновлення.",
                            de = "Firebase ist noch nicht initialisiert.",
                            en = "Firebase is not initialized yet.",
                            he = "Firebase טרם אותחל.",
                            fr = "Firebase n'est pas encore initialisé.",
                            ru = "Firebase ещё не инициализирован для облачного обновления."
                        )
                    )
                    return@launch
                }

                repository.assignCloudSyncKeysIfNeeded(
                    deals = repository.allDeals.first(),
                    ads = repository.allAds.first(),
                    giveaways = repository.allGiveaways.first(),
                    menuItems = repository.allMenuItems.first()
                )
                val deals = repository.allDeals.first()
                val ads = repository.allAds.first()
                val giveaways = repository.allGiveaways.first()
                val menuItems = repository.allMenuItems.first()

                repo.publishPortalBundle(
                    deals = deals,
                    ads = ads,
                    giveaways = giveaways,
                    menuItems = menuItems
                ).onSuccess { summary ->
                    adminPrefs.clearLocalPendingDealKeys()
                    _gitHubSyncState.value = _gitHubSyncState.value.copy(
                        cloudSyncedCount = summary.totalPublished,
                        lastCloudSyncMillis = System.currentTimeMillis()
                    )
                    postStatusMessage(
                        PortalText.tr(
                            language.value,
                            uk = "Хмарне оновлення без APK доставлено: ${summary.dealsPublished} акцій, ${summary.adsPublished} банерів, ${summary.giveawaysPublished} розіграшів, ${summary.menuItemsPublished} матеріалів ☁️",
                            de = "Live-Update ohne APK veröffentlicht (${summary.totalPublished} Elemente) ☁️",
                            en = "Zero-APK Cloud OTA published: ${summary.dealsPublished} deals, ${summary.adsPublished} ads, ${summary.giveawaysPublished} giveaways, ${summary.menuItemsPublished} materials ☁️",
                            he = "עדכון ענן ללא APK פורסם (${summary.totalPublished} פריטים) ☁️",
                            fr = "Mise à jour cloud sans APK publiée (${summary.totalPublished} éléments) ☁️",
                            ru = "Обновление без скачивания APK опубликовано: ${summary.dealsPublished} акций, ${summary.adsPublished} баннеров, ${summary.giveawaysPublished} розыгрышей, ${summary.menuItemsPublished} материалов ☁️"
                        )
                    )
                }.onFailure { err ->
                    val msg = when (err.message) {
                        "GOOGLE_SIGN_IN_REQUIRED" -> PortalText.tr(
                            language.value,
                            uk = "Спочатку увійдіть через Google нижче (акаунт адміністратора), щоб публікувати оновлення в хмару.",
                            de = "Bitte melden Sie sich zuerst unten mit dem Admin-Google-Konto an.",
                            en = "Sign in with your Admin Google account below first to publish Cloud OTA updates.",
                            he = "התחברו קודם עם חשבון Google של המנהל כדי לפרסם עדכונים לענן.",
                            fr = "Connectez-vous d'abord avec le compte Google Admin ci-dessous.",
                            ru = "Сначала войдите через Google ниже (аккаунт администратора waveyaro@gmail.com), чтобы публиковать обновления в облако."
                        )
                        "ADMIN_CLOUD_PERMISSION_DENIED" -> PortalText.tr(
                            language.value,
                            uk = "Публікувати хмарні оновлення може лише підтверджений адмін-акаунт Google (waveyaro@gmail.com).",
                            de = "Nur der verifizierte Admin-Google-Account (waveyaro@gmail.com) darf Cloud-Updates veröffentlichen.",
                            en = "Only the verified Admin Google account (waveyaro@gmail.com) can publish Cloud OTA updates.",
                            he = "רק חשבון המנהל המאומת (waveyaro@gmail.com) רשאי לפרסם עדכוני ענן.",
                            fr = "Seul le compte Google Admin vérifié (waveyaro@gmail.com) peut publier des mises à jour.",
                            ru = "Публиковать облачные обновления может только подтверждённый Google-аккаунт админа (waveyaro@gmail.com)."
                        )
                        else -> PortalText.tr(
                            language.value,
                            uk = "Помилка хмарної публікації: ${err.localizedMessage ?: "невідома"}",
                            de = "Cloud-Publish-Fehler: ${err.localizedMessage ?: "unbekannt"}",
                            en = "Cloud OTA publish failed: ${err.localizedMessage ?: "unknown"}",
                            he = "שגיאה בפרסום לענן: ${err.localizedMessage ?: "לא ידוע"}",
                            fr = "Échec de publication cloud : ${err.localizedMessage ?: "inconnue"}",
                            ru = "Ошибка облачной публикации: ${err.localizedMessage ?: "неизвестно"}"
                        )
                    }
                    postStatusMessage(msg)
                }
            } catch (ce: CancellationException) {
                throw ce
            } finally {
                _gitHubSyncState.value = _gitHubSyncState.value.copy(isPublishingCloudOta = false)
            }
        }
    }

    private suspend fun buildPortablePortalFeedJson(feedVersion: Int): String {
        val appCtx = adminPrefs.appContext
        val rawDeals = repository.allDeals.first()
        val deals = rawDeals.map { deal ->
            val normalized = com.example.util.ImageUrlUtils.normalizeCloudImageUrl(deal.imageUri)
            val portable = if (normalized.startsWith("file://", ignoreCase = true) ||
                normalized.startsWith("content://", ignoreCase = true)
            ) {
                com.example.util.ImageUrlUtils.encodeLocalImageAsDataUrl(appCtx, normalized)
                    ?: "drawable:img_deal_samples"
            } else {
                normalized
            }
            if (portable != deal.imageUri) deal.copy(imageUri = portable) else deal
        }
        val rawAds = repository.allAds.first()
        val ads = rawAds.map { ad ->
            val normalized = com.example.util.ImageUrlUtils.normalizeCloudImageUrl(ad.imageUri)
            val portable = if (normalized.startsWith("file://", ignoreCase = true) ||
                normalized.startsWith("content://", ignoreCase = true)
            ) {
                com.example.util.ImageUrlUtils.encodeLocalImageAsDataUrl(appCtx, normalized) ?: ""
            } else {
                normalized
            }
            if (portable != ad.imageUri) ad.copy(imageUri = portable) else ad
        }
        val giveaways = repository.allGiveaways.first()
        val menuItems = repository.allMenuItems.first().map { item ->
            val normalized = com.example.util.ImageUrlUtils.normalizeCloudImageUrl(item.imageUri)
            val portable = if (normalized.startsWith("file://", ignoreCase = true) ||
                normalized.startsWith("content://", ignoreCase = true)
            ) {
                com.example.util.ImageUrlUtils.encodeLocalImageAsDataUrl(appCtx, normalized) ?: ""
            } else {
                normalized
            }
            if (portable != item.imageUri) item.copy(imageUri = portable) else item
        }
        return GitHubAutoSyncManager.buildPortalFeedJson(
            feedVersion = feedVersion,
            deals = deals,
            ads = ads,
            giveaways = giveaways,
            menuItems = menuItems,
            announcement = _gitHubSyncState.value.liveAnnouncement,
            adConfig = adminPrefs.adFeedConfig.first()
        )
    }

    fun saveAdFeedConfig(config: AdFeedConfig) {
        viewModelScope.launch {
            adminPrefs.saveAdFeedConfig(config.normalized())
            scheduleGitHubAutoPublish()
            postStatusMessage(
                PortalText.tr(
                    language.value,
                    uk = "Налаштування реклами Google збережено!",
                    de = "Google-Anzeigeneinstellungen gespeichert!",
                    en = "Google ad settings saved!",
                    he = "הגדרות הפרסום של Google נשמרו!",
                    fr = "Paramètres publicitaires Google enregistrés !",
                    ru = "Настройки рекламы Google сохранены!"
                )
            )
        }
    }

    fun saveYaGameConfig(config: YaGameConfig) {
        viewModelScope.launch {
            adminPrefs.saveYaGameConfig(config.normalized())
        }
    }

    fun saveFacebookConfig(config: FacebookAutopostConfig) {
        viewModelScope.launch {
            adminPrefs.saveFacebookConfig(config.normalized())
        }
    }

    fun exportPortalFeedJson(onReady: (String) -> Unit) {
        viewModelScope.launch {
            val nextVersion = (_gitHubSyncState.value.lastFeedVersion + 1).coerceAtLeast(2)
            onReady(buildPortablePortalFeedJson(nextVersion))
        }
    }

    fun saveGitHubToken(rawToken: String) {
        viewModelScope.launch {
            val clean = rawToken.trim()
            val saved = adminPrefs.saveGitHubToken(clean)
            if (!saved) {
                postStatusMessage(
                    PortalText.tr(
                        language.value,
                        uk = "Не вдалося зашифрувати токен на пристрої.",
                        de = "Token konnte nicht verschlüsselt gespeichert werden.",
                        en = "Could not encrypt token on this device.",
                        he = "לא ניתן להצפין את הטוקן במכשיר.",
                        fr = "Impossible de chiffrer le jeton.",
                        ru = "Не удалось зашифровать токен на устройстве."
                    )
                )
                return@launch
            }
            val hasToken = clean.isNotEmpty()
            _gitHubSyncState.value = _gitHubSyncState.value.copy(
                hasGitHubToken = hasToken,
                gitHubPublishError = null,
                gitHubPublishMessage = if (hasToken) {
                    PortalText.tr(
                        language.value,
                        uk = "GitHub-токен захищено збережено! Авто-синхронізація готова.",
                        de = "GitHub-Token sicher gespeichert! Auto-Sync bereit.",
                        en = "GitHub token saved securely! Auto-sync is ready.",
                        he = "טוקן GitHub נשמר בצורה מאובטחת!",
                        fr = "Jeton GitHub enregistré en toute sécurité !",
                        ru = "GitHub-токен надёжно сохранён! Авто-синхронизация готова."
                    )
                } else {
                    null
                }
            )
        }
    }

    fun clearGitHubToken() {
        viewModelScope.launch {
            gitHubAutoPublishJob?.cancel()
            adminPrefs.clearGitHubToken()
            _gitHubSyncState.value = _gitHubSyncState.value.copy(
                hasGitHubToken = false,
                gitHubPublishMessage = null,
                gitHubPublishError = null
            )
        }
    }

    fun setGitHubAutoPublishEnabled(enabled: Boolean) {
        viewModelScope.launch {
            adminPrefs.setGitHubAutoPublishEnabled(enabled)
            _gitHubSyncState.value = _gitHubSyncState.value.copy(
                gitHubAutoPublishEnabled = enabled
            )
            if (!enabled) {
                gitHubAutoPublishJob?.cancel()
            }
        }
    }

    private fun scheduleGitHubAutoPublish() {
        val state = _gitHubSyncState.value
        if (!state.hasGitHubToken || !state.gitHubAutoPublishEnabled) return
        gitHubAutoPublishJob?.cancel()
        gitHubAutoPublishJob = viewModelScope.launch {
            delay(1500L)
            publishPortalFeedToGitHubInternal(manual = false)
        }
    }

    fun publishPortalFeedToGitHubNow(manual: Boolean = true) {
        viewModelScope.launch {
            publishPortalFeedToGitHubInternal(manual = manual)
        }
    }

    private suspend fun publishPortalFeedToGitHubInternal(manual: Boolean) {
        gitHubPublishMutex.withLock {
            val token = adminPrefs.getGitHubToken()
            if (token.isBlank()) {
                if (manual) {
                    postStatusMessage(
                        PortalText.tr(
                            language.value,
                            uk = "Спочатку збережіть GitHub Token у полі нижче.",
                            de = "Bitte zuerst GitHub-Token speichern.",
                            en = "Save your GitHub token first.",
                            he = "שמרו קודם טוקן GitHub.",
                            fr = "Enregistrez d'abord votre jeton GitHub.",
                            ru = "Сначала сохраните GitHub-токен."
                        )
                    )
                }
                return@withLock
            }
            _gitHubSyncState.value = _gitHubSyncState.value.copy(
                isPublishingGitHub = true,
                gitHubPublishError = null
            )
            try {
                val localVer = maxOf(_gitHubSyncState.value.lastFeedVersion, adminPrefs.lastGitHubFeedVersion.first())
                val result = GitHubAutoSyncManager.publishPortalFeedToGitHub(
                    token = token,
                    minLocalVersion = localVer
                ) { nextVersion ->
                    buildPortablePortalFeedJson(nextVersion)
                }
                if (result.ok) {
                    val now = System.currentTimeMillis()
                    adminPrefs.saveGitHubSyncMetadata(result.feedVersion, now)
                    adminPrefs.clearLocalPendingDealKeys()
                    val msg = PortalText.tr(
                        language.value,
                        uk = "✓ Опубліковано в GitHub v${result.feedVersion} (сайт + додаток)",
                        de = "✓ Auf GitHub v${result.feedVersion} veröffentlicht",
                        en = "✓ Published to GitHub v${result.feedVersion} (web + app)",
                        he = "✓ פורסם ל-GitHub v${result.feedVersion}",
                        fr = "✓ Publié sur GitHub v${result.feedVersion}",
                        ru = "✓ Опубликовано в GitHub v${result.feedVersion} (сайт + приложение)"
                    )
                    _gitHubSyncState.value = _gitHubSyncState.value.copy(
                        lastFeedVersion = result.feedVersion,
                        lastSyncMillis = now,
                        gitHubPublishMessage = msg,
                        gitHubPublishError = null
                    )
                    if (manual) postStatusMessage(msg)
                } else {
                    val errLabel = when {
                        result.error?.startsWith("AUTH_HTTP_") == true -> PortalText.tr(
                            language.value,
                            uk = "GitHub відхилив токен (${result.error}). Перевірте право Contents: Read and write.",
                            de = "GitHub lehnt Token ab (${result.error}).",
                            en = "GitHub rejected token (${result.error}). Check Contents: Read and write.",
                            he = "GitHub דחה את הטוקן (${result.error}).",
                            fr = "GitHub a refusé le jeton (${result.error}).",
                            ru = "GitHub отклонил токен (${result.error}). Проверьте право Contents: Read and write."
                        )
                        else -> PortalText.tr(
                            language.value,
                            uk = "Не вдалося опублікувати в GitHub (${result.error ?: "мережа"}).",
                            de = "GitHub-Publish fehlgeschlagen (${result.error ?: "Netzwerk"}).",
                            en = "GitHub publish failed (${result.error ?: "network"}).",
                            he = "הפרסום ל-GitHub נכשל (${result.error ?: "רשת"}).",
                            fr = "Échec GitHub (${result.error ?: "réseau"}).",
                            ru = "Не удалось опубликовать в GitHub (${result.error ?: "сеть"})."
                        )
                    }
                    _gitHubSyncState.value = _gitHubSyncState.value.copy(
                        gitHubPublishError = errLabel
                    )
                    if (manual) postStatusMessage(errLabel)
                }
            } finally {
                _gitHubSyncState.value = _gitHubSyncState.value.copy(
                    isPublishingGitHub = false
                )
            }
        }
    }

    fun installOrDownloadAvailableUpdate() {
        val state = _gitHubSyncState.value
        val release = state.availableUpdate ?: return
        if (state.apkDownloadStatus == ApkDownloadStatus.DOWNLOADING || state.apkDownloadStatus == ApkDownloadStatus.INSTALLING) {
            return
        }
        val appContext = adminPrefs.appContext
        val forceRedownload = state.apkDownloadStatus == ApkDownloadStatus.FAILED
        if (!forceRedownload && ApkAutoUpdater.isApkCached(appContext, release.versionCode, release.cacheKey)) {
            viewModelScope.launch {
                attemptLaunchInstaller(
                    release = release,
                    apkFile = ApkAutoUpdater.targetApkFile(appContext, release.versionCode, release.cacheKey),
                    explicitUserTap = true,
                    allowRedownloadIfCorrupt = true
                )
            }
        } else {
            startAutomaticApkDownload(release, forcePrompt = true, forceRedownload = forceRedownload)
        }
    }

    fun onAppResumed() {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val lastPromoterSync = adminPrefs.lastPromoterSyncMillis.first()
            if (now - lastPromoterSync >= 5 * 60_000L) {
                launch { syncPromoterInUaInternal(manual = false) }
                launch { syncHumanitarianAidInternal(manual = false) }
            }
            val lastFeedSync = _gitHubSyncState.value.lastSyncMillis
            if (now - lastFeedSync >= 90_000L) {
                syncGitHubInternal(manual = false)
            }
        }
        val state = _gitHubSyncState.value
        val release = state.availableUpdate ?: return
        if (state.apkDownloadStatus == ApkDownloadStatus.SIGNATURE_MISMATCH || state.apkDownloadStatus == ApkDownloadStatus.INSTALLING) {
            return
        }
        val appContext = adminPrefs.appContext
        val canInstall = ApkAutoUpdater.canInstallPackages(appContext)
        if (!canInstall) return
        val apkPath = state.downloadedApkPath
        val apkFile = if (!apkPath.isNullOrBlank()) {
            File(apkPath)
        } else {
            ApkAutoUpdater.targetApkFile(appContext, release.versionCode, release.cacheKey)
        }
        if (!ApkAutoUpdater.isValidApkFile(apkFile)) return

        if (pendingInstallAfterPermission) {
            pendingInstallAfterPermission = false
            viewModelScope.launch {
                attemptLaunchInstaller(release, apkFile, explicitUserTap = true, allowRedownloadIfCorrupt = true)
            }
        } else if (state.apkDownloadStatus == ApkDownloadStatus.NEEDS_INSTALL_PERMISSION) {
            _gitHubSyncState.value = state.copy(
                apkDownloadStatus = ApkDownloadStatus.READY_TO_INSTALL
            )
        }
    }

    private fun handleApkInstallEvent(event: ApkInstallEvent) {
        val current = _gitHubSyncState.value
        when (event) {
            ApkInstallEvent.InstallerOpened -> {
                _gitHubSyncState.value = current.copy(
                    apkDownloadStatus = ApkDownloadStatus.INSTALLER_OPENED,
                    apkDownloadError = null,
                    apkInstallFailureReason = null
                )
            }

            is ApkInstallEvent.Succeeded -> {
                _gitHubSyncState.value = current.copy(
                    availableUpdate = null,
                    apkDownloadStatus = ApkDownloadStatus.IDLE,
                    apkDownloadProgress = 0,
                    apkDownloadError = null,
                    apkInstallFailureReason = null
                )
            }

            is ApkInstallEvent.Cancelled -> {
                _gitHubSyncState.value = current.copy(
                    apkDownloadStatus = ApkDownloadStatus.READY_TO_INSTALL,
                    apkDownloadError = null,
                    apkInstallFailureReason = null
                )
            }

            is ApkInstallEvent.Failed -> {
                val nextStatus = if (event.reason == ApkInstallFailureReason.SIGNATURE_MISMATCH) {
                    ApkDownloadStatus.SIGNATURE_MISMATCH
                } else {
                    ApkDownloadStatus.FAILED
                }
                _gitHubSyncState.value = current.copy(
                    apkDownloadStatus = nextStatus,
                    apkDownloadError = event.detail,
                    apkInstallFailureReason = event.reason
                )
            }
        }
    }

    private fun startAutomaticApkDownload(
        release: GitHubReleaseInfo,
        forcePrompt: Boolean,
        forceRedownload: Boolean = false
    ) {
        if (apkDownloadJob?.isActive == true) return
        val appContext = adminPrefs.appContext
        apkDownloadJob = viewModelScope.launch {
            _gitHubSyncState.value = _gitHubSyncState.value.copy(
                apkDownloadStatus = ApkDownloadStatus.DOWNLOADING,
                apkDownloadProgress = 0,
                apkDownloadError = null,
                apkInstallFailureReason = null
            )
            val downloadResult = ApkAutoUpdater.downloadApk(
                context = appContext,
                apkUrl = release.apkUrl,
                versionCode = release.versionCode,
                cacheTag = release.cacheKey,
                expectedSizeBytes = release.apkSizeBytes,
                expectedSha256 = release.apkSha256,
                forceRedownload = forceRedownload
            ) { pct ->
                _gitHubSyncState.value = _gitHubSyncState.value.copy(apkDownloadProgress = pct)
            }

            downloadResult.onSuccess { file ->
                attemptLaunchInstaller(release, file, explicitUserTap = forcePrompt, allowRedownloadIfCorrupt = false)
            }.onFailure { err ->
                _gitHubSyncState.value = _gitHubSyncState.value.copy(
                    apkDownloadStatus = ApkDownloadStatus.FAILED,
                    apkDownloadError = err.message ?: "DOWNLOAD_FAILED",
                    apkInstallFailureReason = ApkInstallFailureReason.OTHER
                )
            }
        }
    }

    private suspend fun attemptLaunchInstaller(
        release: GitHubReleaseInfo,
        apkFile: File,
        explicitUserTap: Boolean,
        allowRedownloadIfCorrupt: Boolean = false
    ) {
        val appContext = adminPrefs.appContext
        val verification = withContext(Dispatchers.IO) {
            ApkAutoUpdater.verifyApkForUpdate(appContext, apkFile)
        }
        if (verification is ApkVerificationResult.Invalid) {
            if (verification.reason == ApkInstallFailureReason.INVALID_APK ||
                verification.reason == ApkInstallFailureReason.VERSION_DOWNGRADE
            ) {
                runCatching { apkFile.delete() }
            }
            if (verification.reason == ApkInstallFailureReason.INVALID_APK && allowRedownloadIfCorrupt) {
                startAutomaticApkDownload(release, forcePrompt = explicitUserTap, forceRedownload = true)
                return
            }
            _gitHubSyncState.value = _gitHubSyncState.value.copy(
                apkDownloadStatus = if (verification.reason == ApkInstallFailureReason.SIGNATURE_MISMATCH) {
                    ApkDownloadStatus.SIGNATURE_MISMATCH
                } else {
                    ApkDownloadStatus.FAILED
                },
                apkDownloadProgress = 100,
                downloadedApkPath = apkFile.absolutePath,
                apkDownloadError = verification.detail,
                apkInstallFailureReason = verification.reason
            )
            return
        }

        if (ApkAutoUpdater.canInstallPackages(appContext)) {
            val lastPrompted = adminPrefs.lastPromptedUpdateVersionCode.first()
            val shouldPrompt = explicitUserTap || lastPrompted < release.versionCode
            if (shouldPrompt) {
                _gitHubSyncState.value = _gitHubSyncState.value.copy(
                    apkDownloadStatus = ApkDownloadStatus.INSTALLING,
                    apkDownloadProgress = 100,
                    downloadedApkPath = apkFile.absolutePath,
                    apkDownloadError = null,
                    apkInstallFailureReason = null
                )
                val installResult = ApkAutoUpdater.installApkWithPackageInstaller(
                    context = appContext,
                    apkFile = apkFile,
                    expectedVersionCode = release.versionCode
                )
                if (installResult.isSuccess) {
                    adminPrefs.setLastPromptedUpdateVersionCode(release.versionCode)
                } else {
                    _gitHubSyncState.value = _gitHubSyncState.value.copy(
                        apkDownloadStatus = ApkDownloadStatus.FAILED,
                        apkDownloadProgress = 100,
                        downloadedApkPath = apkFile.absolutePath,
                        apkDownloadError = installResult.exceptionOrNull()?.message ?: "INSTALL_LAUNCH_FAILED",
                        apkInstallFailureReason = ApkInstallFailureReason.OTHER
                    )
                }
            } else {
                _gitHubSyncState.value = _gitHubSyncState.value.copy(
                    apkDownloadStatus = ApkDownloadStatus.READY_TO_INSTALL,
                    apkDownloadProgress = 100,
                    downloadedApkPath = apkFile.absolutePath,
                    apkDownloadError = null,
                    apkInstallFailureReason = null
                )
            }
        } else {
            _gitHubSyncState.value = _gitHubSyncState.value.copy(
                apkDownloadStatus = ApkDownloadStatus.NEEDS_INSTALL_PERMISSION,
                apkDownloadProgress = 100,
                downloadedApkPath = apkFile.absolutePath,
                apkDownloadError = null,
                apkInstallFailureReason = null
            )
            if (explicitUserTap) {
                pendingInstallAfterPermission = true
                ApkAutoUpdater.openUnknownSourcesSettings(appContext)
            }
        }
    }

    fun nextJoke() {
        val total = PortalText.jokes(language.value).size.coerceAtLeast(1)
        _jokeIndex.value = (_jokeIndex.value + 1) % total
    }

    fun goHomeResetFilters() {
        _isPanicModeActive.value = false
        _selectedCategoryKey.value = DealCategory.ALL.name
        _searchQuery.value = ""
    }

    fun selectCategoryKey(categoryKey: String) {
        _isPanicModeActive.value = false
        _selectedCategoryKey.value = categoryKey
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleBookmark(deal: DealEntity) {
        viewModelScope.launch {
            val nextBookmarked = !deal.isBookmarked
            repository.toggleBookmark(deal.id, deal.isBookmarked)
            YaHalyavaAnalytics.logBookmarkToggled(adminPrefs.appContext, deal.id, nextBookmarked)
            val signedInUid = runCatching { Firebase.auth.currentUser?.uid }.getOrNull()
            if (!signedInUid.isNullOrBlank()) {
                runCatching {
                    val repo = CloudBookmarksRepository(adminPrefs.appContext)
                    if (nextBookmarked) {
                        repo.saveBookmark(deal)
                    } else {
                        repo.removeBookmark(deal)
                    }
                }
            }
        }
    }

    fun recordDealView(dealId: Long) {
        viewModelScope.launch {
            repository.incrementDealViews(dealId)
            val deal = repository.observeDeal(dealId).first()
            if (deal != null) {
                YaHalyavaAnalytics.logDealViewed(
                    adminPrefs.appContext,
                    dealId,
                    deal.category,
                    deal.brandName
                )
            }
        }
    }

    fun recordAdClick(adId: Long) {
        viewModelScope.launch {
            repository.incrementAdClicks(adId)
        }
    }

    // Admin Auth
    fun loginAdmin(email: String, password: String) {
        viewModelScope.launch {
            _authErrorKey.value = null
            val ok = adminPrefs.verifyCredentials(email, password)
            if (ok) {
                _isAdminAuthenticated.value = true
                val configuredMinutes = adminPrefs.adminSessionMinutes.first()
                startAdminTimer(if (configuredMinutes > 0) configuredMinutes * 60 else null)
            } else {
                _authErrorKey.value = "INVALID_CREDENTIALS"
            }
        }
    }

    fun logoutAdmin(reasonExpired: Boolean = false) {
        timerJob?.cancel()
        timerJob = null
        _sessionRemainingSeconds.value = null
        _isAdminAuthenticated.value = false
        if (reasonExpired) {
            _statusMessage.value = PortalText.tr(
                language.value,
                uk = "Час адмін-сесії вичерпано. Вихід виконано автоматично.",
                de = "Admin-Sitzung abgelaufen. Automatisch abgemeldet.",
                en = "Admin session timer expired. Signed out automatically.",
                he = "זמן הסשן הסתיים. יציאה אוטומטית בוצעה.",
                fr = "Session admin expirée. Déconnexion automatique.",
                ru = "Время сессии админа вышло. Выполнен автоматический выход."
            )
        }
    }

    fun extendAdminSession(extraMinutes: Int) {
        val current = _sessionRemainingSeconds.value
        val nextSeconds = (current ?: 0) + (extraMinutes * 60)
        startAdminTimer(nextSeconds)
    }

    fun setSessionUnlimited() {
        viewModelScope.launch {
            adminPrefs.setAdminSessionMinutes(0)
        }
        timerJob?.cancel()
        timerJob = null
        _sessionRemainingSeconds.value = null
    }

    fun setDefaultSessionDuration(minutes: Int) {
        viewModelScope.launch {
            adminPrefs.setAdminSessionMinutes(minutes)
        }
        if (_isAdminAuthenticated.value) {
            if (minutes <= 0) {
                timerJob?.cancel()
                timerJob = null
                _sessionRemainingSeconds.value = null
            } else {
                startAdminTimer(minutes * 60)
            }
        }
    }

    private fun startAdminTimer(initialSeconds: Int?) {
        timerJob?.cancel()
        if (initialSeconds == null) {
            _sessionRemainingSeconds.value = null
            return
        }
        _sessionRemainingSeconds.value = initialSeconds
        timerJob = viewModelScope.launch {
            while (_isAdminAuthenticated.value) {
                val left = _sessionRemainingSeconds.value ?: break
                if (left <= 0) {
                    logoutAdmin(reasonExpired = true)
                    break
                }
                delay(1000L)
                val updated = (_sessionRemainingSeconds.value ?: break) - 1
                _sessionRemainingSeconds.value = updated.coerceAtLeast(0)
            }
        }
    }

    fun clearAuthError() {
        _authErrorKey.value = null
    }

    fun startPasswordRecovery(email: String) {
        viewModelScope.launch {
            val result = adminPrefs.initiatePasswordRecovery(email)
            result.onSuccess { code ->
                _recoveryState.value = RecoveryUiState.CodeGenerated(email.trim(), code)
            }.onFailure { err ->
                _recoveryState.value = RecoveryUiState.Error(err.message ?: "EMAIL_MISMATCH")
            }
        }
    }

    fun confirmPasswordRecovery(email: String, code: String, newPassword: String) {
        viewModelScope.launch {
            val result = adminPrefs.completePasswordRecovery(email, code, newPassword)
            result.onSuccess {
                _recoveryState.value = RecoveryUiState.Completed
                _isAdminAuthenticated.value = true
                val configuredMinutes = adminPrefs.adminSessionMinutes.first()
                startAdminTimer(if (configuredMinutes > 0) configuredMinutes * 60 else null)
            }.onFailure { err ->
                _recoveryState.value = RecoveryUiState.Error(err.message ?: "INVALID_CODE")
            }
        }
    }

    fun resetRecoveryState() {
        _recoveryState.value = RecoveryUiState.Idle
    }

    fun changeAdminPassword(currentPassword: String, newPassword: String, onDone: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            val result = adminPrefs.changePassword(currentPassword, newPassword)
            result.onSuccess {
                onDone(true, null)
            }.onFailure { err ->
                onDone(false, err.message)
            }
        }
    }

    fun updateAdminEmail(newEmail: String, onDone: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            val result = adminPrefs.updateAdminEmail(newEmail)
            result.onSuccess {
                onDone(true, null)
            }.onFailure { err ->
                onDone(false, err.message)
            }
        }
    }

    // Advertiser Cabinet Actions
    fun registerAdvertiser(
        companyName: String,
        email: String,
        password: String,
        phone: String = "",
        messengerHandle: String = ""
    ) {
        viewModelScope.launch {
            _advertiserAuthErrorKey.value = null
            repository.registerAdvertiser(companyName, email, password, phone, messengerHandle)
                .onSuccess { advertiser ->
                    adminPrefs.setAdvertiserSessionId(advertiser.id)
                    postStatusMessage(
                        PortalText.tr(
                            language.value,
                            uk = "Вітаємо в рекламному кабінеті, ${advertiser.companyName}!",
                            de = "Willkommen im Werbekonto, ${advertiser.companyName}!",
                            en = "Welcome to your Advertiser Cabinet, ${advertiser.companyName}!",
                            he = "ברוך הבא לחשבון המפרסם, ${advertiser.companyName}!",
                            fr = "Bienvenue dans votre espace annonceur, ${advertiser.companyName} !",
                            ru = "Добро пожаловать в рекламный кабинет, ${advertiser.companyName}!"
                        )
                    )
                }
                .onFailure { err ->
                    _advertiserAuthErrorKey.value = err.message ?: "REGISTER_ERROR"
                }
        }
    }

    fun loginAdvertiser(email: String, password: String) {
        viewModelScope.launch {
            _advertiserAuthErrorKey.value = null
            repository.loginAdvertiser(email, password)
                .onSuccess { advertiser ->
                    adminPrefs.setAdvertiserSessionId(advertiser.id)
                }
                .onFailure { err ->
                    _advertiserAuthErrorKey.value = err.message ?: "INVALID_CREDENTIALS"
                }
        }
    }

    fun loginAdvertiserWithSocial(profile: SocialAuthProfile) {
        viewModelScope.launch {
            _advertiserAuthErrorKey.value = null
            repository.loginOrRegisterAdvertiserWithProvider(
                provider = profile.provider,
                providerUserId = profile.providerUserId,
                displayName = profile.displayName,
                emailInput = profile.email,
                phoneInput = profile.phone,
                messengerHandle = profile.messengerHandle
            ).onSuccess { (advertiser, isNew) ->
                adminPrefs.setAdvertiserSessionId(advertiser.id)
                if (isNew) {
                    postStatusMessage(
                        PortalText.tr(
                            language.value,
                            uk = "Рекламний кабінет створено через ${profile.provider.displayLabel}: ${advertiser.companyName}",
                            de = "Werbekonto über ${profile.provider.displayLabel} erstellt!",
                            en = "Advertiser account created via ${profile.provider.displayLabel}!",
                            he = "חשבון מפרסם נוצר דרך ${profile.provider.displayLabel}!",
                            fr = "Compte annonceur créé via ${profile.provider.displayLabel} !",
                            ru = "Рекламный кабинет создан через ${profile.provider.displayLabel}: ${advertiser.companyName}"
                        )
                    )
                }
            }.onFailure { err ->
                _advertiserAuthErrorKey.value = err.message ?: "INVALID_CREDENTIALS"
                resolveModerationErrorMessage(err.message, language.value)?.let { postStatusMessage(it) }
            }
        }
    }

    fun logoutAdvertiser() {
        viewModelScope.launch {
            adminPrefs.setAdvertiserSessionId(null)
            _advertiserAuthErrorKey.value = null
        }
    }

    fun clearAdvertiserAuthError() {
        _advertiserAuthErrorKey.value = null
    }

    fun startAdvertiserRecovery(email: String) {
        viewModelScope.launch {
            repository.initiateAdvertiserRecovery(email)
                .onSuccess { code ->
                    _advertiserRecoveryState.value = RecoveryUiState.CodeGenerated(email.trim(), code)
                }
                .onFailure { err ->
                    _advertiserRecoveryState.value = RecoveryUiState.Error(err.message ?: "EMAIL_NOT_FOUND")
                }
        }
    }

    fun confirmAdvertiserRecovery(email: String, code: String, newPassword: String) {
        viewModelScope.launch {
            repository.completeAdvertiserRecovery(email, code, newPassword)
                .onSuccess { advertiser ->
                    _advertiserRecoveryState.value = RecoveryUiState.Completed
                    adminPrefs.setAdvertiserSessionId(advertiser.id)
                }
                .onFailure { err ->
                    _advertiserRecoveryState.value = RecoveryUiState.Error(err.message ?: "INVALID_CODE")
                }
        }
    }

    fun resetAdvertiserRecoveryState() {
        _advertiserRecoveryState.value = RecoveryUiState.Idle
    }

    fun submitAdOrder(
        plan: AdPricingPlanEntity,
        currency: AdCurrency,
        adTitle: String,
        headline: String,
        body: String,
        targetUrl: String,
        imageUri: String,
        onDone: (Boolean) -> Unit
    ) {
        val advertiser = currentAdvertiser.value
        if (advertiser == null) {
            onDone(false)
            return
        }
        viewModelScope.launch {
            val order = AdOrderEntity(
                advertiserId = advertiser.id,
                advertiserEmail = advertiser.email,
                companyName = advertiser.companyName,
                planId = plan.id,
                planTitle = plan.title,
                slot = plan.slot,
                adTitle = adTitle.trim(),
                adTextHeadline = headline.trim(),
                adTextBody = body.trim(),
                targetUrl = targetUrl.trim(),
                imageUri = imageUri.trim(),
                currency = currency.code,
                quotedPrice = plan.priceFor(currency),
                durationValue = plan.durationValue,
                durationUnit = plan.durationUnit,
                status = AdOrderStatus.PENDING.name
            )
            repository.submitAdOrder(order)
            postStatusMessage(
                PortalText.tr(
                    language.value,
                    uk = "Заявку на рекламу надіслано! Статус можна відстежувати у кабінеті.",
                    de = "Werbeauftrag eingegangen! Status im Konto sichtbar.",
                    en = "Ad order submitted! Track status in your Cabinet.",
                    he = "הזמנת הפרסומת נשלחה! עקבו אחרי הסטטוס באזור האישי.",
                    fr = "Commande envoyée ! Suivez le statut dans votre espace.",
                    ru = "Заявка на рекламу отправлена! Статус виден в рекламном кабинете."
                )
            )
            onDone(true)
        }
    }

    fun updateAdOrder(order: AdOrderEntity) {
        viewModelScope.launch {
            repository.updateAdOrder(order)
            postStatusMessage(
                PortalText.tr(
                    language.value,
                    uk = "Зміни в заявці збережено!",
                    de = "Änderungen am Auftrag gespeichert!",
                    en = "Order edits saved!",
                    he = "השינויים בהזמנה נשמרו!",
                    fr = "Modifications enregistrées !",
                    ru = "Изменения в заявке сохранены!"
                )
            )
        }
    }

    fun approveAdOrder(orderId: Long) {
        viewModelScope.launch {
            if (repository.approveAdOrderAndPublish(orderId)) {
                postStatusMessage(
                    PortalText.tr(
                        language.value,
                        uk = "Замовлення схвалено! Рекламу запущено з таймером.",
                        de = "Auftrag genehmigt! Anzeige mit Timer gestartet.",
                        en = "Order approved! Ad is live with timer.",
                        he = "ההזמנה אושרה! הפרסומת עלתה לאוויר.",
                        fr = "Commande approuvée ! Pub lancée avec minuteur.",
                        ru = "Заказ одобрен! Реклама запущена с таймером."
                    )
                )
            }
        }
    }

    fun approveEditedAdOrder(orderId: Long, editedAd: AdPlacementEntity) {
        viewModelScope.launch {
            if (repository.approveAdOrderAndPublish(orderId, editedAd)) {
                postStatusMessage(
                    PortalText.tr(
                        language.value,
                        uk = "Заявку схвалено і опубліковано з правками!",
                        de = "Auftrag bearbeitet & live geschaltet!",
                        en = "Edited order approved and published live!",
                        he = "ההזמנה הערוכה אושרה ופורסמה!",
                        fr = "Commande modifiée approuvée et publiée !",
                        ru = "Заявка одобрена и опубликована с правками!"
                    )
                )
            }
        }
    }

    fun rejectAdOrder(orderId: Long) {
        viewModelScope.launch {
            repository.rejectAdOrder(orderId)
        }
    }

    fun savePricingPlan(plan: AdPricingPlanEntity) {
        viewModelScope.launch {
            repository.savePricingPlan(plan)
        }
    }

    fun deletePricingPlan(id: Long) {
        viewModelScope.launch {
            repository.deletePricingPlan(id)
        }
    }

    // Deals, Ads, Menu, Category CRUD
    fun saveDeal(deal: DealEntity) {
        viewModelScope.launch {
            val resolvedSyncKey = deal.syncKey.trim().ifBlank {
                "admin_deal_${System.currentTimeMillis()}"
            }
            val normalized = deal.copy(syncKey = resolvedSyncKey)
            repository.saveDeal(normalized)
            adminPrefs.markDealAdminEdited(resolvedSyncKey)
            val autoActive = _gitHubSyncState.value.hasGitHubToken && _gitHubSyncState.value.gitHubAutoPublishEnabled
            postStatusMessage(
                PortalText.tr(
                    language.value,
                    uk = if (autoActive) "Збережено! Автоматично відправляємо в GitHub та на сайт..." else "Збережено і захищено від автоперезапису! Щоб оновити сайт та інші пристрої — опублікуйте зміни в хмару.",
                    de = if (autoActive) "Gespeichert! Auto-Sync zu GitHub & Website..." else "Gespeichert & vor Überschreiben geschützt! Für andere Geräte bitte in der Cloud veröffentlichen.",
                    en = if (autoActive) "Saved! Auto-publishing to GitHub & website..." else "Saved & protected from auto-sync overwrite! Publish to Cloud OTA to update other devices.",
                    he = if (autoActive) "נשמר! שולח אוטומטית ל-GitHub ולאתר..." else "נשמר ומוגן מפני דריסה! פרסמו לענן כדי לעדכן מכשירים אחרים.",
                    fr = if (autoActive) "Enregistré ! Publication auto sur GitHub..." else "Enregistré et protégé ! Publiez dans le cloud pour mettre à jour les autres appareils.",
                    ru = if (autoActive) "Сохранено! Автоматически отправляем в GitHub и на сайт..." else "Сохранено и защищено от перезаписи авто-обновлением! Чтобы обновить другие устройства, опубликуйте в облако."
                )
            )
            scheduleGitHubAutoPublish()
        }
    }

    fun deleteDeal(id: Long) {
        viewModelScope.launch {
            repository.deleteDeal(id)
            scheduleGitHubAutoPublish()
        }
    }

    fun saveAd(ad: AdPlacementEntity) {
        viewModelScope.launch {
            repository.saveAd(ad)
            scheduleGitHubAutoPublish()
        }
    }

    fun deleteAd(id: Long) {
        viewModelScope.launch {
            repository.deleteAd(id)
            scheduleGitHubAutoPublish()
        }
    }

    fun saveMenuItem(item: MenuItemEntity) {
        viewModelScope.launch {
            repository.saveMenuItem(item)
            scheduleGitHubAutoPublish()
        }
    }

    fun deleteMenuItem(id: Long) {
        viewModelScope.launch {
            repository.deleteMenuItem(id)
            scheduleGitHubAutoPublish()
        }
    }

    fun saveCategoryButton(button: CategoryButtonEntity) {
        viewModelScope.launch {
            repository.saveCategoryButton(button)
        }
    }

    fun deleteCustomCategoryButton(key: String) {
        viewModelScope.launch {
            if (_selectedCategoryKey.value == key) {
                _selectedCategoryKey.value = DealCategory.ALL.name
            }
            repository.deleteCustomCategoryButton(key)
        }
    }

    fun saveSocialChannel(channel: SocialChannelEntity) {
        viewModelScope.launch {
            repository.saveSocialChannel(channel)
        }
    }

    fun deleteSocialChannel(id: Long) {
        viewModelScope.launch {
            repository.deleteSocialChannel(id)
        }
    }

    // ==================== REGULAR USER CABINET ACTIONS ====================

    fun registerUser(
        fullName: String,
        email: String,
        phone: String,
        password: String,
        birthdayDayMonth: String,
        birthYear: String,
        postalAddress: String,
        giftPreferences: String,
        wantsNewDealAlerts: Boolean,
        invitedByCode: String
    ) {
        viewModelScope.launch {
            _userAuthErrorKey.value = null
            val access = portalUsersRepo.checkAccessBlocked(email = email, phone = phone)
            if (access.blocked) {
                val msg = access.buildMessage("Реєстрацію заблоковано адміністратором")
                _userAuthErrorKey.value = msg
                postStatusMessage(msg)
                return@launch
            }
            repository.registerUser(
                fullName = fullName,
                emailInput = email,
                phoneInput = phone,
                password = password,
                birthdayDayMonth = birthdayDayMonth,
                birthYear = birthYear,
                postalAddress = postalAddress,
                giftPreferences = giftPreferences,
                wantsNewDealAlerts = wantsNewDealAlerts,
                invitedByCode = invitedByCode
            ).onSuccess { user ->
                adminPrefs.setUserSessionId(user.id)
                viewModelScope.launch {
                    portalUsersRepo.syncUserToCloud(user, "EMAIL_PHONE")
                    if (Firebase.auth.currentUser?.email.equals("waveyaro@gmail.com", ignoreCase = true)) {
                        refreshCloudPortalUsers()
                    }
                }
                postStatusMessage(
                    PortalText.tr(
                        language.value,
                        uk = "Вітаємо у клубі YaHalyava, ${user.fullName}! +${user.bonusPoints} монет на старті 🎉",
                        de = "Willkommen im YaHalyava-Club, ${user.fullName}! +${user.bonusPoints} Punkte 🎉",
                        en = "Welcome to YaHalyava Club, ${user.fullName}! +${user.bonusPoints} bonus pts 🎉",
                        he = "ברוך הבא למועדון YaHalyava, ${user.fullName}! 🎉",
                        fr = "Bienvenue au club YaHalyava, ${user.fullName} ! 🎉",
                        ru = "Добро пожаловать в клуб YaHalyava, ${user.fullName}! +${user.bonusPoints} монет на старте 🎉"
                    )
                )
            }.onFailure { err ->
                _userAuthErrorKey.value = err.message ?: "REGISTER_ERROR"
            }
        }
    }

    fun loginUserWithSocial(profile: SocialAuthProfile) {
        viewModelScope.launch {
            _userAuthErrorKey.value = null
            val fbUid = runCatching { Firebase.auth.currentUser?.uid.orEmpty() }.getOrDefault("")
            val isAdminEmail = profile.email.equals("waveyaro@gmail.com", ignoreCase = true)
            if (!isAdminEmail) {
                val access = portalUsersRepo.checkAccessBlocked(
                    email = profile.email,
                    phone = profile.phone,
                    uid = fbUid
                )
                if (access.blocked) {
                    val msg = access.buildMessage("Вхід заблоковано адміністратором")
                    _userAuthErrorKey.value = msg
                    postStatusMessage(msg)
                    return@launch
                }
            }
            repository.loginOrRegisterUserWithProvider(
                provider = profile.provider,
                providerUserId = profile.providerUserId,
                displayName = profile.displayName,
                emailInput = profile.email,
                phoneInput = profile.phone,
                messengerHandle = profile.messengerHandle
            ).onSuccess { (user, isNew) ->
                adminPrefs.setUserSessionId(user.id)
                viewModelScope.launch {
                    portalUsersRepo.syncUserToCloud(user, profile.provider.code)
                    if (isAdminEmail) refreshCloudPortalUsers()
                }
                if (isNew) {
                    postStatusMessage(
                        PortalText.tr(
                            language.value,
                            uk = "Вітаємо у YaHalyava через ${profile.provider.displayLabel}, ${user.fullName}! +${user.bonusPoints} монет 🎉",
                            de = "Willkommen über ${profile.provider.displayLabel}, ${user.fullName}! 🎉",
                            en = "Welcome via ${profile.provider.displayLabel}, ${user.fullName}! +${user.bonusPoints} pts 🎉",
                            he = "ברוך הבא דרך ${profile.provider.displayLabel}, ${user.fullName}! 🎉",
                            fr = "Bienvenue via ${profile.provider.displayLabel}, ${user.fullName} ! 🎉",
                            ru = "Добро пожаловать через ${profile.provider.displayLabel}, ${user.fullName}! +${user.bonusPoints} монет 🎉"
                        )
                    )
                }
            }.onFailure { err ->
                _userAuthErrorKey.value = err.message ?: "INVALID_CREDENTIALS"
                resolveModerationErrorMessage(err.message, language.value)?.let { postStatusMessage(it) }
            }
        }
    }

    fun switchUserToAdvertiserCabinet(onReadyToNavigate: () -> Unit) {
        val user = currentUser.value
        if (user == null) {
            onReadyToNavigate()
            return
        }
        viewModelScope.launch {
            repository.switchOrCreateAdvertiserFromUser(user.id)
                .onSuccess { advertiser ->
                    adminPrefs.setAdvertiserSessionId(advertiser.id)
                    _advertiserAuthErrorKey.value = null
                    onReadyToNavigate()
                }
                .onFailure { err ->
                    val errMsg = resolveModerationErrorMessage(err.message, language.value)
                        ?: PortalText.tr(language.value, "Не вдалося відкрити рекламний кабінет.", "Werbekonto konnte nicht geöffnet werden.", "Could not switch to advertiser cabinet.", "לא ניתן לפתוח חשבון מפרסם.", "Impossible d'ouvrir l'espace annonceur.", "Не удалось переключиться в рекламный кабинет.")
                    postStatusMessage(errMsg)
                }
        }
    }

    fun switchAdvertiserToUserCabinet(onReadyToNavigate: () -> Unit) {
        val advertiser = currentAdvertiser.value
        if (advertiser == null || currentUser.value != null) {
            onReadyToNavigate()
            return
        }
        viewModelScope.launch {
            repository.switchOrCreateUserFromAdvertiser(advertiser.id)
                .onSuccess { user ->
                    adminPrefs.setUserSessionId(user.id)
                    _userAuthErrorKey.value = null
                    onReadyToNavigate()
                }
                .onFailure { err ->
                    val errMsg = resolveModerationErrorMessage(err.message, language.value)
                        ?: PortalText.tr(language.value, "Не вдалося відкрити кабінет користувача.", "Mitgliederkonto nicht geöffnet.", "Could not switch to member cabinet.", "לא ניתן לפתוח חשבון חבר.", "Impossible d'ouvrir l'espace membre.", "Не удалось переключиться в кабинет пользователя.")
                    postStatusMessage(errMsg)
                }
        }
    }

    fun loginUser(contact: String, password: String) {
        viewModelScope.launch {
            _userAuthErrorKey.value = null
            val isEmail = contact.contains("@")
            val access = portalUsersRepo.checkAccessBlocked(
                email = if (isEmail) contact.trim().lowercase() else "",
                phone = if (!isEmail) contact.trim() else ""
            )
            if (access.blocked) {
                val msg = access.buildMessage("Вхід заблоковано адміністратором")
                _userAuthErrorKey.value = msg
                postStatusMessage(msg)
                return@launch
            }
            repository.loginUser(contact, password)
                .onSuccess { user ->
                    adminPrefs.setUserSessionId(user.id)
                    viewModelScope.launch {
                        portalUsersRepo.syncUserToCloud(user, "EMAIL_PHONE")
                        if (Firebase.auth.currentUser?.email.equals("waveyaro@gmail.com", ignoreCase = true)) {
                            refreshCloudPortalUsers()
                        }
                    }
                }
                .onFailure { err ->
                    _userAuthErrorKey.value = err.message ?: "INVALID_CREDENTIALS"
                }
        }
    }

    fun logoutUser() {
        viewModelScope.launch {
            adminPrefs.setUserSessionId(null)
            _userAuthErrorKey.value = null
        }
    }

    fun clearUserAuthError() {
        _userAuthErrorKey.value = null
    }

    fun clearLastLocalFeedbackSubmittedId() {
        _lastLocalFeedbackSubmittedId.value = null
    }

    fun submitLocalFeedback(
        type: FeedbackType,
        category: FeedbackCategory,
        title: String,
        message: String,
        appVersion: String
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repository.submitLocalFeedback(
                userId = user.id,
                type = type,
                category = category,
                title = title,
                message = message,
                appVersion = appVersion
            ).onSuccess { insertedId ->
                _lastLocalFeedbackSubmittedId.value = "$LOCAL_FEEDBACK_ID_PREFIX$insertedId"
                postStatusMessage(
                    PortalText.tr(
                        language.value,
                        uk = "Дякуємо! Звернення збережено та доступне в Адмін-панелі цього пристрою.",
                        de = "Danke! Feedback wurde lokal gespeichert und ist im Admin-Bereich sichtbar.",
                        en = "Thank you! Feedback saved and visible in this device's Admin panel.",
                        he = "תודה! המשוב נשמר וזמין בפאנל המנהל במכשיר זה.",
                        fr = "Merci ! Retour enregistré et visible dans le panneau admin de cet appareil.",
                        ru = "Спасибо! Отзыв сохранён и виден в Админ-панели на этом устройстве."
                    )
                )
            }.onFailure { err ->
                val modMsg = resolveModerationErrorMessage(err.message, language.value)
                postStatusMessage(
                    modMsg ?: PortalText.tr(
                        language.value,
                        uk = "Не вдалося зберегти звернення. Перевірте поля.",
                        de = "Feedback konnte nicht gespeichert werden.",
                        en = "Could not save feedback. Please check your fields.",
                        he = "לא ניתן לשמור את המשוב.",
                        fr = "Impossible d'enregistrer le retour.",
                        ru = "Не удалось сохранить отзыв. Проверьте поля."
                    )
                )
            }
        }
    }

    fun updateOwnPendingLocalFeedback(
        prefixedId: String,
        type: FeedbackType,
        category: FeedbackCategory,
        title: String,
        message: String,
        appVersion: String
    ) {
        val user = currentUser.value ?: return
        val localId = prefixedId.removePrefix(LOCAL_FEEDBACK_ID_PREFIX).toLongOrNull() ?: return
        viewModelScope.launch {
            repository.updateOwnPendingLocalFeedback(
                userId = user.id,
                feedbackId = localId,
                type = type,
                category = category,
                title = title,
                message = message,
                appVersion = appVersion
            ).onSuccess {
                postStatusMessage(
                    PortalText.tr(language.value, "Звернення оновлено.", "Feedback aktualisiert.", "Feedback updated.", "הפנייה עודכנה.", "Retour mis à jour.", "Обращение обновлено.")
                )
            }
        }
    }

    fun deleteOwnLocalFeedback(prefixedId: String) {
        val user = currentUser.value ?: return
        val localId = prefixedId.removePrefix(LOCAL_FEEDBACK_ID_PREFIX).toLongOrNull() ?: return
        viewModelScope.launch {
            repository.deleteOwnLocalFeedback(user.id, localId).onSuccess {
                postStatusMessage(
                    PortalText.tr(language.value, "Звернення видалено.", "Eintrag gelöscht.", "Feedback deleted.", "הפנייה נמחקה.", "Retour supprimé.", "Обращение удалено.")
                )
            }
        }
    }

    fun adminReviewLocalFeedback(
        prefixedId: String,
        status: FeedbackStatus,
        adminNote: String
    ) {
        if (!isAdminAuthenticated.value) return
        val localId = prefixedId.removePrefix(LOCAL_FEEDBACK_ID_PREFIX).toLongOrNull() ?: return
        viewModelScope.launch {
            if (repository.adminReviewLocalFeedback(localId, status, adminNote)) {
                postStatusMessage(
                    PortalText.tr(language.value, "Статус відгуку оновлено.", "Feedback-Status aktualisiert.", "Feedback review saved.", "סטטוס המשוב עודכן.", "Modération enregistrée.", "Статус отзыва обновлён.")
                )
            }
        }
    }

    fun adminDeleteLocalFeedback(prefixedId: String) {
        if (!isAdminAuthenticated.value) return
        val localId = prefixedId.removePrefix(LOCAL_FEEDBACK_ID_PREFIX).toLongOrNull() ?: return
        viewModelScope.launch {
            repository.adminDeleteLocalFeedback(localId)
            postStatusMessage(
                PortalText.tr(language.value, "Відгук видалено.", "Feedback gelöscht.", "Feedback deleted.", "המשוב נמחק.", "Retour supprimé.", "Отзыв удалён.")
            )
        }
    }

    private fun LocalFeedbackEntity.toFeedbackEntry(): FeedbackEntry = FeedbackEntry(
        id = "$LOCAL_FEEDBACK_ID_PREFIX$id",
        userId = "local_$userId",
        authorName = authorName,
        authorEmail = authorContact,
        type = type,
        category = category,
        title = title,
        message = message,
        appVersion = appVersion,
        status = status,
        adminNote = adminNote,
        createdAt = Timestamp(Date(createdAt)),
        updatedAt = Timestamp(Date(updatedAt))
    )

    fun startUserRecovery(contact: String) {
        viewModelScope.launch {
            repository.initiateUserRecovery(contact)
                .onSuccess { (target, code) ->
                    _userRecoveryState.value = RecoveryUiState.CodeGenerated(target, code)
                }
                .onFailure { err ->
                    _userRecoveryState.value = RecoveryUiState.Error(err.message ?: "CONTACT_NOT_FOUND")
                }
        }
    }

    fun confirmUserRecovery(contact: String, code: String, newPassword: String) {
        viewModelScope.launch {
            repository.completeUserRecovery(contact, code, newPassword)
                .onSuccess { user ->
                    _userRecoveryState.value = RecoveryUiState.Completed
                    adminPrefs.setUserSessionId(user.id)
                }
                .onFailure { err ->
                    _userRecoveryState.value = RecoveryUiState.Error(err.message ?: "INVALID_CODE")
                }
        }
    }

    fun resetUserRecoveryState() {
        _userRecoveryState.value = RecoveryUiState.Idle
    }

    fun updateUserProfile(
        userId: Long,
        fullName: String,
        email: String,
        phone: String,
        birthdayDayMonth: String,
        birthYear: String,
        postalAddress: String,
        giftPreferences: String,
        wantsNewDealAlerts: Boolean,
        onDone: (Boolean, String?) -> Unit
    ) {
        viewModelScope.launch {
            repository.updateUserProfileBySelf(
                userId = userId,
                fullName = fullName,
                emailInput = email,
                phoneInput = phone,
                birthdayDayMonth = birthdayDayMonth,
                birthYear = birthYear,
                postalAddress = postalAddress,
                giftPreferences = giftPreferences,
                wantsNewDealAlerts = wantsNewDealAlerts
            ).onSuccess {
                postStatusMessage(
                    PortalText.tr(
                        language.value,
                        uk = "Дані профілю збережено! Адмін бачить вашу адресу для розіграшів.",
                        de = "Profil gespeichert!",
                        en = "Profile saved for giveaways and postal prizes!",
                        he = "הפרופיל נשמר!",
                        fr = "Profil enregistré !",
                        ru = "Данные профиля сохранены для подарков и розыгрышей!"
                    )
                )
                onDone(true, null)
            }.onFailure { err ->
                onDone(false, err.message)
            }
        }
    }

    fun claimDailyUserCheckIn() {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repository.claimDailyUserCheckIn(user.id)
                .onSuccess { reward ->
                    postStatusMessage(
                        PortalText.tr(
                            language.value,
                            uk = "Щоденний бонус +$reward монет нараховано! 🔥",
                            de = "Tagesbonus +$reward Punkte erhalten! 🔥",
                            en = "Daily check-in bonus +$reward pts claimed! 🔥",
                            he = "בונוס יומי +$reward נקודות נוסף! 🔥",
                            fr = "Bonus quotidien +$reward pts reçu ! 🔥",
                            ru = "Ежедневный бонус +$reward монет начислен! 🔥"
                        )
                    )
                }
                .onFailure {
                    postStatusMessage(
                        PortalText.tr(
                            language.value,
                            uk = "Сьогодні бонус вже забрано — заходьте завтра за серією!",
                            de = "Tagesbonus heute schon abgeholt — bis morgen!",
                            en = "Today's bonus already claimed — come back tomorrow!",
                            he = "כבר אספתם היום — נתראה מחר!",
                            fr = "Bonus déjà réclamé aujourd'hui — à demain !",
                            ru = "Сегодняшний бонус уже получен — заходите завтра!"
                        )
                    )
                }
        }
    }

    fun recordUserInviteReward() {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repository.recordUserShareInviteReward(user.id)
        }
    }

    fun saveOwnSubmission(submission: UserSubmissionEntity) {
        viewModelScope.launch {
            repository.saveUserSubmission(submission)
            postStatusMessage(
                PortalText.tr(
                    language.value,
                    uk = "Пропозицію надіслано на розгляд адміну! Після схвалення отримаєте +50 монет 🎁",
                    de = "Beitrag zur Prüfung eingereicht! (+50 Punkte nach Freigabe)",
                    en = "Submitted for Admin review! Earn +50 pts upon approval 🎁",
                    he = "נשלח לבדיקת מנהל! +50 נקודות באישור 🎁",
                    fr = "Envoyé pour modération ! +50 pts si approuvé 🎁",
                    ru = "Заявка отправлена на рассмотрение админу! После одобрения +50 монет 🎁"
                )
            )
        }
    }

    fun deleteOwnSubmission(id: Long) {
        viewModelScope.launch {
            repository.deleteUserSubmission(id)
        }
    }

    fun joinGiveaway(giveawayId: Long) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repository.joinGiveaway(giveawayId, user)
                .onSuccess {
                    postStatusMessage(
                        PortalText.tr(
                            language.value,
                            uk = "Ви у розіграші! Перевірте адресу доставки в профілі 🎁",
                            de = "Teilnahme bestätigt! Adresse im Profil prüfen 🎁",
                            en = "You're entered in the giveaway! Check your shipping address 🎁",
                            he = "נרשמת להגרלה! בדקו כתובת למשלוח בפרופיל 🎁",
                            fr = "Participation enregistrée ! Vérifiez votre adresse 🎁",
                            ru = "Вы участвуете в розыгрыше! Проверьте адрес доставки в профиле 🎁"
                        )
                    )
                }
                .onFailure { err ->
                    val msg = when (err.message) {
                        "ALREADY_ENTERED" -> PortalText.tr(language.value, "Ви вже берете участь у цьому розіграші", "Bereits angemeldet", "Already entered", "כבר רשום", "Déjà inscrit", "Вы уже участвуете")
                        "NOT_ENOUGH_POINTS" -> PortalText.tr(language.value, "Недостатньо монет — заберіть щоденний бонус або запросіть друга!", "Nicht genug Punkte", "Not enough bonus points yet!", "אין מספיק נקודות", "Pas assez de points", "Недостаточно монет — заберите ежедневный бонус!")
                        else -> PortalText.tr(language.value, "Розіграш неактивний", "Gewinnspiel inaktiv", "Giveaway inactive", "הגרלה לא פעילה", "Concours inactif", "Розыгрыш неактивен")
                    }
                    postStatusMessage(msg)
                }
        }
    }

    // ==================== ADMIN MODERATION FOR USERS, SUBMISSIONS & GIVEAWAYS ====================

    fun adminSaveUser(user: UserAccountEntity) {
        viewModelScope.launch {
            repository.adminUpdateUser(user)
            if (user.accessStatus() != AccountAccessStatus.ACTIVE && currentUser.value?.id == user.id) {
                adminPrefs.setUserSessionId(null)
            }
            postStatusMessage(
                PortalText.tr(language.value, "Дані користувача оновлено", "Nutzer aktualisiert", "User updated", "המשתמש עודכן", "Utilisateur mis à jour", "Данные пользователя обновлены")
            )
        }
    }

    fun adminToggleUserActive(user: UserAccountEntity, active: Boolean) {
        viewModelScope.launch {
            repository.adminUpdateUser(
                user.copy(
                    isActive = active,
                    banUntilMillis = if (active) null else user.banUntilMillis,
                    banReason = if (active) "" else user.banReason
                )
            )
            if (!active && currentUser.value?.id == user.id) {
                adminPrefs.setUserSessionId(null)
            }
        }
    }

    fun adminModerateUser(userId: Long, allowLogin: Boolean, banUntilMillis: Long?, reason: String) {
        viewModelScope.launch {
            val updated = repository.adminModerateUser(userId, allowLogin, banUntilMillis, reason)
            if (updated != null && updated.accessStatus() != AccountAccessStatus.ACTIVE && currentUser.value?.id == userId) {
                adminPrefs.setUserSessionId(null)
            }
            postStatusMessage(
                PortalText.tr(
                    language.value,
                    uk = if (allowLogin && banUntilMillis == null) "Вхід користувачу дозволено" else "Обмеження доступу застосовано",
                    de = if (allowLogin && banUntilMillis == null) "Zugang erlaubt" else "Sperre angewendet",
                    en = if (allowLogin && banUntilMillis == null) "User login allowed" else "Access restriction applied",
                    he = if (allowLogin && banUntilMillis == null) "הכניסה אושרה" else "הגבלת גישה הופעלה",
                    fr = if (allowLogin && banUntilMillis == null) "Connexion autorisée" else "Restriction appliquée",
                    ru = if (allowLogin && banUntilMillis == null) "Вход пользователю разрешён" else "Ограничение доступа применено"
                )
            )
        }
    }

    fun adminDeleteUser(userId: Long) {
        viewModelScope.launch {
            if (currentUser.value?.id == userId) {
                adminPrefs.setUserSessionId(null)
            }
            repository.adminDeleteUser(userId)
        }
    }

    fun refreshAccessGuardOnStartup() {
        viewModelScope.launch {
            val u = currentUser.value
            val authUser = runCatching { Firebase.auth.currentUser }.getOrNull()
            portalUsersRepo.checkAccessBlocked(
                email = u?.email.orEmpty(),
                phone = u?.phone.orEmpty(),
                uid = authUser?.uid.orEmpty()
            )
            // Backfill existing logged-in user (e.g., registered on an earlier app version)
            // so their IP, device label, and auth method appear in the shared cloud registry.
            if (u != null) {
                val isGoogleProvider = u.authProvider.equals("GOOGLE", ignoreCase = true)
                val authEmailMatches = authUser?.email.equals(u.email, ignoreCase = true)
                if (!isGoogleProvider || authEmailMatches) {
                    portalUsersRepo.syncUserToCloud(u, u.authProvider.ifBlank { "EMAIL_PHONE" })
                }
                if (authUser?.email.equals("waveyaro@gmail.com", ignoreCase = true)) {
                    refreshCloudPortalUsers()
                }
            }
        }
    }

    fun refreshCloudPortalUsers(showToastOnError: Boolean = false) {
        viewModelScope.launch {
            _cloudUsersLoading.value = true
            _cloudUsersError.value = null
            portalUsersRepo.adminListPortalUsers()
                .onSuccess { list ->
                    _cloudPortalUsers.value = list
                    _cloudUsersError.value = null
                }
                .onFailure { err ->
                    val email = runCatching { Firebase.auth.currentUser?.email.orEmpty() }.getOrDefault("")
                    val reason = if (!email.equals("waveyaro@gmail.com", ignoreCase = true)) {
                        if (email.isBlank()) {
                            "Потрібен вхід через Google waveyaro@gmail.com"
                        } else {
                            "Зараз підключено $email — для перегляду всієї бази потрібен waveyaro@gmail.com"
                        }
                    } else {
                        err.localizedMessage ?: "PERMISSION_DENIED"
                    }
                    _cloudUsersError.value = reason
                    if (showToastOnError) {
                        postStatusMessage("☁️ $reason")
                    }
                }
            _cloudUsersLoading.value = false
        }
    }

    fun adminSaveCloudUser(user: CloudPortalUser) {
        viewModelScope.launch {
            portalUsersRepo.adminUpdateProfile(user)
                .onSuccess {
                    refreshCloudPortalUsers()
                    postStatusMessage("Хмарний профіль користувача оновлено")
                }
                .onFailure { err ->
                    postStatusMessage("Помилка оновлення: ${err.localizedMessage ?: ""}")
                }
        }
    }

    fun adminModerateCloudUser(
        user: CloudPortalUser,
        allowLogin: Boolean,
        banUntilMillis: Long?,
        reason: String,
        blockDevice: Boolean,
        blockIp: Boolean,
        blockLinks: Boolean
    ) {
        viewModelScope.launch {
            portalUsersRepo.adminModeratePortalUser(
                user = user,
                allowLogin = allowLogin,
                banUntilMillis = banUntilMillis,
                reason = reason,
                blockDevice = blockDevice,
                blockIp = blockIp,
                blockLinks = blockLinks
            ).onSuccess {
                refreshCloudPortalUsers()
                postStatusMessage(
                    if (allowLogin && banUntilMillis == null) "Блокування знято"
                    else "Обмеження застосовано (вхід, пристрій, IP, посилання)"
                )
            }.onFailure { err ->
                postStatusMessage("Помилка модерації: ${err.localizedMessage ?: ""}")
            }
        }
    }

    fun adminDeleteCloudUser(user: CloudPortalUser) {
        viewModelScope.launch {
            portalUsersRepo.adminDeletePortalUser(user)
                .onSuccess {
                    _cloudPortalUsers.value = _cloudPortalUsers.value.filterNot { it.docId == user.docId }
                    postStatusMessage("Користувача видалено з хмари")
                }
                .onFailure { err ->
                    postStatusMessage("Помилка видалення: ${err.localizedMessage ?: ""}")
                }
        }
    }

    fun adminSaveAdvertiser(advertiser: AdvertiserEntity) {
        viewModelScope.launch {
            repository.adminUpdateAdvertiser(advertiser)
            if (advertiser.accessStatus() != AccountAccessStatus.ACTIVE && currentAdvertiser.value?.id == advertiser.id) {
                adminPrefs.setAdvertiserSessionId(null)
            }
            postStatusMessage(
                PortalText.tr(language.value, "Дані рекламодавця оновлено", "Werbekunde aktualisiert", "Advertiser updated", "המפרסם עודכן", "Annonceur mis à jour", "Данные рекламодателя обновлены")
            )
        }
    }

    fun adminModerateAdvertiser(advertiserId: Long, allowLogin: Boolean, banUntilMillis: Long?, reason: String) {
        viewModelScope.launch {
            val updated = repository.adminModerateAdvertiser(advertiserId, allowLogin, banUntilMillis, reason)
            if (updated != null && updated.accessStatus() != AccountAccessStatus.ACTIVE && currentAdvertiser.value?.id == advertiserId) {
                adminPrefs.setAdvertiserSessionId(null)
            }
            postStatusMessage(
                PortalText.tr(
                    language.value,
                    uk = if (allowLogin && banUntilMillis == null) "Вхід рекламодавцю дозволено" else "Блокування рекламодавця застосовано",
                    de = if (allowLogin && banUntilMillis == null) "Werbezugang erlaubt" else "Werbesperre angewendet",
                    en = if (allowLogin && banUntilMillis == null) "Advertiser login allowed" else "Advertiser restriction applied",
                    he = if (allowLogin && banUntilMillis == null) "כניסת מפרסם אושרה" else "חסימת מפרסם הופעלה",
                    fr = if (allowLogin && banUntilMillis == null) "Accès annonceur autorisé" else "Restriction appliquée",
                    ru = if (allowLogin && banUntilMillis == null) "Вход рекламодателю разрешён" else "Блокировка рекламодателя применена"
                )
            )
        }
    }

    fun adminDeleteAdvertiser(advertiserId: Long) {
        viewModelScope.launch {
            if (currentAdvertiser.value?.id == advertiserId) {
                adminPrefs.setAdvertiserSessionId(null)
            }
            repository.adminDeleteAdvertiser(advertiserId)
        }
    }

    fun adminApproveAndPublishSubmission(editedSubmission: UserSubmissionEntity) {
        viewModelScope.launch {
            repository.approveAndPublishSubmission(editedSubmission)
            postStatusMessage(
                PortalText.tr(
                    language.value,
                    uk = "Пропозицію схвалено і опубліковано у стрічці!",
                    de = "Beitrag genehmigt & im Feed veröffentlicht!",
                    en = "Submission approved and published to feed!",
                    he = "ההצעה אושרה ופורסמה!",
                    fr = "Contribution approuvée et publiée !",
                    ru = "Заявка одобрена и опубликована в ленте!"
                )
            )
        }
    }

    fun adminRejectSubmission(submission: UserSubmissionEntity) {
        viewModelScope.launch {
            repository.rejectUserSubmission(submission)
        }
    }

    fun adminToggleSubmissionEnabled(submission: UserSubmissionEntity, enabled: Boolean) {
        viewModelScope.launch {
            repository.toggleSubmissionEnabled(submission, enabled)
        }
    }

    fun adminDeleteSubmission(id: Long) {
        viewModelScope.launch {
            repository.deleteUserSubmission(id)
        }
    }

    fun adminSaveGiveaway(giveaway: GiveawayEntity) {
        viewModelScope.launch {
            repository.saveGiveaway(giveaway)
            scheduleGitHubAutoPublish()
        }
    }

    fun adminDeleteGiveaway(id: Long) {
        viewModelScope.launch {
            repository.deleteGiveaway(id)
            scheduleGitHubAutoPublish()
        }
    }

    fun adminDrawGiveawayWinner(giveawayId: Long) {
        viewModelScope.launch {
            repository.drawRandomGiveawayWinner(giveawayId)
                .onSuccess { updated ->
                    postStatusMessage(
                        PortalText.tr(
                            language.value,
                            uk = "Переможець обраний: ${updated.winnerName} 🎉",
                            de = "Gewinner gezogen: ${updated.winnerName} 🎉",
                            en = "Winner drawn: ${updated.winnerName} 🎉",
                            he = "הזוכה נבחר: ${updated.winnerName} 🎉",
                            fr = "Gagnant tiré au sort : ${updated.winnerName} 🎉",
                            ru = "Победитель выбран: ${updated.winnerName} 🎉"
                        )
                    )
                }
                .onFailure {
                    postStatusMessage(
                        PortalText.tr(
                            language.value,
                            uk = "Поки що немає активних учасників у розіграші.",
                            de = "Noch keine aktiven Teilnehmer.",
                            en = "No active participants entered yet.",
                            he = "עדיין אין משתתפים פעילים.",
                            fr = "Aucun participant actif pour l'instant.",
                            ru = "Пока нет активных участников в розыгрыше."
                        )
                    )
                }
        }
    }

    fun postStatusMessage(msg: String) {
        _statusMessage.value = msg
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    class Factory(
        private val repository: YaHalyavaRepository,
        private val adminPrefs: AdminPreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return YaHalyavaViewModel(repository, adminPrefs) as T
        }
    }
}
