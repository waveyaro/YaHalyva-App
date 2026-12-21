package com.example.data.model

enum class AdMixMode(val code: String) {
    ALTERNATE("ALTERNATE"),
    OWN_FIRST("OWN_FIRST");

    companion object {
        fun fromCode(raw: String?): AdMixMode =
            entries.firstOrNull { it.code.equals(raw?.trim(), ignoreCase = true) } ?: ALTERNATE
    }
}

data class AdFeedConfig(
    val googleAdsEnabled: Boolean = true,
    val feedInterval: Int = 3,
    val mixMode: AdMixMode = AdMixMode.ALTERNATE,
    val maxGoogleInFeed: Int = 4,
    val webInFeedSlotId: String = "",
    val webDetailSlotId: String = "",
    val androidNativeUnitId: String = ""
) {
    fun normalized(): AdFeedConfig = copy(
        feedInterval = feedInterval.coerceIn(2, 6),
        maxGoogleInFeed = maxGoogleInFeed.coerceIn(1, 8),
        webInFeedSlotId = webInFeedSlotId.trim().filter { it.isDigit() }.take(24),
        webDetailSlotId = webDetailSlotId.trim().filter { it.isDigit() }.take(24),
        androidNativeUnitId = androidNativeUnitId.trim().take(80)
    )
}

sealed interface ScheduledFeedAd {
    data class OwnAd(val adIndex: Int) : ScheduledFeedAd
    data class GoogleBanner(val googleIndex: Int) : ScheduledFeedAd
    data class GoogleNative(val googleIndex: Int) : ScheduledFeedAd
}

object FeedAdScheduler {
    /**
     * Picks the ad slot for the N-th ad break (0-indexed) in the feed.
     * Alternates advertiser banners and Google ads (mixing banner + native card styles)
     * without ever placing two ads back-to-back or exceeding maxGoogleInFeed.
     */
    fun slotForBreak(
        breakIndex: Int,
        ownAdsCount: Int,
        config: AdFeedConfig
    ): ScheduledFeedAd? {
        if (breakIndex < 0) return null
        val cfg = config.normalized()
        val hasOwn = ownAdsCount > 0

        fun googleSlot(googleIdx: Int): ScheduledFeedAd? {
            if (!cfg.googleAdsEnabled || googleIdx >= cfg.maxGoogleInFeed) return null
            return if (googleIdx % 2 == 0) {
                ScheduledFeedAd.GoogleBanner(googleIdx)
            } else {
                ScheduledFeedAd.GoogleNative(googleIdx)
            }
        }

        if (!hasOwn) {
            return googleSlot(breakIndex)
        }

        return when (cfg.mixMode) {
            AdMixMode.OWN_FIRST -> {
                if (breakIndex < ownAdsCount) {
                    ScheduledFeedAd.OwnAd(breakIndex)
                } else {
                    googleSlot(breakIndex - ownAdsCount)
                        ?: ScheduledFeedAd.OwnAd(breakIndex % ownAdsCount)
                }
            }
            AdMixMode.ALTERNATE -> {
                if (breakIndex % 2 == 0) {
                    ScheduledFeedAd.OwnAd((breakIndex / 2) % ownAdsCount)
                } else {
                    val googleIdx = breakIndex / 2
                    googleSlot(googleIdx)
                        ?: ScheduledFeedAd.OwnAd((googleIdx + ownAdsCount / 2) % ownAdsCount)
                }
            }
        }
    }

    /**
     * Maps each LazyColumn row index to at most one scheduled ad break
     * so spacing matches feedInterval consistently on phones and tablets.
     */
    fun buildRowAdMap(
        rowSizes: List<Int>,
        ownAdsCount: Int,
        config: AdFeedConfig
    ): Map<Int, ScheduledFeedAd> {
        val cfg = config.normalized()
        if (rowSizes.isEmpty()) return emptyMap()
        if (ownAdsCount == 0 && !cfg.googleAdsEnabled) return emptyMap()

        val result = LinkedHashMap<Int, ScheduledFeedAd>()
        var cumulativePosts = 0
        var nextThreshold = cfg.feedInterval
        var breakIndex = 0

        for ((rowIndex, size) in rowSizes.withIndex()) {
            cumulativePosts += size
            if (cumulativePosts >= nextThreshold) {
                val slot = slotForBreak(breakIndex, ownAdsCount, cfg)
                if (slot != null) {
                    result[rowIndex] = slot
                }
                breakIndex += 1
                while (nextThreshold <= cumulativePosts) {
                    nextThreshold += cfg.feedInterval
                }
            }
        }
        return result
    }
}
