package com.example

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.fcm.YaHalyavaNotificationHelper

class AppPackageUpdatedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        runCatching {
            YaHalyavaNotificationHelper.showAppUpdatedNotification(
                context = context.applicationContext,
                versionName = BuildConfig.VERSION_NAME
            )
        }
    }
}
