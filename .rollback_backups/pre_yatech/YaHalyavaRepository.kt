package com.example.data.local

import com.example.data.model.AccountAccessStatus
import com.example.data.model.AccountModerationHelper
import com.example.data.model.AdDurationUnit
import com.example.data.model.AdOrderEntity
import com.example.data.model.AdOrderStatus
import com.example.data.model.AdPlacementEntity
import com.example.data.model.AdPricingPlanEntity
import com.example.data.model.AdType
import com.example.data.model.AdvertiserEntity
import com.example.data.model.AuthProviderType
import com.example.data.model.CategoryButtonEntity
import com.example.data.model.DealBadge
import com.example.data.model.DealCategory
import com.example.data.model.DealEntity
import com.example.data.model.GiveawayEntity
import com.example.data.model.GiveawayEntryEntity
import com.example.data.model.HolidayEntity
import com.example.data.model.LocalFeedbackEntity
import com.example.data.model.MenuActionType
import com.example.data.model.MenuIconKey
import com.example.data.model.MenuItemEntity
import com.example.data.model.PortalLanguage
import com.example.data.model.SocialChannelEntity
import com.example.data.model.SubmissionStatus
import com.example.data.model.UserAccountEntity
import com.example.data.model.UserSubmissionEntity
import com.example.firebase.CloudBookmarkEntry
import com.example.firebase.CloudBookmarksRepository
import com.example.firebase.FeedbackCategory
import com.example.firebase.FeedbackRepository
import com.example.firebase.FeedbackStatus
import com.example.firebase.FeedbackType
import com.example.firebase.PortalCloudContentRepository
import com.example.firebase.PortalContentItem
import com.example.firebase.PortalContentType
import java.security.SecureRandom
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class YaHalyavaRepository(
    private val dealDao: DealDao,
    private val adPlacementDao: AdPlacementDao,
    private val menuDao: MenuDao,
    private val advertisingDao: AdvertisingDao,
    private val socialChannelDao: SocialChannelDao,
    private val userCommunityDao: UserCommunityDao,
    private val holidayDao: HolidayDao
) {
    companion object {
        private const val RECOVERY_TTL_MS = 15 * 60 * 1000L
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        private const val MILLIS_PER_DAY = 24L * 60L * 60L * 1000L

        fun normalizePhone(raw: String): String {
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) return ""
            val hasPlus = trimmed.startsWith("+")
            val digits = trimmed.filter { it.isDigit() }
            if (digits.length < 9 || digits.length > 15) return ""
            return if (hasPlus) "+$digits" else digits
        }
    }

    val allDeals: Flow<List<DealEntity>> = dealDao.getAllDeals()
    val publishedDeals: Flow<List<DealEntity>> = dealDao.getPublishedDeals()
    val bookmarkedDeals: Flow<List<DealEntity>> = dealDao.getBookmarkedDeals()

    val allAds: Flow<List<AdPlacementEntity>> = adPlacementDao.getAllAds()
    val activeAds: Flow<List<AdPlacementEntity>> = adPlacementDao.getActiveAds()

    val allMenuItems: Flow<List<MenuItemEntity>> = menuDao.getAllMenuItems()
    val visibleMenuItems: Flow<List<MenuItemEntity>> = menuDao.getVisibleMenuItems()

    val allCategoryButtons: Flow<List<CategoryButtonEntity>> = menuDao.getAllCategoryButtons()
    val visibleCategoryButtons: Flow<List<CategoryButtonEntity>> = menuDao.getVisibleCategoryButtons()

    val allPricingPlans: Flow<List<AdPricingPlanEntity>> = advertisingDao.getAllPricingPlans()
    val activePricingPlans: Flow<List<AdPricingPlanEntity>> = advertisingDao.getActivePricingPlans()
    val allAdvertisers: Flow<List<AdvertiserEntity>> = advertisingDao.getAllAdvertisers()
    val allAdOrders: Flow<List<AdOrderEntity>> = advertisingDao.getAllOrders()

    val allSocialChannels: Flow<List<SocialChannelEntity>> = socialChannelDao.getAllChannels()
    val visibleSocialChannels: Flow<List<SocialChannelEntity>> = socialChannelDao.getVisibleChannels()

    val allUsers: Flow<List<UserAccountEntity>> = userCommunityDao.getAllUsers()
    val allUserSubmissions: Flow<List<UserSubmissionEntity>> = userCommunityDao.getAllSubmissions()
    val allLocalFeedback: Flow<List<LocalFeedbackEntity>> = userCommunityDao.getAllLocalFeedback()
    val allGiveaways: Flow<List<GiveawayEntity>> = userCommunityDao.getAllGiveaways()
    val activeGiveaways: Flow<List<GiveawayEntity>> = userCommunityDao.getActiveGiveaways()
    val allGiveawayEntries: Flow<List<GiveawayEntryEntity>> = userCommunityDao.getAllEntries()
    val allHolidays: Flow<List<HolidayEntity>> = holidayDao.getAllHolidays()

    fun observeDeal(id: Long): Flow<DealEntity?> = dealDao.observeDealById(id)

    fun observeMenuItem(id: Long): Flow<MenuItemEntity?> = menuDao.observeMenuItemById(id)

    fun observeAdvertiser(id: Long): Flow<AdvertiserEntity?> = advertisingDao.observeAdvertiserById(id)

    fun observeOrdersForAdvertiser(advertiserId: Long): Flow<List<AdOrderEntity>> =
        advertisingDao.getOrdersForAdvertiser(advertiserId)

    fun observeUser(id: Long): Flow<UserAccountEntity?> = userCommunityDao.observeUserById(id)

    fun observeSubmissionsForUser(userId: Long): Flow<List<UserSubmissionEntity>> =
        userCommunityDao.getSubmissionsForUser(userId)

    fun observeLocalFeedbackForUser(userId: Long): Flow<List<LocalFeedbackEntity>> =
        userCommunityDao.getLocalFeedbackForUser(userId)

    suspend fun ensureSeeded() {
        if (dealDao.getCount() == 0) {
            dealDao.insertAll(SeedDataProvider.initialDeals())
        }
        if (adPlacementDao.getCount() == 0) {
            adPlacementDao.insertAll(SeedDataProvider.initialAds())
        }
        if (menuDao.getCategoryButtonCount() == 0) {
            menuDao.insertCategoryButtons(SeedDataProvider.initialCategoryButtons())
        } else {
            val existingButtons = menuDao.getAllCategoryButtons().first()
            if (existingButtons.none { it.categoryKey == DealCategory.HUMANITARIAN.name }) {
                menuDao.insertCategoryButton(
                    CategoryButtonEntity(
                        categoryKey = DealCategory.HUMANITARIAN.name,
                        customLabel = "",
                        emoji = "🤝",
                        filterKeyword = "",
                        sortOrder = (existingButtons.maxOfOrNull { it.sortOrder } ?: 4) + 1,
                        isVisible = true,
                        isBuiltIn = true
                    )
                )
            }
        }
        if (menuDao.getMenuCount() == 0) {
            SeedDataProvider.initialMenusWithSubmenus().forEach { (parent, children) ->
                val parentId = menuDao.insertMenuItem(parent)
                if (children.isNotEmpty()) {
                    menuDao.insertMenuItems(children.map { it.copy(parentId = parentId) })
                }
            }
        }
        if (advertisingDao.getPricingPlanCount() == 0) {
            advertisingDao.insertPricingPlans(SeedDataProvider.initialAdPricingPlans())
        }
        if (socialChannelDao.getCount() == 0) {
            socialChannelDao.insertAll(SeedDataProvider.initialSocialChannels())
        }
        if (userCommunityDao.getGiveawayCount() == 0) {
            userCommunityDao.insertGiveaways(SeedDataProvider.initialGiveaways())
        }
        if (holidayDao.getCount() == 0) {
            holidayDao.insertAll(SeedDataProvider.initialHolidays())
        }
    }

    suspend fun syncFromYarPrintSite(language: PortalLanguage) {
        val (syncedDeal, syncedAd) = YarPrintSiteSync.fetchSiteHighlights(language)
        val existingDeals = dealDao.getAllDeals().first()
        val existingYarPrintDeal = existingDeals.firstOrNull {
            it.targetUrl.contains("yarprint.pp.ua", ignoreCase = true)
        }
        if (existingYarPrintDeal == null) {
            dealDao.insertDeal(syncedDeal)
        } else {
            dealDao.updateDeal(
                existingYarPrintDeal.copy(
                    targetUrl = YarPrintSiteSync.localizedSiteUrl(language)
                )
            )
        }

        val existingAds = adPlacementDao.getAllAds().first()
        val existingYarPrintAd = existingAds.firstOrNull {
            it.targetUrl.contains("yarprint.pp.ua", ignoreCase = true)
        }
        if (existingYarPrintAd == null) {
            adPlacementDao.insertAd(syncedAd)
        } else {
            adPlacementDao.updateAd(
                existingYarPrintAd.copy(
                    targetUrl = YarPrintSiteSync.localizedSiteUrl(language)
                )
            )
        }
    }

    data class PromoterMergeStats(
        val insertedCount: Int,
        val updatedCount: Int,
        val sourceUsed: String,
        val error: String? = null
    ) {
        val totalSynced: Int get() = insertedCount + updatedCount
    }

    suspend fun syncFromPromoterInUa(
        protectedSyncKeys: Set<String> = emptySet()
    ): PromoterMergeStats {
        val result = PromoterInUaSync.fetchBrandedDeals()
        if (result.deals.isEmpty()) {
            return PromoterMergeStats(
                insertedCount = 0,
                updatedCount = 0,
                sourceUsed = result.sourceUsed,
                error = result.error
            )
        }
        var inserted = 0
        var updated = 0
        val now = System.currentTimeMillis()
        val existingAllDeals = dealDao.getAllDeals().first()
        val replacedSourceUrls = existingAllDeals
            .map { it.previousTargetUrl.trim().trimEnd('/').lowercase() }
            .filter { it.isNotEmpty() }
            .toSet()
        result.deals.forEachIndexed { idx, incoming ->
            if (incoming.syncKey.isBlank()) return@forEachIndexed
            val incomingNormUrl = incoming.targetUrl.trim().trimEnd('/').lowercase()
            val existing = dealDao.findDealBySyncKey(incoming.syncKey)
            if (existing == null) {
                if (incomingNormUrl.isNotEmpty() && incomingNormUrl in replacedSourceUrls) {
                    return@forEachIndexed
                }
                dealDao.insertDeal(incoming.copy(createdAt = now - (idx * 1_000L)))
                inserted++
            } else if (existing.syncKey !in protectedSyncKeys) {
                dealDao.updateDeal(
                    incoming.copy(
                        id = existing.id,
                        isBookmarked = existing.isBookmarked,
                        isFeatured = existing.isFeatured,
                        viewsCount = existing.viewsCount,
                        createdAt = existing.createdAt,
                        previousTargetUrl = existing.previousTargetUrl,
                        isLinkApproved = existing.isLinkApproved
                    )
                )
                updated++
            }
        }
        return PromoterMergeStats(
            insertedCount = inserted,
            updatedCount = updated,
            sourceUsed = result.sourceUsed,
            error = null
        )
    }

    suspend fun syncHumanitarianAidNews(
        protectedSyncKeys: Set<String> = emptySet()
    ): PromoterMergeStats {
        val existingAllDeals = dealDao.getAllDeals().first()
        val existingKeys = existingAllDeals.mapNotNull { it.syncKey.takeIf { k -> k.isNotBlank() } }.toSet()
        val result = HumanitarianAidSync.fetchHumanitarianNews(existingSyncKeys = existingKeys)
        if (result.deals.isEmpty()) {
            return PromoterMergeStats(
                insertedCount = 0,
                updatedCount = 0,
                sourceUsed = result.sourceUsed,
                error = result.error
            )
        }
        var inserted = 0
        var updated = 0
        val replacedSourceUrls = existingAllDeals
            .map { it.previousTargetUrl.trim().trimEnd('/').lowercase() }
            .filter { it.isNotEmpty() }
            .toSet()

        result.deals.forEach { incoming ->
            if (incoming.syncKey.isBlank()) return@forEach
            val incomingNormUrl = incoming.targetUrl.trim().trimEnd('/').lowercase()
            val existing = dealDao.findDealBySyncKey(incoming.syncKey)
            if (existing == null) {
                if (incomingNormUrl.isNotEmpty() && incomingNormUrl in replacedSourceUrls) {
                    return@forEach
                }
                dealDao.insertDeal(incoming)
                inserted++
            } else if (existing.syncKey !in protectedSyncKeys) {
                dealDao.updateDeal(
                    incoming.copy(
                        id = existing.id,
                        isBookmarked = existing.isBookmarked,
                        isFeatured = existing.isFeatured,
                        viewsCount = existing.viewsCount,
                        isPublished = existing.isPublished,
                        createdAt = existing.createdAt,
                        previousTargetUrl = existing.previousTargetUrl,
                        isLinkApproved = existing.isLinkApproved
                    )
                )
                updated++
            }
        }
        return PromoterMergeStats(
            insertedCount = inserted,
            updatedCount = updated,
            sourceUsed = result.sourceUsed,
            error = null
        )
    }

    data class GitHubMergeStats(
        val dealsUpserted: Int,
        val adsUpserted: Int,
        val giveawaysUpserted: Int,
        val menuItemsUpserted: Int = 0
    )

    suspend fun syncFromGitHubFeed(
        payload: GitHubFeedPayload,
        protectedLocalKeys: Set<String> = emptySet()
    ): GitHubMergeStats {
        var dealsCount = 0
        payload.deals.forEach { incoming ->
            if (incoming.syncKey.isBlank()) return@forEach
            val existing = dealDao.findDealBySyncKey(incoming.syncKey)
            if (existing == null) {
                dealDao.insertDeal(incoming)
                dealsCount++
            } else if (existing.syncKey !in protectedLocalKeys) {
                dealDao.updateDeal(
                    incoming.copy(
                        id = existing.id,
                        isBookmarked = existing.isBookmarked,
                        viewsCount = existing.viewsCount,
                        createdAt = existing.createdAt
                    )
                )
                dealsCount++
            }
        }

        var adsCount = 0
        payload.ads.forEach { incoming ->
            if (incoming.syncKey.isBlank()) return@forEach
            val existing = adPlacementDao.findAdBySyncKey(incoming.syncKey)
            if (existing == null) {
                adPlacementDao.insertAd(incoming)
            } else {
                adPlacementDao.updateAd(
                    incoming.copy(
                        id = existing.id,
                        clicksCount = existing.clicksCount,
                        createdAt = existing.createdAt
                    )
                )
            }
            adsCount++
        }

        var giveawaysCount = 0
        payload.giveaways.forEach { incoming ->
            if (incoming.syncKey.isBlank()) return@forEach
            val existing = userCommunityDao.findGiveawayBySyncKey(incoming.syncKey)
            if (existing == null) {
                userCommunityDao.insertGiveaway(incoming)
            } else {
                userCommunityDao.updateGiveaway(
                    incoming.copy(
                        id = existing.id,
                        winnerUserId = existing.winnerUserId,
                        winnerName = existing.winnerName,
                        winnerContactSummary = existing.winnerContactSummary,
                        createdAt = existing.createdAt
                    )
                )
            }
            giveawaysCount++
        }

        var menuCount = 0
        payload.menuItems.forEach { incoming ->
            if (incoming.syncKey.isBlank()) return@forEach
            val existing = menuDao.findMenuItemBySyncKey(incoming.syncKey)
            if (existing == null) {
                menuDao.insertMenuItem(incoming)
            } else {
                menuDao.updateMenuItem(
                    incoming.copy(
                        id = existing.id,
                        parentId = existing.parentId
                    )
                )
            }
            menuCount++
        }

        return GitHubMergeStats(
            dealsUpserted = dealsCount,
            adsUpserted = adsCount,
            giveawaysUpserted = giveawaysCount,
            menuItemsUpserted = menuCount
        )
    }

    data class CloudContentSyncStats(
        val dealsSynced: Int,
        val adsSynced: Int,
        val giveawaysSynced: Int,
        val menuItemsSynced: Int,
        val unpublishedCount: Int
    ) {
        val totalSynced: Int
            get() = dealsSynced + adsSynced + giveawaysSynced + menuItemsSynced
    }

    suspend fun assignCloudSyncKeysIfNeeded(
        deals: List<DealEntity>,
        ads: List<AdPlacementEntity>,
        giveaways: List<GiveawayEntity>,
        menuItems: List<MenuItemEntity>
    ) {
        deals.forEach { deal ->
            if (deal.syncKey.isBlank() && deal.id > 0L) {
                val key = PortalCloudContentRepository.sanitizeSyncKey(
                    raw = "",
                    fallback = "cloud_deal_${deal.id}"
                )
                dealDao.updateDeal(deal.copy(syncKey = key))
            }
        }
        ads.forEach { ad ->
            if (ad.syncKey.isBlank() && ad.id > 0L) {
                val key = PortalCloudContentRepository.sanitizeSyncKey(
                    raw = "",
                    fallback = "cloud_ad_${ad.id}"
                )
                adPlacementDao.updateAd(ad.copy(syncKey = key))
            }
        }
        giveaways.forEach { gw ->
            if (gw.syncKey.isBlank() && gw.id > 0L) {
                val key = PortalCloudContentRepository.sanitizeSyncKey(
                    raw = "",
                    fallback = "cloud_gw_${gw.id}"
                )
                userCommunityDao.updateGiveaway(gw.copy(syncKey = key))
            }
        }
        menuItems.forEach { menu ->
            if (menu.syncKey.isBlank() && menu.id > 0L &&
                (menu.hasRichContent() ||
                    menu.actionType == MenuActionType.EXTERNAL_URL.name ||
                    menu.actionType == MenuActionType.INFO_PAGE.name)
            ) {
                val key = PortalCloudContentRepository.sanitizeSyncKey(
                    raw = "",
                    fallback = "cloud_menu_${menu.id}"
                )
                menuDao.updateMenuItem(menu.copy(syncKey = key))
            }
        }
    }

    suspend fun syncFromCloudPortalContent(
        items: List<PortalContentItem>,
        protectedLocalKeys: Set<String> = emptySet()
    ): CloudContentSyncStats {
        var dealsSynced = 0
        var adsSynced = 0
        var giveawaysSynced = 0
        var menuSynced = 0
        var unpublishedCount = 0

        val activeDealKeys = HashSet<String>()
        val activeAdKeys = HashSet<String>()
        val activeGiveawayKeys = HashSet<String>()
        val activeMenuKeys = HashSet<String>()

        items.forEach { item ->
            val key = item.syncKey.ifBlank { item.id }.trim()
            if (key.isBlank() || item.title.isBlank()) return@forEach

            when (PortalContentType.fromWire(item.itemType)) {
                PortalContentType.DEAL -> {
                    activeDealKeys.add(key)
                    val existing = dealDao.findDealBySyncKey(key)
                    if (existing != null && key in protectedLocalKeys) {
                        return@forEach
                    }
                    val category = DealCategory.fromName(item.category.ifBlank { DealCategory.GRATISPROBEN.name }).name
                    val badge = DealBadge.entries.firstOrNull {
                        it.name.equals(item.badge, ignoreCase = true)
                    }?.name ?: DealBadge.NEU.name
                    val mapped = DealEntity(
                        id = existing?.id ?: 0L,
                        title = item.title,
                        summary = item.summary,
                        description = item.body.ifBlank { item.summary },
                        category = category,
                        badge = badge,
                        brandName = item.brandName.ifBlank { "YaHalyava" },
                        promoCode = item.promoCode,
                        targetUrl = item.targetUrl,
                        imageUri = item.imageUri.ifBlank { existing?.imageUri ?: "drawable:img_deal_samples" },
                        expiresAtLabel = item.expiresAtLabel,
                        isFeatured = item.featured,
                        isPublished = item.published,
                        isBookmarked = existing?.isBookmarked ?: false,
                        viewsCount = existing?.viewsCount ?: 0,
                        createdAt = existing?.createdAt ?: (item.createdAt?.toDate()?.time ?: System.currentTimeMillis()),
                        syncKey = key,
                        previousTargetUrl = existing?.previousTargetUrl.orEmpty(),
                        isLinkApproved = true
                    )
                    if (existing == null) {
                        dealDao.insertDeal(mapped)
                    } else {
                        dealDao.updateDeal(mapped)
                    }
                    dealsSynced++
                }

                PortalContentType.AD -> {
                    activeAdKeys.add(key)
                    val existing = adPlacementDao.findAdBySyncKey(key)
                    val adType = AdType.fromName(item.adType.ifBlank { AdType.TEXT_AD.name }).name
                    val slot = com.example.data.model.AdPlacementSlot
                        .fromName(item.slot.ifBlank { com.example.data.model.AdPlacementSlot.FEED_INLINE.name }).name
                    val mapped = AdPlacementEntity(
                        id = existing?.id ?: 0L,
                        title = item.title,
                        adType = adType,
                        slot = slot,
                        imageUri = item.imageUri.ifBlank { existing?.imageUri ?: "" },
                        targetUrl = item.targetUrl,
                        htmlCode = existing?.htmlCode ?: "",
                        textHeadline = item.summary.ifBlank { item.title },
                        textBody = item.body,
                        textCtaLabel = item.ctaLabel.ifBlank { "Детальніше →" },
                        textAccentColor = item.accentColor.ifBlank { "CORAL" },
                        heightDp = item.heightDp.coerceIn(72, 260),
                        isActive = item.published,
                        durationValue = existing?.durationValue ?: 0,
                        durationUnit = existing?.durationUnit ?: AdDurationUnit.UNLIMITED.name,
                        expiresAtMillis = existing?.expiresAtMillis,
                        clicksCount = existing?.clicksCount ?: 0,
                        createdAt = existing?.createdAt ?: (item.createdAt?.toDate()?.time ?: System.currentTimeMillis()),
                        syncKey = key
                    )
                    if (existing == null) {
                        adPlacementDao.insertAd(mapped)
                    } else {
                        adPlacementDao.updateAd(mapped)
                    }
                    adsSynced++
                }

                PortalContentType.GIVEAWAY -> {
                    activeGiveawayKeys.add(key)
                    val existing = userCommunityDao.findGiveawayBySyncKey(key)
                    val mapped = GiveawayEntity(
                        id = existing?.id ?: 0L,
                        title = item.title,
                        prizeDescription = item.body.ifBlank { item.summary },
                        emoji = item.emoji.ifBlank { "🎁" },
                        drawDateLabel = item.expiresAtLabel,
                        minPointsRequired = item.minPointsRequired.coerceAtLeast(0),
                        isActive = item.published,
                        winnerUserId = existing?.winnerUserId,
                        winnerName = existing?.winnerName ?: "",
                        winnerContactSummary = existing?.winnerContactSummary ?: "",
                        createdAt = existing?.createdAt ?: (item.createdAt?.toDate()?.time ?: System.currentTimeMillis()),
                        syncKey = key
                    )
                    if (existing == null) {
                        userCommunityDao.insertGiveaway(mapped)
                    } else {
                        userCommunityDao.updateGiveaway(mapped)
                    }
                    giveawaysSynced++
                }

                PortalContentType.MENU_INFO -> {
                    activeMenuKeys.add(key)
                    val existing = menuDao.findMenuItemBySyncKey(key)
                    val iconKey = MenuIconKey.fromName(item.category.ifBlank { MenuIconKey.AUTO_AWESOME.name }).name
                    val actionType = MenuActionType.fromName(item.badge.ifBlank { MenuActionType.INFO_PAGE.name }).name
                    val sortOrder = item.emoji.toIntOrNull() ?: existing?.sortOrder ?: 100
                    val mapped = MenuItemEntity(
                        id = existing?.id ?: 0L,
                        parentId = existing?.parentId,
                        title = item.title,
                        subtitle = item.summary,
                        iconKey = iconKey,
                        customIconUri = existing?.customIconUri ?: "",
                        actionType = actionType,
                        actionValue = item.targetUrl,
                        imageUri = item.imageUri.ifBlank { existing?.imageUri ?: "" },
                        bodyText = item.body,
                        ctaLabel = item.ctaLabel,
                        sortOrder = sortOrder,
                        isVisible = item.published,
                        isPublished = item.published,
                        syncKey = key
                    )
                    if (existing == null) {
                        menuDao.insertMenuItem(mapped)
                    } else {
                        menuDao.updateMenuItem(mapped)
                    }
                    menuSynced++
                }

                PortalContentType.ANNOUNCEMENT -> Unit
            }
        }

        // Unpublish any cloud-originated records that were removed or unpublished in Firestore
        dealDao.getDealsBySyncPrefix("cloud_%").forEach { existing ->
            if (existing.isPublished && existing.syncKey !in activeDealKeys && existing.syncKey !in protectedLocalKeys) {
                dealDao.updateDeal(existing.copy(isPublished = false))
                unpublishedCount++
            }
        }
        adPlacementDao.getAdsBySyncPrefix("cloud_%").forEach { existing ->
            if (existing.isActive && existing.syncKey !in activeAdKeys) {
                adPlacementDao.updateAd(existing.copy(isActive = false))
                unpublishedCount++
            }
        }
        userCommunityDao.getGiveawaysBySyncPrefix("cloud_%").forEach { existing ->
            if (existing.isActive && existing.syncKey !in activeGiveawayKeys) {
                userCommunityDao.updateGiveaway(existing.copy(isActive = false))
                unpublishedCount++
            }
        }
        menuDao.getMenuItemsBySyncPrefix("cloud_%").forEach { existing ->
            if ((existing.isPublished || existing.isVisible) && existing.syncKey !in activeMenuKeys) {
                menuDao.updateMenuItem(existing.copy(isPublished = false, isVisible = false))
                unpublishedCount++
            }
        }

        return CloudContentSyncStats(
            dealsSynced = dealsSynced,
            adsSynced = adsSynced,
            giveawaysSynced = giveawaysSynced,
            menuItemsSynced = menuSynced,
            unpublishedCount = unpublishedCount
        )
    }

    suspend fun saveDeal(deal: DealEntity): Long {
        return if (deal.id == 0L) {
            dealDao.insertDeal(deal)
        } else {
            dealDao.updateDeal(deal)
            deal.id
        }
    }

    suspend fun deleteDeal(id: Long) = dealDao.deleteDealById(id)

    suspend fun toggleBookmark(id: Long, currentBookmarked: Boolean) {
        dealDao.setBookmarked(id, !currentBookmarked)
    }

    suspend fun applyCloudBookmarks(
        entries: List<CloudBookmarkEntry>,
        removedKeys: Set<String>
    ) {
        val allDeals = dealDao.getAllDeals().first()
        val cloudKeys = entries.map { it.bookmarkKey }.toSet()
        val cloudTitles = entries.map { it.title.trim().lowercase() }.filter { it.isNotEmpty() }.toSet()

        allDeals.forEach { deal ->
            val key = CloudBookmarksRepository.bookmarkKeyFor(deal)
            val fallbackIdKey = "deal_${deal.id}"
            val matchesCloud = key in cloudKeys ||
                fallbackIdKey in cloudKeys ||
                deal.title.trim().lowercase() in cloudTitles

            if (matchesCloud && !deal.isBookmarked) {
                dealDao.setBookmarked(deal.id, true)
            } else if (!matchesCloud && deal.isBookmarked && (key in removedKeys || fallbackIdKey in removedKeys)) {
                dealDao.setBookmarked(deal.id, false)
            }
        }
    }

    suspend fun incrementDealViews(id: Long) = dealDao.incrementViews(id)

    suspend fun saveAd(ad: AdPlacementEntity): Long {
        return if (ad.id == 0L) {
            adPlacementDao.insertAd(ad)
        } else {
            adPlacementDao.updateAd(ad)
            ad.id
        }
    }

    suspend fun deleteAd(id: Long) = adPlacementDao.deleteAdById(id)

    suspend fun incrementAdClicks(id: Long) = adPlacementDao.incrementClicks(id)

    suspend fun saveMenuItem(item: MenuItemEntity): Long {
        return if (item.id == 0L) {
            menuDao.insertMenuItem(item)
        } else {
            menuDao.updateMenuItem(item)
            item.id
        }
    }

    suspend fun deleteMenuItem(id: Long) = menuDao.deleteMenuItemAndChildren(id)

    suspend fun saveCategoryButton(button: CategoryButtonEntity) {
        menuDao.insertCategoryButton(button)
    }

    suspend fun deleteCustomCategoryButton(key: String) {
        menuDao.deleteCustomCategoryButton(key)
    }

    // Social channels & messengers
    suspend fun saveSocialChannel(channel: SocialChannelEntity): Long {
        return if (channel.id == 0L) {
            socialChannelDao.insertChannel(channel)
        } else {
            socialChannelDao.updateChannel(channel)
            channel.id
        }
    }

    suspend fun deleteSocialChannel(id: Long) {
        socialChannelDao.deleteChannelById(id)
    }

    // Pricing plans
    suspend fun savePricingPlan(plan: AdPricingPlanEntity): Long {
        return if (plan.id == 0L) {
            advertisingDao.insertPricingPlan(plan)
        } else {
            advertisingDao.updatePricingPlan(plan)
            plan.id
        }
    }

    suspend fun deletePricingPlan(id: Long) = advertisingDao.deletePricingPlanById(id)

    private suspend fun enforceUserAccess(user: UserAccountEntity): Result<UserAccountEntity> {
        val now = System.currentTimeMillis()
        return when (user.accessStatus(now)) {
            AccountAccessStatus.PERMANENTLY_BLOCKED ->
                Result.failure(IllegalStateException(AccountModerationHelper.encodePermanentBlockError(user.banReason)))
            AccountAccessStatus.TEMP_BANNED ->
                Result.failure(
                    IllegalStateException(
                        AccountModerationHelper.encodeTempBanError(user.banUntilMillis ?: now, user.banReason)
                    )
                )
            AccountAccessStatus.ACTIVE -> {
                if (AccountModerationHelper.isTemporaryBanExpired(user.isActive, user.banUntilMillis, now)) {
                    val cleared = user.copy(banUntilMillis = null, banReason = "")
                    userCommunityDao.updateUser(cleared)
                    Result.success(cleared)
                } else {
                    Result.success(user)
                }
            }
        }
    }

    private suspend fun enforceAdvertiserAccess(advertiser: AdvertiserEntity): Result<AdvertiserEntity> {
        val now = System.currentTimeMillis()
        return when (advertiser.accessStatus(now)) {
            AccountAccessStatus.PERMANENTLY_BLOCKED ->
                Result.failure(IllegalStateException(AccountModerationHelper.encodePermanentBlockError(advertiser.banReason)))
            AccountAccessStatus.TEMP_BANNED ->
                Result.failure(
                    IllegalStateException(
                        AccountModerationHelper.encodeTempBanError(advertiser.banUntilMillis ?: now, advertiser.banReason)
                    )
                )
            AccountAccessStatus.ACTIVE -> {
                if (AccountModerationHelper.isTemporaryBanExpired(advertiser.isActive, advertiser.banUntilMillis, now)) {
                    val cleared = advertiser.copy(banUntilMillis = null, banReason = "")
                    advertisingDao.updateAdvertiser(cleared)
                    Result.success(cleared)
                } else {
                    Result.success(advertiser)
                }
            }
        }
    }

    private suspend fun findAdvertiserByEmailOrPhone(contactInput: String): AdvertiserEntity? {
        val trimmed = contactInput.trim()
        if (trimmed.isBlank()) return null
        return if (trimmed.contains("@")) {
            advertisingDao.findAdvertiserByEmail(trimmed.lowercase())
        } else {
            val normalizedPhone = normalizePhone(trimmed)
            if (normalizedPhone.isBlank()) return null
            advertisingDao.findAdvertiserByPhone(normalizedPhone)
                ?: advertisingDao.findAdvertiserByPhone(normalizedPhone.removePrefix("+"))
                ?: advertisingDao.findAdvertiserByPhone("+$normalizedPhone")
        }
    }

    // Advertiser registration / login / password recovery / social auth
    suspend fun registerAdvertiser(
        companyName: String,
        emailInput: String,
        password: String,
        phoneInput: String = "",
        messengerHandle: String = ""
    ): Result<AdvertiserEntity> {
        val cleanName = companyName.trim()
        val cleanEmail = emailInput.trim().lowercase()
        val rawPhone = phoneInput.trim()
        val normalizedPhone = if (rawPhone.isNotEmpty()) normalizePhone(rawPhone) else ""
        if (cleanName.isBlank()) {
            return Result.failure(IllegalArgumentException("EMPTY_COMPANY"))
        }
        if (cleanEmail.isBlank() && rawPhone.isBlank()) {
            return Result.failure(IllegalArgumentException("CONTACT_REQUIRED"))
        }
        if (cleanEmail.isNotBlank() && !EMAIL_REGEX.matches(cleanEmail)) {
            return Result.failure(IllegalArgumentException("INVALID_EMAIL"))
        }
        if (rawPhone.isNotBlank() && normalizedPhone.isBlank()) {
            return Result.failure(IllegalArgumentException("INVALID_PHONE"))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("PASSWORD_TOO_SHORT"))
        }
        if (cleanEmail.isNotBlank() && advertisingDao.findAdvertiserByEmail(cleanEmail) != null) {
            return Result.failure(IllegalStateException("EMAIL_EXISTS"))
        }
        if (normalizedPhone.isNotBlank() && (
                advertisingDao.findAdvertiserByPhone(normalizedPhone) != null ||
                    advertisingDao.findAdvertiserByPhone(normalizedPhone.removePrefix("+")) != null ||
                    advertisingDao.findAdvertiserByPhone("+$normalizedPhone") != null
                )
        ) {
            return Result.failure(IllegalStateException("PHONE_EXISTS"))
        }
        val salt = PasswordHasher.generateSaltHex()
        val hash = PasswordHasher.hashPassword(password, salt)
        val newEntity = AdvertiserEntity(
            companyName = cleanName,
            email = cleanEmail,
            phone = normalizedPhone,
            messengerHandle = messengerHandle.trim(),
            authProvider = AuthProviderType.EMAIL_PHONE.code,
            isActive = true,
            passwordHash = hash,
            passwordSalt = salt
        )
        val id = advertisingDao.insertAdvertiser(newEntity)
        return Result.success(newEntity.copy(id = id))
    }

    suspend fun loginAdvertiser(contactInput: String, password: String): Result<AdvertiserEntity> {
        val existing = findAdvertiserByEmailOrPhone(contactInput)
            ?: return Result.failure(IllegalArgumentException("INVALID_CREDENTIALS"))
        val accessCheck = enforceAdvertiserAccess(existing)
        if (accessCheck.isFailure) return accessCheck
        val activeAdv = accessCheck.getOrThrow()
        val valid = PasswordHasher.verifyPassword(password, activeAdv.passwordSalt, activeAdv.passwordHash)
        return if (valid) {
            Result.success(activeAdv)
        } else {
            Result.failure(IllegalArgumentException("INVALID_CREDENTIALS"))
        }
    }

    suspend fun loginOrRegisterAdvertiserWithProvider(
        provider: AuthProviderType,
        providerUserId: String,
        displayName: String,
        emailInput: String,
        phoneInput: String,
        messengerHandle: String
    ): Result<Pair<AdvertiserEntity, Boolean>> {
        val cleanProviderId = providerUserId.trim()
        val cleanEmail = emailInput.trim().lowercase()
        val normalizedPhone = if (phoneInput.isNotBlank()) normalizePhone(phoneInput) else ""
        val cleanHandle = messengerHandle.trim()

        val existing = (if (cleanProviderId.isNotBlank()) advertisingDao.findAdvertiserByProviderId(cleanProviderId) else null)
            ?: (if (cleanEmail.isNotBlank()) advertisingDao.findAdvertiserByEmail(cleanEmail) else null)
            ?: (if (normalizedPhone.isNotBlank()) {
                advertisingDao.findAdvertiserByPhone(normalizedPhone)
                    ?: advertisingDao.findAdvertiserByPhone(normalizedPhone.removePrefix("+"))
                    ?: advertisingDao.findAdvertiserByPhone("+$normalizedPhone")
            } else null)

        if (existing != null) {
            val accessCheck = enforceAdvertiserAccess(existing)
            if (accessCheck.isFailure) {
                return Result.failure(accessCheck.exceptionOrNull()!!)
            }
            val checked = accessCheck.getOrThrow()
            val updated = checked.copy(
                companyName = checked.companyName.ifBlank { displayName.trim().ifBlank { "Advertiser" } },
                email = checked.email.ifBlank { cleanEmail },
                phone = checked.phone.ifBlank { normalizedPhone },
                authProvider = if (checked.authProvider == AuthProviderType.EMAIL_PHONE.code) provider.code else checked.authProvider,
                providerUserId = checked.providerUserId.ifBlank { cleanProviderId },
                messengerHandle = checked.messengerHandle.ifBlank { cleanHandle }
            )
            if (updated != checked) {
                advertisingDao.updateAdvertiser(updated)
            }
            return Result.success(updated to false)
        }

        val salt = PasswordHasher.generateSaltHex()
        val hash = PasswordHasher.hashPassword(UUID.randomUUID().toString(), salt)
        val fallbackName = displayName.trim().ifBlank {
            cleanHandle.ifBlank { cleanEmail.substringBefore("@").ifBlank { normalizedPhone.ifBlank { provider.displayLabel } } }
        }
        val newEntity = AdvertiserEntity(
            companyName = fallbackName,
            email = cleanEmail,
            phone = normalizedPhone,
            isActive = true,
            authProvider = provider.code,
            providerUserId = cleanProviderId,
            messengerHandle = cleanHandle,
            passwordHash = hash,
            passwordSalt = salt
        )
        val id = advertisingDao.insertAdvertiser(newEntity)
        return Result.success(newEntity.copy(id = id) to true)
    }

    suspend fun initiateAdvertiserRecovery(contactInput: String): Result<String> {
        val existing = findAdvertiserByEmailOrPhone(contactInput)
            ?: return Result.failure(IllegalArgumentException("EMAIL_NOT_FOUND"))
        val accessCheck = enforceAdvertiserAccess(existing)
        if (accessCheck.isFailure) {
            return Result.failure(accessCheck.exceptionOrNull()!!)
        }
        val code = PasswordHasher.generateSixDigitCode()
        val codeHash = PasswordHasher.sha256Hex(code)
        val expiresAt = System.currentTimeMillis() + RECOVERY_TTL_MS
        advertisingDao.updateAdvertiser(
            existing.copy(
                recoveryCodeHash = codeHash,
                recoveryExpiresAt = expiresAt
            )
        )
        return Result.success(code)
    }

    suspend fun completeAdvertiserRecovery(
        contactInput: String,
        codeInput: String,
        newPassword: String
    ): Result<AdvertiserEntity> {
        if (newPassword.length < 6) {
            return Result.failure(IllegalArgumentException("PASSWORD_TOO_SHORT"))
        }
        val existing = findAdvertiserByEmailOrPhone(contactInput)
            ?: return Result.failure(IllegalArgumentException("EMAIL_NOT_FOUND"))
        val accessCheck = enforceAdvertiserAccess(existing)
        if (accessCheck.isFailure) return accessCheck
        if (existing.recoveryCodeHash.isBlank() || System.currentTimeMillis() > existing.recoveryExpiresAt) {
            return Result.failure(IllegalStateException("CODE_EXPIRED"))
        }
        val providedHash = PasswordHasher.sha256Hex(codeInput.trim())
        if (!PasswordHasher.constantTimeEquals(providedHash, existing.recoveryCodeHash)) {
            return Result.failure(IllegalArgumentException("INVALID_CODE"))
        }
        val newSalt = PasswordHasher.generateSaltHex()
        val newHash = PasswordHasher.hashPassword(newPassword, newSalt)
        val updated = existing.copy(
            passwordSalt = newSalt,
            passwordHash = newHash,
            recoveryCodeHash = "",
            recoveryExpiresAt = 0L
        )
        advertisingDao.updateAdvertiser(updated)
        return Result.success(updated)
    }

    suspend fun adminUpdateAdvertiser(advertiser: AdvertiserEntity) {
        advertisingDao.updateAdvertiser(advertiser)
    }

    suspend fun adminDeleteAdvertiser(advertiserId: Long) {
        advertisingDao.deleteOrdersForAdvertiser(advertiserId)
        advertisingDao.deleteAdvertiserById(advertiserId)
    }

    suspend fun adminModerateUser(
        userId: Long,
        allowLogin: Boolean,
        banUntilMillis: Long?,
        banReason: String
    ): UserAccountEntity? {
        val current = userCommunityDao.getUserById(userId) ?: return null
        val updated = current.copy(
            isActive = allowLogin,
            banUntilMillis = if (allowLogin) banUntilMillis else null,
            banReason = if (allowLogin && banUntilMillis == null) "" else banReason.trim()
        )
        userCommunityDao.updateUser(updated)
        return updated
    }

    suspend fun adminModerateAdvertiser(
        advertiserId: Long,
        allowLogin: Boolean,
        banUntilMillis: Long?,
        banReason: String
    ): AdvertiserEntity? {
        val current = advertisingDao.getAdvertiserById(advertiserId) ?: return null
        val updated = current.copy(
            isActive = allowLogin,
            banUntilMillis = if (allowLogin) banUntilMillis else null,
            banReason = if (allowLogin && banUntilMillis == null) "" else banReason.trim()
        )
        advertisingDao.updateAdvertiser(updated)
        return updated
    }

    suspend fun switchOrCreateAdvertiserFromUser(userId: Long): Result<AdvertiserEntity> {
        val user = userCommunityDao.getUserById(userId)
            ?: return Result.failure(IllegalStateException("USER_NOT_FOUND"))
        val userAccess = enforceUserAccess(user)
        if (userAccess.isFailure) {
            return Result.failure(userAccess.exceptionOrNull()!!)
        }
        val activeUser = userAccess.getOrThrow()

        val existing = (if (activeUser.providerUserId.isNotBlank()) advertisingDao.findAdvertiserByProviderId(activeUser.providerUserId) else null)
            ?: (if (activeUser.email.isNotBlank()) advertisingDao.findAdvertiserByEmail(activeUser.email) else null)
            ?: (if (activeUser.phone.isNotBlank()) {
                advertisingDao.findAdvertiserByPhone(activeUser.phone)
                    ?: advertisingDao.findAdvertiserByPhone(activeUser.phone.removePrefix("+"))
                    ?: advertisingDao.findAdvertiserByPhone("+${activeUser.phone.removePrefix("+")}")
            } else null)

        if (existing != null) {
            return enforceAdvertiserAccess(existing)
        }

        val created = AdvertiserEntity(
            companyName = activeUser.fullName.ifBlank { "My Brand" },
            email = activeUser.email,
            phone = activeUser.phone,
            isActive = true,
            authProvider = activeUser.authProvider,
            providerUserId = activeUser.providerUserId,
            messengerHandle = activeUser.messengerHandle,
            passwordHash = activeUser.passwordHash,
            passwordSalt = activeUser.passwordSalt
        )
        val newId = advertisingDao.insertAdvertiser(created)
        return Result.success(created.copy(id = newId))
    }

    suspend fun switchOrCreateUserFromAdvertiser(advertiserId: Long): Result<UserAccountEntity> {
        val advertiser = advertisingDao.getAdvertiserById(advertiserId)
            ?: return Result.failure(IllegalStateException("ADVERTISER_NOT_FOUND"))
        val advAccess = enforceAdvertiserAccess(advertiser)
        if (advAccess.isFailure) {
            return Result.failure(advAccess.exceptionOrNull()!!)
        }
        val activeAdv = advAccess.getOrThrow()

        val existing = (if (activeAdv.providerUserId.isNotBlank()) userCommunityDao.findUserByProviderId(activeAdv.providerUserId) else null)
            ?: (if (activeAdv.email.isNotBlank()) userCommunityDao.findUserByEmail(activeAdv.email) else null)
            ?: (if (activeAdv.phone.isNotBlank()) {
                userCommunityDao.findUserByPhone(activeAdv.phone)
                    ?: userCommunityDao.findUserByPhone(activeAdv.phone.removePrefix("+"))
                    ?: userCommunityDao.findUserByPhone("+${activeAdv.phone.removePrefix("+")}")
            } else null)

        if (existing != null) {
            return enforceUserAccess(existing)
        }

        val generatedInvite = "YH-${(1000 + SecureRandom().nextInt(9000))}"
        val created = UserAccountEntity(
            fullName = activeAdv.companyName.ifBlank { "Member" },
            email = activeAdv.email,
            phone = activeAdv.phone,
            isActive = true,
            bonusPoints = 25,
            checkInStreak = 1,
            lastCheckInDayEpoch = System.currentTimeMillis() / MILLIS_PER_DAY,
            inviteCode = generatedInvite,
            passwordHash = activeAdv.passwordHash,
            passwordSalt = activeAdv.passwordSalt,
            authProvider = activeAdv.authProvider,
            providerUserId = activeAdv.providerUserId,
            messengerHandle = activeAdv.messengerHandle
        )
        val newId = userCommunityDao.insertUser(created)
        return Result.success(created.copy(id = newId))
    }

    // Ad orders
    suspend fun submitAdOrder(order: AdOrderEntity): Long {
        return advertisingDao.insertOrder(order)
    }

    suspend fun updateAdOrder(order: AdOrderEntity) {
        advertisingDao.updateOrder(order)
    }

    suspend fun approveAdOrderAndPublish(
        orderId: Long,
        editedAd: AdPlacementEntity? = null
    ): Boolean {
        val order = advertisingDao.getOrderById(orderId) ?: return false
        val now = System.currentTimeMillis()

        val adPlacement: AdPlacementEntity
        val updatedOrder: AdOrderEntity

        if (editedAd != null) {
            val unit = AdDurationUnit.fromName(editedAd.durationUnit)
            val parsedDuration = if (unit == AdDurationUnit.UNLIMITED) 0 else editedAd.durationValue.coerceAtLeast(1)
            val expiresAt = unit.computeExpiresAt(now, parsedDuration)
            adPlacement = editedAd.copy(
                id = 0L,
                isActive = true,
                durationValue = parsedDuration,
                durationUnit = unit.name,
                expiresAtMillis = expiresAt,
                createdAt = now
            )
            updatedOrder = order.copy(
                slot = editedAd.slot,
                adTitle = editedAd.title,
                adTextHeadline = editedAd.textHeadline,
                adTextBody = editedAd.textBody,
                targetUrl = editedAd.targetUrl,
                imageUri = editedAd.imageUri,
                durationValue = parsedDuration,
                durationUnit = unit.name,
                status = AdOrderStatus.APPROVED.name
            )
        } else {
            val unit = AdDurationUnit.fromName(order.durationUnit)
            val expiresAt = unit.computeExpiresAt(now, order.durationValue)
            val adType = if (order.imageUri.isNotBlank()) AdType.IMAGE_BANNER.name else AdType.TEXT_AD.name
            adPlacement = AdPlacementEntity(
                title = order.adTitle.ifBlank { order.planTitle },
                adType = adType,
                slot = order.slot,
                imageUri = order.imageUri,
                targetUrl = order.targetUrl,
                textHeadline = order.adTextHeadline.ifBlank { order.adTitle },
                textBody = order.adTextBody,
                textCtaLabel = "Детальніше →",
                textAccentColor = "UKRAINE",
                heightDp = 128,
                isActive = true,
                durationValue = order.durationValue,
                durationUnit = unit.name,
                expiresAtMillis = expiresAt,
                createdAt = now
            )
            updatedOrder = order.copy(status = AdOrderStatus.APPROVED.name)
        }

        adPlacementDao.insertAd(adPlacement)
        advertisingDao.updateOrder(updatedOrder)
        return true
    }

    suspend fun rejectAdOrder(orderId: Long) {
        val order = advertisingDao.getOrderById(orderId) ?: return
        advertisingDao.updateOrder(order.copy(status = AdOrderStatus.REJECTED.name))
    }

    // ==================== REGULAR USER CABINET, SUBMISSIONS & GIVEAWAYS ====================

    private suspend fun findUserByEmailOrPhone(contactInput: String): UserAccountEntity? {
        val trimmed = contactInput.trim()
        if (trimmed.isBlank()) return null
        return if (trimmed.contains("@")) {
            userCommunityDao.findUserByEmail(trimmed.lowercase())
        } else {
            val normalizedPhone = normalizePhone(trimmed)
            if (normalizedPhone.isBlank()) return null
            userCommunityDao.findUserByPhone(normalizedPhone)
                ?: userCommunityDao.findUserByPhone(normalizedPhone.removePrefix("+"))
                ?: userCommunityDao.findUserByPhone("+$normalizedPhone")
        }
    }

    suspend fun registerUser(
        fullName: String,
        emailInput: String,
        phoneInput: String,
        password: String,
        birthdayDayMonth: String,
        birthYear: String,
        postalAddress: String,
        giftPreferences: String,
        wantsNewDealAlerts: Boolean,
        invitedByCode: String = ""
    ): Result<UserAccountEntity> {
        val cleanName = fullName.trim()
        if (cleanName.isBlank()) {
            return Result.failure(IllegalArgumentException("EMPTY_NAME"))
        }
        val cleanEmail = emailInput.trim().lowercase()
        val rawPhone = phoneInput.trim()
        val normalizedPhone = if (rawPhone.isNotEmpty()) normalizePhone(rawPhone) else ""

        if (cleanEmail.isBlank() && rawPhone.isBlank()) {
            return Result.failure(IllegalArgumentException("CONTACT_REQUIRED"))
        }
        if (cleanEmail.isNotBlank() && !EMAIL_REGEX.matches(cleanEmail)) {
            return Result.failure(IllegalArgumentException("INVALID_EMAIL"))
        }
        if (rawPhone.isNotBlank() && normalizedPhone.isBlank()) {
            return Result.failure(IllegalArgumentException("INVALID_PHONE"))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("PASSWORD_TOO_SHORT"))
        }
        if (cleanEmail.isNotBlank() && userCommunityDao.findUserByEmail(cleanEmail) != null) {
            return Result.failure(IllegalStateException("EMAIL_EXISTS"))
        }
        if (normalizedPhone.isNotBlank() && (
                userCommunityDao.findUserByPhone(normalizedPhone) != null ||
                    userCommunityDao.findUserByPhone(normalizedPhone.removePrefix("+")) != null ||
                    userCommunityDao.findUserByPhone("+$normalizedPhone") != null
                )
        ) {
            return Result.failure(IllegalStateException("PHONE_EXISTS"))
        }

        val cleanReferral = invitedByCode.trim().uppercase()
        var startingBonus = 25
        val inviter = if (cleanReferral.isNotBlank()) {
            userCommunityDao.findUserByInviteCode(cleanReferral)
        } else null
        if (inviter != null && inviter.isActive) {
            startingBonus += 25
            userCommunityDao.updateUser(
                inviter.copy(
                    bonusPoints = inviter.bonusPoints + 30,
                    invitedFriendsCount = inviter.invitedFriendsCount + 1
                )
            )
        }

        val salt = PasswordHasher.generateSaltHex()
        val hash = PasswordHasher.hashPassword(password, salt)
        val generatedInvite = "YH-${(1000 + SecureRandom().nextInt(9000))}"
        val user = UserAccountEntity(
            fullName = cleanName,
            email = cleanEmail,
            phone = normalizedPhone,
            birthdayDayMonth = birthdayDayMonth.trim(),
            birthYear = birthYear.trim(),
            postalAddress = postalAddress.trim(),
            giftPreferences = giftPreferences.trim(),
            wantsNewDealAlerts = wantsNewDealAlerts,
            isActive = true,
            bonusPoints = startingBonus,
            checkInStreak = 1,
            lastCheckInDayEpoch = System.currentTimeMillis() / MILLIS_PER_DAY,
            inviteCode = generatedInvite,
            passwordHash = hash,
            passwordSalt = salt
        )
        val newId = userCommunityDao.insertUser(user)
        return Result.success(user.copy(id = newId))
    }

    suspend fun loginOrRegisterUserWithProvider(
        provider: AuthProviderType,
        providerUserId: String,
        displayName: String,
        emailInput: String,
        phoneInput: String,
        messengerHandle: String
    ): Result<Pair<UserAccountEntity, Boolean>> {
        val cleanProviderId = providerUserId.trim()
        val cleanEmail = emailInput.trim().lowercase()
        val normalizedPhone = if (phoneInput.isNotBlank()) normalizePhone(phoneInput) else ""
        val cleanHandle = messengerHandle.trim()

        val existing = (if (cleanProviderId.isNotBlank()) userCommunityDao.findUserByProviderId(cleanProviderId) else null)
            ?: (if (cleanEmail.isNotBlank()) userCommunityDao.findUserByEmail(cleanEmail) else null)
            ?: (if (normalizedPhone.isNotBlank()) {
                userCommunityDao.findUserByPhone(normalizedPhone)
                    ?: userCommunityDao.findUserByPhone(normalizedPhone.removePrefix("+"))
                    ?: userCommunityDao.findUserByPhone("+$normalizedPhone")
            } else null)

        if (existing != null) {
            val accessCheck = enforceUserAccess(existing)
            if (accessCheck.isFailure) {
                return Result.failure(accessCheck.exceptionOrNull()!!)
            }
            val checked = accessCheck.getOrThrow()
            val updated = checked.copy(
                fullName = checked.fullName.ifBlank { displayName.trim().ifBlank { "User" } },
                email = checked.email.ifBlank { cleanEmail },
                phone = checked.phone.ifBlank { normalizedPhone },
                authProvider = if (checked.authProvider == AuthProviderType.EMAIL_PHONE.code) provider.code else checked.authProvider,
                providerUserId = checked.providerUserId.ifBlank { cleanProviderId },
                messengerHandle = checked.messengerHandle.ifBlank { cleanHandle }
            )
            if (updated != checked) {
                userCommunityDao.updateUser(updated)
            }
            return Result.success(updated to false)
        }

        val salt = PasswordHasher.generateSaltHex()
        val hash = PasswordHasher.hashPassword(UUID.randomUUID().toString(), salt)
        val generatedInvite = "YH-${(1000 + SecureRandom().nextInt(9000))}"
        val fallbackName = displayName.trim().ifBlank {
            cleanHandle.ifBlank { cleanEmail.substringBefore("@").ifBlank { normalizedPhone.ifBlank { provider.displayLabel } } }
        }
        val user = UserAccountEntity(
            fullName = fallbackName,
            email = cleanEmail,
            phone = normalizedPhone,
            isActive = true,
            bonusPoints = 25,
            checkInStreak = 1,
            lastCheckInDayEpoch = System.currentTimeMillis() / MILLIS_PER_DAY,
            inviteCode = generatedInvite,
            passwordHash = hash,
            passwordSalt = salt,
            authProvider = provider.code,
            providerUserId = cleanProviderId,
            messengerHandle = cleanHandle
        )
        val newId = userCommunityDao.insertUser(user)
        return Result.success(user.copy(id = newId) to true)
    }

    suspend fun loginUser(contactInput: String, password: String): Result<UserAccountEntity> {
        val existing = findUserByEmailOrPhone(contactInput)
            ?: return Result.failure(IllegalArgumentException("INVALID_CREDENTIALS"))
        val accessCheck = enforceUserAccess(existing)
        if (accessCheck.isFailure) return accessCheck
        val activeUser = accessCheck.getOrThrow()
        val valid = PasswordHasher.verifyPassword(password, activeUser.passwordSalt, activeUser.passwordHash)
        return if (valid) {
            Result.success(activeUser)
        } else {
            Result.failure(IllegalArgumentException("INVALID_CREDENTIALS"))
        }
    }

    suspend fun initiateUserRecovery(contactInput: String): Result<Pair<String, String>> {
        val existing = findUserByEmailOrPhone(contactInput)
            ?: return Result.failure(IllegalArgumentException("CONTACT_NOT_FOUND"))
        val accessCheck = enforceUserAccess(existing)
        if (accessCheck.isFailure) {
            return Result.failure(accessCheck.exceptionOrNull()!!)
        }
        val code = PasswordHasher.generateSixDigitCode()
        val codeHash = PasswordHasher.sha256Hex(code)
        val expiresAt = System.currentTimeMillis() + RECOVERY_TTL_MS
        userCommunityDao.updateUser(
            existing.copy(
                recoveryCodeHash = codeHash,
                recoveryExpiresAt = expiresAt
            )
        )
        val displayTarget = existing.email.ifBlank { existing.phone }
        return Result.success(displayTarget to code)
    }

    suspend fun completeUserRecovery(
        contactInput: String,
        codeInput: String,
        newPassword: String
    ): Result<UserAccountEntity> {
        if (newPassword.length < 6) {
            return Result.failure(IllegalArgumentException("PASSWORD_TOO_SHORT"))
        }
        val existing = findUserByEmailOrPhone(contactInput)
            ?: return Result.failure(IllegalArgumentException("CONTACT_NOT_FOUND"))
        val accessCheck = enforceUserAccess(existing)
        if (accessCheck.isFailure) return accessCheck
        if (existing.recoveryCodeHash.isBlank() || System.currentTimeMillis() > existing.recoveryExpiresAt) {
            return Result.failure(IllegalStateException("CODE_EXPIRED"))
        }
        val providedHash = PasswordHasher.sha256Hex(codeInput.trim())
        if (!PasswordHasher.constantTimeEquals(providedHash, existing.recoveryCodeHash)) {
            return Result.failure(IllegalArgumentException("INVALID_CODE"))
        }
        val newSalt = PasswordHasher.generateSaltHex()
        val newHash = PasswordHasher.hashPassword(newPassword, newSalt)
        val updated = existing.copy(
            passwordSalt = newSalt,
            passwordHash = newHash,
            recoveryCodeHash = "",
            recoveryExpiresAt = 0L
        )
        userCommunityDao.updateUser(updated)
        return Result.success(updated)
    }

    suspend fun updateUserProfileBySelf(
        userId: Long,
        fullName: String,
        emailInput: String,
        phoneInput: String,
        birthdayDayMonth: String,
        birthYear: String,
        postalAddress: String,
        giftPreferences: String,
        wantsNewDealAlerts: Boolean
    ): Result<UserAccountEntity> {
        val current = userCommunityDao.getUserById(userId)
            ?: return Result.failure(IllegalStateException("USER_NOT_FOUND"))
        val cleanName = fullName.trim()
        if (cleanName.isBlank()) {
            return Result.failure(IllegalArgumentException("EMPTY_NAME"))
        }
        val cleanEmail = emailInput.trim().lowercase()
        val rawPhone = phoneInput.trim()
        val normalizedPhone = if (rawPhone.isNotEmpty()) normalizePhone(rawPhone) else ""
        if (cleanEmail.isBlank() && rawPhone.isBlank()) {
            return Result.failure(IllegalArgumentException("CONTACT_REQUIRED"))
        }
        if (cleanEmail.isNotBlank() && !EMAIL_REGEX.matches(cleanEmail)) {
            return Result.failure(IllegalArgumentException("INVALID_EMAIL"))
        }
        if (rawPhone.isNotBlank() && normalizedPhone.isBlank()) {
            return Result.failure(IllegalArgumentException("INVALID_PHONE"))
        }
        if (cleanEmail.isNotBlank()) {
            val emailOwner = userCommunityDao.findUserByEmail(cleanEmail)
            if (emailOwner != null && emailOwner.id != userId) {
                return Result.failure(IllegalStateException("EMAIL_EXISTS"))
            }
        }
        if (normalizedPhone.isNotBlank()) {
            val phoneOwner = userCommunityDao.findUserByPhone(normalizedPhone)
                ?: userCommunityDao.findUserByPhone(normalizedPhone.removePrefix("+"))
            if (phoneOwner != null && phoneOwner.id != userId) {
                return Result.failure(IllegalStateException("PHONE_EXISTS"))
            }
        }
        val updated = current.copy(
            fullName = cleanName,
            email = cleanEmail,
            phone = normalizedPhone,
            birthdayDayMonth = birthdayDayMonth.trim(),
            birthYear = birthYear.trim(),
            postalAddress = postalAddress.trim(),
            giftPreferences = giftPreferences.trim(),
            wantsNewDealAlerts = wantsNewDealAlerts
        )
        userCommunityDao.updateUser(updated)
        return Result.success(updated)
    }

    suspend fun claimDailyUserCheckIn(userId: Long): Result<Int> {
        val user = userCommunityDao.getUserById(userId)
            ?: return Result.failure(IllegalStateException("USER_NOT_FOUND"))
        val todayEpoch = System.currentTimeMillis() / MILLIS_PER_DAY
        if (user.lastCheckInDayEpoch >= todayEpoch) {
            return Result.failure(IllegalStateException("ALREADY_CHECKED_IN"))
        }
        val newStreak = if (user.lastCheckInDayEpoch == todayEpoch - 1L) user.checkInStreak + 1 else 1
        val reward = 15 + (newStreak.coerceAtMost(7) * 2)
        userCommunityDao.updateUser(
            user.copy(
                bonusPoints = user.bonusPoints + reward,
                checkInStreak = newStreak,
                lastCheckInDayEpoch = todayEpoch
            )
        )
        return Result.success(reward)
    }

    suspend fun recordUserShareInviteReward(userId: Long) {
        val user = userCommunityDao.getUserById(userId) ?: return
        userCommunityDao.updateUser(
            user.copy(
                bonusPoints = user.bonusPoints + 10,
                invitedFriendsCount = user.invitedFriendsCount + 1
            )
        )
    }

    suspend fun adminUpdateUser(user: UserAccountEntity) {
        userCommunityDao.updateUser(user)
    }

    suspend fun adminDeleteUser(userId: Long) {
        userCommunityDao.deleteSubmissionsForUser(userId)
        userCommunityDao.deleteEntriesForUser(userId)
        userCommunityDao.deleteLocalFeedbackForUser(userId)
        userCommunityDao.deleteUserById(userId)
    }

    suspend fun submitLocalFeedback(
        userId: Long,
        type: FeedbackType,
        category: FeedbackCategory,
        title: String,
        message: String,
        appVersion: String
    ): Result<Long> {
        val user = userCommunityDao.getUserById(userId)
            ?: return Result.failure(IllegalStateException("USER_NOT_FOUND"))
        val accessCheck = enforceUserAccess(user)
        if (accessCheck.isFailure) return Result.failure(accessCheck.exceptionOrNull()!!)
        val cleanTitle = title.trim()
        val cleanMessage = message.trim()
        if (cleanTitle.length !in FeedbackRepository.MIN_TITLE_LEN..FeedbackRepository.MAX_TITLE_LEN) {
            return Result.failure(IllegalArgumentException("INVALID_TITLE"))
        }
        if (cleanMessage.length !in FeedbackRepository.MIN_MESSAGE_LEN..FeedbackRepository.MAX_MESSAGE_LEN) {
            return Result.failure(IllegalArgumentException("INVALID_MESSAGE"))
        }
        val activeUser = accessCheck.getOrThrow()
        val contact = listOf(activeUser.email.trim(), activeUser.phone.trim())
            .filter { it.isNotBlank() }
            .joinToString(" • ")
            .take(FeedbackRepository.MAX_EMAIL_LEN)
        val channel = when {
            activeUser.email.isNotBlank() && activeUser.phone.isNotBlank() -> "EMAIL_PHONE"
            activeUser.phone.isNotBlank() -> "PHONE"
            activeUser.email.isNotBlank() -> "EMAIL"
            else -> activeUser.authProvider
        }
        val now = System.currentTimeMillis()
        val insertedId = userCommunityDao.insertLocalFeedback(
            LocalFeedbackEntity(
                userId = activeUser.id,
                authorName = activeUser.fullName.trim().ifBlank { "YaHalyava Member" }.take(FeedbackRepository.MAX_NAME_LEN),
                authorContact = contact,
                authChannel = channel,
                type = type.wireValue,
                category = category.wireValue,
                title = cleanTitle,
                message = cleanMessage,
                appVersion = appVersion.trim().take(FeedbackRepository.MAX_VERSION_LEN),
                status = FeedbackStatus.NEW.wireValue,
                adminNote = "",
                createdAt = now,
                updatedAt = now
            )
        )
        return Result.success(insertedId)
    }

    suspend fun updateOwnPendingLocalFeedback(
        userId: Long,
        feedbackId: Long,
        type: FeedbackType,
        category: FeedbackCategory,
        title: String,
        message: String,
        appVersion: String
    ): Result<Unit> {
        val existing = userCommunityDao.getLocalFeedbackById(feedbackId)
            ?: return Result.failure(IllegalStateException("NOT_FOUND"))
        if (existing.userId != userId || existing.status != FeedbackStatus.NEW.wireValue) {
            return Result.failure(IllegalStateException("FORBIDDEN"))
        }
        val cleanTitle = title.trim()
        val cleanMessage = message.trim()
        if (cleanTitle.length !in FeedbackRepository.MIN_TITLE_LEN..FeedbackRepository.MAX_TITLE_LEN) {
            return Result.failure(IllegalArgumentException("INVALID_TITLE"))
        }
        if (cleanMessage.length !in FeedbackRepository.MIN_MESSAGE_LEN..FeedbackRepository.MAX_MESSAGE_LEN) {
            return Result.failure(IllegalArgumentException("INVALID_MESSAGE"))
        }
        userCommunityDao.updateLocalFeedback(
            existing.copy(
                type = type.wireValue,
                category = category.wireValue,
                title = cleanTitle,
                message = cleanMessage,
                appVersion = appVersion.trim().take(FeedbackRepository.MAX_VERSION_LEN),
                updatedAt = System.currentTimeMillis()
            )
        )
        return Result.success(Unit)
    }

    suspend fun deleteOwnLocalFeedback(userId: Long, feedbackId: Long): Result<Unit> {
        val existing = userCommunityDao.getLocalFeedbackById(feedbackId)
            ?: return Result.failure(IllegalStateException("NOT_FOUND"))
        if (existing.userId != userId) {
            return Result.failure(IllegalStateException("FORBIDDEN"))
        }
        userCommunityDao.deleteLocalFeedbackById(feedbackId)
        return Result.success(Unit)
    }

    suspend fun adminReviewLocalFeedback(
        feedbackId: Long,
        status: FeedbackStatus,
        adminNote: String
    ): Boolean {
        val existing = userCommunityDao.getLocalFeedbackById(feedbackId) ?: return false
        userCommunityDao.updateLocalFeedback(
            existing.copy(
                status = status.wireValue,
                adminNote = adminNote.trim().take(FeedbackRepository.MAX_ADMIN_NOTE_LEN),
                updatedAt = System.currentTimeMillis()
            )
        )
        return true
    }

    suspend fun adminDeleteLocalFeedback(feedbackId: Long) {
        userCommunityDao.deleteLocalFeedbackById(feedbackId)
    }

    // User Submissions & Admin Moderation
    suspend fun saveUserSubmission(submission: UserSubmissionEntity): Long {
        return if (submission.id == 0L) {
            userCommunityDao.insertSubmission(submission)
        } else {
            userCommunityDao.updateSubmission(submission)
            submission.id
        }
    }

    suspend fun deleteUserSubmission(id: Long) {
        userCommunityDao.deleteSubmissionById(id)
    }

    suspend fun approveAndPublishSubmission(
        editedSubmission: UserSubmissionEntity
    ): Long {
        val existingDealId = editedSubmission.publishedDealId
        val deal = DealEntity(
            id = existingDealId ?: 0L,
            title = editedSubmission.title.trim(),
            summary = editedSubmission.summary.trim(),
            description = editedSubmission.description.ifBlank { editedSubmission.summary }.trim(),
            category = editedSubmission.category,
            badge = DealBadge.NEU.name,
            brandName = editedSubmission.brandName.ifBlank { editedSubmission.authorName }.trim(),
            imageUri = editedSubmission.imageUri.trim(),
            promoCode = editedSubmission.promoCode.trim(),
            targetUrl = editedSubmission.targetUrl.trim(),
            isFeatured = false,
            isPublished = editedSubmission.isEnabled
        )
        val savedDealId = if (deal.id == 0L) {
            dealDao.insertDeal(deal)
        } else {
            dealDao.updateDeal(deal)
            deal.id
        }
        val wasAlreadyApproved = SubmissionStatus.fromName(editedSubmission.status) == SubmissionStatus.APPROVED && existingDealId != null
        val finalSubmission = editedSubmission.copy(
            status = SubmissionStatus.APPROVED.name,
            publishedDealId = savedDealId
        )
        userCommunityDao.updateSubmission(finalSubmission)

        if (!wasAlreadyApproved) {
            val author = userCommunityDao.getUserById(editedSubmission.userId)
            if (author != null) {
                userCommunityDao.updateUser(author.copy(bonusPoints = author.bonusPoints + 50))
            }
        }
        return savedDealId
    }

    suspend fun rejectUserSubmission(submission: UserSubmissionEntity) {
        userCommunityDao.updateSubmission(
            submission.copy(
                status = SubmissionStatus.REJECTED.name,
                isEnabled = false
            )
        )
        val linkedDealId = submission.publishedDealId
        if (linkedDealId != null) {
            dealDao.deleteDealById(linkedDealId)
        }
    }

    suspend fun toggleSubmissionEnabled(submission: UserSubmissionEntity, enabled: Boolean) {
        userCommunityDao.updateSubmission(submission.copy(isEnabled = enabled))
        val linkedDealId = submission.publishedDealId ?: return
        val existingDeal = dealDao.observeDealById(linkedDealId).first() ?: return
        dealDao.updateDeal(existingDeal.copy(isPublished = enabled))
    }

    // Giveaways
    suspend fun saveGiveaway(giveaway: GiveawayEntity): Long {
        return if (giveaway.id == 0L) {
            userCommunityDao.insertGiveaway(giveaway)
        } else {
            userCommunityDao.updateGiveaway(giveaway)
            giveaway.id
        }
    }

    suspend fun deleteGiveaway(id: Long) {
        userCommunityDao.deleteEntriesForGiveaway(id)
        userCommunityDao.deleteGiveawayById(id)
    }

    suspend fun joinGiveaway(giveawayId: Long, user: UserAccountEntity): Result<Unit> {
        val giveaway = userCommunityDao.getGiveawayById(giveawayId)
            ?: return Result.failure(IllegalStateException("GIVEAWAY_NOT_FOUND"))
        if (!giveaway.isActive) {
            return Result.failure(IllegalStateException("GIVEAWAY_INACTIVE"))
        }
        if (user.bonusPoints < giveaway.minPointsRequired) {
            return Result.failure(IllegalStateException("NOT_ENOUGH_POINTS"))
        }
        if (userCommunityDao.findEntry(giveawayId, user.id) != null) {
            return Result.failure(IllegalStateException("ALREADY_ENTERED"))
        }
        val contactSummary = listOfNotNull(
            user.phone.takeIf { it.isNotBlank() },
            user.email.takeIf { it.isNotBlank() }
        ).joinToString(" • ")
        userCommunityDao.insertEntry(
            GiveawayEntryEntity(
                giveawayId = giveawayId,
                userId = user.id,
                userName = user.fullName,
                contactInfo = contactSummary,
                postalAddress = user.postalAddress
            )
        )
        return Result.success(Unit)
    }

    suspend fun drawRandomGiveawayWinner(giveawayId: Long): Result<GiveawayEntity> {
        val giveaway = userCommunityDao.getGiveawayById(giveawayId)
            ?: return Result.failure(IllegalStateException("GIVEAWAY_NOT_FOUND"))
        val entries = userCommunityDao.getEntriesForGiveaway(giveawayId)
        val activeUsers = userCommunityDao.getAllUsers().first().associateBy { it.id }
        val eligibleEntries = entries.filter { entry ->
            activeUsers[entry.userId]?.isActive != false
        }
        if (eligibleEntries.isEmpty()) {
            return Result.failure(IllegalStateException("NO_PARTICIPANTS"))
        }
        val picked = eligibleEntries[SecureRandom().nextInt(eligibleEntries.size)]
        val winnerUser = activeUsers[picked.userId]
        val bdayInfo = listOfNotNull(
            winnerUser?.birthdayDayMonth?.takeIf { it.isNotBlank() },
            winnerUser?.birthYear?.takeIf { it.isNotBlank() }
        ).joinToString(".")
        val contactDetail = buildString {
            append(picked.contactInfo)
            if (bdayInfo.isNotBlank()) append(" | ДН: $bdayInfo")
            val addr = winnerUser?.postalAddress ?: picked.postalAddress
            if (addr.isNotBlank()) append(" | Адреса: $addr")
        }
        val updated = giveaway.copy(
            winnerUserId = picked.userId,
            winnerName = picked.userName,
            winnerContactSummary = contactDetail
        )
        userCommunityDao.updateGiveaway(updated)
        return Result.success(updated)
    }

    // Holidays
    suspend fun saveHoliday(holiday: HolidayEntity): Long {
        return if (holiday.id == 0L) {
            holidayDao.insertHoliday(holiday)
        } else {
            holidayDao.updateHoliday(holiday)
            holiday.id
        }
    }

    suspend fun deleteCustomHoliday(id: Long) {
        holidayDao.deleteCustomHolidayById(id)
    }
}
