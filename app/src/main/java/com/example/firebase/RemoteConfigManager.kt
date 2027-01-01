package com.example.firebase

import android.content.Context
import android.util.Log
import com.example.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class RemoteAppSettings(
    val promoBannerEnabled: Boolean = false,
    val promoBannerTitle: String = "",
    val promoBannerText: String = "",
    val promoBannerUrl: String = "",
    val promoBannerCta: String = "Детальніше",
    val maintenanceNotice: String = "",
    val yatechEnabled: Boolean = true,
    val growthHubEnabled: Boolean = true,
    val minAppVersionCode: Long = 0L,
    val supportTelegramUrl: String = "https://t.me/yahalyavaua"
)

object RemoteConfigManager {
    private const val TAG = "RemoteConfigMgr"

    const val KEY_PROMO_ENABLED = "promo_banner_enabled"
    const val KEY_PROMO_TITLE = "promo_banner_title"
    const val KEY_PROMO_TEXT = "promo_banner_text"
    const val KEY_PROMO_URL = "promo_banner_url"
    const val KEY_PROMO_CTA = "promo_banner_cta"
    const val KEY_MAINTENANCE_NOTICE = "maintenance_notice"
    const val KEY_YATECH_ENABLED = "yatech_enabled"
    const val KEY_GROWTH_HUB_ENABLED = "growth_hub_enabled"
    const val KEY_MIN_APP_VERSION = "min_app_version_code"
    const val KEY_SUPPORT_TELEGRAM = "support_telegram_url"

    private val _settings = MutableStateFlow(RemoteAppSettings())
    val settings: StateFlow<RemoteAppSettings> = _settings.asStateFlow()

    private fun safeHttpsUrl(raw: String): String {
        val trimmed = raw.trim()
        return if (trimmed.startsWith("https://", ignoreCase = true)) trimmed else ""
    }

    private fun readSnapshot(rc: FirebaseRemoteConfig): RemoteAppSettings = RemoteAppSettings(
        promoBannerEnabled = rc.getBoolean(KEY_PROMO_ENABLED),
        promoBannerTitle = rc.getString(KEY_PROMO_TITLE).trim(),
        promoBannerText = rc.getString(KEY_PROMO_TEXT).trim(),
        promoBannerUrl = safeHttpsUrl(rc.getString(KEY_PROMO_URL)),
        promoBannerCta = rc.getString(KEY_PROMO_CTA).trim().ifBlank { "Детальніше" },
        maintenanceNotice = rc.getString(KEY_MAINTENANCE_NOTICE).trim(),
        yatechEnabled = rc.getBoolean(KEY_YATECH_ENABLED),
        growthHubEnabled = rc.getBoolean(KEY_GROWTH_HUB_ENABLED),
        minAppVersionCode = rc.getLong(KEY_MIN_APP_VERSION).coerceAtLeast(0L),
        supportTelegramUrl = safeHttpsUrl(rc.getString(KEY_SUPPORT_TELEGRAM))
            .ifBlank { "https://t.me/yahalyavaua" }
    )

    fun initialize(context: Context) {
        try {
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context)
            }
            if (FirebaseApp.getApps(context).isEmpty()) {
                Log.w(TAG, "FirebaseApp unavailable; keeping local Remote Config defaults.")
                return
            }

            val rc = FirebaseRemoteConfig.getInstance()
            val configSettings = remoteConfigSettings {
                minimumFetchIntervalInSeconds = if (BuildConfig.DEBUG) 60L else 3600L
            }
            val defaults: Map<String, Any> = mapOf(
                KEY_PROMO_ENABLED to false,
                KEY_PROMO_TITLE to "",
                KEY_PROMO_TEXT to "",
                KEY_PROMO_URL to "",
                KEY_PROMO_CTA to "Детальніше",
                KEY_MAINTENANCE_NOTICE to "",
                KEY_YATECH_ENABLED to true,
                KEY_GROWTH_HUB_ENABLED to true,
                KEY_MIN_APP_VERSION to 0L,
                KEY_SUPPORT_TELEGRAM to "https://t.me/yahalyavaua"
            )

            rc.setConfigSettingsAsync(configSettings)
            rc.setDefaultsAsync(defaults).addOnCompleteListener {
                _settings.value = readSnapshot(rc)
                rc.fetchAndActivate().addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        _settings.value = readSnapshot(rc)
                        Log.i(TAG, "Remote Config activated (updated=${task.result}).")
                    } else {
                        Log.w(TAG, "Remote Config fetch skipped: ${task.exception?.message}")
                    }
                }
            }
        } catch (t: Throwable) {
            Log.w(TAG, "Remote Config init skipped: ${t.message}")
        }
    }
}
