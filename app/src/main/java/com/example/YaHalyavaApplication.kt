package com.example

import android.app.Application
import android.os.Build
import android.util.Log
import com.google.android.gms.ads.MobileAds
import com.google.firebase.FirebaseApp
import com.google.firebase.crashlytics.FirebaseCrashlytics

class YaHalyavaApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        initializeCrashlytics()
        com.example.firebase.FirebaseEngagementManager.initialize(this)
        com.example.firebase.RemoteConfigManager.initialize(this)
        initializeMobileAds()
        com.example.firebase.FirebaseEngagementManager.finishStartupTrace()
    }

    private fun initializeMobileAds() {
        Thread {
            runCatching { MobileAds.initialize(this) {} }
                .onFailure { Log.w(TAG, "MobileAds init skipped: ${it.message}") }
        }.start()
    }

    private fun initializeCrashlytics() {
        try {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this)
            }
            if (FirebaseApp.getApps(this).isEmpty()) {
                Log.w(TAG, "FirebaseApp is not configured; Crashlytics skipped.")
                return
            }

            val crashlytics = FirebaseCrashlytics.getInstance()
            crashlytics.isCrashlyticsCollectionEnabled = true
            crashlytics.setCustomKey("app_version_name", BuildConfig.VERSION_NAME)
            crashlytics.setCustomKey("app_version_code", BuildConfig.VERSION_CODE)
            crashlytics.setCustomKey("is_debug_build", BuildConfig.DEBUG)
            crashlytics.setCustomKey("device_manufacturer", Build.MANUFACTURER.orEmpty())
            crashlytics.setCustomKey("device_model", Build.MODEL.orEmpty())
            crashlytics.setCustomKey("android_sdk_int", Build.VERSION.SDK_INT)
            crashlytics.setCustomKey("startup_stage", "application_on_create")
            crashlytics.log("YaHalyavaApplication initialized Crashlytics on ${Build.MANUFACTURER} ${Build.MODEL} (API ${Build.VERSION.SDK_INT})")
            crashlytics.sendUnsentReports()
            isCrashlyticsReady = true
        } catch (t: Throwable) {
            Log.e(TAG, "Failed to initialize Firebase Crashlytics", t)
        }
    }

    companion object {
        private const val TAG = "YaHalyavaApp"

        @Volatile
        private var isCrashlyticsReady = false

        fun logStartupStage(stage: String) {
            if (!isCrashlyticsReady) return
            try {
                FirebaseCrashlytics.getInstance().apply {
                    setCustomKey("startup_stage", stage)
                    log("Startup stage: $stage")
                }
            } catch (_: Throwable) {
            }
        }

        fun setUserContext(userId: String?) {
            if (!isCrashlyticsReady) return
            try {
                FirebaseCrashlytics.getInstance().setUserId(userId.orEmpty())
            } catch (_: Throwable) {
            }
        }

        fun recordNonFatal(contextTag: String, throwable: Throwable) {
            Log.w(TAG, "Non-fatal error in $contextTag: ${throwable.message}", throwable)
            if (!isCrashlyticsReady) return
            try {
                FirebaseCrashlytics.getInstance().apply {
                    setCustomKey("last_non_fatal_tag", contextTag)
                    log("Non-fatal in $contextTag: ${throwable.javaClass.simpleName}: ${throwable.message}")
                    recordException(throwable)
                }
            } catch (_: Throwable) {
            }
        }
    }
}
