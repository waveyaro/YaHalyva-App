package com.example.firebase

import android.content.Context
import com.example.R
import com.example.fcm.CloudAlertCategory
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CloudAlertsRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeSubscription(userId: String): Flow<CloudUserSubscription?> {
        return db.collection("users").document(userId)
            .snapshots()
            .map { snapshot ->
                if (!snapshot.exists()) {
                    null
                } else {
                    snapshot.toObject(
                        CloudUserSubscription::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
            }
    }

    fun observePersonalizedAlerts(userId: String): Flow<List<PersonalizedAlert>> {
        return db.collection("users").document(userId).collection("alerts")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    PersonalizedAlert::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
    }

    fun observeSiteBroadcastAlerts(): Flow<List<SiteBroadcastAlert>> {
        return db.collection("site_alerts")
            .whereEqualTo("published", true)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    SiteBroadcastAlert::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
    }

    suspend fun upsertSubscription(
        userId: String,
        displayName: String,
        email: String,
        fcmToken: String,
        topicNewContent: Boolean,
        topicSiteUpdates: Boolean,
        topicGiftAlerts: Boolean,
        alertsEnabled: Boolean,
        giftInterests: String,
        birthdayDayMonth: String,
        postalHint: String
    ): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val safeName = displayName.trim().ifBlank { "YaHalyava Member" }.take(100)
            val docRef = db.collection("users").document(userId)
            val existingSnapshot = docRef.get().await()

            if (existingSnapshot.exists()) {
                val updates = mutableMapOf<String, Any>(
                    "displayName" to safeName,
                    "email" to email.trim().take(160),
                    "fcmToken" to fcmToken.take(512),
                    "topicNewContent" to topicNewContent,
                    "topicSiteUpdates" to topicSiteUpdates,
                    "topicGiftAlerts" to topicGiftAlerts,
                    "alertsEnabled" to alertsEnabled,
                    "giftInterests" to giftInterests.trim().take(300),
                    "birthdayDayMonth" to birthdayDayMonth.trim().take(20),
                    "postalHint" to postalHint.trim().take(250),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to email.trim().take(160),
                    "fcmToken" to fcmToken.take(512),
                    "topicNewContent" to topicNewContent,
                    "topicSiteUpdates" to topicSiteUpdates,
                    "topicGiftAlerts" to topicGiftAlerts,
                    "alertsEnabled" to alertsEnabled,
                    "giftInterests" to giftInterests.trim().take(300),
                    "birthdayDayMonth" to birthdayDayMonth.trim().take(20),
                    "postalHint" to postalHint.trim().take(250),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun acknowledgePersonalizedAlert(userId: String, alertId: String): Result<Unit> {
        val docPath = "users/$userId/alerts/$alertId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(alertId.isNotBlank()) { "Alert ID must not be blank." }
            db.collection("users").document(userId).collection("alerts").document(alertId)
                .update(
                    mapOf(
                        "acknowledged" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deletePersonalizedAlert(userId: String, alertId: String): Result<Unit> {
        val docPath = "users/$userId/alerts/$alertId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user delete." }
            require(alertId.isNotBlank()) { "Alert ID must not be blank." }
            db.collection("users").document(userId).collection("alerts").document(alertId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun sendPersonalizedAlert(
        targetUserId: String,
        category: CloudAlertCategory,
        title: String,
        body: String,
        dealId: Long = 0L,
        promoCode: String = "",
        targetUrl: String = "",
        giftTag: String = ""
    ): Result<String> {
        val cleanTitle = title.trim().take(140)
        val cleanBody = body.trim().take(600)
        if (cleanTitle.isEmpty() || cleanBody.isEmpty()) {
            return Result.failure(IllegalArgumentException("Alert title and message cannot be empty."))
        }
        var docPath = "users/$targetUserId/alerts"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(targetUserId).collection("alerts").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to targetUserId,
                "senderUid" to uid,
                "category" to category.wireValue,
                "title" to cleanTitle,
                "body" to cleanBody,
                "dealId" to dealId,
                "promoCode" to promoCode.trim().take(64),
                "targetUrl" to targetUrl.trim().take(400),
                "giftTag" to giftTag.trim().take(120),
                "acknowledged" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun publishSiteBroadcastAlert(
        category: CloudAlertCategory,
        title: String,
        body: String,
        dealId: Long = 0L,
        promoCode: String = "",
        targetUrl: String = ""
    ): Result<String> {
        val cleanTitle = title.trim().take(140)
        val cleanBody = body.trim().take(600)
        if (cleanTitle.isEmpty() || cleanBody.isEmpty()) {
            return Result.failure(IllegalArgumentException("Alert title and message cannot be empty."))
        }
        var docPath = "site_alerts"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("site_alerts").document()
            docPath = docRef.path
            val payload = mapOf(
                "authorUid" to uid,
                "category" to category.wireValue,
                "title" to cleanTitle,
                "body" to cleanBody,
                "dealId" to dealId,
                "promoCode" to promoCode.trim().take(64),
                "targetUrl" to targetUrl.trim().take(400),
                "published" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteSiteBroadcastAlert(alertId: String): Result<Unit> {
        val docPath = "site_alerts/$alertId"
        return try {
            requireUserId()
            require(alertId.isNotBlank()) { "Alert ID must not be blank." }
            db.collection("site_alerts").document(alertId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
