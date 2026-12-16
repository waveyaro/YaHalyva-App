package com.example.firebase

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.example.data.model.DealEntity
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

@Keep
@IgnoreExtraProperties
data class CloudBookmarkEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val bookmarkKey: String = "",
    val dealId: Long = 0L,
    val title: String = "",
    val brandName: String = "",
    val promoCode: String = "",
    val targetUrl: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

class CloudBookmarksRepository(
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
            ?: throw IllegalStateException("GOOGLE_SIGN_IN_REQUIRED")
    }

    private fun bookmarksCollection(userId: String) =
        db.collection(COLLECTION_USERS)
            .document(userId)
            .collection(SUBCOLLECTION_BOOKMARKS)

    fun observeBookmarks(userId: String): Flow<List<CloudBookmarkEntry>> {
        return bookmarksCollection(userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    CloudBookmarkEntry::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
            }
    }

    suspend fun saveBookmark(deal: DealEntity): Result<Unit> {
        var docPath = COLLECTION_USERS
        return try {
            val uid = requireUserId()
            val key = bookmarkKeyFor(deal)
            val docRef = bookmarksCollection(uid).document(key)
            docPath = docRef.path

            val existing = docRef.get().await()
            if (existing.exists()) {
                val updates = mapOf<String, Any>(
                    "dealId" to deal.id.coerceAtLeast(0L),
                    "title" to deal.title.trim().ifBlank { key }.take(180),
                    "brandName" to deal.brandName.trim().take(120),
                    "promoCode" to deal.promoCode.trim().take(64),
                    "targetUrl" to deal.targetUrl.trim().take(500),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            } else {
                val payload = mapOf<String, Any>(
                    "userId" to uid,
                    "bookmarkKey" to key,
                    "dealId" to deal.id.coerceAtLeast(0L),
                    "title" to deal.title.trim().ifBlank { key }.take(180),
                    "brandName" to deal.brandName.trim().take(120),
                    "promoCode" to deal.promoCode.trim().take(64),
                    "targetUrl" to deal.targetUrl.trim().take(500),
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

    suspend fun removeBookmark(deal: DealEntity): Result<Unit> {
        var docPath = COLLECTION_USERS
        return try {
            val uid = requireUserId()
            val key = bookmarkKeyFor(deal)
            val docRef = bookmarksCollection(uid).document(key)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    companion object {
        const val COLLECTION_USERS = "users"
        const val SUBCOLLECTION_BOOKMARKS = "bookmarks"

        fun bookmarkKeyFor(deal: DealEntity): String {
            return PortalCloudContentRepository.sanitizeSyncKey(
                raw = deal.syncKey,
                fallback = "deal_${deal.id.coerceAtLeast(1L)}"
            )
        }
    }
}
