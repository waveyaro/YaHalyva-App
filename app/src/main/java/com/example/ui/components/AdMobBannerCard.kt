package com.example.ui.components

import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.BuildConfig
import com.example.R
import com.example.data.model.PortalLanguage
import com.example.ui.PortalText
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.nativead.NativeAdView

private const val GOOGLE_TEST_BANNER_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"
private const val GOOGLE_TEST_NATIVE_UNIT_ID = "ca-app-pub-3940256099942544/2247696110"
private const val ADMOB_TAG = "AdMobBanner"

private fun googleAdBadgeLabel(language: PortalLanguage): String = PortalText.tr(
    language,
    uk = "Реклама",
    de = "Anzeige",
    en = "Ad",
    he = "מודעה",
    fr = "Annonce",
    ru = "Реклама"
)

@Composable
fun AdMobBannerCard(
    language: PortalLanguage,
    modifier: Modifier = Modifier,
    compact: Boolean = true,
    enabled: Boolean = true,
    testTagSuffix: String = ""
) {
    if (LocalInspectionMode.current || !enabled) return
    val context = LocalContext.current
    val releaseUnitId = stringResource(R.string.admob_banner_unit_id)
    val adUnitId = if (BuildConfig.DEBUG) GOOGLE_TEST_BANNER_UNIT_ID else releaseUnitId

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val availableWidthDp = maxWidth.value.toInt().coerceIn(280, 720)
        val bannerSize = remember(context, availableWidthDp, compact) {
            if (compact) {
                AdSize.BANNER
            } else {
                AdSize.getCurrentOrientationInlineAdaptiveBannerAdSize(
                    context,
                    (availableWidthDp - 16).coerceAtLeast(280)
                )
            }
        }
        val reservedHeightDp = remember(bannerSize, compact) {
            if (compact) AdSize.BANNER.height else bannerSize.height.coerceIn(60, 120)
        }

        var isAdLoaded by remember(adUnitId, bannerSize) { mutableStateOf(false) }

        val adView = remember(context, adUnitId, bannerSize) {
            runCatching {
                AdView(context).apply {
                    setAdSize(bannerSize)
                    this.adUnitId = adUnitId
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                    adListener = object : AdListener() {
                        override fun onAdLoaded() {
                            isAdLoaded = true
                            Log.d(ADMOB_TAG, "Banner loaded for $adUnitId")
                        }

                        override fun onAdFailedToLoad(adError: LoadAdError) {
                            isAdLoaded = false
                            Log.w(ADMOB_TAG, "Banner not loaded (${adError.code}): ${adError.message}")
                        }
                    }
                }
            }.onFailure { err ->
                Log.w(ADMOB_TAG, "AdView creation skipped: ${err.message}")
            }.getOrNull()
        }

        if (adView == null) return@BoxWithConstraints

        LaunchedEffect(adView, context) {
            runCatching {
                val mainExecutor = ContextCompat.getMainExecutor(context)
                MobileAds.initialize(context) {
                    mainExecutor.execute {
                        runCatching {
                            adView.loadAd(AdRequest.Builder().build())
                        }.onFailure { err ->
                            Log.w(ADMOB_TAG, "AdMob loadAd failed: ${err.message}")
                        }
                    }
                }
            }.onFailure { err ->
                Log.w(ADMOB_TAG, "AdMob initialize failed: ${err.message}")
            }
        }

        DisposableEffect(adView) {
            onDispose {
                runCatching { adView.destroy() }
            }
        }

        val label = googleAdBadgeLabel(language)
        val suffix = if (testTagSuffix.isNotBlank()) "_$testTagSuffix" else ""

        // Keep a single AndroidView attached at banner height so AdMob WebView loads cleanly;
        // collapse outer height until loaded to prevent blank space or layout jumps.
        Surface(
            modifier = if (isAdLoaded) {
                Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .testTag("admob_banner_card$suffix")
            } else {
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .clipToBounds()
                    .alpha(0f)
                    .testTag("admob_banner_card_loading$suffix")
            },
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = if (isAdLoaded) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (isAdLoaded) 10.dp else 0.dp, vertical = if (isAdLoaded) 8.dp else 0.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (isAdLoaded) 6.dp else 0.dp)
            ) {
                if (isAdLoaded) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = "Google",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
                AndroidView(
                    factory = { adView },
                    modifier = Modifier
                        .fillMaxWidth()
                        .requiredHeight(reservedHeightDp.dp)
                )
            }
        }
    }
}

/**
 * Renders a native-styled Google Ad card matching DealFeedCard aesthetics.
 * In DEBUG builds uses Google's official test Native ID.
 * In RELEASE builds uses [releaseNativeUnitId] when provided; otherwise safely
 * falls back to an inline adaptive banner framed in the same card container so
 * the existing banner unit ID never triggers invalid-request errors.
 */
@Composable
fun AdMobNativeCard(
    language: PortalLanguage,
    releaseNativeUnitId: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTagSuffix: String = ""
) {
    if (LocalInspectionMode.current || !enabled) return
    val cleanReleaseNative = releaseNativeUnitId.trim()
    val useTrueNative = BuildConfig.DEBUG || cleanReleaseNative.isNotBlank()
    if (!useTrueNative) {
        AdMobBannerCard(
            language = language,
            modifier = modifier,
            compact = false,
            enabled = true,
            testTagSuffix = testTagSuffix.ifBlank { "native_fallback" }
        )
        return
    }

    val context = LocalContext.current
    val unitId = if (BuildConfig.DEBUG) GOOGLE_TEST_NATIVE_UNIT_ID else cleanReleaseNative
    var loadedAd by remember(unitId) { mutableStateOf<NativeAd?>(null) }

    LaunchedEffect(context, unitId) {
        runCatching {
            val mainExecutor = ContextCompat.getMainExecutor(context)
            MobileAds.initialize(context) {
                mainExecutor.execute {
                    runCatching {
                        val loader = AdLoader.Builder(context, unitId)
                            .forNativeAd { ad ->
                                loadedAd?.destroy()
                                loadedAd = ad
                                Log.d(ADMOB_TAG, "Native ad loaded for $unitId")
                            }
                            .withAdListener(object : AdListener() {
                                override fun onAdFailedToLoad(adError: LoadAdError) {
                                    Log.w(ADMOB_TAG, "Native ad failed (${adError.code}): ${adError.message}")
                                }
                            })
                            .withNativeAdOptions(NativeAdOptions.Builder().build())
                            .build()
                        loader.loadAd(AdRequest.Builder().build())
                    }.onFailure { err ->
                        Log.w(ADMOB_TAG, "Native AdLoader failed: ${err.message}")
                    }
                }
            }
        }
    }

    DisposableEffect(unitId) {
        onDispose {
            loadedAd?.destroy()
            loadedAd = null
        }
    }

    val ad = loadedAd ?: return
    val titleColor = MaterialTheme.colorScheme.onSurface.toArgb()
    val bodyColor = MaterialTheme.colorScheme.onSurfaceVariant.toArgb()
    val ctaBgColor = MaterialTheme.colorScheme.primary.toArgb()
    val ctaTextColor = MaterialTheme.colorScheme.onPrimary.toArgb()
    val badgeBgColor = MaterialTheme.colorScheme.surfaceVariant.toArgb()
    val label = googleAdBadgeLabel(language)
    val suffix = if (testTagSuffix.isNotBlank()) "_$testTagSuffix" else ""

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .testTag("admob_native_card$suffix")
    ) {
        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            factory = { ctx ->
                val dp = { v: Int -> (v * ctx.resources.displayMetrics.density).toInt() }
                val adView = NativeAdView(ctx)
                val root = LinearLayout(ctx).apply {
                    orientation = LinearLayout.VERTICAL
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                }

                val badgeRow = LinearLayout(ctx).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(0, 0, 0, dp(6))
                }
                val adBadge = TextView(ctx).apply {
                    text = label
                    textSize = 11f
                    setTypeface(typeface, android.graphics.Typeface.BOLD)
                    setTextColor(bodyColor)
                    setBackgroundColor(badgeBgColor)
                    setPadding(dp(6), dp(2), dp(6), dp(2))
                }
                val advertiserView = TextView(ctx).apply {
                    textSize = 11f
                    setTextColor(bodyColor)
                    setPadding(dp(8), 0, 0, 0)
                }
                badgeRow.addView(adBadge)
                badgeRow.addView(advertiserView)

                val mainRow = LinearLayout(ctx).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                }
                val iconView = ImageView(ctx).apply {
                    layoutParams = LinearLayout.LayoutParams(dp(48), dp(48)).apply {
                        marginEnd = dp(10)
                    }
                    scaleType = ImageView.ScaleType.CENTER_CROP
                }
                val textCol = LinearLayout(ctx).apply {
                    orientation = LinearLayout.VERTICAL
                    layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                }
                val headlineView = TextView(ctx).apply {
                    textSize = 15f
                    setTypeface(typeface, android.graphics.Typeface.BOLD)
                    setTextColor(titleColor)
                    maxLines = 2
                }
                val bodyView = TextView(ctx).apply {
                    textSize = 12.5f
                    setTextColor(bodyColor)
                    maxLines = 2
                    setPadding(0, dp(2), 0, 0)
                }
                textCol.addView(headlineView)
                textCol.addView(bodyView)
                mainRow.addView(iconView)
                mainRow.addView(textCol)

                val ctaButton = Button(ctx).apply {
                    isAllCaps = false
                    textSize = 13f
                    setTextColor(ctaTextColor)
                    setBackgroundColor(ctaBgColor)
                    minHeight = dp(48)
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply {
                        topMargin = dp(10)
                    }
                }

                root.addView(badgeRow)
                root.addView(mainRow)
                root.addView(ctaButton)
                adView.addView(root)

                adView.headlineView = headlineView
                adView.bodyView = bodyView
                adView.iconView = iconView
                adView.advertiserView = advertiserView
                adView.callToActionView = ctaButton
                adView
            },
            update = { adView ->
                (adView.headlineView as? TextView)?.apply {
                    text = ad.headline
                    setTextColor(titleColor)
                }
                (adView.bodyView as? TextView)?.apply {
                    text = ad.body.orEmpty()
                    visibility = if (ad.body.isNullOrBlank()) View.GONE else View.VISIBLE
                    setTextColor(bodyColor)
                }
                (adView.advertiserView as? TextView)?.apply {
                    text = ad.advertiser.orEmpty().ifBlank { "Google" }
                    setTextColor(bodyColor)
                }
                (adView.iconView as? ImageView)?.apply {
                    val drawable = ad.icon?.drawable
                    if (drawable != null) {
                        setImageDrawable(drawable)
                        visibility = View.VISIBLE
                    } else {
                        visibility = View.GONE
                    }
                }
                (adView.callToActionView as? Button)?.apply {
                    val cta = ad.callToAction
                    if (!cta.isNullOrBlank()) {
                        text = cta
                        visibility = View.VISIBLE
                        setTextColor(ctaTextColor)
                        setBackgroundColor(ctaBgColor)
                    } else {
                        visibility = View.GONE
                    }
                }
                adView.setNativeAd(ad)
            }
        )
    }
}
