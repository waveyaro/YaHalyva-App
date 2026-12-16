package com.example

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.ApkAutoUpdater
import com.example.fcm.YaHalyavaNotificationHelper

class AppPackageUpdatedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        val appContext = context.applicationContext
        runCatching { ApkAutoUpdater.clearCachedApks(appContext) }
        runCatching {
            YaHalyavaNotificationHelper.showAppUpdatedNotification(
                context = appContext,
                versionName = BuildConfig.VERSION_NAME
            )
        }
    }
}
