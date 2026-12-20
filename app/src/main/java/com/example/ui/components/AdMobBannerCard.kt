package com.example.ui.components

import android.util.Log
import android.view.ViewGroup
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.BuildConfig
import com.example.R
import com.example.data.model.PortalLanguage
import com.example.ui.PortalText
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds

private const val GOOGLE_TEST_BANNER_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"
private const val ADMOB_TAG = "AdMobBanner"

@Composable
fun AdMobBannerCard(
    language: PortalLanguage,
    modifier: Modifier = Modifier
) {
    if (LocalInspectionMode.current) return
    val context = LocalContext.current
    val releaseUnitId = stringResource(R.string.admob_banner_unit_id)
    val adUnitId = if (BuildConfig.DEBUG) GOOGLE_TEST_BANNER_UNIT_ID else releaseUnitId
    var isAdLoaded by remember(adUnitId) { mutableStateOf(false) }

    val adView = remember(context, adUnitId) {
        runCatching {
            AdView(context).apply {
                setAdSize(AdSize.BANNER)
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

    if (adView == null) return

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

    val label = PortalText.tr(
        language,
        uk = "Реклама",
        de = "Anzeige",
        en = "Ad",
        he = "מודעה",
        fr = "Annonce",
        ru = "Реклама"
    )

    // Keep a single AndroidView attached at full banner height so AdMob WebView loads cleanly;
    // clip its outer container until an ad finishes loading to avoid blank space or reparenting crashes.
    Surface(
        modifier = if (isAdLoaded) {
            modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .testTag("admob_banner_card")
        } else {
            modifier
                .fillMaxWidth()
                .height(1.dp)
                .clipToBounds()
                .alpha(0f)
                .testTag("admob_banner_card_loading")
        },
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = if (isAdLoaded) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (isAdLoaded) 8.dp else 0.dp, vertical = if (isAdLoaded) 6.dp else 0.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (isAdLoaded) 4.dp else 0.dp)
        ) {
            if (isAdLoaded) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            AndroidView(
                factory = { adView },
                modifier = Modifier
                    .fillMaxWidth()
                    .requiredHeight(AdSize.BANNER.height.dp)
            )
        }
    }
}
