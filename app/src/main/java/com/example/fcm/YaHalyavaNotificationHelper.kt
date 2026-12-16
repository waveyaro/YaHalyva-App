package com.example.fcm

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

enum class CloudAlertCategory(val wireValue: String) {
    NEW_CONTENT("NEW_CONTENT"),
    SITE_UPDATE("SITE_UPDATE"),
    GIFT_INFO("GIFT_INFO");

    companion object {
        fun fromWire(raw: String?): CloudAlertCategory =
            entries.firstOrNull { it.wireValue.equals(raw, ignoreCase = true) } ?: NEW_CONTENT
    }
}

object YaHalyavaNotificationHelper {
    private const val TAG = "YaHalyavaFcm"

    const val CHANNEL_NEW_CONTENT = "yahalyava_new_content"
    const val CHANNEL_SITE_UPDATES = "yahalyava_site_updates"
    const val CHANNEL_GIFT_ALERTS = "yahalyava_gift_alerts"

    const val TOPIC_NEW_CONTENT = "new_content"
    const val TOPIC_SITE_UPDATES = "site_updates"
    const val TOPIC_GIFT_ALERTS = "gift_alerts"

    const val EXTRA_OPEN_ALERTS = "extra_open_alerts"
    const val EXTRA_ALERT_CATEGORY = "extra_alert_category"
    const val EXTRA_DEAL_ID = "extra_deal_id"
    const val EXTRA_PROMO_CODE = "extra_promo_code"
    const val EXTRA_ALERT_TITLE = "extra_alert_title"

    fun ensureNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        val channels = listOf(
            NotificationChannel(
                CHANNEL_NEW_CONTENT,
                "New Site Content & Deals",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Real-time alerts when fresh freebies, deals, or site posts go live."
            },
            NotificationChannel(
                CHANNEL_SITE_UPDATES,
                "Site & App Updates",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Alerts about yarprint.pp.ua syncs, new features, and app updates."
            },
            NotificationChannel(
                CHANNEL_GIFT_ALERTS,
                "Personalized Gift Information",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Personal giveaway results, postal gift tracking, and birthday prize matches."
            }
        )
        channels.forEach { manager.createNotificationChannel(it) }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun channelForCategory(category: CloudAlertCategory): String = when (category) {
        CloudAlertCategory.NEW_CONTENT -> CHANNEL_NEW_CONTENT
        CloudAlertCategory.SITE_UPDATE -> CHANNEL_SITE_UPDATES
        CloudAlertCategory.GIFT_INFO -> CHANNEL_GIFT_ALERTS
    }

    fun showNotification(
        context: Context,
        category: CloudAlertCategory,
        title: String,
        body: String,
        dealId: Long = 0L,
        promoCode: String = "",
        notificationId: Int = (System.currentTimeMillis() and 0x7FFFFFFF).toInt()
    ): Boolean {
        ensureNotificationChannels(context)
        if (!hasNotificationPermission(context)) {
            Log.w(TAG, "POST_NOTIFICATIONS permission not granted; skipping status bar notification.")
            return false
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_ALERTS, true)
            putExtra(EXTRA_ALERT_CATEGORY, category.wireValue)
            putExtra(EXTRA_DEAL_ID, dealId)
            putExtra(EXTRA_PROMO_CODE, promoCode)
            putExtra(EXTRA_ALERT_TITLE, title)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val fullText = if (promoCode.isNotBlank()) {
            "$body\nPromo: $promoCode"
        } else {
            body
        }

        val builder = NotificationCompat.Builder(context, channelForCategory(category))
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(fullText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        return try {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
            true
        } catch (se: SecurityException) {
            Log.w(TAG, "Notification rejected due to missing permission", se)
            false
        }
    }

    fun showAppUpdatedNotification(context: Context, versionName: String): Boolean {
        ensureNotificationChannels(context)
        if (!hasNotificationPermission(context)) {
            return false
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            90_401,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_NEW_CONTENT)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("YaHalyava v$versionName оновлено ✅")
            .setContentText("Нова версія встановлена поверх старої — натисніть, щоб відкрити!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        return try {
            NotificationManagerCompat.from(context).notify(90_401, builder.build())
            true
        } catch (_: SecurityException) {
            false
        }
    }

    suspend fun fetchFcmToken(): String {
        return try {
            FirebaseMessaging.getInstance().token.await().orEmpty()
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            Log.w(TAG, "Unable to fetch FCM token right now: ${t.message}")
            ""
        }
    }

    suspend fun syncTopicSubscriptions(
        newContent: Boolean,
        siteUpdates: Boolean,
        giftAlerts: Boolean
    ) {
        val messaging = try {
            FirebaseMessaging.getInstance()
        } catch (t: Throwable) {
            Log.w(TAG, "FirebaseMessaging unavailable: ${t.message}")
            return
        }
        updateTopic(messaging, TOPIC_NEW_CONTENT, newContent)
        updateTopic(messaging, TOPIC_SITE_UPDATES, siteUpdates)
        updateTopic(messaging, TOPIC_GIFT_ALERTS, giftAlerts)
    }

    private suspend fun updateTopic(
        messaging: FirebaseMessaging,
        topic: String,
        subscribe: Boolean
    ) {
        try {
            if (subscribe) {
                messaging.subscribeToTopic(topic).await()
            } else {
                messaging.unsubscribeFromTopic(topic).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Topic sync ($topic -> $subscribe) failed: ${e.message}")
        }
    }
}
