package com.example.firebase

import android.content.Context
import com.example.R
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

class FeedbackRepository(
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
            ?: throw IllegalStateException("User must be signed in with Google before submitting feedback.")
    }

    fun observeUserFeedback(userId: String): Flow<List<FeedbackEntry>> {
        return db.collection(COLLECTION_FEEDBACK)
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    FeedbackEntry::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
    }

    fun observeAllFeedbackForAdmin(): Flow<List<FeedbackEntry>> {
        return db.collection(COLLECTION_FEEDBACK)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    FeedbackEntry::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
    }

    suspend fun submitFeedback(
        authorName: String,
        authorEmail: String,
        type: FeedbackType,
        category: FeedbackCategory,
        title: String,
        message: String,
        appVersion: String
    ): Result<String> {
        val cleanTitle = title.trim()
        val cleanMessage = message.trim()
        if (cleanTitle.length < MIN_TITLE_LEN || cleanTitle.length > MAX_TITLE_LEN) {
            return Result.failure(
                IllegalArgumentException("Title must be between $MIN_TITLE_LEN and $MAX_TITLE_LEN characters.")
            )
        }
        if (cleanMessage.length < MIN_MESSAGE_LEN || cleanMessage.length > MAX_MESSAGE_LEN) {
            return Result.failure(
                IllegalArgumentException("Description must be between $MIN_MESSAGE_LEN and $MAX_MESSAGE_LEN characters.")
            )
        }

        var docPath = COLLECTION_FEEDBACK
        return try {
            val uid = requireUserId()
            val safeName = authorName.trim().ifBlank { "YaHalyava Member" }.take(MAX_NAME_LEN)
            val safeEmail = authorEmail.trim().take(MAX_EMAIL_LEN).takeIf { it.isNotBlank() }
            val safeVersion = appVersion.trim().take(MAX_VERSION_LEN).takeIf { it.isNotBlank() }

            val docRef = db.collection(COLLECTION_FEEDBACK).document()
            docPath = docRef.path

            val payload = linkedMapOf<String, Any?>(
                "userId" to uid,
                "authorName" to safeName,
                "authorEmail" to safeEmail,
                "type" to type.wireValue,
                "category" to category.wireValue,
                "title" to cleanTitle,
                "message" to cleanMessage,
                "appVersion" to safeVersion,
                "status" to FeedbackStatus.NEW.wireValue,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateOwnPendingFeedback(
        feedbackId: String,
        type: FeedbackType,
        category: FeedbackCategory,
        title: String,
        message: String,
        appVersion: String
    ): Result<Unit> {
        val cleanTitle = title.trim()
        val cleanMessage = message.trim()
        if (cleanTitle.length < MIN_TITLE_LEN || cleanTitle.length > MAX_TITLE_LEN) {
            return Result.failure(
                IllegalArgumentException("Title must be between $MIN_TITLE_LEN and $MAX_TITLE_LEN characters.")
            )
        }
        if (cleanMessage.length < MIN_MESSAGE_LEN || cleanMessage.length > MAX_MESSAGE_LEN) {
            return Result.failure(
                IllegalArgumentException("Description must be between $MIN_MESSAGE_LEN and $MAX_MESSAGE_LEN characters.")
            )
        }
        val docPath = "$COLLECTION_FEEDBACK/$feedbackId"
        return try {
            requireUserId()
            require(feedbackId.isNotBlank()) { "Feedback ID must not be blank." }
            val safeVersion = appVersion.trim().take(MAX_VERSION_LEN).takeIf { it.isNotBlank() }
            val updates = linkedMapOf<String, Any?>(
                "type" to type.wireValue,
                "category" to category.wireValue,
                "title" to cleanTitle,
                "message" to cleanMessage,
                "appVersion" to safeVersion,
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            db.collection(COLLECTION_FEEDBACK).document(feedbackId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun reviewFeedbackAsAdmin(
        feedbackId: String,
        status: FeedbackStatus,
        adminNote: String
    ): Result<Unit> {
        val docPath = "$COLLECTION_FEEDBACK/$feedbackId"
        return try {
            requireUserId()
            require(feedbackId.isNotBlank()) { "Feedback ID must not be blank." }
            val cleanNote = adminNote.trim().take(MAX_ADMIN_NOTE_LEN)
            val updates = mapOf<String, Any>(
                "status" to status.wireValue,
                "adminNote" to cleanNote,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection(COLLECTION_FEEDBACK).document(feedbackId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteFeedback(feedbackId: String): Result<Unit> {
        val docPath = "$COLLECTION_FEEDBACK/$feedbackId"
        return try {
            requireUserId()
            require(feedbackId.isNotBlank()) { "Feedback ID must not be blank." }
            db.collection(COLLECTION_FEEDBACK).document(feedbackId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    companion object {
        const val COLLECTION_FEEDBACK = "feedback"
        const val MIN_TITLE_LEN = 3
        const val MAX_TITLE_LEN = 120
        const val MIN_MESSAGE_LEN = 10
        const val MAX_MESSAGE_LEN = 2000
        const val MAX_NAME_LEN = 100
        const val MAX_EMAIL_LEN = 160
        const val MAX_VERSION_LEN = 40
        const val MAX_ADMIN_NOTE_LEN = 500
    }
}
