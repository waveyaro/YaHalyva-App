package com.example.fcm

import android.util.Log
import com.example.R
import com.example.data.local.AdminPreferencesRepository
import com.example.firebase.safeFirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class YaHalyavaMessagingService : FirebaseMessagingService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "Received refreshed FCM token")
        val appContext = applicationContext
        serviceScope.launch {
            try {
                AdminPreferencesRepository(appContext).saveFcmToken(token)
                val uid = safeFirebaseAuth(appContext)?.currentUser?.uid
                if (!uid.isNullOrBlank()) {
                    val db = FirebaseFirestore.getInstance(
                        appContext.getString(R.string.firestore_database_id)
                    )
                    db.collection("users").document(uid)
                        .update(
                            mapOf(
                                "fcmToken" to token,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                }
            } catch (t: Throwable) {
                Log.w(TAG, "Failed to persist refreshed FCM token: ${t.message}")
            }
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val data = message.data
        val category = CloudAlertCategory.fromWire(data["category"] ?: data["type"])
        val title = data["title"]
            ?: message.notification?.title
            ?: defaultTitleForCategory(category)
        val body = data["body"]
            ?: message.notification?.body
            ?: "Open YaHalyava to view the latest alert."
        val dealId = data["dealId"]?.toLongOrNull() ?: 0L
        val promoCode = data["promoCode"].orEmpty()

        YaHalyavaNotificationHelper.showNotification(
            context = applicationContext,
            category = category,
            title = title,
            body = body,
            dealId = dealId,
            promoCode = promoCode
        )
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun defaultTitleForCategory(category: CloudAlertCategory): String = when (category) {
        CloudAlertCategory.NEW_CONTENT -> "New freebie on YaHalyava!"
        CloudAlertCategory.SITE_UPDATE -> "YaHalyava site update"
        CloudAlertCategory.GIFT_INFO -> "Personalized gift alert!"
    }

    private companion object {
        const val TAG = "YaHalyavaMessagingSvc"
    }
}
