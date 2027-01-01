package com.example.firebase

import android.content.Context
import android.util.Log
import com.example.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.inappmessaging.FirebaseInAppMessaging
import com.google.firebase.perf.FirebasePerformance
import com.google.firebase.perf.metrics.Trace

/**
 * Safely initializes Firebase Performance Monitoring and Firebase In-App Messaging Display.
 * Pure SDK integration (no bytecode Gradle plugin) for full stability on AGP 9.x.
 */
object FirebaseEngagementManager {
    private const val TAG = "FirebaseEngagement"

    @Volatile
    private var initialized = false

    @Volatile
    private var startupTrace: Trace? = null

    fun initialize(context: Context) {
        if (initialized) return
        val appContext = context.applicationContext
        try {
            if (FirebaseApp.getApps(appContext).isEmpty()) {
                FirebaseApp.initializeApp(appContext)
            }
            if (FirebaseApp.getApps(appContext).isEmpty()) {
                Log.w(TAG, "FirebaseApp unavailable; Performance & In-App Messaging skipped.")
                return
            }

            runCatching {
                val perf = FirebasePerformance.getInstance()
                perf.isPerformanceCollectionEnabled = true
                startupTrace = perf.newTrace("yahalyava_app_init").also {
                    it.putAttribute("debug_build", BuildConfig.DEBUG.toString())
                    it.start()
                }
            }.onFailure {
                Log.w(TAG, "Firebase Performance init skipped: ${it.message}")
            }

            runCatching {
                val fiam = FirebaseInAppMessaging.getInstance()
                fiam.isAutomaticDataCollectionEnabled = true
                fiam.setMessagesSuppressed(false)
            }.onFailure {
                Log.w(TAG, "Firebase In-App Messaging init skipped: ${it.message}")
            }

            initialized = true
        } catch (t: Throwable) {
            Log.w(TAG, "Engagement manager init skipped: ${t.message}")
        }
    }

    fun finishStartupTrace() {
        val trace = startupTrace ?: return
        startupTrace = null
        runCatching { trace.stop() }
    }

    fun triggerInAppEvent(eventName: String) {
        val safeName = eventName.trim()
        if (safeName.isEmpty()) return
        runCatching {
            FirebaseInAppMessaging.getInstance().triggerEvent(safeName)
        }.onFailure {
            Log.w(TAG, "In-App trigger failed for $safeName: ${it.message}")
        }
    }

    fun startTrace(name: String): Trace? {
        val safeName = name.trim().take(100)
        if (safeName.isEmpty()) return null
        return runCatching {
            FirebasePerformance.getInstance().newTrace(safeName).also { it.start() }
        }.getOrNull()
    }
}
