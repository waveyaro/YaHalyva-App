package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Feedback
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.GitHubSyncUiState
import com.example.data.model.ActiveHolidayState
import com.example.data.model.AdFeedConfig
import com.example.data.model.AdPlacementEntity
import com.example.data.model.AdPlacementSlot
import com.example.data.model.CategoryButtonEntity
import com.example.data.model.DealCategory
import com.example.data.model.DealEntity
import com.example.data.model.FeedAdScheduler
import com.example.data.model.PortalLanguage
import com.example.data.model.ScheduledFeedAd
import com.example.data.model.SocialChannelEntity
import com.example.ui.components.AdMobBannerCard
import com.example.ui.components.AdMobNativeCard
import com.example.data.model.UserAccountEntity
import com.example.firebase.HunterBadgeProfile
import com.example.ui.PortalText
import com.example.ui.localized
import com.example.ui.components.AdPlacementBlock
import com.example.ui.components.DealFeedCard
import com.example.ui.components.DeviceFormFactor
import com.example.ui.components.DeviceFormFactorBadge
import com.example.ui.components.GitHubAppUpdateBanner
import com.example.ui.components.GitHubLiveAnnouncementBanner
import com.example.ui.components.HeroSpotlightCard
import com.example.ui.components.HolidayCelebrationBanner
import com.example.ui.components.MessengersAndReachCard
import com.example.ui.components.SocialShareTarget
import com.example.ui.components.TopPatrioticBanner
import com.example.ui.components.UkrainianHumorBanner
import com.example.ui.components.YaHalyavaLogo
import com.example.ui.components.YarovoyStudioFooter
import com.example.ui.components.rememberAdaptiveDeviceMetrics
import com.example.ui.components.shareToSocialTarget
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralPrimary

@Composable
fun PortalHomeScreen(
    language: PortalLanguage,
    isDarkTheme: Boolean,
    jokeIndex: Int,
    humorAutoRotate: Boolean,
    humorIntervalSeconds: Int,
    selectedCategoryKey: String,
    categoryButtons: List<CategoryButtonEntity>,
    searchQuery: String,
    deals: List<DealEntity>,
    featuredDeals: List<DealEntity>,
    activeAds: List<AdPlacementEntity>,
    onSelectLanguage: (PortalLanguage) -> Unit,
    onToggleTheme: () -> Unit,
    onNextJoke: () -> Unit,
    onCategoryKeySelected: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onDealClick: (DealEntity) -> Unit,
    onBookmarkClick: (DealEntity) -> Unit,
    onAdClick: (AdPlacementEntity) -> Unit,
    onOpenAdmin: () -> Unit,
    onOpenAdPricing: () -> Unit,
    onOpenAdvertiserCabinet: () -> Unit,
    onShowMessage: (String) -> Unit,
    homeScrollSignal: Int = 0,
    modifier: Modifier = Modifier,
    socialChannels: List<SocialChannelEntity> = emptyList(),
    activeHoliday: ActiveHolidayState = ActiveHolidayState(),
    isHolidayAutoMode: Boolean = true,
    currentUser: UserAccountEntity? = null,
    onOpenUserCabinet: () -> Unit = {},
    unreadAlertsCount: Int = 0,
    onOpenCloudAlerts: () -> Unit = {},
    onOpenSmartSearch: () -> Unit = {},
    gitHubSyncState: GitHubSyncUiState = GitHubSyncUiState(),
    onInstallAppUpdate: () -> Unit = {},
    onDismissAppUpdate: (Int) -> Unit = {},
    onDismissLiveAnnouncement: (String) -> Unit = {},
    onOpenFeedback: () -> Unit = {},
    equippedHunterBadge: HunterBadgeProfile? = null,
    onOpenHunterQuiz: () -> Unit = {},
    onOpenAiAssistant: () -> Unit = {},
    onOpenHumanitarianAid: () -> Unit = {},
    showYaTechButton: Boolean = true,
    onOpenYaTech: () -> Unit = {},
    onOpenYaGame: () -> Unit = {},
    isAutoUpdateEnabled: Boolean = true,
    onToggleAutoUpdate: (Boolean) -> Unit = {},
    adFeedConfig: AdFeedConfig = AdFeedConfig(),
    panicButtonEnabled: Boolean = true,
    isPanicModeActive: Boolean = false,
    panicQuoteIndex: Int = 0,
    onTogglePanicMode: () -> Unit = {},
    onNextPanicQuote: () -> Unit = {},
    onDisablePanicMode: () -> Unit = {},
    weeklyHunterName: String? = null,
    weeklyHunterCount: Int = 0,
    onOpenShareFind: () -> Unit = {}
) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val headerAds = activeAds.filter { it.slot == AdPlacementSlot.HEADER_BANNER.name }
    val feedAds = activeAds.filter { it.slot == AdPlacementSlot.FEED_INLINE.name }
    var bannerDismissedForHoliday by remember(activeHoliday.code, activeHoliday.holidayId) {
        mutableStateOf(false)
    }
    val supportCfg by com.example.firebase.SupportConfigRepository.config.collectAsStateWithLifecycle()
    val bannerCfg by com.example.firebase.BannerCarouselRepository.config.collectAsStateWithLifecycle()
    var showSupportDialog by remember { mutableStateOf(false) }
    var supportFocusStudio by remember { mutableStateOf(false) }
    var supportFeedCardDismissed by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        com.example.firebase.SupportConfigRepository.startListening(context)
        com.example.firebase.BannerCarouselRepository.startListening(context)
        com.example.firebase.MediaConfigRepository.startListening(context)
    }

    LaunchedEffect(homeScrollSignal) {
        if (homeScrollSignal > 0) {
            listState.animateScrollToItem(0)
        }
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val adaptive = rememberAdaptiveDeviceMetrics(maxWidth, maxHeight)
        val hPad = adaptive.horizontalPadding
        val dealRows = remember(deals, adaptive.feedColumns) {
            deals.chunked(adaptive.feedColumns.coerceAtLeast(1))
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = adaptive.maxContentWidth),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "patriotic_banner") {
                TopPatrioticBanner(
                    language = language,
                    modifier = Modifier.padding(start = hPad, end = hPad, top = 8.dp)
                )
            }

            if (activeHoliday.isActive && !bannerDismissedForHoliday) {
                item(key = "holiday_celebration_banner") {
                    HolidayCelebrationBanner(
                        holiday = activeHoliday,
                        language = language,
                        isAutoMode = isHolidayAutoMode,
                        onDismiss = { bannerDismissedForHoliday = true },
                        modifier = Modifier.padding(horizontal = hPad)
                    )
                }
            }

            gitHubSyncState.availableUpdate?.let { release ->
                item(key = "github_update_banner") {
                    GitHubAppUpdateBanner(
                        release = release,
                        syncState = gitHubSyncState,
                        language = language,
                        onInstallNow = onInstallAppUpdate,
                        onDismiss = { onDismissAppUpdate(release.versionCode) },
                        isAutoUpdateEnabled = isAutoUpdateEnabled,
                        onToggleAutoUpdate = onToggleAutoUpdate,
                        modifier = Modifier.padding(horizontal = hPad)
                    )
                }
            }

            gitHubSyncState.liveAnnouncement?.let { announcement ->
                item(key = "github_live_announcement") {
                    GitHubLiveAnnouncementBanner(
                        announcement = announcement,
                        language = language,
                        onDismiss = { onDismissLiveAnnouncement(announcement.id) },
                        modifier = Modifier.padding(horizontal = hPad)
                    )
                }
            }

            item(key = "remote_config_banner") {
                val remoteCfg by com.example.firebase.RemoteConfigManager.settings.collectAsStateWithLifecycle()
                com.example.ui.components.RemoteConfigBannerCard(
                    settings = remoteCfg,
                    onShowMessage = onShowMessage,
                    modifier = Modifier.padding(horizontal = hPad)
                )
            }

            item(key = "header") {
                PortalTopBar(
                    language = language,
                    isDarkTheme = isDarkTheme,
                    onSelectLanguage = onSelectLanguage,
                    onToggleTheme = onToggleTheme,
                    onOpenAdmin = onOpenAdmin,
                    onOpenUserCabinet = onOpenUserCabinet,
                    isUserLoggedIn = currentUser != null,
                    modifier = Modifier.padding(horizontal = hPad, vertical = 6.dp)
                )
            }

            item(key = "search_bar") {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = {
                        Text(
                            PortalText.tr(
                                language,
                                uk = "Шукати акції, пробники, промокоди...",
                                de = "Aktionen, Proben, Gutscheine suchen...",
                                en = "Search freebies, giveaways, coupons...",
                                he = "חיפוש מתנות, דוגמיות וקופונים...",
                                fr = "Rechercher bons plans, cadeaux...",
                                ru = "Поиск акций, промокодов..."
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = stringResource(R.string.cd_search),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchQueryChange("") },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.cd_clear_search)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = CoralPrimary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = hPad)
                        .testTag("search_deals_input")
                )
            }

            if (bannerCfg.heroCarouselEnabled) {
                item(key = "interactive_hero_banner") {
                    com.example.ui.components.BannerCarouselHeroCard(
                        bannerConfig = bannerCfg,
                        supportEnabled = supportCfg.enabled,
                        pauseExternal = showSupportDialog,
                        onOpenYaTech = onOpenYaTech,
                        onOpenYaGame = onOpenYaGame,
                        onOpenHumanitarianAid = onOpenHumanitarianAid,
                        onOpenSupport = {
                            supportFocusStudio = false
                            showSupportDialog = true
                        },
                        onOpenStudio = {
                            supportFocusStudio = true
                            showSupportDialog = true
                        },
                        onShowMessage = onShowMessage,
                        modifier = Modifier.padding(horizontal = hPad),
                        language = language
                    )
                }
            }

            item(key = "growth_streak_strip") {
                val remoteCfg by com.example.firebase.RemoteConfigManager.settings.collectAsStateWithLifecycle()
                if (remoteCfg.growthHubEnabled) {
                    com.example.ui.components.DailyStreakStripCard(
                        onOpenYaTechEnergy = onOpenYaTech,
                        onShowMessage = onShowMessage,
                        modifier = Modifier.padding(horizontal = hPad),
                        language = language
                    )
                }
            }

            item(key = "smart_tools_bar") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = hPad),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenSmartSearch)
                            .testTag("open_smart_search_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = stringResource(R.string.cd_smart_search),
                                tint = CoralPrimary,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = PortalText.tr(
                                    language,
                                    uk = "Підбір",
                                    de = "Suche",
                                    en = "Match",
                                    he = "חיפוש",
                                    fr = "Match",
                                    ru = "Подбор"
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenAiAssistant)
                            .testTag("open_ai_assistant_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = stringResource(R.string.cd_ai_assistant),
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = PortalText.tr(
                                    language,
                                    uk = "ІІ-Чат",
                                    de = "KI-Chat",
                                    en = "AI Chat",
                                    he = "צ'אט AI",
                                    fr = "Chat IA",
                                    ru = "ИИ-Чат"
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenCloudAlerts)
                            .testTag("open_cloud_alerts_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadAlertsCount > 0) {
                                        Badge(containerColor = CoralPrimary) {
                                            Text(
                                                text = if (unreadAlertsCount > 9) "9+" else "$unreadAlertsCount",
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = stringResource(R.string.cd_notifications_bell),
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            Text(
                                text = "FCM",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            item(key = "humanitarian_aid_button") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = hPad)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenHumanitarianAid)
                        .testTag("open_humanitarian_aid_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.yadopoboga_logo),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(38.dp)
                        )
                        Text(
                            text = PortalText.tr(
                                language,
                                uk = "Гуманітарна допомога • новини",
                                de = "Humanitäre Hilfe • News",
                                en = "Humanitarian Aid • news",
                                he = "סיוע הומניטרי • חדשות",
                                fr = "Aide humanitaire • actus",
                                ru = "Гуманитарная помощь • новости"
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            maxLines = 1
                        )
                    }
                }
            }

            if (showYaTechButton) {
                item(key = "yatech_home_button") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = hPad)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenYaTech)
                            .testTag("open_yatech_home_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.yatech_logo),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(38.dp)
                            )
                            Text(
                                text = PortalText.tr(
                                    language,
                                    uk = "YaTech • каталог техніки та бренди",
                                    de = "YaTech • Technik-Katalog & Marken",
                                    en = "YaTech • tech catalog & brands",
                                    he = "YaTech • קטלוג טכנולוגיה",
                                    fr = "YaTech • catalogue tech",
                                    ru = "YaTech • каталог техники и бренды"
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            item(key = "yagame_home_button") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFF97316).copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, Color(0xFFEA580C).copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = hPad)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenYaGame)
                        .testTag("open_yagame_home_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.yagame_logo),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(38.dp)
                        )
                        Text(
                            text = com.example.ui.YaGameLocalizedText.homeButtonLabel(language),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                }
            }

            item(key = "categories") {
                val effectiveButtons = categoryButtons.ifEmpty {
                    DealCategory.entries.mapIndexed { idx, cat ->
                        CategoryButtonEntity(
                            categoryKey = cat.name,
                            customLabel = "",
                            emoji = "",
                            sortOrder = idx,
                            isVisible = true,
                            isBuiltIn = true
                        )
                    }
                }
                val panicActive = panicButtonEnabled && isPanicModeActive
                val panicChipLabel = PortalText.tr(
                    language,
                    uk = "🆘 До зарплати 3 дні",
                    de = "🆘 3 Tage bis Gehalt",
                    en = "🆘 3 days to payday",
                    he = "🆘 3 ימים למשכורת",
                    fr = "🆘 J-3 avant paie",
                    ru = "🆘 До зарплаты 3 дня"
                )
                val allIdx = effectiveButtons.indexOfFirst { it.categoryKey == DealCategory.ALL.name }
                val panicInsertIndex = if (allIdx >= 0) allIdx + 1 else 0
                val beforePanic = effectiveButtons.take(panicInsertIndex)
                val afterPanic = effectiveButtons.drop(panicInsertIndex)

                LazyRow(
                    contentPadding = PaddingValues(horizontal = hPad),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(beforePanic, key = { it.categoryKey }) { catButton ->
                        val selected = !panicActive && catButton.categoryKey == selectedCategoryKey
                        FilterChip(
                            selected = selected,
                            onClick = {
                                if (catButton.categoryKey == DealCategory.HUMANITARIAN.name) {
                                    onDisablePanicMode()
                                    onOpenHumanitarianAid()
                                } else {
                                    onCategoryKeySelected(catButton.categoryKey)
                                }
                            },
                            leadingIcon = if (catButton.customIconUri.isNotBlank()) {
                                {
                                    com.example.ui.components.CustomIconOrEmoji(
                                        customIconUri = catButton.customIconUri,
                                        fallbackEmoji = "",
                                        contentDescription = catButton.displayLabel(language),
                                        sizeDp = 18
                                    )
                                }
                            } else {
                                null
                            },
                            label = {
                                Text(
                                    text = catButton.displayLabel(language),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CoralPrimary,
                                selectedLabelColor = Color.White
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier.testTag("category_chip_${catButton.categoryKey}")
                        )
                    }
                    if (panicButtonEnabled) {
                        item(key = "panic_mode_chip") {
                            FilterChip(
                                selected = panicActive,
                                onClick = onTogglePanicMode,
                                label = {
                                    Text(
                                        text = panicChipLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = if (isDarkTheme) {
                                        Color(0xFF4A250B)
                                    } else {
                                        Color(0xFFFFF3E0)
                                    },
                                    labelColor = if (isDarkTheme) {
                                        Color(0xFFFDE68A)
                                    } else {
                                        Color(0xFF9A3412)
                                    },
                                    selectedContainerColor = CoralPrimary,
                                    selectedLabelColor = Color.White
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = panicActive,
                                    borderColor = AmberGold,
                                    selectedBorderColor = CoralPrimary
                                ),
                                modifier = Modifier.testTag("panic_mode_chip")
                            )
                        }
                    }
                    items(afterPanic, key = { it.categoryKey }) { catButton ->
                        val selected = !panicActive && catButton.categoryKey == selectedCategoryKey
                        FilterChip(
                            selected = selected,
                            onClick = {
                                if (catButton.categoryKey == DealCategory.HUMANITARIAN.name) {
                                    onDisablePanicMode()
                                    onOpenHumanitarianAid()
                                } else {
                                    onCategoryKeySelected(catButton.categoryKey)
                                }
                            },
                            leadingIcon = if (catButton.customIconUri.isNotBlank()) {
                                {
                                    com.example.ui.components.CustomIconOrEmoji(
                                        customIconUri = catButton.customIconUri,
                                        fallbackEmoji = "",
                                        contentDescription = catButton.displayLabel(language),
                                        sizeDp = 18
                                    )
                                }
                            } else {
                                null
                            },
                            label = {
                                Text(
                                    text = catButton.displayLabel(language),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CoralPrimary,
                                selectedLabelColor = Color.White
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier.testTag("category_chip_${catButton.categoryKey}")
                        )
                    }
                }
            }

            item(key = "panic_support_banner") {
                AnimatedVisibility(
                    visible = panicButtonEnabled && isPanicModeActive,
                    enter = fadeIn(spring()) + expandVertically(spring()),
                    exit = fadeOut(spring()) + shrinkVertically(spring())
                ) {
                    val panicQuotes = remember(language) {
                        when (language) {
                            PortalLanguage.DE -> listOf(
                                "Durchhalten, Freund — die Nudeln kochen schon!",
                                "Der Waschbär schützt deine Karte: heute nur 0 €.",
                                "Bald gibt es wieder Gehalt, heute gibt es Gratisproben!",
                                "Regel Nr. 1: Nie hungrig einkaufen gehen."
                            )
                            PortalLanguage.EN -> listOf(
                                "Hang in there, friend — the pasta is already boiling!",
                                "Raccoon activated $0 mode: your card is safe today.",
                                "Almost payday — enjoy freebies and giveaways!",
                                "Pro tip: never enter a grocery store hungry."
                            )
                            PortalLanguage.RU -> listOf(
                                "Держись, друг, макароны уже варятся!",
                                "Енот включил режим 0 грн: карта в безопасности.",
                                "Ещё немного — и снова будет шик на кассе!",
                                "Главное — не заходить в магазины голодным."
                            )
                            PortalLanguage.HE -> listOf(
                                "תחזיק מעמד — הפסטה כבר על האש!",
                                "הרקון הפעיל מצב 0 ₪: הכרטיס בטוח היום.",
                                "עוד רגע משכורת — בינתיים לוקחים רק בחינם!"
                            )
                            PortalLanguage.FR -> listOf(
                                "Courage, l'ami — les pâtes sont déjà en train de cuire !",
                                "Le raton laveur protège ta carte : 0 € aujourd'hui.",
                                "La paie arrive bientôt, place aux échantillons gratuits !"
                            )
                            PortalLanguage.UK -> listOf(
                                "Тримайся, друже, макарони вже варяться!",
                                "Єнот увімкнув режим 0 грн: картка в безпеці.",
                                "Ще трохи — і знову буде шик на касі!",
                                "Головне — не заходити в магазини голодним.",
                                "Безкоштовний сир не шукаємо, лише чесні пробники та розіграші!"
                            )
                        }
                    }
                    val activeQuote = panicQuotes[panicQuoteIndex.mod(panicQuotes.size)]
                    val bgBrush = if (isDarkTheme) {
                        Brush.linearGradient(listOf(Color(0xFF431407), Color(0xFF78350F)))
                    } else {
                        Brush.linearGradient(listOf(Color(0xFFFFF7ED), Color(0xFFFEF3C7)))
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.5.dp, AmberGold.copy(alpha = 0.75f)),
                        color = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = hPad)
                            .clip(RoundedCornerShape(18.dp))
                            .background(bgBrush)
                            .testTag("panic_support_banner")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = CoralPrimary
                            ) {
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        uk = "🦝 Режим 0 грн • Паніка вимкнена",
                                        de = "🦝 0-€-Modus • Kein Stress",
                                        en = "🦝 $0 Mode • Calm Down",
                                        he = "🦝 מצב 0 ₪ • בלי לחץ",
                                        fr = "🦝 Mode 0 € • Reste zen",
                                        ru = "🦝 Режим 0 грн • Спокойствие"
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = activeQuote,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                color = if (isDarkTheme) Color(0xFFFFFBEB) else Color(0xFF7C2D12)
                            )
                            Text(
                                text = PortalText.tr(
                                    language,
                                    uk = "Показано лише безкоштовні пробники, акції «НА ШАРУ» та розіграші.",
                                    de = "Nur Gratisproben, kostenlose Deals und Gewinnspiele.",
                                    en = "Showing only free samples, freebies, and giveaways.",
                                    he = "מוצגים רק דוגמיות חינם, מתנות והגרלות.",
                                    fr = "Uniquement les échantillons gratuits et concours.",
                                    ru = "Показаны только бесплатные пробники, акции «НА ШАРУ» и розыгрыши."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isDarkTheme) Color(0xFFFDE68A) else Color(0xFF9A3412)
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = onNextPanicQuote,
                                    modifier = Modifier.testTag("panic_next_quote_button")
                                ) {
                                    Text(
                                        PortalText.tr(
                                            language,
                                            uk = "Ще підтримку",
                                            de = "Mehr Trost",
                                            en = "More support",
                                            he = "עוד עידוד",
                                            fr = "Plus de soutien",
                                            ru = "Ещё поддержку"
                                        )
                                    )
                                }
                                TextButton(
                                    onClick = onDisablePanicMode,
                                    modifier = Modifier.testTag("panic_turn_off_button")
                                ) {
                                    Text(
                                        PortalText.tr(
                                            language,
                                            uk = "Вимкнути",
                                            de = "Beenden",
                                            en = "Turn off",
                                            he = "כבה",
                                            fr = "Désactiver",
                                            ru = "Выключить"
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item(key = "humor_banner") {
                UkrainianHumorBanner(
                    language = language,
                    jokeIndex = jokeIndex,
                    humorAutoRotate = humorAutoRotate,
                    humorIntervalSeconds = humorIntervalSeconds,
                    onNextJoke = onNextJoke,
                    modifier = Modifier.padding(horizontal = hPad)
                )
            }

            item(key = "member_club_invite_card") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = hPad)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenUserCabinet)
                        .testTag("home_user_club_card")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (currentUser != null) {
                                    "🎁 ${currentUser.fullName} • 🪙 ${currentUser.bonusPoints} • 🔥 ${currentUser.checkInStreak}д"
                                } else {
                                    PortalText.tr(
                                        language,
                                        uk = "🎁 Клуб YaHalyava: Бонуси, Розіграші поштою та Свої акції!",
                                        de = "🎁 YaHalyava Club: Punkte, Gewinnspiele & Tipps!",
                                        en = "🎁 YaHalyava Club: Daily Coins, Postal Gifts & Submit Deals!",
                                        he = "🎁 מועדון YaHalyava: מתנות, בונוסים והצעות שלך!",
                                        fr = "🎁 Club YaHalyava : Cadeaux postaux & Bonus !",
                                        ru = "🎁 Клуб YaHalyava: Бонусы, Розыгрыши по почте и Свои акции!"
                                    )
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = if (currentUser != null) {
                                    PortalText.tr(
                                        language,
                                        uk = "Відкрити кабінет: забрати бонус дня, запропонувати шару або взяти участь у розіграші →",
                                        de = "Mitgliederbereich öffnen →",
                                        en = "Open Member Cabinet: daily bonus, giveaways & deal tips →",
                                        he = "פתח אזור אישי: בונוס יומי והגרלות →",
                                        fr = "Ouvrir l'espace membre →",
                                        ru = "Открыть кабинет: забрать бонус дня, предложить акцию или участвовать в розыгрыше →"
                                    )
                                } else {
                                    PortalText.tr(
                                        language,
                                        uk = "Реєстрація по Email або телефону — забирай монети, запрошуй друзів і вигравай призи!",
                                        de = "Mit E-Mail oder Telefon registrieren & Preise gewinnen!",
                                        en = "Sign up via Email or Phone — earn coins, invite friends & win prizes!",
                                        he = "הרשמה באימייל או בטלפון — צברו מטבעות וזכו בפרסים!",
                                        fr = "Inscription par e-mail ou téléphone — gagnez des cadeaux !",
                                        ru = "Регистрация по Email или телефону — копите бонусы, приглашайте друзей и выигрывайте призы!"
                                    )
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item(key = "home_hunter_quiz_card") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = hPad)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenHunterQuiz)
                        .testTag("home_hunter_quiz_card")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = stringResource(R.string.cd_hunter_quiz),
                            tint = CoralPrimary,
                            modifier = Modifier.size(26.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (equippedHunterBadge != null) {
                                    "${equippedHunterBadge.badgeEmoji} ${equippedHunterBadge.germanTitle}"
                                } else {
                                    PortalText.tr(
                                        language,
                                        uk = "🇩🇪 Тест мисливця за шарою: хто ти?",
                                        de = "🇩🇪 Schnäppchen-Typ Test: Wer bist du?",
                                        en = "🇩🇪 Halyava Hunter Personality Quiz",
                                        he = "🇩🇪 חידון צייד ההנחות: מי אתה?",
                                        fr = "🇩🇪 Quiz Chasseur de Promos Allemand",
                                        ru = "🇩🇪 Тест охотника за халявой: кто ты?"
                                    )
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = CoralPrimary
                            )
                            Text(
                                text = if (equippedHunterBadge != null) {
                                    "„${equippedHunterBadge.germanMotto}“ • " + PortalText.tr(
                                        language,
                                        uk = "Змінити значок →",
                                        de = "Abzeichen wechseln →",
                                        en = "Switch or collect all 5 →",
                                        he = "החלף תג →",
                                        fr = "Changer de badge →",
                                        ru = "Сменить значок →"
                                    )
                                } else {
                                    PortalText.tr(
                                        language,
                                        uk = "Отримай жартівливий німецький титул і значок у Firestore!",
                                        de = "Hol dir deinen witzigen deutschen Spar-Titel & Badge!",
                                        en = "Unlock playful German discount-hunter titles & badges!",
                                        he = "פתחו תארים ותגים גרמניים מצחיקים ב-Firestore!",
                                        fr = "Débloque ton titre allemand humoristique et tes badges !",
                                        ru = "Получи шуточный немецкий титул и значок в Firestore!"
                                    )
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item(key = "order_your_ad_promo") {
                com.example.ui.components.OrderYourAdPromoBanner(
                    language = language,
                    onOpenPricing = onOpenAdPricing,
                    onOpenAdvertiserCabinet = onOpenAdvertiserCabinet,
                    modifier = Modifier.padding(horizontal = hPad)
                )
            }

            if (supportCfg.enabled && supportCfg.feedCardEnabled && !supportFeedCardDismissed) {
                item(key = "support_feed_card") {
                    com.example.ui.components.SupportProjectFeedCard(
                        config = supportCfg,
                        onOpenSupport = {
                            supportFocusStudio = false
                            showSupportDialog = true
                        },
                        onDismiss = { supportFeedCardDismissed = true },
                        onShowMessage = onShowMessage,
                        modifier = Modifier.padding(horizontal = hPad)
                    )
                }
            }

            if (headerAds.isNotEmpty()) {
                items(headerAds, key = { "header_ad_${it.id}" }) { ad ->
                    AdPlacementBlock(
                        ad = ad,
                        language = language,
                        onAdClicked = onAdClick,
                        modifier = Modifier.padding(horizontal = hPad)
                    )
                }
            }

            if (!(panicButtonEnabled && isPanicModeActive) && searchQuery.isBlank() && selectedCategoryKey == DealCategory.ALL.name && featuredDeals.isNotEmpty()) {
                item(key = "featured_section_title") {
                    Text(
                        text = PortalText.tr(
                            language,
                            uk = "Гаряча шара дня 🔥",
                            de = "Top-Empfehlungen",
                            en = "Hot Picks Today",
                            he = "המבצעים החמים היום",
                            fr = "Sélection du jour",
                            ru = "Главные акции"
                        ),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(horizontal = hPad)
                    )
                }
                item(key = "featured_carousel") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = hPad),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(featuredDeals, key = { "hero_${it.id}" }) { deal ->
                            HeroSpotlightCard(
                                deal = deal,
                                language = language,
                                onClick = { onDealClick(deal) },
                                modifier = Modifier.width(310.dp)
                            )
                        }
                    }
                }
            }

            item(key = "feed_title") {
                val activeCategoryTitle = categoryButtons
                    .firstOrNull { it.categoryKey == selectedCategoryKey }
                    ?.displayLabel(language)
                    ?: DealCategory.fromName(selectedCategoryKey).label(language)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = hPad),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (panicButtonEnabled && isPanicModeActive) {
                            PortalText.tr(
                                language,
                                uk = "🆘 До зарплати 3 дні — лише за 0 грн",
                                de = "🆘 3 Tage bis Gehalt — nur 0 €",
                                en = "🆘 3 days to payday — $0 only",
                                he = "🆘 3 ימים למשכורת — רק 0 ₪",
                                fr = "🆘 J-3 avant paie — 0 € uniquement",
                                ru = "🆘 До зарплаты 3 дня — только 0 грн"
                            )
                        } else if (selectedCategoryKey == DealCategory.ALL.name &&
                            categoryButtons.firstOrNull { it.categoryKey == DealCategory.ALL.name }?.customLabel.isNullOrBlank()
                        ) {
                            PortalText.tr(
                                language,
                                uk = "Свіжі пропозиції та халява",
                                de = "Aktuelle Aktionen & Gratis-Deals",
                                en = "Latest Deals & Freebies",
                                he = "מבצעים ומתנות אחרונות",
                                fr = "Derniers bons plans & cadeaux",
                                ru = "Свежие акции и халява"
                            )
                        } else {
                            activeCategoryTitle
                        },
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f)
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (adaptive.formFactor != DeviceFormFactor.PHONE) {
                            DeviceFormFactorBadge(
                                metrics = adaptive,
                                language = language
                            )
                        }
                        Text(
                            text = "${deals.size}",
                            style = MaterialTheme.typography.labelLarge,
                            color = CoralPrimary
                        )
                    }
                }
            }

            if (deals.isEmpty()) {
                item(key = "empty_deals") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = hPad),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalOffer,
                                contentDescription = null,
                                tint = CoralPrimary,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = PortalText.tr(
                                    language,
                                    uk = "Упс! Всю шару вже розібрали (або фільтр занадто строгий)",
                                    de = "Keine passenden Aktionen gefunden",
                                    en = "No matching deals found",
                                    he = "לא נמצאו מבצעים מתאימים",
                                    fr = "Aucune offre correspondante",
                                    ru = "Подходящих акций пока нет"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = PortalText.tr(
                                    language,
                                    uk = "Змініть пошук або додайте новий матеріал через адмін-панель.",
                                    de = "Suchbegriff ändern oder neue Materialien im Admin-Bereich hinzufügen.",
                                    en = "Try another query or publish new deals in the Admin Panel.",
                                    he = "שנה חיפוש או הוסף מבצעים חדשים בפאנל הניהול.",
                                    fr = "Modifiez la recherche ou ajoutez des offres dans l'admin.",
                                    ru = "Измените фильтр или добавьте новые материалы через админ-панель."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            if (panicButtonEnabled && isPanicModeActive) {
                                Spacer(modifier = Modifier.height(12.dp))
                                OutlinedButton(
                                    onClick = {
                                        onDisablePanicMode()
                                        onSearchQueryChange("")
                                    },
                                    modifier = Modifier.testTag("panic_empty_reset_button")
                                ) {
                                    Text(
                                        PortalText.tr(
                                            language,
                                            uk = "Показати всі акції",
                                            de = "Alle Deals zeigen",
                                            en = "Show all deals",
                                            he = "הצג הכל",
                                            fr = "Voir toutes les offres",
                                            ru = "Показать все акции"
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                val rowAdMap = FeedAdScheduler.buildRowAdMap(
                    rowSizes = dealRows.map { it.size },
                    ownAdsCount = feedAds.size,
                    config = adFeedConfig
                )
                val hasInFeedGoogleAd = rowAdMap.values.any {
                    it is ScheduledFeedAd.GoogleBanner || it is ScheduledFeedAd.GoogleNative
                }
                val safeFeedBannerRow = if (bannerCfg.feedCarouselEnabled) {
                    com.example.firebase.BannerCarouselRepository.pickSafeFeedRowIndex(
                        rowCount = dealRows.size,
                        adRowIndices = rowAdMap.keys,
                        desiredAfterCard = bannerCfg.feedAfterCard,
                        feedColumns = adaptive.feedColumns,
                        adGuardEnabled = bannerCfg.adGuardEnabled
                    )
                } else -1

                itemsIndexed(dealRows, key = { _, row -> "deal_row_${row.first().id}" }) { rowIndex, rowDeals ->
                    Column(
                        modifier = Modifier.padding(horizontal = hPad),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            rowDeals.forEach { deal ->
                                DealFeedCard(
                                    deal = deal,
                                    language = language,
                                    onCardClick = { onDealClick(deal) },
                                    onBookmarkClick = { onBookmarkClick(deal) },
                                    onCopyPromoCode = { code ->
                                        clipboard.setText(AnnotatedString(code))
                                        onShowMessage(
                                            PortalText.tr(
                                                language,
                                                uk = "Промокод скопійовано: $code",
                                                de = "Code kopiert: $code",
                                                en = "Code copied: $code",
                                                he = "הקוד הועתק: $code",
                                                fr = "Code copié : $code",
                                                ru = "Промокод скопирован: $code"
                                            )
                                        )
                                    },
                                    onShareClick = {
                                        val loc = deal.localized(language)
                                        shareToSocialTarget(
                                            context = context,
                                            clipboard = clipboard,
                                            target = SocialShareTarget.SYSTEM_CHOOSER,
                                            title = loc.title,
                                            summary = loc.summary,
                                            url = if (deal.isLinkApproved) deal.targetUrl else "",
                                            promoCode = deal.promoCode,
                                            language = language,
                                            onShowMessage = onShowMessage
                                        )
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(adaptive.feedColumns - rowDeals.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }

                        when (val slot = rowAdMap[rowIndex]) {
                            is ScheduledFeedAd.OwnAd -> {
                                if (feedAds.isNotEmpty()) {
                                    AdPlacementBlock(
                                        ad = feedAds[slot.adIndex % feedAds.size],
                                        language = language,
                                        onAdClicked = onAdClick
                                    )
                                }
                            }
                            is ScheduledFeedAd.GoogleBanner -> {
                                AdMobBannerCard(
                                    language = language,
                                    compact = true,
                                    enabled = adFeedConfig.googleAdsEnabled,
                                    testTagSuffix = "feed_${slot.googleIndex}",
                                    modifier = Modifier.padding(vertical = 2.dp)
                                )
                            }
                            is ScheduledFeedAd.GoogleNative -> {
                                AdMobNativeCard(
                                    language = language,
                                    releaseNativeUnitId = adFeedConfig.androidNativeUnitId,
                                    enabled = adFeedConfig.googleAdsEnabled,
                                    testTagSuffix = "feed_${slot.googleIndex}",
                                    modifier = Modifier.padding(vertical = 2.dp)
                                )
                            }
                            null -> Unit
                        }

                        if (rowIndex == safeFeedBannerRow) {
                            com.example.ui.components.BannerCarouselFeedCard(
                                bannerConfig = bannerCfg,
                                supportEnabled = supportCfg.enabled,
                                pauseExternal = showSupportDialog,
                                onOpenYaTech = onOpenYaTech,
                                onOpenYaGame = onOpenYaGame,
                                onOpenHumanitarianAid = onOpenHumanitarianAid,
                                onOpenSupport = {
                                    supportFocusStudio = false
                                    showSupportDialog = true
                                },
                                onOpenStudio = {
                                    supportFocusStudio = true
                                    showSupportDialog = true
                                },
                                onShowMessage = onShowMessage,
                                modifier = Modifier.padding(vertical = 4.dp),
                                language = language
                            )
                        }
                    }
                }

                if (!hasInFeedGoogleAd && adFeedConfig.googleAdsEnabled) {
                    item(key = "home_admob_banner") {
                        AdMobBannerCard(
                            language = language,
                            compact = true,
                            enabled = true,
                            testTagSuffix = "home_bottom",
                            modifier = Modifier.padding(horizontal = hPad)
                        )
                    }
                }
            }

            if (dealRows.isEmpty() && adFeedConfig.googleAdsEnabled) {
                item(key = "home_admob_banner_empty") {
                    AdMobBannerCard(
                        language = language,
                        compact = true,
                        enabled = true,
                        testTagSuffix = "home_empty",
                        modifier = Modifier.padding(horizontal = hPad)
                    )
                }
            }

            if (socialChannels.isNotEmpty()) {
                item(key = "home_messengers_and_reach") {
                    MessengersAndReachCard(
                        socialChannels = socialChannels,
                        language = language,
                        onShowMessage = onShowMessage,
                        modifier = Modifier.padding(horizontal = hPad)
                    )
                }
            }

            item(key = "home_share_find_cta") {
                val shareBg = if (isDarkTheme) {
                    Brush.linearGradient(listOf(Color(0xFF3E1C0E), Color(0xFF0A2E25)))
                } else {
                    Brush.linearGradient(listOf(Color(0xFFFFF7ED), Color(0xFFECFDF5)))
                }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.5.dp, CoralPrimary.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = hPad)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(18.dp))
                        .background(shareBg)
                        .clickable(onClick = onOpenShareFind)
                        .testTag("home_share_find_card")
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
                            Text(
                                text = PortalText.tr(
                                    language,
                                    uk = "🎁 Поділися знахідкою!",
                                    de = "🎁 Teile deinen Fund!",
                                    en = "🎁 Share Your Find!",
                                    he = "🎁 שתף מציאה!",
                                    fr = "🎁 Partage ta trouvaille !",
                                    ru = "🎁 Поделись находкой!"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = AmberGold.copy(alpha = if (isDarkTheme) 0.24f else 0.22f),
                                border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = if (!weeklyHunterName.isNullOrBlank()) {
                                        "🏆 $weeklyHunterName ($weeklyHunterCount)"
                                    } else {
                                        PortalText.tr(
                                            language,
                                            uk = "✨ Будь першим!",
                                            de = "✨ Sei Erster!",
                                            en = "✨ Be first!",
                                            he = "✨ היה הראשון!",
                                            fr = "✨ Sois premier !",
                                            ru = "✨ Будь первым!"
                                        )
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDarkTheme) Color(0xFFFDE68A) else Color(0xFF9A3412),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text(
                            text = PortalText.tr(
                                language,
                                uk = "Знайшли халяву, пробник чи промокод? Після перевірки адміном отримаєте +50🪙 і шанс стати «Мисливцем тижня»!",
                                de = "Gratisprobe oder Gutschein gefunden? Nach Prüfung gibt es +50🪙 und das „Jäger der Woche“-Badge!",
                                en = "Spotted a freebie or promo code? After review you earn +50🪙 and a shot at Hunter of the Week!",
                                he = "מצאתם מתנה או קופון? אחרי אישור תקבלו +50🪙!",
                                fr = "Bon plan repéré ? Après validation, gagne +50🪙 !",
                                ru = "Нашли халяву, пробник или промокод? После проверки админом получите +50🪙 и значок «Охотник недели»!"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = onOpenShareFind,
                            modifier = Modifier.testTag("home_share_find_button")
                        ) {
                            Text(
                                PortalText.tr(
                                    language,
                                    uk = "Поділитися →",
                                    de = "Teilen →",
                                    en = "Share →",
                                    he = "שתף →",
                                    fr = "Partager →",
                                    ru = "Поделиться →"
                                )
                            )
                        }
                    }
                }
            }

            item(key = "home_feedback_cta") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = hPad)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenFeedback)
                        .testTag("home_open_feedback_card")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Feedback,
                            contentDescription = stringResource(R.string.cd_feedback),
                            tint = CoralPrimary
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = PortalText.tr(
                                    language,
                                    uk = "Знайшли помилку чи маєте ідею?",
                                    de = "Fehler gefunden oder Idee?",
                                    en = "Found a Bug or Have an Idea?",
                                    he = "מצאתם תקלה או יש לכם רעיון?",
                                    fr = "Un bug ou une suggestion ?",
                                    ru = "Нашли ошибку или есть идея?"
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = PortalText.tr(
                                    language,
                                    uk = "Надішліть відгук розробнику та адміністратору",
                                    de = "Feedback direkt an unser Team senden",
                                    en = "Submit feedback directly for admin review",
                                    he = "שלחו משוב ישיר לבדיקת הצוות",
                                    fr = "Envoyez votre retour à l'équipe admin",
                                    ru = "Отправьте отзыв на рассмотрение администратору"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item(key = "yarovoy_footer") {
                YarovoyStudioFooter(language = language)
            }
        }
    }

    if (showSupportDialog) {
        com.example.ui.components.SupportProjectDialog(
            config = supportCfg,
            focusStudio = supportFocusStudio,
            onDismiss = { showSupportDialog = false },
            onOpenFeedback = onOpenFeedback,
            onShowMessage = onShowMessage
        )
    }
}

@Composable
fun PortalTopBar(
    language: PortalLanguage,
    isDarkTheme: Boolean,
    onSelectLanguage: (PortalLanguage) -> Unit,
    onToggleTheme: () -> Unit,
    onOpenAdmin: () -> Unit,
    onOpenUserCabinet: () -> Unit = {},
    isUserLoggedIn: Boolean = false,
    modifier: Modifier = Modifier
) {
    var langMenuExpanded by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val isCompactPhone = maxWidth < 430.dp

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            YaHalyavaLogo(
                language = language,
                compact = isCompactPhone,
                showKicker = !isCompactPhone,
                showTagline = !isCompactPhone,
                modifier = Modifier
                    .weight(1f, fill = false)
                    .padding(end = 4.dp)
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(if (isCompactPhone) 2.dp else 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isUserLoggedIn) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (isUserLoggedIn) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenUserCabinet)
                        .testTag("open_user_cabinet_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = PortalText.tr(
                            language,
                            uk = "Кабінет користувача",
                            de = "Mitgliederbereich",
                            en = "Member Cabinet",
                            he = "אזור אישי",
                            fr = "Espace Membre",
                            ru = "Кабинет пользователя"
                        ),
                        tint = if (isUserLoggedIn) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(if (isCompactPhone) 8.dp else 10.dp).size(19.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onToggleTheme)
                        .testTag("theme_toggle_button")
                ) {
                    Icon(
                        imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = PortalText.tr(
                            language,
                            uk = "Змінити тему",
                            de = "Design wechseln",
                            en = "Switch theme",
                            he = "החלף ערכת נושא",
                            fr = "Changer de thème",
                            ru = "Сменить тему"
                        ),
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(if (isCompactPhone) 8.dp else 10.dp).size(19.dp)
                    )
                }

                Box {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { langMenuExpanded = true }
                            .testTag("language_toggle_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                start = if (isCompactPhone) 7.dp else 10.dp,
                                end = if (isCompactPhone) 3.dp else 6.dp,
                                top = if (isCompactPhone) 8.dp else 9.dp,
                                bottom = if (isCompactPhone) 8.dp else 9.dp
                            ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isCompactPhone) language.shortLabel else "${language.flag} ${language.shortLabel}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            Icon(
                                imageVector = Icons.Rounded.ArrowDropDown,
                                contentDescription = stringResource(R.string.cd_language_switch),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = langMenuExpanded,
                        onDismissRequest = { langMenuExpanded = false }
                    ) {
                        PortalLanguage.entries.forEach { langOption ->
                            DropdownMenuItem(
                                text = {
                                    Text("${langOption.flag}  ${langOption.nativeName}")
                                },
                                trailingIcon = {
                                    if (langOption == language) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = CoralPrimary
                                        )
                                    }
                                },
                                onClick = {
                                    langMenuExpanded = false
                                    onSelectLanguage(langOption)
                                }
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenAdmin)
                        .testTag("open_admin_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = if (isCompactPhone) 8.dp else 10.dp, vertical = if (isCompactPhone) 8.dp else 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AdminPanelSettings,
                            contentDescription = stringResource(R.string.cd_admin_panel),
                            tint = CoralPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }
}
